package com.example.quiz.controlador;

import com.example.quiz.repositorio.PreguntaRepositorio;
import com.example.quiz.repositorio.PuntajeRepositorio;
import com.example.quiz.servicio.QuizServicio;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

// Prueba cada endpoint del controlador y el manejador de errores, sin levantar el servidor.
class QuizControladorTest {

	private MockMvc mvc;

	@BeforeEach
	void preparar() {
		QuizServicio servicio = new QuizServicio(new PreguntaRepositorio(), new PuntajeRepositorio());
		mvc = MockMvcBuilders.standaloneSetup(new QuizControlador(servicio))
				.setControllerAdvice(new ManejadorErrores())
				.build();
	}

	@Test
	void preguntas_devuelveLaCantidadPedida() throws Exception {
		mvc.perform(get("/api/preguntas").param("cantidad", "3"))
				.andExpect(status().isOk())
				.andExpect(jsonPath("$.length()").value(3))
				.andExpect(jsonPath("$[0].enunciado").isString())
				.andExpect(jsonPath("$[0].opciones").isArray())
				.andExpect(jsonPath("$[0].indiceCorrecto").isNumber());
	}

	@Test
	void registrarPuntaje_devuelve201ConElPuntajeGuardado() throws Exception {
		mvc.perform(post("/api/puntajes")
						.contentType(MediaType.APPLICATION_JSON)
						.content("{\"nombre\":\"Alonso\",\"aciertos\":4,\"total\":5}"))
				.andExpect(status().isCreated())
				.andExpect(jsonPath("$.nombre").value("Alonso"))
				.andExpect(jsonPath("$.aciertos").value(4));
	}

	@Test
	void datosInvalidos_devuelve400ConMensaje() throws Exception {
		mvc.perform(post("/api/puntajes")
						.contentType(MediaType.APPLICATION_JSON)
						.content("{\"nombre\":\"Alonso\",\"aciertos\":9,\"total\":5}"))
				.andExpect(status().isBadRequest())
				.andExpect(jsonPath("$.error").value("Los aciertos deben estar entre 0 y el total"));
	}

	@Test
	void ranking_devuelveLosMejoresPuntajes() throws Exception {
		mvc.perform(post("/api/puntajes").contentType(MediaType.APPLICATION_JSON)
				.content("{\"nombre\":\"Ana\",\"aciertos\":2,\"total\":5}"));
		mvc.perform(post("/api/puntajes").contentType(MediaType.APPLICATION_JSON)
				.content("{\"nombre\":\"Luis\",\"aciertos\":5,\"total\":5}"));

		mvc.perform(get("/api/puntajes/ranking").param("limite", "1"))
				.andExpect(status().isOk())
				.andExpect(jsonPath("$.length()").value(1))
				.andExpect(jsonPath("$[0].nombre").value("Luis"));
	}
}
