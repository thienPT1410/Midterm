package com.example.productmanager.models

data class AppUser(
    val uid: String = "",
    val email: String = "",
    val role: String = "user"  // "admin" or "user"
)