package com.example.smartbudget.api

import retrofit2.http.GET
import retrofit2.http.Path

data class TauxReponse(
    val date: String,
    val base: String,
    val quote: String,
    val rate: Double
)

interface TauxApi {

    @GET("v2/rate/{de}/{vers}")
    suspend fun getTaux(@Path("de") de: String, @Path("vers") vers: String): TauxReponse
}
