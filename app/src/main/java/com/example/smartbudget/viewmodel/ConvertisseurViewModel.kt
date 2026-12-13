package com.example.smartbudget.viewmodel

import android.app.Application
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.smartbudget.data.Conversion
import com.example.smartbudget.data.ConversionDbHelper
import com.example.smartbudget.data.RetrofitClient
import com.example.smartbudget.lireMontant
import kotlinx.coroutines.launch

class ConvertisseurViewModel(application: Application) : AndroidViewModel(application) {

    private val dbHelper = ConversionDbHelper(application)

    var resultat by mutableStateOf<Conversion?>(null)
    var erreur by mutableStateOf("")
    var chargement by mutableStateOf(false)
    var historique by mutableStateOf(dbHelper.obtenirConversions())

    fun convertir(de: String, vers: String, montantTexte: String) {
        val montant = lireMontant(montantTexte)
        if (montant == null || montant <= 0) {
            erreur = "Entrez un montant valide."
            return
        }
        if (de == vers) {
            erreur = "Choisissez deux devises différentes."
            return
        }

        erreur = ""
        chargement = true
        viewModelScope.launch {
            try {
                val reponse = RetrofitClient.api.obtenirTaux(de, vers)
                val converti = montant * reponse.rate
                resultat = Conversion(0, de, vers, montant, converti, reponse.rate, System.currentTimeMillis())
                dbHelper.insererConversion(de, vers, montant, converti, reponse.rate)
                historique = dbHelper.obtenirConversions()
            } catch (e: Exception) {
                erreur = "Impossible de récupérer le taux. Vérifiez votre connexion internet."
            }
            chargement = false
        }
    }

    fun effacerHistorique() {
        dbHelper.toutSupprimer()
        historique = dbHelper.obtenirConversions()
    }
}
