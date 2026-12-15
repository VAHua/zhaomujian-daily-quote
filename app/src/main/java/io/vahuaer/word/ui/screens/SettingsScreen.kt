package io.vahuaer.word.ui.screens

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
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
import androidx.compose.foundation.selection.selectable
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.ArrowForward
import androidx.compose.material.icons.outlined.Palette
import androidx.compose.material.icons.outlined.Refresh
import androidx.compose.material.icons.outlined.Settings
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import io.vahuaer.word.BuildConfig
import io.vahuaer.word.R
import io.vahuaer.word.data.QuoteAlignment
import io.vahuaer.word.data.WidgetSettings
import io.vahuaer.word.data.quoteCategories
import io.vahuaer.word.ui.AppViewModel
import io.vahuaer.word.ui.components.HairlineBox
import io.vahuaer.word.ui.components.SpineButton
import io.vahuaer.word.ui.components.SpineButtonStyle
import io.vahuaer.word.ui.components.SpineChoice
import io.vahuaer.word.ui.components.SpineDivider
import io.vahuaer.word.ui.components.SpineScreenHeader
import io.vahuaer.word.ui.components.SpineSectionHeader
import io.vahuaer.word.ui.components.SpineSlider
import io.vahuaer.word.ui.components.SpineToggleRow
import io.vahuaer.word.ui.components.spinePressable
import io.vahuaer.word.ui.theme.SpineStillDimens
import io.vahuaer.word.ui.theme.SpineTheme
import java.util.Locale
import kotlin.math.roundToInt

private data class ColorPreset(val name: String, val color: Int)

