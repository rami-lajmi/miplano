package com.miplano.ui.screens.home

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.miplano.ui.components.CalendarStrip
import com.miplano.ui.components.StatCard
import com.miplano.ui.components.TaskCard
import com.miplano.ui.theme.*
import kotlinx.datetime.*
import org.koin.compose.viewmodel.koinViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HomeScreen(
    onNavigateToAddTask: (String?) -> Unit,
    viewModel: HomeViewModel = koinViewModel(),
) {
    val selectedDate by viewModel.selectedDate.collectAsState()
    val tasks by viewModel.todayTasks.collectAsState()
    val completedCount by viewModel.completedCount.collectAsState()
    val totalCount by viewModel.totalCount.collectAsState()

    val today = remember {
        Clock.System.now().toLocalDateTime(TimeZone.currentSystemDefault()).date
    }

    val greeting = remember {
        val hour = Clock.System.now()
            .toLocalDateTime(TimeZone.currentSystemDefault()).hour
        when {
            hour < 12 -> "Bonjour ☀️"
            hour < 18 -> "Bon après-midi 🌤"
            else -> "Bonsoir 🌙"
        }
    }

    Scaffold(
        containerColor = LavenderBg,
        floatingActionButton = {
            FloatingActionButton(
                onClick = { onNavigateToAddTask(selectedDate.toString()) },
                containerColor = Indigo,
                contentColor = SurfaceWhite,
                shape = MaterialTheme.shapes.large,
            ) {
                Icon(Icons.Rounded.Add, contentDescription = "Nouvelle tâche")
            }
        },
    ) { padding ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding),
            contentPadding = PaddingValues(bottom = 96.dp),
        ) {
            // ─── Header ──────────────────────────────────────────
            item {
                Column(
                    modifier = Modifier.padding(
                        start = 20.dp, end = 20.dp,
                        top = 16.dp, bottom = 8.dp,
                    )
                ) {
                    Text(
                        text = greeting,
                        style = MaterialTheme.typography.headlineMedium,
                        color = TextPrimary,
                    )
                    Spacer(Modifier.height(4.dp))
                    Text(
                        text = formatDateFr(today),
                        style = MaterialTheme.typography.bodyLarge,
                        color = TextSecondary,
                    )
                }
            }

            // ─── Stats Row ──────────────────────────────────────
            item {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 20.dp, vertical = 8.dp),
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                ) {
                    StatCard(
                        icon = Icons.Rounded.CheckCircle,
                        label = "Terminées",
                        value = completedCount.toString(),
                        accentColor = Green,
                        modifier = Modifier.weight(1f),
                    )
                    StatCard(
                        icon = Icons.Rounded.Assignment,
                        label = "Total",
                        value = totalCount.toString(),
                        accentColor = Indigo,
                        modifier = Modifier.weight(1f),
                    )
                }
            }

            // ─── Calendar Strip ─────────────────────────────────
            item {
                Spacer(Modifier.height(8.dp))
                CalendarStrip(
                    selectedDate = selectedDate,
                    onDateSelected = { viewModel.selectDate(it) },
                )
                Spacer(Modifier.height(16.dp))
            }

            // ─── Section Title ──────────────────────────────────
            item {
                Row(
                    modifier = Modifier.padding(horizontal = 20.dp, vertical = 4.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Text(
                        text = if (selectedDate == today) "Aujourd'hui"
                        else formatDateFr(selectedDate),
                        style = MaterialTheme.typography.titleLarge,
                        color = TextPrimary,
                    )
                    Spacer(Modifier.width(8.dp))
                    Surface(
                        shape = MaterialTheme.shapes.extraSmall,
                        color = Indigo.copy(alpha = 0.12f),
                    ) {
                        Text(
                            text = "${tasks.size}",
                            style = MaterialTheme.typography.labelMedium,
                            color = Indigo,
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp),
                        )
                    }
                }
            }

            // ─── Tasks ──────────────────────────────────────────
            if (tasks.isEmpty()) {
                item {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 48.dp),
                        contentAlignment = Alignment.Center,
                    ) {
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            Icon(
                                imageVector = Icons.Rounded.EventAvailable,
                                contentDescription = null,
                                tint = TextTertiary,
                                modifier = Modifier.size(48.dp),
                            )
                            Spacer(Modifier.height(12.dp))
                            Text(
                                text = "Aucune tâche pour ce jour",
                                style = MaterialTheme.typography.bodyLarge,
                                color = TextSecondary,
                            )
                            Spacer(Modifier.height(4.dp))
                            Text(
                                text = "Appuie sur + pour en ajouter une",
                                style = MaterialTheme.typography.bodySmall,
                                color = TextTertiary,
                            )
                        }
                    }
                }
            }

            items(tasks, key = { it.id }) { task ->
                TaskCard(
                    task = task,
                    onToggleCompleted = { viewModel.toggleCompleted(task.id) },
                    onClick = { /* TODO: navigate to detail */ },
                    modifier = Modifier.padding(horizontal = 20.dp, vertical = 4.dp),
                )
            }
        }
    }
}

private fun formatDateFr(date: LocalDate): String {
    val months = listOf(
        "janvier", "février", "mars", "avril", "mai", "juin",
        "juillet", "août", "septembre", "octobre", "novembre", "décembre"
    )
    val days = listOf("lundi", "mardi", "mercredi", "jeudi", "vendredi", "samedi", "dimanche")
    val dayName = days[date.dayOfWeek.ordinal]
    val monthName = months[date.monthNumber - 1]
    return "$dayName ${date.dayOfMonth} $monthName ${date.year}"
}
