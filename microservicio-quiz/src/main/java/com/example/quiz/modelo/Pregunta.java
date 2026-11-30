package com.example.quiz.modelo;

import java.util.List;

/**
 * Una pregunta del quiz.
 * indiceCorrecto es la posición (desde 0) de la opción correcta dentro de "opciones".
 */
public record Pregunta(
		long id,
		String enunciado,
		List<String> opciones,
		int indiceCorrecto,
		String explicacion
) {
}
