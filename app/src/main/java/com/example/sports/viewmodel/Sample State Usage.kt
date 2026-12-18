package com.example.sports.viewmodel

import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.tooling.preview.Preview
import com.example.sports.model.AppSettings
import com.example.sports.model.EventStatus
import com.example.sports.model.SportCategory
import com.example.sports.model.SportEvent
import com.example.sports.ui.screens.SportsManageScreen
import com.example.sports.ui.theme.SportsTheme

@Composable
fun SampleStateUsage() {
    var appSettings by remember { mutableStateOf(AppSettings()) }
    var events by remember {
        mutableStateOf(
            listOf(
                SportEvent(
                    id = "1",
                    title = "100m Sprint Final",
                    league = "Track Meet",
                    category = SportCategory.Athletics,
                    teamA = "Lane 4",
                    teamB = "Lane 5",
                    scoreA = 1,
                    scoreB = 0,
                    venue = "Main Stadium",
                    timeLabel = "LIVE",
                    status = EventStatus.LIVE,
                    spectatorsK = 12
                ),
                SportEvent(
                    id = "2",
                    title = "Inter-House Match",
                    league = "Premier Cup",
                    category = SportCategory.Football,
                    teamA = "Falcons",
                    teamB = "Titans",
                    scoreA = 2,
                    scoreB = 1,
                    venue = "Ground A",
                    timeLabel = "65'",
                    status = EventStatus.LIVE,
                    spectatorsK = 8
                ),
                SportEvent(
                    id = "3",
                    title = "Heavyweight Pull",
                    league = "Championship",
                    category = SportCategory.TugOfWar,
                    teamA = "Red Squad",
                    teamB = "Blue Squad",
                    scoreA = 1,
                    scoreB = 1,
                    venue = "Arena Lawn",
                    timeLabel = "16:30",
                    status = EventStatus.UPCOMING,
                    spectatorsK = 4
                ),
                SportEvent(
                    id = "4",
                    title = "T20 Qualifier",
                    league = "Super League",
                    category = SportCategory.Cricket,
                    teamA = "Strikers",
                    teamB = "Royals",
                    scoreA = 148,
                    scoreB = 142,
                    venue = "Oval Pitch",
                    timeLabel = "Final",
                    status = EventStatus.FINISHED,
                    spectatorsK = 15
                ),
                SportEvent(
                    id = "5",
                    title = "Semifinal Set 3",
                    league = "Spike Cup",
                    category = SportCategory.Volleyball,
                    teamA = "Waves",
                    teamB = "Spikers",
                    scoreA = 21,
                    scoreB = 19,
                    venue = "Indoor Court",
                    timeLabel = "Set 3",
                    status = EventStatus.LIVE,
                    spectatorsK = 6
                )
            )
        )
    }

    SportsManageScreen(
        settings = appSettings,
        events = events,
        onRenameSport = { category, newName ->
            val updated = appSettings.customSportNames.toMutableMap().apply {
                if (newName == category.label) remove(category) else put(category, newName)
            }
            appSettings = appSettings.copy(customSportNames = updated)
        },
        onResetSportName = { category ->
            appSettings = appSettings.copy(
                customSportNames = appSettings.customSportNames - category
            )
        },
        onUpdateEvent = { updatedEvent ->
            events = events.map { if (it.id == updatedEvent.id) updatedEvent else it }
        }
    )
}

@Preview(showBackground = true)
@Composable
private fun SampleStateUsagePreview() {
    SportsTheme {
        SampleStateUsage()
    }
}
