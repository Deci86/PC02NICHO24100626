package com.example.pc02nicho24100626.presentation.home

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowDropDown
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavController
import com.example.pc02nicho24100626.data.api.CurrencyApiManager
import com.example.pc02nicho24100626.data.remote.FirebaseAuthManager
import kotlinx.coroutines.launch

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HomePage(navController: NavController) {
    var monto by remember { mutableStateOf("100") }
    var deDivisa by remember { mutableStateOf("USD") }
    var aDivisa by remember { mutableStateOf("EUR") }
    var resultado by remember { mutableStateOf("Introduce un monto y presiona Convertir") }

    // Estado para controlar la animación de carga de la API
    var isLoading by remember { mutableStateOf(false) }

    var deExpanded by remember { mutableStateOf(false) }
    var aExpanded by remember { mutableStateOf(false) }

    val divisas = listOf("USD", "EUR", "AUD", "JPY", "RON")

    // Scope nativo de Compose para ejecutar la suspensión del API Manager
    val coroutineScope = rememberCoroutineScope()

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Color.White)
    ) {
        // --- Barra de Título superior ---
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .background(Color(0xFF212121))
                .padding(vertical = 16.dp, horizontal = 20.dp)
        ) {
            Text(
                text = "Conversor de Divisas",
                color = Color.White,
                fontSize = 22.sp,
                fontWeight = FontWeight.Bold
            )
        }

        // --- Cuerpo de la interfaz ---
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(24.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            // Campo de entrada: Monto
            OutlinedTextField(
                value = monto,
                onValueChange = { monto = it },
                label = { Text("Monto") },
                modifier = Modifier.fillMaxWidth(),
                singleLine = true,
                shape = RoundedCornerShape(8.dp),
                enabled = !isLoading
            )

            // Etiqueta: De
            Text(text = "De", fontSize = 16.sp, fontWeight = FontWeight.SemiBold)

            // Selector: De Divisa
            Box(modifier = Modifier.fillMaxWidth()) {
                OutlinedTextField(
                    value = deDivisa,
                    onValueChange = {},
                    readOnly = true,
                    trailingIcon = {
                        Icon(Icons.Default.ArrowDropDown, contentDescription = null)
                    },
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable(enabled = !isLoading) { deExpanded = true },
                    shape = RoundedCornerShape(8.dp),
                    enabled = false,
                    colors = OutlinedTextFieldDefaults.colors(
                        disabledTextColor = Color.Black,
                        disabledBorderColor = Color.LightGray
                    )
                )
                Box(modifier = Modifier.matchParentSize().clickable(enabled = !isLoading) { deExpanded = true })

                DropdownMenu(expanded = deExpanded, onDismissRequest = { deExpanded = false }) {
                    divisas.forEach { divisa ->
                        DropdownMenuItem(
                            text = { Text(divisa) },
                            onClick = {
                                deDivisa = divisa
                                deExpanded = false
                            }
                        )
                    }
                }
            }

            // Icono de intercambio (Swap)
            Box(
                modifier = Modifier.fillMaxWidth(),
                contentAlignment = Alignment.Center
            ) {
                IconButton(
                    onClick = {
                        val temp = deDivisa
                        deDivisa = aDivisa
                        aDivisa = temp
                    },
                    enabled = !isLoading
                ) {
                    Icon(
                        imageVector = Icons.Default.Refresh,
                        contentDescription = "Intercambiar",
                        tint = if (isLoading) Color.Gray else Color.Black,
                        modifier = Modifier.size(28.dp)
                    )
                }
            }

            // Etiqueta: A
            Text(text = "A", fontSize = 16.sp, fontWeight = FontWeight.SemiBold)

            // Selector: A Divisa
            Box(modifier = Modifier.fillMaxWidth()) {
                OutlinedTextField(
                    value = aDivisa,
                    onValueChange = {},
                    readOnly = true,
                    trailingIcon = {
                        Icon(Icons.Default.ArrowDropDown, contentDescription = null)
                    },
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable(enabled = !isLoading) { aExpanded = true },
                    shape = RoundedCornerShape(8.dp),
                    enabled = false,
                    colors = OutlinedTextFieldDefaults.colors(
                        disabledTextColor = Color.Black,
                        disabledBorderColor = Color.LightGray
                    )
                )
                Box(modifier = Modifier.matchParentSize().clickable(enabled = !isLoading) { aExpanded = true })

                DropdownMenu(expanded = aExpanded, onDismissRequest = { aExpanded = false }) {
                    divisas.forEach { divisa ->
                        DropdownMenuItem(
                            text = { Text(divisa) },
                            onClick = {
                                aDivisa = divisa
                                aExpanded = false
                            }
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(8.dp))

            // Botón: Convertir consumiendo la API de Frankfurter
            // Dentro de tu HomePage.kt -> En el botón de "Convertir"
            Button(
                onClick = {
                    val montoNum = monto.toDoubleOrNull()
                    if (montoNum != null) {
                        isLoading = true
                        coroutineScope.launch {
                            // 1. Buscamos el tipo de cambio en la API
                            val resultApi = CurrencyApiManager.getExchangeRate(deDivisa, aDivisa)

                            resultApi.onSuccess { rate ->
                                val calculado = montoNum * rate
                                resultado = String.format("$monto $deDivisa equivalen a %.2f $aDivisa", calculado)

                                // 2. Guardamos los datos de forma segura en Firebase Firestore
                                val resultFirebase = FirebaseAuthManager.saveConversion(
                                    monto = montoNum,
                                    monedaOrigen = deDivisa,
                                    monedaDestino = aDivisa,
                                    resultado = calculado
                                )

                                resultFirebase.onFailure { exception ->
                                    println("Error al guardar historial: ${exception.localizedMessage}")
                                }

                            }.onFailure { exception ->
                                resultado = "Error de conexión: ${exception.localizedMessage}"
                            }
                            isLoading = false
                        }
                    } else {
                        resultado = "Por favor, ingresa un monto numérico válido."
                    }
                },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(50.dp),
                enabled = !isLoading,
                shape = RoundedCornerShape(8.dp),
                colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF2B6CB0))
            ) {
                if (isLoading) {
                    CircularProgressIndicator(color = Color.White, modifier = Modifier.size(24.dp))
                } else {
                    Text(text = "Convertir", fontSize = 18.sp, color = Color.White)
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            // Texto de resultado
            Text(
                text = resultado,
                fontSize = 16.sp,
                color = Color.Black
            )
        }
    }
}