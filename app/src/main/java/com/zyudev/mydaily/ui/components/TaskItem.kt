package com.zyudev.mydaily.ui.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.CheckCircle
import androidx.compose.material.icons.outlined.Delete
import androidx.compose.material.icons.outlined.Edit
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.zyudev.mydaily.data.AppStrings
import com.zyudev.mydaily.model.Task
import com.zyudev.mydaily.ui.theme.DeleteRed
import com.zyudev.mydaily.ui.theme.SoftBrown

@Composable
fun TaskItem(
    task: Task,
    strings: AppStrings,
    surface: Color,
    textPrimary: Color,
    textSecondary: Color,
    line: Color,
    onToggle: () -> Unit,
    onEdit: () -> Unit,
    onDelete: () -> Unit
) {
    val textSecondaryFaded = remember(textSecondary) { textSecondary.copy(alpha = 0.6f) }
    val softBrownLight = remember { SoftBrown.copy(alpha = 0.15f) }
    val deleteRedFaded = remember { DeleteRed.copy(alpha = 0.8f) }

    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(
            modifier = Modifier
                .width(20.dp)
                .height(65.dp),
            contentAlignment = Alignment.Center
        ) {
            Canvas(modifier = Modifier.fillMaxSize()) {
                val circleRadius = 4.dp.toPx()
                drawCircle(
                    color = line,
                    radius = circleRadius,
                    center = Offset(size.width / 2, size.height / 2)
                )
                drawLine(
                    color = line,
                    start = Offset(size.width / 2, 0f),
                    end = Offset(size.width / 2, size.height / 2 - circleRadius),
                    strokeWidth = 2f
                )
                drawLine(
                    color = line,
                    start = Offset(size.width / 2, size.height / 2 + circleRadius),
                    end = Offset(size.width / 2, size.height),
                    strokeWidth = 2f
                )
            }
        }

        Spacer(modifier = Modifier.width(10.dp))

        Card(
            modifier = Modifier
                .fillMaxWidth()
                .clickable { onToggle() },
            shape = RoundedCornerShape(16.dp),
            colors = CardDefaults.cardColors(containerColor = surface),
            elevation = CardDefaults.cardElevation(defaultElevation = 0.dp)
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 14.dp, vertical = 14.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = task.time,
                    fontSize = 13.sp,
                    fontWeight = FontWeight.Medium,
                    color = textPrimary,
                    modifier = Modifier.width(65.dp)
                )

                Box(modifier = Modifier.height(20.dp).width(1.dp).background(line))
                Spacer(modifier = Modifier.width(10.dp))

                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = task.title,
                        fontSize = 14.sp,
                        color = if (task.isCompleted) textSecondaryFaded else textPrimary,
                        textDecoration = if (task.isCompleted) TextDecoration.LineThrough else TextDecoration.None
                    )

                    if (task.isFocusTask) {
                        Spacer(modifier = Modifier.height(2.dp))
                        Box(
                            modifier = Modifier
                                .background(color = softBrownLight, shape = RoundedCornerShape(6.dp))
                                .padding(horizontal = 6.dp, vertical = 2.dp)
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(
                                    painter = androidx.compose.ui.res.painterResource(id = com.zyudev.mydaily.R.drawable.ic_target_focus),
                                    contentDescription = null,
                                    tint = SoftBrown,
                                    modifier = Modifier.size(12.dp)
                                )
                                Spacer(modifier = Modifier.width(4.dp))
                                Text(
                                    text = strings.focusTaskBadge,
                                    fontSize = 10.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = SoftBrown
                                )
                            }
                        }
                    }
                }

                IconButton(onClick = onToggle, modifier = Modifier.size(24.dp)) {
                    if (task.isCompleted) {
                        Icon(Icons.Outlined.CheckCircle, contentDescription = null, tint = textSecondary)
                    } else {
                        Box(modifier = Modifier.size(18.dp).border(1.5.dp, line, CircleShape))
                    }
                }

                if (!task.isFocusTask) {
                    Spacer(modifier = Modifier.width(4.dp))

                    IconButton(onClick = onEdit, modifier = Modifier.size(24.dp)) {
                        Icon(Icons.Outlined.Edit, contentDescription = "Edit", tint = textSecondary, modifier = Modifier.size(16.dp))
                    }

                    Spacer(modifier = Modifier.width(4.dp))

                    IconButton(onClick = onDelete, modifier = Modifier.size(24.dp)) {
                        Icon(Icons.Outlined.Delete, contentDescription = "Delete", tint = deleteRedFaded, modifier = Modifier.size(16.dp))
                    }
                }
            }
        }
    }
}
