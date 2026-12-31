package com.owlcoder.animeschedule.presentation.components

import androidx.compose.ui.platform.testTag
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.animateColorAsState
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawWithCache
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.graphics.drawOutline
import androidx.compose.ui.graphics.drawscope.translate
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.LayoutDirection

data class SegmentOption(val label: String, val icon: ImageVector, val count: Int? = null, val testTag: String? = null)

/** The iPhone segmented control: one capsule track with a thumb that slides to the choice. */
@Composable
fun AppSegmentedControl(
    options: List<SegmentOption>,
    selectedIndex: Int,
    onSelect: (Int) -> Unit,
    modifier: Modifier = Modifier,
    compact: Boolean = false,
    /** Segments stack once they would be narrower than this at the current font size. */
    minSegmentWidth: androidx.compose.ui.unit.Dp = 96.dp,
) {
    if (options.isEmpty()) return
    val motion = LocalMotionPolicy.current
    val indicator = animateFloatAsState(selectedIndex.coerceIn(options.indices).toFloat(),
        motion.iosDecelerate(IosMotion.Standard), label = "segment-indicator")
    val gap = 3.dp
    val dark = MaterialTheme.colorScheme.background.luminance() < .35f
    val fill = if (dark) Color.White.copy(alpha = .16f) else Color.White
    val shade = Color.Black.copy(alpha = if (dark) 0f else .08f)
    val shape = com.owlcoder.animeschedule.ui.theme.PillShape
    val rtl = LocalLayoutDirection.current == LayoutDirection.Rtl
    val density = LocalDensity.current
    val lineHeight = with(density) { MaterialTheme.typography.labelLarge.lineHeight.toDp() }
    Surface(modifier.fillMaxWidth(), shape = if (options.size > 0) androidx.compose.foundation.shape.RoundedCornerShape(27.dp) else shape,
        color = MaterialTheme.colorScheme.surfaceContainerHighest) {
        BoxWithConstraints(Modifier.fillMaxWidth()) {
            val stacked = maxWidth / options.size.toFloat() < minSegmentWidth * density.fontScale
            val track = Modifier.fillMaxWidth().padding(gap).selectableGroup().drawWithCache {
                val spacing = gap.toPx()
                val extent = ((if (stacked) size.height else size.width) - spacing * (options.size - 1)) / options.size
                val itemSize = if (stacked) Size(size.width, extent) else Size(extent, size.height)
                val outline = shape.createOutline(itemSize, layoutDirection, this)
                onDrawBehind {
                    val position = if (!stacked && rtl) options.lastIndex - indicator.value else indicator.value
                    val offset = position * (extent + spacing)
                    translate(left = if (stacked) 0f else offset, top = if (stacked) offset else 0f) {
                        translate(top = 1.5.dp.toPx()) { drawOutline(outline, shade) }
                        drawOutline(outline, fill)
                    }
                }
            }
            val segment: @Composable (Int, SegmentOption, Modifier) -> Unit = { index, option, itemModifier ->
                val selected = selectedIndex == index
                val interaction = remember { MutableInteractionSource() }
                val tint by animateColorAsState(
                    if (selected) MaterialTheme.colorScheme.onSurface else MaterialTheme.colorScheme.onSurfaceVariant,
                    motion.iosTween(IosMotion.Quick), label = "segment-tint")
                Row(itemModifier.heightIn(min = 48.dp).then(option.testTag?.let { Modifier.testTag(it) } ?: Modifier).clip(shape)
                    .selectable(selected, interaction, indication = null, role = Role.Tab, onClick = { onSelect(index) })
                    .iosPressScale(interaction)
                    .padding(horizontal = 8.dp, vertical = 4.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.Center) {
                    Text(option.label + (option.count?.takeIf { it > 0 }?.let { " · $it" } ?: ""),
                        Modifier.weight(1f, fill = false), color = tint, style = MaterialTheme.typography.labelLarge,
                        fontWeight = if (selected) FontWeight.SemiBold else FontWeight.Medium, textAlign = TextAlign.Center,
                        maxLines = 2, overflow = androidx.compose.ui.text.style.TextOverflow.Ellipsis)
                }
            }
            if (stacked) {
                val rowHeight = maxOf(48.dp, lineHeight * 2 + if (compact) 12.dp else 20.dp)
                Column(track, verticalArrangement = Arrangement.spacedBy(gap)) {
                    options.forEachIndexed { index, option -> segment(index, option, Modifier.fillMaxWidth().height(rowHeight)) }
                }
            } else Row(track.height(IntrinsicSize.Min), horizontalArrangement = Arrangement.spacedBy(gap)) {
                options.forEachIndexed { index, option -> segment(index, option, Modifier.weight(1f).fillMaxHeight()) }
            }
        }
    }
}
