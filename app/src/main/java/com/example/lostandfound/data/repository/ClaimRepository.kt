package com.example.lostandfound.data.repository

import com.example.lostandfound.model.Claim
import com.google.firebase.firestore.FirebaseFirestore
import kotlinx.coroutines.tasks.await
import javax.inject.Inject
import javax.inject.Singleton

interface ClaimRepository {
    suspend fun createClaim(claim: Claim): Resource<Unit>
    // Add other claim-related functions here, e.g., getClaimsForItem, updateClaimStatus
}

@Singleton
class ClaimRepositoryImpl @Inject constructor(
    private val firestore: FirebaseFirestore
) : ClaimRepository {

    private val claimsCollection = firestore.collection("claims")

    override suspend fun createClaim(claim: Claim): Resource<Unit> {
        return try {
            val docRef = claimsCollection.document()
            val claimWithId = claim.copy(id = docRef.id)
            docRef.set(claimWithId).await()
            Resource.Success(Unit)
        } catch (e: Exception) {
            Resource.Error("Failed to create claim: ${e.message}", e)
        }
    }
}
