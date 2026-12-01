package com.example.quiz.modelo;

import java.time.Instant;

// Resultado de una partida guardado en el servidor.
public record Puntaje(
		long id,
		String nombre,
		int aciertos,
		int total,
		Instant fecha
) {

	// Porcentaje de aciertos (0 a 100), usado para ordenar el ranking.
	public int porcentaje() {
		return total == 0 ? 0 : Math.round(aciertos * 100f / total);
	}
}
