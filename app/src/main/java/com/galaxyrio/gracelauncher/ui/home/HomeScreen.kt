package com.galaxyrio.gracelauncher.ui.home

import android.text.format.DateFormat
import androidx.activity.compose.BackHandler
import androidx.compose.animation.animateContentSize
import androidx.compose.animation.core.spring
import androidx.compose.foundation.gestures.detectDragGesturesAfterLongPress
import androidx.compose.foundation.layout.Box
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.SideEffect
import androidx.compose.runtime.mutableStateMapOf
import androidx.compose.runtime.withFrameNanos
import androidx.compose.runtime.snapshotFlow
import androidx.compose.ui.layout.LayoutCoordinates
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.zIndex
import com.galaxyrio.gracelauncher.data.HomeLayout
import com.galaxyrio.gracelauncher.data.GraceWidget
import com.galaxyrio.gracelauncher.data.AppStackInset
import com.galaxyrio.gracelauncher.data.homeContentOwner
import com.galaxyrio.gracelauncher.ui.LauncherActions
import com.galaxyrio.gracelauncher.ui.overlays.FavoritesReorderState
import com.galaxyrio.gracelauncher.ui.overlays.rememberReorderTranslation
import com.galaxyrio.gracelauncher.ui.overlays.PopupWidgetItem
import com.galaxyrio.gracelauncher.ui.overlays.PopupWidgetControls
import com.galaxyrio.gracelauncher.ui.widgets.WidgetEditOutlineGap
import com.galaxyrio.gracelauncher.ui.widgets.rememberWidgetEditorOffset
import com.galaxyrio.gracelauncher.ui.components.statusBarContentFade
import kotlinx.coroutines.isActive
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.indication
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.overscroll
import androidx.compose.foundation.rememberOverscrollEffect
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.LocalContentColor
import com.galaxyrio.gracelauncher.ui.theme.FontShadowText as Text
import androidx.compose.material3.ripple
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.setValue
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Modifier
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.layout.positionInParent
import androidx.compose.ui.layout.positionInWindow
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.input.nestedscroll.nestedScroll
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Shadow
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.galaxyrio.gracelauncher.R
import com.galaxyrio.gracelauncher.data.LauncherApp
import com.galaxyrio.gracelauncher.data.CategoryIcon
import com.galaxyrio.gracelauncher.data.LauncherFolder
import com.galaxyrio.gracelauncher.data.ScheduleEvent
import com.galaxyrio.gracelauncher.data.ClockStyle
import com.galaxyrio.gracelauncher.data.ClockRegions
import com.galaxyrio.gracelauncher.data.ClockColorPart
import com.galaxyrio.gracelauncher.data.GraceButtonGesture
import com.galaxyrio.gracelauncher.data.nextVisibleEvent
import com.galaxyrio.gracelauncher.data.media.MediaCommand
import com.galaxyrio.gracelauncher.data.IconDesign
import com.galaxyrio.gracelauncher.data.media.NowPlaying
import com.galaxyrio.gracelauncher.data.media.IdleMediaSessionId
import com.galaxyrio.gracelauncher.data.weather.WeatherCurrent
import com.galaxyrio.gracelauncher.ui.LauncherUiState
import com.galaxyrio.gracelauncher.ui.components.observeBlankDoubleTaps
import com.galaxyrio.gracelauncher.ui.components.observeListGestures
import com.galaxyrio.gracelauncher.ui.components.rememberLauncherListGestureConnection
import com.galaxyrio.gracelauncher.ui.components.AppRowGestures
import com.galaxyrio.gracelauncher.ui.components.LauncherAppRow
import com.galaxyrio.gracelauncher.ui.components.favoriteUsageLabel
import com.galaxyrio.gracelauncher.ui.components.FolderRow
import com.galaxyrio.gracelauncher.ui.components.AppStack
import com.galaxyrio.gracelauncher.ui.components.LauncherLayout
import com.galaxyrio.gracelauncher.ui.components.horizontalPadding
import com.galaxyrio.gracelauncher.ui.components.stableStatusBarInset
import com.galaxyrio.gracelauncher.ui.components.desktopBottomInset
import com.galaxyrio.gracelauncher.ui.components.eventRemainingText
import com.galaxyrio.gracelauncher.ui.theme.LocalLauncherAppearance
import com.galaxyrio.gracelauncher.ui.theme.LocalWallpaperFontColor
import com.galaxyrio.gracelauncher.ui.theme.rememberBatteryState
import com.galaxyrio.gracelauncher.ui.theme.resolvedFontColor
import com.galaxyrio.gracelauncher.ui.weather.HomeWeather
import com.galaxyrio.gracelauncher.ui.widgets.HomeWidget
import com.galaxyrio.gracelauncher.ui.widgets.HomeEditHandle
import com.galaxyrio.gracelauncher.ui.widgets.rememberHostedWidget
import java.time.Instant
import kotlin.math.roundToInt

/**
 * Aurora V 0.6.0 approved home: two frosted-glass cards only — a shorter
 * "Hoje" card (small digital clock, date, weather/agenda when already
 * enabled) and a taller Favorites card — in a column kept away from the
 * screen edges, with the A–Z rail outside the cards on the right.
 */
// Aurora V approved cards are warm-white and near-opaque with dark text,
// whatever the wallpaper photo behind them (0.6.1 correction: the smoked
// variant over a photo wallpaper did not match the approved reference).
private val AuroraCardSurface = Color(0xFFFFFBF5).copy(alpha = 0.94f)
private val AuroraCardText = Color(0xFF202025)
private val AuroraCardBorder = Color(0xFF202025).copy(alpha = 0.10f)

