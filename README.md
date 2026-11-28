# MediaDown 2.0

### Your Media Space. Download. Manage. Create.

A modern, privacy-first Android media downloader built with **Kotlin 2.0** and **Jetpack Compose**.

Fast, minimal, and designed with a pure AMOLED interface—preview links, select quality, manage queues, organize your library, and process media from one place.

[Features](#-features) · [Screenshots](#-screenshots) · [Build](#-build-from-source) · [Privacy](#-privacy--security) · [Website](https://itsprofessorX.github.io/MediaDown/)


## 📱 About MediaDown

MediaDown is an all-in-one Android media downloader designed to make saving and managing online media simple. Version 2.0 introduces a redesigned AMOLED interface, floating pill navigation, smarter link previews, a multi-download queue manager, and an integrated Media Toolbox.

**One app. Your entire media space.**

## ✨ What's New in 2.0

* **AMOLED Interface:** Pure `#000000` black backgrounds, `#141414` dark surfaces, and coral-red (`#FF3B4A`) accents.

* **Floating Pill Navigation:** Four dedicated destinations — **Home**, **Downloads**, **Library**, and **Settings**.

* **Smart Link Preview:** Inspect media information, thumbnails, captions, and formats before starting a download.

* **Quality Selection:** Choose available video resolutions (`144p`–`4K`, Original) and audio formats (`MP3`, `M4A`, `OPUS`, `WAV`).

* **Carousel Picker:** Preview individual slides in multi-media posts and select only what you want.

* **Improved Download Manager:** Multi-item queue with pause, resume, retry, cancel, delete, live speed, and ETA.

* **Media Toolbox:** Built-in tools for audio extraction, format conversion, trimming, video compression, and thumbnail capture.

* **Single-Task Sharing:** Handle consecutive shared links from Instagram and other apps without creating duplicate Recents tasks.

## 📸 Screenshots


<h2 align="center"></h2>

<div align="center">
  <table>
    <tr>
      <td align="center">
        <img src="docs/assets/screenshots/home.png" width="160" alt="Home Screen">
      </td>
      <td align="center">
        <img src="docs/assets/screenshots/downloads.png" width="160" alt="Downloads Screen">
      </td>
      <td align="center">
        <img src="docs/assets/screenshots/library.png" width="160" alt="Library Screen">
      </td>
      <td align="center">
        <img src="docs/assets/screenshots/settings.png" width="160" alt="Settings Screen">
      </td>
    </tr>
  </table>
</div>


## 🚀 Features

### 🏠 1. Smart Home

* Minimal, thumb-friendly one-handed dock.

* Floating pill bottom navigation.

* Smart clipboard detection (processed locally).

* One-tap paste and clear controls.

* Quick preview and download actions.

* Recent downloads overview.

### 🔗 2. Smart Link Preview

Inspect links before downloading:

* Automatic platform detection.

* Media title and creator information.

* Thumbnail preview, duration, and media type.

* Caption preview with one-tap copy.

* Available resolution and format selection with estimated file sizes.

* Quick audio (`MP3`) extraction.

| Media | Supported Formats / Quality | 
| ----- | ----- | 
| **Video** | `MP4`, `WebM` | 
| **Audio** | `MP3`, `M4A`, `OPUS`, `WAV` | 
| **Video Quality** | `144p`–`4K`, Original (when available) | 
| **Images** | Original quality | 

### ⬇️ 3. Advanced Download Manager

* Multi-download queue.

* Pause, resume, cancel, retry, and delete individual items.

* Real-time download progress, speed, and estimated time remaining (ETA).

* Completion and failure notifications.

* Smart automatic file naming.

### 🖼️ 4. Media Library

* Grid and list layouts.

* Photos, videos, audio, and favorites filters.

* Search and sorting (`Newest`, `Oldest`, `Name A–Z`, `Largest`).

* Media thumbnails and missing-file detection.

* Open, share, and delete saved media.

### 🛠️ 5. Media Toolbox

| Tool | Description | 
| ----- | ----- | 
| **Audio Extractor** | Extract audio (`MP3`, `M4A`, `OPUS`, `WAV`) from video | 
| **Audio Converter** | Convert between supported audio formats | 
| **Video & Audio Trimmer** | Trim clips using native `MediaExtractor`/`MediaMuxer` and FFmpeg | 
| **Video Compressor** | Reduce video file sizes for sharing | 
| **Thumbnail Extractor** | Save a video frame as a JPG image | 

### 📦 6. Storage Dashboard

* Total downloaded files and storage used.

* Media-type breakdown (photos, videos, audio).

* Temporary cache cleanup.

### 🎨 7. Personalization

* Pure AMOLED Black, Dark, Light, and System themes.

* Five accent color presets plus Android Dynamic Colors.

* Haptic feedback, reduced-motion, and large text controls.

### 🔐 8. Privacy Center

* Local-only download history.

* Export history as JSON or clear history anytime.

* Clear login sessions and cookies.

* Transparent permissions and on-device clipboard handling.

### 🔔 9. Notification Center

* Download progress, completion, and failure notifications.

* Tap to open downloaded media or one-tap retry on failure.

* Per-notification-type preference toggles.

### 📱 10. Additional Highlights

* Smart file naming (`Platform_Date_Title`).

* Duplicate-link detection.

* Download completion celebrations.

* Single-task share handling (`singleTask`).

* Android Predictive Back Gesture support.

## 🌐 Supported Platforms

| Platform | Supported Media | 
| ----- | ----- | 
| **Instagram** | Public posts, Reels, carousels, profile photos (optional login for private/stories) | 
| **YouTube** | Videos, Shorts, audio extraction | 
| **TikTok** | Supported public media | 
| **X (Twitter)** | Supported public media | 
| **Facebook** | Supported public media | 
| **Reddit** | Supported media | 
| **Pinterest** | Supported media | 

> **Note:** Availability depends on the source platform, media accessibility, and extractor compatibility. Never use authentication to bypass access controls or download content without permission.

## 🧰 Tech Stack

| Component | Technology | 
| ----- | ----- | 
| **Language** | Kotlin 2.0 | 
| **UI Framework** | Jetpack Compose + Material 3 | 
| **Download Engine** | `yt-dlp`| 
| **Media Processing** | `FFmpeg`, `MediaExtractor`, `MediaMuxer`, `MediaMetadataRetriever` | 
| **Storage** | Android `MediaStore` | 
| **Background Work** | Foreground Service (`dataSync`) | 
| **Minimum Android** | Android 10 (API 29) | 

## 📋 Requirements

* **Android Studio** (latest stable)

* **JDK 17**

* **Android SDK 34**

* **Android 10 (API 29)** or higher

## 💻 Build From Source

1. **Clone the repository:**

   ```
   git clone https://github.com/itsprofessorX/MediaDown.git
   
   ```

2. **Open in Android Studio:** Open the cloned `MediaDown` directory and let Gradle sync.

3. **Build the debug APK:**

   ```
   ./gradlew assembleDebug
   
   ```

4. **Locate the APK:**

   ```
   app/build/outputs/apk/debug/app-debug.apk
   
   ```

5. **Install via ADB:**

   ```
   adb install -r app/build/outputs/apk/debug/app-debug.apk
   
   ```

## 📁 Project Structure

```
MediaDown/
├── app/
│   ├── src/main/
│   │   ├── java/com/professorx/mediadl/
│   │   ├── res/
│   │   └── AndroidManifest.xml
│   └── build.gradle.kts
├── docs/
│   ├── index.html
│   ├── style.css
│   ├── script.js
│   └── assets/
│       ├── logo.png
│       └── screenshots/
│           ├── home.png
│           ├── downloads.png
│           ├── library.png
│           └── settings.png
├── build.gradle.kts
├── settings.gradle.kts
├── gradle.properties
└── README.md

```

## 🔒 Privacy & Security

* Download history remains strictly on your device.

* Clipboard links are inspected locally and never uploaded.

* Optional login sessions and cookies can be cleared at any time in **Privacy Center**.

* Media files are saved via standard Android `MediaStore` APIs.

## ⚠️ Disclaimer

MediaDown is an independent open-source project and is not affiliated with, endorsed by, or sponsored by Instagram, Meta, YouTube, TikTok, X, Facebook, Reddit, Pinterest, or any other supported platform. Users are responsible for respecting copyright laws, obtaining permission before downloading protected content, and following platform terms of service.

## 🤝 Contributing

1. Fork this repository.

2. Create a feature branch (`git checkout -b feature/my-feature`).

3. Commit your changes and test on a device.

4. Open a Pull Request (include screenshots for UI changes).

## 🐛 Bug Reports & Feature Requests

* [Report a Bug](https://www.google.com/search?q=https://github.com/itsprofessorX/MediaDown/issues/new)

* [Request a Feature](https://www.google.com/search?q=https://github.com/itsprofessorX/MediaDown/issues/new)

Please include your device model, Android version, app version, and relevant logs (removing any personal info or cookies before sharing).

## ⭐ Support the Project

If you find MediaDown useful, consider starring the repository!


[GitHub Issues](https://www.google.com/search?q=https://github.com/itsprofessorX/MediaDown/issues)


**Made with ❤️ by [ProfessorX](https://github.com/itsprofessorX)**

**MediaDown 2.0** — *Your media space. Your control. Your experience.*
