package io.vahuaer.word.ui.components

import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.awaitEachGesture
import androidx.compose.foundation.gestures.awaitFirstDown
import androidx.compose.foundation.gestures.drag
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.selection.toggleable
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clipToBounds
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.PointMode
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.Layout
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Constraints
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import io.vahuaer.word.ui.theme.SpineStillDimens
import io.vahuaer.word.ui.theme.SpineStillMotion
import io.vahuaer.word.ui.theme.SpineTheme
import kotlin.math.max
import kotlin.random.Random

/**
 * Spine Still shared building blocks: square hairline boxes, inverting
 * buttons, choice boxes, custom controls, the persistent spine rail, diamond
 * badge, procedural black-and-white stills and the bottom archive tab bar.
 */

@Composable
fun Modifier.spinePressable(
    enabled: Boolean = true,
    role: Role = Role.Button,
    onClick: () -> Unit
): Modifier {
    val colors = SpineTheme.colors
    val interaction = remember { MutableInteractionSource() }
    val pressed by interaction.collectIsPressedAsState()
    return this
        .background(if (pressed && enabled) colors.well else Color.Transparent)
        .clickable(
            interactionSource = interaction,
            indication = null,
            enabled = enabled,
            role = role,
            onClick = onClick
        )
}

@Composable
fun Rhombus(
    modifier: Modifier = Modifier,
    color: Color = SpineTheme.colors.ink
) {
    Canvas(modifier) {
        val path = Path().apply {
            moveTo(size.width / 2f, 0f)
            lineTo(size.width, size.height / 2f)
            lineTo(size.width / 2f, size.height)
            lineTo(0f, size.height / 2f)
            close()
        }
        drawPath(path, color)
    }
}

@Composable
fun VerticalSpineLabel(
    label: String,
    modifier: Modifier = Modifier,
    color: Color = SpineTheme.colors.ink
) {
    val type = SpineTheme.type
    Layout(
        modifier = modifier,
        content = {
            Text(
                text = label,
                style = type.spine,
                color = color,
                maxLines = 1,
                softWrap = false,
                modifier = Modifier.graphicsLayer { rotationZ = -90f }
            )
        }
    ) { measurables, _ ->
        val placeable = measurables.first().measure(Constraints())
        val textWidth = placeable.width
        val textHeight = placeable.height
        layout(textHeight, textWidth) {
            placeable.place(
                x = (textHeight - textWidth) / 2,
                y = (textWidth - textHeight) / 2
            )
        }
    }
}

@Composable
fun SpineRail(
    modifier: Modifier = Modifier,
    label: String = "朝暮笺 · DAILY QUOTE"
) {
    val colors = SpineTheme.colors
    Box(
        modifier = modifier
            .width(SpineStillDimens.spineWidth)
            .fillMaxHeight()
            .drawBehind {
                val stroke = SpineStillDimens.rule.toPx()
                drawLine(
                    color = colors.ink,
                    start = Offset(size.width - stroke / 2f, 0f),
                    end = Offset(size.width - stroke / 2f, size.height),
                    strokeWidth = stroke
                )
            }
    ) {
        Rhombus(
            modifier = Modifier
                .align(Alignment.TopCenter)
                .offset(y = SpineStillDimens.spineTopRhombus)
                .size(SpineStillDimens.spineRhombusSize),
            color = colors.ink
        )
        VerticalSpineLabel(
            label = label.uppercase(),
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .padding(bottom = SpineStillDimens.spineLabelBottom),
            color = colors.ink
        )
    }
}

@Composable
fun HairlineBox(
    modifier: Modifier = Modifier,
    borderColor: Color = SpineTheme.colors.graphite,
    contentPadding: PaddingValues = PaddingValues(SpineStillDimens.boxInnerPadding),
    onClick: (() -> Unit)? = null,
    content: @Composable BoxScope.() -> Unit
) {
    val base = if (onClick != null) {
        modifier.spinePressable(onClick = onClick)
    } else {
        modifier
    }
    Box(
        modifier = base
            .border(SpineStillDimens.boxStroke, borderColor)
            .padding(contentPadding),
        content = content
    )
}

