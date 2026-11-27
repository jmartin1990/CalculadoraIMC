package com.jmartin_campos.calculadoraimc

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.BackHandler
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.animation.Crossfade
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.Surface
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.tooling.preview.Preview
import com.jmartin_campos.calculadoraimc.model.BmiCalculator
import com.jmartin_campos.calculadoraimc.model.BmiResult
import com.jmartin_campos.calculadoraimc.model.Gender
import com.jmartin_campos.calculadoraimc.ui.screens.FormScreen
import com.jmartin_campos.calculadoraimc.ui.screens.ResultScreen
import com.jmartin_campos.calculadoraimc.ui.theme.CalculadoraIMCTheme

// ============================================================================
// ACTIVIDAD PRINCIPAL (Punto de entrada de la aplicación)
// En Jetpack Compose, una única ComponentActivity aloja toda la interfaz
// declarativa mediante setContent { ... }, sustituyendo a los antiguos archivos
// XML de layout y a múltiples Activities o Fragments.
// ============================================================================
class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        // Extiende el lienzo de la app de borde a borde (detrás de la barra de
        // estado superior y la barra de navegación inferior). Los márgenes
        // seguros se gestionan dentro de cada pantalla con statusBarsPadding()
        // y navigationBarsPadding() para que el fondo blanco cubra toda la pantalla.
        enableEdgeToEdge()

        setContent {
            CalculadoraIMCTheme {
                Surface(
                    modifier = Modifier.fillMaxSize(),
                    color = Color.White
                ) {
                    // ========================================================
                    // ESTADO DE NAVEGACIÓN (Single Source of Truth)
                    // Controla qué pantalla se muestra en cada momento:
                    // - Si es null -> renderiza FormScreen (formulario).
                    // - Si contiene un BmiResult -> renderiza ResultScreen.
                    // ========================================================
                    var currentResult by remember { mutableStateOf<BmiResult?>(null) }

                    // Intercepta el botón físico o gesto "Atrás" del sistema
                    // únicamente cuando estamos en la pantalla de resultados,
                    // permitiendo regresar al formulario en lugar de cerrar la app.
                    BackHandler(enabled = currentResult != null) {
                        currentResult = null
                    }

                    // ========================================================
                    // TRANSICIÓN ANIMADA ENTRE PANTALLAS (Crossfade)
                    // Observa cambios en 'targetState' (currentResult) y aplica
                    // una transición suave de fundido entre el formulario y los
                    // resultados siguiendo el patrón Unidirectional Data Flow:
                    // los datos bajan por parámetros y los eventos suben por lambdas.
                    // ========================================================
                    Crossfade(
                        targetState = currentResult,
                        label = "TransicionPantallas"
                    ) { result ->
                        if (result == null) {
                            FormScreen(
                                onCalculateSuccess = { calculatedResult ->
                                    currentResult = calculatedResult
                                }
                            )
                        } else {
                            ResultScreen(
                                result = result,
                                onBackClick = {
                                    currentResult = null
                                }
                            )
                        }
                    }
                }
            }
        }
    }
}

// ============================================================================
// VISTAS PREVIAS EN ANDROID STUDIO (@Preview)
// Permiten inspeccionar y validar ambas pantallas directamente en el panel
// Split/Design del IDE sin necesidad de compilar ni ejecutar el emulador.
// ============================================================================
@Preview(showBackground = true, name = "1. Formulario")
@Composable
fun FormScreenPreview() {
    CalculadoraIMCTheme {
        FormScreen(onCalculateSuccess = {})
    }
}

@Preview(showBackground = true, name = "2. Resultado Hombre - Sobrepeso")
@Composable
fun ResultScreenMalePreview() {
    CalculadoraIMCTheme {
        val sampleResult = BmiCalculator.calculate(
            name = "Juan Martín",
            gender = Gender.HOMBRE,
            weightKg = 85.0,
            heightCm = 175.0
        )
        ResultScreen(result = sampleResult, onBackClick = {})
    }
}

@Preview(showBackground = true, name = "3. Resultado Mujer - Peso Normal")
@Composable
fun ResultScreenFemalePreview() {
    CalculadoraIMCTheme {
        val sampleResult = BmiCalculator.calculate(
            name = "Carla Burgos",
            gender = Gender.MUJER,
            weightKg = 60.0,
            heightCm = 165.0
        )
        ResultScreen(result = sampleResult, onBackClick = {})
    }
}