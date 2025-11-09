package com.example.restrauntfinder.domain.models

/**
 * Domain model for User
 */
data class User(
    val id: Long,
    val email: String,
    val name: String,
    val createdAt: Long
)
