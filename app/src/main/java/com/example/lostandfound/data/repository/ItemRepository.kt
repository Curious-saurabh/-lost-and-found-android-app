package com.example.lostandfound.data.repository

import com.example.lostandfound.model.Item
import com.example.lostandfound.model.ItemType
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.Query
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.tasks.await
import javax.inject.Inject
import javax.inject.Singleton

sealed class Resource<out T> {
    data class Success<out T>(val data: T) : Resource<T>()
    data class Error(val message: String, val exception: Exception? = null) : Resource<Nothing>()
    object Loading : Resource<Nothing>()
}

interface ItemRepository {
    fun getItems(type: ItemType, category: String? = null, searchQuery: String? = null, pageSize: Long = 10): Flow<Resource<List<Item>>>
    fun getItemsForUser(userId: String): Flow<Resource<List<Item>>>
    suspend fun getItemById(itemId: String): Resource<Item>
    suspend fun addItem(item: Item): Resource<Unit>
    suspend fun updateItem(item: Item): Resource<Unit>
    suspend fun deleteItem(itemId: String): Resource<Unit>
}

@Singleton
class ItemRepositoryImpl @Inject constructor(
    private val firestore: FirebaseFirestore
) : ItemRepository {

    private val itemsCollection = firestore.collection("items")

    override fun getItems(type: ItemType, category: String?, searchQuery: String?, pageSize: Long): Flow<Resource<List<Item>>> = flow {
        emit(Resource.Loading)
        try {
            var query: Query = itemsCollection.whereEqualTo("type", type.name)

            category?.takeIf { it.isNotBlank() }?.let { cat ->
                query = query.whereArrayContains("categories", cat)
            }

            searchQuery?.takeIf { it.isNotBlank() }?.let { queryStr ->
                query = query.orderBy("title").startAt(queryStr).endAt(queryStr + "\uf8ff")
            }

            val snapshot = query.limit(pageSize).get().await()
            val items = snapshot.toObjects(Item::class.java)
            emit(Resource.Success(items))
        } catch (e: Exception) {
            emit(Resource.Error(e.localizedMessage ?: "Unknown error fetching items", e))
        }
    }

    override fun getItemsForUser(userId: String): Flow<Resource<List<Item>>> = flow {
        emit(Resource.Loading)
        try {
            val snapshot = itemsCollection.whereEqualTo("ownerId", userId).get().await()
            val items = snapshot.toObjects(Item::class.java)
            emit(Resource.Success(items))
        } catch (e: Exception) {
            emit(Resource.Error(e.localizedMessage ?: "Unknown error fetching user items", e))
        }
    }

    override suspend fun getItemById(itemId: String): Resource<Item> {
        return try {
            val document = itemsCollection.document(itemId).get().await()
            val item = document.toObject(Item::class.java)
            if (item != null) {
                Resource.Success(item)
            } else {
                Resource.Error("Item not found")
            }
        } catch (e: Exception) {
            Resource.Error(e.localizedMessage ?: "Unknown error getting item", e)
        }
    }

    override suspend fun addItem(item: Item): Resource<Unit> {
        return try {
            val docRef = if (item.id.isBlank()) itemsCollection.document() else itemsCollection.document(item.id)
            val itemWithId = item.copy(id = docRef.id)
            docRef.set(itemWithId).await()
            Resource.Success(Unit)
        } catch (e: Exception) {
            Resource.Error(e.localizedMessage ?: "Unknown error adding item", e)
        }
    }

    override suspend fun updateItem(item: Item): Resource<Unit> {
        return try {
            itemsCollection.document(item.id).set(item).await()
            Resource.Success(Unit)
        } catch (e: Exception) {
            Resource.Error(e.localizedMessage ?: "Unknown error updating item", e)
        }
    }

    override suspend fun deleteItem(itemId: String): Resource<Unit> {
        return try {
            itemsCollection.document(itemId).delete().await()
            Resource.Success(Unit)
        } catch (e: Exception) {
            Resource.Error(e.localizedMessage ?: "Unknown error deleting item", e)
        }
    }
}
