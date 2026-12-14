package com.example.smartbudget.viewmodel

import android.app.Application
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.smartbudget.data.AppDatabase
import com.example.smartbudget.data.Compte
import com.example.smartbudget.data.CompteAvecOperations
import kotlinx.coroutines.launch

class CompteViewModel(application: Application) : AndroidViewModel(application) {

    private val compteDao = AppDatabase.getInstance(application).compteDao()

    val comptes = compteDao.obtenirComptesAvecOperations()

    var message by mutableStateOf("")
    var estErreur by mutableStateOf(false)

    fun enregistrer(id: Int, nom: String, type: String, soldeInitial: Double) {
        val compte = Compte(id = id, nom = nom, type = type, soldeInitial = soldeInitial)
        viewModelScope.launch {
            if (id == 0) {
                compteDao.inserer(compte)
            } else {
                compteDao.modifier(compte)
            }
        }
    }

    fun supprimer(ligne: CompteAvecOperations) {
        if (ligne.revenus.isNotEmpty() || ligne.depenses.isNotEmpty()) {
            message = "Ce compte a encore des opérations."
            estErreur = true
        } else {
            viewModelScope.launch {
                compteDao.supprimer(ligne.compte)
            }
            message = "Compte supprimé."
            estErreur = false
        }
    }

    fun solde(ligne: CompteAvecOperations): Double {
        val totalRevenus = ligne.revenus.sumOf { it.montant }
        val totalDepenses = ligne.depenses.sumOf { it.montant }
        return ligne.compte.soldeInitial + totalRevenus - totalDepenses
    }
}
