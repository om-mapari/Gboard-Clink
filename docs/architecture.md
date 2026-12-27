# Gboard Clink architecture

Gboard Clink has two components. The phone runs the Android extension inside the patched Gboard process. The Windows tray app discovers the phone, pairs with it, and syncs the clipboard over the local network.

## Android patch and runtime

| Directory | Responsibility |
| --- | --- |
| [`patches/`](../patches/) | Builds the Morphe bundle, checks the supported Gboard version, adds the settings entry, and hooks image inserts in Gboard's clipboard history. |
| [`extensions/clink/`](../extensions/clink/) | Builds the Android runtime included in the patch bundle. Its Java source is under `src/main/java/dev/cliplink/extension/`. |

The Android runtime separates platform code in `android/`, pairing and transport in `core/`, text and image handling in `sync/`, and reusable settings widgets in `ui/`. `ClinkSettingsActivity.java` ties these parts together in the Gboard settings screen.

## Windows companion

The Cargo project is in [`clink-desktop/`](../clink-desktop/). Its main entry point is `src/bin/clink-gui.rs`. The console entry point is `src/bin/clink-desktop.rs`.

| Area | Main source files |
| --- | --- |
| Tray menu and pairing window | [`windows_ui.rs`](../clink-desktop/src/windows_ui.rs) and [`windows_ui/`](../clink-desktop/src/windows_ui/) |
| Clipboard integration | [`windows_clipboard.rs`](../clink-desktop/src/windows_clipboard.rs) and [`sync.rs`](../clink-desktop/src/sync.rs) |
| Discovery, QR pairing, and connection setup | [`discovery.rs`](../clink-desktop/src/discovery.rs), [`pairing.rs`](../clink-desktop/src/pairing.rs), and [`client.rs`](../clink-desktop/src/client.rs) |
| Transport and saved pairing | [`transport.rs`](../clink-desktop/src/transport.rs), [`proto.rs`](../clink-desktop/src/proto.rs), and [`store.rs`](../clink-desktop/src/store.rs) |

## Testing and releases

Run `./gradlew :patches:buildAndroid test` from the repository root to build and test the patch. Use `./gradlew.bat` on Windows.

Run `cargo test --locked --all-targets` from `clink-desktop/` on Windows. Building `cargo build --locked --release --example interop_client` also enables the Android test that exercises the Rust desktop client against the Java phone server.

The [release workflow](../.github/workflows/release.yml) builds both components when a version tag is pushed. The version in `gradle.properties`, the version in `clink-desktop/Cargo.toml`, and the tag must match. Once both artifacts are uploaded, the workflow updates the Morphe source metadata.

Keep external checkouts, local notes, and test APKs under `references/`. Git ignores this folder, and the public build does not need it.
