package com.zyudev.mydaily.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.zyudev.mydaily.data.AppStrings
import com.zyudev.mydaily.model.Task
import com.zyudev.mydaily.ui.theme.SoftBrown
import kotlinx.coroutines.launch
import java.time.LocalDate
import java.time.format.DateTimeFormatter

import androidx.compose.foundation.ExperimentalFoundationApi

@OptIn(ExperimentalFoundationApi::class)
@Composable
fun HeaderSection(
    selectedDate: LocalDate,
    tasks: List<Task>,
    strings: AppStrings,
    surface: Color,
    textPrimary: Color,
    textSecondary: Color,
    onDateSelected: (LocalDate) -> Unit
) {
    val coroutineScope = rememberCoroutineScope()
    val baseMonth = remember { selectedDate.withDayOfMonth(1) }
    val initialPage = 1200
    val pagerState = rememberPagerState(initialPage = initialPage, pageCount = { 2400 })

    val currentDisplayMonth = remember(pagerState.currentPage) {
        baseMonth.plusMonths((pagerState.currentPage - initialPage).toLong())
    }

    val monthTitleFormat = DateTimeFormatter.ofPattern("MMMM yyyy", strings.locale)

    // Sinkronkan pager jika selectedDate diubah dari luar
    LaunchedEffect(selectedDate) {
        val targetMonth = selectedDate.withDayOfMonth(1)
        val monthDiff = (targetMonth.year - baseMonth.year) * 12 + (targetMonth.monthValue - baseMonth.monthValue)
        val targetPage = initialPage + monthDiff
        if (pagerState.currentPage != targetPage) {
            pagerState.animateScrollToPage(targetPage)
        }
    }

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .background(
                color = surface,
                shape = RoundedCornerShape(bottomStart = 28.dp, bottomEnd = 28.dp)
            )
            .padding(top = 28.dp, bottom = 20.dp, start = 16.dp, end = 16.dp)
    ) {
        // --- NAVIGASI BULAN & TAHUN (PREV / NEXT MONTH) ---
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween,
            modifier = Modifier.fillMaxWidth()
        ) {
            IconButton(onClick = {
                coroutineScope.launch {
                    pagerState.animateScrollToPage(pagerState.currentPage - 1)
                }
            }) {
                Icon(
                    imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                    contentDescription = "Prev Month",
                    tint = textSecondary
                )
            }

            Text(
                text = currentDisplayMonth.format(monthTitleFormat),
                fontFamily = FontFamily.Serif,
                fontSize = 18.sp,
                fontWeight = FontWeight.Bold,
                color = textPrimary
            )

            IconButton(onClick = {
                coroutineScope.launch {
                    pagerState.animateScrollToPage(pagerState.currentPage + 1)
                }
            }) {
                Icon(
                    imageVector = Icons.AutoMirrored.Filled.ArrowForward,
                    contentDescription = "Next Month",
                    tint = textSecondary
                )
            }
        }

        Spacer(modifier = Modifier.height(14.dp))

        // --- NAMA HARI (SEN, SEL, RAB, KAM, JUM, SAB, MIN) ---
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            val dayHeaderNames = strings.weekDayHeaders
            dayHeaderNames.forEach { dayName ->
                Text(
                    text = dayName,
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Bold,
                    color = textSecondary,
                    modifier = Modifier.width(38.dp),
                    textAlign = TextAlign.Center
                )
            }
        }

        Spacer(modifier = Modifier.height(10.dp))

        // --- HORIZONTAL PAGER REAL-TIME NATIVE CAROUSEL SWIPE ---
        HorizontalPager(
            state = pagerState,
            modifier = Modifier.fillMaxWidth(),
            pageSpacing = 16.dp
        ) { page ->
            val pageMonth = baseMonth.plusMonths((page - initialPage).toLong())
            val daysInMonth = pageMonth.lengthOfMonth()
            val firstDayOfWeek = pageMonth.dayOfWeek.value
            val totalSlots = (firstDayOfWeek - 1) + daysInMonth
            val totalRows = (totalSlots + 6) / 7

            Column(
                modifier = Modifier.fillMaxWidth(),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                for (row in 0 until totalRows) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        for (col in 0..6) {
                            val dayNumber = row * 7 + col - (firstDayOfWeek - 2)
                            if (dayNumber in 1..daysInMonth) {
                                val date = pageMonth.withDayOfMonth(dayNumber)
                                val isSelected = date == selectedDate
                                val isToday = date == LocalDate.now()
                                val hasTasks = tasks.any { it.date == date }

                                Box(
                                    modifier = Modifier
                                        .size(38.dp)
                                        .background(
                                            color = if (isSelected) SoftBrown else Color.Transparent,
                                            shape = CircleShape
                                        )
                                        .border(
                                            width = if (isToday && !isSelected) 1.dp else 0.dp,
                                            color = if (isToday && !isSelected) SoftBrown else Color.Transparent,
                                            shape = CircleShape
                                        )
                                        .clickable { onDateSelected(date) },
                                    contentAlignment = Alignment.Center
                                ) {
                                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                        Text(
                                            text = "$dayNumber",
                                            fontSize = 14.sp,
                                            fontFamily = FontFamily.Serif,
                                            fontWeight = if (isSelected || isToday) FontWeight.Bold else FontWeight.Normal,
                                            color = if (isSelected) Color.White else textPrimary
                                        )
                                        if (hasTasks) {
                                            Box(
                                                modifier = Modifier
                                                    .padding(top = 2.dp)
                                                    .size(4.dp)
                                                    .background(
                                                        color = if (isSelected) Color.White else SoftBrown,
                                                        shape = CircleShape
                                                    )
                                            )
                                        }
                                    }
                                }
                            } else {
                                Spacer(modifier = Modifier.size(38.dp))
                            }
                        }
                    }
                }
            }
        }
    }
}
