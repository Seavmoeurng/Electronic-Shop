package com.example.phoneshopsm.data.local.entity

import androidx.room.Entity
import androidx.room.PrimaryKey

/**
 * Entity for Shift Management (Start/End shift tracking).
 */
@Entity(tableName = "shifts")
data class Shift(
    @PrimaryKey(autoGenerate = true)
    val id: Int = 0,
    val userId: Int,
    val startTime: Long = System.currentTimeMillis(),
    var endTime: Long? = null,
    val startCash: Double = 0.0,
    var endCash: Double? = null,
    var totalSales: Double = 0.0,
    var status: String = "OPEN" // "OPEN" or "CLOSED"
)
