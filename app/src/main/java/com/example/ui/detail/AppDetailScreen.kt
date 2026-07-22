package com.example.ui.detail

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.domain.model.AppStatus
import com.example.domain.model.AppTimelineEvent
import com.example.domain.model.MonitoredApp
import com.example.ui.components.PulsingDot
import com.example.ui.components.bounceClick
import com.example.ui.components.cardShadow
import java.text.SimpleDateFormat
import java.util.*

@Composable
fun AppDetailScreen(
    viewModel: AppDetailViewModel,
    packageName: String,
    onBackClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    // Set package name on view model
    LaunchedEffect(packageName) {
        viewModel.setPackageName(packageName)
    }

    val app by viewModel.app.collectAsState()
    val events by viewModel.timelineEvents.collectAsState()
    val isChecking by viewModel.isChecking.collectAsState()

    val currentApp = app

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(Color(0xFF1A1C1E))
    ) {
        if (currentApp == null) {
            Box(
                modifier = Modifier.fillMaxSize(),
                contentAlignment = Alignment.Center
            ) {
                CircularProgressIndicator(color = Color(0xFFD0E4FF))
            }
        } else {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .verticalScroll(rememberScrollState())
                    .padding(horizontal = 16.dp)
            ) {
                Spacer(modifier = Modifier.height(12.dp))

                // Custom Top Header
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    IconButton(
                        onClick = onBackClick,
                        modifier = Modifier.testTag("detail_back_button")
                    ) {
                        Icon(
                            Icons.Default.ArrowBack,
                            contentDescription = "Back",
                            tint = Color(0xFFE2E2E6),
                            modifier = Modifier.size(24.dp)
                        )
                    }

                    Spacer(modifier = Modifier.width(8.dp))

                    Text(
                        text = "App Detail",
                        fontWeight = FontWeight.ExtraBold,
                        fontSize = 20.sp,
                        color = Color.White
                    )
                }

                Spacer(modifier = Modifier.height(12.dp))

                // Header section: App meta
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Box(
                        modifier = Modifier
                            .size(56.dp)
                            .clip(CircleShape)
                            .background(Color(0xFF2D2F33)),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            Icons.Default.Android,
                            contentDescription = "App Icon",
                            tint = Color(0xFFE2E2E6),
                            modifier = Modifier.size(32.dp)
                        )
                    }

                    Spacer(modifier = Modifier.width(16.dp))

                    Column {
                        Text(
                            text = currentApp.friendlyName,
                            fontWeight = FontWeight.ExtraBold,
                            color = Color.White,
                            fontSize = 20.sp
                        )
                        Text(
                            text = currentApp.packageName,
                            fontSize = 13.sp,
                            color = Color(0xFF909196)
                        )
                    }
                }

                Spacer(modifier = Modifier.height(20.dp))

                // 1. Status Overview Card
                Card(
                    colors = CardDefaults.cardColors(containerColor = Color(0xFF212327)),
                    border = androidx.compose.foundation.BorderStroke(1.dp, Color(0xFF3C4043)),
                    shape = RoundedCornerShape(20.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .cardShadow(elevation = 6.dp)
                        .padding(bottom = 20.dp)
                ) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween,
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Text(
                                text = "Trạng thái:",
                                color = Color.White,
                                fontWeight = FontWeight.Bold,
                                fontSize = 15.sp
                            )
                            DetailStatusBadge(status = currentApp.status)
                        }

                        Spacer(modifier = Modifier.height(12.dp))

                        val formattedSubmitted = remember(currentApp.submittedTime) {
                            val sdf = SimpleDateFormat("MMM dd, HH:mm", Locale.US)
                            sdf.format(Date(currentApp.submittedTime))
                        }

                        Row(
                            horizontalArrangement = Arrangement.SpaceBetween,
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Text("Đã gửi:", color = Color.LightGray, fontSize = 13.sp)
                            Text(formattedSubmitted, color = Color.White, fontWeight = FontWeight.Bold, fontSize = 13.sp)
                        }

                        Spacer(modifier = Modifier.height(8.dp))

                        val hours = currentApp.reviewDurationMinutes / 60
                        val mins = currentApp.reviewDurationMinutes % 60
                        val durationLabel = if (currentApp.status == AppStatus.LIVE) "Tổng thời gian" else "Thời gian Duyệt"

                        Row(
                            horizontalArrangement = Arrangement.SpaceBetween,
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Text("$durationLabel:", color = Color.LightGray, fontSize = 13.sp)
                            Text("${hours}h ${mins}m", color = Color(0xFFFBC02D), fontWeight = FontWeight.ExtraBold, fontSize = 13.sp)
                        }
                    }
                }

                // 2. Track Status Overview Table
                Text(
                    text = "Thông tin Track Release",
                    fontWeight = FontWeight.Bold,
                    color = Color.White,
                    fontSize = 16.sp,
                    modifier = Modifier.padding(bottom = 12.dp)
                )

                Card(
                    colors = CardDefaults.cardColors(containerColor = Color(0xFF212327)),
                    border = androidx.compose.foundation.BorderStroke(1.dp, Color(0xFF3C4043)),
                    shape = RoundedCornerShape(20.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .cardShadow(elevation = 6.dp)
                        .padding(bottom = 20.dp)
                ) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        TrackRow(trackName = "Internal Testing", version = currentApp.internalTrackVersion, status = currentApp.internalTrackStatus)
                        Divider(color = Color(0xFF3C4043), modifier = Modifier.padding(vertical = 12.dp))
                        TrackRow(trackName = "Closed Testing (Beta)", version = currentApp.alphaTrackVersion, status = currentApp.alphaTrackStatus)
                        Divider(color = Color(0xFF3C4043), modifier = Modifier.padding(vertical = 12.dp))
                        TrackRow(trackName = "Production Track", version = currentApp.productionTrackVersion, status = currentApp.productionTrackStatus)
                    }
                }

                // 3. Timeline Chronological Log
                Text(
                    text = "Lịch sử cập nhật",
                    fontWeight = FontWeight.Bold,
                    color = Color.White,
                    fontSize = 16.sp,
                    modifier = Modifier.padding(bottom = 12.dp)
                )

                if (events.isEmpty()) {
                    Text(
                        text = "Chưa có sự kiện nào được ghi nhận.",
                        color = Color.Gray,
                        fontSize = 13.sp,
                        modifier = Modifier.padding(bottom = 24.dp)
                    )
                } else {
                    Card(
                        colors = CardDefaults.cardColors(containerColor = Color(0xFF212327)),
                        border = androidx.compose.foundation.BorderStroke(1.dp, Color(0xFF3C4043)),
                        shape = RoundedCornerShape(20.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .cardShadow(elevation = 6.dp)
                            .padding(bottom = 20.dp)
                    ) {
                        Column(
                            modifier = Modifier.padding(16.dp)
                        ) {
                            events.forEachIndexed { index, event ->
                                TimelineItemRow(
                                    event = event,
                                    isLastItem = index == events.lastIndex
                                )
                            }
                        }
                    }
                }

                // 4. Auto Monitor & Control Panel Card
                Card(
                    colors = CardDefaults.cardColors(containerColor = Color(0xFF212327)),
                    border = androidx.compose.foundation.BorderStroke(1.dp, Color(0xFF3C4043)),
                    shape = RoundedCornerShape(20.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .cardShadow(elevation = 6.dp)
                        .padding(bottom = 32.dp)
                ) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text("Auto Monitor", color = Color.White, fontWeight = FontWeight.Bold, fontSize = 15.sp)
                                Text("Kiểm tra tự động định kỳ", color = Color.LightGray, fontSize = 12.sp)
                            }

                            Switch(
                                checked = currentApp.autoMonitor,
                                onCheckedChange = { viewModel.toggleAutoMonitor(it) },
                                colors = SwitchDefaults.colors(
                                    checkedThumbColor = Color(0xFFD0E4FF),
                                    checkedTrackColor = Color(0xFFD0E4FF).copy(alpha = 0.5f)
                                ),
                                modifier = Modifier.testTag("auto_monitor_switch")
                            )
                        }

                        Spacer(modifier = Modifier.height(16.dp))

                        Button(
                            onClick = { viewModel.triggerStatusCheck() },
                            colors = ButtonDefaults.buttonColors(
                                containerColor = Color(0xFFD0E4FF),
                                contentColor = Color(0xFF00315C)
                            ),
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(48.dp)
                                .testTag("check_now_button")
                        ) {
                            if (isChecking) {
                                CircularProgressIndicator(color = Color(0xFF00315C), modifier = Modifier.size(20.dp))
                            } else {
                                Icon(Icons.Default.Sync, contentDescription = null, modifier = Modifier.size(18.dp))
                                Spacer(modifier = Modifier.width(8.dp))
                                Text("Check Now", fontWeight = FontWeight.Bold)
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun TrackRow(trackName: String, version: String, status: String) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Column {
            Text(trackName, color = Color.White, fontWeight = FontWeight.Bold, fontSize = 14.sp)
            Text("Version: v$version", color = Color.LightGray, fontSize = 12.sp)
        }

        val color = when (status) {
            "LIVE" -> Color(0xFF34A853)
            "IN_REVIEW" -> Color(0xFFFBC02D)
            "REJECTED" -> Color(0xFFEA4335)
            else -> Color(0xFF909196)
        }

        Box(
            modifier = Modifier
                .background(color.copy(alpha = 0.1f), shape = RoundedCornerShape(8.dp))
                .border(1.dp, color.copy(alpha = 0.2f), shape = RoundedCornerShape(8.dp))
                .padding(horizontal = 8.dp, vertical = 4.dp)
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                Box(
                    modifier = Modifier
                        .size(5.dp)
                        .background(color, shape = CircleShape)
                )
                Text(
                    text = status,
                    color = color,
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Bold
                )
            }
        }
    }
}

