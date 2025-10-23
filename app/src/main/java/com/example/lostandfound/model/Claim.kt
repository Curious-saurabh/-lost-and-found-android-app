package com.example.lostandfound.model

import com.google.firebase.firestore.ServerTimestamp
import java.util.Date

data class Claim(
    val id: String = "",
    val itemId: String = "",
    val claimerId: String = "",
    val ownerId: String = "",
    val message: String = "",
    @ServerTimestamp
    val createdAt: Date? = null,
    val status: ClaimStatus = ClaimStatus.PENDING
)

enum class ClaimStatus {
    PENDING,
    ACCEPTED,
    REJECTED
}
