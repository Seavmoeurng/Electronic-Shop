package com.example.phoneshopsm.data.local.entity

import androidx.room.Embedded
import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey
import androidx.room.Relation

@Entity(
    tableName = "sales",
    foreignKeys = [
        ForeignKey(
            entity = Customer::class,
            parentColumns = ["id"],
            childColumns = ["customerId"],
            onDelete = ForeignKey.SET_NULL // If a customer is deleted, keep the sale record but nullify customerId
        )
    ],
    indices = [
        Index("customerId")
    ]
)
data class Sale(
    @PrimaryKey(autoGenerate = true)
    val id: Int = 0,
    val customerId: Int?, // Can be null if it's a walk-in customer without profile
    val date: Long = System.currentTimeMillis(),
    val totalAmount: Double = 0.0,
    val discount: Double = 0.0,
    val netAmount: Double = 0.0, // totalAmount - discount
    val paymentMethod: String = "Cash", // Cash, KHQR, Card
    val note: String = ""
)

// Data class to fetch a sale with its customer
data class SaleWithCustomer(
    @Embedded val sale: Sale,
    
    @Relation(
        parentColumn = "customerId",
        entityColumn = "id"
    )
    val customer: Customer?
)
