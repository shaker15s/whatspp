package com.example.ui

import androidx.compose.animation.*
import androidx.compose.animation.core.*
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.scale
import androidx.compose.material3.TabRowDefaults.tabIndicatorOffset
import androidx.compose.runtime.getValue
import androidx.compose.runtime.setValue
import androidx.compose.foundation.*
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material.icons.outlined.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.blur
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import com.example.data.CallLog
import com.example.data.ChatMessage
import com.example.data.ChatSession
import com.example.ui.theme.*
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import androidx.activity.result.contract.ActivityResultContracts

// --- Glassmorphic Modifier ---
@Composable
fun Modifier.glassPanel(cornerRadius: Float = 24f): Modifier = this.drawBehind {
    drawRoundRect(
        color = Color(0x33201F1F),
        size = size,
        cornerRadius = androidx.compose.ui.geometry.CornerRadius(cornerRadius, cornerRadius)
    )
}

// ==========================================
// 1. LOGIN SCREEN
// ==========================================
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun LoginScreen(
    viewModel: ChatViewModel,
    onLoginSuccess: () -> Unit,
    onNavigateToEmailLogin: () -> Unit
) {
    val phoneNumber by viewModel.phoneNumber.collectAsState()
    val otpSent by viewModel.otpSent.collectAsState()
    val error by viewModel.loginError.collectAsState()
    val context = LocalContext.current

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Background)
    ) {
        // Atmospheric Ambient Backgrounds
        Box(
            modifier = Modifier
                .fillMaxSize()
                .drawBehind {
                    drawCircle(
                        brush = Brush.radialGradient(
                            colors = listOf(Primary.copy(alpha = 0.12f), Color.Transparent),
                            center = Offset(0f, 0f),
                            radius = size.width
                        )
                    )
                    drawCircle(
                        brush = Brush.radialGradient(
                            colors = listOf(Secondary.copy(alpha = 0.12f), Color.Transparent),
                            center = Offset(size.width, size.height),
                            radius = size.width
                        )
                    )
                }
        )

        Column(
            modifier = Modifier
                .fillMaxSize()
                .statusBarsPadding()
                .navigationBarsPadding()
                .padding(24.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = androidx.compose.foundation.layout.Arrangement.SpaceBetween
        ) {
            Spacer(modifier = Modifier.height(32.dp))

            // Brand Header
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = androidx.compose.foundation.layout.Arrangement.spacedBy(16.dp)
            ) {
                // Animated floating logo
                val infiniteTransition = rememberInfiniteTransition(label = "floating")
                val floatAnim by infiniteTransition.animateFloat(
                    initialValue = 0f,
                    targetValue = -15f,
                    animationSpec = infiniteRepeatable(
                        animation = tween(2500, easing = EaseInOutSine),
                        repeatMode = RepeatMode.Reverse
                    ),
                    label = "logo_float"
                )

                Box(
                    modifier = Modifier
                        .offset(y = floatAnim.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .size(96.dp)
                            .clip(RoundedCornerShape(28.dp))
                            .background(Primary)
                            .testTag("app_logo"),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Filled.Chat,
                            contentDescription = "Chat Logo",
                            tint = OnPrimary,
                            modifier = Modifier.size(48.dp)
                        )
                    }

                    // Pulsing green connected indicator
                    Box(
                        modifier = Modifier
                            .size(24.dp)
                            .align(Alignment.BottomEnd)
                            .offset(x = 4.dp, y = 4.dp)
                            .clip(CircleShape)
                            .background(Background)
                            .padding(4.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        val pulseTransition = rememberInfiniteTransition(label = "pulse")
                        val scale by pulseTransition.animateFloat(
                            initialValue = 1f,
                            targetValue = 1.3f,
                            animationSpec = infiniteRepeatable(
                                animation = tween(1000, easing = EaseInOutSine),
                                repeatMode = RepeatMode.Reverse
                            ),
                            label = "pulse_scale"
                        )
                        Box(
                            modifier = Modifier
                                .size(10.dp)
                                .clip(CircleShape)
                                .background(Secondary)
                                .align(Alignment.Center)
                        )
                    }
                }

                Text(
                    text = "مرحباً بك مجدداً",
                    color = OnBackground,
                    style = MaterialTheme.typography.headlineMedium,
                    fontWeight = FontWeight.Bold,
                    textAlign = TextAlign.Center,
                    modifier = Modifier.padding(top = 16.dp)
                )

                Text(
                    text = "يرجى التحقق من رقم هاتفك لمتابعة المحادثات بلمسة من الأناقة.",
                    color = OnSurfaceVariant,
                    style = MaterialTheme.typography.bodyMedium,
                    textAlign = TextAlign.Center,
                    modifier = Modifier.widthIn(max = 280.dp)
                )
            }

            // Login glass card
            Surface(
                modifier = Modifier
                    .fillMaxWidth()
                    .wrapContentHeight()
                    .testTag("login_card"),
                shape = RoundedCornerShape(32.dp),
                color = SurfaceContainer.copy(alpha = 0.7f),
                border = BorderStroke(1.dp, OutlineVariant.copy(alpha = 0.3f))
            ) {
                Column(
                    modifier = Modifier.padding(24.dp),
                    verticalArrangement = androidx.compose.foundation.layout.Arrangement.spacedBy(20.dp)
                ) {
                    // Country Picker Row
                    OutlinedTextField(
                        value = "الولايات المتحدة الأمريكية (+1)",
                        onValueChange = {},
                        readOnly = true,
                        label = { Text("الدولة") },
                        trailingIcon = { Icon(Icons.Default.ArrowDropDown, contentDescription = "dropdown", tint = Primary) },
                        modifier = Modifier.fillMaxWidth(),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = Primary,
                            unfocusedBorderColor = OutlineVariant.copy(alpha = 0.5f),
                            focusedLabelColor = Primary,
                            unfocusedLabelColor = OnSurfaceVariant
                        )
                    )

                    // Phone Number Input
                    OutlinedTextField(
                        value = phoneNumber,
                        onValueChange = { viewModel.setPhoneNumber(it) },
                        label = { Text("رقم الهاتف") },
                        placeholder = { Text("أدخل رقم هاتفك") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone),
                        prefix = { Text("+1   ", color = OnSurface) },
                        modifier = Modifier.fillMaxWidth(),
                        isError = error != null,
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = Primary,
                            unfocusedBorderColor = OutlineVariant.copy(alpha = 0.5f),
                            focusedLabelColor = Primary,
                            unfocusedLabelColor = OnSurfaceVariant
                        )
                    )

                    if (error != null) {
                        Text(
                            text = error ?: "",
                            color = Error,
                            style = MaterialTheme.typography.labelMedium,
                            modifier = Modifier.padding(horizontal = 4.dp)
                        )
                    }

                    // Send OTP Button
                    Button(
                        onClick = { viewModel.sendOTP() },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(56.dp)
                            .testTag("send_otp_button"),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = Primary,
                            contentColor = OnPrimary
                        ),
                        shape = RoundedCornerShape(28.dp)
                    ) {
                        if (otpSent) {
                            CircularProgressIndicator(color = OnPrimary, modifier = Modifier.size(24.dp))
                        } else {
                            Row(
                                horizontalArrangement = androidx.compose.foundation.layout.Arrangement.spacedBy(8.dp, Alignment.CenterHorizontally),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text("إرسال رمز التحقق", fontWeight = FontWeight.Bold, fontSize = 16.sp)
                                Icon(Icons.Default.ArrowForward, contentDescription = "Go")
                            }
                        }
                    }

                    Text(
                        text = "بالاستمرار، أنت توافق على شروط الخدمة وسياسة الخصوصية الخاصة بنا.",
                        color = OnSurfaceVariant,
                        style = MaterialTheme.typography.labelSmall,
                        textAlign = TextAlign.Center,
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            }

            // Use email instead
            OutlinedButton(
                onClick = onNavigateToEmailLogin,
                modifier = Modifier
                    .wrapContentWidth()
                    .height(48.dp)
                    .testTag("use_email_button"),
                border = BorderStroke(1.dp, OutlineVariant.copy(alpha = 0.3f)),
                shape = RoundedCornerShape(24.dp),
                colors = ButtonDefaults.outlinedButtonColors(contentColor = OnSurface)
            ) {
                Text("استخدام البريد الإلكتروني بدلاً من ذلك", fontSize = 14.sp)
            }
        }
    }
}

// ==========================================
// 2. CHATS / MESSAGES LIST SCREEN
// ==========================================
@Composable
fun ChatsScreen(
    viewModel: ChatViewModel,
    onSessionSelected: (ChatSession) -> Unit,
    onNavigateToUpdates: () -> Unit,
    onNavigateToMedia: () -> Unit,
    onNavigateToSettings: () -> Unit
) {
    val sessions by viewModel.sessions.collectAsState()
    var searchQuery by remember { mutableStateOf("") }
    var showMenu by remember { mutableStateOf(false) }

    val userHasStatus by viewModel.userHasStatus.collectAsState()
    val userStatusImageUrl by viewModel.userStatusImageUrl.collectAsState()
    val profileAvatar by viewModel.userProfileAvatar.collectAsState()
    var showAddStatusDialog by remember { mutableStateOf(false) }
    var showMyStatusViewDialog by remember { mutableStateOf(false) }

    CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
        Scaffold(
            modifier = Modifier.fillMaxSize(),
            containerColor = Background,
            topBar = {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(Surface.copy(alpha = 0.7f))
                        .statusBarsPadding()
                        .padding(horizontal = 16.dp, vertical = 8.dp),
                    verticalArrangement = androidx.compose.foundation.layout.Arrangement.spacedBy(12.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = androidx.compose.foundation.layout.Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        IconButton(onClick = { showMenu = true }) {
                            Icon(Icons.Default.Menu, contentDescription = "Menu", tint = Primary)
                            DropdownMenu(expanded = showMenu, onDismissRequest = { showMenu = false }) {
                                DropdownMenuItem(
                                    text = { Text("مجموعة جديدة") },
                                    onClick = { showMenu = false }
                                )
                                DropdownMenuItem(
                                    text = { Text("الأجهزة المرتبطة") },
                                    onClick = { showMenu = false }
                                )
                                DropdownMenuItem(
                                    text = { Text("الرسائل المميزة بنجمة") },
                                    onClick = { showMenu = false }
                                )
                                DropdownMenuItem(
                                    text = { Text("تسجيل الخروج") },
                                    onClick = {
                                        showMenu = false
                                        viewModel.logout()
                                    }
                                )
                            }
                        }

                        Text(
                            text = "المحادثات",
                            style = MaterialTheme.typography.titleLarge,
                            fontWeight = FontWeight.Bold,
                            color = Primary
                        )

                        IconButton(onClick = { /* Search Trigger */ }) {
                            Icon(Icons.Default.Search, contentDescription = "Search", tint = Primary)
                        }
                    }

                    // Search Pill Input
                    OutlinedTextField(
                        value = searchQuery,
                        onValueChange = { searchQuery = it },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(50.dp)
                            .testTag("search_bar"),
                        placeholder = { Text("بحث عن دردشات أو جهات اتصال...", fontSize = 14.sp) },
                        prefix = { Icon(Icons.Default.Search, contentDescription = null, tint = OnSurfaceVariant, modifier = Modifier.padding(end = 8.dp)) },
                        singleLine = true,
                        shape = RoundedCornerShape(25.dp),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedContainerColor = SurfaceContainerLow,
                            unfocusedContainerColor = SurfaceContainerLow,
                            focusedBorderColor = Primary.copy(alpha = 0.5f),
                            unfocusedBorderColor = Color.Transparent,
                            focusedPlaceholderColor = OnSurfaceVariant,
                            unfocusedPlaceholderColor = OnSurfaceVariant
                        )
                    )
                }
            },
            bottomBar = {
                BottomNavBar(
                    selectedTab = "chats",
                    onChatsSelected = {},
                    onUpdatesSelected = onNavigateToUpdates,
                    onMediaSelected = onNavigateToMedia,
                    onSettingsSelected = onNavigateToSettings
                )
            },
            floatingActionButton = {
                FloatingActionButton(
                    onClick = { /* Start new Chat */ },
                    containerColor = Primary,
                    contentColor = OnPrimary,
                    shape = RoundedCornerShape(16.dp),
                    modifier = Modifier.padding(bottom = 16.dp)
                ) {
                    Icon(Icons.Default.Chat, contentDescription = "New Chat", modifier = Modifier.size(28.dp))
                }
            }
        ) { paddingValues ->
            LazyColumn(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(paddingValues),
                verticalArrangement = androidx.compose.foundation.layout.Arrangement.spacedBy(8.dp)
            ) {
                // Stories / Status Row
                item {
                    Column(modifier = Modifier.fillMaxWidth().padding(vertical = 12.dp)) {
                        Text(
                            text = "الحالات الأخيرة",
                            color = OnSurfaceVariant,
                            style = MaterialTheme.typography.labelMedium,
                            modifier = Modifier.padding(horizontal = 16.dp, vertical = 4.dp)
                        )

                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .horizontalScroll(rememberScrollState())
                                .padding(horizontal = 16.dp),
                            horizontalArrangement = androidx.compose.foundation.layout.Arrangement.spacedBy(16.dp)
                        ) {
                            // My Status Add Card
                            Column(
                                horizontalAlignment = Alignment.CenterHorizontally,
                                verticalArrangement = androidx.compose.foundation.layout.Arrangement.spacedBy(4.dp),
                                modifier = Modifier.clickable {
                                    if (userHasStatus) {
                                        showMyStatusViewDialog = true
                                    } else {
                                        showAddStatusDialog = true
                                    }
                                }
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(60.dp)
                                        .drawBehind {
                                            drawCircle(
                                                color = if (userHasStatus) Secondary else Primary,
                                                style = Stroke(
                                                    width = 2.dp.toPx(),
                                                    pathEffect = if (userHasStatus) null else androidx.compose.ui.graphics.PathEffect.dashPathEffect(
                                                        floatArrayOf(10f, 10f), 0f
                                                    )
                                                )
                                            )
                                        }
                                        .padding(4.dp),
                                    contentAlignment = Alignment.Center
                                ) {
                                    if (userHasStatus) {
                                        AsyncImage(
                                            model = userStatusImageUrl,
                                            contentDescription = null,
                                            contentScale = ContentScale.Crop,
                                            modifier = Modifier
                                                .fillMaxSize()
                                                .clip(CircleShape)
                                        )
                                    } else {
                                        Icon(Icons.Default.Add, contentDescription = "Add Status", tint = Primary)
                                    }
                                }
                                Text("حالتي", color = OnSurface, fontSize = 11.sp, fontWeight = if (userHasStatus) FontWeight.Bold else FontWeight.Normal)
                            }

                            // Dynamic statuses populated from sessions that have statuses
                            sessions.filter { it.hasStatus }.forEach { session ->
                                Column(
                                    horizontalAlignment = Alignment.CenterHorizontally,
                                    verticalArrangement = androidx.compose.foundation.layout.Arrangement.spacedBy(4.dp)
                                ) {
                                    Box(
                                        modifier = Modifier
                                            .size(60.dp)
                                            .drawBehind {
                                                drawCircle(
                                                    color = Primary,
                                                    style = Stroke(width = 2.dp.toPx())
                                                )
                                            }
                                            .padding(4.dp)
                                    ) {
                                        AsyncImage(
                                            model = session.statusImageUrl,
                                            contentDescription = null,
                                            contentScale = ContentScale.Crop,
                                            modifier = Modifier
                                                .fillMaxSize()
                                                .clip(CircleShape)
                                        )
                                    }
                                    Text(session.name, color = OnSurface, fontSize = 11.sp, maxLines = 1, overflow = TextOverflow.Ellipsis, modifier = Modifier.width(60.dp), textAlign = TextAlign.Center)
                                }
                            }
                        }
                    }
                }

                // Chat rows filtered by search query
                val filteredSessions = sessions.filter {
                    it.name.contains(searchQuery, ignoreCase = true) ||
                    it.lastMessage.contains(searchQuery, ignoreCase = true)
                }

                items(filteredSessions, key = { it.id }) { session ->
                    ChatRowItem(session = session, onClick = { onSessionSelected(session) })
                }

                item {
                    Spacer(modifier = Modifier.height(80.dp))
                }
            }

            if (showAddStatusDialog) {
                AddStatusDialog(
                    onDismiss = { showAddStatusDialog = false },
                    onSave = { imageUrl ->
                        viewModel.updateUserStatus(hasStatus = true, url = imageUrl)
                        showAddStatusDialog = false
                    }
                )
            }

            if (showMyStatusViewDialog) {
                MyStatusViewDialog(
                    imageUrl = userStatusImageUrl,
                    onDismiss = { showMyStatusViewDialog = false },
                    onDelete = {
                        viewModel.updateUserStatus(hasStatus = false, url = "")
                        showMyStatusViewDialog = false
                    }
                )
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AddStatusDialog(
    onDismiss: () -> Unit,
    onSave: (String) -> Unit
) {
    var imageUrl by remember { mutableStateOf("") }
    
    val presetStatuses = listOf(
        "https://images.unsplash.com/photo-1507525428034-b723cf961d3e?auto=format&fit=crop&w=500&q=80",
        "https://images.unsplash.com/photo-1470071459604-3b5ec3a7fe05?auto=format&fit=crop&w=500&q=80",
        "https://images.unsplash.com/photo-1502082553048-f009c37129b9?auto=format&fit=crop&w=500&q=80",
        "https://images.unsplash.com/photo-1518709268805-4e9042af9f23?auto=format&fit=crop&w=500&q=80",
        "https://images.unsplash.com/photo-1534447677768-be436bb09401?auto=format&fit=crop&w=500&q=80"
    )

    if (imageUrl.isEmpty()) {
        imageUrl = presetStatuses.first()
    }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Text(
                "إضافة حالة جديدة",
                fontWeight = FontWeight.Bold,
                color = Primary,
                modifier = Modifier.fillMaxWidth(),
                textAlign = TextAlign.Center
            )
        },
        text = {
            Column(
                modifier = Modifier.fillMaxWidth(),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = androidx.compose.foundation.layout.Arrangement.spacedBy(16.dp)
            ) {
                Box(
                    modifier = Modifier
                        .size(140.dp)
                        .clip(RoundedCornerShape(16.dp))
                        .border(2.dp, Primary, RoundedCornerShape(16.dp))
                ) {
                    AsyncImage(
                        model = imageUrl,
                        contentDescription = null,
                        contentScale = ContentScale.Crop,
                        modifier = Modifier.fillMaxSize()
                    )
                }

                Text(
                    "اختر خلفية ملونة لحالتك اليوم:",
                    fontSize = 12.sp,
                    color = OnSurfaceVariant
                )

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = androidx.compose.foundation.layout.Arrangement.spacedBy(8.dp, Alignment.CenterHorizontally)
                ) {
                    presetStatuses.forEach { url ->
                        AsyncImage(
                            model = url,
                            contentDescription = null,
                            contentScale = ContentScale.Crop,
                            modifier = Modifier
                                .size(44.dp)
                                .clip(RoundedCornerShape(8.dp))
                                .border(
                                    width = if (imageUrl == url) 2.dp else 1.dp,
                                    color = if (imageUrl == url) Primary else Color.Gray.copy(alpha = 0.5f),
                                    shape = RoundedCornerShape(8.dp)
                                )
                                .clickable { imageUrl = url }
                        )
                    }
                }

                OutlinedTextField(
                    value = imageUrl,
                    onValueChange = { imageUrl = it },
                    label = { Text("أو الصق رابط صورة مخصص") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth(),
                    textStyle = androidx.compose.ui.text.TextStyle(fontSize = 11.sp),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = Primary,
                        unfocusedBorderColor = OutlineVariant.copy(alpha = 0.5f)
                    )
                )
            }
        },
        confirmButton = {
            Button(
                onClick = { if (imageUrl.isNotBlank()) onSave(imageUrl) },
                colors = ButtonDefaults.buttonColors(containerColor = Primary),
                shape = RoundedCornerShape(20.dp)
            ) {
                Text("نشر الآن", color = OnPrimary)
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("إلغاء", color = OnSurfaceVariant)
            }
        },
        containerColor = SurfaceContainer
    )
}

