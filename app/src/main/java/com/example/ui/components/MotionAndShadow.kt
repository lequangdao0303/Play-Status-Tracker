package com.example.ui.components

import androidx.compose.animation.*
import androidx.compose.animation.core.*
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.draw.scale
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

/**
 * Click effect modifier that scales down on press with spring physics
 * and optional custom shadow elevation adjustment.
 */
@Composable
fun Modifier.bounceClick(
    scaleDown: Float = 0.95f,
    onClick: (() -> Unit)? = null
): Modifier {
    val interactionSource = remember { MutableInteractionSource() }
    val isPressed by interactionSource.collectIsPressedAsState()

    val scale by animateFloatAsState(
        targetValue = if (isPressed) scaleDown else 1f,
        animationSpec = spring(
            dampingRatio = Spring.DampingRatioMediumBouncy,
            stiffness = Spring.StiffnessLow
        ),
        label = "bounceScale"
    )

    return this
        .graphicsLayer {
            scaleX = scale
            scaleY = scale
        }
        .then(
            if (onClick != null) {
                Modifier.clickable(
                    interactionSource = interactionSource,
                    indication = ripple(bounded = true, color = Color(0xFFD0E4FF)),
                    onClick = onClick
                )
            } else {
                Modifier
            }
        )
}

/**
 * Custom modern shadow modifier with elevation and subtle glow color
 */
fun Modifier.cardShadow(
    elevation: Dp = 8.dp,
    shape: RoundedCornerShape = RoundedCornerShape(24.dp),
    spotColor: Color = Color(0x40000000),
    ambientColor: Color = Color(0x20000000)
): Modifier = this.shadow(
    elevation = elevation,
    shape = shape,
    clip = false,
    ambientColor = ambientColor,
    spotColor = spotColor
)

/**
 * Animated Pulsing Dot for Live / Active Status Badges
 */
