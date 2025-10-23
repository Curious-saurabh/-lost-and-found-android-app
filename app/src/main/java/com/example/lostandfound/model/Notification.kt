package com.example.lostandfound.model

import com.google.firebase.firestore.ServerTimestamp
import java.util.Date

data class Notification(
    val id: String = "",
    val userId: String = "", // The ID of the user who should see this notification
    val title: String = "",
    val message: String = "",
    val itemId: String? = null, // Optional: The item this notification is related to
    val claimId: String? = null, // Optional: The claim this notification is related to
    var isRead: Boolean = false,
    @ServerTimestamp
    val createdAt: Date? = null
)
