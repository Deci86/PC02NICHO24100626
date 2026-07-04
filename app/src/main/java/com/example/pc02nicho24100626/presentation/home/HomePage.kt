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
import androidx.compose.ui.text.input.TextFieldValue
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavController

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HomePage(navController: NavController) {
    // Estados para controlar los inputs y la lógica básica
    var monto by remember { mutableStateOf("100") }
    var deDivisa by remember { mutableStateOf("USD") }
    var aDivisa by remember { mutableStateOf("EUR") }
    var resultado by remember { mutableStateOf("100 USD equivalen a 92,50 EUR") }

    // Estados para los menús desplegables
    var deExpanded by remember { mutableStateOf(false) }
    var aExpanded by remember { mutableStateOf(false) }

    val divisas = listOf("USD", "EUR", "PEN", "GBP","JPY")

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Color.White)
    ) {
        // --- Barra de Título superior ---
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .background(Color(0xFF212121)) // Color oscuro de la barra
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
                shape = RoundedCornerShape(8.dp)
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
                        .clickable { deExpanded = true },
                    shape = RoundedCornerShape(8.dp),
                    enabled = false, // Deshabilitamos escritura directa para usar el click
                    colors = OutlinedTextFieldDefaults.colors(
                        disabledTextColor = Color.Black,
                        disabledBorderColor = Color.LightGray
                    )
                )
                // Truco para detectar click en todo el campo
                Box(modifier = Modifier.matchParentSize().clickable { deExpanded = true })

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
                IconButton(onClick = {
                    val temp = deDivisa
                    deDivisa = aDivisa
                    aDivisa = temp
                }) {
                    Icon(
                        imageVector = Icons.Default.Refresh, // Icono similar a las flechas de refresco/cambio
                        contentDescription = "Intercambiar",
                        tint = Color.Black,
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
                        .clickable { aExpanded = true },
                    shape = RoundedCornerShape(8.dp),
                    enabled = false,
                    colors = OutlinedTextFieldDefaults.colors(
                        disabledTextColor = Color.Black,
                        disabledBorderColor = Color.LightGray
                    )
                )
                Box(modifier = Modifier.matchParentSize().clickable { aExpanded = true })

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

            // Botón: Convertir
            Button(
                onClick = {
                    // Aquí iría tu lógica real de conversión. Por ahora emula la UI:
                    val montoNum = monto.toDoubleOrNull() ?: 0.0
                    val factor = if (deDivisa == "USD" && aDivisa == "EUR") 0.925 else 1.0
                    val calculado = montoNum * factor
                    resultado = String.format("$monto $deDivisa equivalen a %.2f $aDivisa", calculado)
                },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(50.dp),
                shape = RoundedCornerShape(8.dp),
                colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF2B6CB0)) // Azul del botón
            ) {
                Text(text = "Convertir", fontSize = 18.sp, color = Color.White)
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