/*
 * Smart Island (2026)
 * © Animesh Gupta — github.com/agupta07505
 * Licensed under the GNU GPL v3 License
 * Do not remove or alter this notice. - Per GPL-3.0 Section 4 & Section 5
 */

package com.agupta07505.smartisland.ui.hyperlab

import androidx.compose.foundation.background
import androidx.compose.foundation.basicMarquee
import androidx.compose.foundation.border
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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.BlurOn
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.ContentCopy
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.MusicNote
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.Science
import androidx.compose.material.icons.rounded.Shield
import androidx.compose.material.icons.rounded.TextFields
import androidx.compose.material.icons.rounded.Tune
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Slider
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.agupta07505.smartisland.ui.glass.Switch
import java.util.Locale
import kotlin.math.roundToInt

private data class HyperLabTab(val label: String, val icon: ImageVector)

private val HYPER_LAB_TABS = listOf(
    HyperLabTab("Glass", Icons.Rounded.BlurOn),
    HyperLabTab("Templates", Icons.Rounded.Tune),
    HyperLabTab("Rules", Icons.Rounded.Shield),
    HyperLabTab("Text & Privacy", Icons.Rounded.TextFields)
)

private val ACCENT_PRESETS = listOf(
    "#0A84FF",
    "#34C759",
    "#FF6900",
    "#BF5AF2",
    "#FF375F",
    "#32ADE6"
)

