package com.example.ui.dashboard

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.domain.model.AppStatus
import com.example.domain.model.MonitoredApp
import com.example.ui.components.PulsingDot
import com.example.ui.components.cardShadow
import kotlinx.coroutines.launch

@OptIn(ExperimentalMaterial3Api::class, ExperimentalFoundationApi::class)
@Composable
fun DashboardScreen(
    viewModel: DashboardViewModel,
    onAddAppClick: () -> Unit,
    onAppClick: (String) -> Unit,
    onSettingsClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val apps by viewModel.filteredApps.collectAsState()
    val searchQuery by viewModel.searchQuery.collectAsState()
    val selectedFilter by viewModel.selectedFilter.collectAsState()
    val isRefreshing by viewModel.isRefreshing.collectAsState()

    val clipboardManager = LocalClipboardManager.current
    val snackbarHostState = remember { SnackbarHostState() }
    val scope = rememberCoroutineScope()

    var selectedAppForMenu by remember { mutableStateOf<MonitoredApp?>(null) }
    var appToDelete by remember { mutableStateOf<MonitoredApp?>(null) }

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

            // Top Header Bar
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 8.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text(
                    text = "Play Status Tracker",
                    fontWeight = FontWeight.ExtraBold,
                    fontSize = 22.sp,
                    color = Color.White
                )

                Row(
                    horizontalArrangement = Arrangement.spacedBy(4.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    // Standard Refresh Button without spinning/bounce animation
                    IconButton(
                        onClick = { viewModel.triggerCheckAll() },
                        modifier = Modifier.testTag("refresh_all_button")
                    ) {
                        Icon(
                            Icons.Default.Refresh,
                            contentDescription = "Refresh All",
                            tint = Color(0xFFE2E2E6),
                            modifier = Modifier.size(24.dp)
                        )
                    }

                    IconButton(
                        onClick = onSettingsClick,
                        modifier = Modifier.testTag("settings_top_button")
                    ) {
                        Icon(
                            Icons.Default.Settings,
                            contentDescription = "Settings",
                            tint = Color(0xFFE2E2E6),
                            modifier = Modifier.size(24.dp)
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(8.dp))

            // Subtitle Portfolio Header
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(12.dp),
                modifier = Modifier.padding(bottom = 12.dp)
            ) {
                Text(
                    text = "My App Portfolio",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    color = Color.White
                )
                // Auto-sync badge with animated PulsingDot
                Box(
                    modifier = Modifier
                        .background(Color(0xFF34473D), shape = RoundedCornerShape(100.dp))
                        .border(1.dp, Color(0xFFB7F397).copy(alpha = 0.2f), shape = RoundedCornerShape(100.dp))
                        .padding(horizontal = 8.dp, vertical = 4.dp)
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        PulsingDot(color = Color(0xFFB7F397), size = 6.dp)
                        Text(
                            text = "AUTO-SYNC: ON",
                            color = Color(0xFFB7F397),
                            fontSize = 10.sp,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
            }

            // Search Bar Row (Full width)
            OutlinedTextField(
                value = searchQuery,
                onValueChange = { viewModel.updateSearchQuery(it) },
                placeholder = { Text("Search Package Name/App Name", color = Color(0xFF909196)) },
                leadingIcon = { Icon(Icons.Default.Search, contentDescription = null, tint = Color(0xFFC4C6CF)) },
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("search_field")
                    .padding(bottom = 12.dp),
                singleLine = true,
                colors = OutlinedTextFieldDefaults.colors(
                    focusedContainerColor = Color(0xFF212327),
                    unfocusedContainerColor = Color(0xFF212327),
                    focusedBorderColor = Color(0xFFD0E4FF),
                    unfocusedBorderColor = Color(0xFF3C4043),
                    focusedTextColor = Color.White,
                    unfocusedTextColor = Color.White
                ),
                shape = RoundedCornerShape(12.dp)
            )

            // Horizontal scrollable Filter Chips
            val filters = remember { listOf("All", "In Review", "Approved", "Live", "Rejected") }
            LazyRow(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                contentPadding = PaddingValues(bottom = 12.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                items(
                    items = filters,
                    key = { it },
                    contentType = { "filter_chip" }
                ) { filterOption ->
                    val isSelected = selectedFilter.equals(filterOption, ignoreCase = true)
                    val chipBg = if (isSelected) Color(0xFFD0E4FF) else Color(0xFF2D2F33)
                    val chipText = if (isSelected) Color(0xFF00315C) else Color(0xFFC4C6CF)
                    val chipBorder = if (isSelected) Color.Transparent else Color(0xFF44474E)
                    val dotColor = when (filterOption) {
                        "In Review" -> Color(0xFFFBC02D)
                        "Live" -> Color(0xFF34A853)
                        "Approved" -> Color(0xFF4285F4)
                        "Rejected" -> Color(0xFFEA4335)
                        else -> null
                    }

                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(12.dp))
                            .background(chipBg)
                            .border(1.dp, chipBorder, RoundedCornerShape(12.dp))
                            .clickable { viewModel.updateFilter(filterOption) }
                            .padding(horizontal = 14.dp, vertical = 8.dp)
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            if (dotColor != null) {
                                PulsingDot(color = dotColor, size = 6.dp)
                            }
                            Text(
                                text = filterOption,
                                color = chipText,
                                fontSize = 13.sp,
                                fontWeight = FontWeight.Medium
                            )
                        }
                    }
                }
            }

            // Quick Status Info Line
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(bottom = 8.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "Filter: $selectedFilter",
                    fontSize = 12.sp,
                    color = Color.LightGray,
                    fontWeight = FontWeight.SemiBold
                )
                Text(
                    text = "${apps.size} tracked apps (Hold to edit/delete)",
                    fontSize = 12.sp,
                    color = Color.LightGray
                )
            }

            // List of tracked apps
            if (apps.isEmpty()) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .weight(1f),
                    contentAlignment = Alignment.Center
                ) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Icon(
                            Icons.Default.CloudQueue,
                            contentDescription = null,
                            tint = Color.Gray,
                            modifier = Modifier.size(64.dp)
                        )
                        Spacer(modifier = Modifier.height(8.dp))
                        Text(
                            text = "No apps match your filter/search",
                            color = Color.Gray,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
            } else {
                LazyColumn(
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxWidth(),
                    verticalArrangement = Arrangement.spacedBy(12.dp),
                    contentPadding = PaddingValues(bottom = 80.dp)
                ) {
                    items(
                        items = apps,
                        key = { it.packageName },
                        contentType = { "app_card" }
                    ) { app ->
                        val onClick = remember(app.packageName) { { onAppClick(app.packageName) } }
                        val onLongClick = remember(app.packageName) { { selectedAppForMenu = app } }
                        val onCheckNowClick = remember(app.packageName) { { viewModel.triggerManualCheck(app.packageName) } }
                        val onCopyPackageClick = remember(app.packageName) {
                            {
                                clipboardManager.setText(AnnotatedString(app.packageName))
                                scope.launch {
                                    snackbarHostState.showSnackbar("Copied package name!")
                                }
                                Unit
                            }
                        }

                        AppPortfolioCard(
                            app = app,
                            onClick = onClick,
                            onLongClick = onLongClick,
                            onCheckNowClick = onCheckNowClick,
                            onCopyPackageClick = onCopyPackageClick
                        )
                    }
                }
            }
        }

        // Floating Action Button
        FloatingActionButton(
            onClick = onAddAppClick,
            containerColor = Color(0xFFD0E4FF),
            contentColor = Color(0xFF00315C),
            modifier = Modifier
                .align(Alignment.BottomEnd)
                .padding(bottom = 16.dp, end = 16.dp)
                .testTag("add_app_fab")
                .cardShadow(elevation = 8.dp, spotColor = Color(0x80D0E4FF)),
            shape = RoundedCornerShape(18.dp)
        ) {
            Icon(Icons.Default.Add, contentDescription = "Add App", modifier = Modifier.size(28.dp))
        }

        // Snackbar Host
        SnackbarHost(
            hostState = snackbarHostState,
            modifier = Modifier.align(Alignment.BottomCenter)
        )
    }

    // Long Press Options Dialog / Menu
    selectedAppForMenu?.let { app ->
        AlertDialog(
            onDismissRequest = { selectedAppForMenu = null },
            title = {
                Text(
                    text = app.friendlyName,
                    fontWeight = FontWeight.Bold,
                    color = Color.White
                )
            },
            text = {
                Column {
                    Text(
                        text = app.packageName,
                        fontSize = 13.sp,
                        color = Color.LightGray,
                        modifier = Modifier.padding(bottom = 16.dp)
                    )
                    OutlinedButton(
                        onClick = {
                            selectedAppForMenu = null
                            onAppClick(app.packageName)
                        },
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(bottom = 8.dp),
                        colors = ButtonDefaults.outlinedButtonColors(contentColor = Color(0xFFD0E4FF))
                    ) {
                        Icon(Icons.Default.Edit, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(modifier = Modifier.width(8.dp))
                        Text("Chỉnh sửa thông tin app")
                    }

                    Button(
                        onClick = {
                            val targetApp = selectedAppForMenu
                            selectedAppForMenu = null
                            appToDelete = targetApp
                        },
                        modifier = Modifier.fillMaxWidth(),
                        colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF8C1D18), contentColor = Color.White)
                    ) {
                        Icon(Icons.Default.Delete, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(modifier = Modifier.width(8.dp))
                        Text("Xóa khỏi danh sách")
                    }
                }
            },
            confirmButton = {},
            dismissButton = {
                TextButton(onClick = { selectedAppForMenu = null }) {
                    Text("Đóng", color = Color.Gray)
                }
            },
            containerColor = Color(0xFF25282D),
            shape = RoundedCornerShape(20.dp)
        )
    }

    // Confirm Delete Dialog
    appToDelete?.let { app ->
        AlertDialog(
            onDismissRequest = { appToDelete = null },
            title = {
                Text("Xác nhận xóa app", fontWeight = FontWeight.Bold, color = Color.White)
            },
            text = {
                Text(
                    "Bạn có chắc chắn muốn xóa ${app.friendlyName} (${app.packageName}) khỏi danh sách theo dõi?",
                    color = Color.LightGray
                )
            },
            confirmButton = {
                Button(
                    onClick = {
                        viewModel.deleteApp(app)
                        appToDelete = null
                        scope.launch {
                            snackbarHostState.showSnackbar("Đã xóa app ${app.friendlyName}")
                        }
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFB3261E))
                ) {
                    Text("Xóa", fontWeight = FontWeight.Bold)
                }
            },
            dismissButton = {
                TextButton(onClick = { appToDelete = null }) {
                    Text("Hủy", color = Color.Gray)
                }
            },
            containerColor = Color(0xFF25282D),
            shape = RoundedCornerShape(20.dp)
        )
    }
}

