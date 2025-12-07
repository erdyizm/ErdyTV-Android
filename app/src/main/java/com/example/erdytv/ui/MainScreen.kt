package com.example.erdytv.ui

import android.app.UiModeManager
import android.content.Context
import android.content.res.Configuration
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.setValue
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.platform.LocalContext
import com.example.erdytv.ui.tablet.TabletHome
import com.example.erdytv.ui.tv.TvHome

@Composable
fun MainScreen() {
    val context = LocalContext.current
    val configuration = LocalConfiguration.current
    val uiModeManager = context.getSystemService(Context.UI_MODE_SERVICE) as UiModeManager

    val isTv = uiModeManager.currentModeType == Configuration.UI_MODE_TYPE_TELEVISION
    
    var showSplash by androidx.compose.runtime.remember { androidx.compose.runtime.mutableStateOf(true) }

    if (showSplash) {
        com.example.erdytv.ui.splash.SplashScreen(onFinished = { showSplash = false })
    } else {
        if (isTv) {
            TvHome()
        } else {
            TabletHome()
        }
    }
}
