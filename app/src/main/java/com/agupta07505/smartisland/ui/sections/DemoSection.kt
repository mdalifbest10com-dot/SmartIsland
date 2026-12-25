/*
 * Smart Island (2026)
 * © Animesh Gupta — github.com/agupta07505
 * Licensed under the GNU GPL v3 License
 * Do not remove or alter this notice. - Per GPL-3.0 Section 4 & Section 5
 */

package com.agupta07505.smartisland.ui.sections

import android.Manifest
import android.content.Context
import android.os.Build
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.ClearAll
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.agupta07505.smartisland.R
import com.agupta07505.smartisland.data.INotificationRepository
import com.agupta07505.smartisland.data.SmartIslandSettings
import com.agupta07505.smartisland.model.IslandEvent
import com.agupta07505.smartisland.model.IslandNotification
import com.agupta07505.smartisland.ui.SettingsCard
import com.agupta07505.smartisland.ui.SettingsGroupTitle
import com.agupta07505.smartisland.ui.components.InfoDescriptionButton
import com.agupta07505.smartisland.ui.components.AppSwitchRow
import com.agupta07505.smartisland.ui.components.CollapsibleCard
import com.agupta07505.smartisland.ui.components.TonalIconBadge
import com.agupta07505.smartisland.util.DemoEvents
import com.agupta07505.smartisland.util.DemoNotification
import com.agupta07505.smartisland.util.FaceIdController
import com.agupta07505.smartisland.util.PulseDemo
import com.agupta07505.smartisland.util.PulseScenario
import kotlinx.coroutines.flow.MutableStateFlow

/**
 * A button per event that puts a sample card on the island, so every cutout, card and switch can be tried
 * Sample cards never touch the system shade
 */
@Composable
fun DemoSection(
    settings: SmartIslandSettings,
    notificationRepository: INotificationRepository?
) {
    val context = LocalContext.current
    var openExpanded by rememberSaveable { mutableStateOf(true) }
    val noCards = remember { MutableStateFlow<List<IslandNotification>>(emptyList()) }
    val cards by (notificationRepository?.notifications ?: noCards).collectAsState()
    val showingKeys = cards.filter { DemoEvents.isDemoKey(it.key) }.map { it.key }.toSet()

    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
        LivePreviewSandboxCard(settings = settings)

        DemoControlsCard(
            settings = settings,
            notificationRepository = notificationRepository,
            openExpanded = openExpanded,
            onOpenExpandedChange = { openExpanded = it },
            showingKeys = showingKeys
        )

        PulseScenarioCard(notificationRepository, settings.enabled, context)

        val faceIdState by FaceIdController.state.collectAsState()
        DemoEvents.available.groupBy { it.group }.forEach { (group, events) ->
            DemoGroupCard(
                group = group,
                events = events,
                settings = settings,
                notificationRepository = notificationRepository,
                openExpanded = openExpanded,
                showingKeys = showingKeys,
                faceIdState = faceIdState,
                context = context
            )
        }
    }
}

@Composable
private fun DemoControlsCard(
    settings: SmartIslandSettings,
    notificationRepository: INotificationRepository?,
    openExpanded: Boolean,
    onOpenExpandedChange: (Boolean) -> Unit,
    showingKeys: Set<String>
) {
    val context = LocalContext.current
    SettingsCard {
        Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
            SettingsGroupTitle(stringResource(R.string.demo_sample_cards_title))
            Text(
                text = when {
                    notificationRepository == null -> stringResource(R.string.demo_intro_not_ready)
                    !settings.enabled -> stringResource(R.string.demo_intro_disabled)
                    else -> stringResource(R.string.demo_intro_ready)
                },
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            AppSwitchRow(
                title = stringResource(R.string.demo_open_expanded),
                checked = openExpanded,
                onCheckedChange = onOpenExpandedChange
            )
            FilledTonalButton(
                onClick = { notificationRepository?.let { DemoEvents.clearAll(it, context) } },
                enabled = notificationRepository != null && showingKeys.isNotEmpty(),
                modifier = Modifier.fillMaxWidth()
            ) {
                Icon(Icons.Rounded.ClearAll, contentDescription = null, modifier = Modifier.size(18.dp))
                Spacer(Modifier.width(8.dp))
                Text(
                    if (showingKeys.isEmpty()) stringResource(R.string.demo_clear_all_empty)
                    else stringResource(R.string.demo_clear_all_count, showingKeys.size)
                )
            }
        }
    }
}

