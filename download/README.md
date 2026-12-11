# Neon Chat — Permanent Download Folder

Use this single permanent link to always get the latest built version after every push to GitHub. The URL never changes when new features or updates are pushed.

## Permanent Download Links

- **Latest Android APK (Permanent URL):**
  https://github.com/ayazbugti30-byte/Neon-Chat-New/releases/download/latest/neon-chat-latest.apk

- **Latest Web Build Bundle (Permanent URL):**
  https://github.com/ayazbugti30-byte/Neon-Chat-New/releases/download/latest/neon-chat-web-latest.zip

- **Permanent Release Page:**
  https://github.com/ayazbugti30-byte/Neon-Chat-New/releases/tag/latest

> Note: If your GitHub repository URL uses a different slug than `Neon-Chat-New`, open the **Releases → Neon Chat Latest (`latest`)** section once in your repository to copy your exact repository URL. That same `.../releases/download/latest/neon-chat-latest.apk` link will remain permanent for all future updates.

## How Auto-Update Works

1. Push your changes manually to `main` (or `master`).
2. GitHub Actions (`.github/workflows/build-and-release.yml`) automatically runs on every push.
3. The workflow builds the latest output:
   - If Android Gradle files (`gradlew` / `app/build.gradle.kts`) are present, it builds `neon-chat-latest.apk`.
   - If the Vite/React web app (`package.json`) is present, it builds `neon-chat-web-latest.zip`.
4. The workflow replaces the previous file on the `latest` release tag (`--clobber`), keeping the exact same download URL every time.
