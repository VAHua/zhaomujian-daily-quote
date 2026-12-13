package io.vahuaer.word.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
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
import androidx.compose.foundation.selection.toggleable
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.ArrowForward
import androidx.compose.material.icons.outlined.Palette
import androidx.compose.material.icons.outlined.Refresh
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilterChip
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.LocalContentColor
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import io.vahuaer.word.R
import io.vahuaer.word.data.QuoteAlignment
import io.vahuaer.word.data.WidgetSettings
import io.vahuaer.word.data.quoteCategories
import io.vahuaer.word.ui.AppViewModel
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
    onOpenAbout: () -> Unit
) {
    val colors = MaterialTheme.colorScheme
    val settings = viewModel.settings
    var showColorPicker by rememberSaveable { mutableStateOf(false) }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(start = 24.dp, end = 24.dp, top = 26.dp, bottom = 28.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        item {
            Text(
                text = "设置",
                style = MaterialTheme.typography.displaySmall.copy(fontSize = 32.sp),
                color = colors.onBackground
            )
            Spacer(Modifier.height(6.dp))
            Text(
                text = "让桌面上的那句话，按你的节奏出现。",
                style = MaterialTheme.typography.bodyMedium,
                color = colors.onSurfaceVariant
            )
        }

        item {
            SettingsCard(title = "自动刷新") {
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    WidgetSettings.intervalOptions.forEach { minutes ->
                        FilterChip(
                            selected = settings.intervalMinutes == minutes,
                            onClick = { viewModel.setInterval(minutes) },
                            label = { Text(WidgetSettings.intervalLabel(minutes)) }
                        )
                    }
                }
                Spacer(Modifier.height(12.dp))
                Text(
                    text = "系统最短支持 15 分钟；省电策略可能让刷新稍有延迟。轻触小组件刷新，双击收藏当前句子。",
                    style = MaterialTheme.typography.bodySmall,
                    color = colors.onSurfaceVariant
                )
            }
        }

        item {
            SettingsCard(title = "组件句子") {
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    FilterChip(
                        selected = settings.syncWidgets,
                        onClick = { viewModel.setSyncWidgets(true) },
                        label = { Text("同步同一句") }
                    )
                    FilterChip(
                        selected = !settings.syncWidgets,
                        onClick = { viewModel.setSyncWidgets(false) },
                        label = { Text("各自独立") }
                    )
                }
                Spacer(Modifier.height(12.dp))
                Text(
                    text = "同步：所有组件始终显示同一句，点任意组件会一起换句。\n独立：每个组件保存自己的句子，点哪个只换哪个；自动刷新会为每个组件分别取句。",
                    style = MaterialTheme.typography.bodySmall,
                    color = colors.onSurfaceVariant
                )
            }
        }

        item {
            SettingsCard(title = "句子类型") {
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    FilterChip(
                        selected = settings.categories.isEmpty(),
                        onClick = viewModel::showAllCategories,
                        label = { Text("全部") }
                    )
                    quoteCategories.forEach { category ->
                        FilterChip(
                            selected = settings.categories.contains(category.code),
                            onClick = { viewModel.toggleCategory(category.code) },
                            label = { Text(category.label) }
                        )
                    }
                }
                Spacer(Modifier.height(12.dp))
                Text(
                    text = "可以多选。没有选中任何类型时，会从全部类型里随机取一句。",
                    style = MaterialTheme.typography.bodySmall,
                    color = colors.onSurfaceVariant
                )
            }
        }

        item {
            SettingsCard(title = "透明组件文字颜色") {
                val selectedColor = Color(settings.transparentTextColor)
                val lightText = selectedColor.luminance() > 0.5f
                val wallpaper = if (lightText) {
                    Brush.linearGradient(listOf(Color(0xFF4E5666), Color(0xFF1B1F28)))
                } else {
                    Brush.linearGradient(listOf(Color(0xFFF2EDE2), Color(0xFFD3DCE6)))
                }

                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(70.dp)
                        .clip(RoundedCornerShape(16.dp))
                        .background(wallpaper)
                        .padding(horizontal = 16.dp, vertical = 10.dp)
                ) {
                    Text(
                        text = "朝暮之间，留一句话给自己。",
                        modifier = Modifier.fillMaxSize(),
                        fontFamily = FontFamily.Serif,
                        fontSize = 15.sp,
                        lineHeight = 22.sp,
                        color = selectedColor
                    )
                }

                Spacer(Modifier.height(14.dp))

                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    transparentColorPresets.forEach { preset ->
                        ColorDot(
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
                    OutlinedButton(onClick = { showColorPicker = true }) {
                        Icon(
                            imageVector = Icons.Outlined.Palette,
                            contentDescription = null,
                            tint = colors.primary,
                            modifier = Modifier.size(17.dp)
                        )
                        Spacer(Modifier.width(7.dp))
                        Text("自定义颜色")
                    }
                    Spacer(Modifier.weight(1f))
                    Text(
                        text = String.format(
                            Locale.US,
                            "#%06X",
                            0xFFFFFF and settings.transparentTextColor
                        ),
                        style = MaterialTheme.typography.labelMedium,
                        color = colors.onSurfaceVariant
                    )
                }

                Spacer(Modifier.height(10.dp))
                Text(
                    text = "只影响「朝暮笺 · 透明」样式；作者与更新时间也会跟随该颜色，可在下方开关。深色壁纸选浅色字，浅色壁纸选深色字。",
                    style = MaterialTheme.typography.bodySmall,
                    color = colors.onSurfaceVariant
                )
            }
        }

        item {
            SettingsCard(title = "小组件显示") {
                ToggleRow(
                    title = "显示作者与出处",
                    subtitle = "关闭后，小组件只保留句子本身",
                    checked = settings.showSource,
                    onCheckedChange = viewModel::setShowSource
                )
                HorizontalDivider(color = colors.outlineVariant.copy(alpha = 0.5f))
                ToggleRow(
                    title = "显示更新时间",
                    subtitle = "在右上角显示这次刷新是什么时候",
                    checked = settings.showDate,
                    onCheckedChange = viewModel::setShowDate
                )
            }
        }

        item {
            SettingsCard(title = "组件字号与阴影") {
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
                Spacer(Modifier.height(6.dp))
                HorizontalDivider(color = colors.outlineVariant.copy(alpha = 0.5f))
                ToggleRow(
                    title = "文字阴影",
                    subtitle = "为组件句子增加轻微阴影，提升壁纸上的可读性",
                    checked = settings.textShadow,
                    onCheckedChange = viewModel::setTextShadow
                )
            }
        }

        item {
            SettingsCard(title = "句子对齐") {
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    QuoteAlignment.entries.forEach { alignment ->
                        FilterChip(
                            selected = settings.quoteAlignment == alignment,
                            onClick = { viewModel.setQuoteAlignment(alignment) },
                            label = { Text(alignment.label) }
                        )
                    }
                }
                Spacer(Modifier.height(12.dp))
                Text(
                    text = "作用于小组件内的句子和作者；更新时间仍保持在右上角。",
                    style = MaterialTheme.typography.bodySmall,
                    color = colors.onSurfaceVariant
                )
            }
        }

        item {
            SettingsCard(title = "立即刷新") {
                Text(
                    text = if (settings.syncWidgets) {
                        "获取一句新的话，并同步到本机所有小组件。"
                    } else {
                        "获取一句新的话；独立模式下还会为每个组件分别取句。"
                    },
                    style = MaterialTheme.typography.bodySmall,
                    color = colors.onSurfaceVariant
                )
                Spacer(Modifier.height(14.dp))
                Button(
                    onClick = viewModel::refresh,
                    enabled = !viewModel.loading,
                    colors = ButtonDefaults.buttonColors(
                        containerColor = colors.primary,
                        contentColor = colors.onPrimary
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
                            modifier = Modifier.size(17.dp)
                        )
                    }
                    Spacer(Modifier.width(8.dp))
                    Text(if (viewModel.loading) "正在换一句…" else "换一句并刷新小组件")
                }
            }
        }

        item {
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(26.dp))
                    .clickable(onClick = onOpenAbout),
                shape = RoundedCornerShape(26.dp),
                colors = CardDefaults.cardColors(containerColor = colors.surface),
                border = BorderStroke(1.dp, colors.outlineVariant.copy(alpha = 0.5f)),
                elevation = CardDefaults.cardElevation(defaultElevation = 0.dp)
            ) {
                Row(
                    modifier = Modifier.padding(18.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Image(
                        painter = painterResource(R.drawable.ic_launcher_foreground),
                        contentDescription = null,
                        modifier = Modifier
                            .size(48.dp)
                            .clip(RoundedCornerShape(14.dp))
                    )
                    Spacer(Modifier.width(14.dp))
                    Column(Modifier.weight(1f)) {
                        Text(
                            text = "关于朝暮笺",
                            style = MaterialTheme.typography.titleLarge.copy(fontSize = 19.sp),
                            fontFamily = FontFamily.Serif,
                            fontWeight = FontWeight.Medium,
                            color = colors.onSurface
                        )
                        Text(
                            text = "作者：苏格拉没有底寻雾启示",
                            style = MaterialTheme.typography.bodySmall,
                            color = colors.onSurfaceVariant
                        )
                    }
                    Icon(
                        imageVector = Icons.AutoMirrored.Outlined.ArrowForward,
                        contentDescription = null,
                        tint = colors.onSurfaceVariant,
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
private fun ColorDot(
    preset: ColorPreset,
    selected: Boolean,
    onClick: () -> Unit
) {
    val colors = MaterialTheme.colorScheme
    Box(
        modifier = Modifier
            .size(34.dp)
            .clip(CircleShape)
            .background(Color(preset.color))
            .border(
                width = if (selected) 3.dp else 1.dp,
                color = if (selected) colors.primary else colors.outlineVariant,
                shape = CircleShape
            )
            .clickable(onClick = onClick),
        contentAlignment = Alignment.Center
    ) {
        if (selected) {
            Box(
                Modifier
                    .size(8.dp)
                    .clip(CircleShape)
                    .background(colors.surface)
            )
        }
    }
}

@Composable
private fun ColorPickerDialog(
    initialColor: Int,
    onDismiss: () -> Unit,
    onConfirm: (Int) -> Unit
) {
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
        Brush.linearGradient(listOf(Color(0xFF3E4658), Color(0xFF171B23)))
    } else {
        Brush.linearGradient(listOf(Color(0xFFF2EDE2), Color(0xFFD3DCE6)))
    }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("自定义文字颜色") },
        text = {
            Column {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(72.dp)
                        .clip(RoundedCornerShape(16.dp))
                        .background(previewBackground)
                        .padding(16.dp),
                    contentAlignment = Alignment.CenterStart
                ) {
                    Text(
                        text = "朝暮之间，留一句话。",
                        fontFamily = FontFamily.Serif,
                        fontSize = 17.sp,
                        color = preview
                    )
                }
                Spacer(Modifier.height(10.dp))
                Text(
                    text = String.format(
                        Locale.US,
                        "#%06X",
                        0xFFFFFF and android.graphics.Color.rgb(
                            red.toInt(),
                            green.toInt(),
                            blue.toInt()
                        )
                    ),
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Spacer(Modifier.height(6.dp))
                ColorSlider("R", red, Color(0xFFE57373)) { red = it }
                ColorSlider("G", green, Color(0xFF81C784)) { green = it }
                ColorSlider("B", blue, Color(0xFF64B5F6)) { blue = it }
            }
        },
        confirmButton = {
            TextButton(
                onClick = {
                    onConfirm(
                        android.graphics.Color.rgb(
                            red.toInt(),
                            green.toInt(),
                            blue.toInt()
                        )
                    )
                }
            ) {
                Text("应用")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("取消")
            }
        }
    )
}

@Composable
private fun ColorSlider(
    label: String,
    value: Float,
    tint: Color,
    onValueChange: (Float) -> Unit
) {
    Row(verticalAlignment = Alignment.CenterVertically) {
        Text(
            text = label,
            modifier = Modifier.width(16.dp),
            style = MaterialTheme.typography.labelMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
        Slider(
            value = value,
            onValueChange = onValueChange,
            valueRange = 0f..255f,
            modifier = Modifier.weight(1f),
            colors = SliderDefaults.colors(
                thumbColor = tint,
                activeTrackColor = tint
            )
        )
        Text(
            text = value.toInt().toString(),
            modifier = Modifier.width(34.dp),
            style = MaterialTheme.typography.labelSmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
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
    var sliderValue by remember(value) {
        mutableFloatStateOf(if (value > 0) value.toFloat() else autoDefault)
    }
    Column {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Text(
                text = title,
                style = MaterialTheme.typography.bodyLarge,
                color = MaterialTheme.colorScheme.onSurface
            )
            Spacer(Modifier.weight(1f))
            Text(
                text = if (value > 0) "${value}sp" else "自动 · ${autoDefault.toInt()}sp",
                style = MaterialTheme.typography.labelMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
        Row(verticalAlignment = Alignment.CenterVertically) {
            Slider(
                value = sliderValue,
                onValueChange = { sliderValue = it },
                onValueChangeFinished = {
                    onCommit(sliderValue.roundToInt())
                },
                valueRange = range,
                modifier = Modifier.weight(1f)
            )
            if (value > 0) {
                TextButton(onClick = { onCommit(0) }) {
                    Text("自动")
                }
            } else {
                Spacer(Modifier.width(8.dp))
            }
        }
    }
}

@Composable
private fun SettingsCard(
    title: String,
    content: @Composable ColumnScope.() -> Unit
) {
    val colors = MaterialTheme.colorScheme
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(26.dp),
        colors = CardDefaults.cardColors(containerColor = colors.surface),
        border = BorderStroke(1.dp, colors.outlineVariant.copy(alpha = 0.5f)),
        elevation = CardDefaults.cardElevation(defaultElevation = 0.dp)
    ) {
        Column(Modifier.padding(20.dp)) {
            Text(
                text = title,
                style = MaterialTheme.typography.titleLarge.copy(fontSize = 19.sp),
                fontFamily = FontFamily.Serif,
                fontWeight = FontWeight.Medium,
                color = colors.onSurface
            )
            Spacer(Modifier.height(14.dp))
            content()
        }
    }
}

@Composable
private fun ToggleRow(
    title: String,
    subtitle: String,
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit
) {
    val colors = MaterialTheme.colorScheme
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .toggleable(
                value = checked,
                role = Role.Switch,
                onValueChange = onCheckedChange
            )
            .padding(vertical = 12.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Column(Modifier.weight(1f)) {
            Text(
                text = title,
                style = MaterialTheme.typography.bodyLarge,
                color = colors.onSurface
            )
            Text(
                text = subtitle,
                style = MaterialTheme.typography.bodySmall,
                color = colors.onSurfaceVariant
            )
        }
        Spacer(Modifier.width(12.dp))
        Switch(checked = checked, onCheckedChange = null)
    }
}
