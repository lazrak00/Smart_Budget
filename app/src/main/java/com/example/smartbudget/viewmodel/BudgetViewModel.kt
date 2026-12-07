package com.example.smartbudget.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.smartbudget.data.Budget
import com.example.smartbudget.data.Depense
import com.example.smartbudget.data.Repository
import com.example.smartbudget.moisDe
import kotlinx.coroutines.launch

class BudgetViewModel(application: Application) : AndroidViewModel(application) {

    private val repo = Repository(application)

    val budgets = repo.getBudgets()
    val depenses = repo.getDepenses()

    fun enregistrer(mois: String, categorie: String, limite: Double, budgets: List<Budget>) {
        val existant = budgets.find { it.mois == mois && it.categorie == categorie }
        val budget = if (existant != null) {
            existant.copy(limite = limite)
        } else {
            Budget(mois = mois, categorie = categorie, limite = limite)
        }
        viewModelScope.launch {
            repo.enregistrerBudget(budget)
        }
    }

    fun supprimer(budget: Budget) {
        viewModelScope.launch {
            repo.supprimerBudget(budget)
        }
    }

    fun depense(depenses: List<Depense>, mois: String, categorie: String): Double {
        val duMois = depenses.filter { moisDe(it.date) == mois }
        if (categorie == "Global") {
            return duMois.sumOf { it.montant }
        }
        return duMois.filter { it.categorie == categorie }.sumOf { it.montant }
    }

    fun budgetsDuMois(budgets: List<Budget>, mois: String): List<Budget> {
        return budgets.filter { it.mois == mois && it.categorie != "Global" }.sortedBy { it.categorie }
    }

    fun budgetGlobal(budgets: List<Budget>, mois: String): Budget? {
        return budgets.find { it.mois == mois && it.categorie == "Global" }
    }
}
