package com.example.movieappcompose2.ui.util

import androidx.compose.runtime.Composable
import androidx.compose.ui.platform.LocalConfiguration

@Composable
fun isLandscape(): Boolean {
    val config = LocalConfiguration.current
    return config.orientation == android.content.res.Configuration.ORIENTATION_LANDSCAPE
}
