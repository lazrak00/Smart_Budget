package com.example.smartbudget.data

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "revenus")
data class Revenu(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val montant: Double,
    val date: Long,
    val categorie: String,
    val compteId: Int,
    val description: String
)
