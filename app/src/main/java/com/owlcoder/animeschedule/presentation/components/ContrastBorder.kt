package com.owlcoder.animeschedule.presentation.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.unit.dp
import com.owlcoder.animeschedule.ui.theme.LocalHighContrast

/** Cards stand apart by their tone; an outline appears only when stronger contrast is asked for. */
@Composable
fun contrastBorder(): BorderStroke? =
    if (LocalHighContrast.current) BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant) else null
