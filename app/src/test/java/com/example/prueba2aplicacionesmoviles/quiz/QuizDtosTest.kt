package com.example.prueba2aplicacionesmoviles.quiz

import com.example.prueba2aplicacionesmoviles.data.network.quiz.PreguntaDto
import com.example.prueba2aplicacionesmoviles.data.network.quiz.PuntajeDto
import com.example.prueba2aplicacionesmoviles.dominio.quiz.Pregunta
import com.example.prueba2aplicacionesmoviles.dominio.quiz.Puntaje
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class QuizDtosTest {

    @Test
    fun preguntaDto_aDominio_conviertePreguntaCompletaYRechazaIncompleta() {
        val dto = PreguntaDto(7, "¿Hola?", listOf("Sí", "No"), 0, null)

        assertEquals(Pregunta(7, "¿Hola?", listOf("Sí", "No"), 0, ""), dto.aDominio())
        assertNull(dto.copy(id = null).aDominio())
        assertNull(dto.copy(enunciado = null).aDominio())
        assertNull(dto.copy(opciones = null).aDominio())
        assertNull(dto.copy(indiceCorrecto = null).aDominio())
    }

    @Test
    fun puntajeDto_aDominio_convierteYRechazaIncompleto() {
        val dto = PuntajeDto(1, "Luis", 4, 5, "2026-11-30T12:00:00Z")

        assertEquals(Puntaje("Luis", 4, 5), dto.aDominio())
        assertNull(dto.copy(nombre = null).aDominio())
        assertNull(dto.copy(aciertos = null).aDominio())
        assertNull(dto.copy(total = null).aDominio())
    }
}
