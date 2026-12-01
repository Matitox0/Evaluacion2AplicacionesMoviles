package com.example.prueba2aplicacionesmoviles.quiz

import com.example.prueba2aplicacionesmoviles.data.network.quiz.PreguntaDto
import com.example.prueba2aplicacionesmoviles.data.network.quiz.PuntajeDto
import com.example.prueba2aplicacionesmoviles.data.network.quiz.QuizApiService
import com.example.prueba2aplicacionesmoviles.data.network.quiz.SolicitudPuntajeDto
import java.io.IOException

// Microservicio falso para las pruebas: responde lo que se le indique o simula que está apagado.
class FakeQuizApi(
    var preguntas: List<PreguntaDto> = listOf(
        PreguntaDto(1, "¿Pregunta uno?", listOf("A", "B", "C"), 0, "Porque sí"),
        PreguntaDto(2, "¿Pregunta dos?", listOf("A", "B"), 1, "")
    ),
    var ranking: List<PuntajeDto> = listOf(PuntajeDto(1, "Ana", 2, 2, "2026-11-30T12:00:00Z")),
    var sinConexion: Boolean = false
) : QuizApiService {

    val puntajesRecibidos = mutableListOf<SolicitudPuntajeDto>()
    var cantidadPedida: Int? = null

    override suspend fun obtenerPreguntas(cantidad: Int): List<PreguntaDto> {
        cantidadPedida = cantidad
        if (sinConexion) throw IOException("Servidor apagado")
        return preguntas
    }

    override suspend fun registrarPuntaje(solicitud: SolicitudPuntajeDto): PuntajeDto {
        if (sinConexion) throw IOException("Servidor apagado")
        puntajesRecibidos += solicitud
        return PuntajeDto(puntajesRecibidos.size.toLong(), solicitud.nombre, solicitud.aciertos, solicitud.total)
    }

    override suspend fun ranking(limite: Int): List<PuntajeDto> {
        if (sinConexion) throw IOException("Servidor apagado")
        return ranking.take(limite)
    }
}
