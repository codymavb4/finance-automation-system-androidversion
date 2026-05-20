package com.example.econototal.data.model

import androidx.room.Entity
import androidx.room.PrimaryKey
import kotlinx.serialization.Serializable

@Serializable
data class DolarRate(
    val casa: String, // "oficial", "blue", "bolsa", "contadoconliqui", "tarjeta", "cripto"
    val nombre: String,
    val compra: Double,
    val venta: Double,
    val lastUpdated: Long
)

@Entity(tableName = "dolar_rates")
data class DolarRateEntity(
    @PrimaryKey val casa: String,
    val nombre: String,
    val compra: Double,
    val venta: Double,
    val lastUpdated: Long
) {
    fun toDomain() = DolarRate(
        casa = casa,
        nombre = nombre,
        compra = compra,
        venta = venta,
        lastUpdated = lastUpdated
    )
}

fun DolarRate.toEntity() = DolarRateEntity(
    casa = casa,
    nombre = nombre,
    compra = compra,
    venta = venta,
    lastUpdated = lastUpdated
)
