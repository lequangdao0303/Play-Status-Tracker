package com.example.ui.activity

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Android
import androidx.compose.material.icons.filled.History
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.domain.model.AppTimelineEvent
import com.example.domain.model.MonitoredApp
import com.example.ui.components.cardShadow
import java.text.SimpleDateFormat
import java.util.*

@Composable
fun ActivityLogScreen(
    viewModel: ActivityLogViewModel,
    onAppClick: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    val logs by viewModel.timelineEvents.collectAsState()

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(Color(0xFF1A1C1E))
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 16.dp)
        ) {
            Spacer(modifier = Modifier.height(12.dp))

            // Header Title Bar
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Icon(
                    Icons.Default.History,
                    contentDescription = null,
                    tint = Color(0xFFD0E4FF),
                    modifier = Modifier.size(28.dp)
                )
                Spacer(modifier = Modifier.width(10.dp))
                Text(
                    text = "Activity Log",
                    fontWeight = FontWeight.ExtraBold,
                    fontSize = 22.sp,
                    color = Color.White
                )
            }

            Text(
                text = "Nhật ký dòng thời gian cập nhật trạng thái các ứng dụng",
                color = Color.LightGray,
                fontSize = 12.sp,
                modifier = Modifier.padding(bottom = 16.dp)
            )

            if (logs.isEmpty()) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .weight(1f),
                    contentAlignment = Alignment.Center
                ) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Icon(
                            Icons.Default.History,
                            contentDescription = null,
                            tint = Color.Gray,
                            modifier = Modifier.size(56.dp)
                        )
                        Spacer(modifier = Modifier.height(12.dp))
                        Text(
                            text = "Chưa có sự kiện nào được ghi nhận",
                            color = Color.Gray,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
            } else {
                // Unified Consolidated Card containing all logs
                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .weight(1f)
                        .testTag("activity_log_consolidated_card")
                        .cardShadow(elevation = 6.dp)
                        .padding(bottom = 80.dp),
                    colors = CardDefaults.cardColors(
                        containerColor = Color(0xFF212327)
                    ),
                    border = androidx.compose.foundation.BorderStroke(1.dp, Color(0xFF3C4043)),
                    shape = RoundedCornerShape(20.dp)
                ) {
                    LazyColumn(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(0.dp)
                    ) {
                        itemsIndexed(
                            items = logs,
                            key = { _, pair -> pair.first.id },
                            contentType = { _, _ -> "timeline_row" }
                        ) { index, pair ->
                            val (event, app) = pair
                            val onAppItemClick = remember(app?.packageName) { { app?.packageName?.let(onAppClick) } }
                            ConsolidatedTimelineRow(
                                event = event,
                                app = app,
                                isLastItem = index == logs.lastIndex,
                                onAppClick = { onAppItemClick() }
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun ConsolidatedTimelineRow(
    event: AppTimelineEvent,
    app: MonitoredApp?,
    isLastItem: Boolean,
    onAppClick: () -> Unit
) {
    val formattedTime = remember(event.timestamp) {
        val sdf = SimpleDateFormat("MMM dd, HH:mm", Locale.US)
        sdf.format(Date(event.timestamp))
    }

    val dotColor = when (event.eventType) {
        "LIVE" -> Color(0xFF34A853)
        "IN_REVIEW" -> Color(0xFFFBC02D)
        "SUBMITTED" -> Color(0xFF4285F4)
        "REJECTED" -> Color(0xFFEA4335)
        else -> Color(0xFF909196)
    }

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onAppClick)
            .padding(vertical = 4.dp)
    ) {
        // Vertical Timeline Connector Column
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            modifier = Modifier.width(28.dp)
        ) {
            Box(
                modifier = Modifier
                    .padding(top = 4.dp)
                    .size(10.dp)
                    .clip(CircleShape)
                    .background(dotColor)
            )

            if (!isLastItem) {
                Box(
                    modifier = Modifier
                        .width(2.dp)
                        .height(60.dp)
                        .background(Color.Gray.copy(alpha = 0.3f))
                )
            }
        }

        Spacer(modifier = Modifier.width(8.dp))

        Column(
            modifier = Modifier
                .weight(1f)
                .padding(bottom = 12.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(
                        text = app?.friendlyName ?: event.appPackageName,
                        color = Color.White,
                        fontWeight = FontWeight.Bold,
                        fontSize = 14.sp
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = "• ${event.appPackageName}",
                        color = Color(0xFF909196),
                        fontSize = 11.sp
                    )
                }

                Text(
                    text = formattedTime,
                    fontSize = 11.sp,
                    color = Color.Gray,
                    fontWeight = FontWeight.Medium
                )
            }

            Spacer(modifier = Modifier.height(4.dp))

            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
                modifier = Modifier.fillMaxWidth()
            ) {
                Text(
                    text = event.message,
                    color = Color.LightGray,
                    fontSize = 12.sp,
                    modifier = Modifier.weight(1f)
                )

                Box(
                    modifier = Modifier
                        .padding(start = 8.dp)
                        .background(dotColor.copy(alpha = 0.1f), shape = RoundedCornerShape(6.dp))
                        .border(1.dp, dotColor.copy(alpha = 0.2f), shape = RoundedCornerShape(6.dp))
                        .padding(horizontal = 6.dp, vertical = 2.dp)
                ) {
                    Text(
                        text = "v${event.version}",
                        color = dotColor,
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold
                    )
                }
            }
        }
    }
}

