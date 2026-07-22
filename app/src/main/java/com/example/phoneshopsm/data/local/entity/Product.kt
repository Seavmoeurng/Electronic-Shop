package com.example.phoneshopsm.data.local.entity

import androidx.room.Embedded
import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey
import androidx.room.Relation

@Entity(
    tableName = "products",
    foreignKeys = [
        ForeignKey(
            entity = Category::class,
            parentColumns = ["id"],
            childColumns = ["categoryId"],
            onDelete = ForeignKey.RESTRICT // Prevent deleting category if products exist
        ),
        ForeignKey(
            entity = Brand::class,
            parentColumns = ["id"],
            childColumns = ["brandId"],
            onDelete = ForeignKey.RESTRICT
        )
    ],
    indices = [
        Index("categoryId"),
        Index("brandId")
    ]
)
data class Product(
    @PrimaryKey(autoGenerate = true)
    val id: Int = 0,
    val name: String,
    val barcode: String = "",
    val categoryId: Int,
    val brandId: Int,
    val description: String = "",
    val costPrice: Double = 0.0,
    val sellPrice: Double = 0.0,
    val stockQuantity: Int = 0, // Should only be updated via transactions (Purchases/Sales)
    val imageUri: String? = null, // URI string to local file
    
    // Specifications
    val cpu: String? = null,
    val ram: String? = null,
    val gpu: String? = null,
    val battery: String? = null,
    val os: String? = null,
    val screenSize: String? = null
)

// Data class for fetching product with related category and brand info
data class ProductWithDetails(
    @Embedded val product: Product,
    
    @Relation(
        parentColumn = "categoryId",
        entityColumn = "id"
    )
    val category: Category?,

    @Relation(
        parentColumn = "brandId",
        entityColumn = "id"
    )
    val brand: Brand?
)