@Composable
fun SpineScreenHeader(
    title: String,
    meta: String,
    modifier: Modifier = Modifier,
    trailing: @Composable () -> Unit = {}
) {
    val colors = SpineTheme.colors
    val type = SpineTheme.type
    Row(
        modifier = modifier.fillMaxWidth(),
        verticalAlignment = Alignment.Top
    ) {
        Column(Modifier.weight(1f)) {
            Text(
                text = title,
                style = type.screenTitle,
                color = colors.ink,
                maxLines = 1
            )
            Spacer(Modifier.height(6.dp))
            Text(
                text = meta,
                style = type.labelSmall,
                color = colors.graphite,
                maxLines = 2
            )
        }
        Spacer(Modifier.width(12.dp))
        trailing()
    }
}

@Composable
fun SpineSectionHeader(
    index: String?,
    title: String,
    modifier: Modifier = Modifier,
    meta: String? = null
) {
    val colors = SpineTheme.colors
    val type = SpineTheme.type
    Row(
        modifier = modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically
    ) {
        if (index != null) {
            Text(text = index, style = type.data, color = colors.pewter)
            Spacer(Modifier.width(8.dp))
        }
        Text(
            text = title,
            style = type.label,
            color = colors.ink,
            modifier = Modifier.weight(1f),
            maxLines = 1
        )
        if (meta != null) {
            Spacer(Modifier.width(8.dp))
            Text(text = meta, style = type.data, color = colors.pewter, maxLines = 1)
        }
    }
}

@Composable
fun SpineDivider(
    modifier: Modifier = Modifier,
    color: Color = SpineTheme.colors.silver,
    thickness: Dp = SpineStillDimens.hairline
) {
    HorizontalDivider(
        modifier = modifier,
        thickness = thickness,
        color = color
    )
}

@Composable
fun SpineIconBox(
    icon: ImageVector,
    contentDescription: String?,
    modifier: Modifier = Modifier,
    onClick: (() -> Unit)? = null,
    enabled: Boolean = true,
    selected: Boolean = false,
    borderColor: Color? = null,
    iconTint: Color? = null
) {
    val colors = SpineTheme.colors
    val stroke = borderColor ?: if (selected) colors.ink else colors.graphite
    val tint = iconTint ?: if (selected) colors.ink else colors.graphite
    val base = if (onClick != null) {
        modifier
            .size(SpineStillDimens.iconBox)
            .spinePressable(enabled = enabled, onClick = onClick)
    } else {
        modifier.size(SpineStillDimens.iconBox)
    }
    Box(
        modifier = base
            .border(SpineStillDimens.boxStroke, if (enabled) stroke else colors.silver)
            .padding(9.dp),
        contentAlignment = Alignment.Center
    ) {
        Icon(
            imageVector = icon,
            contentDescription = contentDescription,
            tint = if (enabled) tint else colors.pewter,
            modifier = Modifier.fillMaxSize()
        )
    }
}

enum class SpineButtonStyle {
    Primary,
    Secondary
}

@Composable
fun SpineButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    style: SpineButtonStyle = SpineButtonStyle.Primary,
    enabled: Boolean = true,
    loading: Boolean = false,
    icon: ImageVector? = null
) {
    val colors = SpineTheme.colors
    val type = SpineTheme.type
    val interaction = remember { MutableInteractionSource() }
    val pressed by interaction.collectIsPressedAsState()
    val active = enabled && !loading
    val primary = style == SpineButtonStyle.Primary
    val disabled = !enabled && !loading

    val background = when {
        disabled -> colors.canvas
        primary && pressed -> colors.canvas
        primary -> colors.ink
        pressed -> colors.ink
        else -> Color.Transparent
    }
    val foreground = when {
        disabled -> colors.pewter
        primary && pressed -> colors.ink
        primary -> colors.onInk
        pressed -> colors.onInk
        else -> colors.ink
    }
    val borderColor = when {
        disabled -> colors.silver
        else -> colors.ink
    }

    Row(
        modifier = modifier
            .height(SpineStillDimens.buttonHeight)
            .background(background)
            .border(SpineStillDimens.boxStroke, borderColor)
            .clickable(
                interactionSource = interaction,
                indication = null,
                enabled = active,
                role = Role.Button,
                onClick = onClick
            )
            .padding(horizontal = 12.dp),
        horizontalArrangement = Arrangement.Center,
        verticalAlignment = Alignment.CenterVertically
    ) {
        if (loading) {
            CircularProgressIndicator(
                modifier = Modifier.size(14.dp),
                color = if (disabled) colors.pewter else foreground,
                strokeWidth = 1.5.dp
            )
            Spacer(Modifier.width(8.dp))
        } else if (icon != null) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = foreground,
                modifier = Modifier.size(16.dp)
            )
            Spacer(Modifier.width(7.dp))
        }
        Text(
            text = text,
            style = type.button,
            color = foreground,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
            textAlign = TextAlign.Center
        )
    }
}

