package io.vahuaer.word.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Add
import androidx.compose.material.icons.outlined.Widgets
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import io.vahuaer.word.data.Quote
import io.vahuaer.word.data.QuoteAlignment
import io.vahuaer.word.ui.AppViewModel
import io.vahuaer.word.widget.WidgetStyle
import io.vahuaer.word.widget.requestPinWidget

@Composable
fun WidgetsScreen(
    viewModel: AppViewModel,
    onMessage: (String) -> Unit
) {
    val colors = MaterialTheme.colorScheme
    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(start = 24.dp, end = 24.dp, top = 26.dp, bottom = 28.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        item {
            Text(
                text = "桌面小组件",
                style = MaterialTheme.typography.displaySmall.copy(fontSize = 32.sp),
                color = colors.onBackground
            )
            Spacer(Modifier.height(6.dp))
            Text(
                text = "挑一种语气，让一句话陪你一整天。",
                style = MaterialTheme.typography.bodyMedium,
                color = colors.onSurfaceVariant
            )
        }

        item {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(20.dp))
                    .background(colors.secondaryContainer)
                    .padding(horizontal = 18.dp, vertical = 14.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Icon(
                    imageVector = Icons.Outlined.Widgets,
                    contentDescription = null,
                    tint = colors.onSecondaryContainer,
                    modifier = Modifier.size(20.dp)
                )
                Spacer(Modifier.width(12.dp))
                Text(
                    text = "点「添加」直接钉到桌面；也可以长按桌面空白处，从小组件列表里选择。",
                    style = MaterialTheme.typography.bodySmall,
                    color = colors.onSecondaryContainer
                )
            }
        }

        items(WidgetStyle.entries, key = { it.key }) { style ->
            WidgetStyleCard(
                style = style,
                quote = viewModel.quote,
                showSource = viewModel.settings.showSource,
                showDate = viewModel.settings.showDate,
                quoteAlignment = viewModel.settings.quoteAlignment,
                transparentTextColor = viewModel.settings.transparentTextColor,
                quoteTextSizeSp = viewModel.settings.quoteTextSizeSp,
                metaTextSizeSp = viewModel.settings.metaTextSizeSp,
                textShadow = viewModel.settings.textShadow,
                onMessage = onMessage
            )
        }

        item {
            Text(
                text = "轻触桌面上的小组件换一句，双击收藏当前句子；自动刷新间隔在「设置」里调整。",
                style = MaterialTheme.typography.bodySmall,
                color = colors.onSurfaceVariant.copy(alpha = 0.8f),
                modifier = Modifier.padding(horizontal = 4.dp, vertical = 4.dp)
            )
        }
    }
}

@Composable
private fun WidgetStyleCard(
    style: WidgetStyle,
    quote: Quote,
    showSource: Boolean,
    showDate: Boolean,
    quoteAlignment: QuoteAlignment,
    transparentTextColor: Int,
    quoteTextSizeSp: Int,
    metaTextSizeSp: Int,
    textShadow: Boolean,
    onMessage: (String) -> Unit
) {
    val colors = MaterialTheme.colorScheme
    val context = LocalContext.current
    val label = stringResource(style.labelRes)

    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(26.dp),
        colors = CardDefaults.cardColors(containerColor = colors.surface),
        border = BorderStroke(1.dp, colors.outlineVariant.copy(alpha = 0.5f)),
        elevation = CardDefaults.cardElevation(defaultElevation = 0.dp)
    ) {
        Column {
            WidgetMiniPreview(
                style = style,
                quote = quote,
                showSource = showSource,
                showDate = showDate,
                quoteAlignment = quoteAlignment,
                transparentTextColor = transparentTextColor,
                quoteTextSizeSp = quoteTextSizeSp,
                metaTextSizeSp = metaTextSizeSp,
                textShadow = textShadow,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(start = 14.dp, end = 14.dp, top = 14.dp)
            )
            Row(
                modifier = Modifier.padding(start = 20.dp, end = 14.dp, top = 14.dp, bottom = 16.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(Modifier.weight(1f)) {
                    Text(
                        text = label,
                        style = MaterialTheme.typography.titleMedium,
                        color = colors.onSurface,
                        fontFamily = FontFamily.Serif,
                        fontWeight = FontWeight.Medium
                    )
                    Text(
                        text = stringResource(style.descriptionRes),
                        style = MaterialTheme.typography.bodySmall,
                        color = colors.onSurfaceVariant
                    )
                }
                Spacer(Modifier.width(10.dp))
                FilledTonalButton(
                    onClick = {
                        val success = requestPinWidget(context, style)
                        onMessage(
                            if (success) {
                                "请在桌面确认添加「$label」"
                            } else {
                                "当前桌面不支持一键添加，请长按桌面空白处添加"
                            }
                        )
                    },
                    colors = androidx.compose.material3.ButtonDefaults.filledTonalButtonColors(
                        containerColor = colors.primaryContainer,
                        contentColor = colors.onPrimaryContainer
                    )
                ) {
                    Icon(
                        imageVector = Icons.Outlined.Add,
                        contentDescription = null,
                        modifier = Modifier.size(17.dp)
                    )
                    Spacer(Modifier.width(6.dp))
                    Text("添加")
                }
            }
        }
    }
}

