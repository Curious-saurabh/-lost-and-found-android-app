package com.example.lostandfound.data.repository

import com.example.lostandfound.model.User
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.FirebaseUser
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.tasks.await
import javax.inject.Inject
import javax.inject.Singleton

// A sealed class to represent the result of an authentication operation
sealed class AuthResult<out T> {
    data class Success<out T>(val data: T) : AuthResult<T>()
    data class Error(val exception: Exception) : AuthResult<Nothing>()
}

interface AuthRepository {
    val currentUser: Flow<FirebaseUser?>
    suspend fun registerWithEmailAndPassword(email: String, password: String): AuthResult<FirebaseUser>
    suspend fun loginWithEmailAndPassword(email: String, password: String): AuthResult<FirebaseUser>
    suspend fun sendPasswordResetEmail(email: String): AuthResult<Unit>
    suspend fun signOut(): AuthResult<Unit>
}

@Singleton
class AuthRepositoryImpl @Inject constructor(
    private val firebaseAuth: FirebaseAuth
) : AuthRepository {

    override val currentUser: Flow<FirebaseUser?> = flow {
        emit(firebaseAuth.currentUser)
        // Listen for auth state changes if needed, but for now, emit current user once.
        // For real-time updates, you would register an AuthStateListener
        // and emit changes to the flow. For simplicity, we'll get the current user on init.
    }

    override suspend fun registerWithEmailAndPassword(email: String, password: String): AuthResult<FirebaseUser> {
        return try {
            val userCredential = firebaseAuth.createUserWithEmailAndPassword(email, password).await()
            userCredential.user?.let { user ->
                AuthResult.Success(user)
            } ?: AuthResult.Error(Exception("Registration failed: User is null"))
        } catch (e: Exception) {
            AuthResult.Error(e)
        }
    }

    override suspend fun loginWithEmailAndPassword(email: String, password: String): AuthResult<FirebaseUser> {
        return try {
            val userCredential = firebaseAuth.signInWithEmailAndPassword(email, password).await()
            userCredential.user?.let { user ->
                AuthResult.Success(user)
            } ?: AuthResult.Error(Exception("Login failed: User is null"))
        } catch (e: Exception) {
            AuthResult.Error(e)
        }
    }

    override suspend fun sendPasswordResetEmail(email: String): AuthResult<Unit> {
        return try {
            firebaseAuth.sendPasswordResetEmail(email).await()
            AuthResult.Success(Unit)
        } catch (e: Exception) {
            AuthResult.Error(e)
        }
    }

    override suspend fun signOut(): AuthResult<Unit> {
        return try {
            firebaseAuth.signOut()
            AuthResult.Success(Unit)
        } catch (e: Exception) {
            AuthResult.Error(e)
        }
    }
}
