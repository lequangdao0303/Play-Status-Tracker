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
import androidx.compose.material.icons.filled.List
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
import com.example.ui.components.bounceClick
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

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(Color(0xFF1A1C1E))
            .padding(16.dp)
    ) {
        Spacer(modifier = Modifier.height(8.dp))

        Text(
            text = "Activity Log",
            style = MaterialTheme.typography.headlineMedium,
            fontWeight = FontWeight.ExtraBold,
            color = Color.White,
            modifier = Modifier.padding(bottom = 12.dp)
        )

        Text(
            text = "Lịch sử cập nhật trạng thái của tất cả ứng dụng",
            color = Color.LightGray,
            fontSize = 13.sp,
            modifier = Modifier.padding(bottom = 20.dp)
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
                        Icons.Default.List,
                        contentDescription = null,
                        tint = Color.Gray,
                        modifier = Modifier.size(64.dp)
                    )
                    Spacer(modifier = Modifier.height(12.dp))
                    Text(
                        text = "Chưa ghi nhận sự kiện nào",
                        color = Color.Gray,
                        fontWeight = FontWeight.Bold
                    )
                }
            }
        } else {
            LazyColumn(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f),
                verticalArrangement = Arrangement.spacedBy(16.dp),
                contentPadding = PaddingValues(bottom = 24.dp)
            ) {
                itemsIndexed(logs) { index, pair ->
                    val (event, app) = pair
                    ActivityLogItemRow(
                        event = event,
                        app = app,
                        onAppClick = { app?.packageName?.let(onAppClick) }
                    )
                }
            }
        }
    }
}

@Composable
fun ActivityLogItemRow(
    event: AppTimelineEvent,
    app: MonitoredApp?,
    onAppClick: () -> Unit
) {
    val formattedTime = remember(event.timestamp) {
        val sdf = SimpleDateFormat("MMM dd, HH:mm", Locale.US)
        sdf.format(Date(event.timestamp))
    }

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .testTag("activity_log_card_${event.id}")
            .cardShadow(elevation = 4.dp)
            .bounceClick(scaleDown = 0.98f, onClick = onAppClick),
        colors = CardDefaults.cardColors(
            containerColor = Color(0xFF212327)
        ),
        border = androidx.compose.foundation.BorderStroke(1.dp, Color(0xFF3C4043)),
        shape = RoundedCornerShape(24.dp)
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Box(
                        modifier = Modifier
                            .size(36.dp)
                            .clip(CircleShape)
                            .background(Color(0xFF2D2F33)),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            Icons.Default.Android,
                            contentDescription = null,
                            tint = Color(0xFFE2E2E6),
                            modifier = Modifier.size(20.dp)
                        )
                    }
                    Spacer(modifier = Modifier.width(10.dp))
                    Column {
                        Text(
                            text = app?.friendlyName ?: "Unknown App",
                            color = Color.White,
                            fontWeight = FontWeight.Bold,
                            fontSize = 14.sp
                        )
                        Text(
                            text = event.appPackageName,
                            color = Color(0xFF909196),
                            fontSize = 11.sp
                        )
                    }
                }

                Text(
                    text = formattedTime,
                    fontSize = 11.sp,
                    color = Color.Gray,
                    fontWeight = FontWeight.Medium
                )
            }

            Spacer(modifier = Modifier.height(12.dp))

            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
                modifier = Modifier.fillMaxWidth()
            ) {
                Text(
                    text = event.message,
                    color = Color.White,
                    fontSize = 13.sp,
                    fontWeight = FontWeight.Medium,
                    modifier = Modifier.weight(1f)
                )

                val dotColor = when (event.eventType) {
                    "LIVE" -> Color(0xFF34A853)
                    "IN_REVIEW" -> Color(0xFFFBC02D)
                    "SUBMITTED" -> Color(0xFF4285F4)
                    "REJECTED" -> Color(0xFFEA4335)
                    else -> Color(0xFF909196)
                }

                Box(
                    modifier = Modifier
                        .padding(start = 12.dp)
                        .background(dotColor.copy(alpha = 0.1f), shape = RoundedCornerShape(8.dp))
                        .border(1.dp, dotColor.copy(alpha = 0.2f), shape = RoundedCornerShape(8.dp))
                        .padding(horizontal = 8.dp, vertical = 4.dp)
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
