# 📱 Calculadora de IMC (Índice de Masa Corporal)

Aplicación nativa para Android desarrollada en **Kotlin** y **Jetpack Compose** bajo las guías de diseño **Material Design 3**. Permite calcular el Índice de Masa Corporal (IMC) en adultos, clasificar el resultado según los rangos clínicos estándar y mostrar una representación visual personalizada según el sexo y la complexión corporal del paciente.

---

## ✨ Características principales

* **Cálculo y clasificación clínica automática:** Implementa la fórmula estándar $\text{IMC} = \frac{\text{peso (kg)}}{\text{estatura (m)}^2}$ y clasifica el resultado en 6 categorías (*Bajo peso*, *Peso normal*, *Sobrepeso*, *Obesidad de grado I*, *Obesidad de grado II* y *Obesidad de grado III*).
* **Ilustraciones vectoriales dinámicas (`VectorDrawable`):** Incluye 12 recursos gráficos XML personalizados (2 sexos × 6 categorías) seleccionados dinámicamente en tiempo de ejecución sin pérdida de calidad ni distorsión de escala.
* **Identidad visual adaptativa:** La pantalla de resultados adapta su paleta de colores (banner numérico, título diagnóstico, etiqueta de riesgo y tarjeta de recomendación) según la categoría obtenida.
* **Validación defensiva de formularios:** Controla campos vacíos, formatos decimales con punto o coma y rangos fisiológicos válidos de peso (20–350 kg) y estatura (80–250 cm).
* **Persistencia ante rotación y navegación fluida:** Conserva los datos introducidos al girar el dispositivo (`rememberSaveable`), gestiona el botón/gesto *Atrás* del sistema (`BackHandler`) y anima las transiciones entre pantallas (`Crossfade`).

---

## 🛠️ Stack tecnológico y arquitectura

* **Lenguaje:** Kotlin
* **Interfaz de usuario:** Jetpack Compose + Material 3
* **Gráficos:** Android Vector Drawables (XML)
* **Arquitectura:** Separación de responsabilidades (Modelo / UI) con flujo de datos unidireccional (*Unidirectional Data Flow* y *State Hoisting*).

### Estructura del proyecto

```text
app/src/main/
├── java/com/jmartin_campos/calculadoraimc/
│   ├── MainActivity.kt              # Punto de entrada, gestión del estado de navegación y Crossfade
│   ├── model/
│   │   └── BmiModels.kt             # Enums (Gender, BmiCategory), DTO (BmiResult) y motor (BmiCalculator)
│   └── ui/
│       ├── screens/
│       │   ├── FormScreen.kt        # Pantalla de entrada de datos con validación reactiva
│       │   └── ResultScreen.kt      # Pantalla stateless de diagnóstico, silueta y recomendaciones
│       └── theme/                   # Configuración de tema, tipografía y colores Material 3
└── res/drawable/
    ├── ic_hombre_*.xml              # 6 siluetas vectoriales masculinas
    └── ic_mujer_*.xml               # 6 siluetas vectoriales femeninas
```

## 📊 Rangos de clasificación implementados

| Categoría | Rango de IMC (kg/m²) | Indicador de riesgo |
|---|---:|---|
| Bajo peso | < 18.5 | Atención · Peso insuficiente |
| Peso normal | 18.5–24.9 | Saludable · Riesgo bajo |
| Sobrepeso | 25.0–29.9 | Precaución · Riesgo moderado |
| Obesidad de grado I | 30.0–34.9 | Riesgo alto · Control médico |
| Obesidad de grado II | 35.0–39.9 | Riesgo muy alto · Seguimiento |
| Obesidad de grado III | ≥ 40.0 | Riesgo extremo · Atención prioritaria |

## 🚀 Cómo ejecutar el proyecto

1. Clona este repositorio:

   ```bash
   git clone https://github.com/jmartin1990/CalculadoraIMC.git
   ```
2. Abre la carpeta del proyecto en Android Studio (Ladybug o superior).
3. Espera a que Gradle sincronice las dependencias.
4. Ejecuta la aplicación en un emulador o dispositivo físico con Android 8.0 (API 26) o superior.

## 👨‍💻 Autor

Juan Martín Campos