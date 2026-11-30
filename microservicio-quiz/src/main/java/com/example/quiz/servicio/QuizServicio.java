package com.example.quiz.servicio;

import com.example.quiz.modelo.Pregunta;
import com.example.quiz.modelo.Puntaje;
import com.example.quiz.modelo.SolicitudPuntaje;
import com.example.quiz.repositorio.PreguntaRepositorio;
import com.example.quiz.repositorio.PuntajeRepositorio;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.List;

// Reglas del quiz: cuántas preguntas entregar, qué puntaje es válido y cómo se ordena el ranking.
@Service
public class QuizServicio {

	public static final int NOMBRE_MAX = 50;

	private final PreguntaRepositorio preguntas;
	private final PuntajeRepositorio puntajes;

	public QuizServicio(PreguntaRepositorio preguntas, PuntajeRepositorio puntajes) {
		this.preguntas = preguntas;
		this.puntajes = puntajes;
	}

	// Entrega "cantidad" preguntas al azar. La cantidad se ajusta al rango 1..total del banco.
	public List<Pregunta> obtenerPreguntas(int cantidad) {
		List<Pregunta> mezcladas = new ArrayList<>(preguntas.todas());
		Collections.shuffle(mezcladas);
		int limite = Math.max(1, Math.min(cantidad, mezcladas.size()));
		return mezcladas.subList(0, limite);
	}

	// Valida y guarda el puntaje. Lanza IllegalArgumentException si los datos no tienen sentido.
	public Puntaje registrarPuntaje(SolicitudPuntaje solicitud) {
		if (solicitud == null) {
			throw new IllegalArgumentException("La solicitud es obligatoria");
		}
		String nombre = solicitud.nombre() == null ? "" : solicitud.nombre().trim();
		if (nombre.isEmpty()) {
			throw new IllegalArgumentException("El nombre es obligatorio");
		}
		if (nombre.length() > NOMBRE_MAX) {
			throw new IllegalArgumentException("El nombre no puede superar " + NOMBRE_MAX + " caracteres");
		}
		if (solicitud.total() <= 0) {
			throw new IllegalArgumentException("El total de preguntas debe ser mayor que 0");
		}
		if (solicitud.aciertos() < 0 || solicitud.aciertos() > solicitud.total()) {
			throw new IllegalArgumentException("Los aciertos deben estar entre 0 y el total");
		}
		return puntajes.guardar(nombre, solicitud.aciertos(), solicitud.total());
	}

	// Mejores puntajes: mayor porcentaje primero; si empatan, más aciertos; si siguen empatados, el más antiguo.
	public List<Puntaje> ranking(int limite) {
		int tope = Math.max(1, limite);
		return puntajes.todos().stream()
				.sorted(Comparator.comparingInt(Puntaje::porcentaje).reversed()
						.thenComparing(Comparator.comparingInt(Puntaje::aciertos).reversed())
						.thenComparing(Puntaje::fecha))
				.limit(tope)
				.toList();
	}
}
