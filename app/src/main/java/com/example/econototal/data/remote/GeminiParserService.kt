package com.example.econototal.data.remote

import com.google.gson.Gson
import com.google.gson.annotations.SerializedName
import retrofit2.http.Body
import retrofit2.http.POST
import retrofit2.http.Query
import retrofit2.http.Url
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

interface GeminiApiService {
    // Forzamos el uso de v1beta que es el que SÍ reconoce el modelo flash en este endpoint
    @POST("v1beta/models/gemini-1.5-flash:generateContent")
    suspend fun generateContent(
        @Query("key") apiKey: String,
        @Body request: GeminiRequest
    ): GeminiResponse
}

// Request Models for Gemini API
data class GeminiRequest(
    @SerializedName("contents") val contents: List<Content>
)

data class Content(
    @SerializedName("parts") val parts: List<Part>
)

data class Part(
    @SerializedName("text") val text: String
)

// Response Models for Gemini API
data class GeminiResponse(
    val candidates: List<Candidate>
)

data class Candidate(
    val content: ResponseContent
)

data class ResponseContent(
    val parts: List<ResponsePart>
)

data class ResponsePart(
    val text: String
)

// Parsed outputs matching the Python LLM parser
data class ParsedTransaction(
    val descripcion: String,
    val amount: Double,
    val categoria: String,
    val tipo: String, // "Ingreso" o "Gasto"
    @SerializedName("is_investment") val isInvestment: Boolean = false,
    @SerializedName("tipo_activo") val tipoActivo: String? = null, // "Dolar Blue", etc.
    @SerializedName("input_currency") val inputCurrency: String = "ARS", // "USD" o "ARS"
    @SerializedName("rate_type") val rateType: String? = null, // "blue", "mep", "oficial"
    @SerializedName("explicit_rate") val explicitRate: Double? = null
)

data class ParsedGoal(
    val nombre: String,
    val monto: Double,
    val fecha: String // YYYY-MM-DD
)

class GeminiParser(private val apiService: GeminiApiService) {

    private val categories = listOf(
        "Impuestos - Monotributo", "Impuestos - Responsable Inscripto", "Impuestos - General",
        "Impuestos - IIBB", "Impuestos - Bienes Personales", "Impuestos - Tasas Municipales",
        "Deducible - Salud", "Deducible - Domestica", "Deducible - Donaciones",
        "Deducible - Hipoteca", "Deducible - Equipamiento", "Tarjetas/Deudas",
        "Ingresos", "Ahorro e Inversion", "Vivienda", "Servicios",
        "Viajes y Turismo", "Supermercado", "Hogar", "Transporte",
        "Delivery", "Salidas", "Gastos Hormiga", "Entretenimiento",
        "Suscripciones", "Salud", "Cuidado Personal", "Compras",
        "Ropa", "Regalos", "Educacion", "Tecnologia", "Mascotas",
        "Mantenimiento"
    )

