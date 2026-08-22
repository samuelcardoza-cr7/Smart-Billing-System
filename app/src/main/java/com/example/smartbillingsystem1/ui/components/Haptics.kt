package com.example.smartbillingsystem1.ui.components

import android.view.HapticFeedbackConstants
import android.view.View
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.platform.LocalView

class HapticHelper(private val view: View) {
    fun tick() {
        try {
            view.performHapticFeedback(HapticFeedbackConstants.CLOCK_TICK)
        } catch (_: Exception) {}
    }

    fun click() {
        try {
            view.performHapticFeedback(HapticFeedbackConstants.KEYBOARD_TAP)
        } catch (_: Exception) {}
    }

    fun heavy() {
        try {
            view.performHapticFeedback(HapticFeedbackConstants.LONG_PRESS)
        } catch (_: Exception) {}
    }

    fun success() {
        try {
            view.performHapticFeedback(HapticFeedbackConstants.CONFIRM)
        } catch (_: Exception) {
            click()
        }
    }
}

@Composable
fun rememberHaptic(): HapticHelper {
    val view = LocalView.current
    return remember(view) { HapticHelper(view) }
}
