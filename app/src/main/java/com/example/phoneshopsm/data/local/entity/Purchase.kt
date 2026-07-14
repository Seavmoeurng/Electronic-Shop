package com.example.phoneshopsm.data.local.entity

import androidx.room.Embedded
import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey
import androidx.room.Relation

@Entity(
    tableName = "purchases",
    foreignKeys = [
        ForeignKey(
            entity = Supplier::class,
            parentColumns = ["id"],
            childColumns = ["supplierId"],
            onDelete = ForeignKey.RESTRICT
        )
    ],
    indices = [
        Index("supplierId")
    ]
)
data class Purchase(
    @PrimaryKey(autoGenerate = true)
    val id: Int = 0,
    val supplierId: Int,
    val date: Long = System.currentTimeMillis(),
    val totalAmount: Double = 0.0,
    val note: String = ""
)

// Data class to fetch a purchase with its supplier
data class PurchaseWithSupplier(
    @Embedded val purchase: Purchase,
    
    @Relation(
        parentColumn = "supplierId",
        entityColumn = "id"
    )
    val supplier: Supplier?
)