/**
 * One segment of a shared card. Contiguous favorite rows stack into a
 * single card: the border is drawn as one rounded rect extending past
 * the segment edges that continue into the next row, so no divider
 * lines appear between rows.
 */
private fun Modifier.auroraCardSegment(first: Boolean, last: Boolean): Modifier {
    val shape = RoundedCornerShape(
        topStart = if (first) 28.dp else 0.dp,
        topEnd = if (first) 28.dp else 0.dp,
        bottomStart = if (last) 28.dp else 0.dp,
        bottomEnd = if (last) 28.dp else 0.dp,
    )
    return this.background(AuroraCardSurface, shape).drawBehind {
        // Draw only this segment's share of the shared border: straight
        // sides for middle rows, rounded corners only at the card ends.
        // (Extending a full rounded rect past the row leaked arcs at
        // every row boundary once the list clipped the overflow.)
        val radius = 28.dp.toPx()
        val stroke = 1.dp.toPx()
        val left = stroke / 2
        val right = size.width - stroke / 2
        val sideTop = if (first) radius else 0f
        val sideBottom = if (last) size.height - radius else size.height
        drawLine(AuroraCardBorder, Offset(left, sideTop), Offset(left, sideBottom), stroke)
        drawLine(AuroraCardBorder, Offset(right, sideTop), Offset(right, sideBottom), stroke)
        if (first) {
            drawLine(AuroraCardBorder, Offset(radius, left), Offset(size.width - radius, left), stroke)
            drawArc(AuroraCardBorder, 180f, 90f, false, Offset(left, left),
                Size(radius * 2 - stroke, radius * 2 - stroke), style = Stroke(stroke))
            drawArc(AuroraCardBorder, 270f, 90f, false, Offset(size.width - radius * 2 + stroke / 2, left),
                Size(radius * 2 - stroke, radius * 2 - stroke), style = Stroke(stroke))
        }
        if (last) {
            val bottom = size.height - stroke / 2
            drawLine(AuroraCardBorder, Offset(radius, bottom), Offset(size.width - radius, bottom), stroke)
            drawArc(AuroraCardBorder, 90f, 90f, false, Offset(left, size.height - radius * 2 + stroke / 2),
                Size(radius * 2 - stroke, radius * 2 - stroke), style = Stroke(stroke))
            drawArc(AuroraCardBorder, 0f, 90f, false,
                Offset(size.width - radius * 2 + stroke / 2, size.height - radius * 2 + stroke / 2),
                Size(radius * 2 - stroke, radius * 2 - stroke), style = Stroke(stroke))
        }
    }
}

/** Dark text and small icons inside the light cards, over any wallpaper. */
@Composable
private fun AuroraCardContent(content: @Composable () -> Unit) {
    val appearance = LocalLauncherAppearance.current
    CompositionLocalProvider(
        LocalLauncherAppearance provides appearance.copy(
            darkText = true,
            textColor = AuroraCardText,
            textShadow = Shadow.None,
            iconSize = minOf(appearance.iconSize, 48),
            themedIcons = true,
        ),
        LocalWallpaperFontColor provides AuroraCardText,
        LocalContentColor provides AuroraCardText,
    ) { content() }
}

@Composable
private fun AuroraCardTitle(text: String, modifier: Modifier = Modifier) {
    Text(
        text = text,
        modifier = modifier.testTag("aurora_card_title:$text"),
        style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.SemiBold),
        color = LocalLauncherAppearance.current.text,
        maxLines = 1,
        overflow = TextOverflow.Ellipsis,
    )
}

/** The approved layout uses a small digital clock, never the giant face. */
private fun ClockStyle.auroraCompact(): ClockStyle {
    fun com.galaxyrio.gracelauncher.data.ClockFaceStyle.compact() =
        copy(size = minOf(size, 42), showColon = true)
    return copy(
        // The approved "Hoje" card always shows the small clock and the
        // pt-BR date line, even if the saved style hid them.
        visibility = visibility.copy(showClock = true, showWeekday = true, showDate = true, showBattery = false, showWeather = true),
        singleLine = singleLine.compact(),
        twoLines = twoLines.compact(),
        presets = presets.mapValues { it.value.compact() },
        regions = regions?.let { current ->
            current.copy(primaryFaces = current.primaryFaces.mapValues { it.value.compact() })
        },
    )
}

