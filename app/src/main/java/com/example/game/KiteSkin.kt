package com.example.game

import androidx.annotation.StringRes
import androidx.compose.ui.graphics.Color
import com.example.R

data class KiteSkin(
    val id: String,
    @StringRes val nameRes: Int,
    @StringRes val descRes: Int,
    val primaryColor: Color,
    val secondaryColor: Color,
    val accentColor: Color,
    val ribbonColor: Color,
    val stickColor: Color,
    val emblemColor: Color,
    val unlockBestScore: Int,
)

object KiteSkins {
    val Kesari = KiteSkin(
        id = "kesari",
        nameRes = R.string.kite_kesari,
        descRes = R.string.kite_kesari_desc,
        primaryColor = Color(0xFFFF6B1A),
        secondaryColor = Color(0xFFFFC300),
        accentColor = Color(0xFFE63946),
        ribbonColor = Color(0xFF00D2BE),
        stickColor = Color(0xFF6B3E26),
        emblemColor = Color(0xFFFFF4E0),
        unlockBestScore = 0,
    )

    val Mayur = KiteSkin(
        id = "mayur",
        nameRes = R.string.kite_mayur,
        descRes = R.string.kite_mayur_desc,
        primaryColor = Color(0xFF009688),
        secondaryColor = Color(0xFF00E5FF),
        accentColor = Color(0xFF1565C0),
        ribbonColor = Color(0xFFFFD166),
        stickColor = Color(0xFF3E2723),
        emblemColor = Color(0xFFFFE082),
        unlockBestScore = 150,
    )

    val Gulabi = KiteSkin(
        id = "gulabi",
        nameRes = R.string.kite_gulabi,
        descRes = R.string.kite_gulabi_desc,
        primaryColor = Color(0xFFE91E63),
        secondaryColor = Color(0xFFFF80AB),
        accentColor = Color(0xFF6A1B9A),
        ribbonColor = Color(0xFFFFC107),
        stickColor = Color(0xFF4A148C),
        emblemColor = Color(0xFFFFF8E1),
        unlockBestScore = 400,
    )

    val Nakshatra = KiteSkin(
        id = "nakshatra",
        nameRes = R.string.kite_nakshatra,
        descRes = R.string.kite_nakshatra_desc,
        primaryColor = Color(0xFF1A237E),
        secondaryColor = Color(0xFF536DFE),
        accentColor = Color(0xFF00E5FF),
        ribbonColor = Color(0xFFE0F7FA),
        stickColor = Color(0xFFB0BEC5),
        emblemColor = Color(0xFFFFD54F),
        unlockBestScore = 750,
    )

    val all: List<KiteSkin> = listOf(Kesari, Mayur, Gulabi, Nakshatra)

    fun byId(id: String): KiteSkin = all.firstOrNull { it.id == id } ?: Kesari
}