    suspend fun parseTransaction(text: String, apiKey: String): ParsedTransaction? {
        val prompt = """
        Rol: Eres un Contador Público Argentino Senior experto en categorización de gastos y finanzas personales.
        Tu trabajo es interpretar un movimiento financiero informal (escrito en jerga argentina o natural) y estructurarlo en formato JSON.

        ### CATEGORÍAS VÁLIDAS:
        Clasifica el movimiento en la categoría que MEJOR encaje conceptualmente de esta lista:
        ${categories.joinToString(", ")}

        ### REGLAS DE INTERPRETACIÓN (ARGENTINA):
        1. **Monto y Moneda:**
           - "15k" o "15 lucas" = 15000.
           - "1 palo" = 1000000.
           - "5 gambas" = 500.
           - Si dice "20 USD a 980", el gasto real es en pesos (20 * 980), calcula el total.
           - **IMPORTANTE:** Si dice "Dolar" a secas (sin "Blue", "MEP"), asume Dolar Oficial (rate_type: "oficial").
        
        2. **Categorización Inteligente:**
           - Si es un supermercado (Coto, Dia, Jumbo, Chino) -> "Supermercado".
           - Si es combustible (Shell, YPF) -> "Transporte".
           - Si es Netflix, Spotify -> "Suscripciones".
           - Si es compra de Activos (Dolar, Cedears, Crypto) -> "Ahorro e Inversion".

        3. **Campos del JSON:**
           - "descripcion": Texto limpio, breve, Title Case (ej: "Compra Coto", "Sueldo").
           - "categoria": Exactamente una de la lista provista.
           - "tipo": "Ingreso" o "Gasto".
           - "is_investment": true si es compra de Activos (Dolar, Cedears, Crypto), false en otro caso.
           - "tipo_activo": null o uno de: "Dolar Blue", "Dolar MEP", "Dolar Oficial", "CEDEAR", "Crypto".
           - "input_currency": "USD" o "ARS".
           - "amount": Número decimal (el valor numérico que ingresó el usuario, ej: 100 si compró 100 dólares, o 15000 si gastó 15000 pesos).
           - "rate_type": "blue", "mep", "oficial" (o null).
           - "explicit_rate": Número decimal si especificó cotización, de lo contrario null.

        ### INPUT:
        "$text"

        Devuelve ÚNICAMENTE el objeto JSON de salida. Ejemplo:
        { "descripcion": "Compra Usd Ahorro", "amount": 100, "categoria": "Ahorro e Inversion", "tipo": "Gasto", "is_investment": true, "tipo_activo": "Dolar Blue", "input_currency": "USD", "rate_type": "blue", "explicit_rate": null }
        """.trimIndent()

        return try {
            val request = GeminiRequest(contents = listOf(Content(parts = listOf(Part(text = prompt)))))
            val response = apiService.generateContent(apiKey, request)
            val jsonText = response.candidates.firstOrNull()?.content?.parts?.firstOrNull()?.text ?: ""
            
            // Limpiar posibles bloques de markdown como ```json ... ```
            val cleanJson = jsonText.trim()
                .removePrefix("```json")
                .removeSuffix("```")
                .trim()
                
            Gson().fromJson(cleanJson, ParsedTransaction::class.java)
        } catch (e: Exception) {
            e.printStackTrace()
            null
        }
    }

    suspend fun parseGoal(text: String, apiKey: String): ParsedGoal? {
        val currentDateStr = SimpleDateFormat("yyyy-MM-dd", Locale.getDefault()).format(Date())
        
        val prompt = """
        Rol: Eres un Asistente Financiero experto.
        Tu tarea es extraer una META FINANCIERA de un texto informal.
        
        CONTEXTO TEMPORAL: Hoy es $currentDateStr.
        
        ### INPUT:
        "$text"

        ### REGLAS:
        1. Identifica el OBJETIVO (ej: "Viaje Disney").
        2. Identifica el MONTO TOTAL (el valor objetivo).
        3. Identifica la FECHA OBJETIVO (YYYY-MM-DD).
           - Si menciona "Diciembre" o "fin de año" sin año, asume el año actual (${currentDateStr.take(4)}). Si ya pasó hoy ($currentDateStr), usa el año siguiente.
           - Si no hay fecha, deja string vacío "".

        Devuelve ÚNICAMENTE el objeto JSON de salida. Ejemplo:
        { "nombre": "Cambiar Auto", "monto": 15000000, "fecha": "2026-06-30" }
        """.trimIndent()

        return try {
            val request = GeminiRequest(contents = listOf(Content(parts = listOf(Part(text = prompt)))))
            val response = apiService.generateContent(apiKey, request)
            val jsonText = response.candidates.firstOrNull()?.content?.parts?.firstOrNull()?.text ?: ""
            val cleanJson = jsonText.trim()
                .removePrefix("```json")
                .removeSuffix("```")
                .trim()
            Gson().fromJson(cleanJson, ParsedGoal::class.java)
        } catch (e: Exception) {
            e.printStackTrace()
            null
        }
    }
}
