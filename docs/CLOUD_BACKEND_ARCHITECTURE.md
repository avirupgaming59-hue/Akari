# AKARI Storage, Google Drive & Cloud WebView Architecture

This document describes how AKARI manages unified local/external storage, authenticated Google Drive integration, encrypted backups, and the hardened Cloud Library WebView.

---

## 1. Unified AKARI Storage Architecture (`AkariStorageManager`)

AKARI supports two storage backends managed through `StoragePreferences` and `AkariStorageManager`:

1. **`StorageBackend.INTERNAL`** (`context.getExternalFilesDir(null)/AKARI` or `context.filesDir/AKARI`):
   - Always available without storage permissions (Play-Policy compliant; no `READ_EXTERNAL_STORAGE` or `MANAGE_EXTERNAL_STORAGE`).
2. **`StorageBackend.EXTERNAL_SAF`** (Storage Access Framework `ACTION_OPEN_DOCUMENT_TREE` / `DocumentFile`):
   - Persists tree URI read/write permissions via `ContentResolver.takePersistableUriPermission`.
   - Allows selecting an SD card or user-visible shared folder (`Downloads/AKARI`, etc.).
   - If the linked SAF folder becomes unreachable (e.g., ejected SD card), `StorageInspectionReport.safAccessible = false` warns the user and offers safe fallback or re-selection.

### Standardized Subfolder Layout

Both backends enforce the same folder contract under `AKARI/`:

| Folder | Purpose |
| :--- | :--- |
| `Manga` | Downloaded & cached manga chapters |
| `Novels` | Imported & downloaded novel files |
| `Anime` | Downloaded video episodes & external subtitle files |
| `Downloads` | Active & completed queue downloads |
| `Imports` | Files imported from Google Drive or external sources |
| `Backups` | Local `.akarienc` encrypted backup archives |
| `Covers` | Cached cover artwork |
| `Metadata` | Exported metadata & glossary TSV snapshots |
| `Cache` | Temporary OCR/image/stream caches (safe to clear) |

### Storage Maintenance Features
- **Real Space Telemetry**: Uses `StatFs` for total/available storage and recursive traversal for per-folder byte counts.
- **SHA-256 Duplicate Scan**: Groups identically sized files and computes SHA-256 digests to report exact byte-identical duplicates without auto-deleting user files.
- **Non-Destructive Copy Migration**: `migrateInternalToSaf(treeUri)` copies internal `AKARI/*` files into the SAF tree while preserving originals until verified.

---

## 2. Google Drive Integration (`GoogleDriveManager` & `SecureCredentialStore`)

- **OAuth Consent**: Uses `Identity.getAuthorizationClient(context)` with `drive.file` and `drive.readonly`. Tokens are never hardcoded and no client secret is bundled.
- **Credential Storage**: `SecureCredentialStore` wraps `EncryptedSharedPreferences` backed by Android Keystore (`AES256_GCM`). If Keystore initialization fails in restricted test/OEM environments, credentials remain strictly in volatile memory (never written to plaintext XML).
- **Drive REST v3 Operations**:
  - `GET /drive/v3/files` (folder browsing, `q` search filtering, `pageToken` pagination)
  - `GET /drive/v3/files/{fileId}?alt=media` (streaming progress download to `AKARI/Imports`)
  - Authenticated streaming (`drive://{fileId}`) via Media3 `OkHttpDataSource.Factory` + `DefaultMediaSourceFactory` injecting `Authorization: Bearer <token>` headers without writing credentials to disk or URLs.
  - `POST /upload/drive/v3/files?uploadType=multipart` (multipart upload of `.akarienc` encrypted backup archives)
- **Session Expiry Handling**: Any HTTP `401 Unauthorized` clears the stored Drive session token and prompts the user to re-authorize.

---

## 3. Encrypted Backup Exclusion Contract (`BackupManager`)

AKARI exports `.akarienc` archives encrypted with **PBKDF2WithHmacSHA256** (120,000 iterations) + **AES-256-GCM**:
- **Included**: Library titles, chapters & reading positions, bookmarks, categories, title overrides, history, glossary, translation memory, ecosystem sources, extension manifests/repos, theme & reader settings.
- **Strictly Excluded**: All AI provider API keys, Gemini/custom credentials, Google Drive OAuth access tokens, and WebView cookies/sessions.

---

## 4. Hardened Cloud Library WebView (`CloudLibraryWebViewScreen`)

When connecting to a user-provided personal web library backend:
- **HTTPS Origin Lock**: Only `https://` URLs with a valid host are accepted.
- **Strict Navigation Gate**: `WebViewClient.shouldOverrideUrlLoading` blocks any scheme other than `https` and any host not matching the configured origin host.
- **Strict TLS**: `onReceivedSslError` unconditionally calls `handler?.cancel()` and surfaces an error banner.
- **Sandboxed WebSettings**:
  - `allowFileAccess = false`
  - `allowContentAccess = false`
  - `allowFileAccessFromFileURLs = false`
  - `allowUniversalAccessFromFileURLs = false`
  - `mixedContentMode = WebSettings.MIXED_CONTENT_NEVER_ALLOW`
  - **Zero `@JavascriptInterface` bridges** exposed to web pages.
