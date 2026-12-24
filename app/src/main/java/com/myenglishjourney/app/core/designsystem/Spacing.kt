package com.myenglishjourney.app.core.designsystem

import androidx.compose.ui.unit.dp

/** Spacing system based on a 4dp grid. */
object Spacing {
    val xs = 4.dp
    val sm = 8.dp
    val md = 12.dp
    val lg = 16.dp
    val xl = 24.dp
    val xxl = 32.dp
}

/** Consistent icon sizing. */
object IconSize {
    val sm = 18.dp
    val md = 24.dp
    val lg = 28.dp
}

/** Animation durations in milliseconds. Subtle and cheap by design. */
object Motion {
    const val fast = 150
    const val normal = 220
}
