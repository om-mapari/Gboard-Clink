<p align="center">
  <img src="docs/images/logo.png" alt="Gboard Clink logo" width="96" />
</p>

<h1 align="center">Gboard Clink</h1>

<p align="center">
  Sync clipboard text and screenshots between Gboard on Android and your Windows PC over your local network. Fast, private, and no cloud servers required.
</p>

<p align="center">
  <strong><a href="https://morphe.software/add-source?github=om-mapari/Gboard-Clink">Add to Morphe</a></strong>
  &nbsp;·&nbsp;
  <strong><a href="https://github.com/om-mapari/Gboard-Clink/releases/latest/download/Gboard-Clink-Windows-x64.zip">Download for Windows</a></strong>
  &nbsp;·&nbsp;
  <strong><a href="https://github.com/om-mapari/Gboard-Clink/releases">Releases</a></strong>
</p>

## Features

- **Two-way clipboard sync:** Copy text on your phone or PC and paste it on the other in seconds.
- **Screenshot & image sync:** Automatically syncs copied images and recent Gboard screenshots.
- **Easy QR pairing:** Link your phone and PC in one scan, with optional pairing link fallback.
- **Local & private:** Everything stays on your Wi-Fi or local network over an encrypted connection.
- **Auto-reconnect & catch-up:** Syncs the latest copied item automatically when your phone rejoins the network.

## Screenshots

<p align="center">
  <img src="docs/images/phone-settings.png" alt="Gboard Clink Patches settings screen" width="300" />
</p>

## Installation

### 1. Android (Gboard)
1. Install **Morphe Manager** on your phone.
2. Tap **[Add to Morphe](https://morphe.software/add-source?github=om-mapari/Gboard-Clink)** to add this patch repository.
3. Select **Gboard** (`18.8.3.1022711984-release-arm64-v8a`), enable the **Clink** patch, and install the patched app.

### 2. Windows
1. Download **[Gboard-Clink-Windows-x64.zip](https://github.com/om-mapari/Gboard-Clink/releases/latest/download/Gboard-Clink-Windows-x64.zip)** from the [latest release](https://github.com/om-mapari/Gboard-Clink/releases).
2. Extract the ZIP and run `clink-gui.exe` (it lives in your Windows system tray).

### 3. Pair your devices
1. Make sure your phone and PC are on the **same network**.
2. Click or right-click the **Clink** tray icon on Windows and select **Pair phone**.
3. On your phone, open **Gboard Settings → Gboard Clink Patches**, turn on **Use Clink**, and tap **Scan QR code**.
4. Confirm pairing on your phone. Clipboard sync starts automatically.

## Contributing & License

Looking to build from source or inspect the project structure? See the [Architecture & Development Guide](docs/architecture.md).

- Android patches and extension: [GPL-3.0](LICENSE)
- Windows companion: [MIT](clink-desktop/LICENSE)
