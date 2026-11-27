package com.jmartin_campos.calculadoraimc.ui.screens

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.jmartin_campos.calculadoraimc.model.BmiCalculator
import com.jmartin_campos.calculadoraimc.model.BmiResult
import com.jmartin_campos.calculadoraimc.model.Gender

// ============================================================================
// PANTALLA DE FORMULARIO (FormScreen)
// Gestiona la entrada de datos del paciente mediante estados reactivos locales
// ('rememberSaveable') y eleva el resultado validado hacia MainActivity
// aplicando el patrón arquitectónico State Hoisting.
// ============================================================================
@Composable
fun FormScreen(
    // Función lambda (State Hoisting): FormScreen no navega directamente,
    // sino que entrega el resultado válido al componente padre (MainActivity).
    onCalculateSuccess: (BmiResult) -> Unit
) {
    // ESTADOS REACTIVOS DE LA PANTALLA:
    // Usamos 'rememberSaveable' para que si el usuario gira el móvil (vertical <-> horizontal),
    // los datos escritos no se borren al recrearse la actividad.
    var name by rememberSaveable { mutableStateOf("") }
    var selectedGender by rememberSaveable { mutableStateOf(Gender.HOMBRE) }
    var weightText by rememberSaveable { mutableStateOf("") }
    var heightText by rememberSaveable { mutableStateOf("") }
    var errorMessage by rememberSaveable { mutableStateOf<String?>(null) }

    // Paleta cromática principal de la pantalla de entrada
    val titleNavy = Color(0xFF0B3C78)
    val primaryBlue = Color(0xFF1565C0)
    val borderGray = Color(0xFF8E95A2)

    // Estilo tipográfico de gran legibilidad para los valores escritos en los campos
    val fieldTextStyle = TextStyle(
        fontSize = 22.sp,
        fontWeight = FontWeight.Medium,
        color = Color(0xFF14171D)
    )

    // Colores unificados para los OutlinedTextField de Material 3
    val fieldColors = OutlinedTextFieldDefaults.colors(
        focusedBorderColor = primaryBlue,
        unfocusedBorderColor = borderGray,
        focusedLabelColor = primaryBlue,
        unfocusedLabelColor = Color(0xFF4A4F5A),
        cursorColor = primaryBlue
    )

    // Column apila los elementos verticalmente con espaciados proporcionados.
    // statusBarsPadding() y navigationBarsPadding() evitan solapamientos con las
    // barras del sistema cuando la actividad usa diseño edge-to-edge.
    // verticalScroll evita que el teclado tape el botón en pantallas pequeñas.
    Column(
        modifier = Modifier
            .fillMaxSize()
            .statusBarsPadding()
            .navigationBarsPadding()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 24.dp, vertical = 20.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        // ====================================================================
        // 1. TÍTULO Y SUBTÍTULO PRINCIPAL
        // ====================================================================
        Text(
            text = "Calculadora\nde IMC",
            fontSize = 46.sp,
            lineHeight = 48.sp,
            fontWeight = FontWeight.ExtraBold,
            color = titleNavy,
            textAlign = TextAlign.Center
        )

        Spacer(modifier = Modifier.height(10.dp))

        Text(
            text = "Evaluación de índice de masa\ncorporal para adultos",
            fontSize = 20.sp,
            lineHeight = 25.sp,
            fontWeight = FontWeight.Normal,
            color = Color(0xFF1E222A),
            textAlign = TextAlign.Center
        )

        Spacer(modifier = Modifier.height(24.dp))

        // ====================================================================
        // 2. CAMPO NOMBRE DEL PACIENTE
        // OutlinedTextField integra la etiqueta ('label') en el borde superior
        // y mantiene una altura mínima generosa para facilitar el toque táctil.
        // ====================================================================
        OutlinedTextField(
            value = name,
            onValueChange = { nuevoTexto ->
                name = nuevoTexto
                errorMessage = null // Al corregir, ocultamos el mensaje de error
            },
            label = { Text("Nombre", fontSize = 16.sp) },
            placeholder = { Text("Ej. Juan Martín", fontSize = 20.sp) },
            textStyle = fieldTextStyle,
            singleLine = true,
            shape = RoundedCornerShape(8.dp),
            colors = fieldColors,
            keyboardOptions = KeyboardOptions(capitalization = KeyboardCapitalization.Words),
            modifier = Modifier
                .fillMaxWidth()
                .defaultMinSize(minHeight = 68.dp)
        )

        Spacer(modifier = Modifier.height(18.dp))

        // ====================================================================
        // 3. SELECTOR DE SEXO (FILTER CHIPS DE MATERIAL 3)
        // ====================================================================
        Column(modifier = Modifier.fillMaxWidth()) {
            Text(
                text = "Sexo",
                fontSize = 19.sp,
                fontWeight = FontWeight.SemiBold,
                color = Color(0xFF1A1D24)
            )

            Spacer(modifier = Modifier.height(10.dp))

            Row(horizontalArrangement = Arrangement.spacedBy(14.dp)) {
                // Recorremos automáticamente los valores del enum Gender (HOMBRE, MUJER)
                Gender.entries.forEach { gender ->
                    val isSelected = selectedGender == gender

                    // FilterChip de Material 3 muestra el icono de verificación al seleccionarse
                    FilterChip(
                        selected = isSelected,
                        onClick = { selectedGender = gender },
                        label = {
                            Text(
                                text = gender.label,
                                fontSize = 19.sp,
                                fontWeight = if (isSelected) FontWeight.SemiBold else FontWeight.Normal,
                                modifier = Modifier.padding(vertical = 8.dp, horizontal = 10.dp)
                            )
                        },
                        shape = RoundedCornerShape(50),
                        leadingIcon = if (isSelected) {
                            {
                                Icon(
                                    imageVector = Icons.Rounded.Check,
                                    contentDescription = "Seleccionado",
                                    modifier = Modifier.size(22.dp)
                                )
                            }
                        } else null,
                        colors = FilterChipDefaults.filterChipColors(
                            containerColor = Color.White,
                            labelColor = Color(0xFF1A1D24),
                            selectedContainerColor = Color(0xFFD6E4FF),
                            selectedLabelColor = titleNavy,
                            selectedLeadingIconColor = titleNavy
                        ),
                        border = FilterChipDefaults.filterChipBorder(
                            enabled = true,
                            selected = isSelected,
                            borderColor = borderGray,
                            selectedBorderColor = Color.Transparent
                        )
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(18.dp))

        // ====================================================================
        // 4. CAMPO PESO (KG)
        // ====================================================================
        OutlinedTextField(
            value = weightText,
            onValueChange = {
                weightText = it
                errorMessage = null
            },
            label = { Text("Peso (kg)", fontSize = 16.sp) },
            placeholder = { Text("Ej. 85", fontSize = 20.sp) },
            textStyle = fieldTextStyle,
            singleLine = true,
            shape = RoundedCornerShape(8.dp),
            colors = fieldColors,
            // Abre teclado numérico decimal directamente
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
            modifier = Modifier
                .fillMaxWidth()
                .defaultMinSize(minHeight = 68.dp)
        )

        Spacer(modifier = Modifier.height(18.dp))

        // ====================================================================
        // 5. CAMPO ESTATURA (CM)
        // ====================================================================
        OutlinedTextField(
            value = heightText,
            onValueChange = {
                heightText = it
                errorMessage = null
            },
            label = { Text("Estatura (cm)", fontSize = 16.sp) },
            placeholder = { Text("Ej. 175", fontSize = 20.sp) },
            textStyle = fieldTextStyle,
            singleLine = true,
            shape = RoundedCornerShape(8.dp),
            colors = fieldColors,
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
            modifier = Modifier
                .fillMaxWidth()
                .defaultMinSize(minHeight = 68.dp)
        )

        // ====================================================================
        // 6. AVISO DE VALIDACIÓN (solo se compone si errorMessage != null)
        // ====================================================================
        if (errorMessage != null) {
            Spacer(modifier = Modifier.height(14.dp))
            Text(
                text = errorMessage!!,
                color = Color(0xFFC62828),
                fontSize = 16.sp,
                fontWeight = FontWeight.Medium,
                modifier = Modifier.fillMaxWidth()
            )
        }

        Spacer(modifier = Modifier.height(28.dp))

        // ====================================================================
        // 7. BOTÓN PRINCIPAL DE CÁLCULO
        // ====================================================================
        Button(
            onClick = {
                // Convertimos texto a Double de forma segura (acepta coma o punto decimal)
                val weight = weightText.replace(',', '.').toDoubleOrNull()
                val height = heightText.replace(',', '.').toDoubleOrNull()

                // Validación defensiva para evitar valores absurdos o división por cero
                when {
                    name.isBlank() -> {
                        errorMessage = "Por favor, introduce el nombre del paciente."
                    }
                    weight == null || weight !in 20.0..350.0 -> {
                        errorMessage = "Introduce un peso válido entre 20 y 350 kg."
                    }
                    height == null || height !in 80.0..250.0 -> {
                        errorMessage = "Introduce una estatura válida entre 80 y 250 cm."
                    }
                    else -> {
                        val result = BmiCalculator.calculate(
                            name = name,
                            gender = selectedGender,
                            weightKg = weight,
                            heightCm = height
                        )
                        onCalculateSuccess(result)
                    }
                }
            },
            shape = RoundedCornerShape(50),
            colors = ButtonDefaults.buttonColors(containerColor = primaryBlue),
            modifier = Modifier
                .fillMaxWidth()
                .height(62.dp)
        ) {
            Text(
                text = "CALCULAR IMC",
                fontSize = 19.sp,
                fontWeight = FontWeight.Bold,
                letterSpacing = 0.8.sp
            )
        }
    }
}