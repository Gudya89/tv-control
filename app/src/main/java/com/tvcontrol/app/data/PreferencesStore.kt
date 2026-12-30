package com.tvcontrol.app.data

import android.content.Context

class PreferencesStore(context: Context) {
    private val prefs = context.getSharedPreferences("tv_control_prefs", Context.MODE_PRIVATE)

    var lastHost: String
        get() = prefs.getString(KEY_HOST, "") ?: ""
        set(value) = prefs.edit().putString(KEY_HOST, value.trim()).apply()

    var lastPort: Int
        get() = prefs.getInt(KEY_PORT, 5555)
        set(value) = prefs.edit().putInt(KEY_PORT, value).apply()

    var selectedThemeId: String
        get() = prefs.getString(KEY_THEME, "aurora") ?: "aurora"
        set(value) = prefs.edit().putString(KEY_THEME, value).apply()

    var favoritePackages: Set<String>
        get() = prefs.getStringSet(KEY_FAVORITES, DEFAULT_FAVORITES)?.toSet() ?: DEFAULT_FAVORITES
        set(value) = prefs.edit().putStringSet(KEY_FAVORITES, value).apply()

    companion object {
        private const val KEY_HOST = "last_host"
        private const val KEY_PORT = "last_port"
        private const val KEY_THEME = "selected_theme"
        private const val KEY_FAVORITES = "favorite_packages"

        val DEFAULT_FAVORITES = setOf(
            "com.google.android.youtube.tv",
            "com.netflix.ninja",
            "com.amazon.amazonvideo.livingroom",
            "ru.kinopoisk.tv"
        )
    }
}
