package com.sbro.emucorex.ui.theme

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Shapes
import androidx.compose.ui.unit.dp

// Shared NEXUS layout scale. Keep the legacy screen inset unchanged until each screen
// is migrated deliberately; new and refreshed UI should use these named increments.
object NexusSpacing {
    val xxs = 2.dp
    val xs = 4.dp
    val sm = 8.dp
    val md = 12.dp
    val lg = 16.dp
    val xl = 20.dp
    val xxl = 24.dp
    val xxxl = 32.dp
}

object NexusTouchTarget {
    val minimum = 48.dp
}

internal val NexusShapes = Shapes(
    extraSmall = RoundedCornerShape(8.dp),
    small = RoundedCornerShape(12.dp),
    medium = RoundedCornerShape(16.dp),
    large = RoundedCornerShape(24.dp),
    extraLarge = RoundedCornerShape(32.dp)
)

// Existing screens retain their current inset while the design-system migration proceeds.
val ScreenHorizontalPadding = 8.dp