private val transparentColorPresets = listOf(
    ColorPreset("白色", 0xFFFFFFFF.toInt()),
    ColorPreset("墨黑", 0xFF1C1B18.toInt()),
    ColorPreset("米白", 0xFFF2E7D5.toInt()),
    ColorPreset("鎏金", 0xFFD9B36C.toInt()),
    ColorPreset("朱砂", 0xFFC2543E.toInt()),
    ColorPreset("天青", 0xFF8FC7D6.toInt()),
    ColorPreset("竹青", 0xFFA9C48B.toInt()),
    ColorPreset("藕紫", 0xFFB8A6E8.toInt())
)

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun SettingsScreen(
    viewModel: AppViewModel,
    onOpenAbout: () -> Unit,
    onMessage: (String) -> Unit
) {
    val colors = SpineTheme.colors
    val type = SpineTheme.type
    val settings = viewModel.settings
    val openUpdateDownload = rememberUpdateOpener(onMessage)
    var showColorPicker by rememberSaveable { mutableStateOf(false) }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(
            start = SpineStillDimens.margin,
            end = SpineStillDimens.margin,
            top = 8.dp,
            bottom = 26.dp
        ),
        verticalArrangement = Arrangement.spacedBy(SpineStillDimens.sectionGap)
    ) {
        item {
            SpineScreenHeader(
                title = "设置",
                meta = "刷新 · 小组件 · 外观 · 关于",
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
                                imageVector = Icons.Outlined.Settings,
                                contentDescription = null,
                                tint = colors.ink,
                                modifier = Modifier.size(18.dp)
                            )
                        }
                    }
                }
            )
        }

        item {
            SettingsSection(index = "01", title = "自动刷新") {
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    WidgetSettings.intervalOptions.forEach { minutes ->
                        SpineChoice(
                            text = WidgetSettings.intervalLabel(minutes),
                            selected = settings.intervalMinutes == minutes,
                            onClick = { viewModel.setInterval(minutes) }
                        )
                    }
                }
                Spacer(Modifier.height(12.dp))
                Text(
                    text = "系统最短支持 15 分钟；省电策略可能让刷新稍有延迟。轻触小组件刷新，双击收藏当前句子。",
                    style = type.bodySmall,
                    color = colors.graphite
                )
            }
        }

        item {
            SettingsSection(index = "02", title = "组件句子") {
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    SpineChoice(
                        text = "同步同一句",
                        selected = settings.syncWidgets,
                        onClick = { viewModel.setSyncWidgets(true) }
                    )
                    SpineChoice(
                        text = "各自独立",
                        selected = !settings.syncWidgets,
                        onClick = { viewModel.setSyncWidgets(false) }
                    )
                }
                Spacer(Modifier.height(12.dp))
                Text(
                    text = "同步：所有组件始终显示同一句，点任意组件会一起换句。\n独立：每个组件保存自己的句子，点哪个只换哪个；自动刷新会为每个组件分别取句。",
                    style = type.bodySmall,
                    color = colors.graphite
                )
            }
        }

        item {
            SettingsSection(index = "03", title = "句子类型") {
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    SpineChoice(
                        text = "全部",
                        selected = settings.categories.isEmpty(),
                        onClick = viewModel::showAllCategories,
                        role = Role.Checkbox
                    )
                    quoteCategories.forEach { category ->
                        SpineChoice(
                            text = category.label,
                            selected = settings.categories.contains(category.code),
                            onClick = { viewModel.toggleCategory(category.code) },
                            role = Role.Checkbox
                        )
                    }
                }
                Spacer(Modifier.height(12.dp))
                Text(
                    text = "可以多选。没有选中任何类型时，会从全部类型里随机取一句。",
                    style = type.bodySmall,
                    color = colors.graphite
                )
            }
        }

        item {
            SettingsSection(index = "04", title = "透明组件文字颜色") {
                val selectedColor = Color(settings.transparentTextColor)
                val lightText = selectedColor.luminance() > 0.5f
                val wallpaper = if (lightText) {
                    Brush.linearGradient(listOf(Color(0xFF4A4B4A), Color(0xFF1C1C1C)))
                } else {
                    Brush.linearGradient(listOf(Color(0xFFD9D9D7), Color(0xFFEBEAE8)))
                }

                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(72.dp)
                        .background(wallpaper)
                        .border(SpineStillDimens.hairline, colors.silver)
                        .padding(horizontal = 14.dp, vertical = 12.dp)
                ) {
                    Text(
                        text = "朝暮之间，留一句话给自己。",
                        modifier = Modifier.fillMaxSize(),
                        style = type.quoteBody,
                        color = selectedColor
                    )
                }

                Spacer(Modifier.height(14.dp))

                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    transparentColorPresets.forEach { preset ->
                        ColorSwatch(
                            preset = preset,
                            selected = settings.transparentTextColor == preset.color,
                            onClick = { viewModel.setTransparentTextColor(preset.color) }
                        )
                    }
                }

                Spacer(Modifier.height(14.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    SpineButton(
                        text = "自定义颜色",
                        onClick = { showColorPicker = true },
                        style = SpineButtonStyle.Secondary,
                        icon = Icons.Outlined.Palette
                    )
                    Spacer(Modifier.weight(1f))
                    Spacer(Modifier.width(8.dp))
                    Text(
                        text = String.format(
                            Locale.US,
                            "#%06X",
                            0xFFFFFF and settings.transparentTextColor
                        ),
                        style = type.dataLarge,
                        color = colors.graphite
                    )
                }

                Spacer(Modifier.height(10.dp))
                Text(
                    text = "只影响「朝暮笺 · 透明」样式；作者与更新时间也会跟随该颜色，可在下方开关。深色壁纸选浅色字，浅色壁纸选深色字。",
                    style = type.bodySmall,
                    color = colors.graphite
                )
            }
        }

        item {
            SettingsSection(index = "05", title = "小组件显示") {
                SpineToggleRow(
                    title = "显示作者与出处",
                    subtitle = "关闭后，小组件只保留句子本身",
                    checked = settings.showSource,
                    onCheckedChange = viewModel::setShowSource
                )
                SpineDivider()
                SpineToggleRow(
                    title = "显示更新时间",
                    subtitle = "在右上角显示这次刷新是什么时候",
                    checked = settings.showDate,
                    onCheckedChange = viewModel::setShowDate
                )
            }
        }

        item {
            SettingsSection(index = "06", title = "组件字号与阴影") {
                FontSizeRow(
                    title = "句子字号",
                    value = settings.quoteTextSizeSp,
                    range = 11f..24f,
                    autoDefault = 15f,
                    onCommit = viewModel::setQuoteTextSize
                )
                Spacer(Modifier.height(8.dp))
                FontSizeRow(
                    title = "作者/来源字号",
                    value = settings.metaTextSizeSp,
                    range = 7f..14f,
                    autoDefault = 9f,
                    onCommit = viewModel::setMetaTextSize
                )
                Spacer(Modifier.height(8.dp))
                SpineDivider()
                SpineToggleRow(
                    title = "文字阴影",
                    subtitle = "为组件句子增加轻微阴影，提升壁纸上的可读性",
                    checked = settings.textShadow,
                    onCheckedChange = viewModel::setTextShadow
                )
            }
        }

        item {
            SettingsSection(index = "07", title = "句子对齐") {
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    QuoteAlignment.entries.forEach { alignment ->
                        SpineChoice(
                            text = alignment.label,
                            selected = settings.quoteAlignment == alignment,
                            onClick = { viewModel.setQuoteAlignment(alignment) }
                        )
                    }
                }
                Spacer(Modifier.height(12.dp))
                Text(
                    text = "作用于小组件内的句子和作者；更新时间仍保持在右上角。",
                    style = type.bodySmall,
                    color = colors.graphite
                )
            }
        }

        item {
            SettingsSection(index = "08", title = "立即刷新") {
                Text(
                    text = if (settings.syncWidgets) {
                        "获取一句新的话，并同步到本机所有小组件。"
                    } else {
                        "获取一句新的话；独立模式下还会为每个组件分别取句。"
                    },
                    style = type.bodySmall,
                    color = colors.graphite
                )
                Spacer(Modifier.height(14.dp))
                SpineButton(
                    text = if (viewModel.loading) "正在换一句…" else "换一句并刷新小组件",
                    onClick = viewModel::refresh,
                    enabled = !viewModel.loading,
                    loading = viewModel.loading,
                    style = SpineButtonStyle.Primary,
                    icon = Icons.Outlined.Refresh,
                    modifier = Modifier.fillMaxWidth()
                )
            }
        }

        item {
            SettingsSection(index = "09", title = "软件更新") {
                UpdateSectionBody(
                    viewModel = viewModel,
                    currentVersion = BuildConfig.VERSION_NAME,
                    onOpenDownload = openUpdateDownload
                )
            }
        }

        item {
            HairlineBox(
                modifier = Modifier.fillMaxWidth(),
                onClick = onOpenAbout,
                contentPadding = PaddingValues(12.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Box(
                        modifier = Modifier
                            .size(46.dp)
                            .border(SpineStillDimens.boxStroke, colors.graphite)
                            .padding(4.dp)
                    ) {
                        Image(
                            painter = painterResource(R.drawable.ic_launcher_foreground),
                            contentDescription = null,
                            modifier = Modifier.fillMaxSize()
                        )
                    }
                    Spacer(Modifier.width(12.dp))
                    Column(Modifier.weight(1f)) {
                        Text(
                            text = "关于朝暮笺",
                            style = type.rowTitle,
                            color = colors.ink
                        )
                        Spacer(Modifier.height(2.dp))
                        Text(
                            text = "作者：苏格拉没有底寻雾启示",
                            style = type.bodySmall,
                            color = colors.graphite
                        )
                    }
                    Icon(
                        imageVector = Icons.AutoMirrored.Outlined.ArrowForward,
                        contentDescription = null,
                        tint = colors.graphite,
                        modifier = Modifier.size(18.dp)
                    )
                }
            }
        }
    }

    if (showColorPicker) {
        ColorPickerDialog(
            initialColor = settings.transparentTextColor,
            onDismiss = { showColorPicker = false },
            onConfirm = { color ->
                viewModel.setTransparentTextColor(color)
                showColorPicker = false
            }
        )
    }
}