@Composable
fun PulsingDot(
    color: Color = Color(0xFF34A853),
    size: Dp = 8.dp,
    modifier: Modifier = Modifier
) {
    val infiniteTransition = rememberInfiniteTransition(label = "pulseTransition")
    
    val scale by infiniteTransition.animateFloat(
        initialValue = 1f,
        targetValue = 1.4f,
        animationSpec = infiniteRepeatable(
            animation = tween(1000, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "dotScale"
    )

    val alpha by infiniteTransition.animateFloat(
        initialValue = 1f,
        targetValue = 0.4f,
        animationSpec = infiniteRepeatable(
            animation = tween(1000, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "dotAlpha"
    )

    Box(
        contentAlignment = Alignment.Center,
        modifier = modifier.size(size * 1.5f)
    ) {
        // Outer pulsing ring with deferred state reads in graphicsLayer
        Box(
            modifier = Modifier
                .size(size)
                .graphicsLayer {
                    scaleX = scale
                    scaleY = scale
                    this.alpha = alpha
                }
                .background(color.copy(alpha = 0.4f), shape = CircleShape)
        )
        // Core dot
        Box(
            modifier = Modifier
                .size(size)
                .background(color, shape = CircleShape)
        )
    }
}

/**
 * Rotating Sync/Refresh Icon for active background syncing or manual refresh clicks
 */
@Composable
fun RotatingSyncIcon(
    isSyncing: Boolean,
    tint: Color = Color(0xFFE2E2E6),
    modifier: Modifier = Modifier
) {
    val infiniteTransition = rememberInfiniteTransition(label = "syncRotationTransition")
    val rotation by infiniteTransition.animateFloat(
        initialValue = 0f,
        targetValue = 360f,
        animationSpec = infiniteRepeatable(
            animation = tween(1200, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "rotationVal"
    )

    Icon(
        imageVector = Icons.Default.Refresh,
        contentDescription = "Syncing",
        tint = tint,
        modifier = modifier.rotate(if (isSyncing) rotation else 0f)
    )
}

/**
 * Detailed Guide Card for Google Play Console Service Account JSON
 */
@Composable
fun ServiceAccountJsonGuideCard(
    onFillSampleClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    var expanded by remember { mutableStateOf(false) }
    val clipboardManager = LocalClipboardManager.current
    var copied by remember { mutableStateOf(false) }

    val sampleJson = """
        {
          "type": "service_account",
          "project_id": "your-play-console-project",
          "private_key_id": "a1b2c3d4e5f6...",
          "private_key": "-----BEGIN PRIVATE KEY-----\nMIIEvgIBADANBgkqhkiG9w0BAQEFAASCBKgwggSkAgEAAoIBAQC...\n-----END PRIVATE KEY-----\n",
          "client_email": "play-console-bot@your-project.iam.gserviceaccount.com",
          "client_id": "10987654321",
          "auth_uri": "https://accounts.google.com/o/oauth2/auth",
          "token_uri": "https://oauth2.googleapis.com/token"
        }
    """.trimIndent()

    Card(
        colors = CardDefaults.cardColors(containerColor = Color(0xFF1E2430)),
        border = androidx.compose.foundation.BorderStroke(1.dp, Color(0xFF334155)),
        shape = RoundedCornerShape(20.dp),
        modifier = modifier
            .fillMaxWidth()
            .cardShadow(elevation = 6.dp, spotColor = Color(0x60000000))
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable { expanded = !expanded }
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                    modifier = Modifier.weight(1f)
                ) {
                    Box(
                        modifier = Modifier
                            .size(36.dp)
                            .background(Color(0xFF3B82F6).copy(alpha = 0.2f), CircleShape),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Default.HelpOutline,
                            contentDescription = null,
                            tint = Color(0xFF60A5FA),
                            modifier = Modifier.size(20.dp)
                        )
                    }

                    Column {
                        Text(
                            text = "📖 Hướng Dẫn Lấy File Service Account JSON",
                            color = Color.White,
                            fontWeight = FontWeight.Bold,
                            fontSize = 14.sp
                        )
                        Text(
                            text = if (expanded) "Thu gọn hướng dẫn" else "Bấm để xem 4 bước kết nối API Play Console",
                            color = Color(0xFF94A3B8),
                            fontSize = 12.sp
                        )
                    }
                }

                IconButton(onClick = { expanded = !expanded }) {
                    Icon(
                        imageVector = if (expanded) Icons.Default.ExpandLess else Icons.Default.ExpandMore,
                        contentDescription = "Toggle Guide",
                        tint = Color.White
                    )
                }
            }

            AnimatedVisibility(
                visible = expanded,
                enter = fadeIn() + expandVertically(),
                exit = fadeOut() + shrinkVertically()
            ) {
                Column(modifier = Modifier.padding(top = 16.dp)) {
                    Divider(color = Color(0xFF334155), modifier = Modifier.padding(bottom = 12.dp))

                    Text(
                        text = "💡 TẠI SAO CẦN FILE JSON SERVICE ACCOUNT?",
                        color = Color(0xFFFBBF24),
                        fontWeight = FontWeight.Bold,
                        fontSize = 12.sp,
                        modifier = Modifier.padding(bottom = 6.dp)
                    )
                    Text(
                        text = "Play Console API v2 yêu cầu xác thực bằng Service Account. File JSON chứa khóa private key giúp hệ thống tự động kiểm tra chính xác trạng thái In Review / Live / Rejected từ Google mà không bị chặn captcha.",
                        color = Color(0xFFCBD5E1),
                        fontSize = 12.sp,
                        lineHeight = 18.sp,
                        modifier = Modifier.padding(bottom = 16.dp)
                    )

                    // Step 1
                    GuideStepItem(
                        stepNumber = "1",
                        title = "Tạo Service Account (Google Cloud Console)",
                        description = "Truy cập console.cloud.google.com > Chọn dự án > IAM & Admin > Service Accounts > Bấm 'Create Service Account', đặt tên (vd: play-status-checker) và bấm Create."
                    )

                    // Step 2
                    GuideStepItem(
                        stepNumber = "2",
                        title = "Tạo & Tải Key JSON về máy",
                        description = "Trong Service Account vừa tạo, chọn tab 'Keys' > 'Add Key' > 'Create new key' > Chọn định dạng JSON > Bấm Create. File .json sẽ tự động tải xuống máy bạn."
                    )

                    // Step 3
                    GuideStepItem(
                        stepNumber = "3",
                        title = "Cấp quyền trong Google Play Console",
                        description = "Vào play.google.com/console > Users & permissions > Invite new user > Nhập email Service Account (dạng ...@...iam.gserviceaccount.com) > Chọn quyền 'View app information' (Chỉ đọc)."
                    )

                    // Step 4
                    GuideStepItem(
                        stepNumber = "4",
                        title = "Copy & Dán nội dung JSON vào ứng dụng",
                        description = "Mở file .json đã tải bằng Notepad/VS Code, copy toàn bộ văn bản từ dấu { đến } và dán vào ô bên dưới."
                    )

                    Spacer(modifier = Modifier.height(12.dp))

                    // Sample Action Buttons Box
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        OutlinedButton(
                            onClick = {
                                clipboardManager.setText(AnnotatedString(sampleJson))
                                copied = true
                            },
                            colors = ButtonDefaults.outlinedButtonColors(contentColor = Color(0xFF60A5FA)),
                            border = androidx.compose.foundation.BorderStroke(1.dp, Color(0xFF3B82F6)),
                            shape = RoundedCornerShape(10.dp),
                            modifier = Modifier.weight(1f)
                        ) {
                            Icon(Icons.Default.ContentCopy, contentDescription = null, modifier = Modifier.size(14.dp))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(if (copied) "Đã copy mẫu!" else "Copy mẫu JSON", fontSize = 11.sp, fontWeight = FontWeight.Bold)
                        }

                        Button(
                            onClick = onFillSampleClick,
                            colors = ButtonDefaults.buttonColors(
                                containerColor = Color(0xFF3B82F6),
                                contentColor = Color.White
                            ),
                            shape = RoundedCornerShape(10.dp),
                            modifier = Modifier.weight(1f)
                        ) {
                            Icon(Icons.Default.AutoFixHigh, contentDescription = null, modifier = Modifier.size(14.dp))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text("Dán JSON Mẫu Thử", fontSize = 11.sp, fontWeight = FontWeight.Bold)
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun GuideStepItem(
    stepNumber: String,
    title: String,
    description: String
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(bottom = 12.dp),
        horizontalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        Box(
            modifier = Modifier
                .size(24.dp)
                .background(Color(0xFF3B82F6), CircleShape),
            contentAlignment = Alignment.Center
        ) {
            Text(
                text = stepNumber,
                color = Color.White,
                fontWeight = FontWeight.Bold,
                fontSize = 12.sp
            )
        }

        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = title,
                color = Color.White,
                fontWeight = FontWeight.Bold,
                fontSize = 13.sp
            )
            Text(
                text = description,
                color = Color(0xFF94A3B8),
                fontSize = 11.sp,
                lineHeight = 16.sp
            )
        }
    }
}
