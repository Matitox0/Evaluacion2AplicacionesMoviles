package com.example.prueba2aplicacionesmoviles.data.network.quiz

import com.example.prueba2aplicacionesmoviles.BuildConfig
import okhttp3.OkHttpClient
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory
import java.util.concurrent.TimeUnit

// Cliente Retrofit hacia el microservicio Spring Boot. La URL se define en app/build.gradle.kts.
object ClienteMicroservicio {

    private val okHttpClient: OkHttpClient by lazy {
        OkHttpClient.Builder()
            // Tiempos cortos: si el servidor no está encendido, el quiz pasa rápido a las preguntas locales.
            .connectTimeout(5, TimeUnit.SECONDS)
            .readTimeout(10, TimeUnit.SECONDS)
            .build()
    }

    val servicio: QuizApiService by lazy {
        Retrofit.Builder()
            .baseUrl(BuildConfig.URL_MICROSERVICIO)
            .client(okHttpClient)
            .addConverterFactory(GsonConverterFactory.create())
            .build()
            .create(QuizApiService::class.java)
    }
}
