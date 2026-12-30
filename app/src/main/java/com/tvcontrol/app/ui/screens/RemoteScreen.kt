package com.tvcontrol.app.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.automirrored.rounded.Send
import androidx.compose.material.icons.automirrored.rounded.VolumeMute
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.Home
import androidx.compose.material.icons.rounded.KeyboardArrowDown
import androidx.compose.material.icons.rounded.KeyboardArrowLeft
import androidx.compose.material.icons.rounded.KeyboardArrowRight
import androidx.compose.material.icons.rounded.KeyboardArrowUp
import androidx.compose.material.icons.rounded.Menu
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.PowerSettingsNew
import androidx.compose.material.icons.rounded.Remove
import androidx.compose.material.icons.rounded.Settings
import androidx.compose.material.icons.rounded.SkipNext
import androidx.compose.material.icons.rounded.SkipPrevious
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.tvcontrol.app.adb.TvAdbManager
import com.tvcontrol.app.data.ThemeStyle
import com.tvcontrol.app.viewmodel.MainUiState

@Composable
fun RemoteScreen(
    state: MainUiState,
    onSendKey: (Int) -> Unit,
    onTextChange: (String) -> Unit,
    onSendText: () -> Unit
) {
    val theme = state.selectedTheme
    val haptic = LocalHapticFeedback.current

    fun press(keyCode: Int) {
        haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
        onSendKey(keyCode)
    }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(start = 20.dp, end = 20.dp, top = 16.dp, bottom = 115.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(20.dp)
    ) {
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "Пульт ДУ",
                    color = Color.White,
                    fontSize = 24.sp,
                    fontWeight = FontWeight.Bold
                )
                RoundRemoteButton(
                    icon = Icons.Rounded.PowerSettingsNew,
                    tint = Color(0xFFFF5964),
                    theme = theme,
                    size = 48.dp,
                    onClick = { press(TvAdbManager.KEY_POWER) }
                )
            }
        }

        item {
            Box(
                modifier = Modifier
                    .size(250.dp)
                    .clip(CircleShape)
                    .background(theme.cardColor)
                    .border(1.5.dp, theme.cardBorder, CircleShape),
                contentAlignment = Alignment.Center
            ) {
                IconButton(
                    onClick = { press(TvAdbManager.KEY_DPAD_UP) },
                    modifier = Modifier
                        .align(Alignment.TopCenter)
                        .padding(top = 12.dp)
                        .size(64.dp)
                ) {
                    Icon(Icons.Rounded.KeyboardArrowUp, "Вверх", tint = Color.White, modifier = Modifier.size(38.dp))
                }
                IconButton(
                    onClick = { press(TvAdbManager.KEY_DPAD_DOWN) },
                    modifier = Modifier
                        .align(Alignment.BottomCenter)
                        .padding(bottom = 12.dp)
                        .size(64.dp)
                ) {
                    Icon(Icons.Rounded.KeyboardArrowDown, "Вниз", tint = Color.White, modifier = Modifier.size(38.dp))
                }
                IconButton(
                    onClick = { press(TvAdbManager.KEY_DPAD_LEFT) },
                    modifier = Modifier
                        .align(Alignment.CenterStart)
                        .padding(start = 12.dp)
                        .size(64.dp)
                ) {
                    Icon(Icons.Rounded.KeyboardArrowLeft, "Влево", tint = Color.White, modifier = Modifier.size(38.dp))
                }
                IconButton(
                    onClick = { press(TvAdbManager.KEY_DPAD_RIGHT) },
                    modifier = Modifier
                        .align(Alignment.CenterEnd)
                        .padding(end = 12.dp)
                        .size(64.dp)
                ) {
                    Icon(Icons.Rounded.KeyboardArrowRight, "Вправо", tint = Color.White, modifier = Modifier.size(38.dp))
                }
                Box(
                    modifier = Modifier
                        .size(86.dp)
                        .clip(CircleShape)
                        .background(theme.accent)
                        .clickable { press(TvAdbManager.KEY_DPAD_CENTER) },
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = "OK",
                        color = theme.accentText,
                        fontSize = 20.sp,
                        fontWeight = FontWeight.ExtraBold
                    )
                }
            }
        }

        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceEvenly
            ) {
                RoundRemoteButton(Icons.AutoMirrored.Rounded.ArrowBack, Color.White, theme) {
                    press(TvAdbManager.KEY_BACK)
                }
                RoundRemoteButton(Icons.Rounded.Home, theme.accent, theme) {
                    press(TvAdbManager.KEY_HOME)
                }
                RoundRemoteButton(Icons.Rounded.Menu, Color.White, theme) {
                    press(TvAdbManager.KEY_MENU)
                }
                RoundRemoteButton(Icons.Rounded.Settings, Color.White, theme) {
                    press(TvAdbManager.KEY_SETTINGS)
                }
            }
        }

        item {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(22.dp))
                    .background(theme.cardColor)
                    .border(1.dp, theme.cardBorder, RoundedCornerShape(22.dp))
                    .padding(vertical = 12.dp, horizontal = 16.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                IconButton(onClick = { press(TvAdbManager.KEY_VOLUME_DOWN) }) {
                    Icon(Icons.Rounded.Remove, "Тише", tint = Color.White, modifier = Modifier.size(28.dp))
                }
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    IconButton(onClick = { press(TvAdbManager.KEY_MUTE) }) {
                        Icon(Icons.AutoMirrored.Rounded.VolumeMute, "Mute", tint = theme.accent, modifier = Modifier.size(26.dp))
                    }
                    Text("ЗВУК", color = Color(0x99FFFFFF), fontSize = 10.sp)
                }
                IconButton(onClick = { press(TvAdbManager.KEY_VOLUME_UP) }) {
                    Icon(Icons.Rounded.Add, "Громче", tint = Color.White, modifier = Modifier.size(28.dp))
                }
            }
        }

        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceEvenly
            ) {
                RoundRemoteButton(Icons.Rounded.SkipPrevious, Color.White, theme) {
                    press(TvAdbManager.KEY_PREVIOUS)
                }
                RoundRemoteButton(Icons.Rounded.PlayArrow, theme.accent, theme, size = 62.dp) {
                    press(TvAdbManager.KEY_PLAY_PAUSE)
                }
                RoundRemoteButton(Icons.Rounded.SkipNext, Color.White, theme) {
                    press(TvAdbManager.KEY_NEXT)
                }
            }
        }

        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                OutlinedTextField(
                    value = state.textToSend,
                    onValueChange = onTextChange,
                    modifier = Modifier.weight(1f),
                    placeholder = { Text("Ввести текст на ТВ...", color = Color(0x80FFFFFF)) },
                    singleLine = true,
                    shape = RoundedCornerShape(18.dp),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedTextColor = Color.White,
                        unfocusedTextColor = Color.White,
                        focusedBorderColor = theme.accent,
                        unfocusedBorderColor = theme.cardBorder,
                        focusedContainerColor = theme.cardColor,
                        unfocusedContainerColor = theme.cardColor
                    )
                )
                Box(
                    modifier = Modifier
                        .size(52.dp)
                        .clip(CircleShape)
                        .background(theme.accent)
                        .clickable(onClick = onSendText),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(Icons.AutoMirrored.Rounded.Send, "Отправить", tint = theme.accentText)
                }
            }
            Spacer(Modifier.height(4.dp))
        }
    }
}

@Composable
private fun RoundRemoteButton(
    icon: ImageVector,
    tint: Color,
    theme: ThemeStyle,
    size: Dp = 56.dp,
    onClick: () -> Unit
) {
    Box(
        modifier = Modifier
            .size(size)
            .clip(CircleShape)
            .background(theme.cardColor)
            .border(1.dp, theme.cardBorder, CircleShape)
            .clickable(onClick = onClick),
        contentAlignment = Alignment.Center
    ) {
        Icon(imageVector = icon, contentDescription = null, tint = tint, modifier = Modifier.size(26.dp))
    }
}
