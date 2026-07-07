package com.example.data

import android.util.Log
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.DocumentChange
import com.google.firebase.firestore.ListenerRegistration
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch

object FirestoreManager {
    private var firestoreInstance: FirebaseFirestore? = null
    private var isFirebaseAvailable = false
    private val scope = CoroutineScope(Dispatchers.IO)
    private var globalChatListener: ListenerRegistration? = null

    init {
        try {
            // Attempt to retrieve default instance.
            // If FirebaseApp is not initialized (due to missing google-services.json),
            // this throws an IllegalStateException, which we catch gracefully.
            firestoreInstance = FirebaseFirestore.getInstance()
            isFirebaseAvailable = true
            Log.d("FirestoreManager", "Firebase Firestore initialized successfully! 🟢")
        } catch (e: Exception) {
            Log.w("FirestoreManager", "Firebase Firestore is unavailable (google-services.json might be missing): ${e.localizedMessage}")
            isFirebaseAvailable = false
        }
    }

    /**
     * Checks if Firebase Firestore is available to use.
     */
    fun isAvailable(): Boolean = isFirebaseAvailable

    /**
     * Saves or updates a user profile in Firestore
     */
    fun saveUserProfile(userId: String, name: String, email: String, avatarUrl: String) {
        if (!isAvailable()) return
        val db = firestoreInstance ?: return

        val userMap = hashMapOf(
            "userId" to userId,
            "name" to name,
            "email" to email,
            "avatarUrl" to avatarUrl,
            "lastActive" to System.currentTimeMillis()
        )

        db.collection("users").document(userId)
            .set(userMap)
            .addOnSuccessListener {
                Log.d("FirestoreManager", "User profile synced to Firestore: $userId")
            }
            .addOnFailureListener { e ->
                Log.e("FirestoreManager", "Failed to sync user profile: ${e.localizedMessage}")
            }
    }

    /**
     * Stores a chat message in Firestore
     */
    fun saveMessage(message: ChatMessage, currentUserId: String, currentUserName: String) {
        if (!isAvailable()) return
        val db = firestoreInstance ?: return

        val msgMap = hashMapOf<String, Any?>(
            "sessionId" to message.sessionId,
            "messageText" to message.messageText,
            "messageType" to message.messageType,
            "timestamp" to message.timestamp,
            "senderId" to currentUserId,
            "senderName" to currentUserName,
            "status" to message.status,
            "mediaUrl" to message.mediaUrl,
            "voiceDuration" to message.voiceDuration,
            "latitude" to message.latitude,
            "longitude" to message.longitude,
            "locationName" to message.locationName,
            "contactName" to message.contactName,
            "contactPhone" to message.contactPhone
        )

        // Save in chats/{sessionId}/messages
        db.collection("chats")
            .document(message.sessionId)
            .collection("messages")
            .add(msgMap)
            .addOnSuccessListener { docRef ->
                Log.d("FirestoreManager", "Message saved to Firestore: ${docRef.id}")
            }
            .addOnFailureListener { e ->
                Log.e("FirestoreManager", "Failed to save message to Firestore: ${e.localizedMessage}")
            }
    }

    /**
     * Starts listening to live messages from Firestore for global open chat
     */
    fun startGlobalChatSync(chatDao: ChatDao, currentUserId: String) {
        if (!isAvailable()) return
        val db = firestoreInstance ?: return
        if (globalChatListener != null) return // Already listening

        Log.d("FirestoreManager", "Starting live sync for global_websocket_chat from Firestore... 🔄")
        
        globalChatListener = db.collection("chats")
            .document("global_websocket_chat")
            .collection("messages")
            .orderBy("timestamp")
            .limitToLast(50)
            .addSnapshotListener { snapshots, e ->
                if (e != null) {
                    Log.e("FirestoreManager", "Listen failed in global chat sync: ${e.localizedMessage}")
                    return@addSnapshotListener
                }

                if (snapshots != null) {
                    for (dc in snapshots.documentChanges) {
                        if (dc.type == DocumentChange.Type.ADDED) {
                            val doc = dc.document
                            val senderId = doc.getString("senderId") ?: ""
                            
                            // Don't add if it's sent by current user (already saved locally synchronously)
                            if (senderId != currentUserId) {
                                val messageText = doc.getString("messageText") ?: ""
                                val senderName = doc.getString("senderName") ?: "مستعمل"
                                val timestamp = doc.getLong("timestamp") ?: System.currentTimeMillis()
                                val messageType = doc.getString("messageType") ?: "TEXT"
                                val status = doc.getString("status") ?: "READ"
                                
                                val mediaUrl = doc.getString("mediaUrl")
                                val voiceDuration = doc.getString("voiceDuration")
                                val latitude = doc.getDouble("latitude")
                                val longitude = doc.getDouble("longitude")
                                val locationName = doc.getString("locationName")
                                val contactName = doc.getString("contactName")
                                val contactPhone = doc.getString("contactPhone")

                                // Format the text for local display if it's from another user
                                val formattedText = if (messageText.startsWith("👤")) {
                                    messageText
                                } else {
                                    "👤 $senderName: $messageText"
                                }

                                scope.launch {
                                    val incomingMsg = ChatMessage(
                                        sessionId = "global_websocket_chat",
                                        messageText = formattedText,
                                        messageType = messageType,
                                        timestamp = timestamp,
                                        isFromMe = false,
                                        status = status,
                                        mediaUrl = mediaUrl,
                                        voiceDuration = voiceDuration,
                                        latitude = latitude,
                                        longitude = longitude,
                                        locationName = locationName,
                                        contactName = contactName,
                                        contactPhone = contactPhone
                                    )
                                    chatDao.insertMessage(incomingMsg)
                                    Log.d("FirestoreManager", "Synced message from Firestore into local Room: $messageText")
                                }
                            }
                        }
                    }
                }
            }
    }

    /**
     * Stops listening to Firestore global chat updates
     */
    fun stopGlobalChatSync() {
        globalChatListener?.remove()
        globalChatListener = null
        Log.d("FirestoreManager", "Stopped live sync from Firestore.")
    }
}
