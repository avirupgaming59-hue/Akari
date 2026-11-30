package akari.feature.cloudbackup

import android.content.Context
import android.net.Uri
import android.util.Base64
import androidx.documentfile.provider.DocumentFile
import androidx.room.withTransaction
import androidx.work.CoroutineWorker
import androidx.work.WorkerParameters
import akari.core.database.AIConversationRepository
import akari.core.database.AkariDatabase
import akari.core.database.ExtensionRepository
import akari.core.database.HistoryRepository
import akari.core.database.LibraryRepository
import akari.core.database.ReadingHistoryEntity
import akari.core.database.ReadingProgressRepository
import akari.core.database.SettingsRepository
import akari.core.media.AkariThemePreset
import akari.core.media.ChapterOrEpisode
import akari.core.media.ExtensionManifest
import akari.core.media.LibraryEntry
import akari.core.media.ReadingDirection
import akari.core.media.ThemeMode
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.withContext
import kotlinx.serialization.Serializable
import kotlinx.serialization.json.Json
import java.io.ByteArrayOutputStream
import java.io.DataInputStream
import java.io.DataOutputStream
import java.io.InputStream
import java.io.OutputStream
import java.nio.ByteBuffer
import java.security.MessageDigest
import java.security.SecureRandom
import java.util.zip.GZIPInputStream
import java.util.zip.GZIPOutputStream
import javax.crypto.AEADBadTagException
import javax.crypto.Cipher
import javax.crypto.SecretKeyFactory
import javax.crypto.spec.GCMParameterSpec
import javax.crypto.spec.PBEKeySpec
import javax.crypto.spec.SecretKeySpec

@Serializable
data class BackupScope(
    val includeLibrary: Boolean = true,
    val includeProgress: Boolean = true,
    val includeSettings: Boolean = true,
    val includeBookmarks: Boolean = true,
    val includeExtensions: Boolean = true,
) {
    fun toBitmask(): Int {
        var mask = 0
        if (includeLibrary) mask = mask or 1
        if (includeProgress) mask = mask or 2
        if (includeSettings) mask = mask or 4
        if (includeBookmarks) mask = mask or 8
        if (includeExtensions) mask = mask or 16
        return mask
    }
}

@Serializable
data class PortableSettingsSnapshot(
    val themePreset: String,
    val themeMode: String,
    val isAmoled: Boolean,
    val appLanguageTag: String,
    val floatingHubVisible: Boolean,
    val defaultMangaDirection: String,
    val novelFontSizeSp: Int,
    val novelLineHeightMultiplier: Float,
    val ocrOverlayEnabledByDefault: Boolean,
    val rollingBackupRetentionCount: Int,
)

@Serializable
data class BackupManifestEnvelope(
    val schemaVersion: Int = 1,
    val createdAt: Long = System.currentTimeMillis(),
    val scope: BackupScope,
    val includesSecrets: Boolean = false,
    val entries: List<LibraryEntry> = emptyList(),
    val chapters: List<ChapterOrEpisode> = emptyList(),
    val history: List<SerializableHistory> = emptyList(),
    val extensions: List<ExtensionManifest> = emptyList(),
    val settings: PortableSettingsSnapshot? = null,
    val contentDigestSha256: String = "",
)

@Serializable
data class SerializableHistory(
    val id: String,
    val libraryEntryId: String,
    val chapterId: String,
    val mediaTitle: String,
    val chapterTitle: String,
    val mediaType: String,
    val lastOpenedAt: Long,
    val readingDurationMs: Long,
)

data class BackupRestoreSummary(
    val restoredEntries: Int,
    val restoredChapters: Int,
    val restoredExtensions: Int,
    val restoredSettings: Boolean,
    val scope: BackupScope,
)

object SyncConflictResolver {
    fun mergeEntry(local: LibraryEntry, remote: LibraryEntry): LibraryEntry {
        val winner = if (remote.revision > local.revision || (remote.revision == local.revision && remote.updatedAt > local.updatedAt)) {
            remote
        } else {
            local
        }
        return winner.copy(
            isFavorite = local.isFavorite || remote.isFavorite,
            revision = maxOf(local.revision, remote.revision),
            updatedAt = maxOf(local.updatedAt, remote.updatedAt),
        )
    }