@Composable
fun MyStatusViewDialog(
    imageUrl: String,
    onDismiss: () -> Unit,
    onDelete: () -> Unit
) {
    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Text(
                "حالتك النشطة 🟢",
                fontWeight = FontWeight.Bold,
                color = Primary,
                modifier = Modifier.fillMaxWidth(),
                textAlign = TextAlign.Center
            )
        },
        text = {
            Column(
                modifier = Modifier.fillMaxWidth(),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = androidx.compose.foundation.layout.Arrangement.spacedBy(16.dp)
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(260.dp)
                        .clip(RoundedCornerShape(24.dp))
                ) {
                    AsyncImage(
                        model = imageUrl,
                        contentDescription = null,
                        contentScale = ContentScale.Crop,
                        modifier = Modifier.fillMaxSize()
                    )
                }
            }
        },
        confirmButton = {
            Button(
                onClick = onDelete,
                colors = ButtonDefaults.buttonColors(containerColor = Error),
                shape = RoundedCornerShape(20.dp)
            ) {
                Text("حذف الحالة", color = OnError)
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("إغلاق", color = OnSurfaceVariant)
            }
        },
        containerColor = SurfaceContainer
    )
}

@Composable
fun ChatRowItem(session: ChatSession, onClick: () -> Unit) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
            .padding(horizontal = 16.dp, vertical = 12.dp)
            .testTag("chat_row_${session.id}"),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = androidx.compose.foundation.layout.Arrangement.spacedBy(16.dp)
    ) {
        // Avatar with Online dot indicator
        Box(modifier = Modifier.size(56.dp)) {
            AsyncImage(
                model = session.avatarUrl,
                contentDescription = session.name,
                contentScale = ContentScale.Crop,
                modifier = Modifier
                    .fillMaxSize()
                    .clip(CircleShape)
                    .border(1.5.dp, Primary.copy(alpha = 0.3f), CircleShape)
            )

            if (session.isOnline) {
                Box(
                    modifier = Modifier
                        .size(14.dp)
                        .clip(CircleShape)
                        .background(Background)
                        .padding(2.dp)
                        .align(Alignment.BottomEnd)
                ) {
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .clip(CircleShape)
                            .background(Primary)
                    )
                }
            }
        }

        // Details
        Column(
            modifier = Modifier.weight(1f),
            verticalArrangement = androidx.compose.foundation.layout.Arrangement.spacedBy(4.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = androidx.compose.foundation.layout.Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = session.name,
                    color = OnSurface,
                    fontWeight = FontWeight.Bold,
                    fontSize = 16.sp,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )

                Text(
                    text = formatMessageTime(session.lastMessageTime),
                    color = if (session.unreadCount > 0) Primary else OnSurfaceVariant,
                    fontSize = 11.sp,
                    fontWeight = if (session.unreadCount > 0) FontWeight.Bold else FontWeight.Normal
                )
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = androidx.compose.foundation.layout.Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = session.lastMessage,
                    color = OnSurfaceVariant,
                    fontSize = 13.sp,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.weight(1f)
                )

                if (session.unreadCount > 0) {
                    Box(
                        modifier = Modifier
                            .size(20.dp)
                            .clip(CircleShape)
                            .background(Primary),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = session.unreadCount.toString(),
                            color = OnPrimary,
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
            }
        }
    }
}

