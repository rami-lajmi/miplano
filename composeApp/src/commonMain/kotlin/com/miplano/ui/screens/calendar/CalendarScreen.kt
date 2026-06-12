package com.miplano.ui.screens.calendar

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.ChevronLeft
import androidx.compose.material.icons.rounded.ChevronRight
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.miplano.ui.components.TaskCard
import com.miplano.ui.theme.*
import kotlinx.datetime.*
import org.koin.compose.viewmodel.koinViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CalendarScreen(
    onNavigateToAddTask: (String?) -> Unit,
    viewModel: CalendarViewModel = koinViewModel(),
) {
    val currentMonth by viewModel.currentMonth.collectAsState()
    val selectedDate by viewModel.selectedDate.collectAsState()
    val monthTasks by viewModel.monthTasks.collectAsState()
    val selectedDayTasks by viewModel.selectedDayTasks.collectAsState()

    val today = remember {
        Clock.System.now().toLocalDateTime(TimeZone.currentSystemDefault()).date
    }

    // Days that have tasks
    val daysWithTasks = remember(monthTasks) {
        monthTasks.map { it.date }.toSet()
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
            // ─── Month Header ────────────────────────────────────
            item {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 20.dp, vertical = 16.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    IconButton(onClick = { viewModel.previousMonth() }) {
                        Icon(
                            Icons.Rounded.ChevronLeft,
                            contentDescription = "Mois précédent",
                            tint = TextPrimary,
                        )
                    }

                    Text(
                        text = monthNameFr(currentMonth.monthNumber) +
                                " ${currentMonth.year}",
                        style = MaterialTheme.typography.titleLarge,
                        fontWeight = FontWeight.Bold,
                        color = TextPrimary,
                    )

                    IconButton(onClick = { viewModel.nextMonth() }) {
                        Icon(
                            Icons.Rounded.ChevronRight,
                            contentDescription = "Mois suivant",
                            tint = TextPrimary,
                        )
                    }
                }
            }

            // ─── Day Names ───────────────────────────────────────
            item {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 20.dp),
                ) {
                    listOf("LUN", "MAR", "MER", "JEU", "VEN", "SAM", "DIM").forEach { name ->
                        Text(
                            text = name,
                            style = MaterialTheme.typography.labelSmall,
                            color = TextTertiary,
                            textAlign = TextAlign.Center,
                            modifier = Modifier.weight(1f),
                        )
                    }
                }
                Spacer(Modifier.height(8.dp))
            }

            // ─── Calendar Grid ───────────────────────────────────
            item {
                CalendarGrid(
                    month = currentMonth,
                    selectedDate = selectedDate,
                    today = today,
                    daysWithTasks = daysWithTasks,
                    onDayClick = { viewModel.selectDate(it) },
                )
                Spacer(Modifier.height(16.dp))
            }

            // ─── Selected Day Tasks ─────────────────────────────
            item {
                Text(
                    text = "Tâches du jour",
                    style = MaterialTheme.typography.titleMedium,
                    color = TextPrimary,
                    modifier = Modifier.padding(horizontal = 20.dp, vertical = 8.dp),
                )
            }

            if (selectedDayTasks.isEmpty()) {
                item {
                    Text(
                        text = "Aucune tâche",
                        style = MaterialTheme.typography.bodyMedium,
                        color = TextTertiary,
                        modifier = Modifier.padding(horizontal = 20.dp, vertical = 16.dp),
                    )
                }
            }

            items(selectedDayTasks, key = { it.id }) { task ->
                TaskCard(
                    task = task,
                    onToggleCompleted = { viewModel.toggleCompleted(task.id) },
                    onClick = { },
                    modifier = Modifier.padding(horizontal = 20.dp, vertical = 4.dp),
                )
            }
        }
    }
}

@Composable
private fun CalendarGrid(
    month: LocalDate,
    selectedDate: LocalDate,
    today: LocalDate,
    daysWithTasks: Set<LocalDate>,
    onDayClick: (LocalDate) -> Unit,
) {
    val year = month.year
    val monthNum = month.monthNumber
    val firstDayOfMonth = LocalDate(year, monthNum, 1)
    val daysInMonth = when (monthNum) {
        2 -> if (year % 4 == 0 && (year % 100 != 0 || year % 400 == 0)) 29 else 28
        4, 6, 9, 11 -> 30
        else -> 31
    }

    // Monday = 0 for our grid
    val startOffset = firstDayOfMonth.dayOfWeek.ordinal

    val totalCells = startOffset + daysInMonth
    val rows = (totalCells + 6) / 7

    Column(modifier = Modifier.padding(horizontal = 20.dp)) {
        repeat(rows) { row ->
            Row(modifier = Modifier.fillMaxWidth()) {
                repeat(7) { col ->
                    val cellIndex = row * 7 + col
                    val dayNum = cellIndex - startOffset + 1

                    if (dayNum in 1..daysInMonth) {
                        val date = LocalDate(year, monthNum, dayNum)
                        val isSelected = date == selectedDate
                        val isToday = date == today
                        val hasTask = date in daysWithTasks

                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .aspectRatio(1f)
                                .padding(2.dp)
                                .clip(RoundedCornerShape(10.dp))
                                .background(
                                    when {
                                        isSelected -> Indigo
                                        isToday -> Indigo.copy(alpha = 0.08f)
                                        else -> SurfaceWhite.copy(alpha = 0f)
                                    }
                                )
                                .clickable { onDayClick(date) },
                            contentAlignment = Alignment.Center,
                        ) {
                            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                Text(
                                    text = dayNum.toString(),
                                    style = MaterialTheme.typography.bodyMedium,
                                    fontWeight = if (isSelected || isToday) FontWeight.Bold else FontWeight.Normal,
                                    color = if (isSelected) SurfaceWhite else TextPrimary,
                                )
                                if (hasTask) {
                                    Spacer(Modifier.height(2.dp))
                                    Box(
                                        modifier = Modifier
                                            .size(4.dp)
                                            .clip(CircleShape)
                                            .background(
                                                if (isSelected) SurfaceWhite else Indigo
                                            )
                                    )
                                }
                            }
                        }
                    } else {
                        Spacer(Modifier.weight(1f))
                    }
                }
            }
        }
    }
}

private fun monthNameFr(month: Int): String = listOf(
    "Janvier", "Février", "Mars", "Avril", "Mai", "Juin",
    "Juillet", "Août", "Septembre", "Octobre", "Novembre", "Décembre"
)[month - 1]
