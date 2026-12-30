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
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Block
import androidx.compose.material.icons.rounded.CheckCircleOutline
import androidx.compose.material.icons.rounded.CleaningServices
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.Star
import androidx.compose.material.icons.rounded.StarBorder
import androidx.compose.material.icons.rounded.Stop
import androidx.compose.material3.CircularProgressIndicator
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
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.tvcontrol.app.data.AppFilter
import com.tvcontrol.app.data.ConnectionState
import com.tvcontrol.app.data.TvAppInfo
import com.tvcontrol.app.viewmodel.MainUiState

@Composable
fun AppsScreen(
    state: MainUiState,
    onRefresh: () -> Unit,
    onSearchChange: (String) -> Unit,
    onFilterChange: (AppFilter) -> Unit,
    onLaunch: (TvAppInfo) -> Unit,
    onForceStop: (TvAppInfo) -> Unit,
    onClearData: (TvAppInfo) -> Unit,
    onToggleEnabled: (TvAppInfo) -> Unit,
    onUninstall: (TvAppInfo) -> Unit,
    onToggleFavorite: (String) -> Unit
) {
    val theme = state.selectedTheme
    val connected = state.connectionState is ConnectionState.Connected

    val filtered = state.apps.filter { app ->
        val matchesFilter = when (state.appFilter) {
            AppFilter.USER -> !app.isSystem
            AppFilter.SYSTEM -> app.isSystem
            AppFilter.DISABLED -> app.isDisabled
            AppFilter.ALL -> true
        }
        val q = state.appSearch.trim().lowercase()
        val matchesQuery = q.isEmpty() ||
            app.label.lowercase().contains(q) ||
            app.packageName.lowercase().contains(q)
        matchesFilter && matchesQuery
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = 18.dp, vertical = 14.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = "Приложения ТВ",
                color = Color.White,
                fontSize = 24.sp,
                fontWeight = FontWeight.Bold
            )
            IconButton(onClick = onRefresh, enabled = connected && !state.isLoadingApps) {
                Icon(
                    imageVector = Icons.Rounded.Refresh,
                    contentDescription = "Обновить",
                    tint = if (connected) theme.accent else Color(0x66FFFFFF)
                )
            }
        }

        Spacer(Modifier.height(10.dp))

        OutlinedTextField(
            value = state.appSearch,
            onValueChange = onSearchChange,
            modifier = Modifier.fillMaxWidth(),
            placeholder = { Text("Поиск по имени или пакету...", color = Color(0x80FFFFFF)) },
            leadingIcon = { Icon(Icons.Rounded.Search, null, tint = Color(0x99FFFFFF)) },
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

        Spacer(Modifier.height(10.dp))

        LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            val chips = listOf(
                AppFilter.USER to "Мои",
                AppFilter.SYSTEM to "Системные",
                AppFilter.DISABLED to "Отключённые",
                AppFilter.ALL to "Все"
            )
            items(chips) { (filter, label) ->
                val selected = state.appFilter == filter
                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(18.dp))
                        .background(if (selected) theme.accent else theme.cardColor)
                        .border(1.dp, if (selected) theme.accent else theme.cardBorder, RoundedCornerShape(18.dp))
                        .clickable { onFilterChange(filter) }
                        .padding(horizontal = 14.dp, vertical = 8.dp)
                ) {
                    Text(
                        text = label,
                        color = if (selected) theme.accentText else Color.White,
                        fontSize = 13.sp,
                        fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium
                    )
                }
            }
        }

        Spacer(Modifier.height(12.dp))

        when {
            !connected -> {
                Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                    Text(
                        text = "Подключитесь к ТВ во вкладке настроек,\nчтобы увидеть и управлять приложениями.",
                        color = Color(0x99FFFFFF),
                        fontSize = 14.sp
                    )
                }
            }
            state.isLoadingApps -> {
                Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                    CircularProgressIndicator(color = theme.accent)
                }
            }
            filtered.isEmpty() -> {
                Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                    Text(
                        text = "Ничего не найдено",
                        color = Color(0x99FFFFFF),
                        fontSize = 14.sp
                    )
                }
            }
            else -> {
                LazyColumn(
                    verticalArrangement = Arrangement.spacedBy(10.dp),
                    contentPadding = PaddingValues(bottom = 110.dp)
                ) {
                    items(filtered, key = { it.packageName }) { app ->
                        val isFav = app.packageName in state.favoritePackages
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(18.dp))
                                .background(theme.cardColor)
                                .border(1.dp, theme.cardBorder, RoundedCornerShape(18.dp))
                                .padding(14.dp)
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = app.label,
                                        color = if (app.isDisabled) Color(0x88FFFFFF) else Color.White,
                                        fontSize = 15.sp,
                                        fontWeight = FontWeight.SemiBold,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                    Text(
                                        text = app.packageName,
                                        color = Color(0x88FFFFFF),
                                        fontSize = 11.sp,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                }
                                IconButton(onClick = { onToggleFavorite(app.packageName) }) {
                                    Icon(
                                        imageVector = if (isFav) Icons.Rounded.Star else Icons.Rounded.StarBorder,
                                        contentDescription = "Избранное",
                                        tint = if (isFav) theme.accent else Color(0x80FFFFFF)
                                    )
                                }
                            }
                            Spacer(Modifier.height(6.dp))
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                SmallAction(Icons.Rounded.PlayArrow, "Пуск", theme.accent) { onLaunch(app) }
                                SmallAction(Icons.Rounded.Stop, "Стоп", Color(0xFFE0E0E0)) { onForceStop(app) }
                                SmallAction(Icons.Rounded.CleaningServices, "Очист.", Color(0xFFE0E0E0)) { onClearData(app) }
                                SmallAction(
                                    if (app.isDisabled) Icons.Rounded.CheckCircleOutline else Icons.Rounded.Block,
                                    if (app.isDisabled) "Вкл." else "Выкл.",
                                    if (app.isDisabled) Color(0xFF2EC4B6) else Color(0xFFFFB703)
                                ) { onToggleEnabled(app) }
                                SmallAction(Icons.Rounded.DeleteOutline, "Удал.", Color(0xFFFF5964)) { onUninstall(app) }
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun SmallAction(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    label: String,
    tint: Color,
    onClick: () -> Unit
) {
    Column(
        modifier = Modifier
            .clip(RoundedCornerShape(10.dp))
            .clickable(onClick = onClick)
            .padding(horizontal = 8.dp, vertical = 4.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Icon(imageVector = icon, contentDescription = label, tint = tint, modifier = Modifier.size(20.dp))
        Spacer(Modifier.height(2.dp))
        Text(text = label, color = tint, fontSize = 10.sp)
    }
}
