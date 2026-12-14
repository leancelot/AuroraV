package com.galaxyrio.gracelauncher.ui.theme

import androidx.compose.ui.geometry.Offset
import androidx.compose.animation.core.spring

/**
 * Aurora V motion calibration: short, smooth, barely any overshoot, and
 * interruptible mid-gesture (Animatable springs keep their velocity when
 * retargeted). One place to tune the feel of every main transition.
 */
internal object AuroraMotion {
    /** Page-level travel: drawer/home swap. */
    val pageSpring = spring<Offset>(dampingRatio = 0.92f, stiffness = 420f)
    /** Popup/panel morph from the touched app. */
    val popupSpring = spring<Float>(dampingRatio = 0.88f, stiffness = 520f)
    /** Small press feedback on rows. */
    val pressSpring = spring<Float>(dampingRatio = 0.85f, stiffness = 900f)
}
