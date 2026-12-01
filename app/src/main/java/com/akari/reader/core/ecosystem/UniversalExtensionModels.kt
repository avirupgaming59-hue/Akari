package com.akari.reader.core.ecosystem

import kotlinx.serialization.Serializable

enum class ExtensionLifecycleState(val label: String) {
    DISCOVERED("Discovered"),
    COMPATIBILITY_CHECKED("Compatible"),
    UNSUPPORTED("Unsupported"),
    DOWNLOADING("Downloading"),
    VERIFYING_INTEGRITY("Verifying Integrity"),
    INSTALLED("Installed"),
    LOADED("Runtime Loaded"),
    VERIFIED_EXECUTABLE("Verified Executable"),
    ERROR("Error"),
}

enum class RuntimeKind(val label: String) {
    JAVASCRIPT("JavaScript Sandbox (Rhino ES6)"),
    TYPESCRIPT("TypeScript -> JS Sandbox"),
    PROTOBUF_SCHEMA("Protobuf Schema Engine"),
    WASM_INSPECTOR_BRIDGE("WASM Inspector & Sumidoku Bridge"),
    DECLARATIVE_RULE("Declarative Rule Engine"),
    HTTP_API_BRIDGE("HTTPS API Bridge"),
    LIVE_SERVER_BRIDGE("Companion Server Bridge"),
    DART_BRIDGE("Dart/Flutter Bridge"),
    LUA_BRIDGE("Lua Script Bridge"),
    NATIVE_BINARY_UNSUPPORTED("Native APK/DEX (External Bridge Required)"),
}

enum class RepoFormatKind(val label: String) {
    JSON_MANIFEST("JSON Repository"),
    PROTOBUF_VERIFIED("Protobuf (.pb)"),
    PROTOBUF_SCHEMA_MISSING("UNSUPPORTED FORMAT — SCHEMA MISSING"),
    OPDS_XML("OPDS Atom XML"),
    M3U_PLAYLIST("M3U Playlist"),
    UNKNOWN("Unsupported Format"),
}

enum class OfficialMirrorOrigin(val priority: Int, val label: String) {
    GITHUB_REPOSITORY(1, "Official GitHub Repository"),
    GITHUB_RELEASES(2, "Official GitHub Releases"),
    OFFICIAL_DOCS(3, "Official Developer Documentation"),
    MAVEN_CENTRAL(4, "Maven Central"),
    GOOGLE_MAVEN(5, "Google Maven"),
    NPM_REGISTRY(6, "Official npm Registry"),
    PUB_DEV(7, "Official Dart pub.dev"),
    ECOSYSTEM_OFFICIAL(8, "Ecosystem Official Repository"),
    VERIFIED_HTTPS(9, "Verified HTTPS Official Source"),
}

@Serializable
data class DependencySpec(
    val id: String,
    val packageName: String,
    val minVersion: String,
    val expectedSha256: String = "",
    val expectedLicense: String = "Apache-2.0",
    val candidateUrls: List<String> = emptyList(),
)

data class DependencyResolutionResult(
    val spec: DependencySpec,
    val resolvedUrl: String,
    val mirrorOrigin: OfficialMirrorOrigin,
    val resolvedVersion: String,
    val sha256: String,
    val license: String,
    val localFilePath: String,
    val sizeBytes: Long,
    val verified: Boolean,
    val error: String? = null,
)

data class CompatibilityReport(
    val extensionId: String,
    val isCompatible: Boolean,
    val runtimeKind: RuntimeKind,
    val deviceAbis: List<String>,
    val requiredAbis: List<String>,
    val minSdkRequired: Int,
    val deviceSdk: Int,
    val canExecuteInProcess: Boolean,
    val requiresCompanionServer: Boolean,
    val reason: String,
)

data class RuntimeExecutionInput(
    val action: String,
    val query: String = "",
    val targetUrl: String = "",
    val params: Map<String, String> = emptyMap(),
)

data class RuntimeExecutionOutput(
    val success: Boolean,
    val runtimeKind: RuntimeKind,
    val elapsedMs: Long,
    val rawResult: String = "",
    val itemsFound: Int = 0,
    val titles: List<String> = emptyList(),
    val diagnostic: String = "",
)

data class ExecutionVerificationResult(
    val extensionId: String,
    val isVerifiedExecutable: Boolean,
    val runtimeKind: RuntimeKind,
    val elapsedMs: Long,
    val summary: String,
    val error: String? = null,
)

data class InstallProgressUpdate(
    val extensionId: String,
    val stage: ExtensionLifecycleState,
    val progressPercent: Int,
    val message: String,
)
