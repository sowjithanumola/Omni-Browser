package com.example

import android.app.PictureInPictureParams
import android.content.Intent
import android.content.res.Configuration
import android.os.Build
import android.os.Bundle
import android.util.Rational
import android.view.KeyEvent
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.lifecycle.ViewModelProvider
import com.example.ai.configureAppCheck
import com.example.di.AppContainer
import com.example.ui.MainBrowserScreen
import com.example.viewmodel.BrowserViewModel
import com.example.viewmodel.BrowserViewModelFactory

class MainActivity : ComponentActivity() {

    private lateinit var viewModel: BrowserViewModel
    private val isInPipState = mutableStateOf(false)
    private val addressFocusTrigger = mutableIntStateOf(0)

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        // Step 1: Configure Firebase App Check with launch intent before any UI or Firebase calls.
        configureAppCheck(this, intent)

        enableEdgeToEdge()

        val container = AppContainer(applicationContext)
        val factory = BrowserViewModelFactory(
            application = application,
            repository = container.browserRepository,
            prefsRepository = container.preferencesRepository,
            aiRepository = container.aiAssistantRepository
        )
        viewModel = ViewModelProvider(this, factory)[BrowserViewModel::class.java]

        handleExternalUrlIntent(intent)

        setContent {
            MainBrowserScreen(
                viewModel = viewModel,
                isInPipMode = isInPipState.value,
                addressFocusTrigger = addressFocusTrigger.intValue,
                onEnterPip = ::enterBrowserPip
            )
        }
    }

    override fun onNewIntent(intent: Intent) {
        super.onNewIntent(intent)
        setIntent(intent)
        handleExternalUrlIntent(intent)
    }

    private fun handleExternalUrlIntent(intent: Intent?) {
        if (intent?.action == Intent.ACTION_VIEW) {
            val url = intent.dataString
            if (!url.isNullOrBlank() && (url.startsWith("http://") || url.startsWith("https://"))) {
                viewModel.createNewTab(url = url)
            }
        }
    }

    private fun enterBrowserPip() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            try {
                val params = PictureInPictureParams.Builder()
                    .setAspectRatio(Rational(16, 10))
                    .build()
                enterPictureInPictureMode(params)
            } catch (_: Exception) {
                viewModel.showStatus("Picture-in-picture is unavailable on this device.")
            }
        } else {
            viewModel.showStatus("Picture-in-picture requires Android 8.0 or higher.")
        }
    }

    override fun onPictureInPictureModeChanged(
        isInPictureInPictureMode: Boolean,
        newConfig: Configuration
    ) {
        super.onPictureInPictureModeChanged(isInPictureInPictureMode, newConfig)
        isInPipState.value = isInPictureInPictureMode
    }

    override fun dispatchKeyEvent(event: KeyEvent): Boolean {
        if (event.action == KeyEvent.ACTION_DOWN) {
            val ctrl = event.isCtrlPressed
            val shift = event.isShiftPressed
            val alt = event.isAltPressed

            when {
                ctrl && shift && event.keyCode == KeyEvent.KEYCODE_P -> {
                    viewModel.createNewTab(isPrivate = true)
                    return true
                }
                ctrl && shift && event.keyCode == KeyEvent.KEYCODE_S -> {
                    viewModel.toggleSplitScreen()
                    return true
                }
                ctrl && event.keyCode == KeyEvent.KEYCODE_T -> {
                    viewModel.createNewTab()
                    return true
                }
                ctrl && event.keyCode == KeyEvent.KEYCODE_W -> {
                    viewModel.uiState.value.focusedTab?.let { viewModel.closeTab(it.id) }
                    return true
                }
                ctrl && event.keyCode == KeyEvent.KEYCODE_L -> {
                    addressFocusTrigger.intValue += 1
                    return true
                }
                ctrl && event.keyCode == KeyEvent.KEYCODE_R -> {
                    viewModel.uiState.value.focusedTab?.let { viewModel.reload(it.id) }
                    return true
                }
                ctrl && event.keyCode == KeyEvent.KEYCODE_F -> {
                    viewModel.toggleFindInPage()
                    return true
                }
                ctrl && event.keyCode == KeyEvent.KEYCODE_B -> {
                    viewModel.toggleSidebar()
                    return true
                }
                alt && event.keyCode == KeyEvent.KEYCODE_DPAD_LEFT -> {
                    viewModel.uiState.value.focusedTab?.let { viewModel.goBack(it.id) }
                    return true
                }
                alt && event.keyCode == KeyEvent.KEYCODE_DPAD_RIGHT -> {
                    viewModel.uiState.value.focusedTab?.let { viewModel.goForward(it.id) }
                    return true
                }
            }
        }
        return super.dispatchKeyEvent(event)
    }
}
