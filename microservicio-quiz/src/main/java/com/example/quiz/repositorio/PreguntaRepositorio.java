package com.example.quiz.repositorio;

import com.example.quiz.modelo.Pregunta;
import org.springframework.stereotype.Repository;

import java.util.List;

// Banco de preguntas en memoria. Tema: cuidado de documentos y seguridad digital.
@Repository
public class PreguntaRepositorio {

	private final List<Pregunta> preguntas = List.of(
			new Pregunta(1, "¿Qué formato es el más recomendado para compartir un documento que no debe modificarse?",
					List.of("DOCX", "PDF", "TXT", "XLSX"), 1,
					"El PDF conserva el diseño y es difícil de editar sin herramientas especiales."),
			new Pregunta(2, "¿Cuál de estas contraseñas es más segura?",
					List.of("123456", "juan1990", "Gato-Verde-Mar-27", "password"), 2,
					"Las frases largas con mayúsculas, números y símbolos son mucho más difíciles de adivinar."),
			new Pregunta(3, "Al fotografiar un documento, ¿qué ayuda más a que se lea bien?",
					List.of("Usar flash directo", "Buena luz y el documento plano", "Tomarla de lado", "Hacer zoom digital"), 1,
					"Con luz pareja y el papel plano se evitan sombras y reflejos."),
			new Pregunta(4, "¿Qué es el phishing?",
					List.of("Un tipo de antivirus", "Un engaño para robar datos haciéndose pasar por alguien confiable",
							"Una copia de seguridad", "Un formato de imagen"), 1,
					"El phishing usa correos o mensajes falsos para que entregues tus datos."),
			new Pregunta(5, "¿Cada cuánto conviene respaldar los documentos importantes?",
					List.of("Nunca", "Solo cuando se pierden", "De forma periódica", "Una vez en la vida"), 2,
					"Respaldar seguido evita perder información si el teléfono se daña o se pierde."),
			new Pregunta(6, "¿Qué significa que una contraseña se guarde con 'hash'?",
					List.of("Que se guarda en texto plano", "Que se transforma de forma irreversible",
							"Que se envía por correo", "Que se imprime"), 1,
					"Un hash no se puede revertir: ni la app conoce tu contraseña real."),
			new Pregunta(7, "Si recibes un enlace sospechoso que pide tu RUT y clave, lo mejor es:",
					List.of("Abrirlo para ver qué es", "Reenviarlo a tus contactos", "No abrirlo y eliminarlo",
							"Responder con tus datos"), 2,
					"Las instituciones serias no piden claves por enlaces de mensajería."),
			new Pregunta(8, "¿Qué ventaja tiene guardar documentos en la carpeta privada de una app?",
					List.of("Otras apps pueden leerlos libremente", "Solo esa app puede acceder a ellos",
							"Ocupan menos espacio", "Se imprimen solos"), 1,
					"Android aísla la carpeta privada de cada app del resto del sistema."),
			new Pregunta(9, "¿Qué es la autenticación en dos pasos?",
					List.of("Escribir la clave dos veces", "Usar un segundo factor además de la contraseña",
							"Tener dos cuentas", "Cambiar la clave cada dos días"), 1,
					"Un segundo factor (código SMS, app) protege la cuenta aunque roben la clave."),
			new Pregunta(10, "¿Cuál es una buena práctica al nombrar documentos digitales?",
					List.of("Usar nombres como 'doc1'", "Incluir qué es y la fecha", "Dejar el nombre de la cámara",
							"Usar solo símbolos"), 1,
					"Un nombre descriptivo con fecha facilita encontrar el documento después."),
			new Pregunta(11, "¿Por qué conviene no usar la misma contraseña en todos los sitios?",
					List.of("Porque se gasta", "Si se filtra una, no comprometen todas tus cuentas",
							"Porque es ilegal", "No importa usar la misma"), 1,
					"Reutilizar claves permite que una filtración abra todas tus cuentas."),
			new Pregunta(12, "¿Qué indica el candado en la barra de direcciones del navegador?",
					List.of("Que el sitio es gratis", "Que la conexión está cifrada (HTTPS)",
							"Que el sitio no tiene publicidad", "Que el sitio es del gobierno"), 1,
					"El candado indica HTTPS: los datos viajan cifrados, aunque el sitio igual puede ser falso.")
	);

	public List<Pregunta> todas() {
		return preguntas;
	}
}
