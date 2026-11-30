package com.example.quiz.modelo;

import org.junit.jupiter.api.Test;

import java.time.Instant;

import static org.junit.jupiter.api.Assertions.assertEquals;

class PuntajeTest {

	@Test
	void porcentaje_redondeaYManejaTotalCero() {
		assertEquals(80, new Puntaje(1, "Ana", 4, 5, Instant.now()).porcentaje());
		assertEquals(67, new Puntaje(2, "Ana", 2, 3, Instant.now()).porcentaje());
		assertEquals(0, new Puntaje(3, "Ana", 0, 0, Instant.now()).porcentaje());
	}
}
