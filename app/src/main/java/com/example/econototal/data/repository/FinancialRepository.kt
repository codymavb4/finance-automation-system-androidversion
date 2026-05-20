package com.example.econototal.data.repository

import android.content.Context
import com.example.econototal.data.local.*
import com.example.econototal.data.model.*
import com.example.econototal.data.remote.*
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.firstOrNull
import kotlinx.coroutines.flow.map
import okhttp3.OkHttpClient
import okhttp3.logging.HttpLoggingInterceptor
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory
import java.text.SimpleDateFormat
import java.util.*

class FinancialRepository(
    private val transactionDao: TransactionDao,
    private val goalDao: GoalDao,
    private val dolarRateDao: DolarRateDao,
    private val context: Context
) {
    private val gsonConverter = GsonConverterFactory.create()
    
    // Retrofit network setup
    private val okHttpClient = OkHttpClient.Builder()
        .connectTimeout(30, java.util.concurrent.TimeUnit.SECONDS)
        .readTimeout(30, java.util.concurrent.TimeUnit.SECONDS)
        .writeTimeout(30, java.util.concurrent.TimeUnit.SECONDS)
        .addInterceptor(HttpLoggingInterceptor().apply {
            level = HttpLoggingInterceptor.Level.BODY
        })
        .build()

    private val retrofit = Retrofit.Builder()
        .baseUrl("https://dolarapi.com/")
        .client(okHttpClient)
        .addConverterFactory(gsonConverter)
        .build()

    private val geminiRetrofit = Retrofit.Builder()
        .baseUrl("https://generativelanguage.googleapis.com/")
        .client(okHttpClient)
        .addConverterFactory(gsonConverter)
        .build()

    private val dolarApiService = retrofit.create(DolarApiService::class.java)
    private val geminiApiService = geminiRetrofit.create(GeminiApiService::class.java)
    private val geminiParser = GeminiParser(geminiApiService)

    // Data Expositions
    val transactionsFlow: Flow<List<Transaction>> = transactionDao.getAllTransactionsFlow().map { list ->
        list.map { it.toDomain() }
    }

    val activeGoalFlow: Flow<Goal?> = goalDao.getActiveGoalFlow().map { it?.toDomain() }

    val dolarRatesFlow: Flow<List<DolarRate>> = dolarRateDao.getAllRatesFlow().map { list ->
        list.map { it.toDomain() }
    }

    // Refresh Live Dolar Rates (TTL 1 hour)
    suspend fun refreshExchangeRates(force: Boolean = false) {
        val cached = dolarRateDao.getAllRates()
        val now = System.currentTimeMillis()
        
        // Caching for 1 hour
        if (!force && cached.isNotEmpty() && (now - cached.first().lastUpdated < 3600000)) {
            return
        }

        try {
            val response = dolarApiService.getAllRates()
            val entities = response.map { it.toEntity() }
            dolarRateDao.clearAll()
            dolarRateDao.insertRates(entities)
        } catch (e: Exception) {
            e.printStackTrace()
        }
    }

    // Validate a Gemini API Key using a lightweight request
    suspend fun validateGeminiApiKey(apiKey: String): Result<String> {
        val cleanKey = apiKey.trim()
        return try {
            val testRequest = GeminiRequest(
                contents = listOf(Content(parts = listOf(Part(text = "Hello"))))
            )
            val response = geminiApiService.generateContent(cleanKey, testRequest)
            if (response.candidates.isNotEmpty()) {
                Result.success("API Key verificada con éxito.")
            } else {
                Result.failure(Exception("La API respondió pero no generó contenido."))
            }
        } catch (e: retrofit2.HttpException) {
            val errorBodyString = try {
                e.response()?.errorBody()?.string()
            } catch (ex: Exception) {
                null
            }
            val userFriendlyMsg = when (e.code()) {
                400 -> "API Key no válida o mal formada (Error 400)."
                403 -> "Acceso denegado o clave incorrecta (Error 403)."
                429 -> "Límite de cuota excedido (Error 429)."
                404 -> "Recurso no encontrado (Error 404). Detalle: $errorBodyString"
                else -> "Error del servidor (${e.code()}). Detalle: $errorBodyString"
            }
            Result.failure(Exception(userFriendlyMsg))
        } catch (e: Exception) {
            Result.failure(Exception("Error de conexión: ${e.localizedMessage}"))
        }
    }

    // Process unstructured text (Gemini Parser + Investment Logic)
    suspend fun processNaturalLanguageTransaction(text: String, apiKey: String): Transaction? {
        if (text.startsWith("META:", ignoreCase = true)) {
            val parsedGoal = geminiParser.parseGoal(text, apiKey) ?: return null
            val goal = Goal(
                name = parsedGoal.nombre,
                targetAmount = parsedGoal.monto,
                targetDate = parsedGoal.fecha,
                isActive = true
            )
            goalDao.setActiveGoal(goal.toEntity())
            return null // No crea transaccion
        }

        val parsed = geminiParser.parseTransaction(text, apiKey) ?: return null
        
        // Lógica de cálculo en base al tipo de cambio (Similar a processor.py de Python)
        val isInvest = parsed.isInvestment
        val tipoActivo = parsed.tipoActivo
        val rateType = parsed.rateType ?: "oficial"
        val inputCurrency = parsed.inputCurrency
        val explicitRate = parsed.explicitRate
        
        var quantity = 0.0
        var rateUsed = 0.0
        var finalAmountArs = parsed.amount // Default amount in pesos
        
        if (isInvest && tipoActivo != null) {
            // Determinar cotizacion a usar
            if (explicitRate != null && explicitRate > 0) {
                rateUsed = explicitRate
            } else {
                refreshExchangeRates()
                // Mapear casa de DolarApi
                val targetCasa = when (rateType.lowercase()) {
                    "mep" -> "bolsa"
                    "blue" -> "blue"
                    else -> "oficial"
                }
                val rateObj = dolarRateDao.getRateByCasa(targetCasa)
                rateUsed = rateObj?.venta ?: 1.0
            }

            // Calcular pesos y cantidades
            if (inputCurrency == "USD") {
                quantity = parsed.amount
                finalAmountArs = quantity * rateUsed
            } else {
                finalAmountArs = parsed.amount
                quantity = if (rateUsed > 0) finalAmountArs / rateUsed else 0.0
            }
        }

        val sign = if (parsed.tipo.equals("Ingreso", ignoreCase = true)) 1.0 else -1.0
        val sdfDate = SimpleDateFormat("yyyy-MM-dd", Locale.getDefault())
        val sdfDateTime = SimpleDateFormat("yyyy-MM-dd HH:mm:ss", Locale.getDefault())
        val now = Date()

        val transaction = Transaction(
            timestamp = sdfDateTime.format(now),
            date = sdfDate.format(now),
            description = parsed.descripcion,
            category = parsed.categoria,
            amount = finalAmountArs * sign,
            monthYear = SimpleDateFormat("yyyy-MM", Locale.getDefault()).format(now),
            assetType = if (isInvest) "USD" else null, // Activo unificado como 'USD' o 'tipoActivo'
            assetQuantity = if (isInvest) quantity else null,
            assetRate = if (isInvest) rateUsed else null,
            isSynced = false
        )

        val id = transactionDao.insertTransaction(transaction.toEntity())
        return transaction.copy(id = id)
    }

    suspend fun saveGoal(goal: Goal) {
        goalDao.setActiveGoal(goal.toEntity())
    }

    suspend fun insertManualTransaction(transaction: Transaction): Long {
        return transactionDao.insertTransaction(transaction.toEntity())
    }

    suspend fun deleteTransaction(transaction: Transaction) {
        transactionDao.deleteTransaction(transaction.toEntity())
    }

    suspend fun clearLocalData() {
        transactionDao.clearAll()
        goalDao.clearAll()
    }


}
