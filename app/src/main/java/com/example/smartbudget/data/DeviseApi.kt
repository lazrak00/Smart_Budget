package com.example.smartbudget.data

import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory
import retrofit2.http.GET
import retrofit2.http.Path

data class TauxReponse(
    val date: String,
    val base: String,
    val quote: String,
    val rate: Double
)

interface DeviseApi {
    @GET("v2/rate/{de}/{vers}")
    suspend fun obtenirTaux(@Path("de") de: String, @Path("vers") vers: String): TauxReponse
}

object RetrofitClient {
    val api: DeviseApi = Retrofit.Builder()
        .baseUrl("https://api.frankfurter.dev/")
        .addConverterFactory(GsonConverterFactory.create())
        .build()
        .create(DeviseApi::class.java)
}
