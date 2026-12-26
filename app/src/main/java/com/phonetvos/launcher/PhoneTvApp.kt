package com.phonetvos.launcher

import android.app.Application
import com.phonetvos.launcher.core.apps.AppRepository
import com.phonetvos.launcher.core.display.ExternalDisplayManager
import com.phonetvos.launcher.core.media.MediaRepository
import com.phonetvos.launcher.core.media.PlaybackEngine
import com.phonetvos.launcher.core.remote.RemoteCommandBus
import com.phonetvos.launcher.core.remote.SystemVolumeController
import com.phonetvos.launcher.core.settings.TvPreferences

/**
 * Application-scoped dependency container shared between the phone controller activity
 * and the external HDMI [com.phonetvos.launcher.core.display.TvPresentation].
 */
class PhoneTvApp : Application() {

    lateinit var displayManager: ExternalDisplayManager
        private set
    lateinit var appRepository: AppRepository
        private set
    lateinit var mediaRepository: MediaRepository
        private set
    lateinit var playbackEngine: PlaybackEngine
        private set
    lateinit var preferences: TvPreferences
        private set
    lateinit var remoteCommandBus: RemoteCommandBus
        private set
    lateinit var volumeController: SystemVolumeController
        private set

    override fun onCreate() {
        super.onCreate()
        displayManager = ExternalDisplayManager(this)
        appRepository = AppRepository(this)
        mediaRepository = MediaRepository(this)
        playbackEngine = PlaybackEngine(this)
        preferences = TvPreferences(this)
        remoteCommandBus = RemoteCommandBus()
        volumeController = SystemVolumeController(this)
    }

    override fun onTerminate() {
        playbackEngine.release()
        displayManager.stopListening()
        super.onTerminate()
    }
}
