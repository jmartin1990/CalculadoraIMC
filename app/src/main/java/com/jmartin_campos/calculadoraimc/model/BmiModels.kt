package com.jmartin_campos.calculadoraimc.model

import androidx.annotation.DrawableRes
import androidx.compose.ui.graphics.Color
import com.jmartin_campos.calculadoraimc.R
import java.util.Locale

// ============================================================================
// 1. ENUMERADO DE SEXO (Gender)
// Modela un conjunto cerrado y finito de opciones mediante 'enum class'.
// Al evitar cadenas de texto libres (Strings), se garantiza seguridad de tipos
// en tiempo de compilación: es imposible pasar un valor inválido o con errores
// ortográficos a las funciones de cálculo o selección de recursos.
// ============================================================================
enum class Gender(val label: String) {
    HOMBRE("Hombre"),
    MUJER("Mujer")
}

// ============================================================================
// 2. ENUMERADO DE CATEGORÍAS DE IMC (BmiCategory)
// Encapsula toda la configuración visual y clínica de cada rango en un único
// punto de verdad (Single Source of Truth). Cada constante del enum funciona
// como un objeto completo con sus propias propiedades inmutables ('val'):
//   - title: nombre oficial de la categoría.
//   - riskLabel: indicador breve de nivel de riesgo.
//   - primaryColor: color principal en formato ARGB (0xFF = opacidad máxima),
//     calibrado para mantener buen contraste de lectura sobre fondo blanco.
//   - containerColor: tono de fondo suave para contenedores y tarjetas.
//   - recommendation: texto orientativo asociado al diagnóstico.
// ============================================================================
enum class BmiCategory(
    val title: String,
    val riskLabel: String,
    val primaryColor: Color,
    val containerColor: Color,
    val recommendation: String
) {
    BAJO_PESO(
        title = "Bajo peso",
        riskLabel = "Atención · Peso insuficiente",
        primaryColor = Color(0xFF2E7D32),
        containerColor = Color(0xFFE8F5E9),
        recommendation = "Tu IMC indica un peso por debajo de lo recomendado. Consulta con un profesional para asegurar un aporte calórico y nutricional adecuado."
    ),
    PESO_NORMAL(
        title = "Peso normal",
        riskLabel = "Saludable · Riesgo bajo",
        primaryColor = Color(0xFF7CB342),
        containerColor = Color(0xFFF1F8E9),
        recommendation = "Tu IMC está en rango saludable respecto a tu estatura. Mantén alimentación variada, buena hidratación y actividad física regular para conservarlo."
    ),
    SOBREPESO(
        title = "Sobrepeso",
        riskLabel = "Precaución · Riesgo moderado",
        primaryColor = Color(0xFFD68910),
        containerColor = Color(0xFFFFF3D6),
        recommendation = "Tu IMC refleja un ligero exceso de peso respecto a tu estatura. Es un buen momento para ajustar porciones, reducir azúcares ultraprocesados e incrementar el ejercicio aeróbico semanal."
    ),
    OBESIDAD_I(
        title = "Obesidad de grado I",
        riskLabel = "Riesgo alto · Control médico",
        primaryColor = Color(0xFFEF6C00),
        containerColor = Color(0xFFFFF3E0),
        recommendation = "Tu IMC se sitúa en rango de obesidad grado I. Es recomendable establecer un plan de alimentación equilibrada y actividad física supervisada."
    ),
    OBESIDAD_II(
        title = "Obesidad de grado II",
        riskLabel = "Riesgo muy alto · Seguimiento",
        primaryColor = Color(0xFFD84315),
        containerColor = Color(0xFFFBE9E7),
        recommendation = "Tu IMC indica obesidad grado II, lo que incrementa el riesgo cardiovascular y metabólico. Busca orientación médica para un plan personalizado."
    ),
    OBESIDAD_III(
        title = "Obesidad de grado III",
        riskLabel = "Riesgo extremo · Atención prioritaria",
        primaryColor = Color(0xFFC62828),
        containerColor = Color(0xFFFFEBEE),
        recommendation = "Tu IMC corresponde a obesidad grado III. Es prioritario acudir a valoración médica especializada para cuidar tu salud integral."
    );

    // ========================================================================
    // 3. RESOLUCIÓN DINÁMICA DE RECURSOS GRÁFICOS
    // Cruza dos dimensiones (sexo y categoría) mediante bloques 'when'
    // exhaustivos para devolver el identificador entero (R.drawable.*)
    // del vector gráfico correspondiente.
    // La anotación @DrawableRes activa la verificación estática del compilador
    // para asegurar que el entero devuelto apunta realmente a un recurso drawable
    // y no a un número arbitrario.
    // ========================================================================
    @DrawableRes
    fun getSilhouetteRes(gender: Gender): Int {
        return when (gender) {
            Gender.HOMBRE -> when (this) {
                BAJO_PESO -> R.drawable.ic_hombre_bajo_peso
                PESO_NORMAL -> R.drawable.ic_hombre_peso_normal
                SOBREPESO -> R.drawable.ic_hombre_sobrepeso
                OBESIDAD_I -> R.drawable.ic_hombre_obesidad_1
                OBESIDAD_II -> R.drawable.ic_hombre_obesidad_2
                OBESIDAD_III -> R.drawable.ic_hombre_obesidad_3
            }
            Gender.MUJER -> when (this) {
                BAJO_PESO -> R.drawable.ic_mujer_bajo_peso
                PESO_NORMAL -> R.drawable.ic_mujer_peso_normal
                SOBREPESO -> R.drawable.ic_mujer_sobrepeso
                OBESIDAD_I -> R.drawable.ic_mujer_obesidad_1
                OBESIDAD_II -> R.drawable.ic_mujer_obesidad_2
                OBESIDAD_III -> R.drawable.ic_mujer_obesidad_3
            }
        }
    }
}

