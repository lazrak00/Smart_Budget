package com.example.smartbudget.data

data class Conversion(
    val id: Int,
    val de: String,
    val vers: String,
    val montant: Double,
    val resultat: Double,
    val taux: Double,
    val date: Long
)
