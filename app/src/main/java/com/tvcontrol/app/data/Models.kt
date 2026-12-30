package com.tvcontrol.app.data

import androidx.compose.ui.graphics.Color

enum class AppTab {
    HOME,
    APPS,
    REMOTE,
    SETTINGS
}

enum class AppFilter {
    USER,
    SYSTEM,
    DISABLED,
    ALL
}

data class TvAppInfo(
    val packageName: String,
    val label: String,
    val isSystem: Boolean,
    val isDisabled: Boolean
)

data class ThemeStyle(
    val id: String,
    val title: String,
    val description: String,
    val backgroundStart: Color,
    val backgroundMid: Color,
    val backgroundEnd: Color,
    val accent: Color,
    val accentText: Color,
    val cardColor: Color,
    val cardBorder: Color
)

sealed interface ConnectionState {
    data object Disconnected : ConnectionState
    data object Connecting : ConnectionState
    data class Connected(val host: String, val port: Int, val deviceModel: String) : ConnectionState
    data class Error(val message: String) : ConnectionState
}

data class DefaultDockApp(
    val label: String,
    val packageName: String,
    val colorHex: Long
)
