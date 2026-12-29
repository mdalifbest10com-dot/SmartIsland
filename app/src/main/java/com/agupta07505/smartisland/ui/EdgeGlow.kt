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
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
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
import androidx.compose.ui.unit.dp
import kotlinx.coroutines.delay

private fun glowPrefs(context: Context) = context.getSharedPreferences("premium_anim", Context.MODE_PRIVATE)

private val googleColors = listOf(Color(0xFF4285F4), Color(0xFFC58BFF), Color.White, Color(0xFFFBBC05), Color(0xFF34A853))
private val siriColors = listOf(Color(0xFF2EC5FF), Color(0xFF8B5CFF), Color.White, Color(0xFFFF4F9A), Color(0xFFFF9D4D))

/** Light around the island whenever it changes size; drawn only, never moves or resizes anything. */
internal fun Modifier.premiumEdgeGlow(shape: (androidx.compose.ui.unit.Density) -> Shape): Modifier = composed {
    val context = LocalContext.current
    var changes by remember { mutableIntStateOf(0) }
    var siri by remember { mutableStateOf(false) }
    var phase by remember { mutableFloatStateOf(0f) }
    val strength = remember { Animatable(0f) }

    LaunchedEffect(changes) {
        // The first measurement is the island appearing, not a change.
        if (changes < 2) return@LaunchedEffect
        val prefs = glowPrefs(context)
        if (!prefs.getBoolean("enabled", true)) {
            strength.snapTo(0f)
            return@LaunchedEffect
        }
        siri = prefs.getBoolean("siri", false)
        strength.snapTo(1f)
        delay(1200)
        strength.animateTo(0f, tween(900))
    }
    val running = strength.value > 0f
    LaunchedEffect(running) {
        while (running) withFrameNanos { phase = (it / 1_000_000L % 2400L) / 2400f }
    }

    onSizeChanged { changes++ }.drawWithContent {
        drawContent()
        val a = strength.value
        if (a <= 0f) return@drawWithContent
        val colors = if (siri) siriColors else googleColors
        val ring = (listOf(Color.Transparent) + colors + Color.Transparent).map { it.toArgb() }.toIntArray()
        val brush = object : ShaderBrush() {
            override fun createShader(size: androidx.compose.ui.geometry.Size): Shader =
                SweepGradient(size.width / 2f, size.height / 2f, ring, null).apply {
                    setLocalMatrix(Matrix().apply { setRotate(phase * 360f, size.width / 2f, size.height / 2f) })
                }
        }
        val outline = shape(this).createOutline(size, layoutDirection, this)
        // soft wave passing through
        val x = size.width * (phase * 2f - 0.5f)
        drawOutline(
            outline,
            Brush.linearGradient(
                listOf(Color.Transparent, colors[0], colors[1], colors[3], Color.Transparent),
                start = Offset(x - size.width / 2f, 0f),
                end = Offset(x + size.width / 2f, size.height)
            ),
            alpha = 0.18f * a
        )
        drawOutline(outline, brush, alpha = 0.35f * a, style = Stroke(10.dp.toPx()))
        drawOutline(outline, brush, alpha = a, style = Stroke(3.dp.toPx()))
    }
}

@androidx.compose.runtime.Composable
internal fun PremiumAnimationCard() {
    val prefs = glowPrefs(LocalContext.current)
    var enabled by remember { mutableStateOf(prefs.getBoolean("enabled", true)) }
    var siri by remember { mutableStateOf(prefs.getBoolean("siri", false)) }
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
        }
    }
}
