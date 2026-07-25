package com.zyudev.mydaily.ui.screens

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.DateRange
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.zyudev.mydaily.data.AppStrings
import com.zyudev.mydaily.model.Task
import com.zyudev.mydaily.ui.components.HeaderSection
import com.zyudev.mydaily.ui.components.TaskItem
import java.time.LocalDate
import java.time.format.DateTimeFormatter

@Composable
fun ScheduleScreen(
    tasks: List<Task>,
    selectedDate: LocalDate,
    currentWeekStart: LocalDate,
    strings: AppStrings,
    bg: Color,
    surface: Color,
    textPrimary: Color,
    textSecondary: Color,
    line: Color,
    onDateSelected: (LocalDate) -> Unit,
    onPrevWeek: () -> Unit,
    onNextWeek: () -> Unit,
    onOpenFullCalendar: () -> Unit,
    onToggleTask: (String) -> Unit,
    onEditTask: (Task) -> Unit,
    onDeleteTask: (String) -> Unit
) {
    val filteredTasks = remember(tasks, selectedDate) {
        tasks.filter { it.date == selectedDate }
    }

    Column(modifier = Modifier.fillMaxSize()) {
        HeaderSection(
            selectedDate = selectedDate,
            currentWeekStart = currentWeekStart,
            strings = strings,
            bg = bg,
            surface = surface,
            textPrimary = textPrimary,
            textSecondary = textSecondary,
            onDateSelected = onDateSelected,
            onPrevWeek = onPrevWeek,
            onNextWeek = onNextWeek,
            onOpenFullCalendar = onOpenFullCalendar
        )

        Spacer(modifier = Modifier.height(16.dp))

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 24.dp, vertical = 4.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.clickable { onOpenFullCalendar() }
            ) {
                Text(
                    text = if (selectedDate == LocalDate.now()) strings.todaysSchedule 
                           else selectedDate.format(DateTimeFormatter.ofPattern("EEEE, MMM d", strings.locale)),
                    fontSize = 18.sp,
                    fontFamily = FontFamily.Serif,
                    fontWeight = FontWeight.Medium,
                    color = textPrimary
                )
                Spacer(modifier = Modifier.width(6.dp))
                Icon(
                    imageVector = Icons.Outlined.DateRange,
                    contentDescription = "Open Calendar",
                    tint = textSecondary,
                    modifier = Modifier.size(16.dp)
                )
            }

            Text(
                text = "${filteredTasks.size} ${strings.tasksCount}",
                fontSize = 13.sp,
                color = textSecondary
            )
        }

        if (filteredTasks.isEmpty()) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f),
                contentAlignment = Alignment.Center
            ) {
                Text(strings.noSchedulesForDate, fontSize = 14.sp, color = textSecondary)
            }
        } else {
            LazyColumn(
                modifier = Modifier.fillMaxSize(),
                contentPadding = PaddingValues(horizontal = 24.dp, vertical = 8.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                items(filteredTasks, key = { it.id }) { task ->
                    TaskItem(
                        task = task,
                        surface = surface,
                        textPrimary = textPrimary,
                        textSecondary = textSecondary,
                        line = line,
                        onToggle = { onToggleTask(task.id) },
                        onEdit = { onEditTask(task) },
                        onDelete = { onDeleteTask(task.id) }
                    )
                }
                item { Spacer(modifier = Modifier.height(80.dp)) }
            }
        }
    }
}
