package com.example.smartbudget.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.smartbudget.data.AppDatabase
import com.example.smartbudget.data.Compte
import com.example.smartbudget.data.CompteAvecOperations
import com.example.smartbudget.data.CompteRepository
import com.example.smartbudget.lireMontant
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

class CompteViewModel(application: Application) : AndroidViewModel(application) {

    private val repository = CompteRepository(AppDatabase.getInstance(application).compteDao())

    val comptes: StateFlow<List<CompteAvecOperations>> = repository.comptesAvecOperations
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    private val _message = MutableStateFlow("")
    val message = _message.asStateFlow()

    private val _estErreur = MutableStateFlow(false)
    val estErreur = _estErreur.asStateFlow()

    private val _erreurSaisie = MutableStateFlow("")
    val erreurSaisie = _erreurSaisie.asStateFlow()

    fun enregistrer(id: Int, nom: String, type: String, soldeTexte: String): Boolean {
        val solde = lireMontant(soldeTexte)
        if (nom.isBlank()) {
            _erreurSaisie.value = "Entrez le nom du compte."
            return false
        }
        if (solde == null) {
            _erreurSaisie.value = "Entrez un solde initial valide."
            return false
        }

        val compte = Compte(id = id, nom = nom.trim(), type = type, soldeInitial = solde)
        viewModelScope.launch {
            try {
                if (id == 0) {
                    repository.inserer(compte)
                } else {
                    repository.modifier(compte)
                }
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                afficherMessage("Échec de l'enregistrement du compte.", true)
            }
        }
        return true
    }

    fun supprimer(ligne: CompteAvecOperations) {
        if (ligne.revenus.isNotEmpty() || ligne.depenses.isNotEmpty()) {
            afficherMessage("Ce compte a encore des opérations.", true)
            return
        }
        viewModelScope.launch {
            try {
                repository.supprimer(ligne.compte)
                afficherMessage("Compte supprimé.", false)
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                afficherMessage("Échec de la suppression.", true)
            }
        }
    }

    fun solde(ligne: CompteAvecOperations): Double {
        val totalRevenus = ligne.revenus.sumOf { it.montant }
        val totalDepenses = ligne.depenses.sumOf { it.montant }
        return ligne.compte.soldeInitial + totalRevenus - totalDepenses
    }

    fun effacerMessage() {
        _message.value = ""
    }

    fun effacerErreurSaisie() {
        _erreurSaisie.value = ""
    }

    private fun afficherMessage(texte: String, erreur: Boolean) {
        _message.value = texte
        _estErreur.value = erreur
    }
}
