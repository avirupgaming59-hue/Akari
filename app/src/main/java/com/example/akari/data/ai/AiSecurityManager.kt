package com.example.akari.data.ai

import java.net.URI
import java.util.UUID

sealed interface SecurityCheckOutcome {
    data class Allowed(
        val sanitizedPrompt: String,
        val redactionsCount: Int,
    ) : SecurityCheckOutcome

    data class NeedsApproval(val pending: AiPendingApproval) : SecurityCheckOutcome
    data class Denied(val reason: String) : SecurityCheckOutcome
}

class AiSecurityManager(
    private val store: AiPreferencesStore,
) {
    fun evaluateRequest(
        specialistId: AiSpecialistId,
        prompt: String,
        explicitApprovalGranted: Boolean,
        mangaId: Long? = null,
        urlInput: String? = null,
    ): SecurityCheckOutcome {
        val general = store.generalSettings.value
        val specialistCfg = store.getSpecialistConfig(specialistId)
        val securityCfg = store.getSpecialistConfig(AiSpecialistId.SECURITY)

        if (!general.aiMasterEnabled) {
            audit(specialistId, "INVOKE", "ai_master", "DENIED:MASTER_DISABLED", 0)
            return SecurityCheckOutcome.Denied("AKARI AI is currently disabled in General AI Settings.")
        }

        if (!specialistCfg.enabled) {
            audit(specialistId, "INVOKE", specialistId.id, "DENIED:SPECIALIST_DISABLED", 0)
            return SecurityCheckOutcome.Denied("${specialistCfg.specialistId.displayName} is disabled in Specialist Settings.")
        }

        if (VOICE_FORBIDDEN_REGEX.containsMatchIn(prompt)) {
            audit(specialistId, "POLICY_CHECK", "voice_exclusion", "DENIED:VOICE_EXCLUDED", 0)
            return SecurityCheckOutcome.Denied(
                "Voice AI, speech-to-text, and text-to-speech features are disabled by AKARI architecture policy. Please use visual and text tools.",
            )
        }

        // Enforce HTTPS and block private/SSRF targets for W2E / Extension URL requests
        if (!urlInput.isNullOrBlank() && securityCfg.enforceNetworkPolicyChecks) {
            val urlIssue = validateSafeHttpsUrl(urlInput)
            if (urlIssue != null) {
                audit(specialistId, "URL_POLICY", urlInput.take(64), "DENIED:$urlIssue", 0)
                return SecurityCheckOutcome.Denied(urlIssue)
            }
        }

        // Redact sensitive secrets before prompt reaches any specialist or Gemini cloud
        val (sanitizedPrompt, redactions) = if (securityCfg.redactSecretsFromPrompts) {
            redactSecrets(prompt)
        } else {
            prompt to 0
        }

        val requiresApproval = general.requireApprovalForSensitiveActions &&
            specialistCfg.requireUserApproval &&
            !explicitApprovalGranted

        if (requiresApproval) {
            val pending = AiPendingApproval(
                requestId = UUID.randomUUID().toString(),
                specialistId = specialistId,
                summary = "Approve ${specialistId.displayName} action",
                riskReason = approvalReasonFor(specialistId),
                prompt = sanitizedPrompt,
                mangaId = mangaId,
                urlInput = urlInput,
            )
            audit(specialistId, "APPROVAL_GATE", specialistId.id, "AWAITING_USER_CONFIRMATION", redactions)
            return SecurityCheckOutcome.NeedsApproval(pending)
        }

        audit(
            specialistId = specialistId,
            action = "INVOKE_ALLOWED",
            target = mangaId?.let { "manga:$it" } ?: urlInput?.take(48) ?: specialistId.id,
            outcome = if (explicitApprovalGranted) "APPROVED_BY_USER" else "ALLOWED",
            redactions = redactions,
        )
        return SecurityCheckOutcome.Allowed(sanitizedPrompt, redactions)
    }

    fun validateSafeHttpsUrl(rawUrl: String): String? {
        val trimmed = rawUrl.trim()
        val uri = runCatching { URI(trimmed) }.getOrNull()
            ?: return "URL format is invalid."
        if (!uri.scheme.equals("https", ignoreCase = true)) {
            return "Security policy requires HTTPS URLs only."
        }
        val host = uri.host?.lowercase().orEmpty()
        if (host.isBlank() || uri.userInfo != null) {
            return "URL must include a valid host without embedded credentials."
        }
        if (host == "localhost" || host == "127.0.0.1" || host == "::1" ||
            host.startsWith("10.") || host.startsWith("192.168.") ||
            host.startsWith("169.254.") || host.endsWith(".local")
        ) {
            return "Blocked local/private network target ($host) per extension isolation policy."
        }
        return null
    }

    fun sanitizeAiOutput(rawOutput: String): String {
        return rawOutput
            .replace(Regex("(?is)<script.*?>.*?</script>"), "[removed-script]")
            .replace(Regex("(?i)javascript:"), "blocked-scheme:")
            .trim()
    }

    fun redactSecrets(input: String): Pair<String, Int> {
        var result = input
        var count = 0
        SECRET_PATTERNS.forEach { pattern ->
            val matches = pattern.findAll(result).count()
            if (matches > 0) {
                count += matches
                result = pattern.replace(result, "[REDACTED]")
            }
        }
        return result to count
    }

    private fun approvalReasonFor(id: AiSpecialistId): String = when (id) {
        AiSpecialistId.W2E -> "Generates declarative HTTPS source selectors & metadata manifest."
        AiSpecialistId.EXTENSION -> "Inspects or validates external extension metadata & trust boundaries."
        AiSpecialistId.DATABASE -> "Inspects or cleans Room library database records."
        AiSpecialistId.SECURITY -> "Audits permissions, prompt redaction, or security rules."
        AiSpecialistId.AUTOMATION -> "Executes automated library organization or maintenance rules."
        else -> "Specialist requires explicit confirmation before proceeding."
    }

    private fun audit(
        specialistId: AiSpecialistId,
        action: String,
        target: String,
        outcome: String,
        redactions: Int,
    ) {
        val securityCfg = store.getSpecialistConfig(AiSpecialistId.SECURITY)
        if (!securityCfg.auditAllReadsWrites) return
        store.recordAudit(
            SecurityAuditEntry(
                id = UUID.randomUUID().toString(),
                timestampMs = System.currentTimeMillis(),
                specialistId = specialistId,
                action = action,
                targetResource = target,
                outcome = outcome,
                redactionsApplied = redactions,
            ),
        )
    }

    companion object {
        private val SECRET_PATTERNS = listOf(
            Regex("AIza[0-9A-Za-z_-]{20,}"),
            Regex("sk-[0-9A-Za-z]{20,}"),
            Regex("(?i)bearer\\s+[A-Za-z0-9._-]+"),
            Regex("(?i)(api_key|secret|token|password)\\s*[:=]\\s*\\S+"),
        )
        private val VOICE_FORBIDDEN_REGEX = Regex(
            "\\b(enable voice ai|speech-to-text|text-to-speech|voice command|voice navigation|voice assistant)\\b",
            RegexOption.IGNORE_CASE,
        )
    }
}