@Composable
private fun PulseScenarioCard(
    notificationRepository: INotificationRepository?,
    enabled: Boolean,
    context: Context
) {
    SettingsCard {
        Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
            SettingsGroupTitle(stringResource(R.string.demo_pulse_title))
            PulseScenario.entries.forEach { scenario ->
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = scenario.title,
                            style = MaterialTheme.typography.bodyMedium,
                            fontWeight = FontWeight.SemiBold,
                            color = MaterialTheme.colorScheme.onSurface,
                            maxLines = 2,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                    InfoDescriptionButton(title = scenario.title, description = scenario.hint)
                    FilledTonalButton(
                        onClick = { notificationRepository?.let { PulseDemo.play(context, it, scenario) } },
                        enabled = enabled && notificationRepository != null
                    ) {
                        Text(stringResource(R.string.demo_play))
                    }
                }
            }
        }
    }
}

@Composable
private fun DemoGroupCard(
    group: String,
    events: List<IslandEvent>,
    settings: SmartIslandSettings,
    notificationRepository: INotificationRepository?,
    openExpanded: Boolean,
    showingKeys: Set<String>,
    faceIdState: FaceIdController.State,
    context: Context
) {
    fun isShowing(e: IslandEvent) =
        if (e == IslandEvent.NOTIFICATION) showingKeys.any { DemoNotification.isDemoKey(it) }
        else DemoEvents.keyFor(e) in showingKeys
    val permissionLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.RequestPermission()
    ) { granted -> if (granted) DemoNotification.post(context) }
    val showingCount = events.count { isShowing(it) }
    CollapsibleCard(
        title = group,
        stateKey = "demo_group_$group",
        summary = if (showingCount > 0) "$showingCount showing" else "${events.size} samples",
        icon = iconFor(events.first()),
        initiallyExpanded = false
    ) {
        events.forEachIndexed { rowIndex, event ->
            if (rowIndex > 0) {
                SettingsDivider(0.2f)
            }
            val showing = if (event == IslandEvent.FACE_UNLOCK) faceIdState.active else isShowing(event)
            val off = !settings.isEventEnabled(event.id)
            val offNote = if (off) stringResource(R.string.demo_disabled_note) else null
            DemoRow(
                title = if (event == IslandEvent.FACE_UNLOCK) stringResource(R.string.demo_face_id_mix_no_face) else event.label,
                subtitle = offNote,
                event = event,
                showing = showing,
                enabled = notificationRepository != null || event == IslandEvent.FACE_UNLOCK,
                onShow = {
                    if (event == IslandEvent.FACE_UNLOCK) {
                        if (!off) FaceIdController.start()
                    } else if (event == IslandEvent.NOTIFICATION) {
                        if (off) return@DemoRow
                        if (!DemoNotification.post(context) && Build.VERSION.SDK_INT >= 33) {
                            permissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
                        }
                    } else {
                        notificationRepository?.let { DemoEvents.show(context, it, event, openExpanded,
                            settings.batteryWarningMs.toLong()) }
                    }
                },
                onClear = {
                    if (event == IslandEvent.FACE_UNLOCK) {
                        FaceIdController.stop()
                    } else {
                        notificationRepository?.let { DemoEvents.clear(it, event, context) }
                    }
                }
            )
            if (event == IslandEvent.FACE_UNLOCK) {
                FaceIdDemoRows(event = event, off = off, offNote = offNote, faceIdState = faceIdState)
            }
        }
    }
}

