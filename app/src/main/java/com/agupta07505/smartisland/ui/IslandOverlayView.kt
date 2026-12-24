/*
 * Smart Island (2026)
 * © Animesh Gupta — github.com/agupta07505
 * Licensed under the GNU GPL v3 License
 * Do not remove or alter this notice. - Per GPL-3.0 Section 4 & Section 5
 */

package com.agupta07505.smartisland.ui

import android.content.res.Configuration
import android.graphics.Rect
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.SideEffect
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.agupta07505.smartisland.data.IdleDotGeometry
import com.agupta07505.smartisland.data.LaunchableApp
import com.agupta07505.smartisland.data.SmartIslandSettings
import com.agupta07505.smartisland.data.withEdgePill
import com.agupta07505.smartisland.model.AppShortcutAction
import com.agupta07505.smartisland.model.AutoHideHold
import com.agupta07505.smartisland.model.BubbleOrigin
import com.agupta07505.smartisland.model.CardDepth
import com.agupta07505.smartisland.model.CardPrewarm
import com.agupta07505.smartisland.model.CollapsedPulse
import com.agupta07505.smartisland.model.EdgeCamera
import com.agupta07505.smartisland.model.EdgePillRules
import com.agupta07505.smartisland.model.EdgePulseOwnership
import com.agupta07505.smartisland.model.HideSink
import com.agupta07505.smartisland.model.IslandMode
import com.agupta07505.smartisland.model.IslandNotification
import com.agupta07505.smartisland.model.IslandPhase
import com.agupta07505.smartisland.model.LandscapeLayoutStyle
import com.agupta07505.smartisland.model.NotchTopEdge
import com.agupta07505.smartisland.model.PILL_SPRING_DAMPING
import com.agupta07505.smartisland.model.PILL_SPRING_STIFFNESS
import com.agupta07505.smartisland.model.PillPhase
import com.agupta07505.smartisland.model.SwipeAction
import com.agupta07505.smartisland.model.TapZone
import com.agupta07505.smartisland.model.TorchCardSize
import com.agupta07505.smartisland.model.TwoShellSwap
import com.agupta07505.smartisland.model.cardClosesWidgetIsland
import com.agupta07505.smartisland.model.centreBandOverlapsCutout
import com.agupta07505.smartisland.model.pillOnIsland
import com.agupta07505.smartisland.model.portraitCenterTapIsIdleControl
import com.agupta07505.smartisland.model.widgetIslandHoldsExpand
import com.agupta07505.smartisland.ui.expanded.LocalIslandPalette
import com.agupta07505.smartisland.ui.expanded.LocalMediaExpansion
import com.agupta07505.smartisland.ui.expanded.LocalReaderScroll
import com.agupta07505.smartisland.ui.expanded.LocalStepDrag
import com.agupta07505.smartisland.util.HapticKind
import com.agupta07505.smartisland.util.HapticStrength
import com.agupta07505.smartisland.util.IslandHaptics
import kotlin.math.abs

