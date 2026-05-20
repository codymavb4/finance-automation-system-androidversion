package com.example.econototal.ui.portfolio

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.TrendingUp
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.econototal.theme.IncomeGreen
import com.example.econototal.theme.NeutralGrey
import com.example.econototal.theme.SavingPurple
import com.example.econototal.ui.SharedViewModel
import com.example.econototal.ui.components.GlassCard
import kotlin.math.abs

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PortfolioScreen(
    viewModel: SharedViewModel,
    modifier: Modifier = Modifier
) {
    val rates by viewModel.dolarRates.collectAsState()
    val transactions by viewModel.transactions.collectAsState()

    // Calcular datos de portafolio localmente en base a las transacciones
    val usdTransactions = transactions.filter { it.assetType != null && it.assetQuantity != null }
    val totalUsdHoldings = usdTransactions.sumOf { it.assetQuantity ?: 0.0 }
    
    // Costo histórico en pesos
    val totalCostArs = usdTransactions.sumOf { abs(it.amount) }
    
    // Obtener cotización MEP y Blue de Room para evaluar
    val blueRateObj = rates.find { it.casa == "blue" }
    val mepRateObj = rates.find { it.casa == "bolsa" }
    
    val blueVenta = blueRateObj?.venta ?: 1.0
    val mepVenta = mepRateObj?.venta ?: 1.0
    
    // Valuación actual
    val currentValuationBlue = totalUsdHoldings * blueVenta
    val currentValuationMep = totalUsdHoldings * mepVenta
    
    // Rendimientos (ROI)
    val returnBlue = currentValuationBlue - totalCostArs
    val roiBlue = if (totalCostArs > 0) (returnBlue / totalCostArs) * 100 else 0.0

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Text(
                        "Patrimonio y Divisas",
                        fontWeight = FontWeight.Bold,
                        fontSize = 20.sp,
                        color = Color.White
                    )
                },
                actions = {
                    IconButton(onClick = { viewModel.forceRefreshRates() }) {
                        Icon(imageVector = Icons.Default.Refresh, contentDescription = "Refrescar Cotizaciones", tint = Color.White)
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.background
                )
            )
        },
        modifier = modifier
    ) { innerPadding ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .padding(horizontal = 16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp),
            contentPadding = PaddingValues(bottom = 24.dp)
        ) {
            // Sección Portafolio de Inversión
            item {
                GlassCard(modifier = Modifier.fillMaxWidth()) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column {
                            Text("Mi Cartera de USD", color = NeutralGrey, fontSize = 12.sp, fontWeight = FontWeight.Bold)
                            Spacer(modifier = Modifier.height(4.dp))
                            Text(
                                String.format(java.util.Locale.getDefault(), "U\$D %.2f", totalUsdHoldings),
                                color = SavingPurple,
                                fontSize = 24.sp,
                                fontWeight = FontWeight.Bold
                            )
                        }
                        Icon(imageVector = Icons.Default.TrendingUp, contentDescription = null, tint = SavingPurple, modifier = Modifier.size(36.dp))
                    }
                    
                    Spacer(modifier = Modifier.height(16.dp))
                    Divider(color = Color(0x2294A3B8))
                    Spacer(modifier = Modifier.height(16.dp))

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Column {
                            Text("Inversión Inicial", color = NeutralGrey, fontSize = 11.sp)
                            Text(String.format("$%,.0f", totalCostArs), color = Color.White, fontWeight = FontWeight.SemiBold, fontSize = 14.sp)
                        }
                        Column(horizontalAlignment = Alignment.End) {
                            Text("Valuación (Dólar Blue)", color = NeutralGrey, fontSize = 11.sp)
                            Text(String.format("$%,.0f", currentValuationBlue), color = Color.White, fontWeight = FontWeight.SemiBold, fontSize = 14.sp)
                        }
                    }

                    Spacer(modifier = Modifier.height(12.dp))

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Column {
                            Text("Retorno total (Blue)", color = NeutralGrey, fontSize = 11.sp)
                            val returnColor = if (returnBlue >= 0) IncomeGreen else Color(0xFFF43F5E)
                            Text(
                                String.format("$%,.0f", returnBlue),
                                color = returnColor,
                                fontWeight = FontWeight.Bold,
                                fontSize = 14.sp
                            )
                        }
                        Column(horizontalAlignment = Alignment.End) {
                            Text("Rendimiento ROI", color = NeutralGrey, fontSize = 11.sp)
                            val returnColor = if (roiBlue >= 0) IncomeGreen else Color(0xFFF43F5E)
                            Text(
                                String.format("%.1f%%", roiBlue),
                                color = returnColor,
                                fontWeight = FontWeight.Bold,
                                fontSize = 14.sp
                            )
                        }
                    }
                }
            }

            // Encabezado Divisas
            item {
                Text(
                    text = "Cotizaciones del Dólar en Argentina",
                    color = Color.White,
                    fontSize = 15.sp,
                    fontWeight = FontWeight.Bold,
                    modifier = Modifier.padding(start = 4.dp, top = 8.dp)
                )
            }

            // Grilla de Cotizaciones
            if (rates.isEmpty()) {
                item {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(200.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        CircularProgressIndicator()
                    }
                }
            } else {
                // Generar filas para cotizaciones de manera scrollable
                val chunks = rates.chunked(2)
                chunks.forEach { pair ->
                    item {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            pair.forEach { rate ->
                                RateCard(
                                    rate = rate,
                                    modifier = Modifier.weight(1f)
                                )
                            }
                            if (pair.size == 1) {
                                Spacer(modifier = Modifier.weight(1f))
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun RateCard(
    rate: com.example.econototal.data.model.DolarRate,
    modifier: Modifier = Modifier
) {
    GlassCard(modifier = modifier) {
        Text(
            text = rate.nombre,
            color = SavingPurple,
            fontSize = 14.sp,
            fontWeight = FontWeight.Bold
        )
        Spacer(modifier = Modifier.height(10.dp))
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Column {
                Text("Compra", color = NeutralGrey, fontSize = 10.sp)
                Text(
                    text = String.format("$%,.0f", rate.compra),
                    color = Color.White,
                    fontWeight = FontWeight.SemiBold,
                    fontSize = 14.sp
                )
            }
            Column(horizontalAlignment = Alignment.End) {
                Text("Venta", color = NeutralGrey, fontSize = 10.sp)
                Text(
                    text = String.format("$%,.0f", rate.venta),
                    color = Color.White,
                    fontWeight = FontWeight.SemiBold,
                    fontSize = 14.sp
                )
            }
        }
    }
}