// ==========================================
// 3. CHAT DETAIL SCREEN
// ==========================================
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ChatDetailScreen(
    viewModel: ChatViewModel,
    session: ChatSession,
    onBack: () -> Unit,
    onNavigateToLocation: () -> Unit,
    onNavigateToAudioCall: () -> Unit,
    onNavigateToVideoCall: () -> Unit
) {
    val messages by viewModel.currentSessionMessages.collectAsState()
    var inputMessage by remember { mutableStateOf("") }
    var showAttachmentMenu by remember { mutableStateOf(false) }
    var showStickerKeyboard by remember { mutableStateOf(false) }
    val isRecording by viewModel.isVoiceRecording.collectAsState()
    val scope = rememberCoroutineScope()

    // Trigger local DB load for this session
    LaunchedEffect(session.id) {
        viewModel.selectSession(session.id)
    }

    CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
        Scaffold(
            modifier = Modifier.fillMaxSize(),
            containerColor = Background,
            topBar = {
                TopAppBar(
                    colors = TopAppBarDefaults.topAppBarColors(
                        containerColor = Surface.copy(alpha = 0.7f),
                    ),
                    title = {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = androidx.compose.foundation.layout.Arrangement.spacedBy(12.dp)
                        ) {
                            Box(modifier = Modifier.size(40.dp)) {
                                AsyncImage(
                                    model = session.avatarUrl,
                                    contentDescription = null,
                                    contentScale = ContentScale.Crop,
                                    modifier = Modifier
                                        .fillMaxSize()
                                        .clip(CircleShape)
                                )
                                if (session.isOnline) {
                                    Box(
                                        modifier = Modifier
                                            .size(10.dp)
                                            .clip(CircleShape)
                                            .background(Background)
                                            .padding(1.5.dp)
                                            .align(Alignment.BottomEnd)
                                    ) {
                                        Box(
                                            modifier = Modifier
                                                .fillMaxSize()
                                                .clip(CircleShape)
                                                .background(Primary)
                                        )
                                    }
                                }
                            }

                            val wsStatus by viewModel.webSocketStatus.collectAsState()
                            val geminiTyping by viewModel.isGeminiTyping.collectAsState()

                            Column {
                                Text(session.name, color = OnSurface, fontWeight = FontWeight.Bold, fontSize = 16.sp)
                                Text(
                                    text = when (session.id) {
                                        "global_websocket_chat" -> wsStatus
                                        "gemini_ai" -> if (geminiTyping) "يكتب الآن..." else "متصل (جاهز للإجابة) 🤖"
                                        else -> if (session.isOnline) "متصل الآن" else "نشط منذ فترة"
                                    },
                                    color = if (session.isOnline || geminiTyping || wsStatus.contains("🟢")) Primary else OnSurfaceVariant,
                                    fontSize = 11.sp
                                )
                            }
                        }
                    },
                    navigationIcon = {
                        IconButton(onClick = onBack) {
                            Icon(Icons.Default.ArrowBack, contentDescription = "Back", tint = Primary)
                        }
                    },
                    actions = {
                        IconButton(onClick = onNavigateToVideoCall) {
                            Icon(Icons.Default.Videocam, contentDescription = "Video Call", tint = Primary)
                        }
                        IconButton(onClick = onNavigateToAudioCall) {
                            Icon(Icons.Default.Call, contentDescription = "Call", tint = Primary)
                        }
                        IconButton(onClick = { /* More choices */ }) {
                            Icon(Icons.Default.MoreVert, contentDescription = "More", tint = Primary)
                        }
                    }
                )
            },
            bottomBar = {
                // Interactive bottom message input panel
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .navigationBarsPadding()
                        .background(Surface.copy(alpha = 0.7f))
                        .padding(horizontal = 8.dp, vertical = 6.dp)
                ) {
                    // Pre-defined shared location and contact share quick mock rows
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(bottom = 6.dp),
                        horizontalArrangement = androidx.compose.foundation.layout.Arrangement.spacedBy(8.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        OutlinedButton(
                            onClick = onNavigateToLocation,
                            modifier = Modifier.weight(1f),
                            shape = RoundedCornerShape(16.dp),
                            border = BorderStroke(1.dp, Primary.copy(alpha = 0.2f)),
                            colors = ButtonDefaults.outlinedButtonColors(contentColor = Primary)
                        ) {
                            Icon(Icons.Default.LocationOn, contentDescription = null, modifier = Modifier.size(16.dp))
                            Spacer(modifier = Modifier.width(4.dp))
                            Text("📍 إرسال الموقع", fontSize = 12.sp)
                        }

                        OutlinedButton(
                            onClick = {
                                viewModel.sendMessage(
                                    text = "👤 بطاقة جهة اتصال: سارة منصور",
                                    type = "CONTACT",
                                    contactName = "سارة منصور",
                                    contactPhone = "+966 50 123 4567"
                                )
                            },
                            modifier = Modifier.weight(1f),
                            shape = RoundedCornerShape(16.dp),
                            border = BorderStroke(1.dp, Primary.copy(alpha = 0.2f)),
                            colors = ButtonDefaults.outlinedButtonColors(contentColor = Primary)
                        ) {
                            Icon(Icons.Default.Person, contentDescription = null, modifier = Modifier.size(16.dp))
                            Spacer(modifier = Modifier.width(4.dp))
                            Text("👤 مشاركة جهة اتصال", fontSize = 12.sp)
                        }
                    }

                    // Main input row
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = androidx.compose.foundation.layout.Arrangement.spacedBy(8.dp)
                    ) {
                        IconButton(onClick = { showStickerKeyboard = !showStickerKeyboard }) {
                            Icon(Icons.Default.SentimentSatisfied, contentDescription = "Emoji", tint = if (showStickerKeyboard) Primary else OnSurfaceVariant)
                        }

                        // Text input field
                        OutlinedTextField(
                            value = inputMessage,
                            onValueChange = { inputMessage = it },
                            placeholder = { Text("رسالة...", fontSize = 14.sp) },
                            modifier = Modifier
                                .weight(1f)
                                .heightIn(max = 120.dp),
                            singleLine = false,
                            shape = RoundedCornerShape(24.dp),
                            colors = OutlinedTextFieldDefaults.colors(
                                focusedContainerColor = SurfaceContainerHighest.copy(alpha = 0.4f),
                                unfocusedContainerColor = SurfaceContainerHighest.copy(alpha = 0.4f),
                                focusedBorderColor = Primary.copy(alpha = 0.5f),
                                unfocusedBorderColor = OutlineVariant.copy(alpha = 0.3f),
                                focusedTextColor = OnSurface,
                                unfocusedTextColor = OnSurface
                            ),
                            trailingIcon = {
                                IconButton(onClick = { showAttachmentMenu = !showAttachmentMenu }) {
                                    Icon(
                                        imageVector = Icons.Default.AttachFile,
                                        contentDescription = "Attach",
                                        tint = if (showAttachmentMenu) Primary else OnSurfaceVariant
                                    )
                                }
                            }
                        )

                        // Send / Mic Button
                        IconButton(
                            onClick = {
                                if (inputMessage.isNotBlank()) {
                                    viewModel.sendMessage(inputMessage)
                                    inputMessage = ""
                                } else {
                                    viewModel.toggleVoiceRecording()
                                }
                            },
                            modifier = Modifier
                                .size(48.dp)
                                .clip(CircleShape)
                                .background(if (isRecording) ErrorContainer else Primary)
                                .testTag("message_action_button")
                        ) {
                            Icon(
                                imageVector = if (inputMessage.isNotBlank()) Icons.Default.Send else if (isRecording) Icons.Default.Stop else Icons.Default.Mic,
                                contentDescription = "Send",
                                tint = if (isRecording) OnErrorContainer else OnPrimary
                            )
                        }
                    }

                    if (showStickerKeyboard) {
                        Spacer(modifier = Modifier.height(8.dp))
                        Surface(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(165.dp),
                            color = SurfaceContainerHigh,
                            shape = RoundedCornerShape(16.dp, 16.dp, 0.dp, 0.dp)
                        ) {
                            Column(modifier = Modifier.padding(12.dp)) {
                                Text("ملصقات مميزة 🎨", color = Primary, fontWeight = FontWeight.Bold, fontSize = 13.sp, modifier = Modifier.padding(bottom = 8.dp))
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .horizontalScroll(rememberScrollState()),
                                    horizontalArrangement = androidx.compose.foundation.layout.Arrangement.spacedBy(12.dp)
                                ) {
                                    val stickers = listOf(
                                        "https://images.unsplash.com/photo-1514888286974-6c03e2ca1dba?w=120&auto=format&fit=crop&q=60",
                                        "https://images.unsplash.com/photo-1543466835-00a7907e9de1?w=120&auto=format&fit=crop&q=60",
                                        "https://images.unsplash.com/photo-1564349683136-77e08dba1ef7?w=120&auto=format&fit=crop&q=60",
                                        "https://images.unsplash.com/photo-1509909756405-be0199881695?w=120&auto=format&fit=crop&q=60"
                                    )
                                    stickers.forEach { stickerUrl ->
                                        AsyncImage(
                                            model = stickerUrl,
                                            contentDescription = "Sticker Option",
                                            contentScale = ContentScale.Crop,
                                            modifier = Modifier
                                                .size(75.dp)
                                                .clip(RoundedCornerShape(8.dp))
                                                .clickable {
                                                    viewModel.sendMessage("", "STICKER", mediaUrl = stickerUrl)
                                                    showStickerKeyboard = false
                                                }
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }
        ) { paddingValues ->
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(paddingValues)
            ) {
                // Messages List
                LazyColumn(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(horizontal = 16.dp),
                    verticalArrangement = androidx.compose.foundation.layout.Arrangement.spacedBy(8.dp)
                ) {
                    item {
                        Box(modifier = Modifier.fillMaxWidth().padding(vertical = 12.dp), contentAlignment = Alignment.Center) {
                            Text("اليوم", style = MaterialTheme.typography.labelSmall, color = OnSurfaceVariant, modifier = Modifier.background(SurfaceContainerHigh, RoundedCornerShape(12.dp)).padding(horizontal = 12.dp, vertical = 4.dp))
                        }
                    }

                    items(messages) { message ->
                        ChatBubbleItem(message = message)
                    }

                    item {
                        val geminiTyping by viewModel.isGeminiTyping.collectAsState()
                        if (geminiTyping) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(vertical = 8.dp),
                                horizontalArrangement = androidx.compose.foundation.layout.Arrangement.Start
                            ) {
                                Text(
                                    text = "جاري التفكير والكتابة... 🤖✍️",
                                    color = Primary,
                                    fontSize = 12.sp,
                                    fontWeight = FontWeight.Bold,
                                    modifier = Modifier.animateContentSize()
                                )
                            }
                        } else if (session.id == "alex_rivera" && messages.isNotEmpty() && messages.last().isFromMe) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(vertical = 8.dp),
                                horizontalArrangement = androidx.compose.foundation.layout.Arrangement.Start
                            ) {
                                Text(
                                    text = "أليكس يكتب الآن...",
                                    color = Primary,
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.Bold,
                                    modifier = Modifier.animateContentSize()
                                )
                            }
                        }
                        Spacer(modifier = Modifier.height(16.dp))
                    }
                }

                // Attachment Menu Sheet Overlay
                if (showAttachmentMenu) {
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .background(Color.Black.copy(alpha = 0.4f))
                            .clickable { showAttachmentMenu = false }
                    ) {
                        Surface(
                            modifier = Modifier
                                .fillMaxWidth()
                                .align(Alignment.BottomCenter)
                                .padding(16.dp)
                                .testTag("attachment_menu"),
                            shape = RoundedCornerShape(24.dp),
                            color = SurfaceContainerHigh,
                            tonalElevation = 8.dp
                        ) {
                            Column(
                                modifier = Modifier.padding(24.dp),
                                verticalArrangement = androidx.compose.foundation.layout.Arrangement.spacedBy(16.dp)
                            ) {
                                Text("إرسال مرفق", color = Primary, fontWeight = FontWeight.Bold, style = MaterialTheme.typography.titleMedium)
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = androidx.compose.foundation.layout.Arrangement.SpaceAround
                                ) {
                                    AttachmentIconItem(icon = Icons.Default.Description, label = "مستند", color = Color(0xFF1E88E5)) {
                                        showAttachmentMenu = false
                                        viewModel.sendMessage("📁 مستند: Q3 Financial Report.pdf", "TEXT")
                                    }
                                    AttachmentIconItem(icon = Icons.Default.PhotoLibrary, label = "معرض", color = Color(0xFF8E24AA)) {
                                        showAttachmentMenu = false
                                        viewModel.sendMessage(
                                            text = "Check out these renders for the landing page background.",
                                            type = "IMAGE",
                                            mediaUrl = "https://lh3.googleusercontent.com/aida-public/AB6AXuBEowk4i5KLL38MnvxCVPyC62v505xhUE3peEKibtjiPm7HTGzPvTpG74Kgmn-zSlNffK929plKQYNiMfKSy7GJwPxhkSlJgZpCyY5eQX70G--GVSQrjwPg_MV_CU5x4SBlmhyXrdy9pE4WBFcR82m5uZRcQ_RbF65wHuS2CXtQB-4qRp2ZwYNVWJgpGXMJu0GHJzEwuJ5YIHmUiBA8q3BevhqY98ZaPF5snadu2oyFwDlBlJnxEo2yYbO_QhpYKsp1cuRK-2I_M2A"
                                        )
                                    }
                                    AttachmentIconItem(icon = Icons.Default.LocationOn, label = "الموقع", color = Color(0xFFF4511E)) {
                                        showAttachmentMenu = false
                                        onNavigateToLocation()
                                    }
                                    AttachmentIconItem(icon = Icons.Default.Person, label = "جهة اتصال", color = Color(0xFFD81B60)) {
                                        showAttachmentMenu = false
                                        viewModel.sendMessage(
                                            text = "👤 بطاقة جهة اتصال: سارة منصور",
                                            type = "CONTACT",
                                            contactName = "سارة منصور",
                                            contactPhone = "+966 50 123 4567"
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun AttachmentIconItem(icon: androidx.compose.ui.graphics.vector.ImageVector, label: String, color: Color, onClick: () -> Unit) {
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = androidx.compose.foundation.layout.Arrangement.spacedBy(8.dp),
        modifier = Modifier.clickable(onClick = onClick)
    ) {
        Box(
            modifier = Modifier
                .size(56.dp)
                .clip(CircleShape)
                .background(color.copy(alpha = 0.15f)),
            contentAlignment = Alignment.Center
        ) {
            Icon(icon, contentDescription = label, tint = color, modifier = Modifier.size(28.dp))
        }
        Text(label, color = OnSurface, fontSize = 12.sp)
    }
}

@Composable
fun ChatBubbleItem(message: ChatMessage) {
    val bubbleShape = if (message.isFromMe) {
        RoundedCornerShape(16.dp, 16.dp, 4.dp, 16.dp)
    } else {
        RoundedCornerShape(16.dp, 16.dp, 16.dp, 4.dp)
    }

    val alignment = if (message.isFromMe) Alignment.End else Alignment.Start
    val bubbleColor = if (message.isFromMe) PrimaryContainer else SurfaceContainerHigh
    val textColor = if (message.isFromMe) OnPrimaryContainer else OnSurface

    var showReactions by remember { mutableStateOf(false) }
    var selectedReaction by remember { mutableStateOf<String?>(null) }

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 8.dp),
        horizontalAlignment = alignment
    ) {
        Box(contentAlignment = if (message.isFromMe) Alignment.BottomEnd else Alignment.BottomStart) {
            Surface(
                shape = bubbleShape,
                color = bubbleColor,
                tonalElevation = 2.dp,
                modifier = Modifier
                    .widthIn(max = 280.dp)
                    .androidx.compose.ui.input.pointer.pointerInput(Unit) {
                        androidx.compose.foundation.gestures.detectTapGestures(
                            onLongPress = { showReactions = true }
                        )
                    }
                    .testTag(if (message.isFromMe) "sent_bubble" else "received_bubble")
            ) {
                Column(modifier = Modifier.padding(12.dp)) {
                // Different Render Layouts based on Message types
                when (message.messageType) {
                    "IMAGE" -> {
                        AsyncImage(
                            model = message.mediaUrl,
                            contentDescription = "Image preview",
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(160.dp)
                                .clip(RoundedCornerShape(12.dp)),
                            contentScale = ContentScale.Crop
                        )
                        Spacer(modifier = Modifier.height(8.dp))
                        Text(message.messageText, color = textColor, fontSize = 14.sp)
                    }

                    "STICKER" -> {
                        AsyncImage(
                            model = message.mediaUrl,
                            contentDescription = "Sticker",
                            modifier = Modifier
                                .size(110.dp)
                                .clip(RoundedCornerShape(12.dp))
                                .align(Alignment.CenterHorizontally),
                            contentScale = ContentScale.Fit
                        )
                    }

                    "VOICE" -> {
                        var isPlaying by remember { mutableStateOf(false) }
                        var playProgress by remember { mutableStateOf(0f) }

                        LaunchedEffect(isPlaying) {
                            if (isPlaying) {
                                val totalSteps = 120
                                val stepTime = 100L
                                for (step in 1..totalSteps) {
                                    if (!isPlaying) break
                                    kotlinx.coroutines.delay(stepTime)
                                    playProgress = step.toFloat() / totalSteps
                                }
                                isPlaying = false
                                playProgress = 0f
                            }
                        }

                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = androidx.compose.foundation.layout.Arrangement.spacedBy(8.dp)
                        ) {
                            IconButton(
                                onClick = { isPlaying = !isPlaying },
                                modifier = Modifier
                                    .size(36.dp)
                                    .clip(CircleShape)
                                    .background(Primary.copy(alpha = 0.2f))
                            ) {
                                Icon(
                                    imageVector = if (isPlaying) Icons.Default.Pause else Icons.Default.PlayArrow,
                                    contentDescription = "Play/Pause",
                                    tint = Primary
                                )
                            }

                            // Waveform simulator lines with progress coloring
                            Row(
                                modifier = Modifier.weight(1f),
                                horizontalArrangement = androidx.compose.foundation.layout.Arrangement.spacedBy(2.dp)
                            ) {
                                repeat(14) { index ->
                                    val height = listOf(12, 24, 18, 28, 14, 20, 8, 26, 16, 22, 10, 18, 14, 6)[index]
                                    val isPlayed = (index.toFloat() / 14f) < playProgress
                                    Box(
                                        modifier = Modifier
                                            .width(3.dp)
                                            .height(height.dp)
                                            .clip(RoundedCornerShape(1.5.dp))
                                            .background(if (isPlayed) Primary else OutlineVariant.copy(alpha = 0.6f))
                                    )
                                }
                            }

                            Text(
                                text = if (isPlaying) {
                                    val totalSec = 12
                                    val currentSec = (playProgress * totalSec).toInt()
                                    "0:${String.format("%02d", currentSec)}"
                                } else {
                                    message.voiceDuration ?: "0:12"
                                },
                                color = textColor,
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }

                    "LOCATION" -> {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = androidx.compose.foundation.layout.Arrangement.spacedBy(8.dp)
                        ) {
                            Icon(Icons.Default.LocationOn, contentDescription = "Location", tint = Primary, modifier = Modifier.size(36.dp))
                            Column {
                                Text("الموقع المشترك", fontWeight = FontWeight.Bold, color = Primary, fontSize = 14.sp)
                                Text(message.locationName ?: "موقع مجهول", color = textColor, fontSize = 12.sp)
                            }
                        }
                    }

                    "CONTACT" -> {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = androidx.compose.foundation.layout.Arrangement.spacedBy(12.dp)
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(40.dp)
                                    .clip(CircleShape)
                                    .background(Primary.copy(alpha = 0.15f)),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(Icons.Default.Person, contentDescription = null, tint = Primary)
                            }
                            Column {
                                Text(message.contactName ?: "جهة اتصال", fontWeight = FontWeight.Bold, color = textColor, fontSize = 14.sp)
                                Text(message.contactPhone ?: "", color = OnSurfaceVariant, fontSize = 12.sp)
                            }
                        }
                    }

                    else -> {
                        Text(message.messageText, color = textColor, fontSize = 14.sp)
                    }
                }

                Spacer(modifier = Modifier.height(4.dp))

                // Time and read/sent ticks row
                Row(
                    modifier = Modifier.align(Alignment.End),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = androidx.compose.foundation.layout.Arrangement.spacedBy(4.dp)
                ) {
                    Text(
                        text = formatMessageTime(message.timestamp),
                        color = OnSurfaceVariant,
                        fontSize = 10.sp
                    )

                    if (message.isFromMe) {
                        Icon(
                            imageVector = Icons.Default.DoneAll,
                            contentDescription = "Read status",
                            tint = if (message.status == "READ") Primary else OnSurfaceVariant,
                            modifier = Modifier.size(14.dp)
                        )
                    }
                }
            } // end of Column
        } // end of Surface

        if (selectedReaction != null) {
            Box(
                modifier = Modifier
                    .offset(y = 12.dp, x = if (message.isFromMe) (-12).dp else 12.dp)
                    .background(SurfaceContainerHigh, CircleShape)
                    .border(1.dp, OutlineVariant.copy(alpha = 0.4f), CircleShape)
                    .padding(horizontal = 6.dp, vertical = 2.dp)
            ) {
                Text(selectedReaction!!, fontSize = 11.sp)
            }
        }

        if (showReactions) {
            androidx.compose.ui.window.Popup(
                alignment = Alignment.TopCenter,
                onDismissRequest = { showReactions = false }
            ) {
                Row(
                    modifier = Modifier
                        .background(SurfaceContainerHighest.copy(alpha = 0.95f), RoundedCornerShape(24.dp))
                        .border(1.dp, Primary.copy(alpha = 0.3f), RoundedCornerShape(24.dp))
                        .padding(horizontal = 8.dp, vertical = 6.dp),
                    horizontalArrangement = androidx.compose.foundation.layout.Arrangement.spacedBy(10.dp)
                ) {
                    val emojis = listOf("👍", "❤️", "😂", "😮", "😢", "🙏")
                    emojis.forEach { emoji ->
                        Text(
                            text = emoji,
                            fontSize = 18.sp,
                            modifier = Modifier
                                .clickable {
                                    selectedReaction = if (selectedReaction == emoji) null else emoji
                                    showReactions = false
                                }
                                .padding(horizontal = 4.dp)
                        )
                    }
                }
            }
        }
    } // end of Box
} // end of Column
} // end of ChatBubbleItem

// ==========================================
// 4. MEDIA GALLERY SCREEN
// ==========================================
@Composable
fun MediaGalleryScreen(
    viewModel: ChatViewModel,
    onNavigateToChats: () -> Unit,
    onNavigateToUpdates: () -> Unit,
    onNavigateToSettings: () -> Unit
) {
    var selectedTab by remember { mutableStateOf("photos") }

    CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
        Scaffold(
            modifier = Modifier.fillMaxSize(),
            containerColor = Background,
            topBar = {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(Surface.copy(alpha = 0.7f))
                        .statusBarsPadding()
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 16.dp, vertical = 8.dp),
                        horizontalArrangement = androidx.compose.foundation.layout.Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        IconButton(onClick = onNavigateToChats) {
                            Icon(Icons.Default.ArrowBack, contentDescription = "Back", tint = Primary)
                        }

                        Text("الوسائط والمستندات", style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold, color = Primary)

                        IconButton(onClick = {}) {
                            Icon(Icons.Default.MoreVert, contentDescription = null, tint = Primary)
                        }
                    }

                    // Tabs (Photos, Videos, Documents)
                    TabRow(
                        selectedTabIndex = when (selectedTab) {
                            "photos" -> 0
                            "videos" -> 1
                            else -> 2
                        },
                        containerColor = Color.Transparent,
                        contentColor = Primary,
                        indicator = { tabPositions ->
                            TabRowDefaults.SecondaryIndicator(
                                Modifier.tabIndicatorOffset(tabPositions[when (selectedTab) {
                                    "photos" -> 0
                                    "videos" -> 1
                                    else -> 2
                                }]),
                                color = Primary
                            )
                        }
                    ) {
                        Tab(
                            selected = selectedTab == "photos",
                            onClick = { selectedTab = "photos" },
                            text = { Text("الصور", fontWeight = FontWeight.Bold) }
                        )
                        Tab(
                            selected = selectedTab == "videos",
                            onClick = { selectedTab = "videos" },
                            text = { Text("الفيديوهات", fontWeight = FontWeight.Bold) }
                        )
                        Tab(
                            selected = selectedTab == "docs",
                            onClick = { selectedTab = "docs" },
                            text = { Text("المستندات", fontWeight = FontWeight.Bold) }
                        )
                    }
                }
            },
            bottomBar = {
                BottomNavBar(
                    selectedTab = "media",
                    onChatsSelected = onNavigateToChats,
                    onUpdatesSelected = onNavigateToUpdates,
                    onMediaSelected = {},
                    onSettingsSelected = onNavigateToSettings
                )
            }
        ) { paddingValues ->
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(paddingValues)
            ) {
                when (selectedTab) {
                    "photos" -> {
                        // Media Gallery Photo Grids
                        val mockPhotos = listOf(
                            "https://lh3.googleusercontent.com/aida-public/AB6AXuDIonRHFQgdJ7Tzikkw7_GfybRGLwW1mhHqcrAPEsOE8FseQdNIHKBJjv5j4oCRMCr4k72bS_STAAZ1l0I269P0jzH6d5nbUFj32zTBjgmDoJjgru9L0tuwWI3YfQ3ivKuw9qppzHPpVsLCaF-msDHdJ_xGYqLXdD8A5Y7cgZvXKHag7vw7QprBmYdLRJm0SxFOuJPaGlPyv8GhaEoK-Ojmw6AWppq2FUeBYADstHc7cg_IxvYyxjOIoywxHckJqa6Rw8fOak_n3W4",
                            "https://lh3.googleusercontent.com/aida-public/AB6AXuBCkGVCC-C5UyLrGWYjhrjHBiABkx55RqCoJE4ysVj4OdZJusZxYzgI6hFq78hx1xT9qgk_7F6wZpQkJ2yTZrBN01Z0JAxAp5gg9bYRzfKVSXbiIOMAGO9CsazPx3NoKK9FqHt4ZBM8EGj2Tkc1lQNBQr7_qxXpw5Qc5H9Ee6qCN-RjMXV2RgtuYyhJIRNJZbKgSDO1j74K5Mg-2WD0-MdPAN9bENx5KOkv6ZQnxMVBgJm9XF3lZIyt5OUkcy53--Q1Qy4PlyI95S0",
                            "https://lh3.googleusercontent.com/aida-public/AB6AXuDNO2UVGQ3vgNgh9adhuAoVn265y24Xi9FUGq5gKIWE3XG09AT3JnqhONKjNizF8nXYMq2on9-vWoGXP8SWrnpv5NpI0eCq71efO_ejuDYdPsTRNE9FOaO31xhIm-C6cAUMroL7dDDtfKnaJGY2_nsiLgls-DzKOwnwr6E67m9EItzACgrnu47Hf_hnYXNofXCEHj-nuN5djMqXw41ymVCh0W74CY09w402RO3xp8rKJK6m3Us3x05JAK6UYnrJKaLPapjB7TvCHkY",
                            "https://lh3.googleusercontent.com/aida-public/AB6AXuBYepG02hYb26lvzltc1T3l8-K3FbWpcddUft3q22nLs6qLG_STxCzkXJMYhTI1S0c_-KYHHJYqNcuYK6WWByOkfhpa8UfrpjMj0ItP7hn1qVib087uB4xVcQsJGe5y-weJXQKcVSvdsKmDo6GIvgZZvC4PB97EJZK9l0f_FSW7Bo8q_Msl0AXMqBPZCU4rmEd9w8cM17Rt9DzqQt5qqY4n-EEeZeTQmc9Nhsh3scIr04Ka6Pm2OZ-gC8RbhG74hz1OK8XgLWklYZI",
                            "https://lh3.googleusercontent.com/aida-public/AB6AXuCefZKwtxm0_rYCWwB3kRKG2UsiFvxlvfdBjkLNeVuCds_KPRlSpt8S7rEUCjv2wYwKm15zsiMVszEookdlp017XnTdJjocmNFDD7CPRq3BGVEHltC4RhbACHMTUMpM9HzI_fgMkU8h_K090uVcDdaoMBGVFgEAKWSUb2ddJaGWOqgB_LLDNLVQ_ibhlnOxIA9DTRsUui0F8F6wVzNUEHeBJXaQ_Wh2fn9qVmy1z7xniJjGglN3DbkuTGPoyFlgSB8xHe91LaJAgvo",
                            "https://lh3.googleusercontent.com/aida-public/AB6AXuBA2qs8o--NnleUWMRVxQp67R8mY37fuPUzjX7Gtkv9vGye51FHxELCh2iTJXEVLrKDZqRzk7eelU16AqYdC5CH5AqwodPYgWhXIlMgLwt7Gp4n15BHvC5Jk0330dvPeq-h42M0yAv7SYuQs3Ln4XLlucHCBI9RF0judEuQ-GGdTPG9UKXKfQje3kZYWgplGVhkx1vVRG5LmBS2MihxiH4o4UqbieOA3RBW1j_3PZ8_qz_r0dStNQeoT7J98_qOWX4Sabs2F9GQqnQ",
                            "https://lh3.googleusercontent.com/aida-public/AB6AXuAVwh58Bdixb1u1XFVEMvYZOd2Bk53PkOt5qH3vXMLrHhLET_qtfkjMeAUUpRNsag1nObgqSLMuB1QzsX1GOdOyu604CwA7UWo28CHbmfK_VYIKHDlCgsRgswdKwab0dm2HWufJYcuL7ydsjhzcvTf3P_GdQJo5nakbXyDyF_dd4TahM_en9g5lw2ylH-lF7yWbP-JWWxWX7_cMWwQBokHXSZgd5XErO6e3gjNRRAzAxWMH0bagXcidwsOHsibxdvp4oMsRRgBOK5g",
                            "https://lh3.googleusercontent.com/aida-public/AB6AXuAds9FePBw1yUVqTYcKGeagPcStiSiWocDMc9XifNUfBnlGKm_E4cU5Nc8WaL5HP8oUEdBUvbuwjfD59x7QpWe60V8E_tgQbiQXdGpnVKJzl9IQb5RMPZOwx9DbvdXfxl8MWZTqvfCmFdugSCFM7IHWbYwjuBHYdjB53BAn8WTEXJFTmBWWhTV8RL1QDduGj_lEdZB7dos1oNNUE6J1ZKhxioWwB8yeASnAkO2eKZG0YnVpJD3XQNCbPrVOiJ0lJO2YMOTYM27Nq_w",
                            "https://lh3.googleusercontent.com/aida-public/AB6AXuCA-dthWudAUOdIMHMFon_Nbikhtq-O5P7rw3OvtGao_hxhng7cN24-41wfqFA-qXZVRPl0GbmH6YG4_JCoG0rKYpE47vaMCZAAPpuxdZ7Xtx0J3vuffTRj4j_5rVgP-0NWc-DK_hpp_MzPMNNZOTrc3FmhFqfhFWu0vA9DQXX4gMnM_MjC-li3QP2d_Wuq2d2jgfj-tfK_kErEofGF93DnG8nxWjQtG8A4Hxt_UGhwxdDs3mkhXkVq10fk8F7uoypwZJ16Ufs2DNA"
                        )
                        LazyVerticalGrid(
                            columns = GridCells.Fixed(3),
                            modifier = Modifier.fillMaxSize().padding(2.dp),
                            horizontalArrangement = androidx.compose.foundation.layout.Arrangement.spacedBy(2.dp),
                            verticalArrangement = androidx.compose.foundation.layout.Arrangement.spacedBy(2.dp)
                        ) {
                            items(mockPhotos) { photo ->
                                AsyncImage(
                                    model = photo,
                                    contentDescription = null,
                                    contentScale = ContentScale.Crop,
                                    modifier = Modifier
                                        .aspectRatio(1f)
                                        .testTag("gallery_photo")
                                )
                            }
                        }
                    }

                    "videos" -> {
                        // Mock video feed list with durations
                        val mockVideos = listOf(
                            Pair("https://lh3.googleusercontent.com/aida-public/AB6AXuDNO2UVGQ3vgNgh9adhuAoVn265y24Xi9FUGq5gKIWE3XG09AT3JnqhONKjNizF8nXYMq2on9-vWoGXP8SWrnpv5NpI0eCq71efO_ejuDYdPsTRNE9FOaO31xhIm-C6cAUMroL7dDDtfKnaJGY2_nsiLgls-DzKOwnwr6E67m9EItzACgrnu47Hf_hnYXNofXCEHj-nuN5djMqXw41ymVCh0W74CY09w402RO3xp8rKJK6m3Us3x05JAK6UYnrJKaLPapjB7TvCHkY", "0:42"),
                            Pair("https://lh3.googleusercontent.com/aida-public/AB6AXuDoHZjwVKU6sqljqQE2xNr5WWz8ZqFxtOicKUFS8trDsvOgfRgmV3PsNVvjVBF71mlYz7fmwfyuPUs9rOQLUsaG9Xe3-GIuKE3mh5WSn51rQk6XW5CXPOb5YI35um-B5x04ub8-OS2RiMD3chzgsRq5mAfFRl5m4dWOQhZNWQwmvEDjrcOw96lP1c6KhEPJdocKZnSCxDqmFS344KIJIl26gpaKcvX3nefRnS3fy-NC-XIsYmrf1hGLagty5aSvc21cfNHHBJbVUqA", "2:15")
                        )
                        LazyVerticalGrid(
                            columns = GridCells.Fixed(2),
                            modifier = Modifier.fillMaxSize().padding(4.dp),
                            horizontalArrangement = androidx.compose.foundation.layout.Arrangement.spacedBy(4.dp),
                            verticalArrangement = androidx.compose.foundation.layout.Arrangement.spacedBy(4.dp)
                        ) {
                            items(mockVideos) { video ->
                                Box(modifier = Modifier.aspectRatio(1.3f)) {
                                    AsyncImage(
                                        model = video.first,
                                        contentDescription = null,
                                        contentScale = ContentScale.Crop,
                                        modifier = Modifier.fillMaxSize()
                                    )
                                    // Play Icon Overlay
                                    Box(
                                        modifier = Modifier
                                            .size(40.dp)
                                            .clip(CircleShape)
                                            .background(Color.Black.copy(alpha = 0.5f))
                                            .align(Alignment.Center),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Icon(Icons.Default.PlayArrow, contentDescription = "Play", tint = Color.White)
                                    }

                                    // Duration stamp
                                    Text(
                                        text = video.second,
                                        color = Color.White,
                                        fontSize = 11.sp,
                                        modifier = Modifier
                                            .align(Alignment.BottomEnd)
                                            .padding(6.dp)
                                            .background(Color.Black.copy(alpha = 0.6f), RoundedCornerShape(4.dp))
                                            .padding(horizontal = 6.dp, vertical = 2.dp)
                                    )
                                }
                            }
                        }
                    }

                    "docs" -> {
                        // Mock Documents download list
                        val docs = listOf(
                            Triple("Q3 Financial Report.pdf", "2.4 MB", "12 ديسمبر 2023"),
                            Triple("Marketing Assets Inventory.xlsx", "1.1 MB", "28 نوفمبر 2023"),
                            Triple("Project Charter v2.docx", "856 KB", "15 نوفمبر 2023")
                        )

                        LazyColumn(
                            modifier = Modifier.fillMaxSize().padding(16.dp),
                            verticalArrangement = androidx.compose.foundation.layout.Arrangement.spacedBy(12.dp)
                        ) {
                            items(docs) { doc ->
                                Card(
                                    modifier = Modifier.fillMaxWidth(),
                                    colors = CardDefaults.cardColors(containerColor = SurfaceContainer)
                                ) {
                                    Row(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .padding(16.dp),
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = androidx.compose.foundation.layout.Arrangement.SpaceBetween
                                    ) {
                                        Row(
                                            verticalAlignment = Alignment.CenterVertically,
                                            horizontalArrangement = androidx.compose.foundation.layout.Arrangement.spacedBy(16.dp)
                                        ) {
                                            Box(
                                                modifier = Modifier
                                                    .size(48.dp)
                                                    .clip(RoundedCornerShape(8.dp))
                                                    .background(Primary.copy(alpha = 0.15f)),
                                                contentAlignment = Alignment.Center
                                            ) {
                                                Icon(Icons.Default.Description, contentDescription = null, tint = Primary)
                                            }

                                            Column {
                                                Text(doc.first, fontWeight = FontWeight.Bold, color = OnSurface, fontSize = 14.sp)
                                                Text("${doc.second} • ${doc.third}", color = OnSurfaceVariant, fontSize = 11.sp)
                                            }
                                        }

                                        Icon(Icons.Default.FileDownload, contentDescription = "Download", tint = Primary)
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

// ==========================================
// 5. SETTINGS SCREEN
// ==========================================
@Composable
fun SettingsScreen(
    viewModel: ChatViewModel,
    onNavigateToChats: () -> Unit,
    onNavigateToUpdates: () -> Unit,
    onNavigateToMedia: () -> Unit,
    onNavigateToAccount: () -> Unit,
    onNavigateToPrivacy: () -> Unit,
    onNavigateToNotifications: () -> Unit,
    onNavigateToChatSettings: () -> Unit
) {
    val profileName by viewModel.userProfileName.collectAsState()
    val profileEmail by viewModel.userProfileEmail.collectAsState()
    val profileAvatar by viewModel.userProfileAvatar.collectAsState()
    var showEditProfileDialog by remember { mutableStateOf(false) }

    CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
        Scaffold(
            modifier = Modifier.fillMaxSize(),
            containerColor = Background,
            topBar = {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(Surface.copy(alpha = 0.7f))
                        .statusBarsPadding()
                        .padding(horizontal = 16.dp, vertical = 12.dp)
                ) {
                    Text("الإعدادات", style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold, color = Primary)
                }
            },
            bottomBar = {
                BottomNavBar(
                    selectedTab = "settings",
                    onChatsSelected = onNavigateToChats,
                    onUpdatesSelected = onNavigateToUpdates,
                    onMediaSelected = onNavigateToMedia,
                    onSettingsSelected = {}
                )
            }
        ) { paddingValues ->
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(paddingValues)
                    .verticalScroll(rememberScrollState())
                    .padding(16.dp),
                verticalArrangement = androidx.compose.foundation.layout.Arrangement.spacedBy(16.dp)
            ) {
                // Profile header card with background gradient
                Surface(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(24.dp),
                    color = SurfaceContainer.copy(alpha = 0.8f),
                    border = BorderStroke(1.dp, OutlineVariant.copy(alpha = 0.3f)),
                    onClick = { showEditProfileDialog = true }
                ) {
                    Row(
                        modifier = Modifier.padding(20.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = androidx.compose.foundation.layout.Arrangement.spacedBy(16.dp)
                    ) {
                        // Circular avatar with editable action pencil overlay
                        Box(modifier = Modifier.size(72.dp)) {
                            AsyncImage(
                                model = profileAvatar,
                                contentDescription = null,
                                contentScale = ContentScale.Crop,
                                modifier = Modifier
                                    .fillMaxSize()
                                    .clip(CircleShape)
                                    .border(2.dp, Primary, CircleShape)
                            )

                            Box(
                                modifier = Modifier
                                    .size(24.dp)
                                    .clip(CircleShape)
                                    .background(Primary)
                                    .align(Alignment.BottomStart),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(Icons.Default.Edit, contentDescription = "Edit", tint = OnPrimary, modifier = Modifier.size(12.dp))
                            }
                        }

                        Column(
                            verticalArrangement = androidx.compose.foundation.layout.Arrangement.spacedBy(2.dp)
                        ) {
                            Text(profileName, fontWeight = FontWeight.Bold, color = OnSurface, fontSize = 20.sp)
                            Text(profileEmail, color = OnSurfaceVariant, fontSize = 13.sp)
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = androidx.compose.foundation.layout.Arrangement.spacedBy(6.dp),
                                modifier = Modifier.padding(top = 4.dp)
                            ) {
                                Box(modifier = Modifier.size(8.dp).clip(CircleShape).background(Primary))
                                Text("متصل الآن", color = Primary, fontSize = 11.sp, fontWeight = FontWeight.Bold)
                            }
                        }
                    }
                }

                if (showEditProfileDialog) {
                    EditProfileDialog(
                        currentName = profileName,
                        currentEmail = profileEmail,
                        currentAvatar = profileAvatar,
                        onDismiss = { showEditProfileDialog = false },
                        onSave = { name, email, avatarUrl ->
                            viewModel.updateProfile(name, email, avatarUrl)
                        }
                    )
                }

                // Settings items
                Column(
                    modifier = Modifier.fillMaxWidth(),
                    verticalArrangement = androidx.compose.foundation.layout.Arrangement.spacedBy(8.dp)
                ) {
                    SettingsRowItem(icon = Icons.Default.Person, title = "الحساب والأمان", subtitle = "إشعارات الأمان، التحقق بخطوتين، تغيير الرقم", onClick = onNavigateToAccount)
                    SettingsRowItem(icon = Icons.Default.Lock, title = "الخصوصية", subtitle = "قفل الشاشة، جهات الاتصال المحظورة، مؤقت الرسائل", onClick = onNavigateToPrivacy)
                    SettingsRowItem(icon = Icons.Default.Chat, title = "الدردشات", subtitle = "المظهر، الخلفيات، سجل الدردشات", onClick = onNavigateToChatSettings)
                    SettingsRowItem(icon = Icons.Default.Notifications, title = "التنبيهات", subtitle = "نغمات الرسائل، نغمات المجموعات والمكالمات", onClick = onNavigateToNotifications)
                    SettingsRowItem(icon = Icons.Default.Storage, title = "التخزين والبيانات", subtitle = "استخدام الشبكة، التنزيل التلقائي", onClick = {})
                }

                // Log out button
                Button(
                    onClick = { viewModel.logout() },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(56.dp)
                        .testTag("logout_button"),
                    colors = ButtonDefaults.buttonColors(containerColor = ErrorContainer.copy(alpha = 0.2f), contentColor = Error),
                    border = BorderStroke(1.dp, ErrorContainer.copy(alpha = 0.4f)),
                    shape = RoundedCornerShape(16.dp)
                ) {
                    Icon(Icons.Default.Logout, contentDescription = null)
                    Spacer(modifier = Modifier.width(8.dp))
                    Text("تسجيل الخروج", fontWeight = FontWeight.Bold)
                }

                Text(
                    text = "الإصدار 4.2.1-المتميز",
                    color = OnSurfaceVariant.copy(alpha = 0.5f),
                    fontSize = 11.sp,
                    textAlign = TextAlign.Center,
                    modifier = Modifier.fillMaxWidth().padding(top = 16.dp)
                )
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun EditProfileDialog(
    currentName: String,
    currentEmail: String,
    currentAvatar: String,
    onDismiss: () -> Unit,
    onSave: (String, String, String) -> Unit
) {
    var name by remember { mutableStateOf(currentName) }
    var email by remember { mutableStateOf(currentEmail) }
    var avatarUrl by remember { mutableStateOf(currentAvatar) }

    val presetAvatars = listOf(
        "https://images.unsplash.com/photo-1534528741775-53994a69daeb?auto=format&fit=crop&w=256&q=80",
        "https://images.unsplash.com/photo-1507003211169-0a1dd7228f2d?auto=format&fit=crop&w=256&q=80",
        "https://images.unsplash.com/photo-1494790108377-be9c29b29330?auto=format&fit=crop&w=256&q=80",
        "https://images.unsplash.com/photo-1500648767791-00dcc994a43e?auto=format&fit=crop&w=256&q=80",
        "https://lh3.googleusercontent.com/aida-public/AB6AXuDWYNEaaAjJBBNzXjVNo6Xwa83vdIyw_76MjWaS4kV6V2PWPqRgTzfSGwNZb1sIkHaZLMnYV-MfCdo8D0BnfZIWhZ65IG1vi-NB4VfyeQQYpW_gaMo12LMK9-D0VJhYOqV_ivOU9Yd-xH2d9QmDvZlYIm912n2qpHuMIEtscvVuHxdPNT1eLQa9oLlyYfxIEs-eFyeWIyDa3U95TN-gl97F8lGrxQI3LIlYdlGxvNQL90L4yBLkxJ556AVAjnrbwu8cRpbPp3O8ayc"
    )

    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Text(
                "تعديل الملف الشخصي",
                fontWeight = FontWeight.Bold,
                color = Primary,
                modifier = Modifier.fillMaxWidth(),
                textAlign = TextAlign.Center
            )
        },
        text = {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState()),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = androidx.compose.foundation.layout.Arrangement.spacedBy(16.dp)
            ) {
                AsyncImage(
                    model = avatarUrl,
                    contentDescription = null,
                    contentScale = ContentScale.Crop,
                    modifier = Modifier
                        .size(90.dp)
                        .clip(CircleShape)
                        .border(3.dp, Primary, CircleShape)
                )

                Text(
                    "اختر صورة شخصية أو الصق رابطاً مخصصاً:",
                    fontSize = 12.sp,
                    color = OnSurfaceVariant,
                    textAlign = TextAlign.Center
                )

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = androidx.compose.foundation.layout.Arrangement.spacedBy(8.dp, Alignment.CenterHorizontally)
                ) {
                    presetAvatars.forEach { url ->
                        AsyncImage(
                            model = url,
                            contentDescription = null,
                            contentScale = ContentScale.Crop,
                            modifier = Modifier
                                .size(44.dp)
                                .clip(CircleShape)
                                .border(
                                    width = if (avatarUrl == url) 2.dp else 1.dp,
                                    color = if (avatarUrl == url) Primary else Color.Gray.copy(alpha = 0.5f),
                                    shape = CircleShape
                                )
                                .clickable { avatarUrl = url }
                        )
                    }
                }

                OutlinedTextField(
                    value = avatarUrl,
                    onValueChange = { avatarUrl = it },
                    label = { Text("رابط الصورة الشخصية") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth(),
                    textStyle = androidx.compose.ui.text.TextStyle(fontSize = 11.sp),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = Primary,
                        unfocusedBorderColor = OutlineVariant.copy(alpha = 0.5f)
                    )
                )

                OutlinedTextField(
                    value = name,
                    onValueChange = { name = it },
                    label = { Text("الاسم الكامل") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth(),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = Primary,
                        unfocusedBorderColor = OutlineVariant.copy(alpha = 0.5f)
                    )
                )

                OutlinedTextField(
                    value = email,
                    onValueChange = { email = it },
                    label = { Text("البريد الإلكتروني") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth(),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = Primary,
                        unfocusedBorderColor = OutlineVariant.copy(alpha = 0.5f)
                    )
                )
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    if (name.isNotBlank()) {
                        onSave(name, email, avatarUrl)
                        onDismiss()
                    }
                },
                colors = ButtonDefaults.buttonColors(containerColor = Primary),
                shape = RoundedCornerShape(20.dp)
            ) {
                Text("حفظ", color = OnPrimary)
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("إلغاء", color = OnSurfaceVariant)
            }
        },
        containerColor = SurfaceContainer
    )
}

@Composable
fun SettingsRowItem(icon: androidx.compose.ui.graphics.vector.ImageVector, title: String, subtitle: String, onClick: () -> Unit) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick),
        colors = CardDefaults.cardColors(containerColor = SurfaceContainer.copy(alpha = 0.5f)),
        border = BorderStroke(1.dp, OutlineVariant.copy(alpha = 0.1f)),
        shape = RoundedCornerShape(16.dp)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = androidx.compose.foundation.layout.Arrangement.SpaceBetween
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = androidx.compose.foundation.layout.Arrangement.spacedBy(16.dp),
                modifier = Modifier.weight(1f)
            ) {
                Box(
                    modifier = Modifier
                        .size(44.dp)
                        .clip(CircleShape)
                        .background(Primary.copy(alpha = 0.1f)),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(icon, contentDescription = title, tint = Primary)
                }

                Column {
                    Text(title, fontWeight = FontWeight.Bold, color = OnSurface, fontSize = 15.sp)
                    Text(subtitle, color = OnSurfaceVariant, fontSize = 11.sp, maxLines = 1, overflow = TextOverflow.Ellipsis)
                }
            }

            Icon(Icons.Default.ChevronLeft, contentDescription = null, tint = OnSurfaceVariant)
        }
    }
}

