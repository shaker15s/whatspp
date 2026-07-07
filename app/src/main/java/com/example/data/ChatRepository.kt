package com.example.data

import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.map

class ChatRepository(private val chatDao: ChatDao) {

    fun getDao(): ChatDao = chatDao

    val allSessions: Flow<List<ChatSession>> = chatDao.getAllSessions()
    val allCallLogs: Flow<List<CallLog>> = chatDao.getAllCallLogs()

    fun getMessagesForSession(sessionId: String): Flow<List<ChatMessage>> =
        chatDao.getMessagesForSession(sessionId)

    suspend fun insertMessage(message: ChatMessage) {
        chatDao.insertMessage(message)
        // Also update the session's last message and last message time
        val lastMsgText = when (message.messageType) {
            "IMAGE" -> "Sent an image"
            "VOICE" -> "🎤 Voice message (${message.voiceDuration ?: "0:12"})"
            "STICKER" -> "🎨 Sticker"
            "LOCATION" -> "📍 Location"
            "CONTACT" -> "👤 Contact card"
            else -> message.messageText
        }
        chatDao.updateLastMessage(message.sessionId, lastMsgText, message.timestamp, if (message.isFromMe) 0 else 1)
    }

    suspend fun insertSession(session: ChatSession) {
        chatDao.insertSession(session)
    }

    suspend fun clearUnreadCount(sessionId: String) {
        chatDao.clearUnreadCount(sessionId)
    }

    suspend fun insertCallLog(callLog: CallLog) {
        chatDao.insertCallLog(callLog)
    }

