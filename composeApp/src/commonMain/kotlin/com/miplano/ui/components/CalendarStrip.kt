package com.miplano.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.miplano.ui.theme.*
import kotlinx.datetime.*

@Composable
fun CalendarStrip(
    selectedDate: LocalDate,
    onDateSelected: (LocalDate) -> Unit,
    modifier: Modifier = Modifier,
) {
    val today = Clock.System.now()
        .toLocalDateTime(TimeZone.currentSystemDefault()).date

    // Generate 30 days: 7 before today, today, 22 after
    val days = (-7..22).map { offset ->
        today.plus(DatePeriod(days = offset))
    }

    val listState = rememberLazyListState()

    LaunchedEffect(Unit) {
        // Scroll to today (index 7)
        listState.scrollToItem(maxOf(0, 7 - 2))
    }

    LazyRow(
        state = listState,
        modifier = modifier.fillMaxWidth(),
        contentPadding = PaddingValues(horizontal = 16.dp),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        items(days) { date ->
            val isSelected = date == selectedDate
            val isToday = date == today

            DayChip(
                date = date,
                isSelected = isSelected,
                isToday = isToday,
                onClick = { onDateSelected(date) },
            )
        }
    }
}

@Composable
private fun DayChip(
    date: LocalDate,
    isSelected: Boolean,
    isToday: Boolean,
    onClick: () -> Unit,
) {
    val bgColor = when {
        isSelected -> Indigo
        isToday -> Indigo.copy(alpha = 0.08f)
        else -> SurfaceWhite
    }
    val textColor = when {
        isSelected -> SurfaceWhite
        else -> TextPrimary
    }
    val subTextColor = when {
        isSelected -> SurfaceWhite.copy(alpha = 0.8f)
        else -> TextSecondary
    }

    val dayNames = listOf("LUN", "MAR", "MER", "JEU", "VEN", "SAM", "DIM")
    val dayName = dayNames[date.dayOfWeek.ordinal]

    Column(
        modifier = Modifier
            .width(48.dp)
            .clip(RoundedCornerShape(14.dp))
            .background(bgColor)
            .clickable(onClick = onClick)
            .padding(vertical = 10.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Text(
            text = dayName,
            style = MaterialTheme.typography.labelSmall,
            color = subTextColor,
        )
        Spacer(Modifier.height(4.dp))
        Text(
            text = date.dayOfMonth.toString(),
            style = MaterialTheme.typography.titleMedium,
            fontWeight = if (isSelected || isToday) FontWeight.Bold else FontWeight.Medium,
            color = textColor,
        )
    }
}