// ==========================================
// 6. VOICE CALL SCREEN
// ==========================================
@Composable
fun VoiceCallScreen(viewModel: ChatViewModel, onEndCall: () -> Unit) {
    val duration by viewModel.callDurationSeconds.collectAsState()
    val context = androidx.compose.ui.platform.LocalContext.current
    
    var recordAudioGranted by remember { mutableStateOf(false) }
    
    val permissionLauncher = androidx.activity.compose.rememberLauncherForActivityResult(
        contract = androidx.activity.result.contract.ActivityResultContracts.RequestPermission()
    ) { isGranted ->
        recordAudioGranted = isGranted
    }

    // Check permission status initially
    LaunchedEffect(Unit) {
        val isGranted = androidx.core.content.ContextCompat.checkSelfPermission(
            context,
            android.Manifest.permission.RECORD_AUDIO
        ) == android.content.pm.PackageManager.PERMISSION_GRANTED
        recordAudioGranted = isGranted
        if (!isGranted) {
            permissionLauncher.launch(android.Manifest.permission.RECORD_AUDIO)
        }
    }

    var isMuted by remember { mutableStateOf(false) }
    var isSpeakerOn by remember { mutableStateOf(false) }
    var showDialpad by remember { mutableStateOf(false) }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Background)
    ) {
        // Blurred artistic calling overlay background
        AsyncImage(
            model = "https://lh3.googleusercontent.com/aida-public/AB6AXuCsos2hKKcmhF9RvMbfIyBaflH_pmQ2fD_66kMvsi5h8BrVfupaPl6zmtPpQffjYXLa0lH6oJ6LtwH3D6jAWCKfpieTa_6KFlUoM5UwHrClrlFyabN0oMZPd3XpXmtV3qm3gHwS_VVdygndr8JoWtnbyJnEZ6g-vkmMSVl1vSDzB-qquAgbfjV9gDQRiXCnk77VfhD14NlG39QPZzUw7CLUdnur4VwDm5-Io99dUrzRbDoUoVJjrhvAh_veP3LGdID2AJdH60-fEzQ",
            contentDescription = null,
            contentScale = ContentScale.Crop,
            modifier = Modifier
                .fillMaxSize()
                .blur(32.dp)
                .alpha(0.4f)
        )

        CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .statusBarsPadding()
                    .navigationBarsPadding()
                    .padding(24.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = androidx.compose.foundation.layout.Arrangement.SpaceBetween
            ) {
                // Header Info
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = androidx.compose.foundation.layout.Arrangement.spacedBy(8.dp),
                    modifier = Modifier.padding(top = 32.dp)
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = androidx.compose.foundation.layout.Arrangement.spacedBy(6.dp),
                        modifier = Modifier.alpha(0.8f)
                    ) {
                        Icon(
                            if (isMuted) Icons.Filled.MicOff else Icons.Default.Lock,
                            contentDescription = null,
                            tint = if (isMuted) Error else Primary,
                            modifier = Modifier.size(16.dp)
                        )
                        Text(
                            text = if (isMuted) "تم كتم الصوت 🔇" else if (recordAudioGranted) "مشفر تماماً • المايكروفون نشط 🟢" else "مشفر تماماً • جاري التحقق من الإذن 🟡",
                            color = if (isMuted) Error else Primary,
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Bold,
                            letterSpacing = 0.5.sp
                        )
                    }

                    Text("أليكس ريفيرا", color = Color.White, style = MaterialTheme.typography.headlineMedium, fontWeight = FontWeight.Bold)

                    Text(
                        text = formatDuration(duration),
                        color = Secondary,
                        style = MaterialTheme.typography.titleLarge,
                        fontWeight = FontWeight.Bold
                    )
                }

                // Avatar central circle or Muted status overlay
                Box(
                    modifier = Modifier
                        .size(200.dp)
                        .clip(CircleShape)
                        .background(Primary.copy(alpha = 0.1f))
                        .border(4.dp, if (isMuted) Error.copy(alpha = 0.5f) else Primary.copy(alpha = 0.2f), CircleShape)
                        .padding(12.dp)
                ) {
                    val scalePulse by scaleTransition(1.05f) // subtle animated expand
                    Box(modifier = Modifier.fillMaxSize()) {
                        AsyncImage(
                            model = "https://lh3.googleusercontent.com/aida-public/AB6AXuC4g_9kUPTeWkfVSYsEYbUCxdr6X7gowTamVdIaybYZ1WmGGdUflCcAyVZ8VDboYmHJjf-utBDIZwyoDJ29-Vc1_w47MwIx7BiKMAy0djHHYSKFE91FYBn7S7DD30obmtc6fy9fnytaYXb3cNHBzDd6QibcITSMpBWqWjzTnVh5z3Tk9Xb2X7Lit59L3istmTbmpTzBm9BMl8aMCASFFdbi6vkwj0iMWz17pmgFC1GJkPvWa2rtSCRZxn1Hba10_AqeSzciO8_SY6k",
                            contentDescription = "Alex Rivera Avatar",
                            contentScale = ContentScale.Crop,
                            modifier = Modifier
                                .fillMaxSize()
                                .scale(scalePulse)
                                .clip(CircleShape)
                                .alpha(if (isMuted) 0.5f else 1.0f)
                        )
                        if (isMuted) {
                            Box(
                                modifier = Modifier
                                    .fillMaxSize()
                                    .background(Color.Black.copy(alpha = 0.4f), CircleShape),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(Icons.Filled.MicOff, contentDescription = "Muted", tint = Error, modifier = Modifier.size(48.dp))
                            }
                        }
                    }
                }

                // Bento actions grid
                Column(
                    modifier = Modifier.fillMaxWidth(),
                    verticalArrangement = androidx.compose.foundation.layout.Arrangement.spacedBy(16.dp)
                ) {
                    if (!recordAudioGranted) {
                        Card(
                            colors = CardDefaults.cardColors(containerColor = Error.copy(alpha = 0.15f)),
                            border = BorderStroke(1.dp, Error),
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier.fillMaxWidth().padding(horizontal = 8.dp)
                        ) {
                            Column(
                                modifier = Modifier.padding(12.dp),
                                horizontalAlignment = Alignment.CenterHorizontally,
                                verticalArrangement = androidx.compose.foundation.layout.Arrangement.spacedBy(8.dp)
                            ) {
                                Text(
                                    "⚠️ التطبيق بحاجة إلى صلاحية الوصول للمايكروفون لإجراء المكالمة الصوتية بشكل حقيقي.",
                                    color = Color.White,
                                    fontSize = 11.sp,
                                    textAlign = TextAlign.Center
                                )
                                Button(
                                    onClick = { permissionLauncher.launch(android.Manifest.permission.RECORD_AUDIO) },
                                    colors = ButtonDefaults.buttonColors(containerColor = Error),
                                    shape = RoundedCornerShape(12.dp),
                                    modifier = Modifier.height(36.dp)
                                ) {
                                    Text("منح الصلاحية الآن", color = OnError, fontSize = 11.sp)
                                }
                            }
                        }
                    }

                    // Standard M3 calling items grid
                    val toggles = listOf(
                        Triple("كتم الصوت", Icons.Filled.MicOff, isMuted),
                        Triple("لوحة الرقمية", Icons.Filled.Dialpad, showDialpad),
                        Triple("مكبر الصوت", Icons.Filled.VolumeUp, isSpeakerOn),
                        Triple("فيديو", Icons.Filled.Videocam, false),
                        Triple("إضافة", Icons.Filled.PersonAdd, false),
                        Triple("المزيد", Icons.Filled.MoreHoriz, false)
                    )

                    LazyVerticalGrid(
                        columns = GridCells.Fixed(3),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(180.dp),
                        horizontalArrangement = androidx.compose.foundation.layout.Arrangement.spacedBy(16.dp),
                        verticalArrangement = androidx.compose.foundation.layout.Arrangement.spacedBy(16.dp)
                    ) {
                        items(toggles) { toggle ->
                            val label = toggle.first
                            val icon = toggle.second
                            val active = toggle.third
                            
                            Column(
                                horizontalAlignment = Alignment.CenterHorizontally,
                                verticalArrangement = androidx.compose.foundation.layout.Arrangement.spacedBy(8.dp),
                                modifier = Modifier.clickable {
                                    when (label) {
                                        "كتم الصوت" -> isMuted = !isMuted
                                        "لوحة الرقمية" -> showDialpad = !showDialpad
                                        "مكبر الصوت" -> isSpeakerOn = !isSpeakerOn
                                    }
                                }
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(56.dp)
                                        .clip(CircleShape)
                                        .background(if (active) Primary.copy(alpha = 0.2f) else Color(0x33201F1F))
                                        .border(1.dp, if (active) Primary else Color.White.copy(alpha = 0.1f), CircleShape),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Icon(icon, contentDescription = label, tint = if (active) Primary else Color.White)
                                }
                                Text(label, color = OnSurfaceVariant, fontSize = 11.sp)
                            }
                        }
                    }

                    // Large Red Hang Up Button
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(bottom = 16.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        IconButton(
                            onClick = onEndCall,
                            modifier = Modifier
                                .size(72.dp)
                                .clip(CircleShape)
                                .background(Error)
                                .testTag("end_voice_call")
                        ) {
                            Icon(Icons.Default.CallEnd, contentDescription = "End Call", tint = OnError, modifier = Modifier.size(36.dp))
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun scaleTransition(scaleMultiplier: Float): State<Float> {
    val infiniteTransition = rememberInfiniteTransition(label = "pulse")
    return infiniteTransition.animateFloat(
        initialValue = 1.0f,
        targetValue = scaleMultiplier,
        animationSpec = infiniteRepeatable(
            animation = tween(1500, easing = EaseInOutSine),
            repeatMode = RepeatMode.Reverse
        ),
        label = "pulse"
    )
}

// ==========================================
// 7. VIDEO CALL SCREEN
// ==========================================
@Composable
fun VideoCallScreen(viewModel: ChatViewModel, onEndCall: () -> Unit) {
    val context = androidx.compose.ui.platform.LocalContext.current
    var permissionsGranted by remember { mutableStateOf(false) }

    val requiredPermissions = arrayOf(
        android.Manifest.permission.RECORD_AUDIO,
        android.Manifest.permission.CAMERA
    )

    val permissionsLauncher = androidx.activity.compose.rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestMultiplePermissions()
    ) { results ->
        permissionsGranted = results.values.all { it }
    }

    // Check permissions status initially
    LaunchedEffect(Unit) {
        val allGranted = requiredPermissions.all { perm ->
            androidx.core.content.ContextCompat.checkSelfPermission(
                context,
                perm
            ) == android.content.pm.PackageManager.PERMISSION_GRANTED
        }
        permissionsGranted = allGranted
        if (!allGranted) {
            permissionsLauncher.launch(requiredPermissions)
        }
    }

    var isMuted by remember { mutableStateOf(false) }
    var isVideoOff by remember { mutableStateOf(false) }
    var isFrontCamera by remember { mutableStateOf(true) }
    var isSpeakerOn by remember { mutableStateOf(true) }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(SurfaceContainerLowest)
    ) {
        // Full screen background video feed of Alex Rivera (or camera placeholder if permissions denied)
        if (permissionsGranted) {
            AsyncImage(
                model = "https://lh3.googleusercontent.com/aida-public/AB6AXuDsiZ5v0h4KION8-kaqHJ5vACGYc06QYnlIVm3GR0avONPuAZd5QzRyk1mZ-aBs1T6hgi1rKPuyIIF_ohRvbwgxiIaJUro9Keacsx691ZiIEKowe2spdam_9e0LgGYeKZ-EUbSlGvrIVIuA5PitNvlopLkelEnsi887VRMSWVf7WUB_iCVrKmCBvNqCBob7IS-m2g41J9KdkwQsTawIXNYkY3co6yDuo5HltJrCwDRkHABOf6X43xxZbQ9HHMTcjQjIT5en1f2T1Uk",
                contentDescription = "Alex Rivera Full screen",
                contentScale = ContentScale.Crop,
                modifier = Modifier.fillMaxSize()
            )
        } else {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(Color.DarkGray),
                contentAlignment = Alignment.Center
            ) {
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = androidx.compose.foundation.layout.Arrangement.spacedBy(12.dp)
                ) {
                    Icon(Icons.Default.VideocamOff, contentDescription = null, tint = Color.LightGray, modifier = Modifier.size(64.dp))
                    Text("بانتظار منح صلاحيات الكاميرا والمايكروفون...", color = Color.White, fontSize = 14.sp)
                }
            }
        }

        // Gradient dark shades overlay
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(
                    Brush.verticalGradient(
                        colors = listOf(Color.Black.copy(alpha = 0.5f), Color.Transparent, Color.Black.copy(alpha = 0.7f))
                    )
                )
        )

        CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
            Box(modifier = Modifier.fillMaxSize().padding(16.dp)) {

                // Top app header details
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .statusBarsPadding()
                        .align(Alignment.TopCenter),
                    horizontalArrangement = androidx.compose.foundation.layout.Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column {
                        Text("أليكس ريفيرا", color = Color.White, fontSize = 22.sp, fontWeight = FontWeight.Bold)
                        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = androidx.compose.foundation.layout.Arrangement.spacedBy(6.dp)) {
                            Box(modifier = Modifier.size(6.dp).clip(CircleShape).background(if (isMuted) Error else Primary))
                            Text(
                                text = if (isMuted) "تم كتم المايكروفون 🔇" else "مكالمة جارية • بجودة HD 🟢",
                                color = OnSurfaceVariant,
                                fontSize = 11.sp
                            )
                        }
                    }

                    Row(horizontalArrangement = androidx.compose.foundation.layout.Arrangement.spacedBy(8.dp)) {
                        Box(
                            modifier = Modifier
                                .size(48.dp)
                                .clip(CircleShape)
                                .background(Color.Black.copy(alpha = 0.4f)),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(Icons.Default.NetworkCheck, contentDescription = "Network", tint = Primary)
                        }
                        Box(
                            modifier = Modifier
                                .size(48.dp)
                                .clip(CircleShape)
                                .background(Color.Black.copy(alpha = 0.4f)),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(Icons.Default.MoreVert, contentDescription = "More", tint = Color.White)
                        }
                    }
                }

                // Floating PIP local camera view (Selfie)
                Card(
                    modifier = Modifier
                        .size(width = 112.dp, height = 160.dp)
                        .align(Alignment.TopStart)
                        .offset(y = 80.dp)
                        .testTag("pip_window"),
                    shape = RoundedCornerShape(16.dp),
                    border = BorderStroke(2.dp, if (isVideoOff) Error.copy(alpha = 0.5f) else Primary.copy(alpha = 0.5f))
                ) {
                    Box(modifier = Modifier.fillMaxSize()) {
                        if (!permissionsGranted) {
                            Box(
                                modifier = Modifier
                                    .fillMaxSize()
                                    .background(Color.Black.copy(alpha = 0.6f)),
                                contentAlignment = Alignment.Center
                            ) {
                                Column(
                                    horizontalAlignment = Alignment.CenterHorizontally,
                                    verticalArrangement = androidx.compose.foundation.layout.Arrangement.spacedBy(4.dp),
                                    modifier = Modifier.padding(4.dp)
                                ) {
                                    Icon(Icons.Default.Warning, contentDescription = null, tint = Error, modifier = Modifier.size(24.dp))
                                    Text("صلاحية مطلوبة", color = Color.White, fontSize = 9.sp, textAlign = TextAlign.Center)
                                }
                            }
                        } else if (isVideoOff) {
                            Box(
                                modifier = Modifier
                                    .fillMaxSize()
                                    .background(Color.Black.copy(alpha = 0.8f)),
                                contentAlignment = Alignment.Center
                            ) {
                                Column(
                                    horizontalAlignment = Alignment.CenterHorizontally,
                                    verticalArrangement = androidx.compose.foundation.layout.Arrangement.spacedBy(4.dp)
                                ) {
                                    Icon(Icons.Default.VideocamOff, contentDescription = null, tint = Error, modifier = Modifier.size(28.dp))
                                    Text("الكاميرا مغلقة", color = Color.LightGray, fontSize = 9.sp)
                                }
                            }
                        } else {
                            // Show front or back selfie mock feed
                            AsyncImage(
                                model = if (isFrontCamera) {
                                    "https://images.unsplash.com/photo-1534528741775-53994a69daeb?auto=format&fit=crop&w=256&q=80"
                                } else {
                                    "https://images.unsplash.com/photo-1507003211169-0a1dd7228f2d?auto=format&fit=crop&w=256&q=80"
                                },
                                contentDescription = "Local selfie feed",
                                contentScale = ContentScale.Crop,
                                modifier = Modifier.fillMaxSize()
                            )

                            // Camera flip action on pip
                            Box(
                                modifier = Modifier
                                    .size(28.dp)
                                    .align(Alignment.BottomEnd)
                                    .offset(x = (-4).dp, y = (-4).dp)
                                    .clip(CircleShape)
                                    .background(Color.Black.copy(alpha = 0.4f))
                                    .clickable { isFrontCamera = !isFrontCamera },
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(Icons.Default.Cameraswitch, contentDescription = "Flip", tint = Color.White, modifier = Modifier.size(16.dp))
                            }
                        }
                    }
                }

                // Quality side indicator indicators
                Column(
                    modifier = Modifier
                        .align(Alignment.CenterEnd)
                        .background(Color.Black.copy(alpha = 0.4f), CircleShape)
                        .padding(8.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = androidx.compose.foundation.layout.Arrangement.spacedBy(16.dp)
                ) {
                    Icon(Icons.Default.SignalCellularAlt, contentDescription = "Signal", tint = Primary)
                    Box(
                        modifier = Modifier
                            .width(4.dp)
                            .height(32.dp)
                            .clip(CircleShape)
                            .background(SurfaceVariant)
                    ) {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .fillMaxHeight(0.8f)
                                .align(Alignment.BottomCenter)
                                .background(Primary)
                        )
                    }
                    Text("HD", color = Color.White, fontWeight = FontWeight.Bold, fontSize = 11.sp)
                }

                // Bottom control overlay bar
                Surface(
                    modifier = Modifier
                        .fillMaxWidth()
                        .align(Alignment.BottomCenter)
                        .navigationBarsPadding()
                        .padding(bottom = 16.dp),
                    shape = RoundedCornerShape(24.dp),
                    color = Color.Black.copy(alpha = 0.7f),
                    border = BorderStroke(1.dp, Color.White.copy(alpha = 0.1f))
                ) {
                    Column(
                        modifier = Modifier.fillMaxWidth().padding(12.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = androidx.compose.foundation.layout.Arrangement.spacedBy(12.dp)
                    ) {
                        if (!permissionsGranted) {
                            Row(
                                modifier = Modifier.fillMaxWidth().padding(horizontal = 8.dp),
                                horizontalArrangement = androidx.compose.foundation.layout.Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text("⚠️ يرجى منح إذن الكاميرا والمايكروفون لبدء البث الحقيقي للمكالمة.", color = Color.White, fontSize = 10.sp, modifier = Modifier.weight(1f))
                                TextButton(
                                    onClick = { permissionsLauncher.launch(requiredPermissions) },
                                    colors = ButtonDefaults.textButtonColors(contentColor = Primary)
                                ) {
                                    Text("منح الإذن", fontSize = 11.sp, fontWeight = FontWeight.Bold)
                                }
                            }
                        }

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = androidx.compose.foundation.layout.Arrangement.SpaceAround,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            VideoControlBtn(icon = if (isMuted) Icons.Default.MicOff else Icons.Default.Mic, label = "كتم", active = isMuted, onClick = { isMuted = !isMuted })
                            VideoControlBtn(icon = if (isVideoOff) Icons.Default.VideocamOff else Icons.Default.Videocam, label = "فيديو", active = isVideoOff, onClick = { isVideoOff = !isVideoOff })
                            VideoControlBtn(icon = Icons.Default.Cameraswitch, label = "تبديل", active = !isFrontCamera, onClick = { isFrontCamera = !isFrontCamera })
                            VideoControlBtn(icon = Icons.Default.VolumeUp, label = "مكبر", active = isSpeakerOn, onClick = { isSpeakerOn = !isSpeakerOn })

                            // End Call Red Button
                            IconButton(
                                onClick = onEndCall,
                                modifier = Modifier
                                    .size(56.dp)
                                    .clip(CircleShape)
                                    .background(Error)
                                    .testTag("end_video_call")
                            ) {
                                Icon(Icons.Default.CallEnd, contentDescription = "End Call", tint = OnError)
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun VideoControlBtn(icon: androidx.compose.ui.graphics.vector.ImageVector, label: String, active: Boolean, onClick: () -> Unit) {
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = androidx.compose.foundation.layout.Arrangement.spacedBy(4.dp),
        modifier = Modifier.clickable { onClick() }
    ) {
        Box(
            modifier = Modifier
                .size(44.dp)
                .clip(CircleShape)
                .background(if (active) Color.White else Color.White.copy(alpha = 0.2f)),
            contentAlignment = Alignment.Center
        ) {
            Icon(icon, contentDescription = label, tint = if (active) Color.Black else Color.White)
        }
        Text(label, color = OnSurfaceVariant, fontSize = 11.sp)
    }
}

// ==========================================
// 8. ACCOUNT & SECURITY SCREEN
// ==========================================
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AccountSecurityScreen(
    onBack: () -> Unit,
    onNavigateToSecurityNotifications: () -> Unit,
    onNavigateToTwoStep: () -> Unit,
    onNavigateToChangeNumber: () -> Unit,
    onNavigateToRequestInfo: () -> Unit,
    onNavigateToDeleteAccount: () -> Unit
) {
    CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
        Scaffold(
            modifier = Modifier.fillMaxSize(),
            containerColor = Background,
            topBar = {
                TopAppBar(
                    colors = TopAppBarDefaults.topAppBarColors(containerColor = SurfaceContainerLow),
                    title = { Text("الحساب والأمان", color = Primary, fontWeight = FontWeight.Bold) },
                    navigationIcon = {
                        IconButton(onClick = onBack) {
                            Icon(Icons.Default.ArrowBack, contentDescription = "Back", tint = Primary)
                        }
                    }
                )
            }
        ) { paddingValues ->
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(paddingValues)
                    .verticalScroll(rememberScrollState())
                    .padding(16.dp),
                verticalArrangement = androidx.compose.foundation.layout.Arrangement.spacedBy(16.dp)
            ) {
                // Header shield card
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    colors = CardDefaults.cardColors(containerColor = SurfaceContainer),
                    border = BorderStroke(1.dp, Primary.copy(alpha = 0.1f))
                ) {
                    Column(
                        modifier = Modifier.padding(24.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = androidx.compose.foundation.layout.Arrangement.spacedBy(12.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .size(72.dp)
                                .clip(CircleShape)
                                .background(Primary.copy(alpha = 0.1f)),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(Icons.Default.VerifiedUser, contentDescription = null, tint = Primary, modifier = Modifier.size(36.dp))
                        }
                        Text("حماية حسابك", fontWeight = FontWeight.Bold, color = OnSurface, fontSize = 18.sp)
                        Text(
                            "قم بإدارة إعدادات الأمان الخاصة بك لضمان حماية بياناتك وخصوصيتك في جميع الأوقات.",
                            color = OnSurfaceVariant,
                            fontSize = 13.sp,
                            textAlign = TextAlign.Center
                        )
                    }
                }

                // Security options
                Column(
                    modifier = Modifier.fillMaxWidth(),
                    verticalArrangement = androidx.compose.foundation.layout.Arrangement.spacedBy(8.dp)
                ) {
                    AccountSettingsItem(icon = Icons.Default.NotificationsActive, title = "إشعارات الأمان", subtitle = "تلقي إشعارات عند تغيير إعدادات الأمان أو تسجيل الدخول من جهاز جديد.", onClick = onNavigateToSecurityNotifications)
                    AccountSettingsItem(icon = Icons.Default.EnhancedEncryption, title = "التحقق بخطوتين", subtitle = "أضف طبقة أمان إضافية إلى حسابك من خلال طلب رمز التحقق عند تسجيل الدخول.", onClick = onNavigateToTwoStep)
                    AccountSettingsItem(icon = Icons.Default.PhoneAndroid, title = "تغيير الرقم", subtitle = "انقل معلومات حسابك ومجموعاتك وإعداداتك من رقمك الحالي إلى رقم جديد.", onClick = onNavigateToChangeNumber)
                    AccountSettingsItem(icon = Icons.Default.Description, title = "طلب معلومات الحساب", subtitle = "أنشئ تقريراً بمعلومات حسابك وإعداداته يمكنك الوصول إليه أو نقله إلى تطبيق آخر.", onClick = onNavigateToRequestInfo)

                    Spacer(modifier = Modifier.height(8.dp))

                    Card(
                        modifier = Modifier.fillMaxWidth().clickable(onClick = onNavigateToDeleteAccount),
                        colors = CardDefaults.cardColors(containerColor = ErrorContainer.copy(alpha = 0.1f)),
                        border = BorderStroke(1.dp, ErrorContainer.copy(alpha = 0.2f))
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(16.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = androidx.compose.foundation.layout.Arrangement.SpaceBetween
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = androidx.compose.foundation.layout.Arrangement.spacedBy(16.dp),
                                modifier = Modifier.weight(1f)
                            ) {
                                Icon(Icons.Default.DeleteForever, contentDescription = "Delete", tint = Error, modifier = Modifier.size(32.dp))
                                Column {
                                    Text("حذف حسابي", fontWeight = FontWeight.Bold, color = Error, fontSize = 15.sp)
                                    Text("سيؤدي هذا إلى حذف حسابك ومسح سجل الرسائل والخروج من جميع المجموعات.", color = OnSurfaceVariant, fontSize = 11.sp)
                                }
                            }
                            Icon(Icons.Default.ChevronLeft, contentDescription = null, tint = Error)
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun AccountSettingsItem(icon: androidx.compose.ui.graphics.vector.ImageVector, title: String, subtitle: String, onClick: () -> Unit) {
    Card(
        modifier = Modifier.fillMaxWidth().clickable(onClick = onClick),
        colors = CardDefaults.cardColors(containerColor = SurfaceContainer.copy(alpha = 0.5f))
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = androidx.compose.foundation.layout.Arrangement.SpaceBetween
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = androidx.compose.foundation.layout.Arrangement.spacedBy(16.dp),
                modifier = Modifier.weight(1f)
            ) {
                Icon(icon, contentDescription = title, tint = Primary, modifier = Modifier.size(28.dp))
                Column {
                    Text(title, fontWeight = FontWeight.Bold, color = OnSurface, fontSize = 15.sp)
                    Text(subtitle, color = OnSurfaceVariant, fontSize = 11.sp)
                }
            }
            Icon(Icons.Default.ChevronLeft, contentDescription = null, tint = OnSurfaceVariant)
        }
    }
}

// ==========================================
// 9. NOTIFICATION SETTINGS SCREEN
// ==========================================
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun NotificationSettingsScreen(viewModel: ChatViewModel, onBack: () -> Unit) {
    val ringtone by viewModel.msgRingtone.collectAsState()
    val vibrate by viewModel.msgVibratePattern.collectAsState()
    val popup by viewModel.msgPopupEnabled.collectAsState()
    val priority by viewModel.msgPriorityEnabled.collectAsState()

    CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
        Scaffold(
            modifier = Modifier.fillMaxSize(),
            containerColor = Background,
            topBar = {
                TopAppBar(
                    colors = TopAppBarDefaults.topAppBarColors(containerColor = SurfaceContainerLow),
                    title = { Text("إعدادات التنبيهات", color = Primary, fontWeight = FontWeight.Bold) },
                    navigationIcon = {
                        IconButton(onClick = onBack) {
                            Icon(Icons.Default.ArrowBack, contentDescription = "Back", tint = Primary)
                        }
                    }
                )
            }
        ) { paddingValues ->
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(paddingValues)
                    .verticalScroll(rememberScrollState())
                    .padding(16.dp),
                verticalArrangement = androidx.compose.foundation.layout.Arrangement.spacedBy(16.dp)
            ) {
                // Section: Messages
                NotificationSectionHeader("التنبيهات الأساسية للرسائل")

                Card(
                    modifier = Modifier.fillMaxWidth(),
                    colors = CardDefaults.cardColors(containerColor = SurfaceContainer.copy(alpha = 0.6f))
                ) {
                    Column(modifier = Modifier.fillMaxWidth()) {
                        NotificationSettingsItem(title = "نغمة التنبيه", value = ringtone, icon = Icons.Outlined.MusicNote) {}
                        HorizontalDivider(color = OutlineVariant.copy(alpha = 0.2f), modifier = Modifier.padding(horizontal = 16.dp))
                        NotificationSettingsItem(title = "الاهتزاز الافتراضي", value = vibrate, icon = Icons.Outlined.Vibration) {}
                        HorizontalDivider(color = OutlineVariant.copy(alpha = 0.2f), modifier = Modifier.padding(horizontal = 16.dp))

                        // Switch: Popup notifications
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(16.dp),
                            horizontalArrangement = androidx.compose.foundation.layout.Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = androidx.compose.foundation.layout.Arrangement.spacedBy(12.dp)
                            ) {
                                Icon(Icons.Outlined.ChatBubbleOutline, contentDescription = null, tint = Secondary)
                                Column {
                                    Text("الإشعارات المنبثقة", fontWeight = FontWeight.Bold, color = OnSurface, fontSize = 14.sp)
                                    Text("إظهار دائماً على الشاشة", color = OnSurfaceVariant, fontSize = 11.sp)
                                }
                            }
                            Switch(checked = popup, onCheckedChange = { viewModel.msgPopupEnabled.value = it }, colors = SwitchDefaults.colors(checkedThumbColor = OnPrimary, checkedTrackColor = Primary))
                        }

                        HorizontalDivider(color = OutlineVariant.copy(alpha = 0.2f), modifier = Modifier.padding(horizontal = 16.dp))

                        // Switch: High priority
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(16.dp),
                            horizontalArrangement = androidx.compose.foundation.layout.Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = androidx.compose.foundation.layout.Arrangement.spacedBy(12.dp)
                            ) {
                                Icon(Icons.Outlined.PriorityHigh, contentDescription = null, tint = Secondary)
                                Column {
                                    Text("إشعارات ذات أولوية عالية", fontWeight = FontWeight.Bold, color = OnSurface, fontSize = 14.sp)
                                    Text("عرض معينات الإشعارات في أعلى الشاشة", color = OnSurfaceVariant, fontSize = 11.sp)
                                }
                            }
                            Switch(checked = priority, onCheckedChange = { viewModel.msgPriorityEnabled.value = it }, colors = SwitchDefaults.colors(checkedThumbColor = OnPrimary, checkedTrackColor = Primary))
                        }
                    }
                }

                // Section: Groups
                NotificationSectionHeader("تنبيهات المجموعات والمكالمات")
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    colors = CardDefaults.cardColors(containerColor = SurfaceContainer.copy(alpha = 0.6f))
                ) {
                    Column(modifier = Modifier.fillMaxWidth()) {
                        NotificationSettingsItem(title = "نغمة المجموعات", value = viewModel.groupRingtone.value, icon = Icons.Outlined.Groups) {}
                        HorizontalDivider(color = OutlineVariant.copy(alpha = 0.2f), modifier = Modifier.padding(horizontal = 16.dp))
                        NotificationSettingsItem(title = "نغمة رنين المكالمات", value = viewModel.callRingtone.value, icon = Icons.Outlined.Call) {}
                        HorizontalDivider(color = OutlineVariant.copy(alpha = 0.2f), modifier = Modifier.padding(horizontal = 16.dp))
                        NotificationSettingsItem(title = "اهتزاز المكالمات", value = viewModel.callVibratePattern.value, icon = Icons.Outlined.Vibration) {}
                    }
                }

                Spacer(modifier = Modifier.height(16.dp))
                // Visual feedback anchor info
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(110.dp)
                        .clip(RoundedCornerShape(24.dp))
                        .background(Primary.copy(alpha = 0.1f))
                        .padding(16.dp),
                    contentAlignment = Alignment.BottomStart
                ) {
                    Column(verticalArrangement = androidx.compose.foundation.layout.Arrangement.spacedBy(4.dp)) {
                        Text("تحكم ذكي", fontWeight = FontWeight.Bold, color = Primary, fontSize = 16.sp)
                        Text("يتم تطبيق هذه الإعدادات على كافة الأجهزة المتصلة بحسابك بشكل فوري.", color = OnSurfaceVariant, fontSize = 11.sp)
                    }
                }
            }
        }
    }
}