@Composable
fun SpineChoice(
    text: String,
    selected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    role: Role = Role.RadioButton
) {
    val colors = SpineTheme.colors
    val type = SpineTheme.type
    val interaction = remember { MutableInteractionSource() }
    val pressed by interaction.collectIsPressedAsState()
    val background = when {
        !enabled -> colors.canvas
        selected || pressed -> colors.well
        else -> colors.canvas
    }
    val borderColor = when {
        !enabled -> colors.silver
        selected -> colors.ink
        else -> colors.graphite
    }
    val foreground = when {
        !enabled -> colors.pewter
        selected || pressed -> colors.ink
        else -> colors.graphite
    }
    Box(
        modifier = modifier
            .height(SpineStillDimens.choiceHeight)
            .background(background)
            .border(SpineStillDimens.boxStroke, borderColor)
            .selectable(
                selected = selected,
                enabled = enabled,
                role = role,
                interactionSource = interaction,
                indication = null,
                onClick = onClick
            )
            .padding(horizontal = 12.dp),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = text,
            style = if (selected) type.choice else type.choiceQuiet,
            color = foreground,
            maxLines = 1
        )
    }
}

@Composable
fun SpineSwitch(
    checked: Boolean,
    modifier: Modifier = Modifier
) {
    val colors = SpineTheme.colors
    val thumbOffset by animateDpAsState(
        targetValue = if (checked) 22.dp else 0.dp,
        animationSpec = tween(durationMillis = SpineStillMotion.press),
        label = "spineSwitchThumb"
    )
    Box(
        modifier = modifier
            .size(width = 44.dp, height = 24.dp)
            .background(if (checked) colors.ink else colors.canvas)
            .border(
                SpineStillDimens.boxStroke,
                if (checked) colors.ink else colors.graphite
            )
            .padding(3.dp)
    ) {
        Box(
            modifier = Modifier
                .offset(x = thumbOffset)
                .size(16.dp)
                .background(if (checked) colors.onInk else colors.graphite)
        )
    }
}

