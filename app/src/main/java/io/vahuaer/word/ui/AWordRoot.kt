package io.vahuaer.word.ui

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.gestures.detectHorizontalDragGestures
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.FavoriteBorder
import androidx.compose.material.icons.outlined.FormatQuote
import androidx.compose.material.icons.outlined.Settings
import androidx.compose.material.icons.outlined.Widgets
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.Scaffold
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
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.unit.dp
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.compose.LifecycleEventEffect
import androidx.lifecycle.viewmodel.compose.viewModel
import io.vahuaer.word.ui.screens.AboutScreen
import io.vahuaer.word.ui.screens.FavoritesScreen
import io.vahuaer.word.ui.screens.SettingsScreen
import io.vahuaer.word.ui.screens.TodayScreen
import io.vahuaer.word.ui.screens.WidgetsScreen
import kotlinx.coroutines.launch
import kotlin.math.abs

private enum class Tab(val label: String, val icon: ImageVector) {
    TODAY("今日", Icons.Outlined.FormatQuote),
    FAVORITES("收藏", Icons.Outlined.FavoriteBorder),
    WIDGETS("小组件", Icons.Outlined.Widgets),
    SETTINGS("设置", Icons.Outlined.Settings)
}

@Composable
fun AWordRoot(viewModel: AppViewModel = viewModel()) {
    var selectedTab by rememberSaveable { mutableIntStateOf(0) }
    var showAbout by rememberSaveable { mutableStateOf(false) }
    val snackbarHostState = remember { SnackbarHostState() }
    val scope = rememberCoroutineScope()
    val haptics = LocalHapticFeedback.current

    val showMessage: (String) -> Unit = { message ->
        scope.launch { snackbarHostState.showSnackbar(message) }
    }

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

    Scaffold(
        containerColor = MaterialTheme.colorScheme.background,
        snackbarHost = { SnackbarHost(snackbarHostState) },
        bottomBar = {
            if (!showAbout) {
                NavigationBar(
                    containerColor = MaterialTheme.colorScheme.surfaceContainer
                ) {
                    Tab.entries.forEachIndexed { index, tab ->
                        NavigationBarItem(
                            selected = selectedTab == index,
                            onClick = { selectedTab = index },
                            icon = { Icon(tab.icon, contentDescription = tab.label) },
                            label = { Text(tab.label) }
                        )
                    }
                }
            }
        }
    ) { innerPadding ->
        Box(
            Modifier
                .fillMaxSize()
                .padding(innerPadding)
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
                            fadeIn(tween(200)) +
                                slideInHorizontally(tween(260)) {
                                    direction * it / 12
                                }
                            ) togetherWith (
                            fadeOut(tween(140)) +
                                slideOutHorizontally(tween(180)) {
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
                            onOpenAbout = { showAbout = true }
                        )
                    }
                }
            }
        }
    }
}
