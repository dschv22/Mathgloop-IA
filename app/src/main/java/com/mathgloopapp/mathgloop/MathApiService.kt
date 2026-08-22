package com.mathgloopapp.mathgloop

import retrofit2.Response
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory
import retrofit2.http.GET
import retrofit2.http.Query

data class MathResponse(
    val status: String? = null,
    val resultado: String? = null,
    val pasos: List<String>? = null,
    val error: String? = null
)

interface MathApiService {
    @GET("api.php")
    suspend fun solve(
        @Query("action") action: String = "solve",
        @Query("texto") query: String
    ): Response<MathResponse>

    companion object {
        // Usa '10.0.2.2' para el servidor local desde el emulador de Android
        // Usa tu IP real (ej. '192.168.1.x') si pruebas en un dispositivo físico
        private const val BASE_URL = "https://proyectoweb.store/Mathgloop/"

        fun create(): MathApiService {
            return Retrofit.Builder()
                .baseUrl(BASE_URL)
                .addConverterFactory(GsonConverterFactory.create())
                .build()
                .create(MathApiService::class.java)
        }
    }
}
