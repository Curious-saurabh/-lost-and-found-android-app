package com.example.lostandfound.model

data class User(
  val id: String,
  val name: String,
  val email: String,
  val avatarUrl: String? = null
)