@Composable
fun SpineToggleRow(
    title: String,
    subtitle: String,
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit,
    modifier: Modifier = Modifier
) {
    val colors = SpineTheme.colors
    val type = SpineTheme.type
    val interaction = remember { MutableInteractionSource() }
    val pressed by interaction.collectIsPressedAsState()
    Row(
        modifier = modifier
            .fillMaxWidth()
            .background(if (pressed) colors.well else Color.Transparent)
            .toggleable(
                value = checked,
                role = Role.Switch,
                interactionSource = interaction,
                indication = null,
                onValueChange = onCheckedChange
            )
            .padding(vertical = 10.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Column(Modifier.weight(1f)) {
            Text(text = title, style = type.body, color = colors.ink)
            Spacer(Modifier.height(2.dp))
            Text(text = subtitle, style = type.bodySmall, color = colors.graphite)
        }
        Spacer(Modifier.width(12.dp))
        SpineSwitch(checked = checked)
    }
}

@Composable
fun SpineSlider(
    value: Float,
    onValueChange: (Float) -> Unit,
    modifier: Modifier = Modifier,
    valueRange: ClosedFloatingPointRange<Float> = 0f..1f,
    onValueChangeFinished: (() -> Unit)? = null,
    enabled: Boolean = true
) {
    val colors = SpineTheme.colors
    val currentOnChange by rememberUpdatedState(onValueChange)
    val currentOnFinished by rememberUpdatedState(onValueChangeFinished)
    val range = valueRange.endInclusive - valueRange.start
    val fraction = if (range == 0f) {
        0f
    } else {
        ((value - valueRange.start) / range).coerceIn(0f, 1f)
    }
    var widthPx by remember { mutableIntStateOf(1) }
    Box(
        modifier = modifier
            .fillMaxWidth()
            .height(36.dp)
            .onSizeChanged { widthPx = it.width.coerceAtLeast(1) }
            .then(
                if (enabled) {
                    Modifier.pointerInput(valueRange) {
                        awaitEachGesture {
                            val down = awaitFirstDown()
                            fun update(x: Float) {
                                val width = widthPx.toFloat().coerceAtLeast(1f)
                                val position = (x / width).coerceIn(0f, 1f)
                                val span = valueRange.endInclusive - valueRange.start
                                currentOnChange(valueRange.start + span * position)
                            }
                            update(down.position.x)
                            down.consume()
                            drag(down.id) { change ->
                                update(change.position.x)
                                change.consume()
                            }
                            currentOnFinished?.invoke()
                        }
                    }
                } else {
                    Modifier
                }
            )
            .drawBehind {
                val cy = size.height / 2f
                val startX = 4.dp.toPx()
                val endX = size.width - 4.dp.toPx()
                val trackWidth = endX - startX
                val thumbX = startX + trackWidth * fraction
                drawLine(
                    color = colors.silver,
                    start = Offset(startX, cy),
                    end = Offset(endX, cy),
                    strokeWidth = 1.dp.toPx()
                )
                drawLine(
                    color = if (enabled) colors.ink else colors.pewter,
                    start = Offset(startX, cy),
                    end = Offset(thumbX, cy),
                    strokeWidth = 2.dp.toPx()
                )
                val thumbWidth = 4.dp.toPx()
                val thumbHeight = 18.dp.toPx()
                drawRect(
                    color = if (enabled) colors.ink else colors.pewter,
                    topLeft = Offset(thumbX - thumbWidth / 2f, cy - thumbHeight / 2f),
                    size = Size(thumbWidth, thumbHeight)
                )
            }
    )
}

@Composable
fun SpineTabBar(
    items: List<SpineTabItem>,
    selectedIndex: Int,
    onSelect: (Int) -> Unit,
    modifier: Modifier = Modifier
) {
    val colors = SpineTheme.colors
    val type = SpineTheme.type
    Column(
        modifier = modifier
            .fillMaxWidth()
            .background(colors.canvas)
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(SpineStillDimens.rule)
                .background(colors.ink)
        )
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .height(SpineStillDimens.tabHeight),
            verticalAlignment = Alignment.CenterVertically
        ) {
            items.forEachIndexed { index, item ->
                val selected = index == selectedIndex
                val tint = if (selected) colors.ink else colors.pewter
                Column(
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxHeight()
                        .spinePressable(onClick = { onSelect(index) }),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.Center
                ) {
                    Box(
                        modifier = Modifier.height(8.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        if (selected) {
                            Rhombus(modifier = Modifier.size(6.dp), color = colors.ink)
                        }
                    }
                    Icon(
                        imageVector = if (selected) item.iconFilled else item.iconOutlined,
                        contentDescription = item.label,
                        tint = tint,
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(Modifier.height(4.dp))
                    Text(
                        text = item.label,
                        style = type.tab,
                        color = tint,
                        maxLines = 1
                    )
                }
            }
        }
    }
}

data class SpineTabItem(
    val label: String,
    val iconOutlined: ImageVector,
    val iconFilled: ImageVector
)

@Composable
fun DiamondBadge(
    time: String,
    modifier: Modifier = Modifier
) {
    val colors = SpineTheme.colors
    val type = SpineTheme.type
    Box(
        modifier = modifier.size(SpineStillDimens.badgeWidth, SpineStillDimens.badgeHeight),
        contentAlignment = Alignment.Center
    ) {
        Canvas(Modifier.matchParentSize()) {
            fun diamond(scale: Float): Path {
                val cx = size.width / 2f
                val cy = size.height / 2f
                val rx = cx * scale
                val ry = cy * scale
                return Path().apply {
                    moveTo(cx, cy - ry)
                    lineTo(cx + rx, cy)
                    lineTo(cx, cy + ry)
                    lineTo(cx - rx, cy)
                    close()
                }
            }
            drawPath(diamond(1f), colors.ink)
            listOf(0.84f, 0.68f, 0.52f).forEach { scale ->
                drawPath(
                    path = diamond(scale),
                    color = colors.onInk.copy(alpha = 0.16f),
                    style = Stroke(width = 0.6.dp.toPx())
                )
            }
        }
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            Text(text = "NOW", style = type.badge, color = colors.onInk)
            Text(text = "PLAYING", style = type.badge, color = colors.onInk)
            Text(text = time, style = type.data, color = colors.onInk)
        }
    }
}

