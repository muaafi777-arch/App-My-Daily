package com.zyudev.mydaily.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.outlined.DateRange
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.zyudev.mydaily.data.AppStrings
import java.time.LocalDate
import java.time.format.DateTimeFormatter

import androidx.compose.ui.text.style.TextOverflow

@Composable
fun HeaderSection(
    selectedDate: LocalDate,
    currentWeekStart: LocalDate,
    strings: AppStrings,
    bg: Color,
    surface: Color,
    textPrimary: Color,
    textSecondary: Color,
    onDateSelected: (LocalDate) -> Unit,
    onPrevWeek: () -> Unit,
    onNextWeek: () -> Unit,
    onOpenFullCalendar: () -> Unit
) {
    val monthYearFormat = DateTimeFormatter.ofPattern("EEE, d MMM yyyy", strings.locale)

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .background(
                color = surface,
                shape = RoundedCornerShape(bottomStart = 32.dp, bottomEnd = 32.dp)
            )
            .padding(top = 36.dp, bottom = 20.dp, start = 16.dp, end = 16.dp)
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween,
            modifier = Modifier.fillMaxWidth()
        ) {
            IconButton(onClick = onPrevWeek) {
                Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Previous Week", tint = textSecondary)
            }

            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.Center,
                modifier = Modifier
                    .weight(1f)
                    .clickable { onOpenFullCalendar() }
            ) {
                Text(
                    text = selectedDate.format(monthYearFormat),
                    fontFamily = FontFamily.Serif,
                    fontSize = 15.sp,
                    fontWeight = FontWeight.Medium,
                    color = textPrimary,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Spacer(modifier = Modifier.width(4.dp))
                Icon(
                    imageVector = Icons.Outlined.DateRange,
                    contentDescription = "Open Calendar",
                    tint = textSecondary,
                    modifier = Modifier.size(18.dp)
                )
            }

            IconButton(onClick = onNextWeek) {
                Icon(Icons.AutoMirrored.Filled.ArrowForward, contentDescription = "Next Week", tint = textSecondary)
            }
        }


        Spacer(modifier = Modifier.height(16.dp))

        val weekDays = (0..6).map { currentWeekStart.plusDays(it.toLong()) }
        val dayNames = strings.weekDayHeaders

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            weekDays.forEachIndexed { index, date ->
                val isSelected = date == selectedDate
                val isToday = date == LocalDate.now()

                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    modifier = Modifier.clickable { onDateSelected(date) }
                ) {
                    Text(
                        text = dayNames[index],
                        fontSize = 12.sp,
                        color = if (isSelected) textPrimary else textSecondary,
                        fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Normal,
                        modifier = Modifier.padding(bottom = 6.dp)
                    )

                    Box(
                        modifier = Modifier
                            .size(36.dp)
                            .background(
                                color = if (isSelected) bg else Color.Transparent,
                                shape = CircleShape
                            )
                            .border(
                                width = if (isToday && !isSelected) 1.dp else 0.dp,
                                color = if (isToday && !isSelected) textSecondary else Color.Transparent,
                                shape = CircleShape
                            ),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = date.dayOfMonth.toString(),
                            fontSize = 13.sp,
                            fontFamily = FontFamily.Serif,
                            fontWeight = if (isSelected || isToday) FontWeight.Bold else FontWeight.Normal,
                            color = textPrimary
                        )
                    }
                }
            }
        }
    }
}
