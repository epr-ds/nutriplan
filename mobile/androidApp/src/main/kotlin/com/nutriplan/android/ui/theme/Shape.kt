package com.nutriplan.android.ui.theme

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Shapes
import androidx.compose.ui.unit.dp

/**
 * NutriPlan shape scale.
 *
 * Generous, friendly corners in the spirit of Material 3 Expressive: small controls stay crisp,
 * while cards and sheets feel soft and tactile.
 */
val NutriPlanShapes = Shapes(
    extraSmall = RoundedCornerShape(8.dp),
    small = RoundedCornerShape(12.dp),
    medium = RoundedCornerShape(18.dp),
    large = RoundedCornerShape(24.dp),
    extraLarge = RoundedCornerShape(32.dp),
)
