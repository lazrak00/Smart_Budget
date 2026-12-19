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

data class TotalCategorie(val categorie: String, val total: Double)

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

    fun totauxParCategorie(depenses: List<Depense>, mois: String): List<TotalCategorie> {
        val depensesMois = depenses.filter { cleMois(it.date) == mois }
        val categories = depensesMois.map { it.categorie }.distinct()

        val totaux = mutableListOf<TotalCategorie>()
        for (categorie in categories) {
            val total = depensesMois.filter { it.categorie == categorie }.sumOf { it.montant }
            totaux.add(TotalCategorie(categorie, total))
        }
        return totaux.sortedByDescending { it.total }
    }
}
