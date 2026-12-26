package com.nutriplan.android.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.ExperimentalMaterial3ExpressiveApi
import androidx.compose.material3.MaterialExpressiveTheme
import androidx.compose.material3.MotionScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.platform.LocalInspectionMode

/**
 * Get the current platform name for debugging/logging.
 */
@Composable
fun getPlatformName(): String = if (LocalInspectionMode.current) {
    "Preview"
} else {
    "Unknown"
}

/**
 * Apply the NutriPlan theme.
 *
 * Uses the system dark/light setting and Material 3 Expressive motion plus the app's full
 * color, shape and typography tokens. Built on AndroidX Compose Material 3 (Apache-2.0).
 */
@OptIn(ExperimentalMaterial3ExpressiveApi::class)
@Composable
fun NutriPlanTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    content: @Composable () -> Unit,
) {
    val colorScheme = if (darkTheme) DarkColorScheme else LightColorScheme

    MaterialExpressiveTheme(
        colorScheme = colorScheme,
        motionScheme = MotionScheme.expressive(),
        shapes = NutriPlanShapes,
        typography = NutriPlanTypography,
        content = content,
    )
}
