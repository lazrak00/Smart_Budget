package com.example.smartbudget.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.smartbudget.cleMois
import com.example.smartbudget.data.AppDatabase
import com.example.smartbudget.data.Depense
import com.example.smartbudget.data.DepenseRepository
import com.example.smartbudget.data.Revenu
import com.example.smartbudget.data.RevenuRepository
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.stateIn

class StatsViewModel(application: Application) : AndroidViewModel(application) {

    private val db = AppDatabase.getInstance(application)
    private val revenuRepository = RevenuRepository(db.revenuDao())
    private val depenseRepository = DepenseRepository(db.depenseDao())

    val revenus: StateFlow<List<Revenu>> = revenuRepository.revenus
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())
    val depenses: StateFlow<List<Depense>> = depenseRepository.depenses
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    fun revenusDuMois(revenus: List<Revenu>, mois: String): Double {
        return revenus.filter { cleMois(it.date) == mois }.sumOf { it.montant }
    }

    fun depensesDuMois(depenses: List<Depense>, mois: String): Double {
        return depenses.filter { cleMois(it.date) == mois }.sumOf { it.montant }
    }

    fun totauxParCategorie(depenses: List<Depense>, mois: String): List<Pair<String, Double>> {
        val totaux = mutableMapOf<String, Double>()
        for (e in depenses) {
            if (cleMois(e.date) == mois) {
                totaux[e.categorie] = (totaux[e.categorie] ?: 0.0) + e.montant
            }
        }
        return totaux.toList().sortedByDescending { it.second }
    }
}
