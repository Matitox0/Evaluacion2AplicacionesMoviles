package com.example.prueba2aplicacionesmoviles.data.repositorio

import com.example.prueba2aplicacionesmoviles.data.network.quiz.ClienteMicroservicio
import com.example.prueba2aplicacionesmoviles.data.network.quiz.QuizApiService
import com.example.prueba2aplicacionesmoviles.data.network.quiz.SolicitudPuntajeDto
import com.example.prueba2aplicacionesmoviles.dominio.quiz.MotorQuiz
import com.example.prueba2aplicacionesmoviles.dominio.quiz.Pregunta
import com.example.prueba2aplicacionesmoviles.dominio.quiz.PreguntasLocales
import com.example.prueba2aplicacionesmoviles.dominio.quiz.Puntaje
import kotlin.coroutines.cancellation.CancellationException

// Preguntas listas para jugar y de dónde vinieron.
data class ResultadoPreguntas(
    val preguntas: List<Pregunta>,
    val desdeServidor: Boolean
)

// Única puerta de entrada al microservicio del quiz. Si el servidor no responde, usa preguntas locales.
class QuizRepositorio(
    private val api: QuizApiService = ClienteMicroservicio.servicio,
    private val mezclar: (List<Pregunta>) -> List<Pregunta> = { it.shuffled() }
) {

    suspend fun obtenerPreguntas(cantidad: Int = CANTIDAD_POR_PARTIDA): ResultadoPreguntas =
        try {
            val remotas = api.obtenerPreguntas(cantidad)
                .mapNotNull { it.aDominio() }
                .filter(MotorQuiz::esValida)
            if (remotas.isEmpty()) locales(cantidad) else ResultadoPreguntas(remotas, desdeServidor = true)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            locales(cantidad)
        }

    // true si el servidor guardó el puntaje.
    suspend fun guardarPuntaje(nombre: String, aciertos: Int, total: Int): Boolean =
        try {
            api.registrarPuntaje(SolicitudPuntajeDto(nombre.trim(), aciertos, total))
            true
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            false
        }

    // Mejores puntajes; null si no se pudo consultar el servidor.
    suspend fun ranking(limite: Int = LIMITE_RANKING): List<Puntaje>? =
        try {
            api.ranking(limite).mapNotNull { it.aDominio() }
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            null
        }

    private fun locales(cantidad: Int) = ResultadoPreguntas(
        preguntas = mezclar(PreguntasLocales.lista).take(cantidad.coerceAtLeast(1)),
        desdeServidor = false
    )

    companion object {
        const val CANTIDAD_POR_PARTIDA = 5
        const val LIMITE_RANKING = 5
    }
}
