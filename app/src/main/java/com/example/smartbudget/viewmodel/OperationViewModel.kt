package com.example.smartbudget.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.smartbudget.Operation
import com.example.smartbudget.cleMois
import com.example.smartbudget.data.AppDatabase
import com.example.smartbudget.data.Budget
import com.example.smartbudget.data.Compte
import com.example.smartbudget.data.Depense
import com.example.smartbudget.data.Revenu
import com.example.smartbudget.formatDate
import com.example.smartbudget.formatMontant
import kotlinx.coroutines.launch

class OperationViewModel(application: Application) : AndroidViewModel(application) {

    private val db = AppDatabase.getInstance(application)
    private val revenuDao = db.revenuDao()
    private val depenseDao = db.depenseDao()

    val comptes = db.compteDao().obtenirTous()
    val revenus = revenuDao.obtenirTous()
    val depenses = depenseDao.obtenirTous()
    val budgets = db.budgetDao().obtenirTous()

    fun enregistrerRevenu(revenu: Revenu) {
        viewModelScope.launch {
            if (revenu.id == 0) {
                revenuDao.inserer(revenu)
            } else {
                revenuDao.modifier(revenu)
            }
        }
    }

    fun enregistrerDepense(depense: Depense) {
        viewModelScope.launch {
            if (depense.id == 0) {
                depenseDao.inserer(depense)
            } else {
                depenseDao.modifier(depense)
            }
        }
    }

    fun supprimer(element: Operation) {
        viewModelScope.launch {
            if (element.type == "REVENU") {
                revenuDao.supprimer(Revenu(element.id, element.compteId, element.categorie, element.montant, element.date, element.description))
            } else {
                depenseDao.supprimer(Depense(element.id, element.compteId, element.categorie, element.montant, element.date, element.description, element.photoRecu))
            }
        }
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
