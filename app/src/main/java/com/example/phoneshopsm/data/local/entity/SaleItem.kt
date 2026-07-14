package com.example.phoneshopsm.data.local.entity

import androidx.room.Embedded
import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey
import androidx.room.Relation

@Entity(
    tableName = "sale_items",
    foreignKeys = [
        ForeignKey(
            entity = Sale::class,
            parentColumns = ["id"],
            childColumns = ["saleId"],
            onDelete = ForeignKey.CASCADE // If sale is deleted, delete items
        ),
        ForeignKey(
            entity = Product::class,
            parentColumns = ["id"],
            childColumns = ["productId"],
            onDelete = ForeignKey.RESTRICT
        )
    ],
    indices = [
        Index("saleId"),
        Index("productId")
    ]
)
data class SaleItem(
    @PrimaryKey(autoGenerate = true)
    val id: Int = 0,
    val saleId: Int,
    val productId: Int,
    val quantity: Int,
    val unitPrice: Double, // The selling price at the time of sale
    val total: Double // quantity * unitPrice
)

data class SaleItemWithProduct(
    @Embedded val saleItem: SaleItem,
    
    @Relation(
        parentColumn = "productId",
        entityColumn = "id"
    )
    val product: Product?
)

data class SaleWithDetails(
    @Embedded val sale: Sale,
    
    @Relation(
        parentColumn = "customerId",
        entityColumn = "id"
    )
    val customer: Customer?,

    @Relation(
        entity = SaleItem::class,
        parentColumn = "id",
        entityColumn = "saleId"
    )
    val items: List<SaleItemWithProduct>
)
