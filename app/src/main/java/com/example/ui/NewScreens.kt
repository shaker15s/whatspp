package com.example.ui

import androidx.compose.animation.*
import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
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
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import com.example.ui.theme.*

// ==========================================
// 1. UPDATES (STATUS & CHANNELS) SCREEN
// ==========================================
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun UpdatesScreen(
    viewModel: ChatViewModel,
    onBack: () -> Unit,
    onNavigateToChats: () -> Unit,
    onNavigateToMedia: () -> Unit,
    onNavigateToSettings: () -> Unit,
    onNavigateToStatus: (String) -> Unit
) {
    val sessions by viewModel.sessions.collectAsState()
    var searchUpdatesQuery by remember { mutableStateOf("") }
    
    // Mock Channels list with following state
    var channelsState by remember {
        mutableStateOf(
            listOf(
                ChannelItem("قناة واتساب الرسمية", "أخبار وتحديثات واتساب مباشرة من المصدر.", "https://lh3.googleusercontent.com/aida-public/AB6AXuDWYNEaaAjJBBNzXjVNo6Xwa83vdIyw_76MjWaS4kV6V2PWPqRgTzfSGwNZb1sIkHaZLMnYV-MfCdo8D0BnfZIWhZ65IG1vi-NB4VfyeQQYpW_gaMo12LMK9-D0VJhYOqV_ivOU9Yd-xH2d9QmDvZlYIm912n2qpHuMIEtscvVuHxdPNT1eLQa9oLlyYfxIEs-eFyeWIyDa3U95TN-gl97F8lGrxQI3LIlYdlGxvNQL90L4yBLkxJ556AVAjnrbwu8cRpbPp3O8ayc", false),
                ChannelItem("شبكة الجزيرة الإخبارية", "متابعة حية للأحداث الجارية على مدار الساعة.", "https://images.unsplash.com/photo-1585829365295-ab7cd400c167?w=150&auto=format&fit=crop&q=60", false),
                ChannelItem("تكنولوجيا المستقبل", "كل ما هو جديد في عالم الهواتف والذكاء الاصطناعي.", "https://images.unsplash.com/photo-1518770660439-4636190af475?w=150&auto=format&fit=crop&q=60", false)
            )
        )
    }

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
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        IconButton(onClick = onBack) {
                            Icon(Icons.Default.ArrowBack, contentDescription = "Back", tint = Primary)
                        }
                        Text(
                            text = "التحديثات",
                            style = MaterialTheme.typography.titleLarge,
                            fontWeight = FontWeight.Bold,
                            color = Primary
                        )
                        IconButton(onClick = {}) {
                            Icon(Icons.Default.MoreVert, contentDescription = "More", tint = Primary)
                        }
                    }
                    
                    // Search Bar
                    OutlinedTextField(
                        value = searchUpdatesQuery,
                        onValueChange = { searchUpdatesQuery = it },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(50.dp),
                        placeholder = { Text("بحث عن قنوات أو حالات...", fontSize = 14.sp) },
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
                    selectedTab = "updates",
                    onChatsSelected = onNavigateToChats,
                    onUpdatesSelected = {},
                    onMediaSelected = onNavigateToMedia,
                    onSettingsSelected = onNavigateToSettings
                )
            }
        ) { paddingValues ->
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(paddingValues)
                    .verticalScroll(rememberScrollState())
                    .padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(20.dp)
            ) {
                // Status Section
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Text("الحالات الأخيرة", fontWeight = FontWeight.Bold, color = Primary, fontSize = 16.sp)
                    
                    // Row for statuses
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.spacedBy(16.dp)
                    ) {
                        // My Status Card
                        Column(
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(64.dp)
                                    .clip(CircleShape)
                                    .background(Primary.copy(alpha = 0.1f)),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(Icons.Default.Add, contentDescription = null, tint = Primary)
                            }
                            Text("إضافة حالة", color = OnSurface, fontSize = 12.sp)
                        }

                        // Mock statuses
                        sessions.filter { it.hasStatus }.forEach { session ->
                            Column(
                                horizontalAlignment = Alignment.CenterHorizontally,
                                verticalArrangement = Arrangement.spacedBy(4.dp),
                                modifier = Modifier.clickable { onNavigateToStatus(session.id) }
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(64.dp)
                                        .border(2.dp, Secondary, CircleShape)
                                        .padding(3.dp),
                                    contentAlignment = Alignment.Center
                                ) {
                                    AsyncImage(
                                        model = session.avatarUrl,
                                        contentDescription = null,
                                        contentScale = ContentScale.Crop,
                                        modifier = Modifier.fillMaxSize().clip(CircleShape)
                                    )
                                }
                                Text(session.name.take(10), color = OnSurface, fontSize = 12.sp)
                            }
                        }
                    }
                }

                HorizontalDivider(color = OutlineVariant.copy(alpha = 0.3f))

                // Channels Section
                Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text("القنوات", fontWeight = FontWeight.Bold, color = Primary, fontSize = 16.sp)
                        TextButton(onClick = {}) {
                            Text("البحث عن قنوات", color = Secondary, fontSize = 13.sp)
                        }
                    }

                    Text(
                        "تابع اهتماماتك وتلقَّ التحديثات مباشرة من قنواتك المفضلة.",
                        color = OnSurfaceVariant,
                        fontSize = 13.sp,
                        lineHeight = 18.sp
                    )

                    Spacer(modifier = Modifier.height(4.dp))

                    channelsState.forEachIndexed { index, channel ->
                        Card(
                            modifier = Modifier.fillMaxWidth(),
                            colors = CardDefaults.cardColors(containerColor = SurfaceContainer.copy(alpha = 0.5f)),
                            border = BorderStroke(1.dp, OutlineVariant.copy(alpha = 0.2f))
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth().padding(12.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(12.dp)
                            ) {
                                AsyncImage(
                                    model = channel.logoUrl,
                                    contentDescription = null,
                                    contentScale = ContentScale.Crop,
                                    modifier = Modifier.size(48.dp).clip(CircleShape).border(1.dp, Primary.copy(alpha = 0.2f), CircleShape)
                                )
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(channel.name, fontWeight = FontWeight.Bold, color = OnSurface, fontSize = 14.sp)
                                    Text(channel.desc, color = OnSurfaceVariant, fontSize = 11.sp, maxLines = 1)
                                }
                                Button(
                                    onClick = {
                                        channelsState = channelsState.toMutableList().apply {
                                            this[index] = channel.copy(isFollowing = !channel.isFollowing)
                                        }
                                    },
                                    colors = ButtonDefaults.buttonColors(
                                        containerColor = if (channel.isFollowing) SurfaceContainerHigh else Primary,
                                        contentColor = if (channel.isFollowing) OnSurface else OnPrimary
                                    ),
                                    shape = RoundedCornerShape(16.dp),
                                    contentPadding = PaddingValues(horizontal = 16.dp, vertical = 0.dp),
                                    modifier = Modifier.height(32.dp)
                                ) {
                                    Text(if (channel.isFollowing) "متابَع" else "متابعة", fontSize = 12.sp, fontWeight = FontWeight.Bold)
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

data class ChannelItem(val name: String, val desc: String, val logoUrl: String, val isFollowing: Boolean)

// ==========================================
// 2. BLOCKED CONTACTS SCREEN
// ==========================================
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun BlockedContactsScreen(
    viewModel: ChatViewModel,
    onBack: () -> Unit
) {
    val blockedCount by viewModel.blockedContactsCount.collectAsState()
    
    // Mock Blocked Users List
    var blockedList by remember {
        mutableStateOf(
            listOf(
                BlockedUser("أليكس ريفيرا", "+1 234 567 890", "https://lh3.googleusercontent.com/aida-public/AB6AXuDWYNEaaAjJBBNzXjVNo6Xwa83vdIyw_76MjWaS4kV6V2PWPqRgTzfSGwNZb1sIkHaZLMnYV-MfCdo8D0BnfZIWhZ65IG1vi-NB4VfyeQQYpW_gaMo12LMK9-D0VJhYOqV_ivOU9Yd-xH2d9QmDvZlYIm912n2qpHuMIEtscvVuHxdPNT1eLQa9oLlyYfxIEs-eFyeWIyDa3U95TN-gl97F8lGrxQI3LIlYdlGxvNQL90L4yBLkxJ556AVAjnrbwu8cRpbPp3O8ayc"),
                BlockedUser("ماركوس ثورن", "+1 987 654 321", "https://images.unsplash.com/photo-1507003211169-0a1dd7228f2d?w=150&auto=format&fit=crop&q=60")
            )
        )
    }

    CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
        Scaffold(
            modifier = Modifier.fillMaxSize(),
            containerColor = Background,
            topBar = {
                TopAppBar(
                    colors = TopAppBarDefaults.topAppBarColors(containerColor = SurfaceContainerLow),
                    title = { Text("جهات الاتصال المحظورة", color = Primary, fontWeight = FontWeight.Bold) },
                    navigationIcon = {
                        IconButton(onClick = onBack) {
                            Icon(Icons.Default.ArrowBack, contentDescription = "Back", tint = Primary)
                        }
                    },
                    actions = {
                        IconButton(onClick = {}) {
                            Icon(Icons.Default.PersonAdd, contentDescription = "Add", tint = Primary)
                        }
                    }
                )
            }
        ) { paddingValues ->
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(paddingValues)
                    .padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    colors = CardDefaults.cardColors(containerColor = SurfaceContainer.copy(alpha = 0.5f))
                ) {
                    Text(
                        text = "جهات الاتصال المحظورة لن تتمكن من الاتصال بك أو إرسال رسائل إليك. لن يتم إعلامهم بحظرهم.",
                        color = OnSurfaceVariant,
                        fontSize = 13.sp,
                        lineHeight = 18.sp,
                        modifier = Modifier.padding(16.dp)
                    )
                }

                Text(
                    text = "الأرقام المحظورة (${blockedList.size})",
                    color = Primary,
                    fontWeight = FontWeight.Bold,
                    fontSize = 14.sp
                )

                if (blockedList.isEmpty()) {
                    Box(modifier = Modifier.fillMaxWidth().weight(1f), contentAlignment = Alignment.Center) {
                        Text("قائمة الحظر فارغة", color = OnSurfaceVariant, fontSize = 14.sp)
                    }
                } else {
                    LazyColumn(
                        modifier = Modifier.fillMaxWidth().weight(1f),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        items(blockedList.size) { index ->
                            val user = blockedList[index]
                            Card(
                                modifier = Modifier.fillMaxWidth(),
                                colors = CardDefaults.cardColors(containerColor = SurfaceContainer.copy(alpha = 0.6f))
                            ) {
                                Row(
                                    modifier = Modifier.fillMaxWidth().padding(12.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                                ) {
                                    AsyncImage(
                                        model = user.avatarUrl,
                                        contentDescription = null,
                                        contentScale = ContentScale.Crop,
                                        modifier = Modifier.size(40.dp).clip(CircleShape)
                                    )
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(user.name, fontWeight = FontWeight.Bold, color = OnSurface, fontSize = 14.sp)
                                        Text(user.phone, color = OnSurfaceVariant, fontSize = 12.sp)
                                    }
                                    TextButton(
                                        onClick = {
                                            blockedList = blockedList.filterIndexed { idx, _ -> idx != index }
                                            viewModel.blockedContactsCount.value = blockedList.size
                                        }
                                    ) {
                                        Text("إلغاء الحظر", color = Error)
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

data class BlockedUser(val name: String, val phone: String, val avatarUrl: String)

// ==========================================
// 3. SECURITY NOTIFICATIONS SCREEN
// ==========================================
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SecurityNotificationsScreen(
    viewModel: ChatViewModel,
    onBack: () -> Unit
) {
    var notificationsEnabled by remember { mutableStateOf(false) }

    CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
        Scaffold(
            modifier = Modifier.fillMaxSize(),
            containerColor = Background,
            topBar = {
                TopAppBar(
                    colors = TopAppBarDefaults.topAppBarColors(containerColor = SurfaceContainerLow),
                    title = { Text("إشعارات الأمان", color = Primary, fontWeight = FontWeight.Bold) },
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
                    .padding(24.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(20.dp)
            ) {
                Box(
                    modifier = Modifier
                        .size(100.dp)
                        .clip(CircleShape)
                        .background(Primary.copy(alpha = 0.1f)),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        Icons.Default.VerifiedUser,
                        contentDescription = null,
                        tint = Primary,
                        modifier = Modifier.size(56.dp)
                    )
                }

                Text(
                    text = "خصوصيتك وأمانك أولويتنا",
                    fontWeight = FontWeight.Bold,
                    color = OnSurface,
                    fontSize = 20.sp
                )

                Text(
                    text = "الرسائل والمكالمات في هذه الدردشات محمية بالتشفير التام بين الطرفين. لا أحد خارج هذه الدردشة، ولا حتى واتساب نفسه، يمكنه قراءتها أو الاستماع إليها.",
                    color = OnSurfaceVariant,
                    fontSize = 13.sp,
                    textAlign = TextAlign.Center,
                    lineHeight = 20.sp
                )

                HorizontalDivider(color = OutlineVariant.copy(alpha = 0.3f))

                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(SurfaceContainer.copy(alpha = 0.5f), RoundedCornerShape(16.dp))
                        .padding(16.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f).padding(end = 16.dp)) {
                        Text(
                            text = "عرض إشعارات الأمان على هذا الهاتف",
                            fontWeight = FontWeight.Bold,
                            color = OnSurface,
                            fontSize = 14.sp
                        )
                        Text(
                            text = "احصل على إشعارات عندما يتغير رمز الأمان الخاص بجهة اتصال في دردشة مشفرة تماماً.",
                            color = OnSurfaceVariant,
                            fontSize = 11.sp,
                            lineHeight = 15.sp
                        )
                    }
                    Switch(
                        checked = notificationsEnabled,
                        onCheckedChange = { notificationsEnabled = it },
                        colors = SwitchDefaults.colors(
                            checkedThumbColor = OnPrimary,
                            checkedTrackColor = Primary
                        )
                    )
                }
            }
        }
    }
}

// ==========================================
// 4. CHAT WALLPAPER SCREEN
// ==========================================
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ChatWallpaperScreen(
    viewModel: ChatViewModel,
    onBack: () -> Unit
) {
    val wallpapers = listOf(
        WallpaperItem("الافتراضي", Color(0xFF131313)),
        WallpaperItem("أخضر زمردي دافئ", Color(0xFF003825)),
        WallpaperItem("رمادي هادئ", Color(0xFF2E2E2E)),
        WallpaperItem("أزرق بحري", Color(0xFF00223E))
    )
    var selectedWallpaperIdx by remember { mutableStateOf(0) }
    var dimmingVal by remember { mutableStateOf(0.4f) }

    CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
        Scaffold(
            modifier = Modifier.fillMaxSize(),
            containerColor = Background,
            topBar = {
                TopAppBar(
                    colors = TopAppBarDefaults.topAppBarColors(containerColor = SurfaceContainerLow),
                    title = { Text("خلفية الدردشة", color = Primary, fontWeight = FontWeight.Bold) },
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
                    .padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                // Live preview card
                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .weight(1f),
                    colors = CardDefaults.cardColors(containerColor = wallpapers[selectedWallpaperIdx].color.copy(alpha = dimmingVal)),
                    border = BorderStroke(1.dp, OutlineVariant.copy(alpha = 0.3f))
                ) {
                    Column(
                        modifier = Modifier.fillMaxSize().padding(16.dp),
                        verticalArrangement = Arrangement.SpaceBetween
                    ) {
                        // Mock messages
                        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            // Incoming msg
                            Card(
                                shape = RoundedCornerShape(12.dp, 12.dp, 12.dp, 4.dp),
                                colors = CardDefaults.cardColors(containerColor = SurfaceContainerHigh),
                                modifier = Modifier.align(Alignment.Start).widthIn(max = 240.dp)
                            ) {
                                Text("مرحباً! كيف تبدو خلفية الدردشة الجديدة؟", color = OnSurface, fontSize = 13.sp, modifier = Modifier.padding(10.dp))
                            }
                            // Outgoing msg
                            Card(
                                shape = RoundedCornerShape(12.dp, 12.dp, 4.dp, 12.dp),
                                colors = CardDefaults.cardColors(containerColor = Primary),
                                modifier = Modifier.align(Alignment.End).widthIn(max = 240.dp)
                            ) {
                                Text("تبدو رائعة جداً وهادئة ومريحة للعين! 🌟", color = OnPrimary, fontSize = 13.sp, modifier = Modifier.padding(10.dp))
                            }
                        }
                        
                        Text(
                            "معاينة الخلفية",
                            color = OnSurface.copy(alpha = 0.5f),
                            fontSize = 12.sp,
                            textAlign = TextAlign.Center,
                            modifier = Modifier.fillMaxWidth()
                        )
                    }
                }

                // Selection panel
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text("اختر لون الخلفية", fontWeight = FontWeight.Bold, color = Primary, fontSize = 14.sp)
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        wallpapers.forEachIndexed { index, item ->
                            Box(
                                modifier = Modifier
                                    .size(50.dp)
                                    .clip(RoundedCornerShape(8.dp))
                                    .background(item.color)
                                    .border(
                                        width = if (selectedWallpaperIdx == index) 3.dp else 1.dp,
                                        color = if (selectedWallpaperIdx == index) Primary else OutlineVariant,
                                        shape = RoundedCornerShape(8.dp)
                                    )
                                    .clickable { selectedWallpaperIdx = index }
                            )
                        }
                    }
                }

                // Dimming slider
                Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text("سطوع الخلفية", color = OnSurface, fontSize = 13.sp)
                        Text("${(dimmingVal * 100).toInt()}%", color = Primary, fontSize = 13.sp)
                    }
                    Slider(
                        value = dimmingVal,
                        onValueChange = { dimmingVal = it },
                        valueRange = 0.1f..1.0f,
                        colors = SliderDefaults.colors(
                            thumbColor = Primary,
                            activeTrackColor = Primary,
                            inactiveTrackColor = SurfaceContainerHigh
                        )
                    )
                }
            }
        }
    }
}

data class WallpaperItem(val name: String, val color: Color)

// ==========================================
// 5. REQUEST ACCOUNT INFO SCREEN
// ==========================================
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun RequestAccountInfoScreen(
    viewModel: ChatViewModel,
    onBack: () -> Unit
) {
    var requestStatus by remember { mutableStateOf("NOT_REQUESTED") } // "NOT_REQUESTED", "PENDING"

    CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
        Scaffold(
            modifier = Modifier.fillMaxSize(),
            containerColor = Background,
            topBar = {
                TopAppBar(
                    colors = TopAppBarDefaults.topAppBarColors(containerColor = SurfaceContainerLow),
                    title = { Text("طلب معلومات الحساب", color = Primary, fontWeight = FontWeight.Bold) },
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
                    .padding(24.dp),
                verticalArrangement = Arrangement.spacedBy(20.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Box(
                    modifier = Modifier
                        .size(96.dp)
                        .clip(CircleShape)
                        .background(Primary.copy(alpha = 0.1f)),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        Icons.Default.Description,
                        contentDescription = null,
                        tint = Primary,
                        modifier = Modifier.size(48.dp)
                    )
                }

                Text(
                    text = "طلب تقرير معلومات حسابك",
                    fontWeight = FontWeight.Bold,
                    color = OnSurface,
                    fontSize = 18.sp
                )

                Text(
                    text = "أنشئ تقريراً بإعدادات حسابك وبياناتك في واتساب لتتمكن من الوصول إليها أو نقلها لتطبيق آخر. لا يشمل هذا التقرير رسائلك الشخصية.",
                    color = OnSurfaceVariant,
                    fontSize = 13.sp,
                    textAlign = TextAlign.Center,
                    lineHeight = 20.sp
                )

                HorizontalDivider(color = OutlineVariant.copy(alpha = 0.3f))

                Card(
                    modifier = Modifier.fillMaxWidth(),
                    colors = CardDefaults.cardColors(containerColor = SurfaceContainer.copy(alpha = 0.5f))
                ) {
                    Column(
                        modifier = Modifier.padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Row(
                            horizontalArrangement = Arrangement.spacedBy(16.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(
                                if (requestStatus == "NOT_REQUESTED") Icons.Outlined.HourglassEmpty else Icons.Outlined.CheckCircle,
                                contentDescription = null,
                                tint = if (requestStatus == "NOT_REQUESTED") Outline else Secondary
                            )
                            Column {
                                Text(
                                    text = if (requestStatus == "NOT_REQUESTED") "التقرير غير مطلوب" else "تم إرسال الطلب بنجاح",
                                    fontWeight = FontWeight.Bold,
                                    color = OnSurface,
                                    fontSize = 14.sp
                                )
                                Text(
                                    text = if (requestStatus == "NOT_REQUESTED") "لم يتم طلب أي تقارير حالياً." else "سيكون التقرير جاهزاً للتحميل خلال 3 أيام.",
                                    color = OnSurfaceVariant,
                                    fontSize = 11.sp
                                )
                            }
                        }
                        
                        if (requestStatus == "NOT_REQUESTED") {
                            Button(
                                onClick = { requestStatus = "PENDING" },
                                modifier = Modifier.fillMaxWidth().height(48.dp),
                                colors = ButtonDefaults.buttonColors(containerColor = Primary, contentColor = OnPrimary),
                                shape = RoundedCornerShape(24.dp)
                            ) {
                                Text("طلب التقرير", fontWeight = FontWeight.Bold)
                            }
                        } else {
                            Button(
                                onClick = { requestStatus = "NOT_REQUESTED" },
                                modifier = Modifier.fillMaxWidth().height(48.dp),
                                colors = ButtonDefaults.buttonColors(containerColor = SurfaceContainerHigh, contentColor = OnSurface),
                                shape = RoundedCornerShape(24.dp)
                            ) {
                                Text("إلغاء الطلب", fontWeight = FontWeight.Bold)
                            }
                        }
                    }
                }
            }
        }
    }
}

// ==========================================
// 6. CHANGE NUMBER SCREEN
// ==========================================
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ChangeNumberScreen(
    viewModel: ChatViewModel,
    onBack: () -> Unit
) {
    var oldPhone by remember { mutableStateOf("") }
    var newPhone by remember { mutableStateOf("") }
    var isSubmitted by remember { mutableStateOf(false) }

    CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
        Scaffold(
            modifier = Modifier.fillMaxSize(),
            containerColor = Background,
            topBar = {
                TopAppBar(
                    colors = TopAppBarDefaults.topAppBarColors(containerColor = SurfaceContainerLow),
                    title = { Text("تغيير الرقم", color = Primary, fontWeight = FontWeight.Bold) },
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
                    .padding(24.dp),
                verticalArrangement = Arrangement.spacedBy(20.dp)
            ) {
                if (!isSubmitted) {
                    Text(
                        text = "يؤدي تغيير رقم هاتفك إلى نقل معلومات حسابك ومجموعاتك وإعداداتك من رقمك الحالي إلى رقم جديد.",
                        color = OnSurfaceVariant,
                        fontSize = 13.sp,
                        lineHeight = 20.sp
                    )

                    HorizontalDivider(color = OutlineVariant.copy(alpha = 0.3f))

                    Text("أدخل رقم هاتفك القديم مع رمز الدولة:", fontWeight = FontWeight.Bold, color = Primary, fontSize = 14.sp)
                    OutlinedTextField(
                        value = oldPhone,
                        onValueChange = { oldPhone = it },
                        modifier = Modifier.fillMaxWidth(),
                        placeholder = { Text("رقم الهاتف القديم") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone),
                        shape = RoundedCornerShape(12.dp)
                    )

                    Spacer(modifier = Modifier.height(8.dp))

                    Text("أدخل رقم هاتفك الجديد مع رمز الدولة:", fontWeight = FontWeight.Bold, color = Primary, fontSize = 14.sp)
                    OutlinedTextField(
                        value = newPhone,
                        onValueChange = { newPhone = it },
                        modifier = Modifier.fillMaxWidth(),
                        placeholder = { Text("رقم الهاتف الجديد") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone),
                        shape = RoundedCornerShape(12.dp)
                    )

                    Spacer(modifier = Modifier.height(16.dp))

                    Button(
                        onClick = {
                            if (oldPhone.isNotBlank() && newPhone.isNotBlank()) {
                                isSubmitted = true
                            }
                        },
                        modifier = Modifier.fillMaxWidth().height(48.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = Primary, contentColor = OnPrimary),
                        shape = RoundedCornerShape(24.dp)
                    ) {
                        Text("التالي", fontWeight = FontWeight.Bold)
                    }
                } else {
                    Box(modifier = Modifier.fillMaxWidth().weight(1f), contentAlignment = Alignment.Center) {
                        Column(
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(16.dp)
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(72.dp)
                                    .clip(CircleShape)
                                    .background(Primary.copy(alpha = 0.1f)),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(Icons.Default.Check, contentDescription = null, tint = Primary, modifier = Modifier.size(36.dp))
                            }
                            Text("تم تحديث الرقم بنجاح!", fontWeight = FontWeight.Bold, color = OnSurface, fontSize = 18.sp)
                            Text("رقمك الجديد الآن هو: $newPhone", color = OnSurfaceVariant, fontSize = 14.sp)
                            
                            Button(
                                onClick = onBack,
                                colors = ButtonDefaults.buttonColors(containerColor = SurfaceContainerHigh, contentColor = OnSurface),
                                shape = RoundedCornerShape(24.dp)
                            ) {
                                Text("العودة للإعدادات")
                            }
                        }
                    }
                }
            }
        }
    }
}

// ==========================================
// 7. DELETE ACCOUNT SCREEN
// ==========================================
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DeleteAccountScreen(
    viewModel: ChatViewModel,
    onBack: () -> Unit
) {
    var phoneInput by remember { mutableStateOf("") }
    var showConfirmDialog by remember { mutableStateOf(false) }

    CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
        Scaffold(
            modifier = Modifier.fillMaxSize(),
            containerColor = Background,
            topBar = {
                TopAppBar(
                    colors = TopAppBarDefaults.topAppBarColors(containerColor = SurfaceContainerLow),
                    title = { Text("حذف الحساب", color = Error, fontWeight = FontWeight.Bold) },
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
                    .padding(24.dp),
                verticalArrangement = Arrangement.spacedBy(20.dp)
            ) {
                // Warning Card
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    colors = CardDefaults.cardColors(containerColor = ErrorContainer.copy(alpha = 0.1f)),
                    border = BorderStroke(1.dp, ErrorContainer.copy(alpha = 0.2f))
                ) {
                    Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                            Icon(Icons.Default.Warning, contentDescription = null, tint = Error)
                            Text("تحذير هام", fontWeight = FontWeight.Bold, color = Error, fontSize = 14.sp)
                        }
                        Text("سيؤدي حذف حسابك إلى:", color = OnSurface, fontSize = 13.sp, fontWeight = FontWeight.Bold)
                        Text("• مسح سجل الرسائل الخاص بك بالكامل.\n• خروجك من جميع المجموعات التي تشارك بها.\n• حذف نسختك الاحتياطية على السحابة.", color = OnSurfaceVariant, fontSize = 12.sp, lineHeight = 18.sp)
                    }
                }

                HorizontalDivider(color = OutlineVariant.copy(alpha = 0.3f))

                Text("لتأكيد الحذف، أدخل رقم هاتفك الحالي:", fontWeight = FontWeight.Bold, color = OnSurface, fontSize = 14.sp)
                OutlinedTextField(
                    value = phoneInput,
                    onValueChange = { phoneInput = it },
                    modifier = Modifier.fillMaxWidth(),
                    placeholder = { Text("رقم الهاتف") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone),
                    shape = RoundedCornerShape(12.dp),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = Error,
                        focusedLabelColor = Error
                    )
                )

                Spacer(modifier = Modifier.height(16.dp))

                Button(
                    onClick = {
                        if (phoneInput.isNotBlank()) {
                            showConfirmDialog = true
                        }
                    },
                    modifier = Modifier.fillMaxWidth().height(48.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = Error, contentColor = OnError),
                    shape = RoundedCornerShape(24.dp)
                ) {
                    Text("حذف حسابي", fontWeight = FontWeight.Bold)
                }

                if (showConfirmDialog) {
                    AlertDialog(
                        onDismissRequest = { showConfirmDialog = false },
                        title = { Text("هل أنت متأكد تماماً؟", color = Error, fontWeight = FontWeight.Bold) },
                        text = { Text("هذا الإجراء نهائي ولا يمكن التراجع عنه بأي حال من الأحوال. سيتم حذف كافة بياناتك فوراً.") },
                        confirmButton = {
                            TextButton(
                                onClick = {
                                    showConfirmDialog = false
                                    viewModel.logout()
                                }
                            ) {
                                Text("نعم، احذف حسابي", color = Error, fontWeight = FontWeight.Bold)
                            }
                        },
                        dismissButton = {
                            TextButton(onClick = { showConfirmDialog = false }) {
                                Text("إلغاء", color = OnSurfaceVariant)
                            }
                        },
                        containerColor = SurfaceContainer
                    )
                }
            }
        }
    }
}

