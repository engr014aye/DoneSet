package com.khanzada.doneset.ui.theme

import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.Font
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.sp
import androidx.compose.material3.Typography

// ── Inter Font Family ──────────────────────────────────────────────────────────
// The Inter font files must be placed in res/font/:
//   inter_regular.ttf  → FontWeight.Normal
//   inter_medium.ttf   → FontWeight.Medium
//   inter_semibold.ttf → FontWeight.SemiBold
//   inter_bold.ttf     → FontWeight.Bold
//   inter_extrabold.ttf→ FontWeight.ExtraBold
//
// If you don't have the font files, delete the Font() calls and use
// FontFamily.Default — the system sans-serif will be used instead.
// ────────────────────────────────────────────────────────────────────────────────
val InterFontFamily = FontFamily.Default   // Swap to custom FontFamily once files are added

// ── Typography Scale ──────────────────────────────────────────────────────────
val DoneSetTypography = Typography(

    // Large collapsing title in LargeTopAppBar
    displayLarge = TextStyle(
        fontFamily = InterFontFamily,
        fontWeight = FontWeight.ExtraBold,
        fontSize = 36.sp,
        lineHeight = 44.sp,
        letterSpacing = (-1).sp
    ),

    // Collapsed app bar title
    titleLarge = TextStyle(
        fontFamily = InterFontFamily,
        fontWeight = FontWeight.ExtraBold,
        fontSize = 22.sp,
        lineHeight = 28.sp,
        letterSpacing = (-0.5).sp
    ),

    // Section headers (e.g., "Completed")
    titleMedium = TextStyle(
        fontFamily = InterFontFamily,
        fontWeight = FontWeight.SemiBold,
        fontSize = 14.sp,
        lineHeight = 20.sp,
        letterSpacing = (0.5).sp
    ),

    // Task item title — primary readable text
    bodyLarge = TextStyle(
        fontFamily = InterFontFamily,
        fontWeight = FontWeight.Normal,
        fontSize = 17.sp,
        lineHeight = 24.sp,
        letterSpacing = 0.sp
    ),

    // Timestamps, secondary labels
    bodySmall = TextStyle(
        fontFamily = InterFontFamily,
        fontWeight = FontWeight.Normal,
        fontSize = 13.sp,
        lineHeight = 18.sp,
        letterSpacing = 0.sp
    ),

    // Buttons
    labelLarge = TextStyle(
        fontFamily = InterFontFamily,
        fontWeight = FontWeight.SemiBold,
        fontSize = 15.sp,
        lineHeight = 20.sp,
        letterSpacing = 0.sp
    )
)