    fun mergeChapterProgress(local: ChapterOrEpisode, remote: ChapterOrEpisode): ChapterOrEpisode {
        val winner = if (remote.revision > local.revision || (remote.revision == local.revision && remote.updatedAt > local.updatedAt)) {
            remote
        } else {
            local
        }
        return winner.copy(
            isRead = local.isRead || remote.isRead,
            isBookmarked = local.isBookmarked || remote.isBookmarked,
            lastPageIndex = maxOf(local.lastPageIndex, remote.lastPageIndex),
            scrollOffsetPx = if (remote.updatedAt >= local.updatedAt) maxOf(local.scrollOffsetPx, remote.scrollOffsetPx) else local.scrollOffsetPx,
            playbackPositionMs = maxOf(local.playbackPositionMs, remote.playbackPositionMs),
            revision = maxOf(local.revision, remote.revision),
            updatedAt = maxOf(local.updatedAt, remote.updatedAt),
        )
    }
}

object PkceOAuthHelper {
    data class PkceChallenge(
        val state: String,
        val codeVerifier: String,
        val codeChallenge: String,
    )

    fun createChallenge(): PkceChallenge {
        val random = SecureRandom()
        val verifierBytes = ByteArray(32).also { random.nextBytes(it) }
        val stateBytes = ByteArray(16).also { random.nextBytes(it) }
        val verifier = Base64.encodeToString(verifierBytes, Base64.URL_SAFE or Base64.NO_PADDING or Base64.NO_WRAP)
        val state = Base64.encodeToString(stateBytes, Base64.URL_SAFE or Base64.NO_PADDING or Base64.NO_WRAP)
        val sha = MessageDigest.getInstance("SHA-256").digest(verifier.toByteArray(Charsets.US_ASCII))
        val challenge = Base64.encodeToString(sha, Base64.URL_SAFE or Base64.NO_PADDING or Base64.NO_WRAP)
        return PkceChallenge(state = state, codeVerifier = verifier, codeChallenge = challenge)
    }

    fun buildGoogleDriveAuthUrl(clientId: String, redirectUri: String, challenge: PkceChallenge): String {
        val scope = "https://www.googleapis.com/auth/drive.appdata"
        return "https://accounts.google.com/o/oauth2/v2/auth" +
            "?response_type=code" +
            "&client_id=${Uri.encode(clientId)}" +
            "&redirect_uri=${Uri.encode(redirectUri)}" +
            "&scope=${Uri.encode(scope)}" +
            "&state=${Uri.encode(challenge.state)}" +
            "&code_challenge=${Uri.encode(challenge.codeChallenge)}" +
            "&code_challenge_method=S256"
    }
}

