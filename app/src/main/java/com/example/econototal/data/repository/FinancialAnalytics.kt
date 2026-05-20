package com.example.econototal.data.repository

import com.example.econototal.data.model.Goal
import com.example.econototal.data.model.Transaction
import java.text.SimpleDateFormat
import java.util.*
import kotlin.math.abs
import kotlin.math.max
import kotlin.math.min

class FinancialAnalytics(
    private val transactions: List<Transaction>,
    private val activeGoal: Goal? = null
) {
    data class BasicMetrics(
        val ingresos: Double,
        val gastos: Double,
        val ahorro: Double,
        val balance: Double
    )

    data class HealthKpi(
        val ratePercentage: Double,
        val status: String, // "SALUDABLE" o "ALERTA"
        val message: String
    )

    data class GoalStatus(
        val nombre: String,
        val metaObjetivo: Double,
        val progresoPct: Double,
        val montoFaltante: Double,
        val superavit: Double,
        val diasRestantes: Long,
        val ahorroMensualNecesario: Double
    )

    data class CategorySummary(
        val category: String,
        val totalAmount: Double
    )

    data class MonthlySummary(
        val month: String, // YYYY-MM
        val ingresos: Double,
        val gastos: Double,
        val ahorro: Double,
        val balance: Double
    )

    fun calculateBasicMetrics(): BasicMetrics {
        if (transactions.isEmpty()) {
            return BasicMetrics(0.0, 0.0, 0.0, 0.0)
        }

        var ingresos = 0.0
        var ahorro = 0.0
        var gastos = 0.0

        for (tx in transactions) {
            if (tx.amount > 0) {
                ingresos += tx.amount
            } else {
                if (tx.category.equals("Ahorro e Inversion", ignoreCase = true)) {
                    ahorro += abs(tx.amount)
                } else {
                    gastos += abs(tx.amount)
                }
            }
        }

        val balance = ingresos - gastos - ahorro
        return BasicMetrics(ingresos, gastos, ahorro, balance)
    }

    fun calculateHealthKpi(metrics: BasicMetrics): HealthKpi {
        val ingresos = metrics.ingresos
        val ahorro = metrics.ahorro
        val balance = metrics.balance

        if (ingresos == 0.0) {
            return HealthKpi(0.0, "ALERTA", "⚠️ Sin ingresos registrados.")
        }

        val rate = (ahorro + balance) / ingresos
        val pct = rate * 100

        return if (rate > 0.2) {
            HealthKpi(pct, "SALUDABLE", String.format(Locale.getDefault(), "✅ SALUDABLE: Tasa de ahorro del %.1f%%.", pct))
        } else {
            HealthKpi(pct, "ALERTA", String.format(Locale.getDefault(), "⚠️ ALERTA: Ahorro bajo (%.1f%%). Ideal > 20%%.", pct))
        }
    }

    fun calculateGoalStatus(): GoalStatus {
        val metrics = calculateBasicMetrics()
        val capitalActual = metrics.ahorro + metrics.balance
        
        val goal = activeGoal
        if (goal == null || goal.targetAmount <= 1.0) {
            return GoalStatus(
                nombre = "Sin Meta Configurada",
                metaObjetivo = 0.0,
                progresoPct = 0.0,
                montoFaltante = 0.0,
                superavit = 0.0,
                diasRestantes = 0,
                ahorroMensualNecesario = 0.0
            )
        }

        val target = goal.targetAmount
        val progresoPct = min(capitalActual / target, 1.0)
        val faltante = max(target - capitalActual, 0.0)
        val superavit = max(capitalActual - target, 0.0)

        var diasRestantes: Long = 0
        var ahorroMensual = 0.0

        if (goal.targetDate.isNotBlank()) {
            try {
                val sdf = SimpleDateFormat("yyyy-MM-dd", Locale.getDefault())
                val targetDateObj = sdf.parse(goal.targetDate)
                val today = Calendar.getInstance().apply {
                    set(Calendar.HOUR_OF_DAY, 0)
                    set(Calendar.MINUTE, 0)
                    set(Calendar.SECOND, 0)
                    set(Calendar.MILLISECOND, 0)
                }.time
                
                if (targetDateObj != null) {
                    val diff = targetDateObj.time - today.time
                    diasRestantes = max(diff / (1000 * 60 * 60 * 24), 0)
                    
                    if (diasRestantes > 0 && faltante > 0) {
                        val mesesRestantes = diasRestantes / 30.0
                        ahorroMensual = if (mesesRestantes > 0) faltante / mesesRestantes else 0.0
                    }
                }
            } catch (e: Exception) {
                e.printStackTrace()
            }
        }

        return GoalStatus(
            nombre = goal.name,
            metaObjetivo = target,
            progresoPct = progresoPct,
            montoFaltante = faltante,
            superavit = superavit,
            diasRestantes = diasRestantes,
            ahorroMensualNecesario = ahorroMensual
        )
    }

    fun getTopExpenses(): List<CategorySummary> {
        return transactions
            .filter { it.amount < 0 && !it.category.equals("Ahorro e Inversion", ignoreCase = true) }
            .groupBy { it.category }
            .map { entry -> CategorySummary(entry.key, entry.value.sumOf { abs(it.amount) }) }
            .sortedByDescending { it.totalAmount }
    }

    fun getMonthlyEvolution(): List<MonthlySummary> {
        val grouped = transactions.groupBy { it.monthYear }
        val summaries = mutableListOf<MonthlySummary>()

        for ((month, txList) in grouped) {
            var ingresos = 0.0
            var ahorro = 0.0
            var gastos = 0.0

            for (tx in txList) {
                if (tx.amount > 0) {
                    ingresos += tx.amount
                } else {
                    if (tx.category.equals("Ahorro e Inversion", ignoreCase = true)) {
                        ahorro += abs(tx.amount)
                    } else {
                        gastos += abs(tx.amount)
                    }
                }
            }

            val balance = ingresos - gastos - ahorro
            summaries.add(MonthlySummary(month, ingresos, gastos, ahorro, balance))
        }

        return summaries.sortedBy { it.month }
    }
}