@Composable
fun TimelineItemRow(event: AppTimelineEvent, isLastItem: Boolean) {
    val formattedTime = remember(event.timestamp) {
        val sdf = SimpleDateFormat("MMM dd, HH:mm", Locale.US)
        sdf.format(Date(event.timestamp))
    }

    Row(
        modifier = Modifier.fillMaxWidth()
    ) {
        // Chronological line drawing column
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            modifier = Modifier.width(32.dp)
        ) {
            val dotColor = when (event.eventType) {
                "LIVE" -> Color(0xFF34A853)
                "IN_REVIEW" -> Color(0xFFFBC02D)
                "SUBMITTED" -> Color(0xFF4285F4)
                "REJECTED" -> Color(0xFFEA4335)
                else -> Color(0xFF909196)
            }

            Box(
                modifier = Modifier
                    .size(10.dp)
                    .clip(CircleShape)
                    .background(dotColor)
            )

            if (!isLastItem) {
                Box(
                    modifier = Modifier
                        .width(2.dp)
                        .height(50.dp)
                        .background(Color.Gray.copy(alpha = 0.5f))
                )
            }
        }

        Spacer(modifier = Modifier.width(8.dp))

        Column(modifier = Modifier.weight(1f)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = formattedTime,
                    fontSize = 13.sp,
                    fontWeight = FontWeight.Bold,
                    color = Color.White
                )
                Text(
                    text = "v${event.version}",
                    fontSize = 12.sp,
                    color = Color.LightGray,
                    fontWeight = FontWeight.Bold
                )
            }

            Text(
                text = event.message,
                color = Color.LightGray,
                fontSize = 12.sp,
                modifier = Modifier.padding(top = 4.dp, bottom = 12.dp)
            )
        }
    }
}

@Composable
fun DetailStatusBadge(status: AppStatus) {
    val (color, label) = when (status) {
        AppStatus.IN_REVIEW -> Pair(Color(0xFFFBC02D), "IN REVIEW")
        AppStatus.LIVE -> Pair(Color(0xFF34A853), "LIVE")
        AppStatus.APPROVED -> Pair(Color(0xFF4285F4), "APPROVED")
        AppStatus.REJECTED -> Pair(Color(0xFFEA4335), "REJECTED")
        AppStatus.DRAFT -> Pair(Color(0xFF909196), "DRAFT")
    }

    Box(
        modifier = Modifier
            .background(color.copy(alpha = 0.1f), shape = RoundedCornerShape(8.dp))
            .border(1.dp, color.copy(alpha = 0.2f), shape = RoundedCornerShape(8.dp))
            .padding(horizontal = 12.dp, vertical = 6.dp)
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            PulsingDot(color = color, size = 6.dp)
            Text(
                text = label,
                color = color,
                fontSize = 13.sp,
                fontWeight = FontWeight.Bold
            )
        }
    }
}