class EncryptedBackupEngine(
    private val db: AkariDatabase,
    private val libraryRepository: LibraryRepository,
    private val progressRepository: ReadingProgressRepository,
    private val historyRepository: HistoryRepository,
    private val extensionRepository: ExtensionRepository,
    private val settingsRepository: SettingsRepository,
) {
    private val json = Json {
        ignoreUnknownKeys = true
        encodeDefaults = true
    }

    suspend fun exportToUri(
        context: Context,
        targetUri: Uri,
        password: CharArray,
        scope: BackupScope = BackupScope(),
    ): Result<Int> = withContext(Dispatchers.IO) {
        runCatching {
            val out = context.contentResolver.openOutputStream(targetUri)
                ?: error("Unable to open output stream for backup destination.")
            out.use { stream ->
                exportToStream(stream, password, scope)
            }
        }
    }

    suspend fun exportToStream(
        output: OutputStream,
        password: CharArray,
        scope: BackupScope = BackupScope(),
        kdfIterations: Int = DEFAULT_PBKDF2_ITERATIONS,
    ): Int = withContext(Dispatchers.IO) {
        require(password.isNotEmpty()) { "Backup password must not be empty." }

        val entries = if (scope.includeLibrary) libraryRepository.snapshotEntries() else emptyList()
        val allChapters = if (scope.includeProgress || scope.includeBookmarks) {
            progressRepository.snapshotChapters()
        } else {
            emptyList()
        }
        val chapters = allChapters.map { ch ->
            ch.copy(
                isBookmarked = if (scope.includeBookmarks) ch.isBookmarked else false,
                lastPageIndex = if (scope.includeProgress) ch.lastPageIndex else 0,
                scrollOffsetPx = if (scope.includeProgress) ch.scrollOffsetPx else 0,
                playbackPositionMs = if (scope.includeProgress) ch.playbackPositionMs else 0L,
                isRead = if (scope.includeProgress) ch.isRead else false,
            )
        }
        val history = if (scope.includeProgress) {
            historyRepository.snapshot().map {
                SerializableHistory(
                    id = it.id,
                    libraryEntryId = it.libraryEntryId,
                    chapterId = it.chapterId,
                    mediaTitle = it.mediaTitle,
                    chapterTitle = it.chapterTitle,
                    mediaType = it.mediaType,
                    lastOpenedAt = it.lastOpenedAt,
                    readingDurationMs = it.readingDurationMs,
                )
            }
        } else {
            emptyList()
        }
        val extensions = if (scope.includeExtensions) extensionRepository.snapshot() else emptyList()
        val settingsSnap = if (scope.includeSettings) {
            val s = settingsRepository.settings.first()
            PortableSettingsSnapshot(
                themePreset = s.themePreset.name,
                themeMode = s.themeMode.name,
                isAmoled = s.isAmoled,
                appLanguageTag = s.appLanguageTag,
                floatingHubVisible = s.floatingHubVisible,
                defaultMangaDirection = s.defaultMangaDirection.name,
                novelFontSizeSp = s.novelFontSizeSp,
                novelLineHeightMultiplier = s.novelLineHeightMultiplier,
                ocrOverlayEnabledByDefault = s.ocrOverlayEnabledByDefault,
                rollingBackupRetentionCount = s.rollingBackupRetentionCount,
            )
        } else {
            null
        }

        val unsignedEnvelope = BackupManifestEnvelope(
            schemaVersion = BACKUP_SCHEMA_VERSION,
            scope = scope,
            includesSecrets = false,
            entries = entries,
            chapters = chapters,
            history = history,
            extensions = extensions,
            settings = settingsSnap,
        )
        val digest = computeEnvelopeDigest(unsignedEnvelope)
        val signedEnvelope = unsignedEnvelope.copy(contentDigestSha256 = digest)
        val payloadBytes = json.encodeToString(signedEnvelope).toByteArray(Charsets.UTF_8)

        val random = SecureRandom()
        val salt = ByteArray(SALT_BYTES).also { random.nextBytes(it) }
        val wrapIv = ByteArray(GCM_IV_BYTES).also { random.nextBytes(it) }
        val payloadIv = ByteArray(GCM_IV_BYTES).also { random.nextBytes(it) }
        val dekBytes = ByteArray(AES_KEY_BYTES).also { random.nextBytes(it) }

        val kek = deriveKek(password, salt, kdfIterations)
        val wrapCipher = Cipher.getInstance(AES_GCM)
        wrapCipher.init(Cipher.ENCRYPT_MODE, kek, GCMParameterSpec(GCM_TAG_BITS, wrapIv))
        val wrappedDek = wrapCipher.doFinal(dekBytes)

        val headerBytes = buildHeaderBytes(
            salt = salt,
            wrapIv = wrapIv,
            wrappedDek = wrappedDek,
            payloadIv = payloadIv,
            scopeMask = scope.toBitmask(),
            iterations = kdfIterations,
        )

        val dekSpec = SecretKeySpec(dekBytes, "AES")
        val payloadAad = headerBytes
        output.write(headerBytes)
        ChunkedAesGcmOutputStream(output, dekSpec, payloadIv, payloadAad).use { aeadOut ->
            GZIPOutputStream(aeadOut).use { gzip ->
                gzip.write(payloadBytes)
            }
        }

        entries.size
    }

    suspend fun importFromUri(
        context: Context,
        sourceUri: Uri,
        password: CharArray,
    ): Result<BackupRestoreSummary> = withContext(Dispatchers.IO) {
        runCatching {
            val input = context.contentResolver.openInputStream(sourceUri)
                ?: error("Unable to open backup file.")
            input.use { stream ->
                importFromStream(stream, password)
            }
        }
    }

    suspend fun importFromStream(
        input: InputStream,
        password: CharArray,
    ): BackupRestoreSummary = withContext(Dispatchers.IO) {
        require(password.isNotEmpty()) { "Backup password is required to decrypt." }

        val dataIn = DataInputStream(input)
        val magic = ByteArray(4)
        dataIn.readFully(magic)
        if (!magic.contentEquals(MAGIC_BYTES)) {
            error("Invalid backup file format (expected .akaribk header).")
        }
        val version = dataIn.readInt()
        if (version != FORMAT_VERSION) {
            error("Unsupported .akaribk format version: $version")
        }
        val iterations = dataIn.readInt()
        val scopeMask = dataIn.readInt()
        val salt = ByteArray(SALT_BYTES).also { dataIn.readFully(it) }
        val wrapIv = ByteArray(GCM_IV_BYTES).also { dataIn.readFully(it) }
        val wrappedLen = dataIn.readInt()
        if (wrappedLen <= 0 || wrappedLen > 256) error("Corrupted wrapped key length.")
        val wrappedDek = ByteArray(wrappedLen).also { dataIn.readFully(it) }
        val payloadIv = ByteArray(GCM_IV_BYTES).also { dataIn.readFully(it) }

        val headerBytes = buildHeaderBytes(
            salt = salt,
            wrapIv = wrapIv,
            wrappedDek = wrappedDek,
            payloadIv = payloadIv,
            scopeMask = scopeMask,
            iterations = iterations,
        )

        val kek = deriveKek(password, salt, iterations)
        val unwrapCipher = Cipher.getInstance(AES_GCM)
        unwrapCipher.init(Cipher.DECRYPT_MODE, kek, GCMParameterSpec(GCM_TAG_BITS, wrapIv))
        val dekBytes = try {
            unwrapCipher.doFinal(wrappedDek)
        } catch (e: AEADBadTagException) {
            throw SecurityException("Incorrect backup password or modified key header.", e)
        }

        val dekSpec = SecretKeySpec(dekBytes, "AES")
        val decompressedBytes = ByteArrayOutputStream()
        ChunkedAesGcmInputStream(dataIn, dekSpec, payloadIv, headerBytes).use { aeadIn ->
            GZIPInputStream(aeadIn).use { gzip ->
                val buf = ByteArray(8192)
                while (true) {
                    val read = gzip.read(buf)
                    if (read <= 0) break
                    decompressedBytes.write(buf, 0, read)
                }
            }
        }

        val rawJson = decompressedBytes.toString(Charsets.UTF_8.name())
        val envelope = json.decodeFromString<BackupManifestEnvelope>(rawJson)
        val expectedDigest = computeEnvelopeDigest(envelope.copy(contentDigestSha256 = ""))
        if (expectedDigest != envelope.contentDigestSha256) {
            throw SecurityException("Backup integrity digest verification failed.")
        }

        db.withTransaction {
            if (envelope.scope.includeLibrary) {
                for (incoming in envelope.entries) {
                    val existing = libraryRepository.getById(incoming.id)
                    val merged = if (existing != null) SyncConflictResolver.mergeEntry(existing, incoming) else incoming
                    libraryRepository.upsertDeduped(merged)
                }
            }
            if (envelope.scope.includeProgress || envelope.scope.includeBookmarks) {
                val mergedChapters = envelope.chapters.map { incoming ->
                    val existing = progressRepository.getChapter(incoming.id)
                    if (existing != null) SyncConflictResolver.mergeChapterProgress(existing, incoming) else incoming
                }
                if (mergedChapters.isNotEmpty()) {
                    progressRepository.upsertChapters(mergedChapters)
                }
                val historyDao = db.historyDao()
                if (envelope.history.isNotEmpty()) {
                    historyDao.upsertAll(
                        envelope.history.map {
                            ReadingHistoryEntity(
                                id = it.id,
                                libraryEntryId = it.libraryEntryId,
                                chapterId = it.chapterId,
                                mediaTitle = it.mediaTitle,
                                chapterTitle = it.chapterTitle,
                                mediaType = it.mediaType,
                                lastOpenedAt = it.lastOpenedAt,
                                readingDurationMs = it.readingDurationMs,
                            )
                        },
                    )
                }
            }
            if (envelope.scope.includeExtensions) {
                for (ext in envelope.extensions) {
                    if (ext.isApprovedByUser) {
                        extensionRepository.installApproved(ext)
                    }
                }
            }
        }

        val restoredSettings = if (envelope.scope.includeSettings && envelope.settings != null) {
            val s = envelope.settings
            val current = settingsRepository.settings.first()
            settingsRepository.applyRestoredSettings(
                current.copy(
                    themePreset = runCatching { AkariThemePreset.valueOf(s.themePreset) }.getOrDefault(current.themePreset),
                    themeMode = runCatching { ThemeMode.valueOf(s.themeMode) }.getOrDefault(current.themeMode),
                    isAmoled = s.isAmoled,
                    appLanguageTag = s.appLanguageTag,
                    floatingHubVisible = s.floatingHubVisible,
                    defaultMangaDirection = runCatching { ReadingDirection.valueOf(s.defaultMangaDirection) }.getOrDefault(current.defaultMangaDirection),
                    novelFontSizeSp = s.novelFontSizeSp,
                    novelLineHeightMultiplier = s.novelLineHeightMultiplier,
                    ocrOverlayEnabledByDefault = s.ocrOverlayEnabledByDefault,
                    rollingBackupRetentionCount = s.rollingBackupRetentionCount,
                ),
            )
            true
        } else {
            false
        }

        BackupRestoreSummary(
            restoredEntries = envelope.entries.size,
            restoredChapters = envelope.chapters.size,
            restoredExtensions = envelope.extensions.count { it.isApprovedByUser },
            restoredSettings = restoredSettings,
            scope = envelope.scope,
        )
    }

    suspend fun enforceRollingRetention(context: Context, treeUri: Uri, keepCount: Int) = withContext(Dispatchers.IO) {
        val dir = DocumentFile.fromTreeUri(context, treeUri) ?: return@withContext
        val backups = dir.listFiles()
            .filter { it.isFile && (it.name?.endsWith(".akaribk", ignoreCase = true) == true) }
            .sortedByDescending { it.lastModified() }
        backups.drop(keepCount.coerceAtLeast(1)).forEach { old ->
            runCatching { old.delete() }
        }
    }

    private fun computeEnvelopeDigest(envelope: BackupManifestEnvelope): String {
        val canonical = json.encodeToString(envelope)
        val digest = MessageDigest.getInstance("SHA-256").digest(canonical.toByteArray(Charsets.UTF_8))
        return Base64.encodeToString(digest, Base64.NO_WRAP)
    }

    private fun deriveKek(password: CharArray, salt: ByteArray, iterations: Int): SecretKeySpec {
        val factory = SecretKeyFactory.getInstance("PBKDF2WithHmacSHA256")
        val spec = PBEKeySpec(password, salt, iterations, 256)
        val encoded = factory.generateSecret(spec).encoded
        return SecretKeySpec(encoded, "AES")
    }

    private fun buildHeaderBytes(
        salt: ByteArray,
        wrapIv: ByteArray,
        wrappedDek: ByteArray,
        payloadIv: ByteArray,
        scopeMask: Int,
        iterations: Int,
    ): ByteArray {
        val out = ByteArrayOutputStream()
        DataOutputStream(out).use { dos ->
            dos.write(MAGIC_BYTES)
            dos.writeInt(FORMAT_VERSION)
            dos.writeInt(iterations)
            dos.writeInt(scopeMask)
            dos.write(salt)
            dos.write(wrapIv)
            dos.writeInt(wrappedDek.size)
            dos.write(wrappedDek)
            dos.write(payloadIv)
        }
        return out.toByteArray()
    }

    companion object {
        private val MAGIC_BYTES = byteArrayOf('A'.code.toByte(), 'K'.code.toByte(), 'B'.code.toByte(), 'K'.code.toByte())
        private const val FORMAT_VERSION = 1
        private const val BACKUP_SCHEMA_VERSION = 1
        private const val SALT_BYTES = 16
        private const val GCM_IV_BYTES = 12
        private const val AES_KEY_BYTES = 32
        private const val GCM_TAG_BITS = 128
        private const val DEFAULT_PBKDF2_ITERATIONS = 120_000
        private const val AES_GCM = "AES/GCM/NoPadding"
    }
}