@Composable
private fun ColorSwatch(
    preset: ColorPreset,
    selected: Boolean,
    onClick: () -> Unit
) {
    val colors = SpineTheme.colors
    val interaction = remember { MutableInteractionSource() }
    val pressed by interaction.collectIsPressedAsState()
    val swatch = Color(preset.color)
    Box(
        modifier = Modifier
            .size(36.dp)
            .background(
                when {
                    selected -> colors.well
                    pressed -> colors.well
                    else -> Color.Transparent
                }
            )
            .border(
                SpineStillDimens.boxStroke,
                if (selected) colors.ink else colors.graphite
            )
            .selectable(
                selected = selected,
                role = Role.RadioButton,
                interactionSource = interaction,
                indication = null,
                onClick = onClick
            )
            .padding(4.dp)
    ) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(swatch)
                .border(SpineStillDimens.hairline, colors.graphite.copy(alpha = 0.55f))
        )
    }
}

@Composable
private fun ColorPickerDialog(
    initialColor: Int,
    onDismiss: () -> Unit,
    onConfirm: (Int) -> Unit
) {
    val colors = SpineTheme.colors
    val type = SpineTheme.type
    var red by remember {
        mutableFloatStateOf(((initialColor shr 16) and 0xFF).toFloat())
    }
    var green by remember {
        mutableFloatStateOf(((initialColor shr 8) and 0xFF).toFloat())
    }
    var blue by remember {
        mutableFloatStateOf((initialColor and 0xFF).toFloat())
    }
    val preview = Color(red.toInt(), green.toInt(), blue.toInt())
    val lightText = preview.luminance() > 0.5f
    val previewBackground = if (lightText) {
        Brush.linearGradient(listOf(Color(0xFF4A4B4A), Color(0xFF1C1C1C)))
    } else {
        Brush.linearGradient(listOf(Color(0xFFD9D9D7), Color(0xFFEBEAE8)))
    }
    val rgbInt = android.graphics.Color.rgb(
        red.toInt(),
        green.toInt(),
        blue.toInt()
    )

    Dialog(onDismissRequest = onDismiss) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .background(colors.canvas)
                .border(SpineStillDimens.boxStroke, colors.ink)
                .padding(18.dp)
        ) {
            Text(
                text = "自定义文字颜色",
                style = type.rowTitle,
                color = colors.ink
            )
            Spacer(Modifier.height(12.dp))
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(72.dp)
                    .background(previewBackground)
                    .border(SpineStillDimens.hairline, colors.silver)
                    .padding(14.dp),
                contentAlignment = Alignment.CenterStart
            ) {
                Text(
                    text = "朝暮之间，留一句话。",
                    style = type.quoteBody,
                    color = preview
                )
            }
            Spacer(Modifier.height(10.dp))
            Text(
                text = String.format(Locale.US, "#%06X", 0xFFFFFF and rgbInt),
                style = type.dataLarge,
                color = colors.graphite
            )
            Spacer(Modifier.height(6.dp))
            ColorSlider(label = "R", value = red) { red = it }
            ColorSlider(label = "G", value = green) { green = it }
            ColorSlider(label = "B", value = blue) { blue = it }
            Spacer(Modifier.height(12.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                SpineButton(
                    text = "取消",
                    onClick = onDismiss,
                    style = SpineButtonStyle.Secondary,
                    modifier = Modifier.weight(1f)
                )
                SpineButton(
                    text = "应用",
                    onClick = { onConfirm(rgbInt) },
                    style = SpineButtonStyle.Primary,
                    modifier = Modifier.weight(1f)
                )
            }
        }
    }
}