/**
 * Procedural silver-gelatin still: strictly black-and-white, grainy and
 * vignetted. The motif is selected deterministically from the quote text hash
 * so changing the sentence also changes the contact print.
 */
@Composable
fun SpineStill(
    seed: Int,
    modifier: Modifier = Modifier
) {
    Canvas(modifier.clipToBounds()) {
        val w = size.width
        val h = size.height
        if (w <= 0f || h <= 0f) return@Canvas
        val motif = ((seed % 4) + 4) % 4
        when (motif) {
            0 -> drawCorridorStill(w, h, seed)
            1 -> drawPierStill(w, h, seed)
            2 -> drawStairsStill(w, h, seed)
            else -> drawRidgeStill(w, h, seed)
        }
        drawStillGrain(seed, w, h)
        drawStillVignette(w, h)
    }
}

private fun DrawScope.drawCorridorStill(w: Float, h: Float, seed: Int) {
    val highlight = Color(0xFFF5F5F5)
    val shadow = Color(0xFF0A0A0A)
    drawRect(Brush.verticalGradient(listOf(Color(0xFF202020), shadow)))

    val backLeft = w * 0.30f
    val backRight = w * 0.70f
    val backTop = h * 0.15f
    val backBottom = h * 0.66f

    // Ceiling
    val ceiling = Path().apply {
        moveTo(0f, 0f)
        lineTo(w, 0f)
        lineTo(backRight, backTop)
        lineTo(backLeft, backTop)
        close()
    }
    drawPath(ceiling, Color(0xFF272727))

    // Left wall
    val leftWall = Path().apply {
        moveTo(0f, 0f)
        lineTo(backLeft, backTop)
        lineTo(backLeft, backBottom)
        lineTo(0f, h)
        close()
    }
    drawPath(leftWall, Color(0xFF1B1B1B))
    // Left side doorway
    val leftDoor = Path().apply {
        moveTo(w * 0.035f, h * 0.25f)
        lineTo(w * 0.135f, h * 0.22f)
        lineTo(w * 0.135f, h * 0.55f)
        lineTo(w * 0.035f, h * 0.65f)
        close()
    }
    drawPath(leftDoor, shadow)
    drawPath(
        leftDoor,
        Color(0xFF444444),
        style = Stroke(width = 0.8.dp.toPx())
    )

    // Right wall
    val rightWall = Path().apply {
        moveTo(w, 0f)
        lineTo(backRight, backTop)
        lineTo(backRight, backBottom)
        lineTo(w, h)
        close()
    }
    drawPath(rightWall, Color(0xFF232323))
    // Right side doorway
    val rightDoor = Path().apply {
        moveTo(w * 0.965f, h * 0.25f)
        lineTo(w * 0.865f, h * 0.22f)
        lineTo(w * 0.865f, h * 0.55f)
        lineTo(w * 0.965f, h * 0.65f)
        close()
    }
    drawPath(rightDoor, shadow)
    drawPath(
        rightDoor,
        Color(0xFF444444),
        style = Stroke(width = 0.8.dp.toPx())
    )

    // Floor
    val floor = Path().apply {
        moveTo(0f, h)
        lineTo(backLeft, backBottom)
        lineTo(backRight, backBottom)
        lineTo(w, h)
        close()
    }
    drawPath(
        floor,
        Brush.verticalGradient(
            colors = listOf(Color(0xFF8E8F8E), Color(0xFF3A3A3A), Color(0xFF151515)),
            startY = backBottom,
            endY = h
        )
    )
    // Floor perspective seams
    listOf(0.18f, 0.32f, 0.68f, 0.82f).forEach { t ->
        drawLine(
            color = Color(0x551C1C1C),
            start = Offset(w * t, h),
            end = Offset(w * (0.5f + (t - 0.5f) * 0.25f), backBottom),
            strokeWidth = 0.8.dp.toPx()
        )
    }

    // Back wall
    drawRect(
        color = Color(0xFF4A4A4A),
        topLeft = Offset(backLeft, backTop),
        size = Size(backRight - backLeft, backBottom - backTop)
    )
    drawRect(
        color = Color(0xFF2A2A2A),
        topLeft = Offset(backLeft, backTop),
        size = Size(backRight - backLeft, h * 0.02f)
    )

    // Bright doorway with layered glow frames
    val doorWidth = w * 0.125f
    val doorLeft = w * 0.5f - doorWidth / 2f
    val doorTop = h * 0.25f
    val doorHeight = h * 0.41f
    drawRect(
        color = highlight.copy(alpha = 0.20f),
        topLeft = Offset(doorLeft - w * 0.055f, doorTop - h * 0.03f),
        size = Size(doorWidth + w * 0.11f, doorHeight + h * 0.06f)
    )
    drawRect(
        color = highlight.copy(alpha = 0.42f),
        topLeft = Offset(doorLeft - w * 0.024f, doorTop - h * 0.014f),
        size = Size(doorWidth + w * 0.048f, doorHeight + h * 0.03f)
    )
    drawRect(
        color = highlight,
        topLeft = Offset(doorLeft, doorTop),
        size = Size(doorWidth, doorHeight)
    )
    // Light spill on floor
    val spill = Path().apply {
        moveTo(doorLeft, doorTop + doorHeight)
        lineTo(doorLeft + doorWidth, doorTop + doorHeight)
        lineTo(w * 0.68f, h)
        lineTo(w * 0.32f, h)
        close()
    }
    drawPath(spill, Color(0x44F5F5F5))

    // Lone figure silhouette in the doorway
    val figureX = doorLeft + doorWidth * 0.5f
    val figureTop = doorTop + doorHeight * 0.56f
    drawCircle(
        color = shadow,
        radius = h * 0.02f,
        center = Offset(figureX, figureTop)
    )
    drawRect(
        color = shadow,
        topLeft = Offset(figureX - w * 0.016f, figureTop + h * 0.022f),
        size = Size(w * 0.032f, doorHeight * 0.40f)
    )
    // Subtle variation from quote seed
    if (seed and 1 == 1) {
        drawRect(
            color = Color(0x22F5F5F5),
            topLeft = Offset(doorLeft - w * 0.10f, doorTop + doorHeight),
            size = Size(doorWidth + w * 0.20f, h * 0.04f)
        )
    }
}

