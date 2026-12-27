# Gboard Clink

Gboard Clink syncs clipboard text and screenshots between Gboard on Android and a Windows PC on the same network. Pair the two devices with a QR code from the Windows tray app.

[Add to Morphe](https://morphe.software/add-source?github=om-mapari/Gboard-Clink) · [Download for Windows](https://github.com/om-mapari/Gboard-Clink/releases/latest/download/Gboard-Clink-Windows-x64.zip) · [Release notes](https://github.com/om-mapari/Gboard-Clink/releases)

## Project layout

| Component | Source | Build output |
| --- | --- | --- |
| Gboard Clink Patches | [`patches/`](patches/) and [`extensions/clink/`](extensions/clink/) | Morphe `.mpp` bundle |
| Clink for Windows | [`clink-desktop/`](clink-desktop/) | `clink-gui.exe` tray app |

See the [architecture guide](docs/architecture.md) for source entry points, tests, and the release workflow.

## Build the Android patch

Set up JDK 21 and Android SDK Platform 35.

Run this command from the repository root on Windows. On Linux or macOS, use `./gradlew` in place of `./gradlew.bat`.

```powershell
.\gradlew.bat :patches:buildAndroid test
```

The bundle is in `patches/build/libs/`. Apply it with Morphe to the supported Gboard version `18.8.3.1022711984-release-arm64-v8a`. See the [declared compatibility](patches/src/main/kotlin/dev/cliplink/patches/Constants.kt).

## Build the Windows app

Set up Rust for `x86_64-pc-windows-gnu` and a 64-bit MinGW toolchain with `windres` on `PATH`. Run this command from the repository root.

```powershell
cargo +stable-x86_64-pc-windows-gnu build --manifest-path clink-desktop/Cargo.toml --release --locked --bins
```

Run `clink-desktop/target/release/clink-gui.exe`. See the [Windows README](clink-desktop/README.md) for tray and console usage.

## Pair your devices

1. On Windows, open the Clink tray menu and choose **Pair phone**.
2. On Android, open Gboard settings, then **Gboard Clink Patches**. Turn on **Use Clink** and scan the Windows QR code.
3. Confirm pairing on the phone. Copy text to test sync, or use **Sync Screenshots** to sync images.

## Licenses

The [Android patches and extension](LICENSE) use GPL-3.0. The [Windows companion](clink-desktop/LICENSE) uses MIT.
