package com.phonetvos.launcher.core.remote

import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.asSharedFlow

/**
 * In-process command bus connecting the phone virtual remote UI to the active TV Presentation
 * (or phone landscape TV preview).
 */
class RemoteCommandBus {
    private val _commands = MutableSharedFlow<RemoteCommand>(extraBufferCapacity = 32)
    val commands: SharedFlow<RemoteCommand> = _commands.asSharedFlow()

    fun send(command: RemoteCommand) {
        _commands.tryEmit(command)
    }
}