private fun DrawScope.drawPierStill(w: Float, h: Float, seed: Int) {
    val highlight = Color(0xFFF5F5F5)
    val shadow = Color(0xFF0A0A0A)
    val horizon = h * 0.52f

    drawRect(
        brush = Brush.verticalGradient(
            colors = listOf(Color(0xFFE8E8E6), Color(0xFFC3C4C3), Color(0xFF8E8F8E)),
            startY = 0f,
            endY = horizon
        ),
        topLeft = Offset.Zero,
        size = Size(w, horizon)
    )
    drawRect(
        brush = Brush.verticalGradient(
            colors = listOf(Color(0xFF7A7A7A), Color(0xFF2C2C2C), Color(0xFF0E0E0E)),
            startY = horizon,
            endY = h
        ),
        topLeft = Offset(0f, horizon),
        size = Size(w, h - horizon)
    )

    val variation = ((seed ushr 4) and 0x0F) / 15f
    val sunX = w * (0.30f + variation * 0.12f)
    val sunY = h * 0.33f
    val glowRadius = h * 0.30f
    drawCircle(
        brush = Brush.radialGradient(
            colorStops = arrayOf(
                0.0f to Color(0xD9F5F5F5),
                0.32f to Color(0x77F5F5F5),
                0.68f to Color(0x22F5F5F5),
                1.0f to Color.Transparent
            ),
            center = Offset(sunX, sunY),
            radius = glowRadius
        ),
        radius = glowRadius,
        center = Offset(sunX, sunY)
    )
    drawCircle(
        color = highlight,
        radius = h * 0.075f,
        center = Offset(sunX, sunY)
    )
    drawRect(
        color = Color(0x99F5F5F5),
        topLeft = Offset(sunX - w * 0.18f, horizon - 1.dp.toPx()),
        size = Size(w * 0.36f, 2.dp.toPx())
    )

    // Sun reflection dashes
    for (i in 0 until 15) {
        val t = i / 14f
        val y = horizon + h * 0.025f + t * h * 0.42f
        val half = w * (0.075f * (1f - t * 0.45f)) *
            (0.5f + 0.5f * (((i * 37) % 10) / 10f))
        drawRect(
            color = Color(0x55F5F5F5),
            topLeft = Offset(sunX - half, y),
            size = Size(half * 2f, (1.2f + t * 2.2f).dp.toPx())
        )
    }

    // Pier silhouette from the right edge
    val tipX = w * 0.60f
    val deck = Path().apply {
        moveTo(w, h * 0.66f)
        lineTo(tipX, h * 0.545f)
        lineTo(tipX, h * 0.575f)
        lineTo(w, h * 0.78f)
        close()
    }
    drawPath(deck, shadow)
    val rail = Path().apply {
        moveTo(w, h * 0.53f)
        lineTo(tipX, h * 0.512f)
        lineTo(tipX, h * 0.525f)
        lineTo(w, h * 0.575f)
        close()
    }
    drawPath(rail, shadow)
    for (i in 0..6) {
        val t = i / 6f
        val x = w - (w - tipX) * t
        val top = h * (0.512f + 0.02f * t)
        val bottom = h * (0.66f + 0.06f * t)
        val postWidth = 3.5.dp.toPx() * (1f - t * 0.55f)
        drawRect(
            color = shadow,
            topLeft = Offset(x - postWidth / 2f, top),
            size = Size(postWidth, bottom - top)
        )
    }
}