@Composable
private fun ColorSlider(
    label: String,
    value: Float,
    onValueChange: (Float) -> Unit
) {
    val colors = SpineTheme.colors
    val type = SpineTheme.type
    Row(verticalAlignment = Alignment.CenterVertically) {
        Text(
            text = label,
            modifier = Modifier.width(18.dp),
            style = type.labelSmall,
            color = colors.graphite
        )
        SpineSlider(
            value = value,
            onValueChange = onValueChange,
            valueRange = 0f..255f,
            modifier = Modifier.weight(1f)
        )
        Text(
            text = value.toInt().toString(),
            modifier = Modifier.width(36.dp),
            style = type.data,
            color = colors.graphite,
            textAlign = TextAlign.End
        )
    }
}

@Composable
private fun FontSizeRow(
    title: String,
    value: Int,
    range: ClosedFloatingPointRange<Float>,
    autoDefault: Float,
    onCommit: (Int) -> Unit
) {
    val colors = SpineTheme.colors
    val type = SpineTheme.type
    var sliderValue by remember(value) {
        mutableFloatStateOf(if (value > 0) value.toFloat() else autoDefault)
    }
    Column {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Text(
                text = title,
                style = type.body,
                color = colors.ink
            )
            Spacer(Modifier.weight(1f))
            Text(
                text = if (value > 0) "${value}sp" else "自动 · ${autoDefault.toInt()}sp",
                style = type.data,
                color = colors.graphite
            )
        }
        Row(verticalAlignment = Alignment.CenterVertically) {
            SpineSlider(
                value = sliderValue,
                onValueChange = { sliderValue = it },
                onValueChangeFinished = { onCommit(sliderValue.roundToInt()) },
                valueRange = range,
                modifier = Modifier.weight(1f)
            )
            if (value > 0) {
                Spacer(Modifier.width(8.dp))
                Text(
                    text = "自动",
                    modifier = Modifier
                        .border(SpineStillDimens.boxStroke, colors.graphite)
                        .spinePressable(onClick = { onCommit(0) })
                        .padding(horizontal = 10.dp, vertical = 8.dp),
                    style = type.labelSmall,
                    color = colors.ink
                )
            } else {
                Spacer(Modifier.width(8.dp))
            }
        }
    }
}

@Composable
private fun SettingsSection(
    index: String,
    title: String,
    content: @Composable ColumnScope.() -> Unit
) {
    Column(Modifier.fillMaxWidth()) {
        SpineSectionHeader(index = index, title = title)
        Spacer(Modifier.height(8.dp))
        HairlineBox(modifier = Modifier.fillMaxWidth()) {
            Column(content = content)
        }
    }
}
