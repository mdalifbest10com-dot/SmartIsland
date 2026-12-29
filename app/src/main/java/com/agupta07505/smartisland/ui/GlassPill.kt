/*
 * Smart Island (2026)
 * © Animesh Gupta — github.com/agupta07505
 * Licensed under the GNU GPL v3 License
 * Do not remove or alter this notice. - Per GPL-3.0 Section 4 & Section 5
 */

package com.agupta07505.smartisland.ui

import android.content.Context
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.BlurOn
import androidx.compose.material.icons.rounded.MusicNote
import androidx.compose.material.icons.rounded.Pause
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.SkipNext
import androidx.compose.material.icons.rounded.SkipPrevious
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Slider
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.composed
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.drawOutline
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.lerp
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Density
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.agupta07505.smartisland.ui.glass.Switch
import kotlin.math.roundToInt

/** Blur / optical finish style inside the Liquid Glass theme. */
internal data class GlassBlurType(
    val id: String,
    val label: String,
    val frostBoost: Float,
    val shadeBoost: Float,
    val innerRimScale: Float
)

internal val GLASS_BLUR_TYPES = listOf(
    GlassBlurType(
        id = "clear",
        label = "Clear Glass",
        frostBoost = 0.0f,
        shadeBoost = 0.0f,
        innerRimScale = 1.0f
    ),
    GlassBlurType(
        id = "frosted",
        label = "Frosted Blur",
        frostBoost = 0.24f,
        shadeBoost = 0.08f,
        innerRimScale = 0.92f
    ),
    GlassBlurType(
        id = "soft_depth",
        label = "Soft Depth",
        frostBoost = 0.14f,
        shadeBoost = 0.22f,
        innerRimScale = 1.15f
    ),
    GlassBlurType(
        id = "smoked",
        label = "Deep Smoked",
        frostBoost = 0.04f,
        shadeBoost = 0.42f,
        innerRimScale = 0.85f
    )
)

/** Preset styles matching the video's translucent liquid-glass aesthetic. */
internal data class LiquidGlassPreset(
    val id: String,
    val label: String,
    val blurType: String,
    val clear: Float,
    val frost: Float,
    val depth: Float,
    val rim: Float,
    val sheen: Float,
    val hue: Float,
    val tint: Float
)

internal val LIQUID_GLASS_PRESETS = listOf(
    LiquidGlassPreset(
        id = "clear",
        label = "iOS Clear",
        blurType = "soft_depth",
        clear = 0.64f,
        frost = 0.24f,
        depth = 0.45f,
        rim = 0.95f,
        sheen = 0.42f,
        hue = 205f,
        tint = 0.14f
    ),
    LiquidGlassPreset(
        id = "frost",
        label = "Frosted",
        blurType = "frosted",
        clear = 0.48f,
        frost = 0.42f,
        depth = 0.55f,
        rim = 0.88f,
        sheen = 0.50f,
        hue = 215f,
        tint = 0.10f
    ),
    LiquidGlassPreset(
        id = "obsidian",
        label = "Obsidian",
        blurType = "smoked",
        clear = 0.34f,
        frost = 0.10f,
        depth = 0.72f,
        rim = 0.78f,
        sheen = 0.34f,
        hue = 225f,
        tint = 0.12f
    ),
    LiquidGlassPreset(
        id = "aurora",
        label = "Aurora",
        blurType = "soft_depth",
        clear = 0.56f,
        frost = 0.28f,
        depth = 0.50f,
        rim = 0.96f,
        sheen = 0.46f,
        hue = 265f,
        tint = 0.22f
    )
)

/**
 * Optional Liquid Glass theme state shared across the island pill, bubbles, and expanded cards.
 * Kept in its own SharedPreferences so it never breaks existing SmartIslandSettings defaults or backups.
 */
