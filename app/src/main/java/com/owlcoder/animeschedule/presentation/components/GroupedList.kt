package com.owlcoder.animeschedule.presentation.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import com.owlcoder.animeschedule.ui.theme.GlassTokens

/**
 * One row of an iPhone grouped list, for lazy lists where the rows of a group are separate items.
 * The first and last rows round the card and a hairline starts where the text does.
 */
@Composable
fun GroupedRow(
    index: Int,
    count: Int,
    modifier: Modifier = Modifier,
    separatorInset: Dp = 16.dp,
    content: @Composable () -> Unit,
) {
    val top = if (index == 0) GlassTokens.groupRadius else 0.dp
    val bottom = if (index == count - 1) GlassTokens.groupRadius else 0.dp
    val line = MaterialTheme.colorScheme.outlineVariant
    val rtl = LocalLayoutDirection.current == LayoutDirection.Rtl
    Box(
        modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(topStart = top, topEnd = top, bottomStart = bottom, bottomEnd = bottom))
            .background(MaterialTheme.colorScheme.surface)
            .drawWithContent {
                drawContent()
                if (index < count - 1) {
                    val inset = separatorInset.toPx()
                    val y = size.height - 0.5.dp.toPx()
                    drawLine(line, Offset(if (rtl) 0f else inset, y), Offset(if (rtl) size.width - inset else size.width, y), 1f)
                }
            },
    ) { content() }
}
