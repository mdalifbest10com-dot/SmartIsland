/*
 * Smart Island (2026)
 * © Animesh Gupta — github.com/agupta07505
 * Licensed under the GNU GPL v3 License
 * Do not remove or alter this notice. - Per GPL-3.0 Section 4 & Section 5
 */

package com.agupta07505.smartisland.ui.hyperlab

import android.content.Context
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.drawOutline
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.unit.dp
import com.agupta07505.smartisland.ui.GLASS_BLUR_TYPES
import com.agupta07505.smartisland.ui.LIQUID_GLASS_PRESETS
import com.agupta07505.smartisland.ui.LiquidGlass

/** Glass finish modes inspired by HyperIsland's material system. */
internal enum class HyperGlassMode(val id: String, val label: String) {
    DEFAULT("default", "Default"),
    SOFT("soft", "Soft Glass"),
    HIGHLIGHT("highlight", "Highlight Glass"),
    FROSTED("frosted", "Frosted Blur"),
    LIQUID("liquid", "Liquid Glass");

    companion object {
        fun fromId(id: String?): HyperGlassMode = entries.firstOrNull { it.id == id } ?: DEFAULT
    }
}

/** Outline / border control modes. */
internal enum class HyperOutlineMode(val id: String, val label: String) {
    FOLLOW("follow", "Follow Theme"),
    FORCE_SHOW("force_show", "Force Show"),
    FORCE_HIDE("force_hide", "Force Hide");

    companion object {
        fun fromId(id: String?): HyperOutlineMode = entries.firstOrNull { it.id == id } ?: FOLLOW
    }
}

/** Expanded island card layout templates. */
internal enum class HyperCardTemplate(val id: String, val label: String, val summary: String) {
    DEFAULT("default", "Classic", "Standard Smart Island expanded card"),
    BOTTOM_ACTIONS("bottom_2", "Icon + 2 Buttons", "Icon, text & two bottom actions"),
    COVER_TWO_LINE("cover_2line", "Cover + 2 Lines", "Large art with two-line message"),
    RIGHT_ACTION("right_1", "Icon + Right Button", "Compact row with single action chip");

    companion object {
        fun fromId(id: String?): HyperCardTemplate = entries.firstOrNull { it.id == id } ?: DEFAULT
    }
}

/** Action applied when a context rule matches (DND -> Fullscreen -> Landscape). */
internal enum class HyperContextAction(val id: String, val label: String) {
    DEFAULT("default", "Default"),
    COLLAPSE_ONLY("collapse_only", "Small Pill Only"),
    HIDE("hide", "Hide Island"),
    NORMAL_NOTIF("normal_notif", "Normal Notification");

    companion object {
        fun fromId(id: String?): HyperContextAction = entries.firstOrNull { it.id == id } ?: DEFAULT
    }
}

/**
 * Isolated Hyper Lab settings stored in its own SharedPreferences ("hyper_lab")
 * so existing SmartIslandSettings, backups, and golden tests stay completely untouched.
 */
internal object HyperLab {
    private const val PREFS = "hyper_lab"

    private const val KEY_ENABLED = "enabled"
    private const val KEY_GLASS_MODE = "glass_mode"
    private const val KEY_OUTLINE_MODE = "outline_mode"
    private const val KEY_OUTLINE_WIDTH = "outline_width"
    private const val KEY_OUTLINE_ALPHA = "outline_alpha"
    private const val KEY_DYNAMIC_ACCENT = "dynamic_accent"
    private const val KEY_CUSTOM_ACCENT_HEX = "custom_accent_hex"

    private const val KEY_TEMPLATE = "card_template"
    private const val KEY_MARQUEE = "marquee_scroll"
    private const val KEY_AUTO_DISMISS_SEC = "auto_dismiss_sec"
    private const val KEY_SHOW_ORIGINAL_ACTIONS = "show_original_actions"

    private const val KEY_DND_ACTION = "dnd_action"
    private const val KEY_FULLSCREEN_ACTION = "fullscreen_action"
    private const val KEY_LANDSCAPE_ACTION = "landscape_action"
    private const val KEY_KEYWORD_BLACKLIST = "keyword_blacklist"
    private const val KEY_KEYWORD_WHITELIST = "keyword_whitelist"
    private const val KEY_BLOCKED_CHANNELS = "blocked_channels"

    private const val KEY_EXPRESSION_ENABLED = "expression_enabled"
    private const val KEY_EXPRESSION_TEMPLATE = "expression_template"
    private const val KEY_OTP_EXTRACT = "otp_extract"
    private const val KEY_LOCKSCREEN_PRIVACY = "lockscreen_privacy"
    private const val KEY_PRIVACY_MASK = "privacy_mask"

    @Volatile
    private var loaded = false

    // Master switch
    var enabled by mutableStateOf(false)

