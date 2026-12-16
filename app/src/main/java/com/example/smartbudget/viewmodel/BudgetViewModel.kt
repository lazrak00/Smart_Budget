package com.example.smartbudget.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.smartbudget.cleMois
import com.example.smartbudget.data.AppDatabase
import com.example.smartbudget.data.Budget
import com.example.smartbudget.data.BudgetRepository
import com.example.smartbudget.data.Depense
import com.example.smartbudget.data.DepenseRepository
import com.example.smartbudget.lireMontant
import com.example.smartbudget.moisActuel
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

class BudgetViewModel(application: Application) : AndroidViewModel(application) {

    private val db = AppDatabase.getInstance(application)
    private val budgetRepository = BudgetRepository(db.budgetDao())
    private val depenseRepository = DepenseRepository(db.depenseDao())

    val budgets: StateFlow<List<Budget>> = budgetRepository.budgets
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())
    val depenses: StateFlow<List<Depense>> = depenseRepository.depenses
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    private val _message = MutableStateFlow("")
    val message = _message.asStateFlow()

    private val _estErreur = MutableStateFlow(false)
    val estErreur = _estErreur.asStateFlow()

    fun enregistrerBudgetGlobal(limiteTexte: String, budgets: List<Budget>): Boolean {
        val limite = lireMontant(limiteTexte)
        if (limite == null || limite <= 0) {
            afficherMessage("Entrez un budget valide.", true)
            return false
        }
        enregistrer(null, limite, budgets, "Budget global enregistré.")
        return true
    }

    fun enregistrerBudgetCategorie(categorie: String?, limiteTexte: String, budgets: List<Budget>): Boolean {
        val limite = lireMontant(limiteTexte)
        if (categorie.isNullOrBlank() || limite == null || limite <= 0) {
            afficherMessage("Choisissez une catégorie et entrez une limite valide.", true)
            return false
        }
        enregistrer(categorie, limite, budgets, "Budget de la catégorie enregistré.")
        return true
    }

    private fun enregistrer(categorie: String?, limite: Double, budgets: List<Budget>, messageSucces: String) {
        val mois = moisActuel()
        val ancien = budgets.find { it.mois == mois && it.categorie == categorie }
        viewModelScope.launch {
            try {
                if (ancien == null) {
                    budgetRepository.inserer(Budget(mois = mois, categorie = categorie, limite = limite))
                } else {
                    budgetRepository.modifier(ancien.copy(limite = limite))
                }
                afficherMessage(messageSucces, false)
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                afficherMessage("Échec de l'enregistrement du budget.", true)
            }
        }
    }

    fun afficherMessage(texte: String, erreur: Boolean) {
        _message.value = texte
        _estErreur.value = erreur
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
