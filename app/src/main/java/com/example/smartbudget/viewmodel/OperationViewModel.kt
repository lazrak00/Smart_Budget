package com.example.smartbudget.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.smartbudget.Operation
import com.example.smartbudget.cleMois
import com.example.smartbudget.data.AppDatabase
import com.example.smartbudget.data.Budget
import com.example.smartbudget.data.BudgetRepository
import com.example.smartbudget.data.Compte
import com.example.smartbudget.data.CompteRepository
import com.example.smartbudget.data.Depense
import com.example.smartbudget.data.DepenseRepository
import com.example.smartbudget.data.Revenu
import com.example.smartbudget.data.RevenuRepository
import com.example.smartbudget.envoyerNotificationBudget
import com.example.smartbudget.formatDate
import com.example.smartbudget.formatMontant
import com.example.smartbudget.lireDate
import com.example.smartbudget.lireMontant
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

class OperationViewModel(application: Application) : AndroidViewModel(application) {

    private val db = AppDatabase.getInstance(application)
    private val compteRepository = CompteRepository(db.compteDao())
    private val revenuRepository = RevenuRepository(db.revenuDao())
    private val depenseRepository = DepenseRepository(db.depenseDao())
    private val budgetRepository = BudgetRepository(db.budgetDao())

    val comptes: StateFlow<List<Compte>> = compteRepository.comptes
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())
    val revenus: StateFlow<List<Revenu>> = revenuRepository.revenus
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())
    val depenses: StateFlow<List<Depense>> = depenseRepository.depenses
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())
    val budgets: StateFlow<List<Budget>> = budgetRepository.budgets
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    private val _message = MutableStateFlow("")
    val message = _message.asStateFlow()

    private val _estErreur = MutableStateFlow(false)
    val estErreur = _estErreur.asStateFlow()

    fun enregistrerRevenu(
        id: Int,
        compteId: Int?,
        categorie: String,
        montantTexte: String,
        dateTexte: String,
        description: String
    ): Boolean {
        val montant = lireMontant(montantTexte)
        val date = lireDate(dateTexte)
        if (montant == null || montant <= 0 || compteId == null || categorie.isBlank() || date == null) {
            afficherMessage("Vérifiez le montant, la date, le compte et la catégorie.", true)
            return false
        }

        val revenu = Revenu(id, compteId, categorie.trim(), montant, date, description)
        viewModelScope.launch {
            try {
                if (id == 0) {
                    revenuRepository.inserer(revenu)
                    afficherMessage("Opération enregistrée.", false)
                } else {
                    revenuRepository.modifier(revenu)
                    afficherMessage("Opération modifiée.", false)
                }
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                afficherMessage("Échec de l'enregistrement.", true)
            }
        }
        return true
    }

    fun enregistrerDepense(
        id: Int,
        compteId: Int?,
        categorie: String,
        montantTexte: String,
        dateTexte: String,
        description: String,
        photoRecu: String?,
        depenses: List<Depense>,
        budgets: List<Budget>
    ): Boolean {
        val montant = lireMontant(montantTexte)
        val date = lireDate(dateTexte)
        if (montant == null || montant <= 0 || compteId == null || categorie.isBlank() || date == null) {
            afficherMessage("Vérifiez le montant, la date, le compte et la catégorie.", true)
            return false
        }

        val depense = Depense(id, compteId, categorie.trim(), montant, date, description, photoRecu)
        val alertes = budgetsDepasses(depense, depenses, budgets)

        viewModelScope.launch {
            try {
                if (id == 0) {
                    depenseRepository.inserer(depense)
                } else {
                    depenseRepository.modifier(depense)
                }

                if (alertes.isEmpty()) {
                    afficherMessage(if (id == 0) "Opération enregistrée." else "Opération modifiée.", false)
                } else {
                    afficherMessage(alertes[0], true)
                    envoyerNotificationBudget(getApplication<Application>(), alertes.joinToString("\n"))
                }
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                afficherMessage("Échec de l'enregistrement.", true)
            }
        }
        return true
    }

    fun supprimer(element: Operation) {
        viewModelScope.launch {
            try {
                if (element.type == "REVENU") {
                    revenuRepository.supprimer(Revenu(element.id, element.compteId, element.categorie, element.montant, element.date, element.description))
                } else {
                    depenseRepository.supprimer(Depense(element.id, element.compteId, element.categorie, element.montant, element.date, element.description, element.photoRecu))
                }
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                afficherMessage("Échec de la suppression.", true)
            }
        }
    }

    fun afficherMessage(texte: String, erreur: Boolean) {
        _message.value = texte
        _estErreur.value = erreur
    }

    fun effacerMessage() {
        _message.value = ""
    }

    fun budgetsDepasses(nouvelleDepense: Depense, depenses: List<Depense>, budgets: List<Budget>): List<String> {
        val mois = cleMois(nouvelleDepense.date)
        val depensesMois = depenses.filter { cleMois(it.date) == mois && it.id != nouvelleDepense.id } + nouvelleDepense
        val messages = mutableListOf<String>()

        for (budget in budgets) {
            if (budget.mois != mois) continue

            val depense = if (budget.categorie == null) {
                depensesMois.sumOf { it.montant }
            } else {
                depensesMois.filter { it.categorie == budget.categorie }.sumOf { it.montant }
            }

            if (depense > budget.limite) {
                val nom = budget.categorie ?: "mensuel"
                messages.add("Budget " + nom + " dépassé : " + formatMontant(depense) + " / " + formatMontant(budget.limite))
            }
        }
        return messages
    }

    fun filtrer(
        operations: List<Operation>,
        recherche: String,
        compteId: Int?,
        categorie: String?,
        dateDebut: Long,
        dateFin: Long,
        tri: String
    ): List<Operation> {
        var resultat = operations.filter { it.date in dateDebut..dateFin }

        if (recherche.isNotBlank()) {
            resultat = resultat.filter { it.description.contains(recherche, ignoreCase = true) }
        }
        if (compteId != null) {
            resultat = resultat.filter { it.compteId == compteId }
        }
        if (categorie != null) {
            resultat = resultat.filter { it.categorie == categorie }
        }

        if (tri == "MONTANT") {
            resultat = resultat.sortedByDescending { it.montant }
        } else {
            resultat = resultat.sortedByDescending { it.date }
        }
        return resultat
    }

    fun lignesCsv(resultats: List<Operation>, comptes: List<Compte>): List<String> {
        val lignes = mutableListOf<String>()
        lignes.add("type,date,categorie,compte,description,montant")
        for (ligne in resultats) {
            val compte = comptes.find { it.id == ligne.compteId }
            val nomCompte = compte?.nom ?: ""
            val description = ligne.description.replace(",", " ")
            lignes.add(ligne.type + "," + formatDate(ligne.date) + "," + ligne.categorie + "," + nomCompte + "," + description + "," + ligne.montant)
        }
        return lignes
    }
}