private fun DrawScope.drawStairsStill(w: Float, h: Float, seed: Int) {
    val highlight = Color(0xFFF5F5F5)
    drawRect(
        Brush.verticalGradient(listOf(Color(0xFFE9E9E7), Color(0xFFC3C4C3)))
    )
    // Dark architectural wall on the right
    drawRect(
        color = Color(0xFF1C1C1C),
        topLeft = Offset(w * 0.60f, 0f),
        size = Size(w * 0.40f, h)
    )
    // Tall window at upper left
    drawRect(
        color = highlight,
        topLeft = Offset(w * 0.10f, h * 0.10f),
        size = Size(w * 0.22f, h * 0.30f)
    )
    val mullion = 2.dp.toPx()
    drawRect(
        color = Color(0xFF2A2A2A),
        topLeft = Offset(w * 0.205f, h * 0.10f),
        size = Size(mullion, h * 0.30f)
    )
    drawRect(
        color = Color(0xFF2A2A2A),
        topLeft = Offset(w * 0.10f, h * 0.245f),
        size = Size(w * 0.22f, mullion)
    )
    // Light shaft across the wall
    val shaft = Path().apply {
        moveTo(w * 0.10f, h * 0.40f)
        lineTo(w * 0.32f, h * 0.40f)
        lineTo(w * 0.60f, h * 0.80f)
        lineTo(w * 0.18f, h)
        lineTo(0f, h)
        lineTo(0f, h * 0.62f)
        close()
    }
    drawPath(shaft, Color(0x66F5F5F5))

    // Ascending staircase, kept inside the light wall
    val steps = 8
    val stepWidth = w * 0.068f
    val stepHeight = h * 0.085f
    for (i in 0 until steps) {
        val x = w * 0.03f + i * stepWidth
        val top = h * 0.90f - i * stepHeight
        drawRect(
            color = Color(0xFF1C1C1C),
            topLeft = Offset(x, top),
            size = Size(stepWidth * 1.18f, h - top)
        )
        drawLine(
            color = highlight,
            start = Offset(x, top),
            end = Offset(x + stepWidth * 1.18f, top),
            strokeWidth = 2.dp.toPx()
        )
    }
    // Handrail
    drawLine(
        color = Color(0xFF0A0A0A),
        start = Offset(w * 0.04f, h * 0.78f),
        end = Offset(w * 0.61f, h * 0.21f),
        strokeWidth = 4.dp.toPx()
    )
    for (i in 0..5) {
        val t = i / 5f
        val fx = 0.08f + 0.50f * t
        val x = w * fx
        val y = h * (0.82f - fx)
        drawLine(
            color = Color(0xFF0A0A0A),
            start = Offset(x, y),
            end = Offset(x - w * 0.015f, y + h * 0.12f),
            strokeWidth = 1.5.dp.toPx()
        )
    }
    if (seed and 2 == 2) {
        drawRect(
            color = Color(0x33F5F5F5),
            topLeft = Offset(w * 0.60f, 0f),
            size = Size(w * 0.02f, h)
        )
    }
}

