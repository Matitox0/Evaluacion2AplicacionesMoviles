package com.example.quiz.repositorio;

import com.example.quiz.modelo.Pregunta;
import com.example.quiz.modelo.Puntaje;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class RepositoriosTest {

	@Test
	void preguntaRepositorio_todas_sonPreguntasBienFormadas() {
		List<Pregunta> todas = new PreguntaRepositorio().todas();

		assertFalse(todas.isEmpty());
		for (Pregunta p : todas) {
			assertFalse(p.enunciado().isBlank(), "Enunciado vacío en la pregunta " + p.id());
			assertTrue(p.opciones().size() >= 2, "Muy pocas opciones en la pregunta " + p.id());
			assertTrue(p.indiceCorrecto() >= 0 && p.indiceCorrecto() < p.opciones().size(),
					"Índice correcto fuera de rango en la pregunta " + p.id());
		}
		assertEquals(todas.size(), todas.stream().map(Pregunta::id).distinct().count(), "Ids repetidos");
	}

	@Test
	void puntajeRepositorio_guardar_asignaIdsCorrelativosYFecha() {
		PuntajeRepositorio repo = new PuntajeRepositorio();

		Puntaje primero = repo.guardar("Ana", 3, 5);
		Puntaje segundo = repo.guardar("Luis", 2, 5);

		assertEquals(1, primero.id());
		assertEquals(2, segundo.id());
		assertNotNull(primero.fecha());
	}

	@Test
	void puntajeRepositorio_todos_devuelveCopiaInmutable() {
		PuntajeRepositorio repo = new PuntajeRepositorio();
		repo.guardar("Ana", 3, 5);

		List<Puntaje> todos = repo.todos();

		assertEquals(1, todos.size());
		assertThrows(UnsupportedOperationException.class, () -> todos.add(todos.getFirst()));
	}
}
