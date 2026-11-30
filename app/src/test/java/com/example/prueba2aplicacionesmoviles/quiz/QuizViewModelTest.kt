package com.example.prueba2aplicacionesmoviles.quiz

import com.example.prueba2aplicacionesmoviles.data.repositorio.QuizRepositorio
import com.example.prueba2aplicacionesmoviles.ui.quiz.QuizViewModel
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.setMain
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test

// Una prueba por cada acción pública del QuizViewModel.
@OptIn(ExperimentalCoroutinesApi::class)
class QuizViewModelTest {

    @Before
    fun preparar() {
        // viewModelScope usa Dispatchers.Main: en los tests lo reemplazamos por uno que corre al instante.
        Dispatchers.setMain(UnconfinedTestDispatcher())
    }

    @After
    fun limpiar() {
        Dispatchers.resetMain()
    }

    private fun viewModel(api: FakeQuizApi = FakeQuizApi(), nombre: String? = "Matias Meza") =
        QuizViewModel(QuizRepositorio(api, mezclar = { it }), obtenerNombre = { nombre })

    // Responde todas las preguntas con la opción correcta.
    private fun QuizViewModel.jugarTodoCorrecto() {
        while (!estado.value.quiz.terminado) {
            responder(estado.value.quiz.preguntaActual!!.indiceCorrecto)
            siguiente()
        }
    }

    @Test
    fun cargar_alIniciarTraePreguntasDelServidor() {
        val vm = viewModel()

        val estado = vm.estado.value
        assertFalse(estado.cargando)
        assertTrue(estado.desdeServidor)
        assertEquals(2, estado.quiz.total)
    }

    @Test
    fun cargar_reiniciaLaPartida() {
        val vm = viewModel()
        vm.responder(0)

        vm.cargar()

        assertNull(vm.estado.value.quiz.respuestaElegida)
        assertEquals(0, vm.estado.value.quiz.aciertos)
    }

    @Test
    fun responder_registraLaOpcion() {
        val vm = viewModel()

        vm.responder(0)

        assertEquals(0, vm.estado.value.quiz.respuestaElegida)
        assertEquals(1, vm.estado.value.quiz.aciertos)
    }

    @Test
    fun siguiente_alTerminarGuardaPuntajeYTraeRanking() {
        val api = FakeQuizApi()
        val vm = viewModel(api)

        vm.jugarTodoCorrecto()

        val estado = vm.estado.value
        assertTrue(estado.quiz.terminado)
        assertEquals(100, estado.porcentaje)
        assertTrue(estado.mensajeFinal.startsWith("¡Excelente!"))
        assertEquals(true, estado.puntajeGuardado)
        assertFalse(estado.guardando)
        assertEquals(1, estado.ranking.size)
        assertEquals("Matias Meza", api.puntajesRecibidos.single().nombre)
        assertEquals(2, api.puntajesRecibidos.single().aciertos)
    }

    @Test
    fun siguiente_sinNombreGuardaComoAnonimo() {
        val api = FakeQuizApi()
        val vm = viewModel(api, nombre = null)

        vm.jugarTodoCorrecto()

        assertEquals("Anónimo", api.puntajesRecibidos.single().nombre)
    }

    @Test
    fun siguiente_sinConexionJuegaConLocalesYAvisaQueNoGuardo() {
        val vm = viewModel(FakeQuizApi(sinConexion = true))
        assertFalse(vm.estado.value.desdeServidor)

        vm.jugarTodoCorrecto()

        assertEquals(false, vm.estado.value.puntajeGuardado)
        assertTrue(vm.estado.value.ranking.isEmpty())
    }
}
