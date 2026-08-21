package com.example.quantspherex.ui.theme

import androidx.compose.animation.core.*
import androidx.compose.runtime.Immutable
import androidx.compose.ui.unit.IntOffset

@Immutable
object QuantSphereMotion {
    // Consistent Durations
    const val ShortDuration = 220
    const val MediumDuration = 320
    const val LongDuration = 500

    // Premium Springs (Generic)
    fun <T> premiumSpring() = spring<T>(
        dampingRatio = Spring.DampingRatioLowBouncy,
        stiffness = Spring.StiffnessLow
    )

    fun <T> fastSpring() = spring<T>(
        dampingRatio = Spring.DampingRatioNoBouncy,
        stiffness = Spring.StiffnessMedium
    )

    fun <T> bouncySpring() = spring<T>(
        dampingRatio = Spring.DampingRatioMediumBouncy,
        stiffness = Spring.StiffnessLow
    )

    // Standard Easing
    val StandardEasing = CubicBezierEasing(0.2f, 0f, 0f, 1f)
}