@Composable
fun NotificationSectionHeader(title: String) {
    Text(
        text = title,
        color = Primary,
        fontWeight = FontWeight.Bold,
        style = MaterialTheme.typography.labelLarge,
        modifier = Modifier.padding(horizontal = 4.dp, vertical = 4.dp)
    )
}

@Composable
fun NotificationSettingsItem(title: String, value: String, icon: androidx.compose.ui.graphics.vector.ImageVector, onClick: () -> Unit) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
            .padding(16.dp),
        horizontalArrangement = androidx.compose.foundation.layout.Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = androidx.compose.foundation.layout.Arrangement.spacedBy(12.dp)
        ) {
            Icon(icon, contentDescription = null, tint = Secondary)
            Column {
                Text(title, fontWeight = FontWeight.Bold, color = OnSurface, fontSize = 14.sp)
                Text(value, color = OnSurfaceVariant, fontSize = 11.sp)
            }
        }
        Icon(Icons.Default.ChevronLeft, contentDescription = null, tint = OnSurfaceVariant)
    }
}

// ==========================================
// 10. PRIVACY SETTINGS SCREEN
// ==========================================
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PrivacySettingsScreen(
    viewModel: ChatViewModel,
    onBack: () -> Unit,
    onNavigateToLastSeen: () -> Unit,
    onNavigateToBlockedContacts: () -> Unit
) {
    val lastSeen by viewModel.lastSeenMode.collectAsState()
    val profilePhoto by viewModel.profilePhotoMode.collectAsState()
    val about by viewModel.aboutMode.collectAsState()
    val disappearing by viewModel.disappearingMessagesTimer.collectAsState()
    val blockedCount by viewModel.blockedContactsCount.collectAsState()
    val fingerprintEnabled by viewModel.fingerprintLockEnabled.collectAsState()

    CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
        Scaffold(
            modifier = Modifier.fillMaxSize(),
            containerColor = Background,
            topBar = {
                TopAppBar(
                    colors = TopAppBarDefaults.topAppBarColors(containerColor = SurfaceContainerLow),
                    title = { Text("الخصوصية والأمان", color = Primary, fontWeight = FontWeight.Bold) },
                    navigationIcon = {
                        IconButton(onClick = onBack) {
                            Icon(Icons.Default.ArrowBack, contentDescription = "Back", tint = Primary)
                        }
                    }
                )
            }
        ) { paddingValues ->
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(paddingValues)
                    .verticalScroll(rememberScrollState())
                    .padding(16.dp),
                verticalArrangement = androidx.compose.foundation.layout.Arrangement.spacedBy(16.dp)
            ) {
                // Info block
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    colors = CardDefaults.cardColors(containerColor = SurfaceContainer.copy(alpha = 0.5f))
                ) {
                    Text(
                        text = "خصوصيتك في غاية الأهمية بالنسبة لنا. تحكم في من يمكنه رؤية معلوماتك الشخصية أو الأوقات التي تتصل فيها بالشبكة.",
                        color = OnSurfaceVariant,
                        fontSize = 13.sp,
                        lineHeight = 20.sp,
                        modifier = Modifier.padding(16.dp)
                    )
                }

                // Section: Personal details
                NotificationSectionHeader("من يمكنه رؤية معلوماتي الشخصية")
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    colors = CardDefaults.cardColors(containerColor = SurfaceContainer.copy(alpha = 0.6f))
                ) {
                    Column(modifier = Modifier.fillMaxWidth()) {
                        NotificationSettingsItem(title = "آخر ظهور ومتصل الآن", value = lastSeen, icon = Icons.Outlined.Visibility) {
                            onNavigateToLastSeen()
                        }
                        HorizontalDivider(color = OutlineVariant.copy(alpha = 0.2f), modifier = Modifier.padding(horizontal = 16.dp))
                        NotificationSettingsItem(title = "الصورة الشخصية", value = profilePhoto, icon = Icons.Outlined.AccountCircle) {}
                        HorizontalDivider(color = OutlineVariant.copy(alpha = 0.2f), modifier = Modifier.padding(horizontal = 16.dp))
                        NotificationSettingsItem(title = "الأخبار (الوصف)", value = about, icon = Icons.Outlined.Info) {}
                    }
                }

                // Section: Conversations
                NotificationSectionHeader("الرسائل وجهات الاتصال")
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    colors = CardDefaults.cardColors(containerColor = SurfaceContainer.copy(alpha = 0.6f))
                ) {
                    Column(modifier = Modifier.fillMaxWidth()) {
                        NotificationSettingsItem(title = "مؤقت الرسائل ذاتية الاختفاء", value = disappearing, icon = Icons.Outlined.Timer) {}
                        HorizontalDivider(color = OutlineVariant.copy(alpha = 0.2f), modifier = Modifier.padding(horizontal = 16.dp))
                        NotificationSettingsItem(title = "جهات الاتصال المحظورة", value = "$blockedCount جهة اتصال", icon = Icons.Outlined.Block) {
                            onNavigateToBlockedContacts()
                        }
                        HorizontalDivider(color = OutlineVariant.copy(alpha = 0.2f), modifier = Modifier.padding(horizontal = 16.dp))

                        // Switch: Fingerprint
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(16.dp),
                            horizontalArrangement = androidx.compose.foundation.layout.Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = androidx.compose.foundation.layout.Arrangement.spacedBy(12.dp)
                            ) {
                                Icon(Icons.Outlined.Fingerprint, contentDescription = null, tint = Secondary)
                                Column {
                                    Text("قفل بصمة الإصبع", fontWeight = FontWeight.Bold, color = OnSurface, fontSize = 14.sp)
                                    Text("طلب البصمة لفتح التطبيق", color = OnSurfaceVariant, fontSize = 11.sp)
                                }
                            }
                            Switch(checked = fingerprintEnabled, onCheckedChange = { viewModel.fingerprintLockEnabled.value = it }, colors = SwitchDefaults.colors(checkedThumbColor = OnPrimary, checkedTrackColor = Primary))
                        }
                    }
                }

                // Security Banner
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    colors = CardDefaults.cardColors(containerColor = Primary.copy(alpha = 0.05f)),
                    border = BorderStroke(1.dp, Primary.copy(alpha = 0.15f))
                ) {
                    Row(
                        modifier = Modifier.padding(16.dp),
                        horizontalArrangement = androidx.compose.foundation.layout.Arrangement.spacedBy(12.dp),
                        verticalAlignment = Alignment.Top
                    ) {
                        Icon(Icons.Default.Security, contentDescription = null, tint = Primary)
                        Text(
                            text = "مكالماتك ورسائلك الشخصية مشفرة تماماً ومحمية بين الطرفين. لا أحد خارج هذه الدردشة، ولا حتى واتساب نفسه، يمكنه قراءتها أو الاستماع إليها.",
                            color = OnSurfaceVariant,
                            fontSize = 11.sp,
                            lineHeight = 16.sp
                        )
                    }
                }
            }
        }
    }
}