class RollingBackupWorker(
    appContext: Context,
    params: WorkerParameters,
) : CoroutineWorker(appContext, params) {
    override suspend fun doWork(): Result {
        val settingsRepo = SettingsRepository(applicationContext)
        val settings = settingsRepo.settings.first()
        if (settings.safBackupTreeUri.isBlank()) return Result.success()
        val treeUri = Uri.parse(settings.safBackupTreeUri)
        val dir = DocumentFile.fromTreeUri(applicationContext, treeUri) ?: return Result.success()
        val backups = dir.listFiles()
            .filter { it.isFile && (it.name?.endsWith(".akaribk", ignoreCase = true) == true) }
            .sortedByDescending { it.lastModified() }
        backups.drop(settings.rollingBackupRetentionCount.coerceAtLeast(1)).forEach { old ->
            runCatching { old.delete() }
        }
        return Result.success()
    }
}

private fun deriveChunkIv(baseIv: ByteArray, chunkIndex: Int): ByteArray {
    val iv = baseIv.copyOf()
    val idxBytes = ByteBuffer.allocate(4).putInt(chunkIndex).array()
    for (i in 0 until 4) {
        iv[iv.size - 4 + i] = (iv[iv.size - 4 + i].toInt() xor idxBytes[i].toInt()).toByte()
    }
    return iv
}

