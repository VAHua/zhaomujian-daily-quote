package io.vahuaer.word.ui

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.background
import androidx.compose.foundation.gestures.detectHorizontalDragGestures
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.FormatQuote
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.Widgets
import androidx.compose.material.icons.outlined.FavoriteBorder
import androidx.compose.material.icons.outlined.FormatQuote
import androidx.compose.material.icons.outlined.Settings
import androidx.compose.material.icons.outlined.Widgets
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.unit.dp
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.compose.LifecycleEventEffect
import androidx.lifecycle.viewmodel.compose.viewModel
import io.vahuaer.word.BuildConfig
import io.vahuaer.word.ui.components.SpineRail
import io.vahuaer.word.ui.components.SpineTabBar
import io.vahuaer.word.ui.components.SpineTabItem
import io.vahuaer.word.ui.screens.AboutScreen
import io.vahuaer.word.ui.screens.FavoritesScreen
import io.vahuaer.word.ui.screens.SettingsScreen
import io.vahuaer.word.ui.screens.TodayScreen
import io.vahuaer.word.ui.screens.UpdateDialog
import io.vahuaer.word.ui.screens.WidgetsScreen
import io.vahuaer.word.ui.screens.rememberUpdateOpener
import io.vahuaer.word.ui.theme.SpineStillDimens
import io.vahuaer.word.ui.theme.SpineStillMotion
import io.vahuaer.word.ui.theme.SpineTheme
import kotlinx.coroutines.launch
import kotlin.math.abs

private enum class Tab(val label: String, val iconOutlined: androidx.compose.ui.graphics.vector.ImageVector, val iconFilled: androidx.compose.ui.graphics.vector.ImageVector) {
    TODAY("今日", Icons.Outlined.FormatQuote, Icons.Filled.FormatQuote),
    FAVORITES("收藏", Icons.Outlined.FavoriteBorder, Icons.Filled.Favorite),
    WIDGETS("小组件", Icons.Outlined.Widgets, Icons.Filled.Widgets),
    SETTINGS("设置", Icons.Outlined.Settings, Icons.Filled.Settings)
}

@Composable
fun AWordRoot(viewModel: AppViewModel = viewModel()) {
    val colors = SpineTheme.colors
    val type = SpineTheme.type
    var selectedTab by rememberSaveable { mutableIntStateOf(0) }
    var showAbout by rememberSaveable { mutableStateOf(false) }
    val snackbarHostState = remember { SnackbarHostState() }
    val scope = rememberCoroutineScope()
    val haptics = LocalHapticFeedback.current

    val showMessage: (String) -> Unit = { message ->
        scope.launch { snackbarHostState.showSnackbar(message) }
    }
    val openUpdateDownload = rememberUpdateOpener(showMessage)

    LaunchedEffect(viewModel.error) {
        val message = viewModel.error
        if (message != null) {
            snackbarHostState.showSnackbar(message)
            viewModel.clearError()
        }
    }

    LifecycleEventEffect(Lifecycle.Event.ON_RESUME) {
        viewModel.onResumed()
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(colors.canvas)
    ) {
        Column(Modifier.fillMaxSize()) {
            Row(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth()
                    .statusBarsPadding()
                    .then(if (showAbout) Modifier.navigationBarsPadding() else Modifier)
            ) {
                SpineRail(modifier = Modifier.fillMaxHeight())
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxHeight()
                        .pointerInput(showAbout, selectedTab) {
                            if (!showAbout) {
                                var totalDrag = 0f
                                detectHorizontalDragGestures(
                                    onDragStart = { totalDrag = 0f },
                                    onHorizontalDrag = { change, dragAmount ->
                                        totalDrag += dragAmount
                                        change.consume()
                                    },
                                    onDragEnd = {
                                        if (abs(totalDrag) > 72.dp.toPx()) {
                                            val next = if (totalDrag < 0) {
                                                (selectedTab + 1).coerceAtMost(Tab.entries.lastIndex)
                                            } else {
                                                (selectedTab - 1).coerceAtLeast(0)
                                            }
                                            if (next != selectedTab) {
                                                selectedTab = next
                                                haptics.performHapticFeedback(
                                                    HapticFeedbackType.TextHandleMove
                                                )
                                            }
                                        }
                                    }
                                )
                            }
                        }
                ) {
                    if (showAbout) {
                        AboutScreen(
                            viewModel = viewModel,
                            onBack = { showAbout = false },
                            onMessage = showMessage
                        )
                    } else {
                        AnimatedContent(
                            targetState = selectedTab,
                            modifier = Modifier.fillMaxSize(),
                            transitionSpec = {
                                val direction = if (targetState > initialState) 1 else -1
                                (
                                    fadeIn(tween(SpineStillMotion.tabFadeIn)) +
                                        slideInHorizontally(tween(SpineStillMotion.tabSlideIn)) {
                                            direction * it / 12
                                        }
                                    ) togetherWith (
                                    fadeOut(tween(SpineStillMotion.tabFadeOut)) +
                                        slideOutHorizontally(tween(SpineStillMotion.tabSlideOut)) {
                                            -direction * it / 16
                                        }
                                    )
                            },
                            label = "tab"
                        ) { index ->
                            when (Tab.entries[index]) {
                                Tab.TODAY -> TodayScreen(
                                    viewModel = viewModel,
                                    onOpenWidgets = { selectedTab = Tab.WIDGETS.ordinal },
                                    onMessage = showMessage
                                )

                                Tab.FAVORITES -> FavoritesScreen(
                                    viewModel = viewModel,
                                    onOpenToday = { selectedTab = Tab.TODAY.ordinal },
                                    onMessage = showMessage
                                )

                                Tab.WIDGETS -> WidgetsScreen(
                                    viewModel = viewModel,
                                    onMessage = showMessage
                                )

                                Tab.SETTINGS -> SettingsScreen(
                                    viewModel = viewModel,
                                    onOpenAbout = { showAbout = true },
                                    onMessage = showMessage
                                )
                            }
                        }
                    }
                }
            }
            if (!showAbout) {
                SpineTabBar(
                    items = Tab.entries.map { tab ->
                        SpineTabItem(
                            label = tab.label,
                            iconOutlined = tab.iconOutlined,
                            iconFilled = tab.iconFilled
                        )
                    },
                    selectedIndex = selectedTab,
                    onSelect = { selectedTab = it },
                    modifier = Modifier.navigationBarsPadding()
                )
            }
        }

        SnackbarHost(
            hostState = snackbarHostState,
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .navigationBarsPadding()
                .padding(horizontal = SpineStillDimens.margin)
                .padding(
                    bottom = if (showAbout) {
                        18.dp
                    } else {
                        SpineStillDimens.tabHeight + 12.dp
                    }
                )
        ) { data ->
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(colors.ink)
                    .padding(horizontal = 14.dp, vertical = 12.dp)
            ) {
                Text(
                    text = data.visuals.message,
                    style = type.bodySmall,
                    color = colors.onInk
                )
            }
        }

        if (viewModel.showUpdateDialog) {
            UpdateDialog(
                currentVersion = BuildConfig.VERSION_NAME,
                checking = viewModel.updateChecking,
                latest = viewModel.latestRelease,
                error = viewModel.updateError,
                onDismiss = viewModel::dismissUpdateDialog,
                onRetry = { viewModel.checkForUpdates() },
                onDownload = { update ->
                    openUpdateDownload(update)
                    viewModel.dismissUpdateDialog()
                }
            )
        }
    }
}