@Composable
fun HomeScreen(
    uiState: LauncherUiState,
    topSpace: Dp,
    onLaunchApp: (LauncherApp) -> Unit,
    onAppDetails: (LauncherApp) -> Unit,
    onAppShortcuts: (LauncherApp, Rect) -> Unit,
    onDateClick: () -> Unit,
    onClockClick: () -> Unit,
    modifier: Modifier = Modifier,
    rowGestures: AppRowGestures = AppRowGestures(),
    highlightedAppKey: String? = null,
    onOpenFolder: (LauncherFolder, Rect) -> Unit = { _, _ -> },
    onEditFolder: (LauncherFolder) -> Unit = {},
    onFolderDrag: (LauncherFolder, Rect, Boolean) -> Unit = { _, _, _ -> },
    onFolderDragEnd: (Boolean) -> Unit = {},
    onMediaCommand: (String, MediaCommand) -> Unit = { _, _ -> },
    onDismissMedia: (String, Long) -> Boolean = { _, _ -> false },
    onWidgetMenu: () -> Unit = {},
    onCustomWidgetMenu: () -> Unit = {},
    editingLayout: Boolean = false,
    /** Reports where the home content starts (top of the first widget), so the app list can line up with it. */
    onContentTop: (androidx.compose.ui.unit.Dp) -> Unit = {},
    widgetInputEnabled: Boolean = true,
    onTopOffsetChange: (Float) -> Unit = {},
    onWidgetHeightChange: (Int) -> Unit = {},
    onHomeGesture: (GraceButtonGesture, Offset) -> Unit = { _, _ -> },
    actions: LauncherActions = LauncherActions(),
    onWidgetEditingChange: (Boolean) -> Unit = {},
    onWeatherClick: () -> Unit = {},
    onCalendarClick: () -> Unit = onDateClick,
    onCalendarLongClick: (() -> Unit)? = null,
) {
    val now by rememberHomeTime()
    val headphones by rememberHeadphonesConnected()
    val localTime = now.atZone(java.time.ZoneId.systemDefault())
    val homeContent = uiState.visibleHomeContent(headphones, localTime.hour * 60 + localTime.minute, localTime.dayOfWeek)
    // Aurora V: the approved "Hoje" card always carries weather/agenda
    // from the existing Grace sources, degrading gracefully when the
    // calendar permission or a weather provider app is missing.
    val event = nextVisibleEvent(uiState.events, now,
        deprioritizeAllDay = uiState.settings.calendar.deprioritizeAllDay)
    val entries = homeContent.items
    val categoryIcons = uiState.appCategories.associate { it.key to it.icon }
    val entriesByKey = entries.associateBy { it.key }
    val favoriteFolders = (uiState.folders + uiState.favoriteFolders).associateBy { it.id }
    val media = uiState.homeMedia ?: if (uiState.settings.mediaPlayer && uiState.settings.mediaAlwaysVisible &&
        !uiState.isLoadingSettings && !uiState.settingsLoadFailed) NowPlaying(
        sessionId = IdleMediaSessionId, playerName = stringResource(R.string.settings_media_player),
        title = stringResource(R.string.media_idle_title), artist = stringResource(R.string.media_idle_summary),
        playing = false, canToggle = true, canPrevious = false, canNext = false,
    ) else null
    val listState = rememberLazyListState()
    val homeLayout = uiState.settings.homeLayout
    var topOffset by remember(homeLayout.topOffsetDp) { mutableFloatStateOf(homeLayout.topOffsetDp) }
    var capturedBaseline by rememberSaveable { mutableStateOf<Float?>(null) }
    var baselinePinned by rememberSaveable { mutableStateOf(true) }
    val itemHeights = remember { mutableStateMapOf<String, Int>() }
    val density = LocalDensity.current
    val context = LocalContext.current
    val haptics by rememberUpdatedState(LocalHapticFeedback.current)
    val saveOrder by rememberUpdatedState<(List<String>) -> Unit>({ keys ->
        // A category remains one sortable homepage item even though it renders several rows.
        actions.reorderFavorites(keys.map { homeContent.owners[it] ?: it }.distinct())
    })
    val reorder = remember(listState) {
        FavoritesReorderState(listState, entries.map { it.key }, { saveOrder(it) }) {
            haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
        }
    }
    var selectedWidget by rememberSaveable { mutableStateOf<String?>(null) }
    var resizing by remember { mutableStateOf(false) }
    var dragged by remember { mutableStateOf(false) }
    val drafts = remember { mutableStateMapOf<String, HomeLayout>() }
    val updateWidget: (String, HomeLayout, Boolean) -> Unit = { key, layout, save ->
        drafts[key] = layout
        if (save) actions.updatePopup(homeContentOwner(), emptyList()) { current ->
            current.map { if (it.key == key && it.widget != null) it.copy(widget = layout) else it }
        }
    }
    val saveWidget by rememberUpdatedState(updateWidget)
    val finishEditing = {
        selectedWidget?.let { key -> drafts[key]?.let { saveWidget(key, it, true) } }
        selectedWidget = null
    }
    BackHandler(enabled = selectedWidget != null) { finishEditing() }
    LaunchedEffect(entries) {
        reorder.synchronize(entries.map { it.key })
        drafts.keys.toList().forEach { key ->
            if (entries.none { it.key == key } || entriesByKey[key]?.widget == drafts[key]) drafts.remove(key)
        }
        if (entriesByKey[selectedWidget]?.widget == null) selectedWidget = null
    }
    val widgetEditing = selectedWidget != null || reorder.draggingKey != null
    val editingCallback by rememberUpdatedState(onWidgetEditingChange)
    LaunchedEffect(widgetEditing) { editingCallback(widgetEditing) }
    DisposableEffect(Unit) { onDispose { editingCallback(false) } }
    LaunchedEffect(widgetInputEnabled, editingLayout, homeLayout.editingLocked) {
        if (!widgetInputEnabled || editingLayout || homeLayout.editingLocked) {
            reorder.finish(true)
            finishEditing()
        }
    }
    val startDrag: (String) -> Unit = { key ->
        if (!homeLayout.editingLocked) { dragged = false; reorder.start(key) }
    }
    val drag: (Float) -> Unit = { delta -> if (delta != 0f) dragged = true; reorder.drag(delta) }
    val doubleTapSlop = remember(context, density) { android.view.ViewConfiguration.get(context).scaledDoubleTapSlop.toFloat() }
    val minimumTop = stableStatusBarInset() + 8.dp
    val bottomInset = desktopBottomInset()
    LaunchedEffect(editingLayout, homeLayout.homeOrder) {
        baselinePinned = true
        if (editingLayout && !homeLayout.baselineEnabled) listState.scrollToItem(0)
    }
    val userIsEditing by rememberUpdatedState(widgetEditing || resizing || editingLayout)
    LaunchedEffect(listState) {
        snapshotFlow { listState.isScrollInProgress }.collect {
            if (it && !userIsEditing) baselinePinned = false
        }
    }
    val overscroll = rememberOverscrollEffect().takeUnless { homeLayout.disableStretch }
    val gesturesEnabled = widgetInputEnabled && !editingLayout && !widgetEditing && uiState.settings.homeGestures.enabled &&
        !uiState.isLoadingSettings && !uiState.settingsLoadFailed
    val doubleTapEnabled = gesturesEnabled && uiState.settings.homeGestures.doubleTap.active
    val latestGestures by rememberUpdatedState(uiState.settings.homeGestures)
    val latestEnabled by rememberUpdatedState(gesturesEnabled)
    val latestOnGesture by rememberUpdatedState(onHomeGesture)
    var windowOffset by remember { mutableStateOf(Offset.Zero) }
    var pointerPosition by remember { mutableStateOf(Offset.Zero) }
    val scrollConnection = rememberLauncherListGestureConnection(
        overscroll, listState, uiState.settings.homeGestures.swipeSensitivity,
        canTrigger = { latestEnabled && latestGestures.target(it).active },
        onGesture = { latestOnGesture(it, windowOffset + pointerPosition) },
        protectSwipeUp = uiState.settings.homeGestures.protectSwipeUp,
        protectSwipeDown = uiState.settings.homeGestures.protectSwipeDown,
        onPullReady = { haptics.performHapticFeedback(HapticFeedbackType.GestureThresholdActivate) },
        locked = homeLayout.disableScrolling && !editingLayout && !widgetEditing,
    )
    LaunchedEffect(gesturesEnabled) { if (!gesturesEnabled) scrollConnection.cancelGesture() }
    BoxWithConstraints(modifier.fillMaxSize()
        .onGloballyPositioned { windowOffset = it.positionInWindow() }
        .observeListGestures(scrollConnection) { pointerPosition = it }
        .pointerInput(doubleTapEnabled, doubleTapSlop, latestGestures.doubleTapIntervalMs) {
            if (!doubleTapEnabled) return@pointerInput
            observeBlankDoubleTaps(doubleTapSlop, latestGestures.doubleTapIntervalMs) { position ->
                if (latestEnabled && latestGestures.doubleTap.active) latestOnGesture(GraceButtonGesture.DoubleTap, windowOffset + position)
            }
        }) {
        // Captured here: inside the LazyColumn item scope the
        // BoxWithConstraints receiver (and its maxWidth) is not visible.
        val columnWidth = maxWidth
        val availableHeight = (maxHeight - bottomInset).coerceAtLeast(0.dp)
        val maximumTop = (availableHeight - 56.dp).coerceAtLeast(minimumTop)
        val resolvedTop = (topSpace + topOffset.dp).coerceIn(minimumTop, maximumTop)
        val baselineOffset = homeLayout.baselineOffsetDp ?: capturedBaseline
        val baselineTop = (topSpace + topOffset.dp + (baselineOffset ?: 0f).dp).coerceIn(minimumTop, maximumTop)
        val baselineIndex = reorder.keys.indexOf(GraceWidget.Baseline.key)
        val aboveHeights = reorder.keys.take(baselineIndex.coerceAtLeast(0)).map { itemHeights[it] }
        val prefixHeight = if (aboveHeights.all { it != null }) with(density) { aboveHeights.filterNotNull().sum().toDp() } else null
        // Once measured, use real leading space, not scrollable virtual padding.
        // A short home list must still stretch immediately at its top boundary.
        val anchoredOrigin = if (baselineIndex >= 0 && baselineOffset != null && prefixHeight != null) baselineTop - prefixHeight else null
        val selectedLayout = selectedWidget?.let { drafts[it] ?: entriesByKey[it]?.widget }
        var measuredToolbarHeight by remember { mutableIntStateOf(0) }
        val selectedWidgetTop by remember(selectedWidget, listState, density) {
            derivedStateOf {
                listState.layoutInfo.let { info ->
                    info.visibleItemsInfo.firstOrNull { it.key == FavoritesReorderState.itemKey(selectedWidget) }?.let {
                        // Item offsets include a virtual negative viewport start for content padding.
                        it.offset - info.viewportStartOffset + with(density) { (8.dp - WidgetEditOutlineGap).toPx() }
                    }
                }
            }
        }
        val contentShift = rememberWidgetEditorOffset(selectedLayout != null, selectedWidgetTop,
            if (measuredToolbarHeight > 0) with(density) { minimumTop.toPx() } + measuredToolbarHeight else 0f,
            with(density) { 8.dp.toPx() }, reorder.draggingKey != null || resizing)
        LaunchedEffect(reorder.draggingKey, density) {
            if (reorder.draggingKey == null) return@LaunchedEffect
            val edge = with(density) { 64.dp.toPx() }
            val speed = with(density) { 640.dp.toPx() }
            var previous = withFrameNanos { it }
            while (isActive && reorder.draggingKey != null) {
                val frame = withFrameNanos { it }
                if (dragged) reorder.autoScroll(edge,
                    speed * ((frame - previous) / 1_000_000_000f).coerceIn(0f, .032f), contentShift.value)
                previous = frame
            }
        }
        val latestContentTop by rememberUpdatedState(onContentTop)
        SideEffect {
            if (!editingLayout) {
                latestContentTop(anchoredOrigin ?: if (baselineIndex >= 0) baselineTop else resolvedTop)
            }
        }
        val inputEnabled = widgetInputEnabled && !editingLayout && !uiState.isLoadingSettings && !uiState.settingsLoadFailed
        // When an off-screen prefix has not been measured yet, align by the
        // marker's key. Measured prefixes use ordinary padding and scroll bounds.
        LaunchedEffect(reorder.keys, aboveHeights, baselineTop, baselineOffset, baselinePinned, reorder.draggingKey) {
            if (baselinePinned && baselineIndex >= 0 && baselineOffset != null && reorder.draggingKey == null) {
                if (anchoredOrigin != null) listState.requestScrollToItem(0,
                    with(density) { (0.dp - anchoredOrigin).coerceAtLeast(0.dp).roundToPx() })
                else listState.requestScrollToItem(baselineIndex, 0)
            }
        }
        Box(Modifier.fillMaxSize().statusBarContentFade()) {
        LazyColumn(
            state = listState,
            modifier = Modifier.fillMaxSize().graphicsLayer { translationY = contentShift.value }
                .overscroll(overscroll).nestedScroll(scrollConnection).testTag("home_content"),
            contentPadding = PaddingValues(
                top = (anchoredOrigin ?: if (baselineIndex >= 0) baselineTop else resolvedTop).coerceAtLeast(0.dp),
                bottom = if (baselineIndex >= 0 && (anchoredOrigin == null || anchoredOrigin < 0.dp))
                    (availableHeight - baselineTop).coerceAtLeast(72.dp + bottomInset) else 72.dp + bottomInset),
            userScrollEnabled = !editingLayout && reorder.draggingKey == null && !resizing,
            overscrollEffect = null,
        ) {
            itemsIndexed(reorder.keys.mapNotNull(entriesByKey::get), key = { _, entry -> FavoritesReorderState.itemKey(entry.key) }) { index, entry ->
                val grace = GraceWidget.fromKey(entry.key)
                val widget = drafts[entry.key] ?: entry.widget
                val app = uiState.findItem(entry.key)
                // Aurora V: contiguous favorites share one taller card; the
                // first row carries its title, the last closes the shape.
                val orderedEntries = reorder.keys.mapNotNull(entriesByKey::get)
                fun isFavorite(candidate: com.galaxyrio.gracelauncher.data.PopupItem?) =
                    candidate != null && GraceWidget.fromKey(candidate.key) == null &&
                        (drafts[candidate.key] ?: candidate.widget) == null &&
                        uiState.findItem(candidate.key) != null
                val favoriteCard = isFavorite(entry)
                val favoriteFirst = favoriteCard && !isFavorite(orderedEntries.getOrNull(index - 1))
                val favoriteLast = favoriteCard && !isFavorite(orderedEntries.getOrNull(index + 1))
                val dragging = reorder.draggingKey == entry.key
                val offset by rememberReorderTranslation(reorder, entry.key)
                var coordinates by remember { mutableStateOf<LayoutCoordinates?>(null) }
                val currentStart by rememberUpdatedState(startDrag)
                val currentDrag by rememberUpdatedState(drag)
                Box(Modifier.fillMaxWidth()
                    // Aurora V column: generous side margins, plus room on
                    // the right so the A–Z rail sits outside the cards.
                    .padding(
                        // Narrower column with generous margins; the extra
                        // room on the right keeps the A–Z rail outside.
                        // Approved reference: cards take ~62% of the width
                        // in a left column, A–Z breathing on the right.
                        start = if (widget?.widgetFullWidth == true) 0.dp else columnWidth * 0.07f,
                        end = if (widget?.widgetFullWidth == true) 0.dp else columnWidth * 0.31f,
                    )
                    .then(
                        if (favoriteCard) Modifier.auroraCardSegment(favoriteFirst, favoriteLast).padding(
                            top = if (favoriteFirst) 12.dp else 0.dp,
                            bottom = if (favoriteLast) 12.dp else 0.dp,
                        ) else Modifier,
                    )
                    .then(if (dragging) Modifier else Modifier.animateItem())
                    .zIndex(if (dragging || reorder.drop?.key == entry.key) 3f else if (selectedWidget == entry.key) 2f else 0f)
                    .graphicsLayer { translationY = offset }
                    .onGloballyPositioned { coordinates = it }
                    .onSizeChanged { itemHeights[entry.key] = it.height }
                    .testTag("home_item:${entry.key}")
                    .pointerInput(grace, inputEnabled, homeLayout.editingLocked) {
                        if (grace != null && grace != GraceWidget.Baseline && inputEnabled && !homeLayout.editingLocked) {
                            var previous = Offset.Zero
                            detectDragGesturesAfterLongPress(
                                onDragStart = {
                                    previous = coordinates?.localToRoot(it) ?: it
                                    currentStart(entry.key)
                                },
                                onDragEnd = { reorder.finish(false) },
                                onDragCancel = { reorder.finish(true) },
                            ) { change, _ ->
                                val root = coordinates?.localToRoot(change.position) ?: change.position
                                change.consume(); currentDrag(root.y - previous.y); previous = root
                            }
                        }
                    }) {
                    when {
                        grace == GraceWidget.Baseline -> Spacer(Modifier.fillMaxWidth().height(2.dp)
                            .testTag("home_baseline").onGloballyPositioned {
                                if (baselineOffset == null && baselinePinned && !listState.isScrollInProgress && inputEnabled) {
                                    val measured = ((it.positionInWindow().y - windowOffset.y - contentShift.value) / density.density - resolvedTop.value).coerceIn(0f, 1600f)
                                    capturedBaseline = measured
                                    actions.updateSettings { current ->
                                        if (current.homeLayout.baselineOffsetDp != null) current else
                                            current.copy(homeLayout = current.homeLayout.copy(baselineOffsetDp = measured))
                                    }
                                }
                            })
                        grace == GraceWidget.ClockCalendar -> Column(
                            // Without weather/agenda the right half would sit
                            // empty; keep the left edge aligned with the
                            // Favorites card but end the card sooner.
                            Modifier.fillMaxWidth().padding(bottom = 16.dp)
                                .auroraCardSegment(first = true, last = true)
                                .padding(top = 14.dp, bottom = 8.dp)
                                .testTag("aurora_today_card"),
                        ) {
                          AuroraCardContent {
                            Column {
                            AuroraCardTitle(
                                stringResource(R.string.usage_day),
                                Modifier.padding(horizontal = LauncherLayout.ContentInset + 8.dp),
                            )
                            HomeClockHeader(now, event, onDateClick, onClockClick,
                            onCalendarClick = onCalendarClick, onCalendarLongClick = onCalendarLongClick,
                            showBattery = false,
                            clockStyle = uiState.settings.clockStyle.auroraCompact(),
                            weather = uiState.weather.snapshot?.current.takeIf {
                                !uiState.isLoadingSettings && !uiState.settingsLoadFailed },
                            weatherSnapshot = uiState.weather.snapshot.takeIf {
                                !uiState.isLoadingSettings && !uiState.settingsLoadFailed },
                            showClock = true, showCalendar = true,
                            agendaEvents = uiState.events,
                            tasks = uiState.tasks.tasks, showTasks = uiState.settings.calendar.tasksOrg.enabled,
                            taskPreferences = uiState.settings.calendar.tasksOrg,
                            taskDaysAhead = uiState.settings.calendar.daysAhead,
                            onTaskClick = { onDateClick() },
                            calendarAboveClock = uiState.settings.calendarAboveClock,
                            deprioritizeAllDay = uiState.settings.calendar.deprioritizeAllDay,
                            interactive = inputEnabled, onLongClick = {}, onWeatherClick = onWeatherClick,
                            clockActive = inputEnabled)
                            }
                          }
                        }
                        // Keep the slot while empty so its height springs to zero instead of
                        // disappearing in one measure pass. Following rows flow into the gap.
                        grace == GraceWidget.Media -> Box(Modifier.fillMaxWidth().animateContentSize(
                            animationSpec = spring(dampingRatio = 1f, stiffness = 400f),
                        )) {
                            if (media != null) HomeMediaPlayer(media, onMediaCommand,
                                style = uiState.settings.mediaStyle,
                                iconDesign = uiState.settings.iconDesign?.design ?: IconDesign(),
                                albumContainerColor = rememberMediaAlbumContainerColor(media.artworkSeedColor, uiState.settings),
                                keepWhilePlaying = uiState.settings.mediaKeepWhilePlaying,
                                dismissResistance = uiState.settings.dismissResistance,
                                dismissThresholdDp = uiState.settings.dismissThresholdDp,
                                onDismiss = if (uiState.settings.mediaAlwaysVisible) null else onDismissMedia)
                        }
                        widget != null -> PopupWidgetItem(widget, selected = selectedWidget == entry.key,
                            enabled = inputEnabled, editable = !homeLayout.editingLocked, haptics = uiState.settings.allowHapticFeedback,
                            horizontalInset = LauncherLayout.ContentInset,
                            maxHeight = 1600,
                            onChange = { layout, save -> updateWidget(entry.key, layout, save) },
                            onResizing = { resizing = it }, onDragStart = { startDrag(entry.key) },
                            onDrag = drag, onDragEnd = { cancelled ->
                                reorder.finish(cancelled)
                                if (!cancelled && !homeLayout.editingLocked) selectedWidget = entry.key
                            })
                        app != null -> AuroraCardContent {
                        Column(Modifier.fillMaxWidth().padding(vertical = 1.dp)) {
                            if (favoriteFirst) AuroraCardTitle(
                                stringResource(R.string.settings_folder_favorites),
                                Modifier.padding(
                                    start = LauncherLayout.ContentInset + 8.dp,
                                    bottom = 4.dp,
                                ),
                            )
                            val categoryIcon = categoryIcons[homeContent.owners[entry.key]] ?: CategoryIcon.None
                            val folder = app.folderId?.let(favoriteFolders::get)
                            if (folder?.isWidgetStack == true) com.galaxyrio.gracelauncher.ui.widgets.WidgetStack(folder, uiState,
                                enabled = inputEnabled, onLongPress = { onEditFolder(folder) },
                                modifier = Modifier.padding(horizontal = LauncherLayout.ContentInset, vertical = 4.dp))
                            else if (folder?.isAppStack == true) AppStack(folder, uiState,
                                onLaunch = { item, bounds -> rowGestures.onLaunchAt?.invoke(item, bounds) ?: onLaunchApp(item) },
                                onDetails = onAppDetails, onEdit = { onEditFolder(folder) }, gestures = rowGestures,
                                modifier = Modifier.padding(horizontal = LauncherLayout.ContentInset - AppStackInset.dp, vertical = 4.dp))
                            else if (folder != null) FolderRow(folder, app = app,
                                highlighted = highlightedAppKey == folder.key,
                                notifications = uiState.notificationPreviewsFor(app),
                                onOpen = { onOpenFolder(folder, it) }, onLongClick = { onEditFolder(folder) },
                                onDrag = { bounds, expanded -> onFolderDrag(folder, bounds, expanded) },
                                onDragEnd = onFolderDragEnd,
                                gestures = rowGestures,
                                showLabel = uiState.settings.listAppearance.showNames(favorites = true),
                                categoryIcon = categoryIcon)
                            else LauncherAppRow(app, onClick = { onLaunchApp(app) }, onLongClick = { onAppDetails(app) },
                                usageText = favoriteUsageLabel(app, uiState),
                                onSwipeRight = { onAppShortcuts(app, it) }, gestures = rowGestures,
                                highlighted = highlightedAppKey == app.key,
                                notifications = uiState.notificationsFor(app, expanded = false),
                                showLabel = uiState.settings.listAppearance.showNames(favorites = true),
                                categoryIcon = categoryIcon)
                        }
                        }
                    }
                }
            }
        }
        }
        if (selectedLayout != null) Box(Modifier.fillMaxWidth()
            .padding(horizontal = 16.dp).offset(y = minimumTop).zIndex(4f)
            .onSizeChanged { measuredToolbarHeight = it.height }) {
            PopupWidgetControls(selectedLayout,
                onChange = { layout, save -> selectedWidget?.let { updateWidget(it, layout, save) } }, onDone = finishEditing,
                onDelete = {
                    selectedWidget?.let { key ->
                        drafts.remove(key)
                        selectedWidget = null
                        actions.updatePopup(homeContentOwner(), emptyList()) { current -> current.filterNot { it.key == key } }
                    }
                })
        }
        if (editingLayout) HomeEditHandle(
            label = stringResource(R.string.homepage_adjust_height), changed = topOffset != 0f, tag = "home_position_handle",
            onReset = { topOffset = 0f; onTopOffsetChange(0f) },
            onDelta = { delta ->
                val anchorOffset = if (baselineIndex >= 0) baselineOffset ?: 0f else 0f
                val current = (topSpace.value + topOffset + anchorOffset).coerceIn(minimumTop.value, maximumTop.value)
                topOffset = (current + delta).coerceIn(minimumTop.value, maximumTop.value) - topSpace.value - anchorOffset
            }, onFinished = { onTopOffsetChange(topOffset) },
            modifier = Modifier.padding(horizontal = uiState.settings.listAppearance.horizontalPadding)
                .offset(y = (if (baselineIndex >= 0) baselineTop else resolvedTop) - 20.dp))
    }
}