private class ChunkedAesGcmOutputStream(
    rawOut: OutputStream,
    private val key: SecretKeySpec,
    private val baseIv: ByteArray,
    private val headerAad: ByteArray,
) : OutputStream() {
    private val dos = DataOutputStream(rawOut)
    private val buffer = ByteArray(64 * 1024)
    private var buffered = 0
    private var chunkIndex = 0
    private var closed = false

    override fun write(b: Int) {
        buffer[buffered++] = b.toByte()
        if (buffered == buffer.size) flushChunk()
    }

    override fun write(b: ByteArray, off: Int, len: Int) {
        var offset = off
        var remaining = len
        while (remaining > 0) {
            val space = buffer.size - buffered
            val toCopy = minOf(space, remaining)
            System.arraycopy(b, offset, buffer, buffered, toCopy)
            buffered += toCopy
            offset += toCopy
            remaining -= toCopy
            if (buffered == buffer.size) flushChunk()
        }
    }

    private fun flushChunk() {
        if (buffered <= 0) return
        val cipher = Cipher.getInstance("AES/GCM/NoPadding")
        cipher.init(Cipher.ENCRYPT_MODE, key, GCMParameterSpec(128, deriveChunkIv(baseIv, chunkIndex)))
        cipher.updateAAD(headerAad)
        cipher.updateAAD(ByteBuffer.allocate(4).putInt(chunkIndex).array())
        val encrypted = cipher.doFinal(buffer, 0, buffered)
        dos.writeInt(encrypted.size)
        dos.write(encrypted)
        buffered = 0
        chunkIndex += 1
    }

    override fun close() {
        if (closed) return
        closed = true
        flushChunk()
        dos.writeInt(0)
        dos.flush()
    }
}

