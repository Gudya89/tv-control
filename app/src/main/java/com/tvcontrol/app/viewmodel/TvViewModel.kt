package com.tvcontrol.app.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.tvcontrol.app.adb.TvAdbManager
import com.tvcontrol.app.data.AppFilter
import com.tvcontrol.app.data.AppTab
import com.tvcontrol.app.data.ConnectionState
import com.tvcontrol.app.data.DefaultDockApp
import com.tvcontrol.app.data.PreferencesStore
import com.tvcontrol.app.data.ThemeStyle
import com.tvcontrol.app.data.TvAppInfo
import com.tvcontrol.app.ui.theme.AppThemes
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class MainUiState(
    val selectedTab: AppTab = AppTab.HOME,
    val selectedTheme: ThemeStyle = AppThemes.all.first(),
    val hostInput: String = "",
    val portInput: String = "5555",
    val connectionState: ConnectionState = ConnectionState.Disconnected,
    val apps: List<TvAppInfo> = emptyList(),
    val isLoadingApps: Boolean = false,
    val appFilter: AppFilter = AppFilter.USER,
    val appSearch: String = "",
    val favoritePackages: Set<String> = PreferencesStore.DEFAULT_FAVORITES,
    val textToSend: String = "",
    val statusMessage: String? = null
)

class TvViewModel(application: Application) : AndroidViewModel(application) {
    private val prefs = PreferencesStore(application)
    private val adb = TvAdbManager(application)

    private val _uiState = MutableStateFlow(
        MainUiState(
            selectedTheme = AppThemes.byId(prefs.selectedThemeId),
            hostInput = prefs.lastHost,
            portInput = prefs.lastPort.toString(),
            favoritePackages = prefs.favoritePackages
        )
    )
    val uiState: StateFlow<MainUiState> = _uiState.asStateFlow()

    val quickDockPresets = listOf(
        DefaultDockApp("YouTube", "com.google.android.youtube.tv", 0xFFE53935),
        DefaultDockApp("Netflix", "com.netflix.ninja", 0xFFB71C1C),
        DefaultDockApp("Prime", "com.amazon.amazonvideo.livingroom", 0xFF1E88E5),
        DefaultDockApp("Кинопоиск", "ru.kinopoisk.tv", 0xFFFF6D00),
        DefaultDockApp("SmartTube", "com.liskovsoft.smarttubetv.beta", 0xFFD81B60),
        DefaultDockApp("VLC", "org.videolan.vlc", 0xFFFB8C00)
    )

    fun selectTab(tab: AppTab) {
        _uiState.update { it.copy(selectedTab = tab) }
        if (tab == AppTab.APPS && _uiState.value.apps.isEmpty() && _uiState.value.connectionState is ConnectionState.Connected) {
            refreshApps()
        }
    }

    fun selectTheme(theme: ThemeStyle) {
        prefs.selectedThemeId = theme.id
        _uiState.update { it.copy(selectedTheme = theme, statusMessage = "Тема «${theme.title}» применена") }
    }

    fun updateHost(value: String) {
        _uiState.update { it.copy(hostInput = value) }
    }

    fun updatePort(value: String) {
        _uiState.update { it.copy(portInput = value.filter { ch -> ch.isDigit() }) }
    }

    fun updateAppFilter(filter: AppFilter) {
        _uiState.update { it.copy(appFilter = filter) }
    }

    fun updateAppSearch(query: String) {
        _uiState.update { it.copy(appSearch = query) }
    }

    fun updateTextToSend(value: String) {
        _uiState.update { it.copy(textToSend = value) }
    }

    fun clearStatus() {
        _uiState.update { it.copy(statusMessage = null) }
    }

    fun toggleFavorite(packageName: String) {
        val current = _uiState.value.favoritePackages.toMutableSet()
        if (!current.add(packageName)) {
            current.remove(packageName)
        }
        prefs.favoritePackages = current
        _uiState.update { it.copy(favoritePackages = current) }
    }

    fun connect() {
        val host = _uiState.value.hostInput.trim()
        val port = _uiState.value.portInput.toIntOrNull() ?: 5555
        if (host.isEmpty()) {
            _uiState.update { it.copy(connectionState = ConnectionState.Error("Введите IP-адрес телевизора")) }
            return
        }

        prefs.lastHost = host
        prefs.lastPort = port
        _uiState.update { it.copy(connectionState = ConnectionState.Connecting, statusMessage = null) }

        viewModelScope.launch {
            adb.connect(host, port)
                .onSuccess { model ->
                    _uiState.update {
                        it.copy(
                            connectionState = ConnectionState.Connected(host, port, model),
                            statusMessage = "Подключено: $model"
                        )
                    }
                    refreshApps()
                }
                .onFailure { err ->
                    _uiState.update {
                        it.copy(
                            connectionState = ConnectionState.Error(
                                err.message ?: "Не удалось подключиться. Проверьте IP и «Отладка по сети» на ТВ."
                            )
                        )
                    }
                }
        }
    }