    suspend fun prepopulateIfEmpty() {
        // Check if sessions list is empty
        val currentSessions = chatDao.getAllSessions().first()
        if (currentSessions.isEmpty()) {
            val now = System.currentTimeMillis()
            val tenMinsAgo = now - 10 * 60 * 1000
            val oneHourAgo = now - 60 * 60 * 1000
            val oneDayAgo = now - 24 * 60 * 60 * 1000
            val twoDaysAgo = now - 48 * 60 * 60 * 1000

            // 1. Prepopulate Sessions
            val sessions = listOf(
                ChatSession(
                    id = "global_websocket_chat",
                    name = "غرفة الدردشة المفتوحة (WebSocket Live 🟢)",
                    avatarUrl = "https://lh3.googleusercontent.com/aida-public/AB6AXuD8k3zWeG2ubzVbqmQXu2SdaQYymUdOX3M4SSYQzuuq37nOulN3Ak3_qOrSGAQKqitxDRhXUXDEcQO6OQGoXcrqCLbBji68CmSnGRkHYeYLHg1mY9Tlk7bg5VcojmUqnF5ssfhN79WaJlVGHkclxcCLaC-sodmAF_lWjJZLd4ObAeRTpIBDw622pf-10fgRrD6j38xGQnqc30XME5oNPuPCSPcjAdV1eqb0zlIE1uykjYAFdImlYRvz6qcQs6E6rhf0vw8ZVA9it5k",
                    lastMessage = "دردش بشكل مباشر مع مستخدمين حقيقيين عبر الـ WebSocket!",
                    lastMessageTime = now,
                    unreadCount = 1,
                    isOnline = true,
                    hasStatus = false
                ),
                ChatSession(
                    id = "gemini_ai",
                    name = "مساعد الذكاء الاصطناعي الذكي (Gemini AI 🤖)",
                    avatarUrl = "https://lh3.googleusercontent.com/aida-public/AB6AXuAMPQq63aycqK37dTFRWV3c0N-yXZDua6pI8d49dx0ULb7ffU46io4fiY-5WRoYVryX7-tk1862I-nw1QAHyN-qPUvSbRb9rFxXyuIUcYv5xbYm0zdD0EZ2i7WWJ-4FlVAVL--51tmca_caW6s7juzU1icCGvjtQ0bALXvfFxhnoc0-TwiiUucSPTk2XAS4dVJCHZsAJOC0M8ZIkTrtvZJBEVS9SRYyyaC5VN5JmGKvCtMTEWRdu7LjCDikPF7AWiUQywvOo70Gyzs",
                    lastMessage = "مرحباً! أنا هنا للتحدث معك ومساعدتك بكل ما تحتاجه بشكل حقيقي ذكي.",
                    lastMessageTime = now - 60 * 1000,
                    unreadCount = 0,
                    isOnline = true,
                    hasStatus = false
                ),
                ChatSession(
                    id = "alex_rivera",
                    name = "أليكس ريفيرا",
                    avatarUrl = "https://lh3.googleusercontent.com/aida-public/AB6AXuBaSyZDlxQAJZvKOaeqB2ecDdMqwgZj5A-4YllhdV2jBhvJNQwKLa_Z2w_ggtwu_98oa6gNO9CwycAkJg7d-nuXBYYt6UigdryR5rwaxu8cBbgk5vpDtLh45oqxIUZQALmwc59tTsx62IQDLpMHgy1KvpstC1kc40qs0PJU6EZA-I5TsbWUoVfVwNwCdl9KtTi_WiIfxok9xZerRAGUI-LlNpikfzCwMliy3D0ucV1sOSBxh8h9EYkBn_iN-9hJf8kLf07_Psn3jFs",
                    lastMessage = "Love the first one! It feels very \"premium communication\". Let's go with that for the hero section.",
                    lastMessageTime = tenMinsAgo,
                    unreadCount = 0,
                    isOnline = true,
                    hasStatus = true,
                    statusImageUrl = "https://lh3.googleusercontent.com/aida-public/AB6AXuCdWiBHtZtDi0m3t8CYuvUudr8GicwFqe1S01wy9iJ8gQ90PSUng3WQR-nNRS6FIBIEEl6Xc287f2XdQIIoPeV70TlFOsRnUhKEkHETAArrr57pusdR0EU_2OYK9s76yHP0MueL_BNf2b7arUdKWM-vSlaD70MUEbhHBjn5yqgfIGWWu_05bSWdVxUeivmTJ0rmyd155YMeYkrT5YXZ9YwvgqBA7VThWXVtqekP6jsQh94qoMjO3oswy_h6EqWYBL9oiFkkLaWzDqA"
                ),
                ChatSession(
                    id = "julian_vance",
                    name = "Julian Vance",
                    avatarUrl = "https://lh3.googleusercontent.com/aida-public/AB6AXuBiugcJl_iXB9SiqwZEKVxiJlVjZ3bJ0073g9y2hErLzCtelXee0f6UcEh5TQELTi5q7h2b4n-LX5BRE5BrZnBNcFF2jPOymY98NOHV1yCVdkp_yJ1ViABr3GvWQjduHu58lMRgeyFWkNzC01wq2YUno1J4qwAxVYeUoIx-zZiwaLLHGHInvmOScFeh4oMfTCiWfiplwzO8GEA-NTiiIB_GqEhhcyqPnp0ER1ayr8a2YTjF4I16icHlPpjpAh1iLSMBgC83tGMcsFA",
                    lastMessage = "The quarterly results are looking better than expected...",
                    lastMessageTime = oneHourAgo,
                    unreadCount = 2,
                    isOnline = true,
                    hasStatus = false
                ),
                ChatSession(
                    id = "elena_rodriguez",
                    name = "Elena Rodriguez",
                    avatarUrl = "https://lh3.googleusercontent.com/aida-public/AB6AXuDmCz5X4omrwJRHhONCfSFkr2CXY1zeyp8a1_aRK-UA3PY8PMzI6IZ2USHI7-qTVItXwVJndDr2Y6lfHyTFK7Wv4_QFjx4UfJak61ceHiw9jTTl9iarFAB82OePJ_OPD5JCsTkdzKMcHCMQEZ7mybkOF08l4YTzEXd57tAMbApjt39oICrCUgOkT9o0kCtSvdRyLKjkR1p-9wSO-OsmQMbPHY3_WSxdK0IAJtWeL-x0_GtFzTdBPAzq6KvcB66bJhGNUj4qoVDbnNo",
                    lastMessage = "Sent an attachment: branding_v2.pdf",
                    lastMessageTime = oneHourAgo - 30 * 60 * 1000,
                    unreadCount = 0,
                    isOnline = false,
                    hasStatus = false
                ),
                ChatSession(
                    id = "marcus_thorne",
                    name = "Marcus Thorne",
                    avatarUrl = "https://lh3.googleusercontent.com/aida-public/AB6AXuBLsgcWTz54l6bEX6_o9w6RfIm8IPFO-HeSjOtxifpOBSkcT9ly66yR8ZdMKZKTFgtPzOvKpoOa9SbEJAhzdIZ41xi7uIhYh3Mg9mCrRwP9eE4-GBAJae6DAYqPHqTJWsSS9i6gmUHzswGf5CHvmeIFiSlvXoe_UFA7kPVwWF2accU-ggMEn4s_lqQ7xl4XPDPEKVNdwlpcPtM1Iyi_52Kd13qWRUgZv3ooNOTdOiyvOqw5-EaNo5ofsD1kfX2NXgJi3YwnXnKdu1U",
                    lastMessage = "Let's catch up on the merger details when you're back.",
                    lastMessageTime = oneDayAgo,
                    unreadCount = 0,
                    isOnline = false,
                    hasStatus = false
                ),
                ChatSession(
                    id = "sarah_chen",
                    name = "Sarah Chen",
                    avatarUrl = "https://lh3.googleusercontent.com/aida-public/AB6AXuBt8R3RWO93sm0OlKY6keZYOS0ohndk4GoyNTl_zAN6U5g_589KaxKl7e9pQbCAfePVI67ilaWzkwrHcPYPTr4Tcd4amVswP5xqBNSc2T8iwJ1WDMIjcHA8df2GJdo4zz8ZOMzNoXqDPADqD8cJ7S12bIadkeEf-rHWNOsHIJSBRmxgCn59f2LVQrKqnXe6SD76NXlQf8iBUR8_rfA9bKMCQKWzLhWV3BxAuA5pPtRgLhGYRHFnkGJiXAEjSvHJX0dVJipC0lUr_48",
                    lastMessage = "Perfect, see you in the boardroom at 2.",
                    lastMessageTime = oneDayAgo - 4 * 60 * 60 * 1000,
                    unreadCount = 0,
                    isOnline = true,
                    hasStatus = false
                ),
                ChatSession(
                    id = "leo_dupont",
                    name = "Leo Dupont",
                    avatarUrl = "https://lh3.googleusercontent.com/aida-public/AB6AXuCTr701CNkOPKKkBQU4Q2VlsVCncnDm_Crcr7X7RiD1moUY2J28AsGKTccZOQFNViTtePRImNGY8Z3FVJ9zFkkQ23q2QZynEKGMQD-qnrsN6OEYDUHPF_qkJCxLr5vxgfmpDBvGEQlOzN9olJv9Q9WDo-tVghBb7-Yywnw-9bDiEvM7E8hKDTtvJQQZAg5zQnA3MOtmXpHDoYmRfbyazRv9ogPTA8iqz0yqwZNQzAZEAk7ykzZNN0F3m8aZmzeSBBHQHyK--wCzHLI",
                    lastMessage = "The new campaign assets are ready for review.",
                    lastMessageTime = twoDaysAgo,
                    unreadCount = 0,
                    isOnline = false,
                    hasStatus = false
                ),
                ChatSession(
                    id = "sofia_klein",
                    name = "Sofia Klein",
                    avatarUrl = "https://lh3.googleusercontent.com/aida-public/AB6AXuAMPQq63aycqK37dTFRWV3c0N-yXZDua6pI8d49dx0ULb7ffU46io4fiY-5WRoYVryX7-tk1862I-nw1QAHyN-qPUvSbRb9rFxXyuIUcYv5xbYm0zdD0EZ2i7WWJ-4FlVAVL--51tmca_caW6s7juzU1icCGvjtQ0bALXvfFxhnoc0-TwiiUucSPTk2XAS4dVJCHZsAJOC0M8ZIkTrtvZJBEVS9SRYyyaC5VN5JmGKvCtMTEWRdu7LjCDikPF7AWiUQywvOo70Gyzs",
                    lastMessage = "Can we hop on a quick call?",
                    lastMessageTime = twoDaysAgo - 2 * 60 * 60 * 1000,
                    unreadCount = 0,
                    isOnline = false,
                    hasStatus = false
                )
            )
            chatDao.insertSessions(sessions)

            // 2. Prepopulate Chat Messages for Alex Rivera and Live features
            val messages = listOf(
                ChatMessage(
                    sessionId = "global_websocket_chat",
                    messageText = "مرحباً بك في غرفة الدردشة العامة المفتوحة! 🟢 هُنا يمكنك التحدث مع مستخدمين حقيقيين يقومون بتشغيل التطبيق في نفس الوقت، من خلال اتصال WebSocket حيّ ومباشر.",
                    messageType = "TEXT",
                    timestamp = now - 5 * 60 * 1000,
                    isFromMe = false,
                    status = "READ"
                ),
                ChatMessage(
                    sessionId = "gemini_ai",
                    messageText = "مرحباً بك! أنا مساعدك الذكي ومبرمج هنا للإجابة عن أسئلتك، ومشاركتك الآراء ومناقشة أي فكرة تخطر ببالك في محادثة ذكية وتفاعلية كاملة وعبر اتصال مباشر بالإنترنت 🤖 كيف يمكنني مساعدتك اليوم؟",
                    messageType = "TEXT",
                    timestamp = now - 4 * 60 * 1000,
                    isFromMe = false,
                    status = "READ"
                ),
                ChatMessage(
                    sessionId = "alex_rivera",
                    messageText = "مرحباً! هل أتيحت لك الفرصة لإلقاء نظرة على أصول العلامة التجارية الجديدة التي أرسلتها؟ 🎨",
                    messageType = "TEXT",
                    timestamp = tenMinsAgo - 6 * 60 * 1000,
                    isFromMe = false,
                    status = "READ"
                ),
                ChatMessage(
                    sessionId = "alex_rivera",
                    messageText = "أقوم بفتحها الآن. لوحة الألوان الزمردية تبدو مذهلة. تأثيرات الزجاج المصقول لمسة رائعة!",
                    messageType = "TEXT",
                    timestamp = tenMinsAgo - 3 * 60 * 1000,
                    isFromMe = true,
                    status = "READ"
                ),
                ChatMessage(
                    sessionId = "alex_rivera",
                    messageText = "Check out these renders for the landing page background.",
                    messageType = "IMAGE",
                    timestamp = tenMinsAgo - 2 * 60 * 1000,
                    isFromMe = false,
                    status = "READ",
                    mediaUrl = "https://lh3.googleusercontent.com/aida-public/AB6AXuBEowk4i5KLL38MnvxCVPyC62v505xhUE3peEKibtjiPm7HTGzPvTpG74Kgmn-zSlNffK929plKQYNiMfKSy7GJwPxhkSlJgZpCyY5eQX70G--GVSQrjwPg_MV_CU5x4SBlmhyXrdy9pE4WBFcR82m5uZRcQ_RbF65wHuS2CXtQB-4qRp2ZwYNVWJgpGXMJu0GHJzEwuJ5YIHmUiBA8q3BevhqY98ZaPF5snadu2oyFwDlBlJnxEo2yYbO_QhpYKsp1cuRK-2I_M2A"
                ),
                ChatMessage(
                    sessionId = "alex_rivera",
                    messageText = "0:12 Voice message",
                    messageType = "VOICE",
                    timestamp = tenMinsAgo - 90 * 1000,
                    isFromMe = false,
                    status = "READ",
                    voiceDuration = "0:12"
                ),
                ChatMessage(
                    sessionId = "alex_rivera",
                    messageText = "Green Thumbs Up character",
                    messageType = "STICKER",
                    timestamp = tenMinsAgo - 60 * 1000,
                    isFromMe = false,
                    status = "READ",
                    mediaUrl = "https://lh3.googleusercontent.com/aida-public/AB6AXuD8k3zWeG2ubzVbqmQXu2SdaQYymUdOX3M4SSYQzuuq37nOulN3Ak3_qOrSGAQKqitxDRhXUXDEcQO6OQGoXcrqCLbBji68CmSnGRkHYeYLHg1mY9Tlk7bg5VcojmUqnF5ssfhN79WaJlVGHkclxcCLaC-sodmAF_lWjJZLd4ObAeRTpIBDw622pf-10fgRrD6j38xGQnqc30XME5oNPuPCSPcjAdV1eqb0zlIE1uykjYAFdImlYRvz6qcQs6E6rhf0vw8ZVA9it5k"
                ),
                ChatMessage(
                    sessionId = "alex_rivera",
                    messageText = "Love the first one! It feels very \"premium communication\". Let's go with that for the hero section.",
                    messageType = "TEXT",
                    timestamp = tenMinsAgo,
                    isFromMe = true,
                    status = "READ"
                )
            )
            for (msg in messages) {
                chatDao.insertMessage(msg)
            }

            // 3. Prepopulate Call Logs
            val callLogs = listOf(
                CallLog(
                    name = "أليكس ريفيرا",
                    avatarUrl = "https://lh3.googleusercontent.com/aida-public/AB6AXuBaSyZDlxQAJZvKOaeqB2ecDdMqwgZj5A-4YllhdV2jBhvJNQwKLa_Z2w_ggtwu_98oa6gNO9CwycAkJg7d-nuXBYYt6UigdryR5rwaxu8cBbgk5vpDtLh45oqxIUZQALmwc59tTsx62IQDLpMHgy1KvpstC1kc40qs0PJU6EZA-I5TsbWUoVfVwNwCdl9KtTi_WiIfxok9xZerRAGUI-LlNpikfzCwMliy3D0ucV1sOSBxh8h9EYkBn_iN-9hJf8kLf07_Psn3jFs",
                    timestamp = now - 5 * 60 * 60 * 1000,
                    duration = "04:14",
                    isIncoming = true,
                    isVideo = false,
                    status = "COMPLETED"
                ),
                CallLog(
                    name = "Julian Vance",
                    avatarUrl = "https://lh3.googleusercontent.com/aida-public/AB6AXuBiugcJl_iXB9SiqwZEKVxiJlVjZ3bJ0073g9y2hErLzCtelXee0f6UcEh5TQELTi5q7h2b4n-LX5BRE5BrZnBNcFF2jPOymY98NOHV1yCVdkp_yJ1ViABr3GvWQjduHu58lMRgeyFWkNzC01wq2YUno1J4qwAxVYeUoIx-zZiwaLLHGHInvmOScFeh4oMfTCiWfiplwzO8GEA-NTiiIB_GqEhhcyqPnp0ER1ayr8a2YTjF4I16icHlPpjpAh1iLSMBgC83tGMcsFA",
                    timestamp = now - 24 * 60 * 60 * 1000,
                    duration = "02:15",
                    isIncoming = false,
                    isVideo = true,
                    status = "COMPLETED"
                ),
                CallLog(
                    name = "أليكس ريفيرا",
                    avatarUrl = "https://lh3.googleusercontent.com/aida-public/AB6AXuBaSyZDlxQAJZvKOaeqB2ecDdMqwgZj5A-4YllhdV2jBhvJNQwKLa_Z2w_ggtwu_98oa6gNO9CwycAkJg7d-nuXBYYt6UigdryR5rwaxu8cBbgk5vpDtLh45oqxIUZQALmwc59tTsx62IQDLpMHgy1KvpstC1kc40qs0PJU6EZA-I5TsbWUoVfVwNwCdl9KtTi_WiIfxok9xZerRAGUI-LlNpikfzCwMliy3D0ucV1sOSBxh8h9EYkBn_iN-9hJf8kLf07_Psn3jFs",
                    timestamp = now - 48 * 60 * 60 * 1000,
                    duration = "00:00",
                    isIncoming = true,
                    isVideo = false,
                    status = "MISSED"
                )
            )
            for (call in callLogs) {
                chatDao.insertCallLog(call)
            }
        }
    }
}
