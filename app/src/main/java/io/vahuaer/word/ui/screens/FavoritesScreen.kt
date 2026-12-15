package io.vahuaer.word.ui.screens

import android.content.Intent
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.outlined.ContentCopy
import androidx.compose.material.icons.outlined.Share
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import io.vahuaer.word.data.FavoriteQuote
import io.vahuaer.word.ui.AppViewModel
import io.vahuaer.word.ui.components.HairlineBox
import io.vahuaer.word.ui.components.SpineButton
import io.vahuaer.word.ui.components.SpineButtonStyle
import io.vahuaer.word.ui.components.SpineIconBox
import io.vahuaer.word.ui.components.SpineScreenHeader
import io.vahuaer.word.ui.theme.SpineStillDimens
import io.vahuaer.word.ui.theme.SpineTheme

@Composable
fun FavoritesScreen(
    viewModel: AppViewModel,
    onOpenToday: () -> Unit,
    onMessage: (String) -> Unit
) {
    val colors = SpineTheme.colors
    val type = SpineTheme.type
    val favorites = viewModel.favorites
    val context = LocalContext.current
    val clipboard = LocalClipboardManager.current

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(
            start = SpineStillDimens.margin,
            end = SpineStillDimens.margin,
            top = 8.dp,
            bottom = 26.dp
        )
    ) {
        item {
            SpineScreenHeader(
                title = "收藏",
                meta = "本地收藏 · 仅存本机 · 最多 200 条",
                trailing = {
                    HairlineBox(
                        modifier = Modifier.size(SpineStillDimens.iconBox),
                        contentPadding = PaddingValues(0.dp)
                    ) {
                        Box(
                            modifier = Modifier.fillMaxSize(),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = favorites.size.toString().padStart(2, '0'),
                                style = type.dataLarge,
                                color = if (favorites.isEmpty()) colors.pewter else colors.ink
                            )
                        }
                    }
                }
            )
            Spacer(Modifier.height(16.dp))
        }

        if (favorites.isEmpty()) {
            item {
                HairlineBox(
                    modifier = Modifier.fillMaxWidth(),
                    contentPadding = PaddingValues(16.dp)
                ) {
                    Column {
                        Text(
                            text = "ARCHIVE · 000",
                            style = type.data,
                            color = colors.pewter
                        )
                        Spacer(Modifier.height(10.dp))
                        Text(
                            text = "还没有收藏",
                            style = type.rowTitle,
                            color = colors.ink
                        )
                        Spacer(Modifier.height(8.dp))
                        Text(
                            text = "遇到喜欢的句子，点一下小爱心，它就会留在这里。",
                            style = type.body,
                            color = colors.graphite
                        )
                        Spacer(Modifier.height(16.dp))
                        SpineButton(
                            text = "去今日看看",
                            onClick = onOpenToday,
                            style = SpineButtonStyle.Secondary,
                            modifier = Modifier.fillMaxWidth()
                        )
                    }
                }
            }
        } else {
            itemsIndexed(
                items = favorites,
                key = { _, favorite -> favorite.quote.text }
            ) { index, favorite ->
                FavoriteRow(
                    index = index,
                    favorite = favorite,
                    onCopy = {
                        clipboard.setText(AnnotatedString(favorite.quote.shareText()))
                        onMessage("已复制到剪贴板")
                    },
                    onShare = {
                        val intent = Intent(Intent.ACTION_SEND).apply {
                            this.type = "text/plain"
                            putExtra(Intent.EXTRA_TEXT, favorite.quote.shareText())
                        }
                        runCatching {
                            context.startActivity(Intent.createChooser(intent, "分享这句话"))
                        }.onFailure {
                            onMessage("没有找到可用的分享应用")
                        }
                    },
                    onRemove = {
                        viewModel.removeFavorite(favorite.quote.text)
                        onMessage("已取消收藏")
                    }
                )
            }

            item {
                Spacer(Modifier.height(16.dp))
                Text(
                    text = "收藏只保存在本机，不会上传服务器。",
                    modifier = Modifier.fillMaxWidth(),
                    style = type.data,
                    color = colors.pewter,
                    textAlign = TextAlign.Center
                )
            }
        }
    }
}

@Composable
private fun FavoriteRow(
    index: Int,
    favorite: FavoriteQuote,
    onCopy: () -> Unit,
    onShare: () -> Unit,
    onRemove: () -> Unit
) {
    val colors = SpineTheme.colors
    val type = SpineTheme.type
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .drawBehind {
                drawLine(
                    color = colors.silver,
                    start = Offset(0f, size.height),
                    end = Offset(size.width, size.height),
                    strokeWidth = SpineStillDimens.hairline.toPx()
                )
            }
            .padding(vertical = 14.dp)
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Text(
                text = "NO. ${(index + 1).toString().padStart(2, '0')}",
                style = type.data,
                color = colors.pewter
            )
            Spacer(Modifier.weight(1f))
            Text(
                text = "收藏于 ${favorite.savedLabel()}",
                style = type.data,
                color = colors.pewter
            )
        }
        Spacer(Modifier.height(8.dp))
        Text(
            text = favorite.quote.text,
            style = type.quoteBody,
            color = colors.ink,
            maxLines = 8,
            overflow = TextOverflow.Ellipsis
        )
        Spacer(Modifier.height(6.dp))
        Text(
            text = favorite.quote.attribution(),
            style = type.meta,
            color = colors.graphite
        )
        Spacer(Modifier.height(8.dp))
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp, Alignment.End),
            verticalAlignment = Alignment.CenterVertically
        ) {
            SpineIconBox(
                icon = Icons.Outlined.ContentCopy,
                contentDescription = "复制",
                onClick = onCopy
            )
            SpineIconBox(
                icon = Icons.Outlined.Share,
                contentDescription = "分享",
                onClick = onShare
            )
            SpineIconBox(
                icon = Icons.Filled.Favorite,
                contentDescription = "取消收藏",
                onClick = onRemove,
                selected = true,
                borderColor = colors.ink,
                iconTint = colors.ink
            )
        }
    }
}
