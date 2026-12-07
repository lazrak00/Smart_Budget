package com.example.smartbudget.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import com.example.smartbudget.data.Compte
import com.example.smartbudget.data.Depense
import com.example.smartbudget.data.Repository
import com.example.smartbudget.data.Revenu
import com.example.smartbudget.moisDe
import com.example.smartbudget.moisDecale

class StatsViewModel(application: Application) : AndroidViewModel(application) {

    private val repo = Repository(application)

    val comptes = repo.getComptes()
    val revenus = repo.getRevenus()
    val depenses = repo.getDepenses()

    fun totalRevenus(revenus: List<Revenu>, mois: String): Double {
        return revenus.filter { moisDe(it.date) == mois }.sumOf { it.montant }
    }

    fun totalDepenses(depenses: List<Depense>, mois: String): Double {
        return depenses.filter { moisDe(it.date) == mois }.sumOf { it.montant }
    }

    fun soldeGlobal(comptes: List<Compte>, revenus: List<Revenu>, depenses: List<Depense>): Double {
        return comptes.sumOf { it.soldeInitial } + revenus.sumOf { it.montant } - depenses.sumOf { it.montant }
    }

    fun parCategorie(depenses: List<Depense>, mois: String): List<Pair<String, Double>> {
        val totaux = mutableMapOf<String, Double>()
        for (d in depenses) {
            if (moisDe(d.date) == mois) {
                totaux[d.categorie] = (totaux[d.categorie] ?: 0.0) + d.montant
            }
        }
        return totaux.toList().sortedByDescending { it.second }
    }

    fun derniersMois(mois: String, n: Int): List<String> {
        val liste = mutableListOf<String>()
        for (i in n - 1 downTo 0) {
            liste.add(moisDecale(mois, -i))
        }
        return liste
    }
}
