package com.example.econototal.data.remote

import com.example.econototal.data.model.DolarRateEntity
import retrofit2.http.GET
import retrofit2.http.Path

interface DolarApiService {
    @GET("v1/dolares")
    suspend fun getAllRates(): List<DolarRateResponse>

    @GET("v1/dolares/{casa}")
    suspend fun getRateByCasa(@Path("casa") casa: String): DolarRateResponse
}

data class DolarRateResponse(
    val casa: String,
    val nombre: String,
    val compra: Double,
    val venta: Double,
    val fechaActualizacion: String
) {
    fun toEntity() = DolarRateEntity(
        casa = casa.lowercase(),
        nombre = nombre,
        compra = compra,
        venta = venta,
        lastUpdated = System.currentTimeMillis()
    )
}
