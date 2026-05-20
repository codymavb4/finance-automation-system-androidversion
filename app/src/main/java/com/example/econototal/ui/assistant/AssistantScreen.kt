package com.example.econototal.ui.assistant

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Send
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.econototal.theme.ExpenseRed
import com.example.econototal.theme.IncomeGreen
import com.example.econototal.theme.NeutralGrey
import com.example.econototal.ui.ProcessingState
import com.example.econototal.ui.SharedViewModel
import com.example.econototal.ui.components.GlassCard

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AssistantScreen(
    viewModel: SharedViewModel,
    modifier: Modifier = Modifier
) {
    var inputText by remember { mutableStateOf("") }
    val processingState by viewModel.processingState.collectAsState()
    val sessionLogs = remember { mutableStateListOf<String>() }

    // Quick presets for test inputs
    val presets = listOf(
        "Gasté 15 lucas en nafta",
        "Compré 100 dólares blue a 1220",
        "Comida en Coto por 12500",
        "Ingreso de sueldo 950000",
        "META: Vacaciones, 1200000, 2026-11-20"
    )

    // Escuchar cambios de estado para agregar a logs locales
    LaunchedEffect(processingState) {
        if (processingState is ProcessingState.Success) {
            sessionLogs.add(0, (processingState as ProcessingState.Success).parsedText)
            inputText = ""
            viewModel.resetProcessingState()
        } else if (processingState is ProcessingState.Error) {
            sessionLogs.add(0, (processingState as ProcessingState.Error).error)
            viewModel.resetProcessingState()
        }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Text(
                        "Asistente Econo IA",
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
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .padding(16.dp)
        ) {
            // IA Input Panel
            GlassCard(modifier = Modifier.fillMaxWidth()) {
                Text(
                    text = "¿Qué hiciste hoy?",
                    color = Color.White,
                    fontSize = 16.sp,
                    fontWeight = FontWeight.Bold
                )
                Text(
                    text = "Ej: 'Compré 100 usd blue a 1220' o 'Gasté 15k en nafta'",
                    color = NeutralGrey,
                    fontSize = 12.sp
                )
                
                Spacer(modifier = Modifier.height(16.dp))

                OutlinedTextField(
                    value = inputText,
                    onValueChange = { inputText = it },
                    placeholder = { Text("Escribe un movimiento financiero...", color = NeutralGrey) },
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(12.dp),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedTextColor = Color.White,
                        unfocusedTextColor = Color.White,
                        focusedBorderColor = MaterialTheme.colorScheme.primary,
                        unfocusedBorderColor = GlassBorderColor
                    ),
                    trailingIcon = {
                        IconButton(
                            onClick = {
                                if (inputText.isNotBlank()) {
                                    viewModel.processTransactionInput(inputText)
                                }
                            },
                            enabled = processingState !is ProcessingState.Processing && inputText.isNotBlank()
                        ) {
                            if (processingState is ProcessingState.Processing) {
                                CircularProgressIndicator(modifier = Modifier.size(24.dp), strokeWidth = 2.dp)
                            } else {
                                Icon(
                                    imageVector = Icons.Default.Send,
                                    contentDescription = "Enviar",
                                    tint = if (inputText.isNotBlank()) MaterialTheme.colorScheme.primary else NeutralGrey
                                )
                            }
                        }
                    }
                )
            }

            Spacer(modifier = Modifier.height(16.dp))

            // Presets Rápidos
            Text(
                text = "Accesos Rápidos de Prueba",
                color = NeutralGrey,
                fontSize = 12.sp,
                fontWeight = FontWeight.Bold,
                modifier = Modifier.padding(start = 4.dp, bottom = 8.dp)
            )
            
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                LazyColumn(
                    modifier = Modifier
                        .fillMaxWidth()
                        .weight(1f)
                        .height(100.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    items(presets) { preset ->
                        PresetChip(
                            text = preset,
                            onClick = {
                                if (processingState !is ProcessingState.Processing) {
                                    inputText = preset
                                }
                            }
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(20.dp))

            // Historial de la Sesión
            Text(
                text = "Registro de la Sesión Actual",
                color = Color.White,
                fontSize = 14.sp,
                fontWeight = FontWeight.Bold,
                modifier = Modifier.padding(start = 4.dp, bottom = 8.dp)
            )

            if (sessionLogs.isEmpty()) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .weight(1f),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = "Las transacciones procesadas con IA aparecerán aquí.",
                        color = NeutralGrey,
                        fontSize = 13.sp
                    )
                }
            } else {
                LazyColumn(
                    modifier = Modifier
                        .fillMaxWidth()
                        .weight(1f),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    items(sessionLogs) { log ->
                        val logColor = when {
                            log.contains("✅") || log.contains("🎯") -> IncomeGreen
                            log.contains("❌") || log.contains("⚠️") -> ExpenseRed
                            else -> Color.White
                        }
                        GlassCard(modifier = Modifier.fillMaxWidth()) {
                            Text(
                                text = log,
                                color = logColor,
                                fontSize = 13.sp,
                                fontWeight = FontWeight.SemiBold
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun PresetChip(
    text: String,
    onClick: () -> Unit
) {
    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .clickable { onClick() },
        shape = RoundedCornerShape(8.dp),
        color = Color(0xFF1E293B),
        border = androidx.compose.foundation.BorderStroke(1.dp, Color(0x2294A3B8))
    ) {
        Text(
            text = text,
            color = Color.LightGray,
            fontSize = 12.sp,
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp)
        )
    }
}

private val GlassBorderColor = Color(0x3394A3B8)