    // Glass & Style
    var glassMode by mutableStateOf(HyperGlassMode.SOFT)
    var outlineMode by mutableStateOf(HyperOutlineMode.FOLLOW)
    var outlineWidthDp by mutableFloatStateOf(1.2f)
    var outlineAlpha by mutableFloatStateOf(0.55f)
    var dynamicAccent by mutableStateOf(true)
    var customAccentHex by mutableStateOf("#0A84FF")

    // Templates & Display
    var cardTemplate by mutableStateOf(HyperCardTemplate.BOTTOM_ACTIONS)
    var marqueeScroll by mutableStateOf(true)
    var autoDismissSec by mutableIntStateOf(6)
    var showOriginalActions by mutableStateOf(true)

    // Smart Rules
    var dndAction by mutableStateOf(HyperContextAction.COLLAPSE_ONLY)
    var fullscreenAction by mutableStateOf(HyperContextAction.COLLAPSE_ONLY)
    var landscapeAction by mutableStateOf(HyperContextAction.DEFAULT)
    var keywordBlacklist by mutableStateOf("")
    var keywordWhitelist by mutableStateOf("")
    var blockedChannels by mutableStateOf("")

    // Text & Privacy
    var expressionEnabled by mutableStateOf(false)
    var expressionTemplate by mutableStateOf("\${title} · \${subtitle}")
    var otpExtractEnabled by mutableStateOf(true)
    var lockscreenPrivacy by mutableStateOf(false)
    var privacyMaskText by mutableStateOf("New Notification")

    private fun prefs(context: Context) = context.getSharedPreferences(PREFS, Context.MODE_PRIVATE)

    fun loadOnce(context: Context) {
        if (!loaded) load(context)
    }

    fun load(context: Context) {
        val p = prefs(context)
        enabled = p.getBoolean(KEY_ENABLED, false)
        glassMode = HyperGlassMode.fromId(p.getString(KEY_GLASS_MODE, HyperGlassMode.SOFT.id))
        outlineMode = HyperOutlineMode.fromId(p.getString(KEY_OUTLINE_MODE, HyperOutlineMode.FOLLOW.id))
        outlineWidthDp = p.getFloat(KEY_OUTLINE_WIDTH, 1.2f).coerceIn(0.6f, 3.0f)
        outlineAlpha = p.getFloat(KEY_OUTLINE_ALPHA, 0.55f).coerceIn(0.15f, 1.0f)
        dynamicAccent = p.getBoolean(KEY_DYNAMIC_ACCENT, true)
        customAccentHex = p.getString(KEY_CUSTOM_ACCENT_HEX, "#0A84FF") ?: "#0A84FF"

        cardTemplate = HyperCardTemplate.fromId(p.getString(KEY_TEMPLATE, HyperCardTemplate.BOTTOM_ACTIONS.id))
        marqueeScroll = p.getBoolean(KEY_MARQUEE, true)
        autoDismissSec = p.getInt(KEY_AUTO_DISMISS_SEC, 6).coerceIn(2, 15)
        showOriginalActions = p.getBoolean(KEY_SHOW_ORIGINAL_ACTIONS, true)

        dndAction = HyperContextAction.fromId(p.getString(KEY_DND_ACTION, HyperContextAction.COLLAPSE_ONLY.id))
        fullscreenAction = HyperContextAction.fromId(p.getString(KEY_FULLSCREEN_ACTION, HyperContextAction.COLLAPSE_ONLY.id))
        landscapeAction = HyperContextAction.fromId(p.getString(KEY_LANDSCAPE_ACTION, HyperContextAction.DEFAULT.id))
        keywordBlacklist = p.getString(KEY_KEYWORD_BLACKLIST, "") ?: ""
        keywordWhitelist = p.getString(KEY_KEYWORD_WHITELIST, "") ?: ""
        blockedChannels = p.getString(KEY_BLOCKED_CHANNELS, "") ?: ""

        expressionEnabled = p.getBoolean(KEY_EXPRESSION_ENABLED, false)
        expressionTemplate = p.getString(KEY_EXPRESSION_TEMPLATE, "\${title} · \${subtitle}")
            ?: "\${title} · \${subtitle}"
        otpExtractEnabled = p.getBoolean(KEY_OTP_EXTRACT, true)
        lockscreenPrivacy = p.getBoolean(KEY_LOCKSCREEN_PRIVACY, false)
        privacyMaskText = p.getString(KEY_PRIVACY_MASK, "New Notification") ?: "New Notification"
        loaded = true
    }