// ==========================================
// 11. SEND LOCATION SCREEN
// ==========================================
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SendLocationScreen(viewModel: ChatViewModel, onBack: () -> Unit) {
    CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
        Scaffold(
            modifier = Modifier.fillMaxSize(),
            containerColor = Background,
            topBar = {
                TopAppBar(
                    colors = TopAppBarDefaults.topAppBarColors(containerColor = SurfaceContainerLow),
                    title = { Text("إرسال الموقع", color = Primary, fontWeight = FontWeight.Bold) },
                    navigationIcon = {
                        IconButton(onClick = onBack) {
                            Icon(Icons.Default.Close, contentDescription = "Close", tint = Primary)
                        }
                    },
                    actions = {
                        IconButton(onClick = {}) {
                            Icon(Icons.Default.Search, contentDescription = "Search", tint = Primary)
                        }
                    }
                )
            }
        ) { paddingValues ->
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(paddingValues)
            ) {
                // simulated map image panel
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(300.dp)
                        .background(SurfaceContainerLow)
                ) {
                    AsyncImage(
                        model = "https://lh3.googleusercontent.com/aida-public/AB6AXuBwD4Qilf3cp6hQ0r1L4i4ptBdCm712CSyg_KW7T8gvoPsj9_uk887mrdM6UIuuBEpJj6T1jP_1W8eUc4NEs3Ok__SN-Q6odIGT-UbSfToTI9TgiRoGQOfUhalEEtZR7FeT9XzqAQynyDEn9eANHVuNAbYoL4AupBlRf0JzaWyXL580WCN17_kM6XdeePQz6vsvcUTG47G3JYP7Cjt8woLUguH7dfw5W-m-69ifn5WciT8kghH7iQDjxDHw6gewe4gq-Q8TinaSDcM",
                        contentDescription = "Simulated Location Map",
                        contentScale = ContentScale.Crop,
                        modifier = Modifier.fillMaxSize()
                    )

                    // Map overlay indicator
                    Box(
                        modifier = Modifier
                            .size(16.dp)
                            .clip(CircleShape)
                            .background(Primary)
                            .border(2.dp, Color.White, CircleShape)
                            .align(Alignment.Center)
                    )

                    // Floating overlays (My location, Layers)
                    Column(
                        modifier = Modifier
                            .align(Alignment.BottomEnd)
                            .padding(16.dp),
                        verticalArrangement = androidx.compose.foundation.layout.Arrangement.spacedBy(8.dp)
                    ) {
                        FloatingActionButton(
                            onClick = {},
                            containerColor = SurfaceContainerHigh,
                            contentColor = Primary,
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier.size(48.dp)
                        ) {
                            Icon(Icons.Default.MyLocation, contentDescription = "My Location")
                        }
                        FloatingActionButton(
                            onClick = {},
                            containerColor = SurfaceContainerHigh,
                            contentColor = OnSurfaceVariant,
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier.size(48.dp)
                        ) {
                            Icon(Icons.Default.Layers, contentDescription = "Layers")
                        }
                    }
                }

                // Nearby locations list sheet
                LazyColumn(
                    modifier = Modifier
                        .fillMaxWidth()
                        .weight(1f)
                        .background(SurfaceContainerLowest)
                        .padding(16.dp),
                    verticalArrangement = androidx.compose.foundation.layout.Arrangement.spacedBy(16.dp)
                ) {
                    // Send Live Location row
                    item {
                        Card(
                            onClick = {
                                viewModel.sendMessage(
                                    text = "📍 الموقع المباشر (مشاركة لمدة ساعة واحدة)",
                                    type = "LOCATION",
                                    locationName = "دبي، الإمارات العربية المتحدة"
                                )
                                onBack()
                            },
                            colors = CardDefaults.cardColors(containerColor = Primary.copy(alpha = 0.1f)),
                            border = BorderStroke(1.dp, Primary.copy(alpha = 0.2f)),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Row(
                                modifier = Modifier.padding(16.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = androidx.compose.foundation.layout.Arrangement.spacedBy(16.dp)
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(40.dp)
                                        .clip(CircleShape)
                                        .background(Primary),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Icon(Icons.Default.Sensors, contentDescription = null, tint = OnPrimary)
                                }

                                Column {
                                    Text("مشاركة الموقع المباشر", fontWeight = FontWeight.Bold, color = OnSurface, fontSize = 16.sp)
                                    Text("لمدة ساعة، 8 ساعات، أو أكثر من تتبع الموقع", color = OnSurfaceVariant, fontSize = 11.sp)
                                }
                            }
                        }
                    }

                    item {
                        Text("الأماكن القريبة منك", fontWeight = FontWeight.Bold, color = Primary, fontSize = 14.sp)
                    }

                    val places = listOf(
                        Pair("مطعم الواحة الخضراء", "شارع الشيخ زايد، دبي • 150م"),
                        Pair("مقهى الزمرد", "وسط المدينة، دبي • 300م"),
                        Pair("مركز التسوق التقني", "حي الأعمال، دبي • 450م"),
                        Pair("نادي النخبة الرياضي", "البوابة 4، دبي • 600م")
                    )

                    items(places) { place ->
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable {
                                    viewModel.sendMessage(
                                        text = "📍 ${place.first}",
                                        type = "LOCATION",
                                        locationName = place.second
                                    )
                                    onBack()
                                }
                                .padding(vertical = 8.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = androidx.compose.foundation.layout.Arrangement.spacedBy(16.dp)
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(44.dp)
                                    .clip(CircleShape)
                                    .background(SurfaceVariant),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(Icons.Default.LocationOn, contentDescription = null, tint = Primary)
                            }

                            Column {
                                Text(place.first, fontWeight = FontWeight.Bold, color = OnSurface, fontSize = 15.sp)
                                Text(place.second, color = OnSurfaceVariant, fontSize = 12.sp)
                            }
                        }
                        HorizontalDivider(color = OutlineVariant.copy(alpha = 0.1f))
                    }
                }
            }
        }
    }
}

