package com.phonetvos.launcher.core.display

import android.app.Presentation
import android.content.Context
import android.os.Bundle
import android.view.Display
import android.view.WindowManager
import androidx.compose.ui.platform.ComposeView
import androidx.lifecycle.setViewTreeLifecycleOwner
import androidx.lifecycle.setViewTreeViewModelStoreOwner
import androidx.savedstate.setViewTreeSavedStateRegistryOwner
import com.phonetvos.launcher.PhoneTvApp
import com.phonetvos.launcher.ui.theme.PhoneTvTheme
import com.phonetvos.launcher.ui.tv.TvController
import com.phonetvos.launcher.ui.tv.TvRootScreen

/**
 * Renders the full-screen 10-foot Smart TV launcher directly on an external HDMI / USB-C display
 * using Android's [Presentation] API while leaving the phone free to act as a virtual remote.
 */
class TvPresentation(
    outerContext: Context,
    display: Display,
    private val app: PhoneTvApp,
    private val controller: TvController,
    private val onRequestMediaPermission: () -> Unit,
    private val onPickCustomWallpaper: () -> Unit
) : Presentation(outerContext, display) {

    private val lifecycleOwner = PresentationLifecycleOwner()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        lifecycleOwner.onCreate(savedInstanceState)

        window?.apply {
            addFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON)
            addFlags(WindowManager.LayoutParams.FLAG_FULLSCREEN)
        }

        val composeView = ComposeView(context).apply {
            setViewTreeLifecycleOwner(lifecycleOwner)
            setViewTreeViewModelStoreOwner(lifecycleOwner)
            setViewTreeSavedStateRegistryOwner(lifecycleOwner)
            setContent {
                PhoneTvTheme {
                    TvRootScreen(
                        controller = controller,
                        playbackEngine = app.playbackEngine,
                        remoteCommandBus = app.remoteCommandBus,
                        onRequestMediaPermission = onRequestMediaPermission,
                        onPickCustomWallpaper = onPickCustomWallpaper,
                        onExitPreview = null
                    )
                }
            }
        }

        // Also attach owners to decorView so AndroidX dialog/popup lookups inside Presentation succeed.
        window?.decorView?.let { decor ->
            decor.setViewTreeLifecycleOwner(lifecycleOwner)
            decor.setViewTreeViewModelStoreOwner(lifecycleOwner)
            decor.setViewTreeSavedStateRegistryOwner(lifecycleOwner)
        }

        setContentView(composeView)
    }

    override fun onStart() {
        super.onStart()
        lifecycleOwner.onStart()
    }

    override fun onStop() {
        lifecycleOwner.onStop()
        super.onStop()
    }

    override fun dismiss() {
        lifecycleOwner.onDestroy()
        super.dismiss()
    }
}
