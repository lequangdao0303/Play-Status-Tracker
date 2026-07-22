package com.example.ui.settings

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ui.components.bounceClick
import com.example.ui.components.cardShadow

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SettingsScreen(
    viewModel: SettingsViewModel,
    modifier: Modifier = Modifier
) {
    val pollingInterval by viewModel.pollingInterval.collectAsState()
    val useProxy by viewModel.useProxy.collectAsState()
    val activeKeysCount by viewModel.activeKeysCount.collectAsState()
    val slackTemplate by viewModel.slackTemplate.collectAsState()
    val telegramTemplate by viewModel.telegramTemplate.collectAsState()

    var showIntervalDropdown by remember { mutableStateOf(false) }

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(Color(0xFF1A1C1E))
            .verticalScroll(rememberScrollState())
            .padding(16.dp)
    ) {
        Spacer(modifier = Modifier.height(8.dp))

        Text(
            text = "Integration & Settings",
            style = MaterialTheme.typography.headlineMedium,
            fontWeight = FontWeight.ExtraBold,
            color = Color.White,
            modifier = Modifier.padding(bottom = 20.dp)
        )

        // 1. Scraper & Polling Settings Card
        Text(
            text = "Scraper & Polling Settings",
            color = Color.White,
            fontWeight = FontWeight.Bold,
            fontSize = 16.sp,
            modifier = Modifier.padding(bottom = 12.dp)
        )

        Card(
            colors = CardDefaults.cardColors(containerColor = Color(0xFF212327)),
            border = androidx.compose.foundation.BorderStroke(1.dp, Color(0xFF3C4043)),
            shape = RoundedCornerShape(24.dp),
            modifier = Modifier
                .fillMaxWidth()
                .cardShadow(elevation = 6.dp)
                .padding(bottom = 24.dp)
        ) {
            Column(modifier = Modifier.padding(16.dp)) {
                // Polling Interval Selector
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text("Check Interval (Tần suất quét)", color = Color.White, fontWeight = FontWeight.Bold, fontSize = 14.sp)
                        Text("Recommend: 10 mins (avoid rate limits)", color = Color.LightGray, fontSize = 12.sp)
                    }

                    Box {
                        Button(
                            onClick = { showIntervalDropdown = true },
                            colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF2D2F33)),
                            shape = RoundedCornerShape(12.dp),
                            border = androidx.compose.foundation.BorderStroke(1.dp, Color(0xFF44474E)),
                            contentPadding = PaddingValues(horizontal = 12.dp, vertical = 8.dp),
                            modifier = Modifier.testTag("interval_dropdown_button")
                        ) {
                            Text("$pollingInterval Phút", color = Color.White, fontSize = 13.sp)
                            Icon(Icons.Default.ArrowDropDown, contentDescription = null, tint = Color.White)
                        }

                        DropdownMenu(
                            expanded = showIntervalDropdown,
                            onDismissRequest = { showIntervalDropdown = false },
                            modifier = Modifier.background(Color(0xFF212327))
                        ) {
                            val intervals = listOf(5, 10, 15, 30, 60)
                            intervals.forEach { mins ->
                                DropdownMenuItem(
                                    text = { Text("$mins Phút", color = Color.White) },
                                    onClick = {
                                        viewModel.updatePollingInterval(mins)
                                        showIntervalDropdown = false
                                    }
                                )
                            }
                        }
                    }
                }

                Divider(color = Color(0xFF3C4043), modifier = Modifier.padding(vertical = 12.dp))

                // Proxy switch
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text("Sử dụng Scraper Proxy", color = Color.White, fontWeight = FontWeight.Bold, fontSize = 14.sp)
                        Text("Dùng proxy nếu quét số lượng lớn app", color = Color.LightGray, fontSize = 12.sp)
                    }

                    Switch(
                        checked = useProxy,
                        onCheckedChange = { viewModel.setUseProxy(it) },
                        colors = SwitchDefaults.colors(
                            checkedThumbColor = Color(0xFFD0E4FF),
                            checkedTrackColor = Color(0xFFD0E4FF).copy(alpha = 0.5f)
                        ),
                        modifier = Modifier.testTag("proxy_switch")
                    )
                }
            }
        }

        // 2. Play Console Credentials
        Text(
            text = "Google Play Console Credentials (v2)",
            color = Color.White,
            fontWeight = FontWeight.Bold,
            fontSize = 16.sp,
            modifier = Modifier.padding(bottom = 12.dp)
        )

        Card(
            colors = CardDefaults.cardColors(containerColor = Color(0xFF212327)),
            border = androidx.compose.foundation.BorderStroke(1.dp, Color(0xFF3C4043)),
            shape = RoundedCornerShape(24.dp),
            modifier = Modifier
                .fillMaxWidth()
                .cardShadow(elevation = 6.dp)
                .padding(bottom = 24.dp)
        ) {
            Column(modifier = Modifier.padding(16.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text("API Service Account Keys", color = Color.White, fontWeight = FontWeight.Bold, fontSize = 14.sp)
                    Text("$activeKeysCount Active Keys", color = Color(0xFF34A853), fontWeight = FontWeight.Bold, fontSize = 12.sp)
                }

                Spacer(modifier = Modifier.height(16.dp))

                // Active key items
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Default.VpnKey, contentDescription = null, tint = Color(0xFFFBC02D), modifier = Modifier.size(16.dp))
                        Spacer(modifier = Modifier.width(8.dp))
                        Column {
                            Text("Company-Main-Service.json", color = Color.White, fontSize = 13.sp, fontWeight = FontWeight.SemiBold)
                            Text("Google Play Publisher API • Connected", color = Color.LightGray, fontSize = 11.sp)
                        }
                    }

                    Box(
                        modifier = Modifier
                            .background(Color(0xFF203E33), shape = RoundedCornerShape(4.dp))
                            .padding(horizontal = 6.dp, vertical = 2.dp)
                    ) {
                        Text("Connected 🟢", color = Color(0xFF34C759), fontSize = 10.sp, fontWeight = FontWeight.Bold)
                    }
                }

                Divider(color = Color(0xFF3C4043), modifier = Modifier.padding(vertical = 12.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Default.VpnKey, contentDescription = null, tint = Color(0xFFFBC02D), modifier = Modifier.size(16.dp))
                        Spacer(modifier = Modifier.width(8.dp))
                        Column {
                            Text("Internal-Adhoc-Check.json", color = Color.White, fontSize = 13.sp, fontWeight = FontWeight.SemiBold)
                            Text("Google Play Publisher API • Active", color = Color.LightGray, fontSize = 11.sp)
                        }
                    }

                    Box(
                        modifier = Modifier
                            .background(Color(0xFF203E33), shape = RoundedCornerShape(4.dp))
                            .padding(horizontal = 6.dp, vertical = 2.dp)
                    ) {
                        Text("Connected 🟢", color = Color(0xFF34C759), fontSize = 10.sp, fontWeight = FontWeight.Bold)
                    }
                }

                Spacer(modifier = Modifier.height(16.dp))

                Button(
                    onClick = {},
                    colors = ButtonDefaults.buttonColors(
                        containerColor = Color(0xFFD0E4FF),
                        contentColor = Color(0xFF00315C)
                    ),
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(40.dp)
                        .testTag("upload_json_button")
                        .bounceClick()
                        .cardShadow(elevation = 6.dp)
                ) {
                    Icon(Icons.Default.UploadFile, contentDescription = null, modifier = Modifier.size(16.dp))
                    Spacer(modifier = Modifier.width(8.dp))
                    Text("Upload New Service Account JSON", fontSize = 12.sp, fontWeight = FontWeight.Bold)
                }
            }
        }

        // 3. Webhook Customization Settings Card
        Text(
            text = "Webhook Message Templates",
            color = Color.White,
            fontWeight = FontWeight.Bold,
            fontSize = 16.sp,
            modifier = Modifier.padding(bottom = 12.dp)
        )

        Card(
            colors = CardDefaults.cardColors(containerColor = Color(0xFF212327)),
            border = androidx.compose.foundation.BorderStroke(1.dp, Color(0xFF3C4043)),
            shape = RoundedCornerShape(24.dp),
            modifier = Modifier
                .fillMaxWidth()
                .padding(bottom = 32.dp)
        ) {
            Column(modifier = Modifier.padding(16.dp)) {
                Text(
                    text = "Slack Template Customizer",
                    color = Color.White,
                    fontWeight = FontWeight.Bold,
                    fontSize = 13.sp,
                    modifier = Modifier.padding(bottom = 6.dp)
                )

                OutlinedTextField(
                    value = slackTemplate,
                    onValueChange = { viewModel.updateSlackTemplate(it) },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(80.dp)
                        .testTag("slack_template_input"),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedContainerColor = Color(0xFF1A1C1E),
                        unfocusedContainerColor = Color(0xFF1A1C1E),
                        focusedBorderColor = Color(0xFFD0E4FF),
                        unfocusedBorderColor = Color(0xFF3C4043),
                        focusedTextColor = Color.White,
                        unfocusedTextColor = Color.White
                    ),
                    shape = RoundedCornerShape(12.dp)
                )

                Spacer(modifier = Modifier.height(16.dp))

                Text(
                    text = "Telegram Template Customizer",
                    color = Color.White,
                    fontWeight = FontWeight.Bold,
                    fontSize = 13.sp,
                    modifier = Modifier.padding(bottom = 6.dp)
                )

                OutlinedTextField(
                    value = telegramTemplate,
                    onValueChange = { viewModel.updateTelegramTemplate(it) },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(80.dp)
                        .testTag("telegram_template_input"),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedContainerColor = Color(0xFF1A1C1E),
                        unfocusedContainerColor = Color(0xFF1A1C1E),
                        focusedBorderColor = Color(0xFFD0E4FF),
                        unfocusedBorderColor = Color(0xFF3C4043),
                        focusedTextColor = Color.White,
                        unfocusedTextColor = Color.White
                    ),
                    shape = RoundedCornerShape(12.dp)
                )

                Spacer(modifier = Modifier.height(12.dp))

                // Variables instruction box
                Box(
                    modifier = Modifier
                        .background(Color(0xFF1A1C1E), shape = RoundedCornerShape(12.dp))
                        .border(1.dp, Color(0xFF3C4043), shape = RoundedCornerShape(12.dp))
                        .padding(12.dp)
                        .fillMaxWidth()
                ) {
                    Column {
                        Text(
                            text = "Supported Placeholders:",
                            color = Color(0xFFFBC02D),
                            fontWeight = FontWeight.Bold,
                            fontSize = 12.sp
                        )
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = "{app_name} - Tên ứng dụng\n{package_name} - Package Name\n{version} - Số phiên bản mới nhất\n{status} - Trạng thái duyệt (LIVE, IN_REVIEW...)\n{store_url} - Link Play Store công khai",
                            color = Color.LightGray,
                            fontSize = 11.sp,
                            lineHeight = 16.sp
                        )
                    }
                }
            }
        }
    }
}