internal object LiquidGlass {
    private const val PREFS = "liquid_glass"
    private const val KEY_ON = "on"
    private const val KEY_PRESET = "preset"
    private const val KEY_BLUR_TYPE = "blur_type"
    private const val KEY_CLEAR = "clear"
    private const val KEY_FROST = "frost"
    private const val KEY_DEPTH = "depth"
    private const val KEY_RIM = "rim"
    private const val KEY_SHEEN = "sheen"
    private const val KEY_HUE = "hue"
    private const val KEY_TINT = "tint"
    private const val KEY_PILL = "apply_to_pill"

    private val defaultPreset = LIQUID_GLASS_PRESETS.first()

    @Volatile
    private var loaded = false

    var on by mutableStateOf(false)
    var preset by mutableStateOf(defaultPreset.id)
    var blurType by mutableStateOf(defaultPreset.blurType)
    var clear by mutableFloatStateOf(defaultPreset.clear)
    var frost by mutableFloatStateOf(defaultPreset.frost)
    var depth by mutableFloatStateOf(defaultPreset.depth)
    var rim by mutableFloatStateOf(defaultPreset.rim)
    var sheen by mutableFloatStateOf(defaultPreset.sheen)
    var hue by mutableFloatStateOf(defaultPreset.hue)
    var tint by mutableFloatStateOf(defaultPreset.tint)
    var applyToPill by mutableStateOf(true)

    private fun prefs(context: Context) = context.getSharedPreferences(PREFS, Context.MODE_PRIVATE)

    fun activeBlurType(): GlassBlurType =
        GLASS_BLUR_TYPES.firstOrNull { it.id == blurType } ?: GLASS_BLUR_TYPES.first()

    fun loadOnce(context: Context) {
        if (!loaded) load(context)
    }

    fun load(context: Context) {
        val p = prefs(context)
        on = p.getBoolean(KEY_ON, false)
        preset = p.getString(KEY_PRESET, defaultPreset.id) ?: defaultPreset.id
        blurType = p.getString(KEY_BLUR_TYPE, defaultPreset.blurType) ?: defaultPreset.blurType
        clear = p.getFloat(KEY_CLEAR, defaultPreset.clear).coerceIn(0.15f, 0.90f)
        frost = p.getFloat(KEY_FROST, defaultPreset.frost).coerceIn(0f, 0.65f)
        depth = p.getFloat(KEY_DEPTH, defaultPreset.depth).coerceIn(0f, 1f)
        rim = p.getFloat(KEY_RIM, defaultPreset.rim).coerceIn(0f, 1f)
        sheen = p.getFloat(KEY_SHEEN, defaultPreset.sheen).coerceIn(0f, 0.75f)
        hue = p.getFloat(KEY_HUE, defaultPreset.hue).coerceIn(0f, 360f)
        tint = p.getFloat(KEY_TINT, defaultPreset.tint).coerceIn(0f, 0.40f)
        applyToPill = p.getBoolean(KEY_PILL, true)
        loaded = true
    }

    fun save(context: Context) {
        prefs(context).edit()
            .putBoolean(KEY_ON, on)
            .putString(KEY_PRESET, preset)
            .putString(KEY_BLUR_TYPE, blurType)
            .putFloat(KEY_CLEAR, clear)
            .putFloat(KEY_FROST, frost)
            .putFloat(KEY_DEPTH, depth)
            .putFloat(KEY_RIM, rim)
            .putFloat(KEY_SHEEN, sheen)
            .putFloat(KEY_HUE, hue)
            .putFloat(KEY_TINT, tint)
            .putBoolean(KEY_PILL, applyToPill)
            .apply()
    }

    fun applyPreset(target: LiquidGlassPreset) {
        preset = target.id
        blurType = target.blurType
        clear = target.clear
        frost = target.frost
        depth = target.depth
        rim = target.rim
        sheen = target.sheen
        hue = target.hue
        tint = target.tint
    }

    fun resetDefaults() {
        applyPreset(defaultPreset)
        applyToPill = true
    }

