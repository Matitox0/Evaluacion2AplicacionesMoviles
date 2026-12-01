package com.example.prueba2aplicacionesmoviles.quiz

import com.example.prueba2aplicacionesmoviles.dominio.quiz.EstadoQuiz
import com.example.prueba2aplicacionesmoviles.dominio.quiz.MotorQuiz
import com.example.prueba2aplicacionesmoviles.dominio.quiz.Pregunta
import com.example.prueba2aplicacionesmoviles.dominio.quiz.PreguntasLocales
import com.example.prueba2aplicacionesmoviles.dominio.quiz.Puntaje
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

// Una prueba por cada método de MotorQuiz y por cada propiedad calculada del estado.
class MotorQuizTest {

    private val p1 = Pregunta(1, "¿Uno?", listOf("A", "B", "C"), indiceCorrecto = 0)
    private val p2 = Pregunta(2, "¿Dos?", listOf("A", "B"), indiceCorrecto = 1)
    private val partida = MotorQuiz.iniciar(listOf(p1, p2))

    @Test
    fun iniciar_descartaPreguntasMalFormadas() {
        val mala = Pregunta(3, "¿Mala?", listOf("A", "B"), indiceCorrecto = 5)
        val estado = MotorQuiz.iniciar(listOf(p1, mala, p2))

        assertEquals(listOf(p1, p2), estado.preguntas)
        assertEquals(0, estado.indiceActual)
        assertEquals(0, estado.aciertos)
        assertNull(estado.respuestaElegida)
    }

    @Test
    fun esValida_revisaEnunciadoOpcionesEIndice() {
        assertTrue(MotorQuiz.esValida(p1))
        assertFalse(MotorQuiz.esValida(p1.copy(enunciado = "  ")))
        assertFalse(MotorQuiz.esValida(p1.copy(opciones = listOf("Solo una"))))
        assertFalse(MotorQuiz.esValida(p1.copy(indiceCorrecto = -1)))
        assertFalse(MotorQuiz.esValida(p1.copy(indiceCorrecto = 3)))
    }

    @Test
    fun responder_correctaSumaAcierto() {
        val estado = MotorQuiz.responder(partida, 0)

        assertEquals(0, estado.respuestaElegida)
        assertEquals(1, estado.aciertos)
        assertTrue(estado.acerto)
    }

    @Test
    fun responder_incorrectaNoSumaYNoSePuedeCambiar() {
        val incorrecta = MotorQuiz.responder(partida, 2)
        val intentoCambiar = MotorQuiz.responder(incorrecta, 0)

        assertEquals(0, incorrecta.aciertos)
        assertFalse(incorrecta.acerto)
        assertEquals(incorrecta, intentoCambiar)
    }

    @Test
    fun responder_ignoraOpcionFueraDeRango() {
        assertEquals(partida, MotorQuiz.responder(partida, 7))
        assertEquals(partida, MotorQuiz.responder(partida, -1))
    }

    @Test
    fun siguiente_soloAvanzaSiSeRespondio() {
        assertEquals(partida, MotorQuiz.siguiente(partida))

        val avanzado = MotorQuiz.siguiente(MotorQuiz.responder(partida, 0))
        assertEquals(1, avanzado.indiceActual)
        assertNull(avanzado.respuestaElegida)
        assertEquals(p2, avanzado.preguntaActual)
    }

    @Test
    fun partidaCompleta_terminaConElPuntajeCorrecto() {
        var estado = partida
        estado = MotorQuiz.siguiente(MotorQuiz.responder(estado, 0)) // correcta
        assertTrue(estado.esUltima)
        estado = MotorQuiz.siguiente(MotorQuiz.responder(estado, 0)) // incorrecta

        assertTrue(estado.terminado)
        assertNull(estado.preguntaActual)
        assertEquals(1, estado.aciertos)
        assertEquals(2, estado.total)
        assertEquals(estado, MotorQuiz.siguiente(estado)) // no avanza más allá del final
    }

    @Test
    fun estadoVacio_noEstaTerminado() {
        assertFalse(EstadoQuiz().terminado)
        assertEquals(0, EstadoQuiz().total)
    }

    @Test
    fun porcentaje_redondeaYManejaTotalCero() {
        assertEquals(80, MotorQuiz.porcentaje(4, 5))
        assertEquals(67, MotorQuiz.porcentaje(2, 3))
        assertEquals(0, MotorQuiz.porcentaje(3, 0))
        assertEquals(100, MotorQuiz.porcentaje(5, 5))
    }

    @Test
    fun mensajeFinal_segunRangoDePorcentaje() {
        assertTrue(MotorQuiz.mensajeFinal(100).startsWith("¡Excelente!"))
        assertTrue(MotorQuiz.mensajeFinal(80).startsWith("¡Excelente!"))
        assertTrue(MotorQuiz.mensajeFinal(50).startsWith("¡Bien!"))
        assertTrue(MotorQuiz.mensajeFinal(49).startsWith("Sigue practicando"))
    }

    @Test
    fun puntaje_porcentaje() {
        assertEquals(60, Puntaje("Ana", 3, 5).porcentaje)
    }

    @Test
    fun preguntasLocales_sonTodasValidas() {
        assertTrue(PreguntasLocales.lista.size >= 5)
        assertTrue(PreguntasLocales.lista.all(MotorQuiz::esValida))
    }
}