@Composable
internal fun HyperLabScreen() {
    val context = LocalContext.current
    LaunchedEffect(context) { HyperLab.loadOnce(context) }

    var selectedTab by remember { mutableIntStateOf(0) }
    val save = {
        HyperLab.save(context)
        HyperLab.syncGlassToOverlay(context)
    }

    Column(
        modifier = Modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        // Master Toggle Hero Card
        Surface(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(24.dp),
            color = if (HyperLab.enabled) {
                HyperLab.accentColor().copy(alpha = 0.14f)
            } else {
                MaterialTheme.colorScheme.surfaceContainerHigh
            }
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 18.dp, vertical = 16.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Box(
                    modifier = Modifier
                        .size(44.dp)
                        .clip(CircleShape)
                        .background(HyperLab.accentColor().copy(alpha = 0.18f)),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Science,
                        contentDescription = null,
                        tint = HyperLab.accentColor()
                    )
                }
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "Hyper Lab",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.SemiBold,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    Text(
                        text = if (HyperLab.enabled) {
                            "Active · ${HyperLab.glassMode.label} · ${HyperLab.cardTemplate.label}"
                        } else {
                            "Separate sector · Safe for Redmi Note 13 4G (no root)"
                        },
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                Switch(
                    checked = HyperLab.enabled,
                    onCheckedChange = {
                        HyperLab.enabled = it
                        save()
                    }
                )
            }
        }

        // Live Preview Card
        HyperLabPreviewCard()

        // Tab Strip
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .horizontalScroll(rememberScrollState()),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            HYPER_LAB_TABS.forEachIndexed { index, tab ->
                val active = selectedTab == index
                Row(
                    modifier = Modifier
                        .clip(CircleShape)
                        .background(
                            if (active) HyperLab.accentColor()
                            else MaterialTheme.colorScheme.surfaceContainerHigh
                        )
                        .clickable { selectedTab = index }
                        .padding(horizontal = 14.dp, vertical = 9.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Icon(
                        imageVector = tab.icon,
                        contentDescription = null,
                        modifier = Modifier.size(16.dp),
                        tint = if (active) Color.White else MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Text(
                        text = tab.label,
                        style = MaterialTheme.typography.labelLarge,
                        fontWeight = FontWeight.Medium,
                        color = if (active) Color.White else MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
        }

        when (selectedTab) {
            0 -> GlassAndStyleTab(onChanged = save)
            1 -> TemplatesAndDisplayTab(onChanged = save)
            2 -> SmartRulesTab(onChanged = save)
            else -> TextAndPrivacyTab(onChanged = save)
        }

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.End
        ) {
            TextButton(
                onClick = { HyperLab.resetDefaults(context) }
            ) {
                Icon(
                    imageVector = Icons.Rounded.Refresh,
                    contentDescription = null,
                    modifier = Modifier.size(16.dp)
                )
                Spacer(modifier = Modifier.size(6.dp))
                Text("Reset Hyper Lab")
            }
        }
    }
}

@Composable
private fun HyperLabPreviewCard() {
    val accent = HyperLab.accentColor()
    val shape = RoundedCornerShape(28.dp)
    val bgBrush = when (HyperLab.glassMode) {
        HyperGlassMode.DEFAULT -> Brush.linearGradient(listOf(Color(0xFF101114), Color(0xFF101114)))
        HyperGlassMode.SOFT -> Brush.linearGradient(
            listOf(Color(0xCC1E222B), Color(0xBB14171D))
        )
        HyperGlassMode.HIGHLIGHT -> Brush.linearGradient(
            listOf(Color(0xD9252B36), accent.copy(alpha = 0.24f))
        )
        HyperGlassMode.FROSTED -> Brush.linearGradient(
            listOf(Color(0xCC2C3340), Color(0xCC1F252F))
        )
        HyperGlassMode.LIQUID -> Brush.linearGradient(
            listOf(accent.copy(alpha = 0.34f), Color(0xCC171B24), Color(0xCC10131A))
        )
    }
    val sampleTitle = if (HyperLab.lockscreenPrivacy) {
        "Messages"
    } else if (HyperLab.expressionEnabled) {
        HyperLabEngine.formatExpression(
            template = HyperLab.expressionTemplate,
            title = "Smart Island",
            subtitle = "Your OTP code is 482910 — valid for 5 min",
            progress = 72,
            pkg = "com.example.bank",
            channelId = "otp_alerts"
        ).ifBlank { "Smart Island Preview" }
    } else {
        "Hyper Lab Live Preview — Glass & Motion"
    }
    val sampleBody = if (HyperLab.lockscreenPrivacy) {
        HyperLab.privacyMaskText.ifBlank { "New Notification" }
    } else {
        val otp = HyperLabEngine.extractOtp("Your OTP code is 482910")
        if (otp != null) "Detected OTP: $otp · 72% complete" else "Active material: ${HyperLab.glassMode.label}"
    }

    Box(
        modifier = Modifier
            .fillMaxWidth()
            .clip(shape)
            .background(bgBrush)
            .then(
                when (HyperLab.outlineMode) {
                    HyperOutlineMode.FORCE_HIDE -> Modifier
                    HyperOutlineMode.FOLLOW -> Modifier.border(
                        width = 0.8.dp,
                        color = Color.White.copy(alpha = 0.14f),
                        shape = shape
                    )
                    HyperOutlineMode.FORCE_SHOW -> Modifier.border(
                        width = HyperLab.outlineWidthDp.dp,
                        brush = Brush.linearGradient(
                            listOf(
                                accent.copy(alpha = HyperLab.outlineAlpha),
                                Color.White.copy(alpha = HyperLab.outlineAlpha * 0.65f)
                            )
                        ),
                        shape = shape
                    )
                }
            )
            .padding(16.dp)
    ) {
        Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Box(
                    modifier = Modifier
                        .size(if (HyperLab.cardTemplate == HyperCardTemplate.COVER_TWO_LINE) 48.dp else 38.dp)
                        .clip(RoundedCornerShape(14.dp))
                        .background(accent.copy(alpha = 0.25f)),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = when {
                            HyperLab.lockscreenPrivacy -> Icons.Rounded.Lock
                            HyperLab.cardTemplate == HyperCardTemplate.COVER_TWO_LINE -> Icons.Rounded.MusicNote
                            else -> Icons.Rounded.AutoAwesome
                        },
                        contentDescription = null,
                        tint = Color.White,
                        modifier = Modifier.size(20.dp)
                    )
                }
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = sampleTitle,
                        color = Color.White,
                        fontWeight = FontWeight.SemiBold,
                        fontSize = 14.sp,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        modifier = if (HyperLab.marqueeScroll) Modifier.basicMarquee() else Modifier
                    )
                    Text(
                        text = sampleBody,
                        color = Color.White.copy(alpha = 0.72f),
                        fontSize = 12.sp,
                        maxLines = if (HyperLab.cardTemplate == HyperCardTemplate.COVER_TWO_LINE) 2 else 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
                if (HyperLab.cardTemplate == HyperCardTemplate.RIGHT_ACTION && HyperLab.showOriginalActions) {
                    Box(
                        modifier = Modifier
                            .clip(CircleShape)
                            .background(accent)
                            .padding(horizontal = 12.dp, vertical = 6.dp)
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.ContentCopy,
                                contentDescription = null,
                                tint = Color.White,
                                modifier = Modifier.size(13.dp)
                            )
                            Text("Copy", color = Color.White, fontSize = 11.sp, fontWeight = FontWeight.SemiBold)
                        }
                    }
                }
            }
            if (HyperLab.cardTemplate == HyperCardTemplate.BOTTOM_ACTIONS && HyperLab.showOriginalActions) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    PreviewActionPill(text = "Pause", color = Color.White.copy(alpha = 0.16f), modifier = Modifier.weight(1f))
                    PreviewActionPill(text = "Cancel", color = accent, modifier = Modifier.weight(1f))
                }
            }
        }
    }
}

