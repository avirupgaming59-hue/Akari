# AKARI Google Drive OAuth Setup Guide

AKARI uses **Google Play Services Auth (`Identity.getAuthorizationClient`)** for explicit user-consented Google Drive access (`drive.file` and `drive.readonly`) and calls the **Google Drive REST v3 API** over HTTPS via `GoogleDriveManager`.

> **Important**: No client secret is embedded in the Android APK. OAuth authorization requires registering your Android app package name and signing certificate fingerprint in Google Cloud Console.

---

## 1. Prerequisites & Android App Identity

Use these exact values from the AKARI build configuration:

- **Package Name (`applicationId`)**: `com.akari.reader`
- **Debug Keystore Signing Fingerprints** (from repository `debug.keystore`):
  - **SHA-1**: `73:F7:74:1C:E9:D9:8D:6F:FF:70:5F:12:69:5D:0B:61:05:3C:A7:23`
  - **SHA-256**: `18:20:01:92:8B:0D:B9:4F:66:77:DB:A9:5E:CA:C8:AD:45:DC:AC:F0:C6:43:BE:6C:70:99:8B:47:05:CC:57:FF`

If you build a release APK with a different signing keystore, also register your release keystore SHA-1 / SHA-256 fingerprint.

---

## 2. Google Cloud Console Setup

1. Open [Google Cloud Console](https://console.cloud.google.com/) and select the project associated with your Firebase / Android configuration.
2. Enable the **Google Drive API**:
   - Navigate to **APIs & Services → Library**.
   - Search for **Google Drive API** and click **Enable**.
3. Configure the **OAuth Consent Screen**:
   - Navigate to **APIs & Services → OAuth consent screen**.
   - Choose **External** (or Internal for Google Workspace) and fill in:
     - App name: `AKARI`
     - User support email & Developer contact email
   - Under **Scopes**, add:
     - `https://www.googleapis.com/auth/drive.file` (per-file access for AKARI backups & user-created/opened files)
     - `https://www.googleapis.com/auth/drive.readonly` (optional read-only browsing of existing Drive Manga/Novel/Video folders)
   - While in **Testing** publishing status, add your Google account(s) under **Test users**.
4. Create an **Android OAuth 2.0 Client ID**:
   - Navigate to **APIs & Services → Credentials → Create Credentials → OAuth client ID**.
   - Select Application type: **Android**.
   - Package name: `com.akari.reader`
   - SHA-1 certificate fingerprint: `73:F7:74:1C:E9:D9:8D:6F:FF:70:5F:12:69:5D:0B:61:05:3C:A7:23`
   - Click **Create**.

---

## 3. Verifying in AKARI

1. Launch AKARI on an Android device or emulator with **Google Play Services** installed and signed into a Google account.
2. Go to **More → Google Drive Cloud**.
3. Review the permission notice and tap **Connect Google Drive**.
4. Complete the system Google OAuth consent prompt.
5. Once authorized, you can:
   - Browse folders (`My Drive`), search files, and paginate with **Load More**.
   - Download & import Manga (`.cbz`/`.zip`), Novels (`.txt`/`.md`/`.epub`/`.fb2`/`.html`), or Videos into `AKARI/Imports` and your Library.
   - Stream videos directly from Drive using Media3 `OkHttpDataSource` with authenticated `Authorization: Bearer <token>` headers (`drive://<fileId>`).
   - Upload AES-256-GCM encrypted `.akarienc` library backups (`BackupManager` excludes API keys and OAuth tokens).
6. Tap **Disconnect** in AKARI to clear local session tokens, or manage/revoke app access anytime at [myaccount.google.com/permissions](https://myaccount.google.com/permissions).

---

## 4. Expected Behavior Without Console Configuration

If the Android OAuth 2.0 Client ID is not yet registered in Google Cloud Console (or the device lacks Play Services), Play Services returns `DEVELOPER_ERROR` (status code `10`). `GoogleDriveManager` catches this cleanly without crashing and displays an actionable notice referencing this setup guide.
