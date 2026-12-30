package com.tvcontrol.app.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.tvcontrol.app.data.ConnectionState
import com.tvcontrol.app.viewmodel.MainUiState

@Composable
fun SettingsScreen(
    state: MainUiState,
    onHostChange: (String) -> Unit,
    onPortChange: (String) -> Unit,
    onConnect: () -> Unit,
    onDisconnect: () -> Unit
) {
    val theme = state.selectedTheme
    val connected = state.connectionState is ConnectionState.Connected
    val connecting = state.connectionState is ConnectionState.Connecting

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(start = 18.dp, end = 18.dp, top = 16.dp, bottom = 115.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        item {
            Text(
                text = "Подключение к ТВ",
                color = Color.White,
                fontSize = 24.sp,
                fontWeight = FontWeight.Bold
            )
        }

        item {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(22.dp))
                    .background(theme.cardColor)
                    .border(1.dp, theme.cardBorder, RoundedCornerShape(22.dp))
                    .padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    OutlinedTextField(
                        value = state.hostInput,
                        onValueChange = onHostChange,
                        modifier = Modifier.weight(2f),
                        label = { Text("IP-адрес ТВ", color = Color(0x99FFFFFF)) },
                        placeholder = { Text("192.168.1.50", color = Color(0x66FFFFFF)) },
                        singleLine = true,
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Uri),
                        shape = RoundedCornerShape(16.dp),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedTextColor = Color.White,
                            unfocusedTextColor = Color.White,
                            focusedBorderColor = theme.accent,
                            unfocusedBorderColor = theme.cardBorder
                        )
                    )
                    OutlinedTextField(
                        value = state.portInput,
                        onValueChange = onPortChange,
                        modifier = Modifier.weight(1f),
                        label = { Text("Порт", color = Color(0x99FFFFFF)) },
                        placeholder = { Text("5555", color = Color(0x66FFFFFF)) },
                        singleLine = true,
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        shape = RoundedCornerShape(16.dp),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedTextColor = Color.White,
                            unfocusedTextColor = Color.White,
                            focusedBorderColor = theme.accent,
                            unfocusedBorderColor = theme.cardBorder
                        )
                    )
                }

                when (val c = state.connectionState) {
                    is ConnectionState.Connected -> Text(
                        text = "Подключено: ${c.deviceModel} (${c.host}:${c.port})",
                        color = Color(0xFF2EC4B6),
                        fontSize = 13.sp,
                        fontWeight = FontWeight.Medium
                    )
                    is ConnectionState.Error -> Text(
                        text = c.message,
                        color = Color(0xFFFF5964),
                        fontSize = 13.sp
                    )
                    is ConnectionState.Connecting -> Text(
                        text = "Подключаемся... Если на ТВ появилось окно — нажмите «Всегда разрешать».",
                        color = theme.accent,
                        fontSize = 13.sp
                    )
                    ConnectionState.Disconnected -> Text(
                        text = "Телефон и ТВ должны быть в одной Wi-Fi сети.",
                        color = Color(0x99FFFFFF),
                        fontSize = 13.sp
                    )
                }

                Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    Button(
                        onClick = onConnect,
                        enabled = !connecting,
                        modifier = Modifier
                            .weight(1f)
                            .height(50.dp),
                        shape = RoundedCornerShape(25.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = theme.accent,
                            contentColor = theme.accentText
                        )
                    ) {
                        if (connecting) {
                            CircularProgressIndicator(
                                color = theme.accentText,
                                modifier = Modifier.width(20.dp).height(20.dp),
                                strokeWidth = 2.dp
                            )
                        } else {
                            Text(
                                text = if (connected) "Переподключить" else "Подключить",
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }
                    if (connected) {
                        OutlinedButton(
                            onClick = onDisconnect,
                            modifier = Modifier.height(50.dp),
                            shape = RoundedCornerShape(25.dp)
                        ) {
                            Text("Отключить", color = Color.White)
                        }
                    }
                }
            }
        }

        item {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(22.dp))
                    .background(theme.cardColor)
                    .border(1.dp, theme.cardBorder, RoundedCornerShape(22.dp))
                    .padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Text(
                    text = "Как включить ADB на Android TV",
                    color = Color.White,
                    fontSize = 16.sp,
                    fontWeight = FontWeight.SemiBold
                )
                StepLine("1.", "Откройте Настройки → Система → О системе (Об устройстве).")
                StepLine("2.", "Нажмите 7 раз на «Сборка» — включится меню разработчика.")
                StepLine("3.", "В «Для разработчиков» включите «Отладка по USB» и «Отладка по сети / Wi-Fi».")
                StepLine("4.", "Посмотрите IP-адрес ТВ в разделе Сеть и введите его выше (порт 5555).")
                StepLine("5.", "При первом подключении подтвердите запрос на экране ТВ.")
            }
        }
    }
}

@Composable
private fun StepLine(num: String, text: String) {
    Row {
        Text(text = num, color = Color(0xFFFFB703), fontWeight = FontWeight.Bold, fontSize = 13.sp)
        Spacer(Modifier.width(8.dp))
        Text(text = text, color = Color(0xCCFFFFFF), fontSize = 13.sp)
    }
}