    /** Short status label shown on the main Settings -> Island Theme row. */
    fun statusLabel(): String = if (on) "Liquid Glass" else "Default"

    /** Whether glass should render on this surface right now. */
    fun activeFor(isCollapsed: Boolean): Boolean = on && (!isCollapsed || applyToPill)

    /** Solid base opacity left behind the glass sheen (depth makes it slightly richer/darker). */
    fun surfaceAlpha(fallback: Float, isCollapsed: Boolean): Float {
        if (!activeFor(isCollapsed)) return fallback
        val style = activeBlurType()
        val depthDensity = depth * (0.14f + style.shadeBoost * 0.28f)
        val base = (1f - clear + depthDensity).coerceIn(0.10f, 0.90f)
        // Collapsed pill stays slightly more legible behind camera/status text.
        return if (isCollapsed) (base + 0.08f).coerceAtMost(0.92f) else base
    }

    /** Soft glass-tinted base colour so transparent surfaces look crystalline instead of muddy black. */
    fun surfaceColor(fallback: Color, isCollapsed: Boolean): Color {
        if (!activeFor(isCollapsed)) return fallback
        val style = activeBlurType()
        val glassTint = Color.hsv(hue, 0.38f, 0.96f)
        val effectiveFrost = (frost + style.frostBoost * (0.45f + depth * 0.55f)).coerceIn(0f, 0.72f)
        val frostMix = (effectiveFrost * 0.55f).coerceIn(0f, 0.44f)
        val brightGlass = lerp(fallback, lerp(Color.White, glassTint, 0.45f), frostMix)
        val shadeMix = (style.shadeBoost * depth * 0.55f).coerceIn(0f, 0.48f)
        return lerp(brightGlass, Color(0xFF0A0F1A), shadeMix)
    }
}

/**
 * Draws the layered Liquid Glass finish (frosted tint, depth vignette, specular reflection sheen,
 * chromatic corner glow, subtle inner contrast edge, and crisp dual-layer rim) on ANY pill, bubble, or card.
 */
internal fun Modifier.liquidGlassSurface(
    isCollapsed: Boolean = false,
    shape: (Density) -> Shape
): Modifier = composed {
    val context = LocalContext.current
    LaunchedEffect(Unit) { LiquidGlass.loadOnce(context) }
    drawWithContent {
        if (LiquidGlass.activeFor(isCollapsed)) {
            drawLiquidGlassBackdrop(shape(this), isCollapsed)
        }
        drawContent()
        if (LiquidGlass.activeFor(isCollapsed)) {
            drawLiquidGlassRim(shape(this), isCollapsed)
        }
    }
}

/** Convenience overload when the shape is already fixed (bubbles, split cards, previews). */
internal fun Modifier.liquidGlassSurface(
    shape: Shape,
    isCollapsed: Boolean = false
): Modifier = liquidGlassSurface(isCollapsed = isCollapsed) { shape }

private val GlassHighlightCool = Color(0xFFD9F2FF)
private val GlassHighlightWarm = Color(0xFFFFDDF5)