// ==========================================
// 8. CHAT SETTINGS SCREEN
// ==========================================
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ChatSettingsScreen(
    viewModel: ChatViewModel,
    onBack: () -> Unit,
    onNavigateToWallpaper: () -> Unit
) {
    var isDarkTheme by remember { mutableStateOf(true) }
    var enterSends by remember { mutableStateOf(false) }
    var mediaVisibility by remember { mutableStateOf(true) }
    var fontSize by remember { mutableStateOf("متوسط") }

    CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
        Scaffold(
            modifier = Modifier.fillMaxSize(),
            containerColor = Background,
            topBar = {
                TopAppBar(
                    colors = TopAppBarDefaults.topAppBarColors(containerColor = SurfaceContainerLow),
                    title = { Text("إعدادات الدردشة", color = Primary, fontWeight = FontWeight.Bold) },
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
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                // Section: Display settings
                Text("شاشة العرض", color = Primary, fontWeight = FontWeight.Bold, fontSize = 14.sp)
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    colors = CardDefaults.cardColors(containerColor = SurfaceContainer.copy(alpha = 0.5f))
                ) {
                    Column(modifier = Modifier.fillMaxWidth()) {
                        Row(
                            modifier = Modifier.fillMaxWidth().padding(16.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                                Icon(Icons.Default.LightMode, contentDescription = null, tint = Secondary)
                                Text("المظهر الداكن", color = OnSurface)
                            }
                            Switch(
                                checked = isDarkTheme,
                                onCheckedChange = { isDarkTheme = it },
                                colors = SwitchDefaults.colors(checkedThumbColor = OnPrimary, checkedTrackColor = Primary)
                            )
                        }
                        HorizontalDivider(color = OutlineVariant.copy(alpha = 0.2f), modifier = Modifier.padding(horizontal = 16.dp))
                        
                        Row(
                            modifier = Modifier.fillMaxWidth().clickable(onClick = onNavigateToWallpaper).padding(16.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                                Icon(Icons.Default.Image, contentDescription = null, tint = Secondary)
                                Text("خلفية الدردشة", color = OnSurface)
                            }
                            Icon(Icons.Default.ChevronLeft, contentDescription = null, tint = OnSurfaceVariant)
                        }
                    }
                }

                // Section: Chat Settings
                Text("إعدادات المحادثة", color = Primary, fontWeight = FontWeight.Bold, fontSize = 14.sp)
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    colors = CardDefaults.cardColors(containerColor = SurfaceContainer.copy(alpha = 0.5f))
                ) {
                    Column(modifier = Modifier.fillMaxWidth()) {
                        Row(
                            modifier = Modifier.fillMaxWidth().padding(16.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column(modifier = Modifier.weight(1f).padding(end = 16.dp)) {
                                Text("مفتاح Enter للإرسال", color = OnSurface)
                                Text("يؤدي الضغط على مفتاح Enter إلى إرسال الرسالة", color = OnSurfaceVariant, fontSize = 11.sp)
                            }
                            Switch(
                                checked = enterSends,
                                onCheckedChange = { enterSends = it },
                                colors = SwitchDefaults.colors(checkedThumbColor = OnPrimary, checkedTrackColor = Primary)
                            )
                        }
                        HorizontalDivider(color = OutlineVariant.copy(alpha = 0.2f), modifier = Modifier.padding(horizontal = 16.dp))
                        
                        Row(
                            modifier = Modifier.fillMaxWidth().padding(16.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column(modifier = Modifier.weight(1f).padding(end = 16.dp)) {
                                Text("رؤية الوسائط", color = OnSurface)
                                Text("عرض الوسائط التي تم تنزيلها حديثاً في معرض الصور بهاتفك", color = OnSurfaceVariant, fontSize = 11.sp)
                            }
                            Switch(
                                checked = mediaVisibility,
                                onCheckedChange = { mediaVisibility = it },
                                colors = SwitchDefaults.colors(checkedThumbColor = OnPrimary, checkedTrackColor = Primary)
                            )
                        }
                        HorizontalDivider(color = OutlineVariant.copy(alpha = 0.2f), modifier = Modifier.padding(horizontal = 16.dp))

                        // Font size dropdown simulator
                        Row(
                            modifier = Modifier.fillMaxWidth().clickable {
                                fontSize = when(fontSize) {
                                    "صغير" -> "متوسط"
                                    "متوسط" -> "كبير"
                                    else -> "صغير"
                                }
                            }.padding(16.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                                Icon(Icons.Default.TextFields, contentDescription = null, tint = Secondary)
                                Text("حجم الخط", color = OnSurface)
                            }
                            Text(fontSize, color = Primary, fontWeight = FontWeight.Bold, fontSize = 14.sp)
                        }
                    }
                }
            }
        }
    }
}

