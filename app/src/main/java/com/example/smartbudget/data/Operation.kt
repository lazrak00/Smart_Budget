package com.example.smartbudget.data

data class Operation(
    val id: Int,
    val type: String,
    val montant: Double,
    val date: Long,
    val categorie: String,
    val compteId: Int,
    val description: String
)
