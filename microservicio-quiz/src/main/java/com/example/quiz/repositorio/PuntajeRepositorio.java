package com.example.quiz.repositorio;

import com.example.quiz.modelo.Puntaje;
import org.springframework.stereotype.Repository;

import java.time.Instant;
import java.util.List;
import java.util.concurrent.CopyOnWriteArrayList;
import java.util.concurrent.atomic.AtomicLong;

// Puntajes en memoria (se reinician al apagar el servidor). Seguro para varias peticiones a la vez.
@Repository
public class PuntajeRepositorio {

	private final List<Puntaje> puntajes = new CopyOnWriteArrayList<>();
	private final AtomicLong secuencia = new AtomicLong();

	public Puntaje guardar(String nombre, int aciertos, int total) {
		Puntaje nuevo = new Puntaje(secuencia.incrementAndGet(), nombre, aciertos, total, Instant.now());
		puntajes.add(nuevo);
		return nuevo;
	}

	public List<Puntaje> todos() {
		return List.copyOf(puntajes);
	}
}