@Composable
internal fun LegacyHomeClockHeader(
    now: Instant,
    event: ScheduleEvent?,
    onDateClick: () -> Unit,
    onClockClick: () -> Unit,
    showBattery: Boolean,
    clockStyle: ClockStyle,
    weather: WeatherCurrent?,
    modifier: Modifier = Modifier,
    interactive: Boolean = true,
    clockTag: String = "home_clock",
    dateTag: String = "home_date",
    onLongClick: () -> Unit = {},
    onAnchorOffsetChange: (Int) -> Unit = {},
    showClock: Boolean = true,
    showCalendar: Boolean = true,
    calendarAboveClock: Boolean = false,
    onWeatherClick: () -> Unit = {},
    onCalendarClick: () -> Unit = onDateClick,
    onCalendarLongClick: (() -> Unit)? = null,
) {
    val appearance = LocalLauncherAppearance.current
    val visibility = clockStyle.effectiveVisibility
    val week = clockStyle.layout.week
    val clockVisible = showClock && visibility.showClock
    val weekdayVisible = showCalendar && visibility.showWeekday
    val dateVisible = showCalendar && visibility.showDate
    val battery = if (showCalendar && showBattery && visibility.showBattery) rememberBatteryState() else null
    val visibleWeather = weather?.takeIf { visibility.showWeather && it.temperature != null }
    val colors = ClockColorPart.entries.associateWith { resolvedFontColor(clockStyle.colors[it], onWallpaper = true) }
    val digitColors = listOf(ClockColorPart.HourTens, ClockColorPart.HourOnes, ClockColorPart.MinuteTens, ClockColorPart.MinuteOnes,
        ClockColorPart.SecondTens, ClockColorPart.SecondOnes)
        .map(colors::getValue)
    val context = LocalContext.current
    val locale = LocalConfiguration.current.locales[0]
    val clockText = formatHomeClock(now, DateFormat.is24HourFormat(context), locale, leadingZero = clockStyle.face.showLeadingZero)
    val weekdayLocale = remember(locale, week, clockStyle.face.useLatinLetters) {
        clockCalendarLocale(locale, week && clockStyle.face.useLatinLetters)
    }
    val weekday = clockCalendarDate(now, weekdayLocale, true, false,
        colors.getValue(ClockColorPart.Weekday), colors.getValue(ClockColorPart.Month), colors.getValue(ClockColorPart.Day)).text
    val dateText = clockCalendarDate(now, locale, weekdayVisible && !week, dateVisible,
        colors.getValue(ClockColorPart.Weekday), colors.getValue(ClockColorPart.Month), colors.getValue(ClockColorPart.Day))
    val calendarText = dateText
    val completeDate = clockCalendarDate(now, locale, true, true,
        colors.getValue(ClockColorPart.Weekday), colors.getValue(ClockColorPart.Month), colors.getValue(ClockColorPart.Day)).text
    val dateDescription = stringResource(R.string.date_calendar_action, completeDate)
    val clockDescription = stringResource(R.string.clock_action, clockText)
    val largeFaceVisible = if (week) weekdayVisible else clockVisible
    val smallClockVisible = week && clockVisible
    val agendaVisible = showCalendar && event != null
    val rowVisible = smallClockVisible || calendarText.isNotEmpty() || battery != null || visibleWeather != null
    val calendarContentVisible = rowVisible || agendaVisible
    val calendarAction = calendarContentVisible

    val clockContent: @Composable () -> Unit = {
        if (largeFaceVisible) ClockFace(
            time = if (week) weekday else clockText,
            style = clockStyle,
            modifier = Modifier
                .fillMaxWidth()
                .testTag(clockTag)
                .semantics { contentDescription = if (week) dateDescription else clockDescription }
                .then(if (interactive) Modifier.combinedClickable(
                    interactionSource = remember { MutableInteractionSource() }, indication = null,
                    onClick = if (week) onCalendarClick else onClockClick,
                    onLongClick = if (week) onCalendarLongClick ?: onLongClick else onLongClick,
                ) else Modifier)
                .padding(horizontal = LauncherLayout.ContentInset),
            color = if (week) colors.getValue(ClockColorPart.Weekday) else appearance.text,
            digitColors = digitColors.takeUnless { week },
        )
    }
    val calendarContent: @Composable () -> Unit = {
        val shape = LauncherLayout.RowShape
        val interactions = remember { MutableInteractionSource() }
        if (calendarContentVisible) Box(
            modifier = Modifier
                .fillMaxWidth()
                .testTag(dateTag)
                .then(if (calendarAction) Modifier.semantics { contentDescription = dateDescription } else Modifier)
                .then(if (interactive && calendarAction) Modifier.combinedClickable(
                    interactionSource = interactions,
                    indication = null,
                    role = Role.Button,
                    onClick = onDateClick,
                    onLongClick = onLongClick,
                ) else Modifier),
            propagateMinConstraints = true,
        ) {
            val dateStyle = MaterialTheme.typography.bodyLarge.copy(
                fontWeight = FontWeight.Normal,
                shadow = appearance.textShadow,
            )
            CompositionLocalProvider(LocalContentColor provides appearance.text) {
                Column(Modifier.padding(vertical = LauncherLayout.ContentInset)) {
                    if (rowVisible) Row(Modifier.padding(horizontal = LauncherLayout.ContentInset, vertical = 2.dp)) {
                        if (smallClockVisible) {
                            ClockTimeLabel(
                                time = clockText, style = clockStyle, textStyle = dateStyle,
                                modifier = Modifier.alignByBaseline().testTag("${clockTag}_time")
                                    .semantics { contentDescription = clockText },
                                color = appearance.text,
                                digitColors = digitColors,
                            )
                            if (calendarText.isNotEmpty() || battery != null) Text(" · ", modifier = Modifier.alignByBaseline(), color = appearance.text, style = dateStyle)
                        }
                        if (calendarText.isNotEmpty()) Text(
                            text = calendarText,
                            modifier = Modifier.weight(1f, fill = false).alignByBaseline().testTag("${dateTag}_text")
                                .then(if (interactive) Modifier.combinedClickable(
                                    interactionSource = remember { MutableInteractionSource() }, indication = null,
                                    onClick = onCalendarClick, onLongClick = onCalendarLongClick ?: onLongClick,
                                ) else Modifier),
                            color = appearance.text,
                            style = dateStyle,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                        )
                        if (battery != null) {
                            if (calendarText.isNotEmpty()) Spacer(Modifier.width(8.dp))
                            Text("${battery.percent}%", Modifier.alignByBaseline().then(if (interactive) Modifier.combinedClickable(
                                interactionSource = remember { MutableInteractionSource() }, indication = null,
                                onClick = {}, onLongClick = onLongClick,
                            ) else Modifier), color = batteryWarningColor(battery) ?: colors.getValue(ClockColorPart.Battery), style = dateStyle)
                        }
                        if (visibleWeather != null) {
                            if (smallClockVisible || calendarText.isNotEmpty() || battery != null) Spacer(Modifier.width(10.dp))
                            HomeWeather(visibleWeather, colors.getValue(ClockColorPart.Weather), dateStyle, Modifier.alignByBaseline(),
                                onClick = onWeatherClick.takeIf { interactive }, onLongClick = onLongClick.takeIf { interactive },
                                iconColor = colors.getValue(ClockColorPart.WeatherIcon))
                        }
                    }
                    if (agendaVisible) {
                        ScheduleLine(event = event, now = now, color = colors.getValue(ClockColorPart.Agenda))
                    }
                }
            }
            if (interactive && calendarAction) {
                // Keep the legacy calendar's rounded ripple separate from its text and icons.
                Box(Modifier.matchParentSize().clip(shape)
                    .indication(interactions, ripple(color = appearance.text)))
            }
        }
    }
    Column(modifier) {
        if (calendarAboveClock) calendarContent() else clockContent()
        Spacer(Modifier.height(if (largeFaceVisible && calendarContentVisible) 2.dp else 0.dp)
            .onGloballyPositioned { onAnchorOffsetChange(it.positionInParent().y.roundToInt()) })
        if (calendarAboveClock) clockContent() else calendarContent()
        if (largeFaceVisible || calendarContentVisible) Spacer(Modifier.height(ClockRegions().bottomPadding.dp))
    }
}

@Composable
internal fun ScheduleLine(event: ScheduleEvent, now: Instant, color: Color = LocalLauncherAppearance.current.text) {
    val appearance = LocalLauncherAppearance.current
    val remaining = eventRemainingText(event, now)
    val style = MaterialTheme.typography.bodyLarge.copy(
        fontWeight = FontWeight.Normal,
        shadow = appearance.textShadow,
    )
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .testTag("schedule_line")
            .padding(horizontal = LauncherLayout.ContentInset, vertical = 2.dp),
    ) {
        Text(
            text = event.title,
            // CJK fallback and Latin fonts can have different ascents at the same size.
            modifier = Modifier.weight(1f, fill = false).alignByBaseline().testTag("schedule_title"),
            style = style,
            color = color,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
        )
        Spacer(Modifier.width(5.dp))
        Text(
            text = "· $remaining",
            modifier = Modifier.alignByBaseline().testTag("schedule_remaining"),
            style = style,
            color = color,
            maxLines = 1,
        )
    }
}