@Composable
fun IslandOverlayView(
    settings: SmartIslandSettings,
    expanded: Boolean,
    notifications: List<IslandNotification>,
    selectedIndex: Int,
    launcherApps: List<LaunchableApp>?,
    onPageSelected: (Int) -> Unit,
    onOpenNotification: (IslandNotification) -> Unit,
    onLaunchApp: (String) -> Unit,
    onAppAction: (String, AppShortcutAction) -> Unit = { _, _ -> },
    onToggleExpanded: () -> Unit,
    onSetExpanded: ((Boolean) -> Unit)? = null,
    onDragExpand: (Boolean) -> Boolean = { false },
    onPulseTouch: (Boolean) -> Unit = {},
    /** A tap on the pulse over an open card: the card [String] (its pulse id) is opened, its pulse is over. */
    onPulseCardOpen: (String) -> Unit = {},
    onRepulseCurrent: () -> Unit = {},
    onDismissNotification: () -> Unit,
    onOpenFloatingWindow: () -> Unit,
    onOpenNotificationShade: () -> Unit = {},
    statusBarHeight: Float,
    idleWidgetsSuppressed: Boolean = false,
    tickPillHold: Boolean = false,
    onTickPillHold: (Boolean) -> Unit = {},
    textSelecting: Boolean = false,
    onClearTextSelection: () -> Unit = {},
    modifier: Modifier = Modifier,
    isInputActive: Boolean = false,
    onReplyStateChanged: (Boolean) -> Unit = {},
    onTextExpandedChanged: (Boolean) -> Unit = {},
    siblingPickerOpen: Boolean = false,
    readingExpandedText: Boolean = false,
    /** Depth of the shown card (preview / reader / picture). */
    cardDepth: CardDepth = CardDepth.First,
    onCardDeeper: () -> Boolean = { false },
    onCardBack: () -> Boolean = { false },
    onSiblingSelected: (String) -> Unit = {},
    onSiblingPickerClose: () -> Unit = {},
    onOpenSiblingPicker: () -> Boolean = { false },
    onDismissAllNotifications: () -> Unit = {},
    isFullWidth: Boolean = true,
    hasIdleStoredCards: Boolean = false,
    /** Hold on the pill hid it (the view model's pillHidden). */
    pillHidden: Boolean = false,
    /** A fullscreen app hides the island (the view model's fullscreenHidden). */
    fullscreenHidden: Boolean = false,
    onRevealIdleCards: () -> Unit = {},
    onSwitchEvent: (forward: Boolean) -> Unit = {},
    onSwitchNotification: ((forward: Boolean) -> Boolean)? = null,
    onSwitchSibling: (forward: Boolean) -> Boolean = { false },
    onTogglePillHidden: () -> Unit = {},
    onExpandedSurfaceBounds: (Rect?) -> Unit = {},
    onUserEngaged: () -> Unit = {},
    /** A tap swap begins (true) or is over (false). */
    onSwapBusyChange: (Boolean) -> Unit = {},
    /** Swipe moves or fires on the island: the idle timeout starts counting again. */
    onSwipeActive: () -> Unit = {},
    onHandleHeld: (Boolean) -> Unit = {},
    onDragActive: () -> Unit = {},
    onHandleTap: () -> Unit = {},
    autoExpanded: Boolean = false,
    autoCollapsePinned: Boolean = false,
    pickerOnLeft: Boolean = false,
    landscapeDot: IdleDotGeometry? = null,
    edgeCamera: EdgeCamera? = null,
    widgetPill: Boolean = false,
    onIdleDotTap: () -> Unit = {},
    onOpenAppsLauncher: () -> Unit = {},
    idleClosing: Boolean = false,
    appsLauncherOpen: Boolean = false,
    idleLeaving: Boolean = false,
    widgetIslandOpen: Boolean = false,
    onWidgetIslandChange: (Boolean) -> Unit = {},
    onWidgetIslandShownChange: (Boolean) -> Unit = {},
    /** Secondary bubble is out beside the pill (not merged, not hidden). */
    onSecondaryApartChange: (Boolean) -> Unit = {},
    widgetIslandSnap: Int = 0,
    collapsedPulse: CollapsedPulse.State = CollapsedPulse.State(),
    /** The collapsed pill pulses ([com.agupta07505.smartisland.data.collapsedPulses]); null: portrait only. */
    pulseDriven: Boolean? = null,
    /** Lock screen hides content: the wide pulse shows the glyph without the title. */
    pulseRedacted: Boolean = false,
    onAutoHiddenChange: (Boolean) -> Unit = {}
) {
    val safeIndex = selectedIndex.coerceIn(0, (notifications.size - 1).coerceAtLeast(0))
    val scope = rememberCoroutineScope()
    val ui = remember { IslandInteractionState() }
    SideEffect { onAutoHiddenChange(settings.autoHidePill && ui.isAutoHidden) }
    val onSwapBusyState = rememberUpdatedState(onSwapBusyChange)
    ui.onSwapBusy = { busy -> onSwapBusyState.value(busy) }
    // The service can outlive this composition. Clear its busy flag if the view goes away mid-swap.
    DisposableEffect(ui) { onDispose { onSwapBusyState.value(false) } }
    val selectFromPill = rememberCardSelect(ui, scope, expanded, notifications, safeIndex, onPageSelected)
    val expandedNowState = rememberUpdatedState(expanded)
    val onToggleNow = rememberUpdatedState(onToggleExpanded)
    val wiring = rememberIslandWiring(
        actions = IslandActions(
            expand = ExpandActions(
                toggle = onToggleExpanded,
                setExpanded = onSetExpanded ?: { target -> if (expandedNowState.value != target) onToggleNow.value() },
                dragExpand = onDragExpand,
                reportSurfaceBounds = onExpandedSurfaceBounds
            ),
            card = CardActions(
                selectPage = selectFromPill,
                switchEvent = onSwitchEvent,
                switchNotification = onSwitchNotification,
                deeper = onCardDeeper,
                back = onCardBack,
                open = onOpenNotification,
                dismiss = onDismissNotification,
                dismissAll = onDismissAllNotifications,
                clearTextSelection = onClearTextSelection
            ),
            sibling = SiblingActions(
                switchSibling = onSwitchSibling,
                openPicker = onOpenSiblingPicker,
                closePicker = onSiblingPickerClose
            ),
            idle = IdleActions(
                revealCards = onRevealIdleCards,
                dotTap = onIdleDotTap,
                togglePillHidden = onTogglePillHidden
            ),
            pulse = PulseActions(touch = onPulseTouch, repulseCurrent = onRepulseCurrent),
            system = SystemActions(
                openAppsLauncher = onOpenAppsLauncher,
                openFloatingWindow = onOpenFloatingWindow,
                openNotificationShade = onOpenNotificationShade
            )
        ),
        view = IslandViewState(
            settings = settings,
            notifications = notifications,
            selectedIndex = safeIndex,
            expanded = expanded,
            cardDepth = cardDepth,
            mediaExpansion = LocalMediaExpansion.current,
            readingExpandedText = readingExpandedText,
            siblingPickerOpen = siblingPickerOpen,
            hasIdleStoredCards = hasIdleStoredCards,
            textSelecting = textSelecting
        )
    )
    ExpandCollapseHapticEffect(expanded, wiring, launcherOpen = appsLauncherOpen)

    WireInteractionCallbacks(
        ui, onUserEngaged, onSwipeActive, onDragActive, onHandleHeld, onHandleTap, onTickPillHold
    )
    WidgetIslandWiring(ui, widgetIslandOpen, onWidgetIslandChange, settings)
    // The reader text reports its scrolling here
    ui.readerScroll = LocalReaderScroll.current
    ui.stepDrag = LocalStepDrag.current
    val context = LocalContext.current
    val runner = remember(context, wiring) { IslandActionRunner(context, wiring) }
    val configuration = LocalConfiguration.current
    val isLandscape = configuration.orientation == Configuration.ORIENTATION_LANDSCAPE
    ui.tapSwapSpeed = settings.animationSpeed(isLandscape)
    val screenWidth = configuration.screenWidthDp.dp
    val screenCenter = screenWidth / 2f
    // Landscape (and portrait for a tap on the idle circle)
    val edgeStyleEarly = isLandscape && edgeCamera != null &&
        LandscapeLayoutStyle.isEdge(settings.landscapeLayoutStyle)
    // Edge layout: the hold on the camera middle hides the pill whatever it carries
    @Suppress("NAME_SHADOWING")
    val widgetPill = widgetPill && !(edgeStyleEarly && pillHidden)
    val pillExit = rememberLandscapePillExit(
        // the widget pill is a pill on the island too
        hasContent = pillOnIsland(notifications.isNotEmpty(), widgetPill && isLandscape),
        expanded = expanded,
        isLandscape = isLandscape,
        idleLeaving = idleLeaving,
        notchMode = settings.enableNotchMode || edgeStyleEarly,
        screenWidthDp = screenWidth.value,
        animSpeed = settings.animationSpeed(isLandscape),
        pillOnScreen = !pillHidden && !(settings.autoHidePill && ui.isAutoHidden)
    )
    @Suppress("NAME_SHADOWING")
    val settings = pillExit.frozenNow ?: settings
    val edgeStyle = isLandscape && edgeCamera != null &&
        LandscapeLayoutStyle.isEdge(settings.landscapeLayoutStyle)
    // The long-press hide, or auto-hide with nothing live on the island: the edge layout hides the same way for both
    val edgeHiddenNow = pillHidden || EdgePillRules.autoHiddenIdle(
        settings.autoHidePill, ui.isAutoHidden, notifications.isNotEmpty()
    )
    val edge = rememberEdgePill(
        edgeStyle = edgeStyle,
        edgeCamera = edgeCamera,
        notifications = notifications,
        safeIndex = safeIndex,
        hasIdleStoredCards = hasIdleStoredCards,
        pillHidden = edgeHiddenNow,
        expanded = expanded,
        animationSpeed = settings.animationSpeed(isLandscape)
    )
    val edgeCardsAway = edge.cardsAway
    val edgeIdleHidden = edge.idleHidden
    val edgeLayoutOn = edge.layoutOn
    val edgePresence = edge.presence
    val edgeFade = edge.fade
    val edgeExiting = edge.exiting
    val edgeHideRunning = edge.hideRunning
    val edgeLayerNotifications = edge.layerNotifications
    val edgeLayerIndex = edge.layerIndex
    val edgeDensity = edge.density
    val edgeCutRect = edge.cutRect
    val edgeCutShape = edge.cutShape
    val edgeAlive by edge.alive
    // The edge layout runs on its own settings
    val layoutSettings = if (edgeLayoutOn && edgeCamera != null) settings.withEdgePill(edgeCamera) else settings
    val sideBySide = rememberSideBySide(ui, settings, isLandscape, expanded, siblingPickerOpen, notifications,
        safeIndex)
    val pickerSideBySide = sideBySide.active
    val twoIslandsDrawn = sideBySide.twoIslandsDrawn
    val activeNotification = notifications.getOrNull(safeIndex)
    val splitWidth = rememberSplitWidth(pickerSideBySide, activeNotification?.key)
    var splitCardWidthDp by splitWidth.cardWidthDp
    val splitWidthCache = splitWidth.cache
    val splitWidthEffective = splitWidth.effective
    val activeMode = activeNotification?.mode ?: IslandMode.Empty

    // a card that is pre-composed while collapsed reports its real height itself
    val animSpeedNow = settings.animationSpeed(isLandscape)
    val screenOn = rememberScreenInteractive()
    val prewarmWanted = notifications.isNotEmpty() && CardPrewarm.shouldPrewarm(activeMode, screenOn)
    var expandedHeight by rememberExpandedHeight(activeMode, notifications.isEmpty(), expanded, prewarmWanted)
    AutoHideEffects(
        expanded, notifications, selectedIndex, settings, ui,
        pulseBusy = (pulseDriven ?: !isLandscape) && collapsedPulse.busy,
        holdLayout = AutoHideHold.applies(isLandscape, settings.enableNotchMode, edgeStyle)
    )

    val holdCutouts = widgetIslandHoldsExpand(widgetIslandOpen, ui.widgetIslandShown)
    val cutoutCards = rememberCutoutCards(holdCutouts, notifications, safeIndex)
    val cutoutNotifications = cutoutCards.notifications
    val cutoutIndex = cutoutCards.index

    val pulsingId = collapsedPulse.pulsing?.id
    val pulseCard = if (pulsingId == null) null else cutoutNotifications.firstOrNull {
        CollapsedPulse.entryOf(it).id == pulsingId
    }
    // The pulse over an open card stands in for the cutout on its spot: a tap on it is a tap on that cutout, the open
    // island swaps to the card that pulses (the shells trade places on the pulse's own bounds), and its pulse is over
    val openPulsingCard: (Int, () -> androidx.compose.ui.geometry.Rect?) -> Unit = openPulse@{ cutoutId, bounds ->
        val id = pulsingId ?: return@openPulse
        val index = cutoutNotifications.indexOfFirst { CollapsedPulse.entryOf(it).id == id }
        if (index < 0) return@openPulse
        ui.userTouched()
        if (turnAroundOnCutoutTap(ui, wiring, index, selectFromPill)) return@openPulse
        ui.markCutout(cutoutId, bounds)
        onPulseCardOpen(id)
        selectFromPill(index)
    }
    val bubbleSwell = rememberBubbleSwell()
    val layout = rememberIslandLayout(
        settings = layoutSettings,
        notifications = cutoutNotifications,
        expanded = expanded,
        safeIndex = cutoutIndex,
        isFullWidth = isFullWidth,
        pickerOnLeft = pickerOnLeft,
        statusBarHeight = statusBarHeight,
        pickerSideBySide = pickerSideBySide,
        surfaceTwoIslands = twoIslandsDrawn,
        splitCardWidthDp = splitWidthEffective,
        expandedHeight = expandedHeight,
        expandedWidthRatio = if (activeMode == IslandMode.Flashlight) TorchCardSize.WIDTH_FRACTION else EXPANDED_WIDTH_RATIO,
        isAutoHidden = ui.isAutoHidden,
        userHidden = edgeIdleHidden,
        idleClosing = idleClosing,
        launcherOpen = appsLauncherOpen,
        context = context,
        configuration = configuration,
        isLandscape = isLandscape,
        screenWidth = screenWidth,
        screenCenter = screenCenter,
        cardSwitching = { ui.cardSwipeSnap },
        landscapePillStretch = widgetPill,
        pillOpen = ui.pillOpen,
        edgeCamera = if (edgeLayoutOn) edgeCamera else null,
        bubbleOrigin = { ui.openedFromBubble },
        pulseDriven = pulseDriven ?: !isLandscape,
        edgeStyle = isLandscape && LandscapeLayoutStyle.isEdge(settings.landscapeLayoutStyle),
        pulseCard = pulseCard,
        pulseRedacted = pulseRedacted,
        bubbleSwell = bubbleSwell.scale
    )
    SideEffect {
        pillExit.record(
            shown = !settings.enableNotchMode && !edgeStyleEarly && !expanded
                && pillOnIsland(notifications.isNotEmpty(), widgetPill && isLandscape) && !layout.isHiding,
            isLandscape = isLandscape,
            settings = settings,
            centerXDp = layout.collapsedMainOffset.value,
            topDp = layout.collapsedTopShift.value,
            widthDp = settings.width,
            heightDp = settings.height
        )
    }
    val pickerLeftFraction = rememberUpdatedState(layout.pickerEdgeFraction)
    val pickerOnLeftState = rememberUpdatedState(pickerOnLeft)
    val layoutState = rememberUpdatedState(layout)
    val layoutForSurface by layoutState
    BubbleOriginEffects(ui, layoutState, expandedNowState, isLandscape)
    val surfaceBack by remember { derivedStateOf { layoutForSurface.singleSurfaceAlpha >= 0.98f } }
    val edgeSurface = rememberEdgeSurface(layoutState, edge, edgeCamera, expanded, pillHidden, notifications)
    val edgeActive = edgeSurface.active
    val edgePillOwnsSurface = edgeSurface.ownsSurface
    val edgeShellSurface = edgeSurface.shellSurface
    val edgeCutOn = edgeSurface.cutOn
    ShellStateEffects(ui, wiring, layoutState, sideBySide, surfaceBack, expanded, notifications, safeIndex, selectedIndex)
    val switchScaleAnim = rememberSwitchScaleAnim(selectedIndex) {
        // Selection also changes during swaps and on close. Skip the extra bounce in those cases.
        ui.tapSwapActive || System.currentTimeMillis() - ui.lastCardSwipeMs < SWIPE_SWITCH_BOUNCE_SKIP_MS ||
            ui.islandPhase(expandedNowState.value) == IslandPhase.Collapsing
    }
    val collapsedContentFade = rememberCollapsedContentFade(
        activeNotification,
        animSpeedNow,
        fadeOut = pillExit.leavingNow
    )
    val bubblePulsingId = if (pulseCard != null && layout.peakFade != null && !expanded) pulsingId else null
    val swellPulsingId = if (pulseCard != null && layout.edgePulseCard != null && !expanded) pulsingId else bubblePulsingId
    val secondary = rememberIslandSecondary(
        settings = settings,
        notifications = cutoutNotifications,
        safeIndex = cutoutIndex,
        expanded = expanded,
        layout = layout,
        activeNotification = cutoutNotifications.getOrNull(cutoutIndex),
        isFullWidth = isFullWidth,
        isLandscape = isLandscape,
        screenWidth = screenWidth,
        screenCenter = screenCenter,
        landscapeDot = landscapeDot,
        widgetPill = widgetPill,
        userInteractionTimes
