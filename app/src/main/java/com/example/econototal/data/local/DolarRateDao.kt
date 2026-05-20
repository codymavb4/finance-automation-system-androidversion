package com.example.econototal.data.local

import androidx.room.*
import com.example.econototal.data.model.DolarRateEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface DolarRateDao {
    @Query("SELECT * FROM dolar_rates")
    fun getAllRatesFlow(): Flow<List<DolarRateEntity>>

    @Query("SELECT * FROM dolar_rates")
    suspend fun getAllRates(): List<DolarRateEntity>

    @Query("SELECT * FROM dolar_rates WHERE casa = :casa LIMIT 1")
    suspend fun getRateByCasa(casa: String): DolarRateEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertRates(rates: List<DolarRateEntity>)

    @Query("DELETE FROM dolar_rates")
    suspend fun clearAll()
}
