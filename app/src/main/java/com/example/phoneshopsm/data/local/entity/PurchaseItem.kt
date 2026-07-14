package com.example.phoneshopsm.data.local.entity

import androidx.room.Embedded
import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey
import androidx.room.Relation

@Entity(
    tableName = "purchase_items",
    foreignKeys = [
        ForeignKey(
            entity = Purchase::class,
            parentColumns = ["id"],
            childColumns = ["purchaseId"],
            onDelete = ForeignKey.CASCADE // If purchase is deleted, delete items
        ),
        ForeignKey(
            entity = Product::class,
            parentColumns = ["id"],
            childColumns = ["productId"],
            onDelete = ForeignKey.RESTRICT
        )
    ],
    indices = [
        Index("purchaseId"),
        Index("productId")
    ]
)
data class PurchaseItem(
    @PrimaryKey(autoGenerate = true)
    val id: Int = 0,
    val purchaseId: Int,
    val productId: Int,
    val quantity: Int,
    val costPrice: Double, // The cost price at the time of purchase
    val total: Double // quantity * costPrice
)

data class PurchaseItemWithProduct(
    @Embedded val purchaseItem: PurchaseItem,
    
    @Relation(
        parentColumn = "productId",
        entityColumn = "id"
    )
    val product: Product?
)

data class PurchaseWithDetails(
    @Embedded val purchase: Purchase,
    
    @Relation(
        parentColumn = "supplierId",
        entityColumn = "id"
    )
    val supplier: Supplier?,

    @Relation(
        entity = PurchaseItem::class,
        parentColumn = "id",
        entityColumn = "purchaseId"
    )
    val items: List<PurchaseItemWithProduct>
)