private fun DrawScope.drawLiquidGlassBackdrop(shape: Shape, isCollapsed: Boolean) {
    val outline = shape.createOutline(size, layoutDirection, this)
    val style = LiquidGlass.activeBlurType()
    val depth = LiquidGlass.depth
    val effectiveFrost = (LiquidGlass.frost + style.frostBoost * (0.40f + depth * 0.60f)).coerceIn(0f, 0.78f)
    val tintColor = Color.hsv(LiquidGlass.hue, 0.62f, 1f)
    val sheen = LiquidGlass.sheen * if (isCollapsed) 0.92f else 1f

    // 1. Subtle chromatic tint body
    if (LiquidGlass.tint > 0.005f) {
        drawOutline(outline, color = tintColor, alpha = LiquidGlass.tint)
    }

    // 2. Frosted inner glow (gives the soft milky blur feel)
    if (effectiveFrost > 0.005f) {
        drawOutline(
            outline,
            brush = Brush.radialGradient(
                colors = listOf(
                    Color.White.copy(alpha = effectiveFrost * 0.44f),
                    Color.White.copy(alpha = effectiveFrost * 0.14f),
                    Color.Transparent
                ),
                center = Offset(size.width * 0.22f, size.height * 0.14f),
                radius = maxOf(size.width, size.height) * 0.95f
            )
        )
    }

    // 3. Depth layer: subtle bottom/edge shadow inside the glass so it feels thick & 3D
    if (depth > 0.01f) {
        val depthAlpha = (depth * (0.20f + style.shadeBoost * 0.36f)).coerceIn(0f, 0.56f)
        drawOutline(
            outline,
            brush = Brush.verticalGradient(
                0f to Color.Transparent,
                0.45f to Color.Transparent,
                1f to Color(0xFF05080F).copy(alpha = depthAlpha)
            )
        )
    }

    // 4. Top-to-bottom glossy glass reflection
    if (sheen > 0.005f) {
        drawOutline(
            outline,
            brush = Brush.verticalGradient(
                0f to Color.White.copy(alpha = sheen * 0.85f),
                0.28f to Color.White.copy(alpha = sheen * 0.22f),
                0.62f to Color.Transparent,
                1f to Color.White.copy(alpha = sheen * 0.32f)
            )
        )
    }
}

private fun DrawScope.drawLiquidGlassRim(shape: Shape, isCollapsed: Boolean) {
    val outline = shape.createOutline(size, layoutDirection, this)
    val style = LiquidGlass.activeBlurType()
    val edge = (LiquidGlass.rim * style.innerRimScale).coerceIn(0f, 1f)
    if (edge <= 0.01f) return
    val depth = LiquidGlass.depth

    // Soft inner halo right inside the edge (gets thicker slightly with depth)
    val haloWidth = (if (isCollapsed) 2.0f else 2.8f) + depth * 2.2f
    drawOutline(
        outline,
        color = Color.White.copy(alpha = edge * (0.10f + depth * 0.10f)),
        style = Stroke(width = haloWidth.dp.toPx())
    )

    // Inner depth edge shadow so thick glass reads cleanly on light or bright wallpapers
    drawOutline(
        outline,
        color = Color.Black.copy(alpha = (0.06f + depth * 0.14f) * edge),
        style = Stroke(width = (0.75f + depth * 0.65f).dp.toPx())
    )

    // Razor-sharp chromatic specular rim (bright top-left & bottom-right, delicate middle)
    val rimBrush = Brush.linearGradient(
        0f to GlassHighlightCool.copy(alpha = edge * 0.98f),
        0.26f to Color.White.copy(alpha = edge * 0.38f),
        0.54f to Color.White.copy(alpha = edge * 0.12f),
        0.78f to Color.White.copy(alpha = edge * 0.42f),
        1f to GlassHighlightWarm.copy(alpha = edge * 0.88f),
        start = Offset.Zero,
        end = Offset(size.width, size.height)
    )
    drawOutline(
        outline,
        brush = rimBrush,
        style = Stroke(width = if (isCollapsed) 1.25.dp.toPx() else 1.45.dp.toPx())
    )
}

/** Dedicated Island Theme screen opened from Settings -> Island Theme. */
@Composable
internal fun IslandThemeScreen() {
    Column(
        modifier = Modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        LiquidGlassCard()
    }
}

