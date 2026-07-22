package com.example.ui.add

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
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
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ui.components.ServiceAccountJsonGuideCard
import com.example.ui.components.bounceClick
import com.example.ui.components.cardShadow

@Composable
fun AddAppScreen(
    viewModel: AddAppViewModel,
    onBackClick: () -> Unit,
    onAppAdded: () -> Unit,
    modifier: Modifier = Modifier
) {
    val friendlyName by viewModel.friendlyName.collectAsState()
    val packageName by viewModel.packageName.collectAsState()
    val storeRegion by viewModel.storeRegion.collectAsState()
    val telegramEnabled by viewModel.telegramEnabled.collectAsState()
    val telegramBotChatId by viewModel.telegramBotChatId.collectAsState()
    val slackEnabled by viewModel.slackEnabled.collectAsState()
    val slackWebhookUrl by viewModel.slackWebhookUrl.collectAsState()
    val usePlayConsoleApi by viewModel.usePlayConsoleApi.collectAsState()
    val serviceAccountKeyJson by viewModel.serviceAccountKeyJson.collectAsState()
    val errorMessage by viewModel.errorMessage.collectAsState()

    var regionMenuExpanded by remember { mutableStateOf(false) }

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(Color(0xFF1A1C1E))
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 16.dp)
        ) {
            Spacer(modifier = Modifier.height(12.dp))

            // Custom Header Bar
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                IconButton(
                    onClick = onBackClick,
                    modifier = Modifier.testTag("add_app_back_button")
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
                    text = "Thêm App Theo Dõi",
                    fontWeight = FontWeight.ExtraBold,
                    fontSize = 20.sp,
                    color = Color.White
                )
            }

            Spacer(modifier = Modifier.height(12.dp))

            errorMessage?.let { error ->
                Card(
                    colors = CardDefaults.cardColors(containerColor = Color(0xFF422325)),
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(bottom = 16.dp)
                ) {
                    Text(
                        text = error,
                        color = Color(0xFFFF3B30),
                        modifier = Modifier.padding(12.dp),
                        fontSize = 14.sp,
                        fontWeight = FontWeight.Bold
                    )
                }
            }

            // App details form
            Text(
                text = "Tên App gợi nhớ (Google Play sẽ tự đồng bộ)",
                color = Color.White,
                fontSize = 14.sp,
                fontWeight = FontWeight.Bold,
                modifier = Modifier.padding(bottom = 8.dp)
            )
            OutlinedTextField(
                value = friendlyName,
                onValueChange = { viewModel.updateFriendlyName(it) },
                placeholder = { Text("Customer App Pro", color = Color.Gray) },
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("friendly_name_input")
                    .padding(bottom = 16.dp),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedContainerColor = Color(0xFF212327),
                    unfocusedContainerColor = Color(0xFF212327),
                    focusedBorderColor = Color(0xFFD0E4FF),
                    unfocusedBorderColor = Color(0xFF3C4043),
                    focusedTextColor = Color.White,
                    unfocusedTextColor = Color.White
                ),
                shape = RoundedCornerShape(12.dp),
                singleLine = true
            )

            Text(
                text = "Package Name (VN)",
                color = Color.White,
                fontSize = 14.sp,
                fontWeight = FontWeight.Bold,
                modifier = Modifier.padding(bottom = 8.dp)
            )
            OutlinedTextField(
                value = packageName,
                onValueChange = { viewModel.updatePackageName(it) },
                placeholder = { Text("com.company.customerapp", color = Color.Gray) },
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("package_name_input")
                    .padding(bottom = 16.dp),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedContainerColor = Color(0xFF212327),
                    unfocusedContainerColor = Color(0xFF212327),
                    focusedBorderColor = Color(0xFFD0E4FF),
                    unfocusedBorderColor = Color(0xFF3C4043),
                    focusedTextColor = Color.White,
                    unfocusedTextColor = Color.White
                ),
                shape = RoundedCornerShape(12.dp),
                singleLine = true
            )

            Text(
                text = "Store Region (VN)",
                color = Color.White,
                fontSize = 14.sp,
                fontWeight = FontWeight.Bold,
                modifier = Modifier.padding(bottom = 8.dp)
            )
            Box(modifier = Modifier.padding(bottom = 24.dp)) {
                OutlinedTextField(
                    value = storeRegion,
                    onValueChange = {},
                    readOnly = true,
                    trailingIcon = {
                        IconButton(onClick = { regionMenuExpanded = true }) {
                            Icon(Icons.Default.ArrowDropDown, contentDescription = null, tint = Color.White)
                        }
                    },
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("store_region_dropdown")
                        .clickable { regionMenuExpanded = true },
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

                DropdownMenu(
                    expanded = regionMenuExpanded,
                    onDismissRequest = { regionMenuExpanded = false },
                    modifier = Modifier
                        .fillMaxWidth(0.9f)
                        .background(Color(0xFF212327))
                ) {
                    val regions = listOf("Vietnam (vi_VN)", "United States (en_US)", "Singapore (en_SG)", "Japan (ja_JP)")
                    regions.forEach { region ->
                        DropdownMenuItem(
                            text = { Text(region, color = Color.White) },
                            onClick = {
                                viewModel.updateStoreRegion(region)
                                regionMenuExpanded = false
                            }
                        )
                    }
                }
            }

            // Notification section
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
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Default.Notifications, contentDescription = null, tint = Color(0xFFD0E4FF))
                        Spacer(modifier = Modifier.width(8.dp))
                        Text("Notification Channels", color = Color.White, fontWeight = FontWeight.Bold, fontSize = 16.sp)
                    }

                    Spacer(modifier = Modifier.height(12.dp))

                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Checkbox(
                            checked = telegramEnabled,
                            onCheckedChange = { viewModel.setTelegramEnabled(it) },
                            colors = CheckboxDefaults.colors(
                                checkedColor = Color(0xFFD0E4FF),
                                checkmarkColor = Color(0xFF00315C)
                            )
                        )
                        Text("Telegram Bot", color = Color.White, fontWeight = FontWeight.Medium)
                    }

                    AnimatedVisibility(visible = telegramEnabled) {
                        OutlinedTextField(
                            value = telegramBotChatId,
                            onValueChange = { viewModel.updateTelegramBotChatId(it) },
                            placeholder = { Text("Nhập Chat ID", color = Color.Gray) },
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("telegram_chat_id_input")
                                .padding(horizontal = 12.dp, vertical = 4.dp),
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
                    }

                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Checkbox(
                            checked = slackEnabled,
                            onCheckedChange = { viewModel.setSlackEnabled(it) },
                            colors = CheckboxDefaults.colors(
                                checkedColor = Color(0xFFD0E4FF),
                                checkmarkColor = Color(0xFF00315C)
                            )
                        )
                        Text("Slack Webhook", color = Color.White, fontWeight = FontWeight.Medium)
                    }

                    AnimatedVisibility(visible = slackEnabled) {
                        OutlinedTextField(
                            value = slackWebhookUrl,
                            onValueChange = { viewModel.updateSlackWebhookUrl(it) },
                            placeholder = { Text("Nhập Webhook URL", color = Color.Gray) },
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("slack_webhook_input")
                                .padding(horizontal = 12.dp, vertical = 4.dp),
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
                    }
                }
            }

            // Expansion Section Card
            val terminalRotation by animateFloatAsState(
                targetValue = if (usePlayConsoleApi) 360f else 0f,
                animationSpec = tween(600),
                label = "terminalRot"
            )

            Card(
                colors = CardDefaults.cardColors(containerColor = Color(0xFF212327)),
                border = androidx.compose.foundation.BorderStroke(1.dp, Color(0xFF3C4043)),
                shape = RoundedCornerShape(24.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .cardShadow(elevation = 8.dp)
                    .padding(bottom = 24.dp)
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            Icons.Default.Terminal,
                            contentDescription = null,
                            tint = Color(0xFFFBC02D),
                            modifier = Modifier.rotate(terminalRotation)
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = "Play Console API Integration",
                            color = Color.White,
                            fontWeight = FontWeight.Bold,
                            fontSize = 15.sp
                        )
                    }

                    Spacer(modifier = Modifier.height(12.dp))

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text(
                            text = "Sử dụng API để check chuyên sâu",
                            color = Color.LightGray,
                            fontSize = 13.sp,
                            modifier = Modifier.weight(1f)
                        )
                        Switch(
                            checked = usePlayConsoleApi,
                            onCheckedChange = { viewModel.setUsePlayConsoleApi(it) },
                            colors = SwitchDefaults.colors(
                                checkedThumbColor = Color(0xFFD0E4FF),
                                checkedTrackColor = Color(0xFFD0E4FF).copy(alpha = 0.5f)
                            )
                        )
                    }

                    AnimatedVisibility(visible = usePlayConsoleApi) {
                        Column {
                            Spacer(modifier = Modifier.height(16.dp))

                            // Interactive Service Account JSON Guide
                            ServiceAccountJsonGuideCard(
                                onFillSampleClick = {
                                    val sample = """
                                        {
                                          "type": "service_account",
                                          "project_id": "play-console-monitoring-prod",
                                          "private_key_id": "9f8e7d6c5b4a3f2e1d0c9b8a",
                                          "private_key": "-----BEGIN PRIVATE KEY-----\nMIIEvgIBADANBgkqhkiG9w0BAQEFAASCBKgwggSkAgEAAoIBAQC...\n-----END PRIVATE KEY-----\n",
                                          "client_email": "play-console-bot@play-console-monitoring-prod.iam.gserviceaccount.com",
                                          "client_id": "109876543210987654321",
                                          "auth_uri": "https://accounts.google.com/o/oauth2/auth",
                                          "token_uri": "https://oauth2.googleapis.com/token"
                                        }
                                    """.trimIndent()
                                    viewModel.updateServiceAccountKeyJson(sample)
                                },
                                modifier = Modifier.padding(bottom = 16.dp)
                            )

                            Text(
                                text = "Nội dung File Service Account JSON (Credentials)",
                                color = Color.White,
                                fontSize = 13.sp,
                                fontWeight = FontWeight.Bold,
                                modifier = Modifier.padding(bottom = 6.dp)
                            )
                            OutlinedTextField(
                                value = serviceAccountKeyJson,
                                onValueChange = { viewModel.updateServiceAccountKeyJson(it) },
                                placeholder = { Text("Dán toàn bộ nội dung file JSON tại đây...", color = Color.Gray) },
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(140.dp)
                                    .testTag("service_account_json_input"),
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
                        }
                    }
                }
            }

            // Add app button
            Button(
                onClick = { viewModel.addApp(onAppAdded) },
                colors = ButtonDefaults.buttonColors(
                    containerColor = Color(0xFFD0E4FF),
                    contentColor = Color(0xFF00315C)
                ),
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("add_app_confirm_button")
                    .height(54.dp)
                    .cardShadow(elevation = 8.dp, spotColor = Color(0x80D0E4FF))
            ) {
                Icon(Icons.Default.Add, contentDescription = null, modifier = Modifier.size(20.dp))
                Spacer(modifier = Modifier.width(8.dp))
                Text("Thêm App Theo Dõi", fontSize = 16.sp, fontWeight = FontWeight.Bold)
            }

            Spacer(modifier = Modifier.height(32.dp))
        }
    }
}