    fun disconnect() {
        viewModelScope.launch {
            adb.disconnect()
            _uiState.update {
                it.copy(
                    connectionState = ConnectionState.Disconnected,
                    statusMessage = "Отключено от ТВ"
                )
            }
        }
    }

    fun sendKey(keyCode: Int) {
        if (!adb.isConnected) {
            _uiState.update { it.copy(statusMessage = "Сначала подключитесь к ТВ в настройках") }
            return
        }
        viewModelScope.launch {
            adb.sendKeyEvent(keyCode)
                .onFailure { err ->
                    _uiState.update { it.copy(statusMessage = "Ошибка команды: ${err.message}") }
                }
        }
    }

    fun sendText() {
        val text = _uiState.value.textToSend
        if (text.isBlank()) return
        if (!adb.isConnected) {
            _uiState.update { it.copy(statusMessage = "Сначала подключитесь к ТВ") }
            return
        }
        viewModelScope.launch {
            adb.sendText(text)
                .onSuccess {
                    _uiState.update { it.copy(textToSend = "", statusMessage = "Текст отправлен на ТВ") }
                }
                .onFailure { err ->
                    _uiState.update { it.copy(statusMessage = "Ошибка ввода: ${err.message}") }
                }
        }
    }

    fun launchApp(packageName: String, label: String = packageName) {
        if (!adb.isConnected) {
            _uiState.update { it.copy(statusMessage = "Сначала подключитесь к ТВ") }
            return
        }
        viewModelScope.launch {
            adb.launchApp(packageName)
                .onSuccess {
                    _uiState.update { it.copy(statusMessage = "Запущено: $label") }
                }
                .onFailure { err ->
                    _uiState.update { it.copy(statusMessage = "Не удалось запустить: ${err.message}") }
                }
        }
    }

    fun refreshApps() {
        if (!adb.isConnected) return
        _uiState.update { it.copy(isLoadingApps = true) }
        viewModelScope.launch {
            adb.listApps()
                .onSuccess { list ->
                    _uiState.update { it.copy(apps = list, isLoadingApps = false) }
                }
                .onFailure { err ->
                    _uiState.update {
                        it.copy(
                            isLoadingApps = false,
                            statusMessage = "Ошибка списка приложений: ${err.message}"
                        )
                    }
                }
        }
    }

    fun forceStop(app: TvAppInfo) {
        viewModelScope.launch {
            adb.forceStop(app.packageName)
                .onSuccess { _uiState.update { it.copy(statusMessage = "Остановлено: ${app.label}") } }
                .onFailure { e -> _uiState.update { it.copy(statusMessage = "Ошибка: ${e.message}") } }
        }
    }

    fun clearAppData(app: TvAppInfo) {
        viewModelScope.launch {
            adb.clearData(app.packageName)
                .onSuccess { _uiState.update { it.copy(statusMessage = "Данные очищены: ${app.label}") } }
                .onFailure { e -> _uiState.update { it.copy(statusMessage = "Ошибка: ${e.message}") } }
        }
    }

    fun toggleAppEnabled(app: TvAppInfo) {
        viewModelScope.launch {
            val enable = app.isDisabled
            adb.setAppEnabled(app.packageName, enable)
                .onSuccess {
                    _uiState.update {
                        it.copy(statusMessage = if (enable) "Включено: ${app.label}" else "Отключено: ${app.label}")
                    }
                    refreshApps()
                }
                .onFailure { e ->
                    _uiState.update { it.copy(statusMessage = "Ошибка: ${e.message}") }
                }
        }
    }

    fun uninstallApp(app: TvAppInfo) {
        viewModelScope.launch {
            adb.uninstallApp(app.packageName)
                .onSuccess {
                    _uiState.update { it.copy(statusMessage = "Удалено: ${app.label}") }
                    refreshApps()
                }
                .onFailure { e ->
                    _uiState.update { it.copy(statusMessage = "Ошибка удаления: ${e.message}") }
                }
        }
    }

    override fun onCleared() {
        super.onCleared()
        viewModelScope.launch { adb.disconnect() }
    }
}
