package com.tvcontrol.app.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.GridView
import androidx.compose.material.icons.rounded.Home
import androidx.compose.material.icons.rounded.SettingsRemote
import androidx.compose.material.icons.rounded.Tune
import androidx.compose.material3.Icon
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.unit.dp
import com.tvcontrol.app.data.AppTab
import com.tvcontrol.app.data.ThemeStyle

@Composable
fun FloatingBottomBar(
    selectedTab: AppTab,
    theme: ThemeStyle,
    onSelect: (AppTab) -> Unit,
    modifier: Modifier = Modifier
) {
    Box(
        modifier = modifier
            .fillMaxWidth()
            .navigationBarsPadding()
            .padding(horizontal = 24.dp, vertical = 14.dp),
        contentAlignment = Alignment.Center
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .height(66.dp)
                .clip(RoundedCornerShape(34.dp))
                .background(Color(0xE622242A))
                .border(1.dp, theme.cardBorder, RoundedCornerShape(34.dp))
                .padding(horizontal = 12.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            NavItem(
                icon = Icons.Rounded.GridView,
                selected = selectedTab == AppTab.HOME,
                theme = theme,
                onClick = { onSelect(AppTab.HOME) }
            )
            NavItem(
                icon = Icons.Rounded.DeleteOutline,
                selected = selectedTab == AppTab.APPS,
                theme = theme,
                onClick = { onSelect(AppTab.APPS) }
            )
            NavItem(
                icon = Icons.Rounded.SettingsRemote,
                selected = selectedTab == AppTab.REMOTE,
                theme = theme,
                onClick = { onSelect(AppTab.REMOTE) }
            )
            NavItem(
                icon = Icons.Rounded.Tune,
                selected = selectedTab == AppTab.SETTINGS,
                theme = theme,
                onClick = { onSelect(AppTab.SETTINGS) }
            )
        }
    }
}

@Composable
private fun NavItem(
    icon: ImageVector,
    selected: Boolean,
    theme: ThemeStyle,
    onClick: () -> Unit
) {
    Box(
        modifier = Modifier
            .size(50.dp)
            .clip(CircleShape)
            .background(if (selected) theme.accent.copy(alpha = 0.22f) else Color.Transparent)
            .clickable(onClick = onClick),
        contentAlignment = Alignment.Center
    ) {
        Icon(
            imageVector = icon,
            contentDescription = null,
            tint = if (selected) theme.accent else Color(0xFFA0A5B1),
            modifier = Modifier.size(26.dp)
        )
    }
}