@Composable
private fun PreviewActionPill(text: String, color: Color, modifier: Modifier = Modifier) {
    Box(
        modifier = modifier
            .height(34.dp)
            .clip(CircleShape)
            .background(color),
        contentAlignment = Alignment.Center
    ) {
        Text(text = text, color = Color.White, fontSize = 12.sp, fontWeight = FontWeight.Medium)
    }
}

@Composable
private fun GlassAndStyleTab(onChanged: () -> Unit) {
    LabCard(title = "Glass Material (No-Root Overlay)") {
        ChipRow(
            items = HyperGlassMode.entries,
            selected = HyperLab.glassMode,
            label = { it.label },
            onSelect = {
                HyperLab.glassMode = it
                onChanged()
            }
        )
        Text(
            text = "Soft, Highlight, Frosted ও Liquid Glass — Redmi Note 13 4G-তে স্মুথ থাকার জন্য রুট ছাড়া সেফ ওভারলে লেয়ার ব্যবহার করে।",
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
    }

    LabCard(title = "Outline & Border Control") {
        ChipRow(
            items = HyperOutlineMode.entries,
            selected = HyperLab.outlineMode,
            label = { it.label },
            onSelect = {
                HyperLab.outlineMode = it
                onChanged()
            }
        )
        if (HyperLab.outlineMode == HyperOutlineMode.FORCE_SHOW) {
            LabSliderRow(
                label = "Border Width",
                valueText = String.format(Locale.US, "%.1f dp", HyperLab.outlineWidthDp),
                value = HyperLab.outlineWidthDp,
                range = 0.6f..3.0f,
                onValueChange = {
                    HyperLab.outlineWidthDp = it
                    onChanged()
                }
            )
            LabSliderRow(
                label = "Glow Opacity",
                valueText = "${(HyperLab.outlineAlpha * 100).roundToInt()}%",
                value = HyperLab.outlineAlpha,
                range = 0.15f..1.0f,
                onValueChange = {
                    HyperLab.outlineAlpha = it
                    onChanged()
                }
            )
        }
    }

    LabCard(title = "Dynamic Accent Color") {
        LabToggleRow(
            title = "Extract from Icon / Album Art",
            subtitle = "Use notification colors automatically when available",
            checked = HyperLab.dynamicAccent,
            onCheckedChange = {
                HyperLab.dynamicAccent = it
                onChanged()
            }
        )
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            ACCENT_PRESETS.forEach { hex ->
                val color = Color(0xFF000000L or hex.removePrefix("#").toLong(16))
                val selected = HyperLab.customAccentHex.equals(hex, ignoreCase = true)
                Box(
                    modifier = Modifier
                        .size(30.dp)
                        .clip(CircleShape)
                        .background(color)
                        .border(
                            width = if (selected) 2.5.dp else 0.dp,
                            color = if (selected) MaterialTheme.colorScheme.onSurface else Color.Transparent,
                            shape = CircleShape
                        )
                        .clickable {
                            HyperLab.customAccentHex = hex
                            onChanged()
                        },
                    contentAlignment = Alignment.Center
                ) {
                    if (selected) {
                        Icon(
                            imageVector = Icons.Rounded.CheckCircle,
                            contentDescription = null,
                            tint = Color.White,
                            modifier = Modifier.size(16.dp)
                        )
                    }
                }
            }
        }
        OutlinedTextField(
            value = HyperLab.customAccentHex,
            onValueChange = {
                HyperLab.customAccentHex = it
                onChanged()
            },
            label = { Text("Custom HEX Color") },
            singleLine = true,
            modifier = Modifier.fillMaxWidth()
        )
    }
}