// ==========================================
// 9. TWO-STEP VERIFICATION SCREEN
// ==========================================
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun TwoStepVerificationScreen(
    viewModel: ChatViewModel,
    onBack: () -> Unit
) {
    var isEnabled by remember { mutableStateOf(false) }
    var pinValue by remember { mutableStateOf("") }
    var showPinDialog by remember { mutableStateOf(false) }

    CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
        Scaffold(
            modifier = Modifier.fillMaxSize(),
            containerColor = Background,
            topBar = {
                TopAppBar(
                    colors = TopAppBarDefaults.topAppBarColors(containerColor = SurfaceContainerLow),
                    title = { Text("التحقق بخطوتين", color = Primary, fontWeight = FontWeight.Bold) },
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
                    .padding(24.dp),
                verticalArrangement = Arrangement.spacedBy(20.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Box(
                    modifier = Modifier
                        .size(96.dp)
                        .clip(CircleShape)
                        .background(Primary.copy(alpha = 0.1f)),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        Icons.Default.Lock,
                        contentDescription = null,
                        tint = Primary,
                        modifier = Modifier.size(48.dp)
                    )
                }

                Text(
                    text = if (isEnabled) "التحقق بخطوتين مفعّل" else "التحقق بخطوتين غير مفعّل",
                    fontWeight = FontWeight.Bold,
                    color = OnSurface,
                    fontSize = 18.sp
                )

                Text(
                    text = "لمزيد من الأمان، قم بتمكين التحقق بخطوتين لطلب رمز رقمي عند إعادة تسجيل رقم هاتفك في واتساب مجدداً.",
                    color = OnSurfaceVariant,
                    fontSize = 13.sp,
                    textAlign = TextAlign.Center,
                    lineHeight = 20.sp
                )

                HorizontalDivider(color = OutlineVariant.copy(alpha = 0.3f))

                if (!isEnabled) {
                    Button(
                        onClick = { showPinDialog = true },
                        modifier = Modifier.fillMaxWidth().height(48.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = Primary, contentColor = OnPrimary),
                        shape = RoundedCornerShape(24.dp)
                    ) {
                        Text("تمكين", fontWeight = FontWeight.Bold)
                    }
                } else {
                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        colors = CardDefaults.cardColors(containerColor = SurfaceContainer.copy(alpha = 0.5f))
                    ) {
                        Column(modifier = Modifier.fillMaxWidth()) {
                            Row(
                                modifier = Modifier.fillMaxWidth().clickable {
                                    isEnabled = false
                                    pinValue = ""
                                }.padding(16.dp),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                                    Icon(Icons.Default.Close, contentDescription = null, tint = Error)
                                    Text("تعطيل", color = Error)
                                }
                            }
                            HorizontalDivider(color = OutlineVariant.copy(alpha = 0.2f), modifier = Modifier.padding(horizontal = 16.dp))
                            
                            Row(
                                modifier = Modifier.fillMaxWidth().clickable { showPinDialog = true }.padding(16.dp),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                                    Icon(Icons.Default.Password, contentDescription = null, tint = Secondary)
                                    Text("تغيير رقم التعريف (PIN)", color = OnSurface)
                                }
                            }
                        }
                    }
                }

                if (showPinDialog) {
                    var tempPin by remember { mutableStateOf("") }
                    AlertDialog(
                        onDismissRequest = { showPinDialog = false },
                        title = { Text("أدخل رقم تعريف PIN مكون من 6 أرقام") },
                        text = {
                            OutlinedTextField(
                                value = tempPin,
                                onValueChange = { if (it.length <= 6 && it.all { char -> char.isDigit() }) tempPin = it },
                                modifier = Modifier.fillMaxWidth(),
                                placeholder = { Text("رمز PIN") },
                                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.NumberPassword),
                                visualTransformation = PasswordVisualTransformation(),
                                shape = RoundedCornerShape(12.dp)
                            )
                        },
                        confirmButton = {
                            TextButton(
                                onClick = {
                                    if (tempPin.length == 6) {
                                        pinValue = tempPin
                                        isEnabled = true
                                        showPinDialog = false
                                    }
                                }
                            ) {
                                Text("تأكيد", color = Primary)
                            }
                        },
                        dismissButton = {
                            TextButton(onClick = { showPinDialog = false }) {
                                Text("إلغاء", color = OnSurfaceVariant)
                            }
                        },
                        containerColor = SurfaceContainer
                    )
                }
            }
        }
    }
}