@OptIn(ExperimentalFoundationApi::class)
@Composable
fun AppPortfolioCard(
    app: MonitoredApp,
    onClick: () -> Unit,
    onLongClick: () -> Unit,
    onCheckNowClick: () -> Unit,
    onCopyPackageClick: () -> Unit
) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .testTag("app_card_${app.packageName}")
            .cardShadow(elevation = 6.dp)
            .combinedClickable(
                onClick = onClick,
                onLongClick = onLongClick
            ),
        colors = CardDefaults.cardColors(
            containerColor = Color(0xFF212327)
        ),
        border = androidx.compose.foundation.BorderStroke(1.dp, Color(0xFF3C4043)),
        shape = RoundedCornerShape(24.dp)
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.fillMaxWidth()
            ) {
                // Circular Placeholder App Icon
                Box(
                    modifier = Modifier
                        .size(48.dp)
                        .clip(CircleShape)
                        .background(Color(0xFF2D2F33)),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        Icons.Default.Android,
                        contentDescription = "App Icon",
                        tint = Color(0xFFE2E2E6),
                        modifier = Modifier.size(28.dp)
                    )
                }

                Spacer(modifier = Modifier.width(12.dp))

                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = app.friendlyName,
                        fontWeight = FontWeight.Bold,
                        color = Color.White,
                        fontSize = 16.sp,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier.clickable(onClick = onCopyPackageClick)
                    ) {
                        Text(
                            text = app.packageName,
                            fontSize = 12.sp,
                            color = Color(0xFF909196),
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                            modifier = Modifier.weight(1f, fill = false)
                        )
                        Spacer(modifier = Modifier.width(4.dp))
                        Icon(
                            Icons.Default.ContentCopy,
                            contentDescription = "Copy Package Name",
                            tint = Color(0xFF909196),
                            modifier = Modifier.size(12.dp)
                        )
                    }
                }

                // Quick Menu / External Link Icon
                IconButton(onClick = onClick) {
                    Icon(Icons.Default.ChevronRight, contentDescription = "View details", tint = Color.White)
                }
            }

            Spacer(modifier = Modifier.height(12.dp))

            // Status Badge & Details
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                StatusBadge(status = app.status)

                val detailsText = when (app.status) {
                    AppStatus.IN_REVIEW -> "Submit: ${app.submitVersion}"
                    AppStatus.LIVE -> "v${app.currentVersion}"
                    AppStatus.APPROVED -> "Ready • ${app.submitVersion}"
                    AppStatus.REJECTED -> "Rejected • ${app.submitVersion}"
                    AppStatus.DRAFT -> "Draft • v${app.currentVersion}"
                }

                Text(
                    text = detailsText,
                    fontSize = 13.sp,
                    color = Color.LightGray,
                    fontWeight = FontWeight.Medium
                )
            }

            Divider(color = Color(0xFF3C4043), modifier = Modifier.padding(vertical = 12.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                // Tracking Method Indicator
                val methodLabel = if (app.usePlayConsoleApi) "API v2 ⚡" else "Web Scraper v1 🌐"
                Text(
                    text = methodLabel,
                    fontSize = 12.sp,
                    color = Color.Gray,
                    fontWeight = FontWeight.Bold
                )

                // Quick Action Button
                TextButton(
                    onClick = onCheckNowClick,
                    colors = ButtonDefaults.textButtonColors(contentColor = Color(0xFFD0E4FF)),
                    contentPadding = PaddingValues(horizontal = 12.dp, vertical = 0.dp),
                    modifier = Modifier.height(32.dp)
                ) {
                    Icon(Icons.Default.Sync, contentDescription = null, modifier = Modifier.size(14.dp))
                    Spacer(modifier = Modifier.width(4.dp))
                    Text("Check Now", fontSize = 12.sp, fontWeight = FontWeight.Bold)
                }
            }
        }
    }
}

@Composable
fun StatusBadge(status: AppStatus) {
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
            .padding(horizontal = 10.dp, vertical = 6.dp)
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            PulsingDot(color = color, size = 6.dp)
            Text(
                text = label,
                color = color,
                fontSize = 11.sp,
                fontWeight = FontWeight.Bold
            )
        }
    }
}

