package com.example.quiz.controlador;

import com.example.quiz.modelo.Pregunta;
import com.example.quiz.modelo.Puntaje;
import com.example.quiz.modelo.SolicitudPuntaje;
import com.example.quiz.servicio.QuizServicio;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

/**
 * API REST que consume la app Android.
 * GET  /api/preguntas?cantidad=5     -> preguntas al azar
 * POST /api/puntajes                 -> guarda el resultado de una partida
 * GET  /api/puntajes/ranking?limite= -> mejores puntajes
 */
@RestController
@RequestMapping("/api")
public class QuizControlador {

	private final QuizServicio servicio;

	public QuizControlador(QuizServicio servicio) {
		this.servicio = servicio;
	}

	@GetMapping("/preguntas")
	public List<Pregunta> preguntas(@RequestParam(defaultValue = "5") int cantidad) {
		return servicio.obtenerPreguntas(cantidad);
	}

	@PostMapping("/puntajes")
	@ResponseStatus(HttpStatus.CREATED)
	public Puntaje registrarPuntaje(@RequestBody SolicitudPuntaje solicitud) {
		return servicio.registrarPuntaje(solicitud);
	}

	@GetMapping("/puntajes/ranking")
	public List<Puntaje> ranking(@RequestParam(defaultValue = "10") int limite) {
		return servicio.ranking(limite);
	}
}
