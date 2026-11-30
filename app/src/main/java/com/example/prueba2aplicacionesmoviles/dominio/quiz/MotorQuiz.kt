package com.example.prueba2aplicacionesmoviles.dominio.quiz

import kotlin.math.roundToInt

// Una pregunta del quiz. indiceCorrecto es la posición (desde 0) de la opción correcta.
data class Pregunta(
    val id: Long,
    val enunciado: String,
    val opciones: List<String>,
    val indiceCorrecto: Int,
    val explicacion: String = ""
)

// Un puntaje del ranking que entrega el microservicio.
data class Puntaje(
    val nombre: String,
    val aciertos: Int,
    val total: Int
) {
    val porcentaje: Int get() = MotorQuiz.porcentaje(aciertos, total)
}

// Estado de una partida. Es inmutable: cada acción devuelve un estado nuevo.
data class EstadoQuiz(
    val preguntas: List<Pregunta> = emptyList(),
    val indiceActual: Int = 0,
    val respuestaElegida: Int? = null,
    val aciertos: Int = 0
) {
    val total: Int get() = preguntas.size
    val preguntaActual: Pregunta? get() = preguntas.getOrNull(indiceActual)
    val respondida: Boolean get() = respuestaElegida != null
    val terminado: Boolean get() = preguntas.isNotEmpty() && indiceActual >= preguntas.size
    val esUltima: Boolean get() = indiceActual == preguntas.lastIndex
    val acerto: Boolean
        get() = respuestaElegida != null && respuestaElegida == preguntaActual?.indiceCorrecto
}

/**
 * Reglas del quiz en Kotlin puro (sin Android ni Compose), igual que los validadores:
 * la pantalla solo muestra lo que esto responde y todo se puede probar con tests unitarios.
 */
object MotorQuiz {

    // Arma una partida nueva descartando preguntas mal formadas.
    fun iniciar(preguntas: List<Pregunta>): EstadoQuiz = EstadoQuiz(preguntas.filter(::esValida))

    fun esValida(pregunta: Pregunta): Boolean =
        pregunta.enunciado.isNotBlank() &&
            pregunta.opciones.size >= 2 &&
            pregunta.indiceCorrecto in pregunta.opciones.indices

    // Registra la opción elegida. Solo se puede responder una vez por pregunta.
    fun responder(estado: EstadoQuiz, opcion: Int): EstadoQuiz {
        val pregunta = estado.preguntaActual ?: return estado
        if (estado.respondida || opcion !in pregunta.opciones.indices) return estado
        val suma = if (opcion == pregunta.indiceCorrecto) 1 else 0
        return estado.copy(respuestaElegida = opcion, aciertos = estado.aciertos + suma)
    }

    // Pasa a la siguiente pregunta; no se puede avanzar sin responder.
    fun siguiente(estado: EstadoQuiz): EstadoQuiz =
        if (!estado.respondida || estado.terminado) estado
        else estado.copy(indiceActual = estado.indiceActual + 1, respuestaElegida = null)

    fun porcentaje(aciertos: Int, total: Int): Int =
        if (total <= 0) 0 else (aciertos * 100f / total).roundToInt().coerceIn(0, 100)

    fun mensajeFinal(porcentaje: Int): String = when {
        porcentaje >= 80 -> "¡Excelente! Sabes cuidar muy bien tus documentos."
        porcentaje >= 50 -> "¡Bien! Vas por buen camino."
        else -> "Sigue practicando, ¡tú puedes!"
    }
}