@Composable
private fun FaceIdDemoRows(
    event: IslandEvent,
    off: Boolean,
    offNote: String?,
    faceIdState: FaceIdController.State
) {
    SettingsDivider(0.2f)
    DemoRow(
        title = stringResource(R.string.demo_face_id_expanded_accepted),
        subtitle = offNote,
        event = event,
        showing = faceIdState.active,
        enabled = true,
        onShow = {
            if (!off) FaceIdController.start(accepted = true, style = FaceIdController.Style.SquareTick)
        },
        onClear = { FaceIdController.stop() }
    )
    SettingsDivider(0.2f)
    DemoRow(
        title = stringResource(R.string.demo_face_id_mix_accepted),
        subtitle = offNote,
        event = event,
        showing = faceIdState.active,
        enabled = true,
        onShow = {
            if (!off) FaceIdController.start(accepted = true)
        },
        onClear = { FaceIdController.stop() }
    )
    SettingsDivider(0.2f)
    DemoRow(
        title = stringResource(R.string.demo_face_id_cutout_no_face),
        subtitle = offNote,
        event = event,
        showing = faceIdState.active,
        enabled = true,
        onShow = {
            if (!off) FaceIdController.start(style = FaceIdController.Style.Cutout)
        },
        onClear = { FaceIdController.stop() }
    )
    SettingsDivider(0.2f)
    DemoRow(
        title = stringResource(R.string.demo_face_id_cutout_accepted),
        subtitle = offNote,
        event = event,
        showing = faceIdState.active,
        enabled = true,
        onShow = {
            if (!off) FaceIdController.start(accepted = true, style = FaceIdController.Style.Cutout)
        },
        onClear = { FaceIdController.stop() }
    )
}

@Composable
private fun DemoRow(
    title: String,
    subtitle: String?,
    event: IslandEvent,
    showing: Boolean,
    enabled: Boolean,
    onShow: () -> Unit,
    onClear: () -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 4.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Row(
            modifier = Modifier.weight(1f),
            horizontalArrangement = Arrangement.spacedBy(10.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            TonalIconBadge(
                icon = iconFor(event),
                tint = if (showing) MaterialTheme.colorScheme.primary
                else MaterialTheme.colorScheme.onSurfaceVariant,
                containerColor = if (showing) MaterialTheme.colorScheme.primaryContainer
                else MaterialTheme.colorScheme.surfaceContainerHigh,
                size = 36.dp,
                iconSize = 18.dp
            )
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = title,
                    style = MaterialTheme.typography.bodyMedium,
                    fontWeight = FontWeight.SemiBold,
                    color = MaterialTheme.colorScheme.onSurface,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )
                if (subtitle != null) {
                    Text(
                        text = subtitle,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }
        }
        if (showing) {
            IconButton(onClick = onClear, enabled = enabled) {
                Icon(Icons.Rounded.Close, contentDescription = stringResource(R.string.demo_clear_cd, title))
            }
        } else {
            FilledTonalButton(onClick = onShow, enabled = enabled) {
                Icon(Icons.Rounded.PlayArrow, contentDescription = null, modifier = Modifier.size(16.dp))
                Spacer(Modifier.width(4.dp))
                Text(stringResource(R.string.demo_show))
            }
        }
    }
}