// ==========================================
// 10. EMAIL LOGIN SCREEN
// ==========================================
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun EmailLoginScreen(
    viewModel: ChatViewModel,
    onBack: () -> Unit
) {
    var emailInput by remember { mutableStateOf("") }
    var codeInput by remember { mutableStateOf("") }
    var codeSent by remember { mutableStateOf(false) }
    var verificationSuccess by remember { mutableStateOf(false) }

    CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
        Scaffold(
            modifier = Modifier.fillMaxSize(),
            containerColor = Background,
            topBar = {
                TopAppBar(
                    colors = TopAppBarDefaults.topAppBarColors(containerColor = SurfaceContainerLow),
                    title = { Text("تسجيل الدخول بالبريد", color = Primary, fontWeight = FontWeight.Bold) },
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
                    .padding(24.dp),
                verticalArrangement = Arrangement.spacedBy(20.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Box(
                    modifier = Modifier
                        .size(96.dp)
                        .clip(CircleShape)
                        .background(Primary.copy(alpha = 0.1f)),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        Icons.Default.Mail,
                        contentDescription = null,
                        tint = Primary,
                        modifier = Modifier.size(48.dp)
                    )
                }

                if (!verificationSuccess) {
                    if (!codeSent) {
                        Text(
                            text = "أدخل عنوان بريدك الإلكتروني لتلقي رمز التحقق السري وتسجيل الدخول إلى حسابك.",
                            color = OnSurfaceVariant,
                            fontSize = 13.sp,
                            textAlign = TextAlign.Center,
                            lineHeight = 20.sp
                        )

                        OutlinedTextField(
                            value = emailInput,
                            onValueChange = { emailInput = it },
                            modifier = Modifier.fillMaxWidth(),
                            placeholder = { Text("عنوان البريد الإلكتروني") },
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Email),
                            shape = RoundedCornerShape(12.dp)
                        )

                        Button(
                            onClick = { if (emailInput.contains("@")) codeSent = true },
                            modifier = Modifier.fillMaxWidth().height(48.dp),
                            colors = ButtonDefaults.buttonColors(containerColor = Primary, contentColor = OnPrimary),
                            shape = RoundedCornerShape(24.dp)
                        ) {
                            Text("إرسال رمز التحقق", fontWeight = FontWeight.Bold)
                        }
                    } else {
                        Text(
                            text = "تم إرسال رمز التحقق إلى بريدك الإلكتروني: $emailInput. الرجاء إدخال الرمز المكون من 6 أرقام لتسجيل الدخول.",
                            color = OnSurfaceVariant,
                            fontSize = 13.sp,
                            textAlign = TextAlign.Center,
                            lineHeight = 20.sp
                        )

                        OutlinedTextField(
                            value = codeInput,
                            onValueChange = { if (it.length <= 6 && it.all { char -> char.isDigit() }) codeInput = it },
                            modifier = Modifier.fillMaxWidth(),
                            placeholder = { Text("رمز التحقق (6 أرقام)") },
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                            shape = RoundedCornerShape(12.dp)
                        )

                        Button(
                            onClick = { if (codeInput.length == 6) verificationSuccess = true },
                            modifier = Modifier.fillMaxWidth().height(48.dp),
                            colors = ButtonDefaults.buttonColors(containerColor = Primary, contentColor = OnPrimary),
                            shape = RoundedCornerShape(24.dp)
                        ) {
                            Text("التحقق والتسجيل", fontWeight = FontWeight.Bold)
                        }

                        TextButton(onClick = { codeSent = false; codeInput = "" }) {
                            Text("تعديل البريد الإلكتروني", color = Secondary)
                        }
                    }
                } else {
                    Box(modifier = Modifier.fillMaxWidth().weight(1f), contentAlignment = Alignment.Center) {
                        Column(
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(16.dp)
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(72.dp)
                                    .clip(CircleShape)
                                    .background(Primary.copy(alpha = 0.1f)),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(Icons.Default.Check, contentDescription = null, tint = Primary, modifier = Modifier.size(36.dp))
                            }
                            Text("تم تسجيل الدخول بنجاح!", fontWeight = FontWeight.Bold, color = OnSurface, fontSize = 18.sp)
                            
                            Button(
                                onClick = onBack,
                                colors = ButtonDefaults.buttonColors(containerColor = SurfaceContainerHigh, contentColor = OnSurface),
                                shape = RoundedCornerShape(24.dp)
                            ) {
                                Text("العودة للرئيسية")
                            }
                        }
                    }
                }
            }
        }
    }
}

