<p align="center">
  <img src="docs/images/logo.png" alt="Gboard Clink logo" width="96" />
</p>

<h1 align="center">Gboard Clink</h1>

<p align="center">
  Sync your clipboard between Gboard on Android and Gboard Clink on Windows or macOS over your local network.
</p>

<p align="center">
  <strong><a href="https://morphe.software/add-source?github=om-mapari/Gboard-Clink">Add to Morphe</a></strong>
  &nbsp;·&nbsp;
  <strong><a href="https://github.com/om-mapari/Gboard-Clink/releases/latest/download/Gboard-Clink-Windows-x64.exe">Download for Windows</a></strong>
  &nbsp;·&nbsp;
  <strong><a href="https://github.com/om-mapari/Gboard-Clink/releases/latest/download/Gboard-Clink-macOS-arm64.zip">Download for macOS</a></strong>
  &nbsp;·&nbsp;
  <strong><a href="https://github.com/om-mapari/Gboard-Clink/releases">Releases</a></strong>
</p>

## Features

- **Two-way clipboard sync** lets you copy text on your phone or computer and paste it on the other.
- **Screenshot and image sync** transfers copied images and recent Gboard screenshots on Windows and macOS.
- **Easy QR pairing:** Link your phone and PC in one scan, with optional pairing link fallback.
- **Local & private:** Everything stays on your Wi-Fi or local network over an encrypted connection.
- **Auto-reconnect & catch-up:** Syncs the latest copied item automatically when your phone rejoins the network.

## Demo

See clipboard sync from Android to Windows (2:19).

https://github.com/user-attachments/assets/1c438d39-9958-4488-ad91-bda24a5b939d

## Screenshots

<p align="center">
  <img src="docs/images/phone-settings.png" alt="Gboard Clink Patches settings screen" width="300" />
</p>

## How It Works & Security

Gboard Clink syncs directly between your phone and PC over your local Wi-Fi or LAN. No cloud servers, accounts, or internet relays are used.

```mermaid
flowchart TB
    subgraph Local["Your Local Network Only (No Cloud)"]
        direction LR
        Phone["Gboard with the Clink patch"]
        PC["Gboard Clink on Windows"]

        Phone -- "1. mDNS discovery (_clink._tcp.local.)" --> PC
        PC -- "2. QR pairing + HMAC-SHA256 proof" --> Phone
        Phone <-- "3. Mutual TLS 1.3 (Pinned SHA-256 Certs)" --> PC
    end
```

- **Local discovery (mDNS):** Your phone advertises `_clink._tcp.local.` via Android NSD, and Windows discovers it with mDNS (with a local `/24` subnet fallback).
- **Verified QR pairing:** Scanning the expiring QR code exchanges an **HMAC-SHA256** proof bound to both devices' **ECDSA P-256** certificates.
- **Mutual TLS 1.3 with pinning:** All clipboard text and images travel over **TLS 1.3** (`rustls` on Windows, Android `TLSv1.3`). Both devices pin each other's **SHA-256** certificate fingerprint and reject any unknown peer or TLS 1.2 fallback.
- **Sensitive clip protection:** Android skips clips marked `IS_SENSITIVE` (such as passwords and OTPs). Windows skips private/cloud-excluded clipboard items and flags synced clips with `CanUploadToCloudClipboard = 0` so Windows does not upload them to Microsoft cloud clipboard.

## Installation

### Patch Gboard on Android

1. Install **Morphe Manager** on your phone.
2. Tap **[Add to Morphe](https://morphe.software/add-source?github=om-mapari/Gboard-Clink)** to add this patch repository.
3. Select **Gboard** (`18.8.3.1022711984-release-arm64-v8a`), enable the **Clink Clipboard Sync** patch, and install the patched app.

### Run Gboard Clink on Windows

1. Download **[Gboard-Clink-Windows-x64.exe](https://github.com/om-mapari/Gboard-Clink/releases/latest/download/Gboard-Clink-Windows-x64.exe)** from the [latest release](https://github.com/om-mapari/Gboard-Clink/releases).
2. Run it directly (it lives in your Windows system tray; click **More info -> Run anyway** if SmartScreen prompts).

### Install Gboard Clink on macOS

1. Download **[Gboard-Clink-macOS-arm64.zip](https://github.com/om-mapari/Gboard-Clink/releases/latest/download/Gboard-Clink-macOS-arm64.zip)** on an Apple Silicon Mac running macOS 13 or later.
2. Extract the ZIP and open **Gboard Clink**. Use the menu bar icon to pair your phone and sync text and images.

### Pair your devices

1. Make sure your phone and computer are on the **same network**.
2. Select **Pair phone** from the **Gboard Clink** icon in the Windows tray or macOS menu bar.
3. On your phone, open **Gboard Settings → Gboard Clink Patches**, turn on **Use Clink**, and tap **Scan QR code**.
4. Confirm pairing on your phone. Clipboard sync starts automatically.

## Contributing & License

Looking to build from source or inspect the project structure? See the [Architecture & Development Guide](docs/architecture.md).

- Android patches and extension: [GPL-3.0](LICENSE)
- Gboard Clink on Windows and macOS: [MIT](clink-desktop/LICENSE)
