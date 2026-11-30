package com.example.quiz.modelo;

// Lo que envía la app al terminar una partida.
public record SolicitudPuntaje(
		String nombre,
		int aciertos,
		int total
) {
}