private fun DrawScope.drawRidgeStill(w: Float, h: Float, seed: Int) {
    drawRect(
        Brush.verticalGradient(
            listOf(Color(0xFFF5F5F5), Color(0xFFC3C4C3), Color(0xFF8E8F8E))
        )
    )
    drawCircle(
        color = Color(0xFFF5F5F5),
        radius = h * 0.14f,
        center = Offset(w * 0.68f, h * 0.30f)
    )
    drawCircle(
        color = Color(0x33F5F5F5),
        radius = h * 0.21f,
        center = Offset(w * 0.68f, h * 0.30f)
    )
    drawRidge(w, h, baseY = 0.56f, amplitude = 0.10f, color = Color(0xFF9C9D9C), segments = 9, seed = seed)
    drawRect(
        color = Color(0x55F5F5F5),
        topLeft = Offset(0f, h * 0.56f),
        size = Size(w, h * 0.05f)
    )
    drawRidge(w, h, baseY = 0.68f, amplitude = 0.12f, color = Color(0xFF5A5A5A), segments = 7, seed = seed + 7)
    drawRect(
        color = Color(0x33EBEAE8),
        topLeft = Offset(0f, h * 0.70f),
        size = Size(w, h * 0.04f)
    )
    drawRidge(w, h, baseY = 0.83f, amplitude = 0.10f, color = Color(0xFF1C1C1C), segments = 6, seed = seed + 13)
    drawRect(
        color = Color(0xFF0A0A0A),
        topLeft = Offset(0f, h * 0.93f),
        size = Size(w, h * 0.07f)
    )
}

private fun DrawScope.drawRidge(
    w: Float,
    h: Float,
    baseY: Float,
    amplitude: Float,
    color: Color,
    segments: Int,
    seed: Int
) {
    val random = Random(seed)
    val path = Path()
    path.moveTo(0f, h)
    path.lineTo(0f, h * baseY)
    val step = w / segments
    for (i in 0..segments) {
        val px = i * step
        val py = h * baseY - h * amplitude * random.nextFloat()
        path.lineTo(px, py)
        if (i < segments) {
            val midX = px + step * 0.5f
            val midY = h * baseY - h * amplitude * (0.35f + random.nextFloat() * 0.95f)
            path.lineTo(midX, midY)
        }
    }
    path.lineTo(w, h)
    path.close()
    drawPath(path, color)
}

private fun DrawScope.drawStillGrain(seed: Int, w: Float, h: Float) {
    val areaDp2 = (w / density) * (h / density)
    val count = (areaDp2 / 32f).toInt().coerceIn(400, 3200)
    val random = Random(seed xor 0x5A17)
    val light = ArrayList<Offset>(count / 2)
    val dark = ArrayList<Offset>(count / 2)
    repeat(count) { index ->
        val point = Offset(random.nextFloat() * w, random.nextFloat() * h)
        if (index % 2 == 0) light += point else dark += point
    }
    val stroke = 1.1.dp.toPx()
    drawPoints(
        points = light,
        pointMode = PointMode.Points,
        color = Color.White.copy(alpha = 0.14f),
        strokeWidth = stroke,
        cap = StrokeCap.Square
    )
    drawPoints(
        points = dark,
        pointMode = PointMode.Points,
        color = Color.Black.copy(alpha = 0.16f),
        strokeWidth = stroke,
        cap = StrokeCap.Square
    )
}

private fun DrawScope.drawStillVignette(w: Float, h: Float) {
    drawRect(
        brush = Brush.radialGradient(
            colorStops = arrayOf(
                0f to Color.Transparent,
                0.50f to Color.Transparent,
                1f to Color.Black.copy(alpha = 0.5f)
            ),
            center = Offset(w / 2f, h / 2f),
            radius = max(w, h) * 0.72f
        )
    )
}