private class ChunkedAesGcmInputStream(
    private val dataIn: DataInputStream,
    private val key: SecretKeySpec,
    private val baseIv: ByteArray,
    private val headerAad: ByteArray,
) : InputStream() {
    private var plainBuf = ByteArray(0)
    private var pos = 0
    private var chunkIndex = 0
    private var eofReached = false

    override fun read(): Int {
        val single = ByteArray(1)
        val n = read(single, 0, 1)
        return if (n <= 0) -1 else single[0].toInt() and 0xFF
    }

    override fun read(b: ByteArray, off: Int, len: Int): Int {
        if (eofReached) return -1
        if (pos >= plainBuf.size) {
            if (!readNextChunk()) return -1
        }
        val available = plainBuf.size - pos
        val toRead = minOf(available, len)
        System.arraycopy(plainBuf, pos, b, off, toRead)
        pos += toRead
        return toRead
    }

    private fun readNextChunk(): Boolean {
        val encLen = dataIn.readInt()
        if (encLen == 0) {
            eofReached = true
            return false
        }
        if (encLen < 16 || encLen > 256 * 1024) {
            throw SecurityException("Corrupted encrypted chunk frame size.")
        }
        val encrypted = ByteArray(encLen)
        dataIn.readFully(encrypted)
        val cipher = Cipher.getInstance("AES/GCM/NoPadding")
        cipher.init(Cipher.DECRYPT_MODE, key, GCMParameterSpec(128, deriveChunkIv(baseIv, chunkIndex)))
        cipher.updateAAD(headerAad)
        cipher.updateAAD(ByteBuffer.allocate(4).putInt(chunkIndex).array())
        plainBuf = try {
            cipher.doFinal(encrypted)
        } catch (e: AEADBadTagException) {
            throw SecurityException("Encrypted backup payload authentication failed.", e)
        }
        pos = 0
        chunkIndex += 1
        return true
    }
}

