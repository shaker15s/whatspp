package com.example.ui

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.*
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch
import okhttp3.OkHttpClient
import okhttp3.Request
import okhttp3.WebSocket
import okhttp3.WebSocketListener
import okhttp3.Response
import okhttp3.RequestBody
import okhttp3.MediaType
import okhttp3.MediaType.Companion.toMediaTypeOrNull
import okhttp3.RequestBody.Companion.toRequestBody
import org.json.JSONObject
import org.json.JSONArray
import java.util.concurrent.TimeUnit
import java.util.UUID

class ChatViewModel(application: Application) : AndroidViewModel(application) {

    private val db = AppDatabase.getDatabase(application)
    private val repository = ChatRepository(db.chatDao())

    // --- Live Network & AI Client Integration ---
    private val client = OkHttpClient.Builder()
        .connectTimeout(30, TimeUnit.SECONDS)
        .readTimeout(30, TimeUnit.SECONDS)
        .writeTimeout(30, TimeUnit.SECONDS)
        .build()

    private var webSocket: WebSocket? = null
    val isWebSocketConnected = MutableStateFlow(false)
    val webSocketStatus = MutableStateFlow("مفصول") // "مفصول", "جاري الاتصال...", "متصل 🟢"
    val isGeminiTyping = MutableStateFlow(false)
    val currentUserId = UUID.randomUUID().toString().substring(0, 6)

    // --- Authentication States ---
    private val _isLoggedIn = MutableStateFlow(false)
    val isLoggedIn: StateFlow<Boolean> = _isLoggedIn.asStateFlow()

    private val _phoneNumber = MutableStateFlow("")
    val phoneNumber: StateFlow<String> = _phoneNumber.asStateFlow()

    private val _verificationCode = MutableStateFlow("")
    val verificationCode: StateFlow<String> = _verificationCode.asStateFlow()

    private val _loginError = MutableStateFlow<String?>(null)
    val loginError: StateFlow<String?> = _loginError.asStateFlow()

    private val _otpSent = MutableStateFlow(false)
    val otpSent: StateFlow<Boolean> = _otpSent.asStateFlow()

