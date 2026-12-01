package com.example.quiz.servicio;

import com.example.quiz.modelo.Pregunta;
import com.example.quiz.modelo.Puntaje;
import com.example.quiz.modelo.SolicitudPuntaje;
import com.example.quiz.repositorio.PreguntaRepositorio;
import com.example.quiz.repositorio.PuntajeRepositorio;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.HashSet;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

// Una prueba (o grupo de casos) por cada método público de QuizServicio.
class QuizServicioTest {

	private PreguntaRepositorio preguntas;
	private QuizServicio servicio;

	@BeforeEach
	void preparar() {
		preguntas = new PreguntaRepositorio();
		servicio = new QuizServicio(preguntas, new PuntajeRepositorio());
	}

	@Test
	void obtenerPreguntas_entregaLaCantidadPedidaSinRepetir() {
		List<Pregunta> resultado = servicio.obtenerPreguntas(5);

		assertEquals(5, resultado.size());
		assertEquals(5, new HashSet<>(resultado).size());
	}

	@Test
	void obtenerPreguntas_ajustaCantidadesFueraDeRango() {
		int total = preguntas.todas().size();

		assertEquals(1, servicio.obtenerPreguntas(0).size());
		assertEquals(1, servicio.obtenerPreguntas(-3).size());
		assertEquals(total, servicio.obtenerPreguntas(total + 100).size());
	}

	@Test
	void registrarPuntaje_guardaDatosValidosConNombreLimpio() {
		Puntaje guardado = servicio.registrarPuntaje(new SolicitudPuntaje("  Matias  ", 4, 5));

		assertEquals("Matias", guardado.nombre());
		assertEquals(4, guardado.aciertos());
		assertEquals(5, guardado.total());
		assertEquals(1, guardado.id());
	}

	@Test
	void registrarPuntaje_rechazaDatosInvalidos() {
		assertThrows(IllegalArgumentException.class, () -> servicio.registrarPuntaje(null));
		assertThrows(IllegalArgumentException.class, () -> servicio.registrarPuntaje(new SolicitudPuntaje(" ", 1, 5)));
		assertThrows(IllegalArgumentException.class, () -> servicio.registrarPuntaje(new SolicitudPuntaje(null, 1, 5)));
		assertThrows(IllegalArgumentException.class,
				() -> servicio.registrarPuntaje(new SolicitudPuntaje("a".repeat(QuizServicio.NOMBRE_MAX + 1), 1, 5)));
		assertThrows(IllegalArgumentException.class, () -> servicio.registrarPuntaje(new SolicitudPuntaje("Ana", 0, 0)));
		assertThrows(IllegalArgumentException.class, () -> servicio.registrarPuntaje(new SolicitudPuntaje("Ana", 6, 5)));
		assertThrows(IllegalArgumentException.class, () -> servicio.registrarPuntaje(new SolicitudPuntaje("Ana", -1, 5)));
	}

	@Test
	void ranking_ordenaPorPorcentajeLuegoAciertosYRespetaLimite() {
		servicio.registrarPuntaje(new SolicitudPuntaje("Bajo", 1, 5));    // 20 %
		servicio.registrarPuntaje(new SolicitudPuntaje("Perfecto", 5, 5)); // 100 %
		servicio.registrarPuntaje(new SolicitudPuntaje("Largo", 8, 10));  // 80 %, 8 aciertos
		servicio.registrarPuntaje(new SolicitudPuntaje("Corto", 4, 5));   // 80 %, 4 aciertos

		List<Puntaje> top = servicio.ranking(3);

		assertEquals(List.of("Perfecto", "Largo", "Corto"), top.stream().map(Puntaje::nombre).toList());
		assertEquals(1, servicio.ranking(0).size()); // el límite mínimo es 1
	}
}
