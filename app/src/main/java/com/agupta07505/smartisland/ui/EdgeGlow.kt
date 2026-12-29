package com.agupta07505.smartisland.ui

import android.content.Context
import android.graphics.Matrix
import android.graphics.SweepGradient
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.tween
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Card
import androidx.compose.material3.Slider
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.runtime.withFrameNanos
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.composed
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shader
import androidx.compose.ui.graphics.ShaderBrush
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.drawOutline
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.unit.Density
import androidx.compose.ui.unit.dp
import kotlinx.coroutines.delay

private const val PREFS = "premium_anim"

private fun glowPrefs(context: Context) = context.getSharedPreferences(PREFS, Context.MODE_PRIVATE)

private val googleColors = listOf(Color(0xFF4285F4), Color(0xFFC58BFF), Color.White, Color(0xFFFBBC05), Color(0xFF34A853))
private val siriColors = listOf(Color(0xFF2EC5FF), Color(0xFF8B5CFF), Color.White, Color(0xFFFF4F9A), Color(0xFFFF9D4D))

/**
 * Light around the island whenever it changes size. Drawn only; never moves or resizes anything.
 * Settings: speed (seconds per turn), border (dp), and skipTiny (no light when the pill shrinks to its tiny closed size).
 */
internal fun Modifier.premiumEdgeGlow(shape: (Density) -> Shape): Modifier = composed {
    val context = LocalContext.current
    val density = LocalDensity.current
    var changes by remember { mutableIntStateOf(0) }
    var lastTiny by remember { mutableStateOf(false) }
    var siri by remember { mutableStateOf(false) }
    var phase by remember { mutableFloatStateOf(0f) }
    var borderDp by remember { mutableFloatStateOf(3f) }
    var intensity by remember { mutableFloatStateOf(1f) }
    val strength = remember { Animatable(0f) }

    LaunchedEffect(changes) {
        // The first measurement is the island appearing, not a change.
        if (changes < 2) return@LaunchedEffect
        val prefs = glowPrefs(context)
        if (!prefs.getBoolean("enabled", true)) {
            strength.snapTo(0f)
            return@LaunchedEffect
        }
        if (lastTiny && prefs.getBoolean("skipTiny", true)) {
            strength.snapTo(0f)
            return@LaunchedEffect
        }
        siri = prefs.getBoolean("siri", false)
        borderDp = prefs.getFloat("border", 3f)
        intensity = prefs.getFloat("glow", 1f)
        strength.snapTo(1f)
        delay(1200)
        strength.animateTo(0f, tween(900))
    }

    val running = strength.value > 0f
    LaunchedEffect(running) {
        while (running) withFrameNanos {
            val periodMs = (glowPrefs(context).getFloat("speed", 2.4f) * 1000f).toLong().coerceAtLeast(300L)
            phase = (it / 1_000_000L % periodMs) / periodMs.toFloat()
        }
    }

    onSizeChanged { px ->
        lastTiny = px.width < 130 * density.density && px.height < 40 * density.density
        changes++
    }.drawWithContent {
        drawContent()
        val a = strength.value
        if (a <= 0f) return@drawWithContent
        val colors = if (siri) siriColors else googleColors
        val ring = (listOf(Color.Transparent) + colors + Color.Transparent).map { it.toArgb() }.toIntArray()
        val brush = object : ShaderBrush() {
            override fun createShader(size: Size): Shader =
                SweepGradient(size.width / 2f, size.height / 2f, ring, null).apply {
                    setLocalMatrix(Matrix().apply { setRotate(phase * 360f, size.width / 2f, size.height / 2f) })
                }
        }
        val outline = shape(this).createOutline(size, layoutDirection, this)
        val x = size.width * (phase * 2f - 0.5f)
        drawOutline(
            outline,
            Brush.linearGradient(
                listOf(Color.Transparent, colors[0], colors[1], colors[3], Color.Transparent),
                start = Offset(x - size.width / 2f, 0f),
                end = Offset(x + size.width / 2f, size.height)
            ),
            alpha = (0.18f * a * intensity).coerceIn(0f, 1f)
        )
        drawOutline(outline, brush, alpha = (0.35f * a * intensity).coerceIn(0f, 1f), style = Stroke((borderDp + 7f).dp.toPx()))
        drawOutline(outline, brush, alpha = (a * intensity).coerceIn(0f, 1f), style = Stroke(borderDp.dp.toPx()))
    }
}

@Composable
private fun SliderRow(label: String, value: Float, range: ClosedFloatingPointRange<Float>, onChange: (Float) -> Unit) {
    Column(Modifier.fillMaxWidth().padding(top = 8.dp)) {
        Text(label)
        Slider(value = value, onValueChange = onChange, valueRange = range)
    }
}

@Composable
internal fun PremiumAnimationCard() {
    val prefs = glowPrefs(LocalContext.current)
    var enabled by remember { mutableStateOf(prefs.getBoolean("enabled", true)) }
    var siri by remember { mutableStateOf(prefs.getBoolean("siri", false)) }
    var skipTiny by remember { mutableStateOf(prefs.getBoolean("skipTiny", true)) }
    var speed by remember { mutableFloatStateOf(prefs.getFloat("speed", 2.4f)) }
    var border by remember { mutableFloatStateOf(prefs.getFloat("border", 3f)) }
    var glow by remember { mutableFloatStateOf(prefs.getFloat("glow", 1f)) }

    Card(Modifier.fillMaxWidth().padding(vertical = 8.dp)) {
        Column(Modifier.padding(16.dp)) {
            Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                Text("Premium animation", Modifier.weight(1f))
                Switch(enabled, { enabled = it; prefs.edit().putBoolean("enabled", it).apply() })
            }
            Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                Text("Siri colors (off = Google)", Modifier.weight(1f))
                Switch(siri, { siri = it; prefs.edit().putBoolean("siri", it).apply() }, enabled = enabled)
            }
            Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                Text("ছোট পিল বন্ধ হওয়ার সময় আলো বন্ধ", Modifier.weight(1f))
                Switch(skipTiny, { skipTiny = it; prefs.edit().putBoolean("skipTiny", it).apply() }, enabled = enabled)
            }
            SliderRow("ঘোরার গতি: ${"%.1f".format(speed)} সেকেন্ড", speed, 0.5f..4f) {
                speed = it
                prefs.edit().putFloat("speed", it).apply()
            }
            SliderRow("আলোর উজ্জ্বলতা: ${"%.1f".format(glow)}x", glow, 0.3f..2f) {
                glow = it
                prefs.edit().putFloat("glow", it).apply()
            }
            SliderRow("বর্ডারের মোটা: ${"%.0f".format(border)} dp", border, 1f..10f) {
                border = it
                prefs.edit().putFloat("border", it).apply()
            }
        }
    }
}