private data class PreviewLook(
    val background: Brush,
    val border: Color,
    val title: Color,
    val text: Color,
    val sub: Color,
    val accent: Color,
    val serif: Boolean,
    val label: String
)

@Composable
private fun WidgetMiniPreview(
    style: WidgetStyle,
    quote: Quote,
    showSource: Boolean,
    showDate: Boolean,
    quoteAlignment: QuoteAlignment,
    transparentTextColor: Int,
    quoteTextSizeSp: Int,
    metaTextSizeSp: Int,
    textShadow: Boolean,
    modifier: Modifier = Modifier
) {
    val shape = RoundedCornerShape(18.dp)
    val look = previewLook(style, transparentTextColor)
    val author = quote.attribution()
    val isTransparent = style == WidgetStyle.TRANSPARENT
    val textAlign = quoteAlignment.toTextAlign()
    val quoteFontSize = if (quoteTextSizeSp > 0) {
        (quoteTextSizeSp * 0.8f).coerceIn(9f, 17f).sp
    } else {
        12.sp
    }
    val metaFontSize = if (metaTextSizeSp > 0) {
        (metaTextSizeSp * 0.9f).coerceIn(6f, 12f).sp
    } else {
        8.sp
    }
    val previewShadow = if (textShadow) {
        androidx.compose.ui.graphics.Shadow(
            color = Color.Black.copy(alpha = 0.5f),
            offset = androidx.compose.ui.geometry.Offset(0f, 1f),
            blurRadius = 4f
        )
    } else {
        null
    }
    val authorAlignment = when (quoteAlignment) {
        QuoteAlignment.START -> Alignment.BottomStart
        QuoteAlignment.CENTER -> Alignment.BottomCenter
        QuoteAlignment.END -> Alignment.BottomEnd
    }

    Box(
        modifier = modifier
            .aspectRatio(if (isTransparent) 3.6f else 2.15f)
            .clip(shape)
            .background(look.background)
            .border(1.dp, look.border, shape)
            .padding(horizontal = 14.dp, vertical = 12.dp)
    ) {
        if (isTransparent) {
            Box(Modifier.fillMaxSize()) {
                if (showDate) {
                    Text(
                        text = "更新 12.13",
                        modifier = Modifier.align(Alignment.TopEnd),
                        fontSize = 7.sp,
                        color = look.sub
                    )
                }
                Text(
                    text = quote.text,
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(
                            top = if (showDate) 12.dp else 0.dp,
                            bottom = if (showSource) 12.dp else 0.dp
                        ),
                    style = MaterialTheme.typography.bodyMedium.copy(
                        shadow = previewShadow
                    ),
                    fontFamily = FontFamily.Serif,
                    fontSize = quoteFontSize,
                    lineHeight = 17.sp,
                    color = look.text,
                    textAlign = textAlign,
                    maxLines = 3,
                    overflow = TextOverflow.Ellipsis
                )
                if (showSource) {
                    Text(
                        text = author,
                        modifier = Modifier
                            .align(authorAlignment)
                            .fillMaxWidth(),
                        style = MaterialTheme.typography.bodySmall.copy(
                            shadow = previewShadow
                        ),
                        fontSize = metaFontSize,
                        color = look.accent,
                        textAlign = textAlign,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }
            return@Box
        }

        Column(Modifier.fillMaxSize()) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                if (style == WidgetStyle.GLASS) {
                    Box(
                        Modifier
                            .size(5.dp)
                            .background(look.accent, CircleShape)
                    )
                    Spacer(Modifier.width(6.dp))
                }
                Text(
                    text = look.label,
                    fontSize = 7.5.sp,
                    lineHeight = 10.sp,
                    letterSpacing = 1.3.sp,
                    fontWeight = FontWeight.Bold,
                    color = look.title
                )
                Spacer(Modifier.weight(1f))
                if (style == WidgetStyle.PAPER) {
                    Box(
                        modifier = Modifier
                            .size(18.dp)
                            .background(Color(0xFFA8422F), RoundedCornerShape(4.dp)),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = "言",
                            fontSize = 8.sp,
                            color = Color.White
                        )
                    }
                    if (showDate) Spacer(Modifier.width(6.dp))
                }
                if (showDate) {
                    Text(
                        text = "12.13",
                        fontSize = 8.sp,
                        color = look.sub
                    )
                }
            }

            Spacer(Modifier.height(6.dp))

            Text(
                text = quote.text,
                modifier = Modifier.weight(1f),
                style = MaterialTheme.typography.bodyMedium.copy(
                    shadow = previewShadow
                ),
                fontFamily = if (look.serif) FontFamily.Serif else FontFamily.SansSerif,
                fontSize = quoteFontSize,
                lineHeight = 17.sp,
                color = look.text,
                textAlign = textAlign,
                maxLines = 3,
                overflow = TextOverflow.Ellipsis
            )

            if (showSource) {
                Spacer(Modifier.height(3.dp))
                Text(
                    text = author,
                    modifier = Modifier.fillMaxWidth(),
                    fontSize = metaFontSize,
                    color = look.accent,
                    textAlign = textAlign,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }
    }
}

private fun QuoteAlignment.toTextAlign(): TextAlign = when (this) {
    QuoteAlignment.START -> TextAlign.Start
    QuoteAlignment.CENTER -> TextAlign.Center
    QuoteAlignment.END -> TextAlign.End
}

@Composable
private fun previewLook(style: WidgetStyle, transparentTextColor: Int): PreviewLook {
    val scheme = MaterialTheme.colorScheme
    val transparentText = Color(transparentTextColor)
    return when (style) {
        WidgetStyle.CLASSIC -> PreviewLook(
            background = Brush.linearGradient(
                listOf(Color(0xFFFBF7EF), Color(0xFFF7F0E3))
            ),
            border = Color(0xFFEADFCB),
            title = Color(0xFF8A5A3B),
            text = Color(0xFF241E18),
            sub = Color(0xFF9C8E7B),
            accent = Color(0xFF8A5A3B),
            serif = true,
            label = "朝暮笺"
        )

        WidgetStyle.INK -> PreviewLook(
            background = Brush.verticalGradient(
                listOf(Color(0xFF1B1D23), Color(0xFF101216))
            ),
            border = Color(0xFF32363E),
            title = Color(0xFFC9A45C),
            text = Color(0xFFF2ECE2),
            sub = Color(0xFF8E877B),
            accent = Color(0xFFC9A45C),
            serif = true,
            label = "朝暮笺"
        )

        WidgetStyle.MINIMAL -> PreviewLook(
            background = Brush.linearGradient(
                listOf(
                    scheme.surface.copy(alpha = 0.88f),
                    scheme.surface.copy(alpha = 0.76f)
                )
            ),
            border = scheme.outlineVariant.copy(alpha = 0.7f),
            title = scheme.onSurfaceVariant,
            text = scheme.onSurface,
            sub = scheme.onSurfaceVariant,
            accent = scheme.onSurfaceVariant,
            serif = true,
            label = "朝暮笺"
        )

        WidgetStyle.GRADIENT -> PreviewLook(
            background = Brush.linearGradient(
                listOf(Color(0xFF7C6CF0), Color(0xFF4A38B5))
            ),
            border = Color(0x33FFFFFF),
            title = Color(0xCCFFFFFF),
            text = Color.White,
            sub = Color(0xB3FFFFFF),
            accent = Color.White,
            serif = false,
            label = "DAILY QUOTE"
        )

        WidgetStyle.PAPER -> PreviewLook(
            background = Brush.linearGradient(
                listOf(Color(0xFFF7EFDD), Color(0xFFF2E7CF))
            ),
            border = Color(0xFFDECDA9),
            title = Color(0xFF8A5A3B),
            text = Color(0xFF2A2118),
            sub = Color(0xFF9C835E),
            accent = Color(0xFFA8422F),
            serif = true,
            label = "朝暮笺"
        )

        WidgetStyle.GLASS -> PreviewLook(
            background = Brush.linearGradient(
                listOf(Color(0xE6373D49), Color(0xE6161920))
            ),
            border = Color(0x40FFFFFF),
            title = Color(0xB3FFFFFF),
            text = Color.White,
            sub = Color(0x99FFFFFF),
            accent = Color(0xFFF0D9AF),
            serif = false,
            label = "朝暮笺"
        )

        WidgetStyle.TRANSPARENT -> {
            val lightText = transparentText.luminance() > 0.5f
            val wallpaper = if (lightText) {
                Brush.linearGradient(
                    listOf(Color(0xFF5A6478), Color(0xFF20242E))
                )
            } else {
                Brush.linearGradient(
                    listOf(Color(0xFFE9E3D6), Color(0xFFC7D2DE))
                )
            }
            PreviewLook(
                background = wallpaper,
                border = if (lightText) Color(0x33FFFFFF) else Color(0x33000000),
                title = transparentText,
                text = transparentText,
                sub = transparentText.copy(alpha = 0.75f),
                accent = transparentText,
                serif = true,
                label = ""
            )
        }
    }
}