    // --- Active Chat Sessions Flow ---
    val sessions: StateFlow<List<ChatSession>> = repository.allSessions
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = emptyList()
        )

    // --- Call Logs Flow ---
    val callLogs: StateFlow<List<CallLog>> = repository.allCallLogs
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = emptyList()
        )

    // --- Selected Session Messaging ---
    private val _selectedSessionId = MutableStateFlow<String?>(null)
    val selectedSessionId: StateFlow<String?> = _selectedSessionId.asStateFlow()

    val currentSessionMessages: StateFlow<List<ChatMessage>> = _selectedSessionId
        .flatMapLatest { id ->
            if (id != null) {
                repository.getMessagesForSession(id)
            } else {
                flowOf(emptyList())
            }
        }
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = emptyList()
        )

    // --- Active Calling States (Simulation) ---
    private val _isAudioCallActive = MutableStateFlow(false)
    val isAudioCallActive: StateFlow<Boolean> = _isAudioCallActive.asStateFlow()

    private val _isVideoCallActive = MutableStateFlow(false)
    val isVideoCallActive: StateFlow<Boolean> = _isVideoCallActive.asStateFlow()

    private val _callDurationSeconds = MutableStateFlow(252) // starts at 04:12 in screenshot
    val callDurationSeconds: StateFlow<Int> = _callDurationSeconds.asStateFlow()

    private var callTimerJob: Job? = null

    // --- Microphone / Voice Note states ---
    private val _isVoiceRecording = MutableStateFlow(false)
    val isVoiceRecording: StateFlow<Boolean> = _isVoiceRecording.asStateFlow()

    // --- User Profile Settings ---
    private val _userProfileName = MutableStateFlow("Julian Vance")
    val userProfileName: StateFlow<String> = _userProfileName.asStateFlow()

    private val _userProfileEmail = MutableStateFlow("julian.vance@executive.corp")
    val userProfileEmail: StateFlow<String> = _userProfileEmail.asStateFlow()

    private val _userProfileAvatar = MutableStateFlow("https://lh3.googleusercontent.com/aida-public/AB6AXuDWYNEaaAjJBBNzXjVNo6Xwa83vdIyw_76MjWaS4kV6V2PWPqRgTzfSGwNZb1sIkHaZLMnYV-MfCdo8D0BnfZIWhZ65IG1vi-NB4VfyeQQYpW_gaMo12LMK9-D0VJhYOqV_ivOU9Yd-xH2d9QmDvZlYIm912n2qpHuMIEtscvVuHxdPNT1eLQa9oLlyYfxIEs-eFyeWIyDa3U95TN-gl97F8lGrxQI3LIlYdlGxvNQL90L4yBLkxJ556AVAjnrbwu8cRpbPp3O8ayc")
    val userProfileAvatar: StateFlow<String> = _userProfileAvatar.asStateFlow()

    val userHasStatus = MutableStateFlow(false)
    val userStatusImageUrl = MutableStateFlow("")

    fun updateUserStatus(hasStatus: Boolean, url: String) {
        userHasStatus.value = hasStatus
        userStatusImageUrl.value = url
    }

    // --- Local Settings Toggles ---
    // Privacy
    val lastSeenMode = MutableStateFlow("الكل")
    val profilePhotoMode = MutableStateFlow("جهات اتصالي")
    val aboutMode = MutableStateFlow("الكل")
    val disappearingMessagesTimer = MutableStateFlow("إيقاف")
    val blockedContactsCount = MutableStateFlow(12)
    val fingerprintLockEnabled = MutableStateFlow(true)

    // Notifications
    val msgRingtone = MutableStateFlow("الافتراضية (Skyline)")
    val msgVibratePattern = MutableStateFlow("افتراضي")
    val msgPopupEnabled = MutableStateFlow(true)
    val msgPriorityEnabled = MutableStateFlow(true)
    val groupRingtone = MutableStateFlow("الافتراضية")
    val callRingtone = MutableStateFlow("الافتراضية (Harmony)")
    val callVibratePattern = MutableStateFlow("افتراضي")

    init {
        // Automatically prepopulate database on first initialization
        viewModelScope.launch {
            repository.prepopulateIfEmpty()
        }
    }

    // --- Authentication Actions ---
    fun setPhoneNumber(num: String) {
        _phoneNumber.value = num
        _loginError.value = null
    }

    fun setVerificationCode(code: String) {
        _verificationCode.value = code
        _loginError.value = null
    }

    fun sendOTP() {
        if (_phoneNumber.value.isBlank() || _phoneNumber.value.length < 8) {
            _loginError.value = "الرجاء إدخال رقم هاتف صحيح."
            return
        }
        viewModelScope.launch {
            _otpSent.value = true
            delay(1500) // loading animation
            _otpSent.value = false
            _isLoggedIn.value = true // automatically logs in for prototype simplicity
        }
    }

    fun logout() {
        _isLoggedIn.value = false
        _phoneNumber.value = ""
        _verificationCode.value = ""
        _otpSent.value = false
    }

    // --- Chat Session Selection Actions ---
    fun selectSession(sessionId: String?) {
        _selectedSessionId.value = sessionId
        if (sessionId != null) {
            viewModelScope.launch {
                repository.clearUnreadCount(sessionId)
            }
            if (sessionId == "global_websocket_chat") {
                connectWebSocket()
                com.example.data.FirestoreManager.startGlobalChatSync(repository.getDao(), currentUserId)
            } else {
                disconnectWebSocket()
                com.example.data.FirestoreManager.stopGlobalChatSync()
            }
        } else {
            disconnectWebSocket()
            com.example.data.FirestoreManager.stopGlobalChatSync()
        }
    }

    // --- WebSocket Connection Management ---
    fun connectWebSocket() {
        if (isWebSocketConnected.value) return
        webSocketStatus.value = "جاري الاتصال..."
        
        val request = Request.Builder()
            .url("wss://demo.piesocket.com/v3/channel_1?api_key=o7zgoZof996ol7xfeW96fH8XiswXAdL9bX8YfV9h&notify_self")
            .build()
            
        webSocket = client.newWebSocket(request, object : WebSocketListener() {
            override fun onOpen(webSocket: WebSocket, response: Response) {
                isWebSocketConnected.value = true
                webSocketStatus.value = "متصل 🟢"
                
                // Send system join message
                sendWebSocketMessage("انضم Julian Vance إلى غرفة الدردشة! 👋", isSystem = true)
            }
            
            override fun onMessage(webSocket: WebSocket, text: String) {
                viewModelScope.launch {
                    try {
                        val json = JSONObject(text)
                        if (json.has("senderId")) {
                            val senderId = json.getString("senderId")
                            if (senderId != currentUserId) {
                                val senderName = json.optString("senderName", "مستخدم مجهول")
                                val messageText = json.optString("text", "")
                                if (messageText.isNotBlank()) {
                                    val incomingMessage = ChatMessage(
                                        sessionId = "global_websocket_chat",
                                        messageText = "👤 $senderName: $messageText",
                                        messageType = "TEXT",
                                        timestamp = System.currentTimeMillis(),
                                        isFromMe = false,
                                        status = "READ"
                                    )
                                    repository.insertMessage(incomingMessage)
                                }
                            }
                        }
                    } catch (e: Exception) {
                        // Raw text message or non-conforming JSON
                        if (text.isNotBlank() && !text.startsWith("{")) {
                            val incomingMessage = ChatMessage(
                                sessionId = "global_websocket_chat",
                                messageText = text,
                                messageType = "TEXT",
                                timestamp = System.currentTimeMillis(),
                                isFromMe = false,
                                status = "READ"
                            )
                            repository.insertMessage(incomingMessage)
                        }
                    }
                }
            }
            
            override fun onClosed(webSocket: WebSocket, code: Int, reason: String) {
                isWebSocketConnected.value = false
                webSocketStatus.value = "مفصول"
            }
            
            override fun onFailure(webSocket: WebSocket, t: Throwable, response: Response?) {
                isWebSocketConnected.value = false
                webSocketStatus.value = "فشل الاتصال 🔴"
            }
        })
    }

    fun disconnectWebSocket() {
        webSocket?.close(1000, "User left")
        webSocket = null
        isWebSocketConnected.value = false
        webSocketStatus.value = "مفصول"
    }

    private fun sendWebSocketMessage(messageText: String, isSystem: Boolean = false) {
        val socket = webSocket ?: return
        try {
            val json = JSONObject()
            json.put("senderId", currentUserId)
            json.put("senderName", if (isSystem) "نظام" else _userProfileName.value)
            json.put("senderAvatar", if (isSystem) "" else _userProfileAvatar.value)
            json.put("text", messageText)
            socket.send(json.toString())
        } catch (e: Exception) {
            e.printStackTrace()
        }
    }

    override fun onCleared() {
        super.onCleared()
        disconnectWebSocket()
    }

    // --- Gemini API Live Connection ---
    private fun callGeminiAPI(userPrompt: String) {
        viewModelScope.launch {
            isGeminiTyping.value = true
            val apiKey = com.example.BuildConfig.GEMINI_API_KEY
            if (apiKey.isBlank() || apiKey == "MY_GEMINI_API_KEY") {
                delay(1000)
                val reply = ChatMessage(
                    sessionId = "gemini_ai",
                    messageText = "⚠️ لم يتم تكوين مفتاح Gemini API Key بشكل صحيح في لوحة الأسرار (Secrets panel). يرجى إضافة مفتاح صالح للاتصال بالذكاء الاصطناعي الحقيقي ومتابعة الحديث الحقيقي.",
                    messageType = "TEXT",
                    timestamp = System.currentTimeMillis(),
                    isFromMe = false,
                    status = "READ"
                )
                repository.insertMessage(reply)
                isGeminiTyping.value = false
                return@launch
            }

            try {
                // Construct JSON Request for Gemini API Content Generation
                val jsonRequestBody = JSONObject()
                val contentsArray = JSONArray()
                val contentObj = JSONObject()
                val partsArray = JSONArray()
                val partObj = JSONObject()
                
                partObj.put("text", userPrompt)
                partsArray.put(partObj)
                contentObj.put("parts", partsArray)
                contentsArray.put(contentObj)
                jsonRequestBody.put("contents", contentsArray)

                // Friendly Arabic system prompt instructions
                val systemInstructionObj = JSONObject()
                val systemPartsArray = JSONArray()
                val systemPartObj = JSONObject()
                systemPartObj.put("text", "أنت صديق حقيقي مرح ومتعاون للغاية تتكلم باللغة العربية بأسلوب طبيعي جداً وسلس كصديق مقرب. تجنب تماماً الأسلوب الجاف أو الآلي وصيغ المساعدة الرسمية. عبر عن مشاعرك واستخدم الرموز التعبيرية (Emojis) وكن تفاعلياً ومسلياً وجذاباً للغاية.")
                systemPartsArray.put(systemPartObj)
                systemInstructionObj.put("parts", systemPartsArray)
                jsonRequestBody.put("systemInstruction", systemInstructionObj)

                val mediaType = "application/json; charset=utf-8".toMediaTypeOrNull()
                val body = jsonRequestBody.toString().toRequestBody(mediaType)
                
                val request = Request.Builder()
                    .url("https://generativelanguage.googleapis.com/v1beta/models/gemini-3.5-flash:generateContent?key=$apiKey")
                    .post(body)
                    .build()

                kotlinx.coroutines.withContext(kotlinx.coroutines.Dispatchers.IO) {
                    client.newCall(request).execute().use { response ->
                        if (!response.isSuccessful) {
                            val errorBody = response.body?.string() ?: ""
                            throw Exception("رمز الخطأ ${response.code}: $errorBody")
                        }
                        val responseBodyString = response.body?.string() ?: throw Exception("استجابة فارغة")
                        val jsonResponse = JSONObject(responseBodyString)
                        val candidates = jsonResponse.getJSONArray("candidates")
                        val firstCandidate = candidates.getJSONObject(0)
                        val content = firstCandidate.getJSONObject("content")
                        val parts = content.getJSONArray("parts")
                        val replyText = parts.getJSONObject(0).getString("text")

                        val replyMessage = ChatMessage(
                            sessionId = "gemini_ai",
                            messageText = replyText,
                            messageType = "TEXT",
                            timestamp = System.currentTimeMillis(),
                            isFromMe = false,
                            status = "READ"
                        )
                        repository.insertMessage(replyMessage)
                        com.example.data.FirestoreManager.saveMessage(replyMessage, "gemini_ai", "Gemini AI")
                    }
                }
            } catch (e: Exception) {
                val errorMessage = "⚠️ خطأ أثناء الاتصال بالذكاء الاصطناعي: ${e.localizedMessage ?: "فشل الاتصال بالإنترنت"}"
                val replyMessage = ChatMessage(
                    sessionId = "gemini_ai",
                    messageText = errorMessage,
                    messageType = "TEXT",
                    timestamp = System.currentTimeMillis(),
                    isFromMe = false,
                    status = "READ"
                )
                repository.insertMessage(replyMessage)
                com.example.data.FirestoreManager.saveMessage(replyMessage, "gemini_ai", "Gemini AI")
            } finally {
                isGeminiTyping.value = false
            }
        }
    }

    // --- Messaging Actions ---
    fun sendMessage(text: String, type: String = "TEXT", mediaUrl: String? = null, voiceDuration: String? = null, latitude: Double? = null, longitude: Double? = null, locationName: String? = null, contactName: String? = null, contactPhone: String? = null) {
        val sessionId = _selectedSessionId.value ?: return
        viewModelScope.launch {
            val message = ChatMessage(
                sessionId = sessionId,
                messageText = text,
                messageType = type,
                timestamp = System.currentTimeMillis(),
                isFromMe = true,
                status = "SENT",
                mediaUrl = mediaUrl,
                voiceDuration = voiceDuration,
                latitude = latitude,
                longitude = longitude,
                locationName = locationName,
                contactName = contactName,
                contactPhone = contactPhone
            )
            repository.insertMessage(message)
            
            // Sync user profile first if needed, then sync message
            com.example.data.FirestoreManager.saveUserProfile(currentUserId, _userProfileName.value, _userProfileEmail.value, _userProfileAvatar.value)
            com.example.data.FirestoreManager.saveMessage(message, currentUserId, _userProfileName.value)

            if (sessionId == "global_websocket_chat") {
                sendWebSocketMessage(text)
            } else if (sessionId == "gemini_ai" && type == "TEXT") {
                callGeminiAPI(text)
            } else if (sessionId == "alex_rivera" && type == "TEXT") {
                simulateReply(sessionId, text)
            }
        }
    }

    private fun simulateReply(sessionId: String, userText: String) {
        viewModelScope.launch {
            delay(3000) // realistic typing delay
            val replyText = when {
                userText.contains("مرحبا") || userText.contains("هلا") -> "أهلاً بك! كيف يمكنني مساعدتك اليوم؟"
                userText.contains("شكر") -> "على الرحب والسعة! يسعدني جداً التعاون معك."
                userText.contains("المشروع") || userText.contains("العلامة") -> "بالفعل أصول العلامة التجارية الزمردية تبدو رائعة، ونحن جاهزون لإطلاق النموذج الأولي قريباً!"
                else -> "شكراً على رسالتك! سأقوم بمراجعة التفاصيل والرد عليك في أقرب وقت ممكن. 👍"
            }
            val message = ChatMessage(
                sessionId = sessionId,
                messageText = replyText,
                messageType = "TEXT",
                timestamp = System.currentTimeMillis(),
                isFromMe = false,
                status = "READ"
            )
            repository.insertMessage(message)
            com.example.data.FirestoreManager.saveMessage(message, "alex_rivera", "أليكس ريفيرا")
        }
    }

    fun toggleVoiceRecording() {
        _isVoiceRecording.value = !_isVoiceRecording.value
        // If recording finished, send a mock voice message
        if (!_isVoiceRecording.value) {
            sendMessage(
                text = "0:12 Voice Note",
                type = "VOICE",
                voiceDuration = "0:12"
            )
        }
    }

    // --- Call Actions ---
    fun startAudioCall(name: String, avatarUrl: String) {
        _isAudioCallActive.value = true
        _isVideoCallActive.value = false
        _callDurationSeconds.value = 252 // Reset starting duration
        startCallTimer()

        viewModelScope.launch {
            repository.insertCallLog(
                CallLog(
                    name = name,
                    avatarUrl = avatarUrl,
                    timestamp = System.currentTimeMillis(),
                    duration = "00:00",
                    isIncoming = false,
                    isVideo = false,
                    status = "COMPLETED"
                )
            )
        }
    }

    fun startVideoCall(name: String, avatarUrl: String) {
        _isVideoCallActive.value = true
        _isAudioCallActive.value = false
        _callDurationSeconds.value = 0 // Reset
        startCallTimer()

        viewModelScope.launch {
            repository.insertCallLog(
                CallLog(
                    name = name,
                    avatarUrl = avatarUrl,
                    timestamp = System.currentTimeMillis(),
                    duration = "00:00",
                    isIncoming = false,
                    isVideo = true,
                    status = "COMPLETED"
                )
            )
        }
    }

    fun endCall() {
        _isAudioCallActive.value = false
        _isVideoCallActive.value = false
        stopCallTimer()
    }

    private fun startCallTimer() {
        stopCallTimer()
        callTimerJob = viewModelScope.launch {
            while (true) {
                delay(1000)
                _callDurationSeconds.value += 1
            }
        }
    }

    private fun stopCallTimer() {
        callTimerJob?.cancel()
        callTimerJob = null
    }

    // --- Profile Editing Action ---
    fun updateProfile(name: String, email: String, avatarUrl: String) {
        _userProfileName.value = name
        _userProfileEmail.value = email
        _userProfileAvatar.value = avatarUrl
        com.example.data.FirestoreManager.saveUserProfile(currentUserId, name, email, avatarUrl)
    }
}
