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
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.outlined.ContentCopy
import androidx.compose.material.icons.outlined.FavoriteBorder
import androidx.compose.material.icons.outlined.Refresh
import androidx.compose.material.icons.outlined.Share
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LocalContentColor
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import io.vahuaer.word.data.WidgetSettings
import io.vahuaer.word.data.formatRefreshTime
import io.vahuaer.word.ui.AppViewModel
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@Composable
fun TodayScreen(
    viewModel: AppViewModel,
    onOpenWidgets: () -> Unit,
    onMessage: (String) -> Unit
) {
    val colors = MaterialTheme.colorScheme
    val quote = viewModel.quote
    val isFavorite = viewModel.isFavorite(quote.text)
    val context = LocalContext.current
    val clipboard = LocalClipboardManager.current
    val today = remember {
        SimpleDateFormat("M月d日 EEEE", Locale.CHINA).format(Date())
    }
    val refreshInteraction = remember { MutableInteractionSource() }
    val refreshPressed by refreshInteraction.collectIsPressedAsState()
    val refreshScale by androidx.compose.animation.core.animateFloatAsState(
        targetValue = if (refreshPressed) 0.96f else 1f,
        animationSpec = spring(dampingRatio = 0.6f, stiffness = 700f),
        label = "refreshScale"
    )

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(
                Brush.verticalGradient(
                    listOf(colors.background, colors.surfaceContainerLow)
                )
            )
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 24.dp)
    ) {
        Spacer(Modifier.height(26.dp))

        Row(verticalAlignment = Alignment.CenterVertically) {
            Column(Modifier.weight(1f)) {
                Text(
                    text = "朝暮笺",
                    style = MaterialTheme.typography.displaySmall.copy(fontSize = 30.sp),
                    color = colors.onBackground
                )
                Spacer(Modifier.height(4.dp))
                Text(
                    text = today,
                    style = MaterialTheme.typography.bodySmall,
                    color = colors.onSurfaceVariant
                )
            }
            if (viewModel.loading) {
                CircularProgressIndicator(
                    modifier = Modifier.size(20.dp),
                    strokeWidth = 2.dp,
                    color = colors.primary
                )
            } else {
                Box(
                    modifier = Modifier
                        .size(9.dp)
                        .background(colors.tertiary, CircleShape)
                )
            }
        }

        Spacer(Modifier.height(24.dp))

        Card(
            modifier = Modifier
                .fillMaxWidth()
                .animateContentSize(
                    animationSpec = spring(
                        dampingRatio = 0.86f,
                        stiffness = 380f
                    )
                ),
            shape = RoundedCornerShape(30.dp),
            colors = CardDefaults.cardColors(containerColor = colors.surface),
            border = BorderStroke(1.dp, colors.outlineVariant.copy(alpha = 0.55f)),
            elevation = CardDefaults.cardElevation(defaultElevation = 0.dp)
        ) {
            Column(Modifier.padding(horizontal = 26.dp, vertical = 22.dp)) {
                Text(
                    text = "“",
                    fontFamily = FontFamily.Serif,
                    fontSize = 58.sp,
                    lineHeight = 46.sp,
                    color = colors.primary.copy(alpha = 0.38f)
                )

                AnimatedContent(
                    targetState = quote,
                    transitionSpec = {
                        (
                            fadeIn(tween(durationMillis = 260)) +
                                slideInVertically(
                                    animationSpec = spring(
                                        dampingRatio = 0.82f,
                                        stiffness = 420f
                                    ),
                                    initialOffsetY = { it / 10 }
                                )
                            ) togetherWith (
                            fadeOut(tween(durationMillis = 150)) +
                                slideOutVertically(
                                    animationSpec = tween(durationMillis = 180),
                                    targetOffsetY = { -it / 14 }
                                )
                            )
                    },
                    label = "quote"
                ) { current ->
                    Column {
                        Text(
                            text = current.text,
                            fontFamily = FontFamily.Serif,
                            fontSize = 25.sp,
                            lineHeight = 39.sp,
                            fontWeight = FontWeight.Medium,
                            color = colors.onSurface
                        )
                        Spacer(Modifier.height(16.dp))
                        Text(
                            text = current.attribution(),
                            modifier = Modifier.fillMaxWidth(),
                            style = MaterialTheme.typography.bodySmall,
                            color = colors.onSurfaceVariant,
                            textAlign = TextAlign.End
                        )
                    }
                }

                Spacer(Modifier.height(22.dp))
                HorizontalDivider(color = colors.outlineVariant.copy(alpha = 0.55f))
                Spacer(Modifier.height(14.dp))

                Row(verticalAlignment = Alignment.CenterVertically) {
                    FilledTonalButton(
                        onClick = viewModel::refresh,
                        enabled = !viewModel.loading,
                        interactionSource = refreshInteraction,
                        modifier = Modifier.graphicsLayer {
                            scaleX = refreshScale
                            scaleY = refreshScale
                        },
                        colors = ButtonDefaults.filledTonalButtonColors(
                            containerColor = colors.primaryContainer,
                            contentColor = colors.onPrimaryContainer
                        )
                    ) {
                        if (viewModel.loading) {
                            CircularProgressIndicator(
                                modifier = Modifier.size(16.dp),
                                strokeWidth = 2.dp,
                                color = LocalContentColor.current
                            )
                        } else {
                            Icon(
                                imageVector = Icons.Outlined.Refresh,
                                contentDescription = null,
                                modifier = Modifier.size(18.dp)
                            )
                        }
                        Spacer(Modifier.width(8.dp))
                        Text("换一句")
                    }

                    Spacer(Modifier.weight(1f))

                    IconButton(
                        onClick = {
                            val added = viewModel.toggleFavorite()
                            onMessage(if (added) "已收藏这句话" else "已取消收藏")
                        }
                    ) {
                        Icon(
                            imageVector = if (isFavorite) {
                                Icons.Filled.Favorite
                            } else {
                                Icons.Outlined.FavoriteBorder
                            },
                            contentDescription = if (isFavorite) "取消收藏" else "收藏",
                            tint = if (isFavorite) colors.tertiary else colors.onSurfaceVariant
                        )
                    }

                    IconButton(
                        onClick = {
                            clipboard.setText(AnnotatedString(quote.shareText()))
                            onMessage("已复制到剪贴板")
                        }
                    ) {
                        Icon(
                            imageVector = Icons.Outlined.ContentCopy,
                            contentDescription = "复制",
                            tint = colors.onSurfaceVariant
                        )
                    }
                    IconButton(
                        onClick = {
                            val intent = Intent(Intent.ACTION_SEND).apply {
                                type = "text/plain"
                                putExtra(Intent.EXTRA_TEXT, quote.shareText())
                            }
                            runCatching {
                                context.startActivity(Intent.createChooser(intent, "分享这句话"))
                            }.onFailure {
                                onMessage("没有找到可用的分享应用")
                            }
                        }
                    ) {
                        Icon(
                            imageVector = Icons.Outlined.Share,
                            contentDescription = "分享",
                            tint = colors.onSurfaceVariant
                        )
                    }
                }
            }
        }

        Spacer(Modifier.height(16.dp))
        Text(
            text = if (quote.fetchedAt <= 0L) {
                "离线句子 · 联网后会自动更新"
            } else {
                "上次更新 ${formatRefreshTime(quote.fetchedAt)} · 每 ${
                    WidgetSettings.intervalLabel(viewModel.settings.intervalMinutes)
                }自动刷新"
            },
            modifier = Modifier.padding(start = 4.dp),
            style = MaterialTheme.typography.labelSmall,
            color = colors.onSurfaceVariant.copy(alpha = 0.75f)
        )

        Spacer(Modifier.height(22.dp))

        WidgetPromoCard(onOpenWidgets = onOpenWidgets)

        Spacer(Modifier.height(24.dp))
        Text(
            text = "句子来自「一言」开放接口 · hitokoto.cn",
            modifier = Modifier.fillMaxWidth(),
            style = MaterialTheme.typography.labelSmall,
            color = colors.onSurfaceVariant.copy(alpha = 0.6f),
            textAlign = TextAlign.Center
        )
        Spacer(Modifier.height(28.dp))
    }
}

@Composable
private fun WidgetPromoCard(onOpenWidgets: () -> Unit) {
    val colors = MaterialTheme.colorScheme
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(26.dp),
        colors = CardDefaults.cardColors(containerColor = colors.primaryContainer),
        elevation = CardDefaults.cardElevation(defaultElevation = 0.dp)
    ) {
        Row(
            modifier = Modifier.padding(20.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(Modifier.weight(1f)) {
                Text(
                    text = "把今天留在桌面",
                    style = MaterialTheme.typography.titleLarge,
                    color = colors.onPrimaryContainer
                )
                Spacer(Modifier.height(4.dp))
                Text(
                    text = "7 种样式 · 轻触换句 · 双击收藏",
                    style = MaterialTheme.typography.bodySmall,
                    color = colors.onPrimaryContainer.copy(alpha = 0.75f)
                )
            }
            Spacer(Modifier.width(10.dp))
            FilledTonalButton(
                onClick = onOpenWidgets,
                colors = ButtonDefaults.filledTonalButtonColors(
                    containerColor = colors.surface,
                    contentColor = colors.primary
                )
            ) {
                Text("挑样式")
            }
        }
    }
}
