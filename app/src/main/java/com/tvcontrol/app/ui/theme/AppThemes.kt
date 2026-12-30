package com.tvcontrol.app.ui.theme

import androidx.compose.ui.graphics.Color
import com.tvcontrol.app.data.ThemeStyle

object AppThemes {
    val all: List<ThemeStyle> = listOf(
        ThemeStyle(
            id = "aurora",
            title = "Северное сияние",
            description = "Бирюзово-фиолетовое сияние на тёмно-синем фоне.",
            backgroundStart = Color(0xFF0A2A43),
            backgroundMid = Color(0xFF0B1936),
            backgroundEnd = Color(0xFF070B14),
            accent = Color(0xFFFFB703),
            accentText = Color(0xFF14110A),
            cardColor = Color(0xCC161B26),
            cardBorder = Color(0x3348CAE4)
        ),
        ThemeStyle(
            id = "midnight",
            title = "Полночь",
            description = "Глубокий багровый акцент в стиле кинотеатра.",
            backgroundStart = Color(0xFF4B0912),
            backgroundMid = Color(0xFF1C090D),
            backgroundEnd = Color(0xFF090708),
            accent = Color(0xFFFF5964),
            accentText = Color(0xFFFFFFFF),
            cardColor = Color(0xCC1C1417),
            cardBorder = Color(0x33FF5964)
        ),
        ThemeStyle(
            id = "default",
            title = "По умолчанию",
            description = "Чистый тёмный минимализм с тёплым акцентом.",
            backgroundStart = Color(0xFF1E2028),
            backgroundMid = Color(0xFF111216),
            backgroundEnd = Color(0xFF08080A),
            accent = Color(0xFFFFA726),
            accentText = Color(0xFF161108),
            cardColor = Color(0xCC1A1B20),
            cardBorder = Color(0x26FFFFFF)
        ),
        ThemeStyle(
            id = "emerald",
            title = "Изумруд",
            description = "Спокойный зелёно-графитовый градиент.",
            backgroundStart = Color(0xFF0B3B2E),
            backgroundMid = Color(0xFF0A1F1A),
            backgroundEnd = Color(0xFF060B0A),
            accent = Color(0xFF2EC4B6),
            accentText = Color(0xFF041A18),
            cardColor = Color(0xCC121E1B),
            cardBorder = Color(0x332EC4B6)
        ),
        ThemeStyle(
            id = "ocean",
            title = "Океан",
            description = "Холодный синий горизонт и мягкий контраст.",
            backgroundStart = Color(0xFF0E3E75),
            backgroundMid = Color(0xFF0B1F3A),
            backgroundEnd = Color(0xFF070B12),
            accent = Color(0xFF56CCF2),
            accentText = Color(0xFF061621),
            cardColor = Color(0xCC121C2B),
            cardBorder = Color(0x3356CCF2)
        ),
        ThemeStyle(
            id = "frosted",
            title = "Матовое стекло",
            description = "Лаконичные полупрозрачные панели и неон.",
            backgroundStart = Color(0xFF2D1E4F),
            backgroundMid = Color(0xFF171429),
            backgroundEnd = Color(0xFF0A0912),
            accent = Color(0xFFB388FF),
            accentText = Color(0xFF150E24),
            cardColor = Color(0xBB231F33),
            cardBorder = Color(0x38B388FF)
        )
    )

    fun byId(id: String): ThemeStyle = all.firstOrNull { it.id == id } ?: all.first()
}
