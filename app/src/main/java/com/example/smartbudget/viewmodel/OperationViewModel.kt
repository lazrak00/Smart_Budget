package com.example.smartbudget.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.smartbudget.data.Budget
import com.example.smartbudget.data.Compte
import com.example.smartbudget.data.Depense
import com.example.smartbudget.data.Operation
import com.example.smartbudget.data.Repository
import com.example.smartbudget.data.Revenu
import com.example.smartbudget.formatDate
import com.example.smartbudget.moisActuel
import com.example.smartbudget.moisDe
import com.example.smartbudget.moisDecale
import kotlinx.coroutines.launch

class OperationViewModel(application: Application) : AndroidViewModel(application) {

    private val repo = Repository(application)

    val comptes = repo.getComptes()
    val revenus = repo.getRevenus()
    val depenses = repo.getDepenses()
    val budgets = repo.getBudgets()

    suspend fun getRevenu(id: Int): Revenu? = repo.getRevenu(id)

    suspend fun getDepense(id: Int): Depense? = repo.getDepense(id)

    fun enregistrerRevenu(revenu: Revenu) {
        viewModelScope.launch {
            repo.enregistrerRevenu(revenu)
        }
    }

    fun supprimerRevenu(revenu: Revenu) {
        viewModelScope.launch {
            repo.supprimerRevenu(revenu)
        }
    }

    fun enregistrerDepense(depense: Depense) {
        viewModelScope.launch {
            repo.enregistrerDepense(depense)
        }
    }

    fun supprimerDepense(depense: Depense) {
        viewModelScope.launch {
            repo.supprimerDepense(depense)
        }
    }

    fun verifierBudget(depense: Depense, depenses: List<Depense>, budgets: List<Budget>): String? {
        val mois = moisDe(depense.date)
        val autres = depenses.filter { moisDe(it.date) == mois && it.id != depense.id }
        val totalCategorie = autres.filter { it.categorie == depense.categorie }.sumOf { it.montant } + depense.montant
        val totalMois = autres.sumOf { it.montant } + depense.montant

        val budgetCategorie = budgets.find { it.mois == mois && it.categorie == depense.categorie }
        val budgetGlobal = budgets.find { it.mois == mois && it.categorie == "Global" }

        if (budgetCategorie != null && totalCategorie > budgetCategorie.limite) {
            return "Attention : budget " + depense.categorie + " dépassé !"
        }
        if (budgetGlobal != null && totalMois > budgetGlobal.limite) {
            return "Attention : budget du mois dépassé !"
        }
        return null
    }

    fun toutesOperations(revenus: List<Revenu>, depenses: List<Depense>): List<Operation> {
        val liste = mutableListOf<Operation>()
        for (r in revenus) {
            liste.add(Operation(r.id, "Revenu", r.montant, r.date, r.categorie, r.compteId, r.description))
        }
        for (d in depenses) {
            liste.add(Operation(d.id, "Dépense", d.montant, d.date, d.categorie, d.compteId, d.description))
        }
        return liste.sortedByDescending { it.date }
    }

    fun filtrer(
        operations: List<Operation>,
        recherche: String,
        type: String,
        categorie: String,
        compteId: Int,
        periode: String,
        tri: String
    ): List<Operation> {
        var liste = operations

        if (recherche.isNotBlank()) {
            liste = liste.filter { it.description.contains(recherche, ignoreCase = true) }
        }
        if (type != "Tout") {
            liste = liste.filter { it.type == type }
        }
        if (categorie != "Toutes") {
            liste = liste.filter { it.categorie == categorie }
        }
        if (compteId != 0) {
            liste = liste.filter { it.compteId == compteId }
        }

        val mois = moisActuel()
        if (periode == "Ce mois") {
            liste = liste.filter { moisDe(it.date) == mois }
        } else if (periode == "Mois dernier") {
            liste = liste.filter { moisDe(it.date) == moisDecale(mois, -1) }
        } else if (periode == "3 derniers mois") {
            liste = liste.filter { moisDe(it.date) >= moisDecale(mois, -2) }
        }

        if (tri == "Montant ↓") {
            liste = liste.sortedByDescending { it.montant }
        } else if (tri == "Montant ↑") {
            liste = liste.sortedBy { it.montant }
        } else {
            liste = liste.sortedByDescending { it.date }
        }
        return liste
    }

    fun lignesCsv(operations: List<Operation>, comptes: List<Compte>): List<String> {
        val lignes = mutableListOf<String>()
        lignes.add("type;date;categorie;compte;description;montant")
        for (op in operations) {
            val compte = comptes.find { it.id == op.compteId }
            val nomCompte = if (compte != null) compte.nom else ""
            val description = op.description.replace(";", ",")
            lignes.add(op.type + ";" + formatDate(op.date) + ";" + op.categorie + ";" + nomCompte + ";" + description + ";" + op.montant)
        }
        return lignes
    }
}
