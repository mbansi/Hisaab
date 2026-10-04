package com.bansi.hisaab.data.local.entity

import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey

@Entity(
    tableName = "orders",
    foreignKeys = [
        ForeignKey(
            entity = CustomerEntity::class,
            parentColumns = ["id"],
            childColumns = ["customerId"],
            onDelete = ForeignKey.CASCADE
        )
    ],
    indices = [Index("customerId")]
)
data class OrderEntity(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0L,
    val customerId: Long,
    val itemName: String,
    val productLink: String = "",
    val photoUri: String? = null,
    val sellingPrice: Double,
    val buyingPrice: Double,
    val quantity: Int = 1,
    val timestamp: Long = System.currentTimeMillis()
)
