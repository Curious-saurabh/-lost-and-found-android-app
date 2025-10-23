package com.example.lostandfound.data.repository

import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.Query
import com.example.lostandfound.model.Notification
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.tasks.await
import javax.inject.Inject
import javax.inject.Singleton

interface NotificationRepository {
    fun getNotificationsForUser(userId: String): Flow<Resource<List<Notification>>>
}

@Singleton
class NotificationRepositoryImpl @Inject constructor(
    private val firestore: FirebaseFirestore
) : NotificationRepository {

    private val notificationsCollection = firestore.collection("notifications")

    override fun getNotificationsForUser(userId: String): Flow<Resource<List<Notification>>> = flow {
        emit(Resource.Loading)
        try {
            val snapshot = notificationsCollection
                .whereEqualTo("userId", userId)
                .orderBy("createdAt", Query.Direction.DESCENDING)
                .get()
                .await()
            val notifications = snapshot.toObjects(Notification::class.java)
            emit(Resource.Success(notifications))
        } catch (e: Exception) {
            emit(Resource.Error("Failed to fetch notifications: ${e.message}", e))
        }
    }
}
