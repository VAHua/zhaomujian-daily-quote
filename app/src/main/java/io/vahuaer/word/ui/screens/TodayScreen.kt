package io.vahuaer.word.ui.screens

import android.content.Intent
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.animateContentSize
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.outlined.ContentCopy
import androidx.compose.material.icons.outlined.FavoriteBorder
import androidx.compose.material.icons.outlined.Refresh
import androidx.compose.material.icons.outlined.Share
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import io.vahuaer.word.data.WidgetSettings
import io.vahuaer.word.data.formatRefreshTime
import io.vahuaer.word.ui.AppViewModel
import io.vahuaer.word.ui.components.DiamondBadge
import io.vahuaer.word.ui.components.HairlineBox
import io.vahuaer.word.ui.components.SpineButton
import io.vahuaer.word.ui.components.SpineButtonStyle
import io.vahuaer.word.ui.components.SpineDivider
import io.vahuaer.word.ui.components.SpineIconBox
import io.vahuaer.word.ui.components.SpineScreenHeader
import io.vahuaer.word.ui.components.SpineStill
import io.vahuaer.word.ui.theme.SpineStillDimens
import io.vahuaer.word.ui.theme.SpineStillMotion
import io.vahuaer.word.ui.theme.SpineTheme
import io.vahuaer.word.ui.theme.SpineTypography
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@Composable
fun TodayScreen(
    viewModel: AppViewModel,
    onOpenWidgets: () -> Unit,
    onMessage: (String) -> Unit
) {
    val colors = SpineTheme.colors
    val type = SpineTheme.type
    val quote = viewModel.quote
    val isFavorite = viewModel.isFavorite(quote.text)
    val context = LocalContext.current
    val clipboard = LocalClipboardManager.current
    val today = remember {
        SimpleDateFormat("yyyy.MM.dd", Locale.CHINA).format(Date())
    }
    val weekday = remember {
        SimpleDateFormat("EEEE", Locale.CHINA).format(Date())
    }
    val badgeTime = remember(quote.fetchedAt) {
        if (quote.fetchedAt > 0L) {
            SimpleDateFormat("HH:mm", Locale.CHINA).format(Date(quote.fetchedAt))
        } else {
            "--:--"
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
    ) {
        Column(Modifier.padding(horizontal = SpineStillDimens.margin)) {
            Spacer(Modifier.height(8.dp))
            SpineScreenHeader(
                title = "今日",
                meta = "$today · $weekday",
                trailing = {
                    if (viewModel.loading) {
                        Box(
                            modifier = Modifier
                                .size(SpineStillDimens.iconBox)
                                .border(SpineStillDimens.boxStroke, colors.graphite)
                                .padding(10.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            CircularProgressIndicator(
                                modifier = Modifier.fillMaxSize(),
                                strokeWidth = 1.5.dp,
                                color = colors.ink
                            )
                        }
                    } else {
                        SpineIconBox(
                            icon = Icons.Outlined.Refresh,
                            contentDescription = "换一句",
                            onClick = viewModel::refresh,
                            borderColor = colors.graphite,
                            iconTint = colors.ink
                        )
                    }
                }
            )
            Spacer(Modifier.height(14.dp))
        }

        // Edge-to-edge silver-gelatin still with the single NOW PLAYING diamond
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(SpineStillDimens.heroStillHeight)
        ) {
            SpineStill(
                seed = quote.text.hashCode(),
                modifier = Modifier.fillMaxSize()
            )
            DiamondBadge(
                time = badgeTime,
                modifier = Modifier
                    .align(Alignment.BottomEnd)
                    .padding(end = SpineStillDimens.heroBadgeInset)
                    .offset(y = SpineStillDimens.heroBadgeOverhang)
            )
        }

        Spacer(Modifier.height(SpineStillDimens.heroBadgeOverhang + 22.dp))

        Column(Modifier.padding(horizontal = SpineStillDimens.margin)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Box(
                    modifier = Modifier
                        .size(7.dp)
                        .border(SpineStillDimens.boxStroke, colors.graphite, CircleShape)
                )
                Spacer(Modifier.width(7.dp))
                Text(
                    text = if (viewModel.loading) "正在取句 · LOADING" else "每日一言 · HITOKOTO",
                    style = type.meta,
                    color = colors.graphite
                )
            }

            Spacer(Modifier.height(10.dp))

            AnimatedContent(
                targetState = quote,
                modifier = Modifier.animateContentSize(
                    animationSpec = tween(SpineStillMotion.quoteIn)
                ),
                transitionSpec = {
                    (
                        fadeIn(tween(SpineStillMotion.quoteIn)) +
                            slideInVertically(
                                animationSpec = spring(
                                    dampingRatio = 0.82f,
                                    stiffness = 420f
                                ),
                                initialOffsetY = { it / 10 }
                            )
                        ) togetherWith (
                        fadeOut(tween(SpineStillMotion.quoteOut)) +
                            slideOutVertically(
                                animationSpec = tween(SpineStillMotion.quoteOut),
                                targetOffsetY = { -it / 14 }
                            )
                        )
                },
                label = "quote"
            ) { current ->
                Column {
                    Text(
                        text = current.text,
                        style = heroQuoteStyle(type, current.text.length),
                        color = colors.ink
                    )
                    Spacer(Modifier.height(10.dp))
                    Text(
                        text = current.attribution(),
                        style = type.meta,
                        color = colors.graphite
                    )
                }
            }

            Spacer(Modifier.height(14.dp))

            HairlineBox(
                modifier = Modifier.fillMaxWidth(),
                contentPadding = PaddingValues(0.dp)
            ) {
                Column {
                    FactRow(
                        key = "上次更新",
                        value = if (quote.fetchedAt <= 0L) {
                            "离线句子 · 联网后自动更新"
                        } else {
                            formatRefreshTime(quote.fetchedAt)
                        },
                        mono = quote.fetchedAt > 0L
                    )
                    SpineDivider()
                    FactRow(
                        key = "自动刷新",
                        value = "每 ${WidgetSettings.intervalLabel(viewModel.settings.intervalMinutes)}"
                    )
                    SpineDivider()
                    FactRow(
                        key = "小组件",
                        value = if (viewModel.settings.syncWidgets) "同步同一句" else "各自独立"
                    )
                }
            }

            Spacer(Modifier.height(22.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                SpineButton(
                    text = if (viewModel.loading) "正在换一句…" else "换一句",
                    onClick = viewModel::refresh,
                    enabled = !viewModel.loading,
                    loading = viewModel.loading,
                    style = SpineButtonStyle.Secondary,
                    modifier = Modifier.weight(1f)
                )
                SpineIconBox(
                    icon = if (isFavorite) Icons.Filled.Favorite else Icons.Outlined.FavoriteBorder,
                    contentDescription = if (isFavorite) "取消收藏" else "收藏",
                    onClick = {
                        val added = viewModel.toggleFavorite()
                        onMessage(if (added) "已收藏这句话" else "已取消收藏")
                    },
                    selected = isFavorite,
                    borderColor = if (isFavorite) colors.ink else colors.graphite,
                    iconTint = if (isFavorite) colors.ink else colors.graphite
                )
                SpineIconBox(
                    icon = Icons.Outlined.ContentCopy,
                    contentDescription = "复制",
                    onClick = {
                        clipboard.setText(AnnotatedString(quote.shareText()))
                        onMessage("已复制到剪贴板")
                    }
                )
                SpineIconBox(
                    icon = Icons.Outlined.Share,
                    contentDescription = "分享",
                    onClick = {
                        val intent = Intent(Intent.ACTION_SEND).apply {
                            this.type = "text/plain"
                            putExtra(Intent.EXTRA_TEXT, quote.shareText())
                        }
                        runCatching {
                            context.startActivity(Intent.createChooser(intent, "分享这句话"))
                        }.onFailure {
                            onMessage("没有找到可用的分享应用")
                        }
                    }
                )
            }

            Spacer(Modifier.height(SpineStillDimens.sectionGap))

            HairlineBox(modifier = Modifier.fillMaxWidth()) {
                Column {
                    Text(
                        text = "把今天留在桌面",
                        style = type.rowTitle,
                        color = colors.ink
                    )
                    Spacer(Modifier.height(4.dp))
                    Text(
                        text = "7 种样式 · 轻触换句 · 双击收藏",
                        style = type.bodySmall,
                        color = colors.graphite
                    )
                    Spacer(Modifier.height(12.dp))
                    SpineButton(
                        text = "挑样式",
                        onClick = onOpenWidgets,
                        style = SpineButtonStyle.Secondary,
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            }

            Spacer(Modifier.height(SpineStillDimens.sectionGap))

            Text(
                text = "句子来自「一言」开放接口 · hitokoto.cn",
                modifier = Modifier.fillMaxWidth(),
                style = type.data,
                color = colors.pewter,
                textAlign = TextAlign.Center
            )
            Spacer(Modifier.height(26.dp))
        }
    }
}

private fun heroQuoteStyle(type: SpineTypography, length: Int): TextStyle = when {
    length <= 24 -> type.quoteHero
    length <= 50 -> type.quoteHero.copy(fontSize = 22.sp, lineHeight = 29.sp)
    else -> type.quoteHero.copy(fontSize = 19.sp, lineHeight = 26.sp)
}

@Composable
private fun FactRow(
    key: String,
    value: String,
    mono: Boolean = false
) {
    val colors = SpineTheme.colors
    val type = SpineTheme.type
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = SpineStillDimens.boxInnerPadding, vertical = 11.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            text = key,
            style = type.labelSmall,
            color = colors.graphite
        )
        Spacer(Modifier.weight(1f))
        Spacer(Modifier.width(12.dp))
        Text(
            text = value,
            style = if (mono) type.dataLarge else type.body,
            color = colors.ink,
            textAlign = TextAlign.End,
            maxLines = 2
        )
    }
}
