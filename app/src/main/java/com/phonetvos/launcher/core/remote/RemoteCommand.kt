package com.phonetvos.launcher.core.remote

/**
 * Commands dispatched from the phone virtual remote, touchpad, Bluetooth remote, or USB keyboard
 * into the active TV UI.
 */
sealed interface RemoteCommand {
    data object Up : RemoteCommand
    data object Down : RemoteCommand
    data object Left : RemoteCommand
    data object Right : RemoteCommand
    data object Center : RemoteCommand
    data object Back : RemoteCommand
    data object Home : RemoteCommand
    data object Search : RemoteCommand
    data object Menu : RemoteCommand
    data object PlayPause : RemoteCommand
    data object Next : RemoteCommand
    data object Previous : RemoteCommand
    data object Rewind : RemoteCommand
    data object FastForward : RemoteCommand
}
