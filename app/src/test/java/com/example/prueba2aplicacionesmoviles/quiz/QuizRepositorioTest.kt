package com.example.prueba2aplicacionesmoviles.quiz

import com.example.prueba2aplicacionesmoviles.data.network.quiz.PreguntaDto
import com.example.prueba2aplicacionesmoviles.data.repositorio.QuizRepositorio
import com.example.prueba2aplicacionesmoviles.dominio.quiz.PreguntasLocales
import com.example.prueba2aplicacionesmoviles.dominio.quiz.Puntaje
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

// Una prueba por método de QuizRepositorio, con el caso feliz y el caso sin conexión.
class QuizRepositorioTest {

    // Sin mezclar, para que las preguntas locales salgan siempre en el mismo orden.
    private fun repo(api: FakeQuizApi) = QuizRepositorio(api, mezclar = { it })

    @Test
    fun obtenerPreguntas_usaLasDelServidor() = runTest {
        val api = FakeQuizApi()

        val resultado = repo(api).obtenerPreguntas(cantidad = 2)

        assertTrue(resultado.desdeServidor)
        assertEquals(listOf(1L, 2L), resultado.preguntas.map { it.id })
        assertEquals(2, api.cantidadPedida)
    }

    @Test
    fun obtenerPreguntas_sinConexionUsaPreguntasLocales() = runTest {
        val resultado = repo(FakeQuizApi(sinConexion = true)).obtenerPreguntas(cantidad = 3)

        assertFalse(resultado.desdeServidor)
        assertEquals(PreguntasLocales.lista.take(3), resultado.preguntas)
    }

    @Test
    fun obtenerPreguntas_descartaPreguntasInvalidasDelServidor() = runTest {
        val api = FakeQuizApi(
            preguntas = listOf(
                PreguntaDto(1, "¿Sin opciones?", emptyList(), 0),
                PreguntaDto(2, null, listOf("A", "B"), 0)
            )
        )

        val resultado = repo(api).obtenerPreguntas(cantidad = 5)

        // Ninguna pregunta del servidor sirve: se usan las locales.
        assertFalse(resultado.desdeServidor)
        assertEquals(5, resultado.preguntas.size)
    }

    @Test
    fun guardarPuntaje_enviaDatosLimpiosAlServidor() = runTest {
        val api = FakeQuizApi()

        val ok = repo(api).guardarPuntaje("  Alonso ", 4, 5)

        assertTrue(ok)
        assertEquals("Alonso", api.puntajesRecibidos.single().nombre)
        assertEquals(4, api.puntajesRecibidos.single().aciertos)
    }

    @Test
    fun guardarPuntaje_sinConexionDevuelveFalse() = runTest {
        assertFalse(repo(FakeQuizApi(sinConexion = true)).guardarPuntaje("Ana", 1, 5))
    }

    @Test
    fun ranking_conviertePuntajesYSinConexionDevuelveNull() = runTest {
        assertEquals(listOf(Puntaje("Ana", 2, 2)), repo(FakeQuizApi()).ranking())
        assertNull(repo(FakeQuizApi(sinConexion = true)).ranking())
    }
}
