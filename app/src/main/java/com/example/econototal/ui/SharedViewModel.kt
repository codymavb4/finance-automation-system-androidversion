package com.example.econototal.ui

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.econototal.data.local.AppDatabase
import com.example.econototal.data.local.AppSettings
import com.example.econototal.data.model.DolarRate
import com.example.econototal.data.model.Goal
import com.example.econototal.data.model.Transaction
import com.example.econototal.data.repository.FinancialAnalytics
import com.example.econototal.data.repository.FinancialRepository
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch


sealed interface ProcessingState {
    object Idle : ProcessingState
    object Processing : ProcessingState
    data class Success(val parsedText: String) : ProcessingState
    data class Error(val error: String) : ProcessingState
}

sealed interface ValidationState {
    object Idle : ValidationState
    object Validating : ValidationState
    object Success : ValidationState
    data class Error(val error: String) : ValidationState
}

data class AnalyticsState(
    val metrics: FinancialAnalytics.BasicMetrics,
    val healthKpi: FinancialAnalytics.HealthKpi,
    val goalStatus: FinancialAnalytics.GoalStatus,
    val topExpenses: List<FinancialAnalytics.CategorySummary>,
    val monthlyEvolution: List<FinancialAnalytics.MonthlySummary>
)

class SharedViewModel(application: Application) : AndroidViewModel(application) {

    private val db = AppDatabase.getDatabase(application)
    private val repository = FinancialRepository(
        transactionDao = db.transactionDao(),
        goalDao = db.goalDao(),
        dolarRateDao = db.dolarRateDao(),
        context = application
    )

    val settings = AppSettings(application)

    // Flow definitions from Repository
    val transactions: StateFlow<List<Transaction>> = repository.transactionsFlow
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val activeGoal: StateFlow<Goal?> = repository.activeGoalFlow
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), null)

    val dolarRates: StateFlow<List<DolarRate>> = repository.dolarRatesFlow
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    // Processing states

    private val _processingState = MutableStateFlow<ProcessingState>(ProcessingState.Idle)
    val processingState: StateFlow<ProcessingState> = _processingState.asStateFlow()

    private val _validationState = MutableStateFlow<ValidationState>(ValidationState.Idle)
    val validationState: StateFlow<ValidationState> = _validationState.asStateFlow()

    // Reactive Analytics calculations
    val analyticsState: StateFlow<AnalyticsState?> = combine(transactions, activeGoal) { txs, goal ->
        val analytics = FinancialAnalytics(txs, goal)
        val metrics = analytics.calculateBasicMetrics()
        val health = analytics.calculateHealthKpi(metrics)
        val goalStatus = analytics.calculateGoalStatus()
        val topExpenses = analytics.getTopExpenses()
        val monthlyEvolution = analytics.getMonthlyEvolution()
        
        AnalyticsState(
            metrics = metrics,
            healthKpi = health,
            goalStatus = goalStatus,
            topExpenses = topExpenses,
            monthlyEvolution = monthlyEvolution
        )
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), null)

    init {
        // Cargar tasas al iniciar
        viewModelScope.launch(Dispatchers.IO) {
            repository.refreshExchangeRates()
        }
    }

    fun forceRefreshRates() {
        viewModelScope.launch(Dispatchers.IO) {
            repository.refreshExchangeRates(force = true)
        }
    }

    // Process a natural language entry
    fun processTransactionInput(text: String) {
        if (text.isBlank()) return
        val apiKey = settings.geminiApiKey.trim()
        if (apiKey.isBlank()) {
            _processingState.value = ProcessingState.Error("⚠️ Por favor configura tu Gemini API Key en Ajustes.")
            return
        }

        viewModelScope.launch(Dispatchers.IO) {
            _processingState.value = ProcessingState.Processing
            val result = repository.processNaturalLanguageTransaction(text, apiKey)
            if (result != null) {
                _processingState.value = ProcessingState.Success(
                    "✅ Registrado: ${result.description} | ${String.format("$%,.2f", result.amount)}"
                )
            } else {
                if (text.startsWith("META:", ignoreCase = true)) {
                    _processingState.value = ProcessingState.Success("🎯 Meta configurada con éxito.")
                } else {
                    _processingState.value = ProcessingState.Error("❌ No se pudo interpretar la entrada. Intenta de otra forma.")
                }
            }
        }
    }

    fun resetProcessingState() {
        _processingState.value = ProcessingState.Idle
    }

    fun validateAndSaveApiKey(apiKey: String) {
        val cleanApiKey = apiKey.trim()
        if (cleanApiKey.isBlank()) {
            _validationState.value = ValidationState.Error("⚠️ La API Key no puede estar vacía.")
            return
        }
        viewModelScope.launch(Dispatchers.IO) {
            _validationState.value = ValidationState.Validating
            val result = repository.validateGeminiApiKey(cleanApiKey)
            if (result.isSuccess) {
                // Solo si la validación es correcta, guardamos la key en la configuración
                settings.geminiApiKey = cleanApiKey
                _validationState.value = ValidationState.Success
            } else {
                val errorMsg = result.exceptionOrNull()?.message ?: "Error desconocido"
                _validationState.value = ValidationState.Error("❌ $errorMsg")
            }
        }
    }

    fun resetValidationState() {
        _validationState.value = ValidationState.Idle
    }

    fun deleteTransaction(transaction: Transaction) {
        viewModelScope.launch(Dispatchers.IO) {
            repository.deleteTransaction(transaction)
        }
    }

    fun addManualGoal(name: String, amount: Double, date: String) {
        viewModelScope.launch(Dispatchers.IO) {
            val goal = Goal(name = name, targetAmount = amount, targetDate = date, isActive = true)
            repository.saveGoal(goal)
        }
    }

    fun clearAllData() {
        viewModelScope.launch(Dispatchers.IO) {
            repository.clearLocalData()
        }
    }


}
