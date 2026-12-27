//! C interface for the native macOS menu bar app. AppKit owns clipboard access.

use std::{ffi::CStr, io, os::raw::c_char, time::Duration};

use crate::client::{display_name, wait_for_pairing};
use crate::discovery::MdnsDiscovery;
use crate::identity::{default_identity_dir, Identity};
use crate::image_sync::ImageData;
use crate::pairing::QrPayload;
use crate::proto::MAX_TEXT_BYTES;
use crate::store::Store;
use crate::sync::{self, Clipboard, Status};
use crate::util::now_unix;
use crate::{Error, Result};

// Keep the callback types and event values in sync with ClinkCore.h.
#[repr(C)]
pub struct Callbacks {
    cancelled: extern "C" fn(usize) -> bool,
    event: extern "C" fn(usize, Event, *const u8, usize),
    sequence: extern "C" fn(usize) -> u32,
    read_text: extern "C" fn(usize, *mut u8, usize) -> usize,
    write_text: extern "C" fn(usize, *const u8, usize, u32, *mut u32) -> i32,
}

#[repr(u32)]
enum Event {
    Qr = 1,
    Waiting,
    Connected,
    Disconnected,
    Revoked,
    Error,
}

fn emit(callbacks: &Callbacks, context: usize, event: Event, text: &str) {
    (callbacks.event)(context, event, text.as_ptr(), text.len());
}

struct MacClipboard<'a> {
    callbacks: &'a Callbacks,
    context: usize,
    buffer: Vec<u8>,
}

impl Clipboard for MacClipboard<'_> {
    fn supports_images(&self) -> bool {
        false
    }

    fn sequence(&self) -> u32 {
        (self.callbacks.sequence)(self.context)
    }

    fn read_text(&mut self) -> io::Result<Option<String>> {
        let length =
            (self.callbacks.read_text)(self.context, self.buffer.as_mut_ptr(), self.buffer.len());
        let text = self
            .buffer
            .get(..length)
            .filter(|bytes| !bytes.is_empty())
            .and_then(|bytes| std::str::from_utf8(bytes).ok())
            .map(str::to_owned);
        self.buffer.fill(0);
        Ok(text)
    }

    fn write_text(&mut self, text: &str, expected: u32) -> io::Result<u32> {
        let mut sequence = expected;
        match (self.callbacks.write_text)(
            self.context,
            text.as_ptr(),
            text.len(),
            expected,
            &mut sequence,
        ) {
            0 => Ok(sequence),
            1 => Err(io::ErrorKind::Interrupted.into()),
            _ => Err(io::Error::other("could not write to the pasteboard")),
        }
    }

    fn read_image(&mut self) -> io::Result<Option<Vec<u8>>> {
        Ok(None)
    }

    fn write_image(&mut self, _: &ImageData, _: u32) -> io::Result<u32> {
        Err(io::ErrorKind::Unsupported.into())
    }
}

#[no_mangle]
pub extern "C" fn clink_macos_pairing_saved() -> i32 {
    match Store::default_path().and_then(|path| Store::new(path).load()) {
        Ok(Some(_)) => 1,
        Ok(None) => 0,
        Err(_) => -1,
    }
}

/// Runs an operation on the caller's worker thread until it finishes or is cancelled.
///
/// SAFETY: The name must be a valid NUL-terminated string. All callbacks must
/// be valid for this call and only use Rust-provided pointers synchronously.
#[no_mangle]
pub unsafe extern "C" fn clink_macos_run(
    pair: bool,
    name: *const c_char,
    context: usize,
    callbacks: Callbacks,
) -> bool {
    let name = unsafe { CStr::from_ptr(name) }
        .to_str()
        .ok()
        .and_then(display_name)
        .unwrap_or_else(|| "Mac".into());
    let result = tokio::runtime::Builder::new_current_thread()
        .enable_all()
        .build()
        .map_err(Error::from)
        .and_then(|runtime| {
            runtime.block_on(async {
                tokio::select! {
                    biased;
                    _ = wait_for_cancel(context, &callbacks) => Ok(false),
                    result = operate(pair, &name, context, &callbacks) => result.map(|()| true),
                }
            })
        });
    match result {
        Ok(completed) => completed,
        Err(error) => {
            let message = match error {
                Error::Busy => "Clink is already active in another window or console.",
                Error::QrExpired => "The pairing code expired. Choose Pair Phone to try again.",
                Error::NotPaired => "Pair a phone before starting sync.",
                Error::Discovery(_) => "Clink couldn’t discover your phone. Check Wi-Fi and allow Local Network access in System Settings.",
                _ => "Clink couldn’t complete the operation.",
            };
            emit(&callbacks, context, Event::Error, message);
            false
        }
    }
}

async fn wait_for_cancel(context: usize, callbacks: &Callbacks) {
    while !(callbacks.cancelled)(context) {
        tokio::time::sleep(Duration::from_millis(50)).await;
    }
}

async fn operate(pair: bool, name: &str, context: usize, callbacks: &Callbacks) -> Result<()> {
    if pair {
        let _active = sync::lock_operation()?;
        let identity = Identity::load_or_create(&default_identity_dir()?)?;
        let payload = QrPayload::new(identity.device_id(), name, now_unix())?;
        emit(callbacks, context, Event::Qr, &payload.to_link());
        let phone = wait_for_pairing(&MdnsDiscovery, &identity, &payload, |_, _| {}).await?;
        if !(callbacks.cancelled)(context) {
            Store::new(Store::default_path()?).save(&phone)?;
        }
        return Ok(());
    }

    let (_sender, controls) = tokio::sync::mpsc::channel(1);
    let clipboard = MacClipboard {
        callbacks,
        context,
        buffer: vec![0; MAX_TEXT_BYTES],
    };
    sync::run_with_clipboard(name, clipboard, controls, |status| {
        let (event, message) = match status {
            Status::Waiting => (Event::Waiting, ""),
            Status::Connected(name) => {
                emit(callbacks, context, Event::Connected, &name);
                return;
            }
            Status::Disconnected => (Event::Disconnected, ""),
            Status::Revoked => (Event::Revoked, ""),
            Status::Images(enabled) => {
                let _ = enabled;
                return;
            }
        };
        emit(callbacks, context, event, message);
    })
    .await
}
