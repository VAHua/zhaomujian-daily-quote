package io.vahuaer.word.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.isSystemInDarkTheme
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
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Widgets
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shadow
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
import io.vahuaer.word.ui.components.HairlineBox
import io.vahuaer.word.ui.components.SpineButton
import io.vahuaer.word.ui.components.SpineButtonStyle
import io.vahuaer.word.ui.components.SpineScreenHeader
import io.vahuaer.word.ui.theme.SpineStillDimens
import io.vahuaer.word.ui.theme.SpineTheme
import io.vahuaer.word.widget.WidgetStyle
import io.vahuaer.word.widget.requestPinWidget

@Composable
fun WidgetsScreen(
    viewModel: AppViewModel,
    onMessage: (String) -> Unit
) {
    val colors = SpineTheme.colors
    val type = SpineTheme.type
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
                title = "小组件",
                meta = "7 种样式 · 轻触换句 · 双击收藏",
                trailing = {
                    HairlineBox(
                        modifier = Modifier.size(SpineStillDimens.iconBox),
                        contentPadding = PaddingValues(0.dp)
                    ) {
                        Box(
                            modifier = Modifier.fillMaxSize(),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.Outlined.Widgets,
                                contentDescription = null,
                                tint = colors.ink,
                                modifier = Modifier.size(18.dp)
                            )
                        }
                    }
                }
            )
            Spacer(Modifier.height(18.dp))
            HairlineBox(modifier = Modifier.fillMaxWidth()) {
                Text(
                    text = "点「添加」直接钉到桌面；也可以长按桌面空白处，从小组件列表里选择。",
                    style = type.bodySmall,
                    color = colors.graphite
                )
            }
            Spacer(Modifier.height(SpineStillDimens.sectionGap))
        }

        itemsIndexed(
            items = WidgetStyle.entries,
            key = { _, style -> style.key }
        ) { index, style ->
            WidgetStyleSection(
                index = index,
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
            if (index != WidgetStyle.entries.lastIndex) {
                Spacer(Modifier.height(SpineStillDimens.sectionGap))
            }
        }

        item {
            Spacer(Modifier.height(22.dp))
            Text(
                text = "轻触桌面上的小组件换一句，双击收藏当前句子；自动刷新间隔在「设置」里调整。",
                modifier = Modifier.fillMaxWidth(),
                style = type.bodySmall,
                color = colors.graphite
            )
        }
    }
}

@Composable
private fun WidgetStyleSection(
    index: Int,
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
    val colors = SpineTheme.colors
    val type = SpineTheme.type
    val context = LocalContext.current
    val label = stringResource(style.labelRes)
    val description = stringResource(style.descriptionRes)

    Column(Modifier.fillMaxWidth()) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.Bottom
        ) {
            Text(
                text = (index + 1).toString().padStart(2, '0'),
                style = type.data,
                color = colors.pewter
            )
            Spacer(Modifier.width(10.dp))
            Text(
                text = label,
                style = type.rowTitle,
                color = colors.ink,
                modifier = Modifier.weight(1f),
                maxLines = 1
            )
            Spacer(Modifier.width(8.dp))
            Text(
                text = style.key.uppercase(),
                style = type.data,
                color = colors.pewter,
                maxLines = 1
            )
        }
        Spacer(Modifier.height(8.dp))
        HairlineBox(
            modifier = Modifier.fillMaxWidth(),
            contentPadding = PaddingValues(10.dp)
        ) {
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
                modifier = Modifier.fillMaxWidth()
            )
        }
        Spacer(Modifier.height(10.dp))
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = description,
                style = type.bodySmall,
                color = colors.graphite,
                modifier = Modifier.weight(1f)
            )
            Spacer(Modifier.width(12.dp))
            SpineButton(
                text = "添加",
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
                style = SpineButtonStyle.Secondary,
                modifier = Modifier.width(92.dp)
            )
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
    val isTransparent = style == WidgetStyle.TRANSPARENT
    val shape = if (isTransparent) RoundedCornerShape(0.dp) else RoundedCornerShape(18.dp)
    val look = previewLook(style, transparentTextColor)
    val author = quote.attribution()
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
        Shadow(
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
                    style = androidx.compose.material3.LocalTextStyle.current.copy(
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
                        style = androidx.compose.material3.LocalTextStyle.current.copy(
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
            return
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
                style = androidx.compose.material3.LocalTextStyle.current.copy(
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
    val dark = isSystemInDarkTheme()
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
                    if (dark) Color(0xD115120E) else Color(0xD1FAF6EE),
                    if (dark) Color(0xD115120E) else Color(0xD1FAF6EE)
                )
            ),
            border = if (dark) Color(0x40FFFFFF) else Color(0x66D7C8B7),
            title = if (dark) Color(0xFFB9AE9E) else Color(0xFF74695B),
            text = if (dark) Color(0xFFF5F0E6) else Color(0xFF2A2620),
            sub = if (dark) Color(0xFFB9AE9E) else Color(0xFF74695B),
            accent = if (dark) Color(0xFFB9AE9E) else Color(0xFF74695B),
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
                    listOf(Color(0xFF5A5A5A), Color(0xFF1C1C1C))
                )
            } else {
                Brush.linearGradient(
                    listOf(Color(0xFFD9D9D7), Color(0xFF8E8F8E))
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