    fun save(context: Context) {
        prefs(context).edit()
            .putBoolean(KEY_ENABLED, enabled)
            .putString(KEY_GLASS_MODE, glassMode.id)
            .putString(KEY_OUTLINE_MODE, outlineMode.id)
            .putFloat(KEY_OUTLINE_WIDTH, outlineWidthDp)
            .putFloat(KEY_OUTLINE_ALPHA, outlineAlpha)
            .putBoolean(KEY_DYNAMIC_ACCENT, dynamicAccent)
            .putString(KEY_CUSTOM_ACCENT_HEX, customAccentHex.trim())
            .putString(KEY_TEMPLATE, cardTemplate.id)
            .putBoolean(KEY_MARQUEE, marqueeScroll)
            .putInt(KEY_AUTO_DISMISS_SEC, autoDismissSec)
            .putBoolean(KEY_SHOW_ORIGINAL_ACTIONS, showOriginalActions)
            .putString(KEY_DND_ACTION, dndAction.id)
            .putString(KEY_FULLSCREEN_ACTION, fullscreenAction.id)
            .putString(KEY_LANDSCAPE_ACTION, landscapeAction.id)
            .putString(KEY_KEYWORD_BLACKLIST, keywordBlacklist)
            .putString(KEY_KEYWORD_WHITELIST, keywordWhitelist)
            .putString(KEY_BLOCKED_CHANNELS, blockedChannels)
            .putBoolean(KEY_EXPRESSION_ENABLED, expressionEnabled)
            .putString(KEY_EXPRESSION_TEMPLATE, expressionTemplate)
            .putBoolean(KEY_OTP_EXTRACT, otpExtractEnabled)
            .putBoolean(KEY_LOCKSCREEN_PRIVACY, lockscreenPrivacy)
            .putString(KEY_PRIVACY_MASK, privacyMaskText)
            .apply()
    }

    /** Syncs Hyper Lab's glass selector with SmartIsland's built-in LiquidGlass overlay finish. */
    fun syncGlassToOverlay(context: Context) {
        LiquidGlass.loadOnce(context)
        if (!enabled || glassMode == HyperGlassMode.DEFAULT) {
            LiquidGlass.on = false
            LiquidGlass.save(context)
            return
        }
        LiquidGlass.on = true
        when (glassMode) {
            HyperGlassMode.SOFT -> {
                LiquidGlass.blurType = GLASS_BLUR_TYPES.firstOrNull { it.id == "soft_depth" }?.id ?: "clear"
                LiquidGlass.frost = 0.20f
                LiquidGlass.depth = 0.45f
                LiquidGlass.rim = 0.65f
                LiquidGlass.sheen = 0.34f
            }
            HyperGlassMode.HIGHLIGHT -> {
                LiquidGlass.blurType = GLASS_BLUR_TYPES.firstOrNull { it.id == "clear" }?.id ?: "clear"
                LiquidGlass.frost = 0.14f
                LiquidGlass.depth = 0.35f
                LiquidGlass.rim = 0.96f
                LiquidGlass.sheen = 0.56f
            }
            HyperGlassMode.FROSTED -> {
                val preset = LIQUID_GLASS_PRESETS.firstOrNull { it.id == "frost" }
                if (preset != null) LiquidGlass.applyPreset(preset)
            }
            HyperGlassMode.LIQUID -> {
                val preset = LIQUID_GLASS_PRESETS.firstOrNull { it.id == "aurora" }
                if (preset != null) LiquidGlass.applyPreset(preset)
            }
            HyperGlassMode.DEFAULT -> Unit
        }
        LiquidGlass.save(context)
    }

    fun accentColor(fallback: Color = Color(0xFF0A84FF)): Color {
        val raw = customAccentHex.trim().removePrefix("#")
        return runCatching {
            val parsed = when (raw.length) {
                6 -> 0xFF000000L or raw.toLong(16)
                8 -> raw.toLong(16)
                else -> return fallback
            }
            Color(parsed)
        }.getOrElse { fallback }
    }

    fun statusLabel(): String = if (enabled) glassMode.label else "Off"

    fun resetDefaults(context: Context) {
        prefs(context).edit().clear().apply()
        loaded = false
        load(context)
        syncGlassToOverlay(context)
    }
}

/**
 * Applies Hyper Lab's optional outline override to an island surface without altering
 * default SmartIsland rendering when Hyper Lab is disabled or set to Follow Theme.
 */
internal fun Modifier.hyperLabOutline(shape: Shape): Modifier {
    if (!HyperLab.enabled) return this
    return when (HyperLab.outlineMode) {
        HyperOutlineMode.FOLLOW, HyperOutlineMode.FORCE_HIDE -> this
        HyperOutlineMode.FORCE_SHOW -> drawWithContent {
            drawContent()
            val accent = HyperLab.accentColor()
            val alpha = HyperLab.outlineAlpha.coerceIn(0.15f, 1.0f)
            val strokePx = HyperLab.outlineWidthDp.dp.toPx()
            val outline = shape.createOutline(size, layoutDirection, this)
            val brush = Brush.linearGradient(
                0f to accent.copy(alpha = alpha),
                0.45f to Color.White.copy(alpha = alpha * 0.65f),
                1f to accent.copy(alpha = alpha * 0.35f),
                start = Offset.Zero,
                end = Offset(size.width, size.height)
            )
            drawOutline(outline = outline, brush = brush, style = Stroke(width = strokePx))
        }
    }
}