@Composable
private fun TemplatesAndDisplayTab(onChanged: () -> Unit) {
    LabCard(title = "Expanded Card Templates") {
        HyperCardTemplate.entries.forEach { template ->
            val selected = HyperLab.cardTemplate == template
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(16.dp))
                    .background(
                        if (selected) HyperLab.accentColor().copy(alpha = 0.14f)
                        else MaterialTheme.colorScheme.surfaceContainerLow
                    )
                    .clickable {
                        HyperLab.cardTemplate = template
                        onChanged()
                    }
                    .padding(horizontal = 14.dp, vertical = 12.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = template.label,
                        style = MaterialTheme.typography.bodyMedium,
                        fontWeight = FontWeight.SemiBold,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    Text(
                        text = template.summary,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                if (selected) {
                    Icon(
                        imageVector = Icons.Rounded.CheckCircle,
                        contentDescription = null,
                        tint = HyperLab.accentColor()
                    )
                }
            }
        }
    }

    LabCard(title = "Display & Action Buttons") {
        LabToggleRow(
            title = "Marquee Text Scrolling",
            subtitle = "Scroll long titles smoothly inside the island",
            checked = HyperLab.marqueeScroll,
            onCheckedChange = {
                HyperLab.marqueeScroll = it
                onChanged()
            }
        )
        LabToggleRow(
            title = "Original Action Buttons",
            subtitle = "Show Pause / Resume / Cancel / Reply directly on expanded cards",
            checked = HyperLab.showOriginalActions,
            onCheckedChange = {
                HyperLab.showOriginalActions = it
                onChanged()
            }
        )
        LabSliderRow(
            label = "Auto-Dismiss Timeout",
            valueText = "${HyperLab.autoDismissSec}s",
            value = HyperLab.autoDismissSec.toFloat(),
            range = 2f..15f,
            onValueChange = {
                HyperLab.autoDismissSec = it.roundToInt()
                onChanged()
            }
        )
    }
}

@Composable
private fun SmartRulesTab(onChanged: () -> Unit) {
    LabCard(title = "Priority Context Rules (DND → Fullscreen → Landscape)") {
        Text(
            text = "Do Not Disturb",
            style = MaterialTheme.typography.labelLarge,
            color = MaterialTheme.colorScheme.onSurface
        )
        ChipRow(
            items = HyperContextAction.entries,
            selected = HyperLab.dndAction,
            label = { it.label },
            onSelect = {
                HyperLab.dndAction = it
                onChanged()
            }
        )
        Text(
            text = "Fullscreen Games / Video",
            style = MaterialTheme.typography.labelLarge,
            color = MaterialTheme.colorScheme.onSurface
        )
        ChipRow(
            items = HyperContextAction.entries,
            selected = HyperLab.fullscreenAction,
            label = { it.label },
            onSelect = {
                HyperLab.fullscreenAction = it
                onChanged()
            }
        )
        Text(
            text = "Landscape Mode",
            style = MaterialTheme.typography.labelLarge,
            color = MaterialTheme.colorScheme.onSurface
        )
        ChipRow(
            items = HyperContextAction.entries,
            selected = HyperLab.landscapeAction,
            label = { it.label },
            onSelect = {
                HyperLab.landscapeAction = it
                onChanged()
            }
        )
    }

    LabCard(title = "Keyword & Channel Filters") {
        OutlinedTextField(
            value = HyperLab.keywordBlacklist,
            onValueChange = {
                HyperLab.keywordBlacklist = it
                onChanged()
            },
            label = { Text("Blacklist keywords (comma separated)") },
            placeholder = { Text("promo, offer, backup") },
            modifier = Modifier.fillMaxWidth()
        )
        OutlinedTextField(
            value = HyperLab.keywordWhitelist,
            onValueChange = {
                HyperLab.keywordWhitelist = it
                onChanged()
            },
            label = { Text("Whitelist keywords (optional)") },
            placeholder = { Text("otp, call, message") },
            modifier = Modifier.fillMaxWidth()
        )
        OutlinedTextField(
            value = HyperLab.blockedChannels,
            onValueChange = {
                HyperLab.blockedChannels = it
                onChanged()
            },
            label = { Text("Blocked notification channel IDs") },
            placeholder = { Text("silent_updates, marketing") },
            modifier = Modifier.fillMaxWidth()
        )
    }
}

