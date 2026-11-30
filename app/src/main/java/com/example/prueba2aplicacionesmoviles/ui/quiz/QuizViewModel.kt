package com.example.prueba2aplicacionesmoviles.ui.quiz

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.prueba2aplicacionesmoviles.data.repositorio.QuizRepositorio
import com.example.prueba2aplicacionesmoviles.dominio.quiz.EstadoQuiz
import com.example.prueba2aplicacionesmoviles.dominio.quiz.MotorQuiz
import com.example.prueba2aplicacionesmoviles.dominio.quiz.Puntaje
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class QuizUiState(
    val cargando: Boolean = true,
    val quiz: EstadoQuiz = EstadoQuiz(),
    val desdeServidor: Boolean = false,
    val guardando: Boolean = false,
    val puntajeGuardado: Boolean? = null, // null: aún no se intenta; true/false: resultado
    val ranking: List<Puntaje> = emptyList()
) {
    val porcentaje: Int get() = MotorQuiz.porcentaje(quiz.aciertos, quiz.total)
    val mensajeFinal: String get() = MotorQuiz.mensajeFinal(porcentaje)
}

/**
 * Controla una partida del quiz.
 * obtenerNombre llega como función para no depender de SharedPreferences y poder probarlo sin emulador.
 */
class QuizViewModel(
    private val repositorio: QuizRepositorio,
    private val obtenerNombre: suspend () -> String?
) : ViewModel() {

    private val _estado = MutableStateFlow(QuizUiState())
    val estado: StateFlow<QuizUiState> = _estado.asStateFlow()

    init {
        cargar()
    }

    // Pide preguntas nuevas y reinicia la partida.
    fun cargar() {
        _estado.value = QuizUiState(cargando = true)
        viewModelScope.launch {
            val resultado = repositorio.obtenerPreguntas()
            _estado.value = QuizUiState(
                cargando = false,
                quiz = MotorQuiz.iniciar(resultado.preguntas),
                desdeServidor = resultado.desdeServidor
            )
        }
    }

    fun responder(opcion: Int) {
        _estado.update { it.copy(quiz = MotorQuiz.responder(it.quiz, opcion)) }
    }

    fun siguiente() {
        val anterior = _estado.value.quiz
        val nuevo = MotorQuiz.siguiente(anterior)
        _estado.update { it.copy(quiz = nuevo) }
        if (nuevo.terminado && !anterior.terminado) enviarResultado(nuevo)
    }

    // Al terminar, guarda el puntaje en el microservicio y trae el ranking actualizado.
    private fun enviarResultado(quiz: EstadoQuiz) {
        _estado.update { it.copy(guardando = true) }
        viewModelScope.launch {
            val nombre = obtenerNombre()?.takeIf { it.isNotBlank() } ?: NOMBRE_ANONIMO
            val guardado = repositorio.guardarPuntaje(nombre, quiz.aciertos, quiz.total)
            val ranking = if (guardado) repositorio.ranking().orEmpty() else emptyList()
            _estado.update { it.copy(guardando = false, puntajeGuardado = guardado, ranking = ranking) }
        }
    }

    private companion object {
        const val NOMBRE_ANONIMO = "Anónimo"
    }
}