@Composable
internal fun LiquidGlassCard() {
    val context = LocalContext.current
    LaunchedEffect(Unit) { LiquidGlass.load(context) }

    fun update(block: LiquidGlass.() -> Unit) {
        LiquidGlass.block()
        LiquidGlass.save(context)
    }

    SettingsCard {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(
                    modifier = Modifier.weight(1f),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .size(34.dp)
                            .clip(RoundedCornerShape(10.dp))
                            .background(MaterialTheme.colorScheme.primary.copy(alpha = 0.14f)),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.AutoAwesome,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.size(18.dp)
                        )
                    }
                    Column {
                        Text(
                            text = "লিকুইড গ্লাস থিম",
                            style = MaterialTheme.typography.titleSmall,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        Text(
                            text = "চালু করলে পিল, বাবল ও বড় কার্ড সবই গ্লাস হবে",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
                Switch(
                    checked = LiquidGlass.on,
                    onCheckedChange = { checked -> update { on = checked } }
                )
            }

            // Live mini preview over a colourful wallpaper gradient
            LiquidGlassPreview()

            AnimatedVisibility(visible = LiquidGlass.on) {
                Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    // Quick Theme Presets
                    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        Text(
                            text = "রেডি প্রিসেট",
                            style = MaterialTheme.typography.bodyMedium,
                            fontWeight = FontWeight.SemiBold,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .horizontalScroll(rememberScrollState()),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            LIQUID_GLASS_PRESETS.forEach { presetItem ->
                                val selected = LiquidGlass.preset == presetItem.id
                                Surface(
                                    shape = RoundedCornerShape(12.dp),
                                    color = if (selected) MaterialTheme.colorScheme.primary
                                    else MaterialTheme.colorScheme.surfaceContainerHigh,
                                    modifier = Modifier
                                        .clip(RoundedCornerShape(12.dp))
                                        .clickable { update { applyPreset(presetItem) } }
                                ) {
                                    Text(
                                        text = presetItem.label,
                                        style = MaterialTheme.typography.labelMedium,
                                        fontWeight = FontWeight.SemiBold,
                                        color = if (selected) MaterialTheme.colorScheme.onPrimary
                                        else MaterialTheme.colorScheme.onSurface,
                                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 7.dp)
                                    )
                                }
                            }
                        }
                    }

                    // Blur / Glass Type selector
                    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.BlurOn,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.primary,
                                modifier = Modifier.size(18.dp)
                            )
                            Text(
                                text = "ব্লার / গ্লাস টাইপ",
                                style = MaterialTheme.typography.bodyMedium,
                                fontWeight = FontWeight.SemiBold,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                        }
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .horizontalScroll(rememberScrollState()),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            GLASS_BLUR_TYPES.forEach { typeItem ->
                                val selected = LiquidGlass.blurType == typeItem.id
                                Surface(
                                    shape = RoundedCornerShape(12.dp),
                                    color = if (selected) MaterialTheme.colorScheme.secondaryContainer
                                    else MaterialTheme.colorScheme.surfaceContainerHigh,
                                    modifier = Modifier
                                        .clip(RoundedCornerShape(12.dp))
                                        .clickable { update { preset = "custom"; blurType = typeItem.id } }
                                ) {
                                    Text(
                                        text = typeItem.label,
                                        style = MaterialTheme.typography.labelMedium,
                                        fontWeight = FontWeight.SemiBold,
                                        color = if (selected) MaterialTheme.colorScheme.onSecondaryContainer
                                        else MaterialTheme.colorScheme.onSurface,
                                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 7.dp)
                                    )
                                }
                            }
                        }
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "ছোট পিল ও বাবলেও গ্লাস",
                                style = MaterialTheme.typography.bodyMedium,
                                fontWeight = FontWeight.SemiBold,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                            Text(
                                text = "চালু থাকলে ভিডিওর মতো উপরের ছোট পিলও গ্লাস হবে",
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                        Switch(
                            checked = LiquidGlass.applyToPill,
                            onCheckedChange = { checked -> update { applyToPill = checked } }
                        )
                    }

                    // Depth slider (Gaarho / Haalka)
                    GlassCustomSlider(
                        label = "ডেপথ ইফেক্ট (Depth)",
                        hint = "বাড়ালে ব্লার ও গভীরতা গাঢ় হবে, কমালে হালকা কাচের মতো থাকবে",
                        valueText = "${(LiquidGlass.depth * 100f).roundToInt()}%",
                        value = LiquidGlass.depth,
                        range = 0f..1f
                    ) { v -> update { preset = "custom"; depth = v } }

                    GlassCustomSlider(
                        label = "স্বচ্ছতা (Transparency)",
                        hint = "বাড়ালে পেছনের ছবি বেশি দেখা যাবে, কমালে গাঢ় হবে",
                        valueText = "${(LiquidGlass.clear * 100f).roundToInt()}%",
                        value = LiquidGlass.clear,
                        range = 0.15f..0.90f
                    ) { v -> update { preset = "custom"; clear = v } }

                    GlassCustomSlider(
                        label = "ফ্রস্ট / কুয়াশা আভা (Frost)",
                        hint = "বাড়ালে কাচের ভেতরে নরম সাদা আভা বাড়বে",
                        valueText = "${(LiquidGlass.frost * 100f).roundToInt()}%",
                        value = LiquidGlass.frost,
                        range = 0f..0.65f
                    ) { v -> update { preset = "custom"; frost = v } }

                    GlassCustomSlider(
                        label = "কিনারার উজ্জ্বলতা (Rim Light)",
                        hint = "বাড়ালে চারপাশের সাদা চিকন বর্ডার বেশি ঝকঝক করবে",
                        valueText = "${(LiquidGlass.rim * 100f).roundToInt()}%",
                        value = LiquidGlass.rim,
                        range = 0f..1f
                    ) { v -> update { preset = "custom"; rim = v } }

                    GlassCustomSlider(
                        label = "আলোর ঝলক (Sheen)",
                        hint = "বাড়ালে উপরের দিকে কাচের চকচকে ভাব বাড়বে",
                        valueText = "${(LiquidGlass.sheen * 100f).roundToInt()}%",
                        value = LiquidGlass.sheen,
                        range = 0f..0.75f
                    ) { v -> update { preset = "custom"; sheen = v } }

                    GlassCustomSlider(
                        label = "কাচের রঙ (Tint Hue)",
                        hint = "বাড়ালে কাচের হালকা আভার রঙ বদলাবে",
                        valueText = "${LiquidGlass.hue.roundToInt()}°",
                        value = LiquidGlass.hue,
                        range = 0f..360f
                    ) { v -> update { preset = "custom"; hue = v } }

                    GlassCustomSlider(
                        label = "রঙের গাঢ়তা (Tint Strength)",
                        hint = "বাড়ালে বাছা রঙের আভা বেশি ফুটবে, ০% মানে খাঁটি স্বচ্ছ",
                        valueText = "${(LiquidGlass.tint * 100f).roundToInt()}%",
                        value = LiquidGlass.tint,
                        range = 0f..0.40f
                    ) { v -> update { preset = "custom"; tint = v } }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.End
                    ) {
                        TextButton(onClick = { update { resetDefaults() } }) {
                            Icon(
                                imageVector = Icons.Rounded.Refresh,
                                contentDescription = null,
                                modifier = Modifier.size(16.dp)
                            )
                            Spacer(Modifier.width(4.dp))
                            Text("ডিফল্টে রিসেট")
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun LiquidGlassPreview() {
    val pillShape = RoundedCornerShape(50)
    val cardShape = RoundedCornerShape(24.dp)
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .height(152.dp)
            .clip(RoundedCornerShape(18.dp))
            .background(
                Brush.linearGradient(
                    colors = listOf(
                        Color(0xFF2563EB),
                        Color(0xFFEC4899),
                        Color(0xFFF59E0B),
                        Color(0xFF38BDF8)
                    ),
                    start = Offset.Zero,
                    end = Offset(900f, 420f)
                )
            )
            .padding(horizontal = 16.dp, vertical = 14.dp)
    ) {
        Column(
            modifier = Modifier.fillMaxWidth(),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            // Mini collapsed pill preview
            val pillFill = LiquidGlass.surfaceColor(Color.Black, isCollapsed = true)
                .copy(alpha = LiquidGlass.surfaceAlpha(0.95f, isCollapsed = true))
            Row(
                modifier = Modifier
                    .height(26.dp)
                    .clip(pillShape)
                    .background(pillFill, pillShape)
                    .liquidGlassSurface(shape = pillShape, isCollapsed = true)
                    .padding(horizontal = 12.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Box(
                    modifier = Modifier
                        .size(12.dp)
                        .clip(CircleShape)
                        .background(Color.White.copy(alpha = 0.25f))
                )
                Box(
                    modifier = Modifier
                        .size(10.dp)
                        .clip(CircleShape)
                        .background(Color.Black)
                )
                Text(
                    text = "04:04",
                    color = Color.White,
                    fontSize = 10.sp,
                    fontWeight = FontWeight.SemiBold
                )
            }

            // Mini expanded card preview
            val cardFill = LiquidGlass.surfaceColor(Color.Black, isCollapsed = false)
                .copy(alpha = LiquidGlass.surfaceAlpha(0.95f, isCollapsed = false))
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(cardShape)
                    .background(cardFill, cardShape)
                    .liquidGlassSurface(shape = cardShape, isCollapsed = false)
                    .padding(horizontal = 14.dp, vertical = 12.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .size(30.dp)
                                .clip(RoundedCornerShape(9.dp))
                                .background(Color.White.copy(alpha = 0.20f)),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.MusicNote,
                                contentDescription = null,
                                tint = Color.White,
                                modifier = Modifier.size(16.dp)
                            )
                        }
                        Column {
                            Text(
                                text = "Liquid Glass",
                                color = Color.White,
                                fontSize = 12.sp,
                                fontWeight = FontWeight.Bold
                            )
                            Text(
                                text = if (LiquidGlass.on) "${LiquidGlass.activeBlurType().label} • ${(LiquidGlass.depth * 100f).roundToInt()}%"
                                else "বন্ধ (সাধারণ থিম)",
                                color = Color.White.copy(alpha = 0.80f),
                                fontSize = 10.sp
                            )
                        }
                    }
                    Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        Icon(
                            imageVector = Icons.Rounded.SkipPrevious,
                            contentDescription = null,
                            tint = Color.White,
                            modifier = Modifier.size(18.dp)
                        )
                        Icon(
                            imageVector = Icons.Rounded.Pause,
                            contentDescription = null,
                            tint = Color.White,
                            modifier = Modifier.size(18.dp)
                        )
                        Icon(
                            imageVector = Icons.Rounded.SkipNext,
                            contentDescription = null,
                            tint = Color.White,
                            modifier = Modifier.size(18.dp)
                        )
                    }
                }
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(3.dp)
                        .clip(RoundedCornerShape(50))
                        .background(Color.White.copy(alpha = 0.28f))
                ) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth(0.45f)
                            .height(3.dp)
                            .clip(RoundedCornerShape(50))
                            .background(Color.White)
                    )
                }
            }
        }
    }
}

@Composable
private fun GlassCustomSlider(
    label: String,
    hint: String,
    valueText: String,
    value: Float,
    range: ClosedFloatingPointRange<Float>,
    onChange: (Float) -> Unit
) {
    Column(modifier = Modifier.fillMaxWidth()) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = label,
                style = MaterialTheme.typography.bodyMedium,
                fontWeight = FontWeight.SemiBold,
                color = MaterialTheme.colorScheme.onSurface
            )
            Text(
                text = valueText,
                style = MaterialTheme.typography.labelMedium,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.primary
            )
        }
        Text(
            text = hint,
            style = MaterialTheme.typography.labelSmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
        Slider(
            value = value,
            onValueChange = onChange,
            valueRange = range
        )
    }
}