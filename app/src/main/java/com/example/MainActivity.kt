package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.compose.animation.*
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.example.ui.*
import com.example.ui.theme.MyApplicationTheme

class MainActivity : ComponentActivity() {

    private val viewModel: ChatViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        setContent {
            MyApplicationTheme {
                val navController = rememberNavController()
                val isLoggedIn by viewModel.isLoggedIn.collectAsState()
                val isAudioCallActive by viewModel.isAudioCallActive.collectAsState()
                val isVideoCallActive by viewModel.isVideoCallActive.collectAsState()

                // Intercept calls to show calling screens globally if active
                LaunchedEffect(isLoggedIn) {
                    if (!isLoggedIn) {
                        navController.navigate("login") {
                            popUpTo(0) { inclusive = true }
                        }
                    } else {
                        navController.navigate("chats") {
                            popUpTo(0) { inclusive = true }
                        }
                    }
                }

                // Global Calling Redirection triggers
                LaunchedEffect(isAudioCallActive, isVideoCallActive) {
                    if (isAudioCallActive) {
                        navController.navigate("voice_call")
                    } else if (isVideoCallActive) {
                        navController.navigate("video_call")
                    }
                }

                NavHost(
                    navController = navController,
                    startDestination = "login",
                    modifier = Modifier.fillMaxSize()
                ) {
                    // 1. LOGIN SCREEN
                    composable("login") {
                        LoginScreen(
                            viewModel = viewModel,
                            onLoginSuccess = { viewModel.sendOTP() },
                            onNavigateToEmailLogin = { navController.navigate("email_login") }
                        )
                    }

                    // 2. CHATS / MESSAGES LIST SCREEN
                    composable("chats") {
                        ChatsScreen(
                            viewModel = viewModel,
                            onSessionSelected = { session ->
                                viewModel.selectSession(session.id)
                                navController.navigate("chat_detail/${session.id}")
                            },
                            onNavigateToUpdates = { navController.navigate("updates") },
                            onNavigateToMedia = { navController.navigate("media") },
                            onNavigateToSettings = { navController.navigate("settings") }
                        )
                    }

                    // 3. CHAT DETAIL SCREEN
                    composable(
                        route = "chat_detail/{sessionId}",
                        arguments = listOf(navArgument("sessionId") { type = NavType.StringType })
                    ) { backStackEntry ->
                        val sessionId = backStackEntry.arguments?.getString("sessionId") ?: ""
                        val sessions by viewModel.sessions.collectAsState()
                        val currentSession = sessions.find { it.id == sessionId }

                        currentSession?.let { session ->
                            ChatDetailScreen(
                                viewModel = viewModel,
                                session = session,
                                onBack = {
                                    viewModel.selectSession(null)
                                    navController.popBackStack()
                                },
                                onNavigateToLocation = { navController.navigate("location") },
                                onNavigateToAudioCall = { viewModel.startAudioCall(session.name, session.avatarUrl) },
                                onNavigateToVideoCall = { viewModel.startVideoCall(session.name, session.avatarUrl) }
                            )
                        }
                    }

                    // 4. MEDIA GALLERY SCREEN
                    composable("media") {
                        MediaGalleryScreen(
                            viewModel = viewModel,
                            onNavigateToChats = { navController.navigate("chats") { popUpTo("chats") { inclusive = false } } },
                            onNavigateToUpdates = { navController.navigate("updates") },
                            onNavigateToSettings = { navController.navigate("settings") { popUpTo("settings") { inclusive = false } } }
                        )
                    }

                    // 5. SETTINGS SCREEN
                    composable("settings") {
                        SettingsScreen(
                            viewModel = viewModel,
                            onNavigateToChats = { navController.navigate("chats") { popUpTo("chats") { inclusive = false } } },
                            onNavigateToUpdates = { navController.navigate("updates") },
                            onNavigateToMedia = { navController.navigate("media") { popUpTo("media") { inclusive = false } } },
                            onNavigateToAccount = { navController.navigate("account") },
                            onNavigateToPrivacy = { navController.navigate("privacy") },
                            onNavigateToNotifications = { navController.navigate("notifications") },
                            onNavigateToChatSettings = { navController.navigate("chat_settings") }
                        )
                    }

                    // 6. VOICE CALL SCREEN
                    composable("voice_call") {
                        VoiceCallScreen(
                            viewModel = viewModel,
                            onEndCall = {
                                viewModel.endCall()
                                navController.popBackStack()
                            }
                        )
                    }

                    // 7. VIDEO CALL SCREEN
                    composable("video_call") {
                        VideoCallScreen(
                            viewModel = viewModel,
                            onEndCall = {
                                viewModel.endCall()
                                navController.popBackStack()
                            }
                        )
                    }

                    // 8. ACCOUNT & SECURITY SCREEN
                    composable("account") {
                        AccountSecurityScreen(
                            onBack = { navController.popBackStack() },
                            onNavigateToSecurityNotifications = { navController.navigate("security_notifications") },
                            onNavigateToTwoStep = { navController.navigate("two_step_verification") },
                            onNavigateToChangeNumber = { navController.navigate("change_number") },
                            onNavigateToRequestInfo = { navController.navigate("request_account_info") },
                            onNavigateToDeleteAccount = { navController.navigate("delete_account") }
                        )
                    }

                    // 9. NOTIFICATION SETTINGS SCREEN
                    composable("notifications") {
                        NotificationSettingsScreen(
                            viewModel = viewModel,
                            onBack = { navController.popBackStack() }
                        )
                    }

                    // 10. PRIVACY SETTINGS SCREEN
                    composable("privacy") {
                        PrivacySettingsScreen(
                            viewModel = viewModel,
                            onBack = { navController.popBackStack() },
                            onNavigateToLastSeen = { navController.navigate("last_seen_online") },
                            onNavigateToBlockedContacts = { navController.navigate("blocked_contacts") }
                        )
                    }

                    // 11. SEND LOCATION SCREEN
                    composable("location") {
                        SendLocationScreen(
                            viewModel = viewModel,
                            onBack = { navController.popBackStack() }
                        )
                    }

                    // --- NEW SCREENS INTEGRATED ---
                    composable("updates") {
                        UpdatesScreen(
                            viewModel = viewModel,
                            onBack = { navController.popBackStack() },
                            onNavigateToChats = { navController.navigate("chats") { popUpTo("chats") { inclusive = false } } },
                            onNavigateToMedia = { navController.navigate("media") { popUpTo("media") { inclusive = false } } },
                            onNavigateToSettings = { navController.navigate("settings") { popUpTo("settings") { inclusive = false } } },
                            onNavigateToStatus = { sessionId -> navController.navigate("status_view/$sessionId") }
                        )
                    }

                    composable(
                        route = "status_view/{sessionId}",
                        arguments = listOf(navArgument("sessionId") { type = NavType.StringType })
                    ) { backStackEntry ->
                        val sessionId = backStackEntry.arguments?.getString("sessionId") ?: ""
                        StatusViewScreen(
                            sessionId = sessionId,
                            viewModel = viewModel,
                            onBack = { navController.popBackStack() }
                        )
                    }

                    composable("chat_settings") {
                        ChatSettingsScreen(
                            viewModel = viewModel,
                            onBack = { navController.popBackStack() },
                            onNavigateToWallpaper = { navController.navigate("chat_wallpaper") }
                        )
                    }

                    composable("chat_wallpaper") {
                        ChatWallpaperScreen(
                            viewModel = viewModel,
                            onBack = { navController.popBackStack() }
                        )
                    }

                    composable("blocked_contacts") {
                        BlockedContactsScreen(
                            viewModel = viewModel,
                            onBack = { navController.popBackStack() }
                        )
                    }

                    composable("security_notifications") {
                        SecurityNotificationsScreen(
                            viewModel = viewModel,
                            onBack = { navController.popBackStack() }
                        )
                    }

                    composable("request_account_info") {
                        RequestAccountInfoScreen(
                            viewModel = viewModel,
                            onBack = { navController.popBackStack() }
                        )
                    }

                    composable("change_number") {
                        ChangeNumberScreen(
                            viewModel = viewModel,
                            onBack = { navController.popBackStack() }
                        )
                    }

                    composable("delete_account") {
                        DeleteAccountScreen(
                            viewModel = viewModel,
                            onBack = { navController.popBackStack() }
                        )
                    }

                    composable("two_step_verification") {
                        TwoStepVerificationScreen(
                            viewModel = viewModel,
                            onBack = { navController.popBackStack() }
                        )
                    }

                    composable("email_login") {
                        EmailLoginScreen(
                            viewModel = viewModel,
                            onBack = { navController.popBackStack() }
                        )
                    }

                    composable("last_seen_online") {
                        LastSeenOnlineScreen(
                            viewModel = viewModel,
                            onBack = { navController.popBackStack() }
                        )
                    }
                }
            }
        }
    }
}
