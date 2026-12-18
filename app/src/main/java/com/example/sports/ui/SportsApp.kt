package com.example.sports.ui

import androidx.compose.animation.*
import androidx.compose.animation.core.*
import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.pager.*
import androidx.compose.foundation.shape.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.EditNote
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.*
import androidx.compose.ui.draw.*
import androidx.compose.ui.graphics.*
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.*
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.sports.model.SportsPage
import com.example.sports.ui.screens.*
import com.example.sports.ui.theme.SportsTheme
import com.example.sports.viewmodel.SportsViewModel
import kotlinx.coroutines.launch
import kotlin.math.absoluteValue

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SportsApp(viewModel: SportsViewModel = viewModel()) {
    val state by viewModel.uiState.collectAsState()
    val pages = SportsPage.entries
    val pagerState = rememberPagerState(pageCount = { pages.size })
    val scope = rememberCoroutineScope()
    val haptic = LocalHapticFeedback.current
    var showManageSheet by remember { mutableStateOf(false) }

    fun navigateTo(page: SportsPage) {
        if (state.settings.hapticFeedbackEnabled) {
            haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
        }
        scope.launch {
            pagerState.animateScrollToPage(
                page = page.ordinal,
                animationSpec = spring(dampingRatio = Spring.DampingRatioLowBouncy, stiffness = Spring.StiffnessMediumLow)
            )
        }
    }

    SportsTheme(darkTheme = state.settings.darkMode, accentPreset = state.settings.accentPreset) {
        val currentPage = pages[pagerState.currentPage]
        Box(modifier = Modifier.fillMaxSize().background(MaterialTheme.colorScheme.background)) {
            Box(
                modifier = Modifier.fillMaxWidth().height(260.dp).background(
                    Brush.verticalGradient(listOf(MaterialTheme.colorScheme.primary.copy(alpha = 0.14f), Color.Transparent))
                )
            )

            Column(modifier = Modifier.fillMaxSize().statusBarsPadding()) {
                // Top Bar with Page Dots and Manage Action
                Row(
                    modifier = Modifier.fillMaxWidth().padding(horizontal = 20.dp, vertical = 10.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column {
                        Text("SPORTS", fontWeight = FontWeight.ExtraBold, fontSize = 14.sp, letterSpacing = 1.4.sp)
                        Text("${currentPage.title} • ${currentPage.subtitle}", fontSize = 11.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.CenterVertically) {
                        Row(horizontalArrangement = Arrangement.spacedBy(6.dp), verticalAlignment = Alignment.CenterVertically) {
                            repeat(pages.size) { index ->
                                val active = index == pagerState.currentPage
                                val w by animateDpAsState(if (active) 22.dp else 7.dp, label = "dot")
                                Box(
                                    modifier = Modifier.height(7.dp).width(w).clip(CircleShape)
                                        .background(if (active) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.outline)
                                        .clickable { navigateTo(pages[index]) }
                                )
                            }
                        }
                        IconButton(
                            onClick = { showManageSheet = true },
                            modifier = Modifier.size(36.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.EditNote,
                                contentDescription = "Manage sports and events",
                                tint = MaterialTheme.colorScheme.primary
                            )
                        }
                    }
                }

                // 4-Page HorizontalPager with Kinetic Scale/Fade
                HorizontalPager(state = pagerState, modifier = Modifier.weight(1f), beyondViewportPageCount = 1) { pageIndex ->
                    val offset = ((pagerState.currentPage - pageIndex) + pagerState.currentPageOffsetFraction).absoluteValue.coerceIn(0f, 1f)
                    Box(
                        modifier = Modifier.fillMaxSize().graphicsLayer {
                            scaleX = 1f - 0.07f * offset
                            scaleY = 1f - 0.07f * offset
                            alpha = 1f - 0.35f * offset
                        }
                    ) {
                        when (pages[pageIndex]) {
                            SportsPage.Home -> HomeScreen(state, viewModel::selectCategory, viewModel::simulateLiveGoal, ::navigateTo)
                            SportsPage.Events -> EventsScreen(state, viewModel::selectEventsFilter, viewModel::updateSearchQuery, viewModel::toggleBookmark, viewModel::toggleRegistration)
                            SportsPage.Settings -> SettingsScreen(state, viewModel::setDarkMode, viewModel::setAccentPreset, viewModel::setLiveTicker, viewModel::setNotifications, viewModel::setHapticFeedback, viewModel::setFavoriteSport, viewModel::setSpeedUnit, viewModel::resetSettings)
                            SportsPage.About -> AboutScreen(state, viewModel::triggerPulseBoost, ::navigateTo)
                        }
                    }
                }
            }

            // Floating Glassmorphic Bottom Pill Navigation
            Row(
                modifier = Modifier
                    .align(Alignment.BottomCenter)
                    .navigationBarsPadding()
                    .padding(horizontal = 18.dp, vertical = 14.dp)
                    .fillMaxWidth()
                    .shadow(18.dp, RoundedCornerShape(30.dp))
                    .clip(RoundedCornerShape(30.dp))
                    .background(MaterialTheme.colorScheme.surface.copy(alpha = 0.96f))
                    .border(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.7f), RoundedCornerShape(30.dp))
                    .padding(8.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                pages.forEach { page ->
                    val selected = page == currentPage
                    val bg by animateColorAsState(if (selected) MaterialTheme.colorScheme.primary else Color.Transparent, label = "bg")
                    val fg by animateColorAsState(if (selected) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.onSurfaceVariant, label = "fg")
                    Row(
                        modifier = Modifier.clip(RoundedCornerShape(22.dp)).background(bg)
                            .clickable { navigateTo(page) }.padding(horizontal = 14.dp, vertical = 10.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Icon(page.icon, contentDescription = page.title, tint = fg, modifier = Modifier.size(21.dp))
                        AnimatedVisibility(visible = selected) {
                            Text(page.title, color = fg, fontWeight = FontWeight.ExtraBold, fontSize = 13.sp, maxLines = 1)
                        }
                    }
                }
            }

            if (showManageSheet) {
                val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
                ModalBottomSheet(
                    onDismissRequest = { showManageSheet = false },
                    sheetState = sheetState,
                    containerColor = MaterialTheme.colorScheme.background
                ) {
                    SportsManageScreen(
                        settings = state.settings,
                        events = state.events,
                        onRenameSport = viewModel::renameSport,
                        onResetSportName = viewModel::resetSportName,
                        onUpdateEvent = viewModel::updateEvent,
                        modifier = Modifier.fillMaxHeight(0.88f)
                    )
                }
            }
        }
    }
}
