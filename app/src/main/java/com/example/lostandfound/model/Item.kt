package com.example.lostandfound.model

data class Item(
  val id: String = "",
  val type: ItemType = ItemType.LOST, // LOST or FOUND
  val title: String = "",
  val description: String = "",
  val categories: List<String> = emptyList(),
  val images: List<String> = emptyList(), // storage URLs
  val locationText: String? = null,
  val lat: Double? = null,
  val lng: Double? = null,
  val dateLostFound: Long = System.currentTimeMillis(),
  val ownerId: String = "",
  val createdAt: Long = System.currentTimeMillis(),
  val claimedBy: String? = null,
  val status: ItemStatus = ItemStatus.ACTIVE
)

enum class ItemStatus {
    ACTIVE,
    CLAIMED,
    CLOSED
}
