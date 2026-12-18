package com.example.sports.viewmodel

import androidx.lifecycle.ViewModel
import com.example.sports.model.*
import kotlinx.coroutines.flow.*

enum class EventsFilter(val label: String) { ALL("All"), LIVE("Live"), UPCOMING("Upcoming"), SAVED("Saved") }

data class SportsUiState(
    val selectedCategory: SportCategory = SportCategory.All,
    val eventsFilter: EventsFilter = EventsFilter.ALL,
    val searchQuery: String = "",
    val events: List<SportEvent> = sampleEvents(),
    val settings: AppSettings = AppSettings(),
    val pulseBoostCount: Int = 0
)

class SportsViewModel : ViewModel() {
    private val _uiState = MutableStateFlow(SportsUiState())
    val uiState: StateFlow<SportsUiState> = _uiState.asStateFlow()

    fun selectCategory(category: SportCategory) = _uiState.update { it.copy(selectedCategory = category) }
    fun selectEventsFilter(filter: EventsFilter) = _uiState.update { it.copy(eventsFilter = filter) }
    fun updateSearchQuery(query: String) = _uiState.update { it.copy(searchQuery = query) }

    fun toggleBookmark(eventId: String) = _uiState.update { s ->
        s.copy(events = s.events.map { if (it.id == eventId) it.copy(isBookmarked = !it.isBookmarked) else it })
    }

    fun toggleRegistration(eventId: String) = _uiState.update { s ->
        s.copy(events = s.events.map {
            if (it.id == eventId) {
                val next = !it.isRegistered
                it.copy(isRegistered = next, spectatorsK = (it.spectatorsK + if (next) 1 else -1).coerceAtLeast(0))
            } else it
        })
    }

    fun simulateLiveGoal(eventId: String, forTeamA: Boolean) = _uiState.update { s ->
        s.copy(events = s.events.map {
            if (it.id == eventId && it.status == EventStatus.LIVE) {
                if (forTeamA) it.copy(scoreA = it.scoreA + 1) else it.copy(scoreB = it.scoreB + 1)
            } else it
        })
    }

    fun renameSport(category: SportCategory, newName: String) = _uiState.update { s ->
        val trimmed = newName.trim()
        val updatedNames = s.settings.customSportNames.toMutableMap()
        if (trimmed.isEmpty() || trimmed == category.label) {
            updatedNames.remove(category)
        } else {
            updatedNames[category] = trimmed
        }
        s.copy(settings = s.settings.copy(customSportNames = updatedNames))
    }

    fun resetSportName(category: SportCategory) = _uiState.update { s ->
        s.copy(settings = s.settings.copy(customSportNames = s.settings.customSportNames - category))
    }

    fun updateEvent(updated: SportEvent) = _uiState.update { s ->
        s.copy(events = s.events.map { if (it.id == updated.id) updated else it })
    }

    fun setDarkMode(enabled: Boolean) = _uiState.update { it.copy(settings = it.settings.copy(darkMode = enabled)) }
    fun setAccentPreset(preset: AccentPreset) = _uiState.update { it.copy(settings = it.settings.copy(accentPreset = preset)) }
    fun setLiveTicker(enabled: Boolean) = _uiState.update { it.copy(settings = it.settings.copy(liveTickerEnabled = enabled)) }
    fun setNotifications(enabled: Boolean) = _uiState.update { it.copy(settings = it.settings.copy(notificationsEnabled = enabled)) }
    fun setHapticFeedback(enabled: Boolean) = _uiState.update { it.copy(settings = it.settings.copy(hapticFeedbackEnabled = enabled)) }
    fun setFavoriteSport(cat: SportCategory) = _uiState.update {
        it.copy(settings = it.settings.copy(favoriteSport = cat), selectedCategory = cat)
    }
    fun setSpeedUnit(unit: SpeedUnit) = _uiState.update { it.copy(settings = it.settings.copy(speedUnit = unit)) }
    fun resetSettings() = _uiState.update { it.copy(settings = AppSettings()) }
    fun triggerPulseBoost() = _uiState.update { it.copy(pulseBoostCount = it.pulseBoostCount + 1) }
}

private fun sampleEvents() = listOf(
    SportEvent("ev_1", "Champions Night Clash", "UEFA Champions", SportCategory.Football, "FC Nova", "Apex United", 3, 2, "Skyline Arena, Madrid", "78' LIVE", EventStatus.LIVE, 84, isBookmarked = true),
    SportEvent("ev_2", "100m Diamond Sprint", "World Track League", SportCategory.Athletics, "L. Mercer", "K. Okafor", 9, 8, "Olympic Bowl, Zurich", "Heat 3 • LIVE", EventStatus.LIVE, 52),
    SportEvent("ev_3", "Twilight T20 Showdown", "Premier Super League", SportCategory.Cricket, "Royal Strikers", "Coastal Titans", 184, 179, "Eden Oval, Mumbai", "Over 18.4 • LIVE", EventStatus.LIVE, 120, isBookmarked = true),
    SportEvent("ev_4", "Heavyweight Pull Finals", "National Strength Cup", SportCategory.TugOfWar, "Iron Anchors", "Granite Crew", 2, 1, "Foundry Arena, Dublin", "Round 3 • LIVE", EventStatus.LIVE, 31),
    SportEvent("ev_5", "Spike Masters Semi", "Global Court Series", SportCategory.Volleyball, "Skyline Spikers", "Wave Breakers", 0, 0, "Harbor Dome, Tokyo", "Fri • 18:30", EventStatus.UPCOMING, 210),
    SportEvent("ev_6", "Derby Under Floodlights", "Premier Cup", SportCategory.Football, "North City", "South Rovers", 2, 2, "Ironworks Stadium", "Full Time", EventStatus.FINISHED, 65)
)
