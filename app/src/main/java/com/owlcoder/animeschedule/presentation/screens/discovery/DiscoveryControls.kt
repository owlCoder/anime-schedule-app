package com.owlcoder.animeschedule.presentation.screens.discovery

import com.owlcoder.animeschedule.ui.theme.LocalHighContrast
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.selection.toggleable
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Check
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.runtime.getValue
import androidx.compose.animation.animateColorAsState
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.res.stringResource
import com.owlcoder.animeschedule.R
import com.owlcoder.animeschedule.presentation.components.LocalMotionPolicy
import com.owlcoder.animeschedule.presentation.components.IosMotion
import com.owlcoder.animeschedule.presentation.components.iosTween
import com.owlcoder.animeschedule.presentation.components.iosPressScale
import java.util.Locale

@Composable
internal fun DiscoverySection(title: String) {
    Text(title, Modifier.padding(start = 16.dp, top = 8.dp), style = MaterialTheme.typography.labelLarge, color = MaterialTheme.colorScheme.onSurfaceVariant)
}

/** Intrinsic width and flexible height keep every label readable at enlarged font sizes. */
@Composable
internal fun DiscoveryChip(label: String, icon: ImageVector, selected: Boolean, onClick: () -> Unit, modifier: Modifier = Modifier, multiple: Boolean = false) {
    val shape = androidx.compose.foundation.shape.CircleShape
    val motion = LocalMotionPolicy.current
    val source = remember { MutableInteractionSource() }
    val fill by animateColorAsState(if (selected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.surface,
        motion.iosTween(IosMotion.Quick), label = "chip-fill")
    val tint by animateColorAsState(if (selected) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.onSurface,
        motion.iosTween(IosMotion.Quick), label = "chip-tint")
    val border by animateColorAsState(if (LocalHighContrast.current) MaterialTheme.colorScheme.outlineVariant else androidx.compose.ui.graphics.Color.Transparent,
        motion.iosTween(IosMotion.Quick), label = "chip-border")
    val input = if (multiple) Modifier.toggleable(selected, source, indication = null, role = Role.Checkbox, onValueChange = { onClick() })
        else Modifier.selectable(selected, source, indication = null, role = Role.RadioButton, onClick = onClick)
    Surface(modifier.iosPressScale(source, pressedScale = .98f).clip(shape).then(input), shape = shape,
        color = fill, contentColor = tint, border = BorderStroke(.6.dp, border)) {
        Row(Modifier.heightIn(min = 44.dp).padding(horizontal = 14.dp, vertical = 8.dp), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(7.dp, Alignment.CenterHorizontally)) {
            Icon(if (selected && multiple) Icons.Default.Check else icon, null, Modifier.size(18.dp))
            Text(label, style = MaterialTheme.typography.labelLarge, fontWeight = if (selected) FontWeight.SemiBold else FontWeight.Medium)
        }
    }
}

@Composable
internal fun discoveryFormatLabel(format: String?): String? = when (format?.uppercase(Locale.ROOT)) {
    "TV" -> stringResource(R.string.format_tv)
    "TV_SHORT", "TV SHORT" -> stringResource(R.string.format_tv_short)
    "MOVIE" -> stringResource(R.string.format_movie)
    "SPECIAL" -> stringResource(R.string.format_special)
    "OVA" -> stringResource(R.string.format_ova)
    "ONA" -> stringResource(R.string.format_ona)
    "MUSIC" -> stringResource(R.string.format_music)
    null -> null
    else -> format.replace('_', ' ').lowercase(Locale.ROOT).replaceFirstChar { it.titlecase(Locale.ROOT) }
}
