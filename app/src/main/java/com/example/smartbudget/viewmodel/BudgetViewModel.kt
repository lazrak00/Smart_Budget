package com.example.smartbudget.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.smartbudget.cleMois
import com.example.smartbudget.data.AppDatabase
import com.example.smartbudget.data.Budget
import com.example.smartbudget.data.Depense
import com.example.smartbudget.moisActuel
import kotlinx.coroutines.launch

class BudgetViewModel(application: Application) : AndroidViewModel(application) {

    private val db = AppDatabase.getInstance(application)
    private val budgetDao = db.budgetDao()

    val budgets = budgetDao.obtenirTous()
    val depenses = db.depenseDao().obtenirTous()

    fun enregistrerBudget(categorie: String?, nouvelleLimite: Double, budgets: List<Budget>) {
        val mois = moisActuel()
        val ancien = budgets.find { it.mois == mois && it.categorie == categorie }
        viewModelScope.launch {
            if (ancien == null) {
                budgetDao.inserer(Budget(mois = mois, categorie = categorie, limite = nouvelleLimite))
            } else {
                budgetDao.modifier(ancien.copy(limite = nouvelleLimite))
            }
        }
    }

    fun depense(depenses: List<Depense>, categorie: String?): Double {
        val mois = moisActuel()
        val depensesMois = depenses.filter { cleMois(it.date) == mois }
        if (categorie == null) {
            return depensesMois.sumOf { it.montant }
        }
        return depensesMois.filter { it.categorie == categorie }.sumOf { it.montant }
    }

    fun depenseDuMois(depenses: List<Depense>, mois: String): Double {
        return depenses.filter { cleMois(it.date) == mois }.sumOf { it.montant }
    }
}
