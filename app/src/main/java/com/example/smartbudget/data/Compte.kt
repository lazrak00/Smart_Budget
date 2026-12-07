package com.example.smartbudget.data

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "comptes")
data class Compte(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val nom: String,
    val type: String,
    val soldeInitial: Double
)