// ==========================================
// SHARED NAVIGATION NAVIGATION COMPONENT
// ==========================================
@Composable
fun BottomNavBar(
    selectedTab: String,
    onChatsSelected: () -> Unit,
    onUpdatesSelected: () -> Unit,
    onMediaSelected: () -> Unit,
    onSettingsSelected: () -> Unit
) {
    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .height(64.dp),
        color = Surface.copy(alpha = 0.7f),
        tonalElevation = 8.dp
    ) {
        Row(
            modifier = Modifier.fillMaxSize(),
            horizontalArrangement = androidx.compose.foundation.layout.Arrangement.SpaceAround,
            verticalAlignment = Alignment.CenterVertically
        ) {
            NavBarItem(
                icon = Icons.Default.Chat,
                label = "الدردشات",
                selected = selectedTab == "chats",
                onClick = onChatsSelected
            )
            NavBarItem(
                icon = Icons.Default.Adjust,
                label = "التحديثات",
                selected = selectedTab == "updates",
                onClick = onUpdatesSelected
            )
            NavBarItem(
                icon = Icons.Default.GridView,
                label = "الوسائط",
                selected = selectedTab == "media",
                onClick = onMediaSelected
            )
            NavBarItem(
                icon = Icons.Default.Settings,
                label = "الإعدادات",
                selected = selectedTab == "settings",
                onClick = onSettingsSelected
            )
        }
    }
}

