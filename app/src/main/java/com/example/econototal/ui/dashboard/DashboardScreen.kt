package com.example.econototal.ui.dashboard

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowDownward
import androidx.compose.material.icons.filled.ArrowUpward
import androidx.compose.material.icons.filled.Savings
import androidx.compose.material.icons.filled.Wallet
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.econototal.theme.ExpenseRed
import com.example.econototal.theme.IncomeGreen
import com.example.econototal.theme.NeutralGrey
import com.example.econototal.theme.SavingPurple
import com.example.econototal.ui.SharedViewModel
import com.example.econototal.ui.components.*

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DashboardScreen(
    viewModel: SharedViewModel,
    modifier: Modifier = Modifier
) {
    val analyticsState by viewModel.analyticsState.collectAsState()

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Text(
                        "EconoTotal Dashboard",
                        fontWeight = FontWeight.Bold,
                        fontSize = 20.sp,
                        color = Color.White
                    )
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.background
                )
            )
        },
        modifier = modifier
    ) { innerPadding ->
        if (analyticsState == null) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding),
                contentAlignment = Alignment.Center
            ) {
                Text("No hay transacciones registradas. Escribe en el Asistente para empezar.")
            }
        } else {
            val state = analyticsState!!
            val metrics = state.metrics
            val health = state.healthKpi
            val goal = state.goalStatus

            LazyColumn(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding)
                    .padding(horizontal = 16.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp),
                contentPadding = PaddingValues(bottom = 24.dp)
            ) {
                // Salud Financiera Banner
                item {
                    GlassCard(modifier = Modifier.fillMaxWidth()) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = "Salud Financiera",
                                    color = NeutralGrey,
                                    fontSize = 14.sp,
                                    fontWeight = FontWeight.Medium
                                )
                                Spacer(modifier = Modifier.height(4.dp))
                                Text(
                                    text = health.message,
                                    color = Color.White,
                                    fontSize = 15.sp,
                                    fontWeight = FontWeight.SemiBold
                                )
                            }
                            Spacer(modifier = Modifier.width(16.dp))
                            CircularHealthIndicator(
                                percentage = health.ratePercentage.toFloat(),
                                status = health.status
                            )
                        }
                    }
                }

                // Cards de métricas rápidas (Ingresos, Gastos, Ahorro, Balance)
                item {
                    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            MetricCard(
                                title = "Ingresos",
                                value = String.format("$%,.2f", metrics.ingresos),
                                icon = Icons.Default.ArrowUpward,
                                iconColor = IncomeGreen,
                                modifier = Modifier.weight(1f)
                            )
                            MetricCard(
                                title = "Gastos",
                                value = String.format("$%,.2f", metrics.gastos),
                                icon = Icons.Default.ArrowDownward,
                                iconColor = ExpenseRed,
                                modifier = Modifier.weight(1f)
                            )
                        }
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            MetricCard(
                                title = "Ahorros",
                                value = String.format("$%,.2f", metrics.ahorro),
                                icon = Icons.Default.Savings,
                                iconColor = SavingPurple,
                                modifier = Modifier.weight(1f)
                            )
                            val balanceColor = if (metrics.balance >= 0) IncomeGreen else ExpenseRed
                            MetricCard(
                                title = "Balance Neto",
                                value = String.format("$%,.2f", metrics.balance),
                                icon = Icons.Default.Wallet,
                                iconColor = balanceColor,
                                modifier = Modifier.weight(1f)
                            )
                        }
                    }
                }

                // Meta Financiera Card
                item {
                    GlassCard(modifier = Modifier.fillMaxWidth()) {
                        Text(
                            text = "Meta Financiera: ${goal.nombre}",
                            color = Color.White,
                            fontSize = 16.sp,
                            fontWeight = FontWeight.Bold
                        )
                        Spacer(modifier = Modifier.height(12.dp))
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text("Capital Actual", color = NeutralGrey, fontSize = 13.sp)
                            Text(
                                String.format("$%,.2f", metrics.ahorro + metrics.balance),
                                color = Color.White,
                                fontWeight = FontWeight.Bold,
                                fontSize = 13.sp
                            )
                        }
                        Spacer(modifier = Modifier.height(4.dp))
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text("Monto Objetivo", color = NeutralGrey, fontSize = 13.sp)
                            Text(
                                String.format("$%,.2f", goal.metaObjetivo),
                                color = Color.White,
                                fontWeight = FontWeight.Bold,
                                fontSize = 13.sp
                            )
                        }
                        Spacer(modifier = Modifier.height(12.dp))
                        GradientProgress(progress = goal.progresoPct.toFloat())
                        Spacer(modifier = Modifier.height(12.dp))
                        
                        if (goal.metaObjetivo > 0) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Text("Faltante", color = NeutralGrey, fontSize = 12.sp)
                                Text(
                                    String.format("$%,.2f", goal.montoFaltante),
                                    color = ExpenseRed,
                                    fontWeight = FontWeight.SemiBold,
                                    fontSize = 12.sp
                                )
                            }
                            Spacer(modifier = Modifier.height(4.dp))
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Text("Ahorro mensual sugerido", color = NeutralGrey, fontSize = 12.sp)
                                Text(
                                    String.format("$%,.2f/mes", goal.ahorroMensualNecesario),
                                    color = Color(0xFF6366F1),
                                    fontWeight = FontWeight.SemiBold,
                                    fontSize = 12.sp
                                )
                            }
                            Spacer(modifier = Modifier.height(4.dp))
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Text("Plazo restante", color = NeutralGrey, fontSize = 12.sp)
                                Text(
                                    "${goal.diasRestantes} días",
                                    color = Color.White,
                                    fontWeight = FontWeight.SemiBold,
                                    fontSize = 12.sp
                                )
                            }
                        }
                    }
                }

                // Gráfico Donut de Gastos por Categoría
                if (state.topExpenses.isNotEmpty()) {
                    item {
                        GlassCard(modifier = Modifier.fillMaxWidth()) {
                            Text(
                                text = "Distribución de Gastos",
                                color = Color.White,
                                fontSize = 16.sp,
                                fontWeight = FontWeight.Bold
                            )
                            Spacer(modifier = Modifier.height(16.dp))
                            
                            val chartColors = listOf(
                                Color(0xFFF43F5E), Color(0xFFEC4899), Color(0xFF8B5CF6),
                                Color(0xFF6366F1), Color(0xFF3B82F6), Color(0xFF06B6D4),
                                Color(0xFF10B981), Color(0xFF84CC16), Color(0xFFEAB308)
                            )
                            val segments = state.topExpenses.mapIndexed { index, exp ->
                                DonutChartSegment(
                                    category = exp.category,
                                    value = exp.totalAmount,
                                    color = chartColors[index % chartColors.size]
                                )
                            }

                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                val totalExpenses = state.topExpenses.sumOf { it.totalAmount }
                                DonutChart(
                                    segments = segments,
                                    centerLabel = "Gastos Totales",
                                    centerValue = String.format("$%,.0f", totalExpenses),
                                    modifier = Modifier.weight(1f)
                                )
                                
                                Spacer(modifier = Modifier.width(16.dp))
                                
                                Column(
                                    modifier = Modifier.weight(1.2f),
                                    verticalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    segments.take(5).forEach { segment ->
                                        Row(
                                            verticalAlignment = Alignment.CenterVertically,
                                            modifier = Modifier.fillMaxWidth()
                                        ) {
                                            Box(
                                                modifier = Modifier
                                                    .size(10.dp)
                                                    .background(segment.color, shape = RoundedCornerShape(2.dp))
                                            )
                                            Spacer(modifier = Modifier.width(6.dp))
                                            Text(
                                                text = "${segment.category}: ${String.format("$%,.0f", segment.value)}",
                                                color = Color.White,
                                                fontSize = 11.sp,
                                                fontWeight = FontWeight.Medium,
                                                maxLines = 1
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun MetricCard(
    title: String,
    value: String,
    icon: ImageVector,
    iconColor: Color,
    modifier: Modifier = Modifier
) {
    GlassCard(modifier = modifier) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Text(text = title, color = NeutralGrey, fontSize = 12.sp, fontWeight = FontWeight.Medium)
            Icon(imageVector = icon, contentDescription = title, tint = iconColor, modifier = Modifier.size(16.dp))
        }
        Spacer(modifier = Modifier.height(8.dp))
        Text(
            text = value,
            color = Color.White,
            fontSize = 16.sp,
            fontWeight = FontWeight.Bold
        )
    }
}
