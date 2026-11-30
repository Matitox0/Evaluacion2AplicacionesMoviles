package com.example.prueba2aplicacionesmoviles.dominio.quiz

// Preguntas de respaldo para jugar aunque el microservicio no esté disponible.
object PreguntasLocales {

    val lista: List<Pregunta> = listOf(
        Pregunta(101, "¿Qué formato es el más recomendado para compartir un documento que no debe modificarse?",
            listOf("DOCX", "PDF", "TXT", "XLSX"), 1,
            "El PDF conserva el diseño y es difícil de editar sin herramientas especiales."),
        Pregunta(102, "¿Cuál de estas contraseñas es más segura?",
            listOf("123456", "juan1990", "Gato-Verde-Mar-27", "password"), 2,
            "Las frases largas con mayúsculas, números y símbolos son mucho más difíciles de adivinar."),
        Pregunta(103, "Al fotografiar un documento, ¿qué ayuda más a que se lea bien?",
            listOf("Usar flash directo", "Buena luz y el documento plano", "Tomarla de lado", "Hacer zoom digital"), 1,
            "Con luz pareja y el papel plano se evitan sombras y reflejos."),
        Pregunta(104, "¿Qué es el phishing?",
            listOf("Un tipo de antivirus", "Un engaño para robar datos haciéndose pasar por alguien confiable",
                "Una copia de seguridad", "Un formato de imagen"), 1,
            "El phishing usa correos o mensajes falsos para que entregues tus datos."),
        Pregunta(105, "¿Cada cuánto conviene respaldar los documentos importantes?",
            listOf("Nunca", "Solo cuando se pierden", "De forma periódica", "Una vez en la vida"), 2,
            "Respaldar seguido evita perder información si el teléfono se daña o se pierde."),
        Pregunta(106, "Si recibes un enlace sospechoso que pide tu RUT y clave, lo mejor es:",
            listOf("Abrirlo para ver qué es", "Reenviarlo a tus contactos", "No abrirlo y eliminarlo",
                "Responder con tus datos"), 2,
            "Las instituciones serias no piden claves por enlaces de mensajería."),
        Pregunta(107, "¿Qué es la autenticación en dos pasos?",
            listOf("Escribir la clave dos veces", "Usar un segundo factor además de la contraseña",
                "Tener dos cuentas", "Cambiar la clave cada dos días"), 1,
            "Un segundo factor (código SMS, app) protege la cuenta aunque roben la clave."),
        Pregunta(108, "¿Cuál es una buena práctica al nombrar documentos digitales?",
            listOf("Usar nombres como 'doc1'", "Incluir qué es y la fecha", "Dejar el nombre de la cámara",
                "Usar solo símbolos"), 1,
            "Un nombre descriptivo con fecha facilita encontrar el documento después.")
    )
}