@Composable
fun NavBarItem(icon: androidx.compose.ui.graphics.vector.ImageVector, label: String, selected: Boolean, onClick: () -> Unit) {
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = androidx.compose.foundation.layout.Arrangement.Center,
        modifier = Modifier
            .clickable(
                onClick = onClick,
                interactionSource = remember { MutableInteractionSource() },
                indication = null
            )
            .padding(8.dp)
    ) {
        val backgroundPillColor = if (selected) Primary.copy(alpha = 0.15f) else Color.Transparent
        val iconColor = if (selected) Primary else OnSurfaceVariant

        Box(
            modifier = Modifier
                .clip(RoundedCornerShape(16.dp))
                .background(backgroundPillColor)
                .padding(horizontal = 16.dp, vertical = 4.dp),
            contentAlignment = Alignment.Center
        ) {
            Icon(icon, contentDescription = label, tint = iconColor)
        }

        Text(
            text = label,
            color = iconColor,
            fontSize = 11.sp,
            fontWeight = if (selected) FontWeight.Bold else FontWeight.Normal,
            modifier = Modifier.padding(top = 2.dp)
        )
    }
}

// --- UTILITY FORMATTING HELPERS ---
fun formatMessageTime(timestamp: Long): String {
    val sdf = java.text.SimpleDateFormat("hh:mm a", java.util.Locale.ENGLISH)
    return sdf.format(java.util.Date(timestamp))
}

fun formatDuration(seconds: Int): String {
    val m = seconds / 60
    val s = seconds % 60
    return String.format("%02d:%02d", m, s)
}
