package com.owlcoder.animeschedule.ui.theme

import androidx.compose.material3.Typography
import androidx.compose.ui.text.ExperimentalTextApi
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.Font
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontVariation
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.em
import androidx.compose.ui.unit.sp
import com.owlcoder.animeschedule.R

/** Inter at one optical size: large titles get its display cut, running text its text cut. */
@OptIn(ExperimentalTextApi::class)
private fun inter(opticalSize: Float) = FontFamily(
    listOf(FontWeight.Normal, FontWeight.Medium, FontWeight.SemiBold, FontWeight.Bold).map { weight ->
        Font(
            resId = R.font.inter,
            weight = weight,
            variationSettings = FontVariation.Settings(
                FontVariation.weight(weight.weight),
                FontVariation.Setting("opsz", opticalSize),
            ),
        )
    },
)

private val InterText = inter(14f)
private val InterDisplay = inter(28f)

/** Inter at [size] sp, tracked a little tighter the larger it gets. */
private fun appStyle(size: Int, weight: FontWeight, lineHeight: Int) = TextStyle(
    fontFamily = if (size >= 20) InterDisplay else InterText,
    fontWeight = weight,
    fontSize = size.sp,
    lineHeight = lineHeight.sp,
    letterSpacing = when {
        size >= 28 -> (-0.022).em
        size >= 17 -> (-0.014).em
        else -> (-0.004).em
    },
)

/** The iPhone text roles mapped onto Material's names. */
val AnimeScheduleTypography = Typography(
    displayLarge = appStyle(34, FontWeight.Bold, 40),
    displayMedium = appStyle(34, FontWeight.Bold, 40),
    displaySmall = appStyle(28, FontWeight.Bold, 34),
    headlineLarge = appStyle(28, FontWeight.Bold, 34),
    headlineMedium = appStyle(22, FontWeight.Bold, 28),
    headlineSmall = appStyle(20, FontWeight.Bold, 25),
    titleLarge = appStyle(20, FontWeight.SemiBold, 25),
    titleMedium = appStyle(17, FontWeight.SemiBold, 22),
    titleSmall = appStyle(15, FontWeight.SemiBold, 20),
    bodyLarge = appStyle(17, FontWeight.Normal, 22),
    bodyMedium = appStyle(16, FontWeight.Normal, 21),
    bodySmall = appStyle(13, FontWeight.Normal, 18),
    labelLarge = appStyle(15, FontWeight.SemiBold, 20),
    labelMedium = appStyle(13, FontWeight.Medium, 17),
    labelSmall = appStyle(11, FontWeight.Medium, 14),
)

val Typography = AnimeScheduleTypography
