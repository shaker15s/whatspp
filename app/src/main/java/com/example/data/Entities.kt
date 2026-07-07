package com.example.data

import androidx.room.Entity
import androidx.room.PrimaryKey
import java.io.Serializable

@Entity(tableName = "chat_sessions")
data class ChatSession(
    @PrimaryKey val id: String, // typically phone number or mock ID
    val name: String,
    val avatarUrl: String,
    val lastMessage: String,
    val lastMessageTime: Long,
    val unreadCount: Int,
    val isOnline: Boolean,
    val hasStatus: Boolean = false,
    val statusImageUrl: String = ""
) : Serializable

@Entity(tableName = "chat_messages")
data class ChatMessage(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val sessionId: String,
    val messageText: String,
    val messageType: String, // "TEXT", "IMAGE", "VOICE", "STICKER", "LOCATION", "CONTACT"
    val timestamp: Long,
    val isFromMe: Boolean,
    val status: String = "SENT", // "SENT", "DELIVERED", "READ"
    val voiceDuration: String? = null,
    val mediaUrl: String? = null,
    val latitude: Double? = null,
    val longitude: Double? = null,
    val locationName: String? = null,
    val contactName: String? = null,
    val contactPhone: String? = null
) : Serializable

@Entity(tableName = "call_logs")
data class CallLog(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val name: String,
    val avatarUrl: String,
    val timestamp: Long,
    val duration: String,
    val isIncoming: Boolean,
    val isVideo: Boolean,
    val status: String = "MISSED" // "MISSED", "COMPLETED", "REJECTED"
) : Serializable