// ==========================================
// 11. LAST SEEN & ONLINE SCREEN
// ==========================================
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun LastSeenOnlineScreen(
    viewModel: ChatViewModel,
    onBack: () -> Unit
) {
    val currentLastSeen by viewModel.lastSeenMode.collectAsState()
    var onlineChoice by remember { mutableStateOf("SAME_AS_LAST_SEEN") } // "EVERYONE", "SAME_AS_LAST_SEEN"

    CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
        Scaffold(
            modifier = Modifier.fillMaxSize(),
            containerColor = Background,
            topBar = {
                TopAppBar(
                    colors = TopAppBarDefaults.topAppBarColors(containerColor = SurfaceContainerLow),
                    title = { Text("آخر ظهور والمتصل الآن", color = Primary, fontWeight = FontWeight.Bold) },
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
                verticalArrangement = Arrangement.spacedBy(20.dp)
            ) {
                // Section 1: Who can see my last seen
                Text("من يمكنه رؤية آخر ظهور لي", color = Primary, fontWeight = FontWeight.Bold, fontSize = 14.sp)
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    colors = CardDefaults.cardColors(containerColor = SurfaceContainer.copy(alpha = 0.5f))
                ) {
                    Column(modifier = Modifier.fillMaxWidth().padding(vertical = 8.dp)) {
                        listOf("الكل", "جهات اتصالي", "لا أحد").forEach { option ->
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clickable { viewModel.lastSeenMode.value = option }
                                    .padding(horizontal = 16.dp, vertical = 12.dp),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(option, color = OnSurface)
                                RadioButton(
                                    selected = currentLastSeen == option,
                                    onClick = { viewModel.lastSeenMode.value = option },
                                    colors = RadioButtonDefaults.colors(selectedColor = Primary)
                                )
                            }
                        }
                    }
                }

                // Section 2: Who can see when I'm online
                Text("من يمكنه رؤية حالتي عند الاتصال بالإنترنت", color = Primary, fontWeight = FontWeight.Bold, fontSize = 14.sp)
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    colors = CardDefaults.cardColors(containerColor = SurfaceContainer.copy(alpha = 0.5f))
                ) {
                    Column(modifier = Modifier.fillMaxWidth().padding(vertical = 8.dp)) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable { onlineChoice = "EVERYONE" }
                                .padding(horizontal = 16.dp, vertical = 12.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text("الكل", color = OnSurface)
                            RadioButton(
                                selected = onlineChoice == "EVERYONE",
                                onClick = { onlineChoice = "EVERYONE" },
                                colors = RadioButtonDefaults.colors(selectedColor = Primary)
                            )
                        }
                        HorizontalDivider(color = OutlineVariant.copy(alpha = 0.2f), modifier = Modifier.padding(horizontal = 16.dp))
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable { onlineChoice = "SAME_AS_LAST_SEEN" }
                                .padding(horizontal = 16.dp, vertical = 12.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text("مثل آخر ظهور", color = OnSurface)
                            RadioButton(
                                selected = onlineChoice == "SAME_AS_LAST_SEEN",
                                onClick = { onlineChoice = "SAME_AS_LAST_SEEN" },
                                colors = RadioButtonDefaults.colors(selectedColor = Primary)
                            )
                        }
                    }
                }
            }
        }
    }
}


