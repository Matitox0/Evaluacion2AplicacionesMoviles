package com.example.prueba2aplicacionesmoviles.data.network.quiz

import com.example.prueba2aplicacionesmoviles.dominio.quiz.Pregunta
import com.example.prueba2aplicacionesmoviles.dominio.quiz.Puntaje
import com.google.gson.annotations.SerializedName

// JSON que entrega el microservicio Spring Boot. Todo es opcional para no caerse si falta un campo.
data class PreguntaDto(
    @SerializedName("id") val id: Long? = null,
    @SerializedName("enunciado") val enunciado: String? = null,
    @SerializedName("opciones") val opciones: List<String>? = null,
    @SerializedName("indiceCorrecto") val indiceCorrecto: Int? = null,
    @SerializedName("explicacion") val explicacion: String? = null
) {
    // Devuelve null si faltan datos obligatorios.
    fun aDominio(): Pregunta? {
        if (id == null || enunciado == null || opciones == null || indiceCorrecto == null) return null
        return Pregunta(id, enunciado, opciones, indiceCorrecto, explicacion.orEmpty())
    }
}

data class SolicitudPuntajeDto(
    @SerializedName("nombre") val nombre: String,
    @SerializedName("aciertos") val aciertos: Int,
    @SerializedName("total") val total: Int
)

data class PuntajeDto(
    @SerializedName("id") val id: Long? = null,
    @SerializedName("nombre") val nombre: String? = null,
    @SerializedName("aciertos") val aciertos: Int? = null,
    @SerializedName("total") val total: Int? = null,
    @SerializedName("fecha") val fecha: String? = null
) {
    fun aDominio(): Puntaje? {
        if (nombre == null || aciertos == null || total == null) return null
        return Puntaje(nombre, aciertos, total)
    }
}