@Composable
private fun TextAndPrivacyTab(onChanged: () -> Unit) {
    LabCard(title = "Text Expressions & Smart OTP") {
        LabToggleRow(
            title = "Custom Text Expression",
            subtitle = "Use \${title}, \${subtitle}, \${progress_text}, \${pkg}, \${channel_id}",
            checked = HyperLab.expressionEnabled,
            onCheckedChange = {
                HyperLab.expressionEnabled = it
                onChanged()
            }
        )
        if (HyperLab.expressionEnabled) {
            OutlinedTextField(
                value = HyperLab.expressionTemplate,
                onValueChange = {
                    HyperLab.expressionTemplate = it
                    onChanged()
                },
                label = { Text("Display Template") },
                singleLine = true,
                modifier = Modifier.fillMaxWidth()
            )
        }
        LabToggleRow(
            title = "Smart OTP Extraction",
            subtitle = "Detect 4–8 digit verification codes automatically",
            checked = HyperLab.otpExtractEnabled,
            onCheckedChange = {
                HyperLab.otpExtractEnabled = it
                onChanged()
            }
        )
    }

    LabCard(title = "Lockscreen Privacy") {
        LabToggleRow(
            title = "Mask Sensitive Content",
            subtitle = "Hide message & OTP text while screen is locked",
            checked = HyperLab.lockscreenPrivacy,
            onCheckedChange = {
                HyperLab.lockscreenPrivacy = it
                onChanged()
            }
        )
        if (HyperLab.lockscreenPrivacy) {
            OutlinedTextField(
                value = HyperLab.privacyMaskText,
                onValueChange = {
                    HyperLab.privacyMaskText = it
                    onChanged()
                },
                label = { Text("Locked Placeholder Text") },
                singleLine = true,
                modifier = Modifier.fillMaxWidth()
            )
        }
    }
}

@Composable
private fun LabCard(
    title: String,
    content: @Composable () -> Unit
) {
    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(22.dp),
        color = MaterialTheme.colorScheme.surfaceContainerHigh
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Text(
                text = title,
                style = MaterialTheme.typography.titleSmall,
                fontWeight = FontWeight.SemiBold,
                color = MaterialTheme.colorScheme.onSurface
            )
            content()
        }
    }
}

@Composable
private fun LabToggleRow(
    title: String,
    subtitle: String,
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = title,
                style = MaterialTheme.typography.bodyMedium,
                fontWeight = FontWeight.Medium,
                color = MaterialTheme.colorScheme.onSurface
            )
            Text(
                text = subtitle,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
        Switch(checked = checked, onCheckedChange = onCheckedChange)
    }
}

@Composable
private fun LabSliderRow(
    label: String,
    valueText: String,
    value: Float,
    range: ClosedFloatingPointRange<Float>,
    onValueChange: (Float) -> Unit
) {
    Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Text(text = label, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurface)
            Text(
                text = valueText,
                style = MaterialTheme.typography.bodySmall,
                fontWeight = FontWeight.SemiBold,
                color = HyperLab.accentColor()
            )
        }
        Slider(value = value, onValueChange = onValueChange, valueRange = range)
    }
}

@Composable
private fun <T> ChipRow(
    items: List<T>,
    selected: T,
    label: (T) -> String,
    onSelect: (T) -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .horizontalScroll(rememberScrollState()),
        horizontalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        items.forEach { item ->
            val active = item == selected
            Box(
                modifier = Modifier
                    .clip(CircleShape)
                    .background(
                        if (active) HyperLab.accentColor()
                        else MaterialTheme.colorScheme.surfaceContainerLow
                    )
                    .clickable { onSelect(item) }
                    .padding(horizontal = 13.dp, vertical = 8.dp)
            ) {
                Text(
                    text = label(item),
                    style = MaterialTheme.typography.labelMedium,
                    fontWeight = if (active) FontWeight.SemiBold else FontWeight.Normal,
                    color = if (active) Color.White else MaterialTheme.colorScheme.onSurface
                )
            }
        }
    }
}