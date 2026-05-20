package com.example.econototal.data.model

import androidx.room.Entity
import androidx.room.PrimaryKey
import kotlinx.serialization.Serializable

@Serializable
data class Transaction(
    val id: Long = 0,
    val timestamp: String,
    val date: String,
    val description: String,
    val category: String,
    val amount: Double, // Siempre en pesos. Positivo para Ingreso, Negativo para Gasto/Inversión.
    val monthYear: String, // YYYY-MM
    val assetType: String? = null, // "Dolar Blue", "Dolar MEP", "Crypto", etc.
    val assetQuantity: Double? = null,
    val assetRate: Double? = null,
    val isSynced: Boolean = false
)

@Entity(tableName = "transactions")
data class TransactionEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val timestamp: String,
    val date: String,
    val description: String,
    val category: String,
    val amount: Double,
    val monthYear: String,
    val assetType: String?,
    val assetQuantity: Double?,
    val assetRate: Double?,
    val isSynced: Boolean = false
) {
    fun toDomain() = Transaction(
        id = id,
        timestamp = timestamp,
        date = date,
        description = description,
        category = category,
        amount = amount,
        monthYear = monthYear,
        assetType = assetType,
        assetQuantity = assetQuantity,
        assetRate = assetRate,
        isSynced = isSynced
    )
}

fun Transaction.toEntity() = TransactionEntity(
    id = id,
    timestamp = timestamp,
    date = date,
    description = description,
    category = category,
    amount = amount,
    monthYear = monthYear,
    assetType = assetType,
    assetQuantity = assetQuantity,
    assetRate = assetRate,
    isSynced = isSynced
)
