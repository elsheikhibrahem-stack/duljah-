package com.example

import android.content.Intent
import android.os.Bundle
import android.view.KeyEvent
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.unit.LayoutDirection
import com.example.notifications.ReminderScheduler
import com.example.ui.DuljahApp

class MainActivity : ComponentActivity() {
    private var tasbihScreenLocked = false
    private var tasbihVolumeIncrement: (() -> Unit)? = null
    private var initialSectionKey by mutableStateOf<String?>(null)
    private var sectionNavigationSeq by mutableIntStateOf(0)
    private var initialOpenRoute by mutableStateOf<String?>(null)
    private var routeNavigationSeq by mutableIntStateOf(0)

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        ReminderScheduler.ensureChannel(this)
        handleLaunchIntent(intent)

        setContent {
            CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
                DuljahApp(
                    initialSectionKey = initialSectionKey,
                    sectionNavigationSeq = sectionNavigationSeq,
                    initialOpenRoute = initialOpenRoute,
                    routeNavigationSeq = routeNavigationSeq,
                    onTasbihLockModeChanged = ::updateTasbihLockMode,
                )
            }
        }
    }

    override fun onNewIntent(intent: Intent) {
        super.onNewIntent(intent)
        setIntent(intent)
        handleLaunchIntent(intent)
    }

    override fun dispatchKeyEvent(event: KeyEvent): Boolean {
        val isVolumeKey = event.keyCode == KeyEvent.KEYCODE_VOLUME_UP ||
            event.keyCode == KeyEvent.KEYCODE_VOLUME_DOWN
        if (tasbihScreenLocked && isVolumeKey) {
            if (event.action == KeyEvent.ACTION_DOWN && event.repeatCount == 0) {
                tasbihVolumeIncrement?.invoke()
            }
            return true
        }
        return super.dispatchKeyEvent(event)
    }

    private fun updateTasbihLockMode(locked: Boolean, onVolumeIncrement: (() -> Unit)?) {
        tasbihScreenLocked = locked
        tasbihVolumeIncrement = if (locked) onVolumeIncrement else null
    }

    private fun handleLaunchIntent(intent: Intent?) {
        val route = intent?.getStringExtra("open_route")
        if (!route.isNullOrBlank()) {
            initialOpenRoute = route
            routeNavigationSeq += 1
        }
        val section = intent?.getStringExtra("open_section")
        if (!section.isNullOrBlank()) {
            initialSectionKey = section
            sectionNavigationSeq += 1
        }
    }
}
