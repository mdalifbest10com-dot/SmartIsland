/*
 * Smart Island (2026)
 * © Animesh Gupta — github.com/agupta07505
 * Licensed under the GNU GPL v3 License
 * Do not remove or alter this notice. - Per GPL-3.0 Section 4 & Section 5
 */

package com.agupta07505.smartisland.ui.hyperlab

/**
 * Pure rule & text-processing engine for Hyper Lab.
 * Evaluates context priority (DND -> Fullscreen -> Landscape), keyword blacklist/whitelist,
 * channel filtering, variable/regex expressions, OTP extraction, and lockscreen masking.
 */
internal object HyperLabEngine {

    private val OTP_REGEX = Regex("\\b(\\d{4,8})\\b")

    /**
     * Checks context rules in strict priority order: DND -> Fullscreen -> Landscape.
     * Stops at the first active condition whose configured action is not DEFAULT.
     */
    fun resolveContextAction(
        dndActive: Boolean,
        isFullscreen: Boolean,
        isLandscape: Boolean
    ): HyperContextAction {
        if (!HyperLab.enabled) return HyperContextAction.DEFAULT
        if (dndActive && HyperLab.dndAction != HyperContextAction.DEFAULT) {
            return HyperLab.dndAction
        }
        if (isFullscreen && HyperLab.fullscreenAction != HyperContextAction.DEFAULT) {
            return HyperLab.fullscreenAction
        }
        if (isLandscape && HyperLab.landscapeAction != HyperContextAction.DEFAULT) {
            return HyperLab.landscapeAction
        }
        return HyperContextAction.DEFAULT
    }

    /**
     * Keyword filter: blacklist always wins when both lists match.
     * Empty whitelist means all non-blacklisted notifications are allowed.
     */
    fun matchesKeywords(title: String, body: String): Boolean {
        if (!HyperLab.enabled) return true
        val haystack = "$title $body".lowercase()
        val blacklist = parseList(HyperLab.keywordBlacklist)
        if (blacklist.any { haystack.contains(it) }) return false

        val whitelist = parseList(HyperLab.keywordWhitelist)
        if (whitelist.isEmpty()) return true
        return whitelist.any { haystack.contains(it) }
    }

    /** Checks if a notification channel ID is allowed by Hyper Lab's blocked channel list. */
    fun isChannelAllowed(channelId: String?): Boolean {
        if (!HyperLab.enabled || channelId.isNullOrBlank()) return true
        val blocked = parseList(HyperLab.blockedChannels)
        if (blocked.isEmpty()) return true
        val normalized = channelId.lowercase()
        return blocked.none { normalized.contains(it) }
    }

    /**
     * Replaces supported placeholders inside [template]:
     * `${title}`, `${subtitle}`, `${progress_text}`, `${pkg}`, `${channel_id}`.
     */
    fun formatExpression(
        template: String,
        title: String,
        subtitle: String,
        progress: Int? = null,
        pkg: String = "",
        channelId: String = ""
    ): String {
        val safeTemplate = template.take(320)
        return safeTemplate
            .replace("\${title}", title)
            .replace("\${subtitle}", subtitle)
            .replace("\${subtitle_or_title}", subtitle.ifBlank { title })
            .replace("\${progress_text}", progress?.coerceIn(0, 100)?.toString() ?: "")
            .replace("\${pkg}", pkg)
            .replace("\${channel_id}", channelId)
            .replace(Regex("\\s{2,}"), " ")
            .trim()
    }

    /** Extracts a 4-8 digit OTP/verification code if OTP hints are present. */
    fun extractOtp(text: String): String? {
        if (!HyperLab.enabled || !HyperLab.otpExtractEnabled) return null
        val lower = text.lowercase()
        val looksLikeOtp = listOf("otp", "code", "verify", "verification", "pin", "passcode", "কোড")
            .any { lower.contains(it) }
        if (!looksLikeOtp) return null
        return OTP_REGEX.find(text)?.groupValues?.getOrNull(1)
    }

    /** Applies lockscreen privacy masking when enabled and device is locked. */
    fun formatForLockscreen(
        title: String,
        body: String,
        appLabel: String,
        isLocked: Boolean
    ): Pair<String, String> {
        if (!HyperLab.enabled || !HyperLab.lockscreenPrivacy || !isLocked) {
            return title to body
        }
        val mask = HyperLab.privacyMaskText.ifBlank { "New Notification" }
        return appLabel.ifBlank { title } to mask
    }

    private fun parseList(raw: String): List<String> =
        raw.split(',', ';', '\n')
            .map { it.trim().lowercase() }
            .filter { it.isNotEmpty() }
}
