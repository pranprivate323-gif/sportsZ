package com.example.sports.model

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.*
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector

enum class SportsPage(val title: String, val subtitle: String, val icon: ImageVector) {
    Home("Home", "Command Center", Icons.Rounded.Home),
    Events("Events", "Live & Upcoming", Icons.Rounded.Event),
    Settings("Settings", "Customize Vibe", Icons.Rounded.Settings),
    About("About", "Sports Engine", Icons.Rounded.Info)
}

enum class SportCategory(val label: String, val icon: ImageVector) {
    All("All", Icons.Rounded.EmojiEvents),
    Athletics("Athletics", Icons.Rounded.DirectionsRun),
    Football("Football", Icons.Rounded.SportsSoccer),
    TugOfWar("Tug of War", Icons.Rounded.Groups),
    Cricket("Cricket", Icons.Rounded.SportsCricket),
    Volleyball("Volleyball", Icons.Rounded.SportsVolleyball);

    fun displayLabel(customNames: Map<SportCategory, String> = emptyMap()): String =
        customNames[this]?.takeIf { it.isNotBlank() } ?: label
}

enum class EventStatus { LIVE, UPCOMING, FINISHED }

data class SportEvent(
    val id: String,
    val title: String,
    val league: String,
    val category: SportCategory,
    val teamA: String,
    val teamB: String,
    val scoreA: Int,
    val scoreB: Int,
    val venue: String,
    val timeLabel: String,
    val status: EventStatus,
    val spectatorsK: Int,
    val isBookmarked: Boolean = false,
    val isRegistered: Boolean = false
)

enum class AccentPreset(val label: String, val primary: Color, val secondary: Color) {
    NeonLime("Neon Lime", Color(0xFFA3FF12), Color(0xFF00E5FF)),
    CyberCyan("Cyber Cyan", Color(0xFF00E5FF), Color(0xFF7C4DFF)),
    ElectricOrange("Solar Blaze", Color(0xFFFF6D00), Color(0xFFFFD600)),
    CrimsonPulse("Crimson Pulse", Color(0xFFFF1744), Color(0xFFFF9100))
}

enum class SpeedUnit(val label: String) { KMH("km/h"), MPH("mph") }

data class AppSettings(
    val darkMode: Boolean = true,
    val accentPreset: AccentPreset = AccentPreset.NeonLime,
    val liveTickerEnabled: Boolean = true,
    val notificationsEnabled: Boolean = true,
    val hapticFeedbackEnabled: Boolean = true,
    val favoriteSport: SportCategory = SportCategory.Athletics,
    val speedUnit: SpeedUnit = SpeedUnit.KMH,
    val customSportNames: Map<SportCategory, String> = emptyMap()
)