package com.example.phoneshopsm.data.local.entity

import androidx.room.Entity
import androidx.room.PrimaryKey

/**
 * Represents a system user (staff/admin) who can log in.
 * Password is stored as a SHA-256 hash — never plain text.
 */
@Entity(tableName = "users")
data class User(
    @PrimaryKey(autoGenerate = true)
    val id: Int = 0,
    val username: String,
    val passwordHash: String,   // SHA-256 hex string
    val fullName: String,
    val role: String = "admin", // "admin" | "staff"
    val isActive: Boolean = true,
    val createdAt: Long = System.currentTimeMillis()
)
