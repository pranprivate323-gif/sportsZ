package com.example.sports

import com.example.sports.model.AccentPreset
import com.example.sports.model.EventStatus
import com.example.sports.model.SpeedUnit
import com.example.sports.model.SportCategory
import com.example.sports.viewmodel.EventsFilter
import com.example.sports.viewmodel.SportsViewModel
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class SportsViewModelTest {

    @Test
    fun `initial state loads sample events and default settings`() {
        val vm = SportsViewModel()
        val state = vm.uiState.value
        assertEquals(6, state.events.size)
        assertEquals(SportCategory.All, state.selectedCategory)
        assertEquals(EventsFilter.ALL, state.eventsFilter)
        assertTrue(state.settings.darkMode)
        assertEquals(AccentPreset.NeonLime, state.settings.accentPreset)
        assertEquals(SportCategory.Athletics, state.settings.favoriteSport)
    }

    @Test
    fun `toggleBookmark and toggleRegistration update event and spectator count`() {
        val vm = SportsViewModel()
        val target = vm.uiState.value.events.first { it.id == "ev_2" }
        assertFalse(target.isBookmarked)
        assertFalse(target.isRegistered)

        vm.toggleBookmark("ev_2")
        vm.toggleRegistration("ev_2")

        val updated = vm.uiState.value.events.first { it.id == "ev_2" }
        assertTrue(updated.isBookmarked)
        assertTrue(updated.isRegistered)
        assertEquals(target.spectatorsK + 1, updated.spectatorsK)

        vm.toggleRegistration("ev_2")
        assertEquals(target.spectatorsK, vm.uiState.value.events.first { it.id == "ev_2" }.spectatorsK)
    }

    @Test
    fun `simulateLiveGoal only increments live events`() {
        val vm = SportsViewModel()
        val live = vm.uiState.value.events.first { it.status == EventStatus.LIVE }
        val upcoming = vm.uiState.value.events.first { it.status == EventStatus.UPCOMING }

        vm.simulateLiveGoal(live.id, forTeamA = true)
        vm.simulateLiveGoal(upcoming.id, forTeamA = true)

        assertEquals(live.scoreA + 1, vm.uiState.value.events.first { it.id == live.id }.scoreA)
        assertEquals(upcoming.scoreA, vm.uiState.value.events.first { it.id == upcoming.id }.scoreA)
    }

    @Test
    fun `renameSport, resetSportName, and updateEvent mutate state`() {
        val vm = SportsViewModel()
        vm.renameSport(SportCategory.Cricket, "T20 Cricket")
        assertEquals(
            "T20 Cricket",
            SportCategory.Cricket.displayLabel(vm.uiState.value.settings.customSportNames)
        )

        vm.resetSportName(SportCategory.Cricket)
        assertEquals(
            SportCategory.Cricket.label,
            SportCategory.Cricket.displayLabel(vm.uiState.value.settings.customSportNames)
        )

        val original = vm.uiState.value.events.first()
        val edited = original.copy(title = "Finals Rematch", scoreA = 5)
        vm.updateEvent(edited)
        val stored = vm.uiState.value.events.first { it.id == original.id }
        assertEquals("Finals Rematch", stored.title)
        assertEquals(5, stored.scoreA)
    }

    @Test
    fun `settings updates and resetSettings behave correctly`() {
        val vm = SportsViewModel()
        vm.setDarkMode(false)
        vm.setAccentPreset(AccentPreset.CyberCyan)
        vm.setSpeedUnit(SpeedUnit.MPH)
        vm.setFavoriteSport(SportCategory.Cricket)
        vm.triggerPulseBoost()

        val modified = vm.uiState.value
        assertFalse(modified.settings.darkMode)
        assertEquals(AccentPreset.CyberCyan, modified.settings.accentPreset)
        assertEquals(SpeedUnit.MPH, modified.settings.speedUnit)
        assertEquals(SportCategory.Cricket, modified.selectedCategory)
        assertEquals(1, modified.pulseBoostCount)

        vm.resetSettings()
        val reset = vm.uiState.value
        assertTrue(reset.settings.darkMode)
        assertEquals(AccentPreset.NeonLime, reset.settings.accentPreset)
        assertEquals(SpeedUnit.KMH, reset.settings.speedUnit)
    }
}
