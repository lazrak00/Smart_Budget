package com.example.smartbudget.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.smartbudget.data.Compte
import com.example.smartbudget.data.Depense
import com.example.smartbudget.data.Repository
import com.example.smartbudget.data.Revenu
import kotlinx.coroutines.launch

class CompteViewModel(application: Application) : AndroidViewModel(application) {

    private val repo = Repository(application)

    val comptes = repo.getComptes()
    val revenus = repo.getRevenus()
    val depenses = repo.getDepenses()

    fun enregistrer(compte: Compte) {
        viewModelScope.launch {
            repo.enregistrerCompte(compte)
        }
    }

    fun supprimer(compte: Compte) {
        viewModelScope.launch {
            repo.supprimerCompte(compte)
        }
    }

    fun solde(compte: Compte, revenus: List<Revenu>, depenses: List<Depense>): Double {
        val entrees = revenus.filter { it.compteId == compte.id }.sumOf { it.montant }
        val sorties = depenses.filter { it.compteId == compte.id }.sumOf { it.montant }
        return compte.soldeInitial + entrees - sorties
    }

    fun nombreOperations(compte: Compte, revenus: List<Revenu>, depenses: List<Depense>): Int {
        return revenus.count { it.compteId == compte.id } + depenses.count { it.compteId == compte.id }
    }
}
