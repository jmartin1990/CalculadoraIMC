package com.jmartin_campos.calculadoraimc.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.jmartin_campos.calculadoraimc.model.BmiResult

// ============================================================================
// PANTALLA DE RESULTADO (ResultScreen)
// Función Composable puramente declarativa y sin estado interno (stateless).
// Su única responsabilidad es renderizar la interfaz gráfica a partir de los
// datos inmutables recibidos en 'result' y delegar la acción de regreso al
// componente padre mediante el callback 'onBackClick' (patrón State Hoisting).
// ============================================================================
@Composable
fun ResultScreen(
    result: BmiResult,
    onBackClick: () -> Unit
) {
    // Extraemos la referencia a la categoría diagnóstica para acceder de forma
    // directa a su paleta de colores, etiquetas e identificador de ilustración.
    val category = result.category
    val primaryBlue = Color(0xFF1565C0)
    val darkText = Color(0xFF14171D)

    // Contenedor vertical principal (Column):
    // - fillMaxSize(): ocupa todo el espacio disponible de la pantalla.
    // - statusBarsPadding() y navigationBarsPadding(): reservan los márgenes
    //   seguros del sistema operativo cuando la actividad usa modo edge-to-edge.
    // - verticalScroll(rememberScrollState()): habilita el desplazamiento vertical
    //   y recuerda la posición del scroll ante recomposiciones.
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
        // 1. CABECERA CON IDENTIFICACIÓN DEL PACIENTE
        // Destaca el nombre del paciente en negrita mediante buildAnnotatedString
        // y centra el texto horizontalmente para mantener simetría visual.
        // ====================================================================
        Text(
            text = buildAnnotatedString {
                withStyle(SpanStyle(fontWeight = FontWeight.Medium)) {
                    append("Paciente: ")
                }
                withStyle(SpanStyle(fontWeight = FontWeight.Bold)) {
                    append(result.patientName)
                }
            },
            fontSize = 27.sp,
            color = darkText,
            textAlign = TextAlign.Center,
            modifier = Modifier.fillMaxWidth()
        )

        Spacer(modifier = Modifier.height(14.dp))

        // ====================================================================
        // 2. BANNER DE RESULTADO NUMÉRICO
        // Surface crea un contenedor con bordes redondeados (RoundedCornerShape).
        // Su color de fondo (containerColor) y el acento cromático del valor
        // numérico se adaptan dinámicamente según la categoría calculada.
        // ====================================================================
        Surface(
            color = category.containerColor,
            shape = RoundedCornerShape(14.dp),
            modifier = Modifier.fillMaxWidth()
        ) {
            Text(
                text = buildAnnotatedString {
                    withStyle(
                        SpanStyle(
                            color = darkText,
                            fontWeight = FontWeight.SemiBold
                        )
                    ) {
                        append("IMC Calculado: ")
                    }
                    withStyle(
                        SpanStyle(
                            color = category.primaryColor,
                            fontWeight = FontWeight.ExtraBold
                        )
                    ) {
                        append("${result.formattedBmi} kg/m²")
                    }
                },
                fontSize = 22.sp,
                textAlign = TextAlign.Center,
                modifier = Modifier.padding(vertical = 18.dp, horizontal = 14.dp)
            )
        }

        Spacer(modifier = Modifier.height(18.dp))

        // ====================================================================
        // 3. ILUSTRACIÓN VECTORIAL DINÁMICA
        // - getSilhouetteRes(result.gender) resuelve en tiempo de ejecución cuál
        //   de los 12 recursos vectoriales XML (2 sexos x 6 categorías) cargar.
        // - ContentScale.Fit escala la imagen proporcionalmente dentro de los
        //   285.dp de altura sin recortarla ni deformarla, respetando el
        //   viewportWidth propio de cada silueta.
        // ====================================================================
        Image(
            painter = painterResource(id = category.getSilhouetteRes(result.gender)),
            contentDescription = "Silueta ${result.gender.label} - ${category.title}",
            contentScale = ContentScale.Fit,
            modifier = Modifier.height(285.dp)
        )

        Spacer(modifier = Modifier.height(12.dp))

        // ====================================================================
        // 4. DIAGNÓSTICO PRINCIPAL
        // Destaca el nombre de la categoría aplicando su color semántico
        // principal (primaryColor) con jerarquía tipográfica muy marcada.
        // ====================================================================
        Text(
            text = category.title,
            fontSize = 38.sp,
            lineHeight = 42.sp,
            fontWeight = FontWeight.ExtraBold,
            color = category.primaryColor,
            textAlign = TextAlign.Center,
            modifier = Modifier.fillMaxWidth()
        )

        Spacer(modifier = Modifier.height(8.dp))

        // ====================================================================
        // 5. INDICADOR DE RIESGO EN FORMATO PÍLDORA (Badge)
        // RoundedCornerShape(50) aplica un radio del 50% de la altura del
        // componente, generando extremos completamente semicirculares.
        // ====================================================================
        Surface(
            color = category.containerColor,
            shape = RoundedCornerShape(50)
        ) {
            Text(
                text = category.riskLabel,
                fontSize = 17.sp,
                fontWeight = FontWeight.SemiBold,
                color = category.primaryColor,
                textAlign = TextAlign.Center,
                modifier = Modifier.padding(horizontal = 20.dp, vertical = 8.dp)
            )
        }

        Spacer(modifier = Modifier.height(18.dp))

        // ====================================================================
        // 6. TARJETA DE ORIENTACIÓN Y RECOMENDACIÓN
        // Agrupa el texto descriptivo dentro de un contenedor cromático coherente
        // con el diagnóstico, con tipografía amplia, centrada e interlineado
        // cómodo para facilitar su lectura.
        // ====================================================================
        Surface(
            color = category.containerColor,
            shape = RoundedCornerShape(14.dp),
            modifier = Modifier.fillMaxWidth()
        ) {
            Text(
                text = category.recommendation,
                fontSize = 18.sp,
                lineHeight = 25.sp,
                fontWeight = FontWeight.Normal,
                color = Color(0xFF1A1D24),
                textAlign = TextAlign.Center,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp, vertical = 18.dp)
            )
        }

        Spacer(modifier = Modifier.height(22.dp))

        // ====================================================================
        // 7. BOTÓN INFERIOR DE RETORNO
        // OutlinedButton representa una acción secundaria con borde fino
        // (BorderStroke) que invoca el evento onBackClick al ser pulsado.
        // ====================================================================
        OutlinedButton(
            onClick = onBackClick,
            shape = RoundedCornerShape(50),
            border = BorderStroke(1.dp, Color(0xFF8E95A2)),
            modifier = Modifier
                .fillMaxWidth()
                .height(58.dp)
        ) {
            Text(
                text = "Volver",
                fontSize = 20.sp,
                color = primaryBlue,
                fontWeight = FontWeight.SemiBold,
                textAlign = TextAlign.Center
            )
        }
    }
}