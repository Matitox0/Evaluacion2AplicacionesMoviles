package com.example.prueba2aplicacionesmoviles.data.network.quiz

import retrofit2.http.Body
import retrofit2.http.GET
import retrofit2.http.POST
import retrofit2.http.Query

// Endpoints del microservicio Spring Boot (carpeta microservicio-quiz del repositorio).
interface QuizApiService {

    @GET("api/preguntas")
    suspend fun obtenerPreguntas(@Query("cantidad") cantidad: Int): List<PreguntaDto>

    @POST("api/puntajes")
    suspend fun registrarPuntaje(@Body solicitud: SolicitudPuntajeDto): PuntajeDto

    @GET("api/puntajes/ranking")
    suspend fun ranking(@Query("limite") limite: Int): List<PuntajeDto>
}
