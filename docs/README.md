# MediaDown APK Download Website

A modern, responsive GitHub Pages landing page for **MediaDown** (`https://github.com/itsprofessorX/MediaDown`), built with **HTML5**, **CSS3**, and **Vanilla JavaScript**.

## Folder Structure

```text
MediaDown/
├── index.html
├── style.css
├── script.js
├── assets/
│   ├── logo.png
│   └── screenshots/
└── README.md
```

## Adding Real App Screenshots

Drop your real Android screenshots into `assets/screenshots/` using these filenames (the gallery will load them automatically):
- `assets/screenshots/home.png`
- `assets/screenshots/downloads.png`
- `assets/screenshots/library.png`
- `assets/screenshots/settings.png`

## Preview Locally

1. Extract the `MediaDown/` folder.
2. Open `index.html` directly in your browser, or run a local static server:
   ```bash
   python3 -m http.server 8080
   ```
3. Visit `http://localhost:8080` in your browser.

## Publish on GitHub Pages (`https://itsprofessorX.github.io/MediaDown/`)

1. Push the contents of the `MediaDown/` folder to the `gh-pages` branch (or to a `/docs` folder on `main`) of `itsprofessorX/MediaDown`.
2. Open your repository on GitHub and go to **Settings → Pages**.
3. Under **Build and deployment**, set **Source** to **Deploy from a branch**, select your branch (`gh-pages` or `main` `/docs`), and click **Save**.
4. Wait ~1–2 minutes, then visit `https://itsprofessorX.github.io/MediaDown/`.

> **Tip:** Make sure your GitHub Release includes an asset named `MediaDown.apk` so `https://github.com/itsprofessorX/MediaDown/releases/latest/download/MediaDown.apk` always downloads the latest build.
