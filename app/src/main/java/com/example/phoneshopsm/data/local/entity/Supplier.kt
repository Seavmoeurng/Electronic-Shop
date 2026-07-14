package com.example.phoneshopsm.data.local.entity

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "suppliers")
data class Supplier(
    @PrimaryKey(autoGenerate = true)
    val id: Int = 0,
    val name: String,
    val companyName: String = "",
    val phone: String = "",
    val email: String = "",
    val address: String = ""
)
