package com.example.smartbudget.viewmodel

import android.app.Application
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.smartbudget.data.Repository
import kotlinx.coroutines.launch

class ConvertisseurViewModel(application: Application) : AndroidViewModel(application) {

    private val repo = Repository(application)

    var resultat by mutableStateOf<Double?>(null)
    var taux by mutableStateOf(0.0)
    var dateTaux by mutableStateOf("")
    var erreur by mutableStateOf("")
    var chargement by mutableStateOf(false)
    var historique by mutableStateOf(repo.getConversions())

    fun convertir(montantTexte: String, de: String, vers: String) {
        val montant = montantTexte.replace(",", ".").toDoubleOrNull()
        if (montant == null || montant <= 0) {
            erreur = "Entrez un montant valide"
            return
        }
        if (de == vers) {
            erreur = "Choisissez deux devises différentes"
            return
        }

        erreur = ""
        chargement = true
        viewModelScope.launch {
            try {
                val reponse = repo.getTaux(de, vers)
                taux = reponse.rate
                dateTaux = reponse.date
                resultat = montant * reponse.rate
                repo.ajouterConversion(de, vers, montant, montant * reponse.rate, reponse.rate)
                historique = repo.getConversions()
            } catch (e: Exception) {
                erreur = "Impossible de récupérer le taux. Vérifiez votre connexion internet."
            }
            chargement = false
        }
    }

    fun effacerHistorique() {
        repo.effacerConversions()
        historique = repo.getConversions()
    }
}