@Composable
private fun LivePreviewSandboxCard(settings: SmartIslandSettings) {
    var previewMode by rememberSaveable { mutableStateOf("msg") }
    val targetWidth = when (previewMode) {
        "idle" -> 34.dp
        "bubble" -> settings.width.coerceIn(76f, 180f).dp
        "music" -> (settings.width * 1.35f).coerceIn(120f, 220f).dp
        "call" -> (settings.width * 1.45f).coerceIn(136f, 232f).dp
        else -> (settings.width * 1.25f).coerceIn(110f, 200f).dp
    }
    val targetHeight = when (previewMode) {
        "idle" -> 26.dp
        else -> settings.height.coerceIn(24f, 52f).dp
    }
    val animW by animateDpAsState(targetWidth, spring(dampingRatio = 0.72f, stiffness = 380f), label = "PreviewW")
    val animH by animateDpAsState(targetHeight, spring(dampingRatio = 0.72f, stiffness = 380f), label = "PreviewH")
    val animRadius by animateDpAsState(settings.cornerRadius.coerceIn(8f, 40f).dp, spring(), label = "PreviewR")
    val animAlpha by animateFloatAsState(settings.opacity.coerceIn(0.2f, 1f), label = "PreviewA")
    val accentColor by animateColorAsState(
        Color(
            when (previewMode) {
                "music" -> settings.musicVisualizerColor
                "call" -> settings.callColor
                "bubble" -> settings.liveActivityColor
                else -> settings.notificationDotColor
            }.toInt()
        ),
        label = "PreviewAccent"
    )
    val pillBg = Color(settings.islandSurfaceColor.toInt())

    SettingsCard {
        Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
            SettingsGroupTitle(
                text = "Live Preview",
                description = "Tests your real Width, Height, Radius, Opacity & Colors safely here"
            )
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(82.dp)
                    .clip(RoundedCornerShape(16.dp))
                    .background(MaterialTheme.colorScheme.surfaceContainerHighest)
                    .border(1.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.4f), RoundedCornerShape(16.dp)),
                contentAlignment = Alignment.TopCenter
            ) {
                Row(
                    modifier = Modifier.padding(top = 14.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .width(animW)
                            .height(animH)
                            .graphicsLayer { alpha = animAlpha }
                            .clip(RoundedCornerShape(animRadius))
                            .background(pillBg)
                            .border(1.dp, accentColor.copy(alpha = 0.45f), RoundedCornerShape(animRadius))
                            .padding(horizontal = 10.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        if (previewMode != "idle") {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(10.dp)
                                        .clip(CircleShape)
                                        .background(accentColor)
                                )
                                Text(
                                    text = when (previewMode) {
                                        "music" -> "Music"
                                        "call" -> "Call 00:12"
                                        "bubble" -> "Live + Msg"
                                        else -> "Message"
                                    },
                                    style = MaterialTheme.typography.labelSmall,
                                    color = Color.White,
                                    maxLines = 1
                                )
                            }
                        }
                    }
                    if (previewMode == "bubble") {
                        Box(
                            modifier = Modifier
                                .size(animH)
                                .graphicsLayer { alpha = animAlpha }
                                .clip(CircleShape)
                                .background(pillBg)
                                .border(1.dp, accentColor.copy(alpha = 0.55f), CircleShape),
                            contentAlignment = Alignment.Center
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(9.dp)
                                    .clip(CircleShape)
                                    .background(Color(settings.notificationDotColor.toInt()))
                            )
                        }
                    }
                }
            }
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                listOf("idle" to "Idle", "msg" to "Msg", "music" to "Music", "call" to "Call", "bubble" to "Bubble").forEach { (id, label) ->
                    val active = previewMode == id
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .clip(RoundedCornerShape(10.dp))
                            .background(
                                if (active) MaterialTheme.colorScheme.primaryContainer
                                else MaterialTheme.colorScheme.surfaceContainerHigh
                            )
                            .clickable { previewMode = id }
                            .padding(vertical = 6.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = label,
                            style = MaterialTheme.typography.labelSmall,
                            fontWeight = if (active) FontWeight.SemiBold else FontWeight.Normal,
                            color = if (active) MaterialTheme.colorScheme.onPrimaryContainer
                            else MaterialTheme.colorScheme.onSurfaceVariant,
                            maxLines = 1
                        )
                    }
                }
            }
        }
    }
}