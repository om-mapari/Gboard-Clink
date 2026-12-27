//! Clipboard Link desktop core.
//!
//! This crate holds the parts that do not need a user interface:
//! identity, pairing, framing, pinned TLS transport, discovery, and storage.
//! The wire message definitions are in [`proto`].
//!
//! The crate never logs secrets or clipboard content.

pub mod client;
pub mod discovery;
pub mod error;
pub mod identity;
pub mod pairing;
pub mod proto;
pub mod store;
pub mod transport;
pub mod util;

#[cfg(windows)]
mod image_sync;
#[cfg(windows)]
pub mod sync;
#[cfg(windows)]
mod text_sync;
#[cfg(windows)]
mod windows_clipboard;
#[cfg(windows)]
pub mod windows_ui;

pub use error::{Error, Result};