// ============================================================================
// 4. MODELO INMUTABLE DE RESULTADO (Data Class)
// Actúa como objeto de transferencia de datos (DTO) entre la capa de cálculo
// y la capa de presentación. Al declararse como 'data class' con propiedades
// 'val' (inmutables), Kotlin genera automáticamente equals(), hashCode(),
// toString() y copy(), facilitando que Jetpack Compose detecte cambios de
// estado de forma segura y eficiente durante la recomposición.
// ============================================================================
data class BmiResult(
    val patientName: String,
    val gender: Gender,
    val bmiValue: Double,
    val category: BmiCategory
) {
    // Propiedad calculada (custom getter): no ocupa memoria adicional en la
    // instancia; se evalúa bajo demanda cada vez que la interfaz solicita el
    // texto formateado. Se fija Locale.US para garantizar el punto decimal ('.')
    // independientemente de la configuración regional del dispositivo.
    val formattedBmi: String
        get() = String.format(Locale.US, "%.1f", bmiValue)
}

// ============================================================================
// 5. MOTOR DE CÁLCULO (Patrón Singleton mediante 'object')
// Encapsula la lógica de negocio pura sin mantener estado interno ni depender
// de componentes de interfaz gráfica. Al usar 'object', existe una única
// instancia global en memoria y sus métodos pueden invocarse directamente
// sin necesidad de instanciar la clase.
// ============================================================================
object BmiCalculator {
    fun calculate(
        name: String,
        gender: Gender,
        weightKg: Double,
        heightCm: Double
    ): BmiResult {
        // Conversión de unidades de centímetros a metros (división en coma
        // flotante '100.0' para evitar truncamiento de división entera).
        val heightMeters = heightCm / 100.0

        // Aplicación de la fórmula estándar: masa (kg) / estatura² (m²).
        val rawBmi = weightKg / (heightMeters * heightMeters)

        // Clasificación por rangos continuos mediante 'when' sin argumento.
        // Las condiciones se evalúan secuencialmente de arriba abajo, por lo
        // que cada umbral descarta automáticamente los valores inferiores.
        val category = when {
            rawBmi < 18.5 -> BmiCategory.BAJO_PESO
            rawBmi < 25.0 -> BmiCategory.PESO_NORMAL
            rawBmi < 30.0 -> BmiCategory.SOBREPESO
            rawBmi < 35.0 -> BmiCategory.OBESIDAD_I
            rawBmi < 40.0 -> BmiCategory.OBESIDAD_II
            else -> BmiCategory.OBESIDAD_III
        }

        // Saneamiento del nombre: .trim() elimina espacios accidentales al inicio
        // o al final, e .ifEmpty asigna un valor por defecto si el campo quedó vacío
        // para que la cabecera de resultados nunca muestre un texto incompleto.
        val sanitizedName = name.trim().ifEmpty { "Paciente" }

        // Construcción y retorno del objeto inmutable con los datos procesados.
        return BmiResult(
            patientName = sanitizedName,
            gender = gender,
            bmiValue = rawBmi,
            category = category
        )
    }
}