// ==========================================
// 12. STATUS STORY PLAYER SCREEN
// ==========================================
@Composable
fun StatusViewScreen(
    sessionId: String,
    viewModel: ChatViewModel,
    onBack: () -> Unit
) {
    val sessions by viewModel.sessions.collectAsState()
    val session = sessions.find { it.id == sessionId } ?: return
    var progress by remember { mutableStateOf(0f) }
    var isPaused by remember { mutableStateOf(false) }

    LaunchedEffect(isPaused) {
        if (!isPaused) {
            val step = 0.02f
            while (progress < 1.0f) {
                kotlinx.coroutines.delay(100)
                progress += step
            }
            onBack()
        }
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Color.Black)
            .clickable { isPaused = !isPaused }
    ) {
        // Fullscreen Status Image
        AsyncImage(
            model = session.statusImageUrl,
            contentDescription = "Status Image",
            contentScale = ContentScale.Fit,
            modifier = Modifier.fillMaxSize()
        )

        // Top Overlay Header
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .statusBarsPadding()
                .padding(16.dp)
                .align(Alignment.TopCenter),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            // Linear Progress Bar Indicator
            LinearProgressIndicator(
                progress = { progress },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(4.dp)
                    .clip(RoundedCornerShape(2.dp)),
                color = Primary,
                trackColor = Color.White.copy(alpha = 0.3f),
            )

            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    AsyncImage(
                        model = session.avatarUrl,
                        contentDescription = null,
                        contentScale = ContentScale.Crop,
                        modifier = Modifier
                            .size(40.dp)
                            .clip(CircleShape)
                    )
                    Column {
                        Text(
                            text = session.name,
                            color = Color.White,
                            fontWeight = FontWeight.Bold,
                            fontSize = 14.sp
                        )
                        Text(
                            text = "منذ قليل",
                            color = Color.White.copy(alpha = 0.7f),
                            fontSize = 11.sp
                        )
                    }
                }
                IconButton(onClick = onBack) {
                    Icon(
                        imageVector = Icons.Default.Close,
                        contentDescription = "Close",
                        tint = Color.White
                    )
                }
            }
        }
    }
}
