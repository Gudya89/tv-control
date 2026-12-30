package com.tvcontrol.app

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.tvcontrol.app.data.AppTab
import com.tvcontrol.app.ui.components.FloatingBottomBar
import com.tvcontrol.app.ui.screens.AppsScreen
import com.tvcontrol.app.ui.screens.HomeScreen
import com.tvcontrol.app.ui.screens.RemoteScreen
import com.tvcontrol.app.ui.screens.SettingsScreen
import com.tvcontrol.app.viewmodel.TvViewModel
import kotlinx.coroutines.delay

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            TvControlApp()
        }
    }
}

@Composable
private fun TvControlApp(vm: TvViewModel = viewModel()) {
    val state by vm.uiState.collectAsState()
    val theme = state.selectedTheme

    LaunchedEffect(state.statusMessage) {
        if (state.statusMessage != null) {
            delay(2500)
            vm.clearStatus()
        }
    }

    MaterialTheme(
        colorScheme = darkColorScheme(
            primary = theme.accent,
            onPrimary = theme.accentText,
            background = theme.backgroundEnd,
            surface = theme.cardColor
        )
    ) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(
                    Brush.verticalGradient(
                        listOf(theme.backgroundStart, theme.backgroundMid, theme.backgroundEnd)
                    )
                )
        ) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .statusBarsPadding()
            ) {
                when (state.selectedTab) {
                    AppTab.HOME -> HomeScreen(
                        state = state,
                        dockPresets = vm.quickDockPresets,
                        onSelectTheme = vm::selectTheme,
                        onLaunchApp = vm::launchApp,
                        onOpenSettings = { vm.selectTab(AppTab.SETTINGS) }
                    )
                    AppTab.APPS -> AppsScreen(
                        state = state,
                        onRefresh = vm::refreshApps,
                        onSearchChange = vm::updateAppSearch,
                        onFilterChange = vm::updateAppFilter,
                        onLaunch = { vm.launchApp(it.packageName, it.label) },
                        onForceStop = vm::forceStop,
                        onClearData = vm::clearAppData,
                        onToggleEnabled = vm::toggleAppEnabled,
                        onUninstall = vm::uninstallApp,
                        onToggleFavorite = vm::toggleFavorite
                    )
                    AppTab.REMOTE -> RemoteScreen(
                        state = state,
                        onSendKey = vm::sendKey,
                        onTextChange = vm::updateTextToSend,
                        onSendText = vm::sendText
                    )
                    AppTab.SETTINGS -> SettingsScreen(
                        state = state,
                        onHostChange = vm::updateHost,
                        onPortChange = vm::updatePort,
                        onConnect = vm::connect,
                        onDisconnect = vm::disconnect
                    )
                }
            }

            AnimatedVisibility(
                visible = state.statusMessage != null,
                enter = fadeIn(),
                exit = fadeOut(),
                modifier = Modifier
                    .align(Alignment.BottomCenter)
                    .padding(bottom = 104.dp, start = 24.dp, end = 24.dp)
            ) {
                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(20.dp))
                        .background(Color(0xEE1A1C22))
                        .padding(horizontal = 16.dp, vertical = 10.dp)
                ) {
                    Text(
                        text = state.statusMessage.orEmpty(),
                        color = Color.White,
                        fontSize = 13.sp,
                        fontWeight = FontWeight.Medium
                    )
                }
            }

            FloatingBottomBar(
                selectedTab = state.selectedTab,
                theme = theme,
                onSelect = vm::selectTab,
                modifier = Modifier.align(Alignment.BottomCenter)
            )
        }
    }
}
