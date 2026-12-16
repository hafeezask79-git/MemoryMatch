package com.example.ui.components

import java.util.Locale

fun formatElapsedTime(seconds: Int): String {
    val safeSeconds = seconds.coerceAtLeast(0)
    val mins = safeSeconds / 60
    val secs = safeSeconds % 60
    return String.format(Locale.US, "%02d:%02d", mins, secs)
}
