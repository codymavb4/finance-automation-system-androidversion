package com.example.econototal.ui.settings

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Visibility
import androidx.compose.material.icons.filled.VisibilityOff
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.econototal.theme.ExpenseRed
import com.example.econototal.theme.IncomeGreen
import com.example.econototal.theme.NeutralGrey
import com.example.econototal.theme.SavingPurple
import com.example.econototal.ui.SharedViewModel
import com.example.econototal.ui.ValidationState
import com.example.econototal.ui.components.GlassCard

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SettingsScreen(
    viewModel: SharedViewModel,
    modifier: Modifier = Modifier
) {
    val validationState by viewModel.validationState.collectAsState()

    var apiKeyInput by remember { mutableStateOf(viewModel.settings.geminiApiKey) }
    var emailInput by remember { mutableStateOf(viewModel.settings.userEmail) }

    var isApiKeyVisible by remember { mutableStateOf(false) }
    var showDeleteConfirm by remember { mutableStateOf(false) }
    
    val scrollState = rememberScrollState()

    // Guardado automático al cambiar valores (solo para Email)
    LaunchedEffect(emailInput) {
        viewModel.settings.userEmail = emailInput
    }

    DisposableEffect(Unit) {
        onDispose {
            viewModel.resetValidationState()
        }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Text(
                        "Configuración",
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
                .padding(horizontal = 16.dp)
                .verticalScroll(scrollState),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            // Sección Perfil
            GlassCard(modifier = Modifier.fillMaxWidth()) {
                Text("Perfil del Usuario", color = SavingPurple, fontSize = 14.sp, fontWeight = FontWeight.Bold)
                Spacer(modifier = Modifier.height(12.dp))
                
                OutlinedTextField(
                    value = emailInput,
                    onValueChange = { emailInput = it },
                    label = { Text("Correo Electrónico") },
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(12.dp),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedTextColor = Color.White,
                        unfocusedTextColor = Color.White
                    )
                )
            }

            // Sección Gemini API
            GlassCard(modifier = Modifier.fillMaxWidth()) {
                Text("Motor de IA (Google Gemini)", color = SavingPurple, fontSize = 14.sp, fontWeight = FontWeight.Bold)
                Spacer(modifier = Modifier.height(6.dp))
                Text(
                    "Se utiliza para interpretar tus textos en lenguaje natural de forma local y segura. Puedes generar tu clave gratis en Google AI Studio.",
                    color = NeutralGrey,
                    fontSize = 11.sp
                )
                Spacer(modifier = Modifier.height(12.dp))
                
                OutlinedTextField(
                    value = apiKeyInput,
                    onValueChange = { 
                        apiKeyInput = it 
                        viewModel.resetValidationState() // Resetea el estado al escribir de nuevo
                    },
                    label = { Text("Gemini API Key") },
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(12.dp),
                    visualTransformation = if (isApiKeyVisible) VisualTransformation.None else PasswordVisualTransformation(),
                    trailingIcon = {
                        IconButton(onClick = { isApiKeyVisible = !isApiKeyVisible }) {
                            Icon(
                                imageVector = if (isApiKeyVisible) Icons.Default.Visibility else Icons.Default.VisibilityOff,
                                contentDescription = "Mostrar API Key",
                                tint = NeutralGrey
                            )
                        }
                    },
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedTextColor = Color.White,
                        unfocusedTextColor = Color.White
                    )
                )

                Spacer(modifier = Modifier.height(16.dp))

                Button(
                    onClick = { viewModel.validateAndSaveApiKey(apiKeyInput) },
                    modifier = Modifier.fillMaxWidth(),
                    enabled = validationState !is ValidationState.Validating,
                    shape = RoundedCornerShape(12.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = MaterialTheme.colorScheme.primary,
                        disabledContainerColor = MaterialTheme.colorScheme.primary.copy(alpha = 0.5f)
                    )
                ) {
                    if (validationState is ValidationState.Validating) {
                        CircularProgressIndicator(modifier = Modifier.size(20.dp), strokeWidth = 2.dp, color = Color.White)
                        Spacer(modifier = Modifier.width(10.dp))
                        Text("Verificando clave...")
                    } else {
                        Text("Validar y Guardar API Key")
                    }
                }

                // Feedback visual de validación
                when (val state = validationState) {
                    is ValidationState.Success -> {
                        Spacer(modifier = Modifier.height(12.dp))
                        Text(
                            text = "✅ API Key válida. Guardada correctamente.",
                            color = IncomeGreen,
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Bold
                        )
                    }
                    is ValidationState.Error -> {
                        Spacer(modifier = Modifier.height(12.dp))
                        Text(
                            text = state.error,
                            color = ExpenseRed,
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Bold
                        )
                    }
                    else -> {}
                }
            }



            // Sección Acciones de Datos
            GlassCard(modifier = Modifier.fillMaxWidth()) {
                Text("Administración de Datos", color = ExpenseRed, fontSize = 14.sp, fontWeight = FontWeight.Bold)
                Spacer(modifier = Modifier.height(12.dp))
                
                Button(
                    onClick = { showDeleteConfirm = true },
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(12.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = ExpenseRed.copy(alpha = 0.2f),
                        contentColor = ExpenseRed
                    )
                ) {
                    Text("Borrar Todos los Datos Locales")
                }
            }


            
            Spacer(modifier = Modifier.height(16.dp))
        }
    }

    if (showDeleteConfirm) {
        AlertDialog(
            onDismissRequest = { showDeleteConfirm = false },
            title = { Text("¿Borrar Base de Datos?", fontWeight = FontWeight.Bold) },
            text = { Text("Esta acción es irreversible y borrará todo tu historial guardado localmente de forma física. ¿Deseas proceder?") },
            confirmButton = {
                TextButton(
                    onClick = {
                        viewModel.clearAllData()
                        showDeleteConfirm = false
                    }
                ) {
                    Text("Proceder", color = ExpenseRed)
                }
            },
            dismissButton = {
                TextButton(onClick = { showDeleteConfirm = false }) {
                    Text("Cancelar", color = Color.White)
                }
            }
        )
    }
}
