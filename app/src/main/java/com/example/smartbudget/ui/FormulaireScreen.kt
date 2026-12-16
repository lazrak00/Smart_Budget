package com.example.smartbudget.ui

import android.Manifest
import android.content.pm.PackageManager
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.core.content.ContextCompat
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.smartbudget.Operation
import com.example.smartbudget.categoriesDepense
import com.example.smartbudget.categoriesRevenu
import com.example.smartbudget.chargerPhoto
import com.example.smartbudget.creerFichierPhoto
import com.example.smartbudget.formatDateSaisie
import com.example.smartbudget.uriDuFichier
import com.example.smartbudget.viewmodel.OperationViewModel

@Composable
fun FormulaireScreen(estRevenu: Boolean, aModifier: Operation?, onRetour: () -> Unit) {
    val vm: OperationViewModel = viewModel()
    val context = LocalContext.current

    val comptes by vm.comptes.collectAsStateWithLifecycle()
    val depenses by vm.depenses.collectAsStateWithLifecycle()
    val budgets by vm.budgets.collectAsStateWithLifecycle()

    val categories = if (estRevenu) categoriesRevenu else categoriesDepense

    var montant by remember { mutableStateOf(if (aModifier != null) aModifier.montant.toString() else "") }
    var compteId by remember { mutableStateOf(aModifier?.compteId) }
    val categorieConnue = aModifier == null || aModifier.categorie in categories
    var categorie by remember { mutableStateOf(if (categorieConnue) aModifier?.categorie ?: "" else "Autre") }
    var categoriePerso by remember { mutableStateOf(if (categorieConnue) "" else aModifier?.categorie ?: "") }
    var dateTexte by remember { mutableStateOf(formatDateSaisie(aModifier?.date ?: System.currentTimeMillis())) }
    var description by remember { mutableStateOf(aModifier?.description ?: "") }
    var photoRecu by remember { mutableStateOf(aModifier?.photoRecu) }
    val message by vm.message.collectAsStateWithLifecycle()
    val estErreur by vm.estErreur.collectAsStateWithLifecycle()

    LaunchedEffect(Unit) {
        vm.effacerMessage()
    }

    var cheminPhoto by rememberSaveable { mutableStateOf("") }

    val imageRecu = remember(photoRecu) {
        val chemin = photoRecu
        if (chemin != null) chargerPhoto(chemin) else null
    }

    val lanceurPhoto = rememberLauncherForActivityResult(ActivityResultContracts.TakePicture()) { reussi ->
        if (reussi) {
            photoRecu = cheminPhoto
        }
    }

    val ouvrirCamera = {
        val fichier = creerFichierPhoto(context)
        cheminPhoto = fichier.absolutePath
        lanceurPhoto.launch(uriDuFichier(context, fichier))
    }

    val lanceurPermissionCamera = rememberLauncherForActivityResult(ActivityResultContracts.RequestPermission()) { accepte ->
        if (accepte) {
            ouvrirCamera()
        } else {
            vm.afficherMessage("Permission caméra refusée. Vous pouvez enregistrer la dépense sans photo.", true)
        }
    }

    val compteChoisi = comptes.find { it.id == compteId }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(20.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
            val titre = if (aModifier != null) "Modifier l'opération" else if (estRevenu) "Ajouter un revenu" else "Ajouter une dépense"
            TitreEcran(titre, "Saisissez les détails de l'opération")
            TextButton(onClick = onRetour) { Text("Retour") }
        }

        OutlinedTextField(
            value = montant,
            onValueChange = { montant = it },
            label = { Text("Montant (DH)") },
            modifier = Modifier.fillMaxWidth()
        )

        ChampChoix(
            label = "Compte",
            value = compteChoisi?.nom ?: "Choisir un compte",
            options = comptes.map { it.nom },
            onChoix = { index -> compteId = comptes[index].id }
        )

        ChampChoix(
            label = "Catégorie",
            value = if (categorie.isEmpty()) "Choisir une catégorie" else categorie,
            options = categories,
            onChoix = { index -> categorie = categories[index] }
        )

        if (categorie == "Autre") {
            OutlinedTextField(
                value = categoriePerso,
                onValueChange = { categoriePerso = it },
                label = { Text("Nom de la catégorie") },
                modifier = Modifier.fillMaxWidth()
            )
        }

        OutlinedTextField(
            value = dateTexte,
            onValueChange = { dateTexte = it },
            label = { Text("Date (aaaa-mm-jj)") },
            modifier = Modifier.fillMaxWidth()
        )

        OutlinedTextField(
            value = description,
            onValueChange = { description = it },
            label = { Text("Description") },
            modifier = Modifier.fillMaxWidth()
        )

        if (!estRevenu) {
            OutlinedButton(
                onClick = {
                    val permission = ContextCompat.checkSelfPermission(context, Manifest.permission.CAMERA)
                    if (permission == PackageManager.PERMISSION_GRANTED) {
                        ouvrirCamera()
                    } else {
                        lanceurPermissionCamera.launch(Manifest.permission.CAMERA)
                    }
                },
                modifier = Modifier.fillMaxWidth()
            ) {
                Text(if (photoRecu == null) "Prendre une photo du reçu (optionnel)" else "Photo du reçu ajoutée")
            }
            if (imageRecu != null) {
                Image(
                    bitmap = imageRecu.asImageBitmap(),
                    contentDescription = "Photo du reçu",
                    modifier = Modifier.size(120.dp)
                )
            }
        }

        if (message.isNotBlank()) {
            Text(message, color = if (estErreur) MaterialTheme.colorScheme.error else MaterialTheme.colorScheme.primary)
        }

        Button(
            onClick = {
                val id = aModifier?.id ?: 0
                val categorieFinale = if (categorie == "Autre") categoriePerso else categorie
                val reussi = if (estRevenu) {
                    vm.enregistrerRevenu(id, compteId, categorieFinale, montant, dateTexte, description)
                } else {
                    vm.enregistrerDepense(id, compteId, categorieFinale, montant, dateTexte, description, photoRecu, depenses, budgets)
                }

                if (reussi && aModifier == null) {
                    montant = ""
                    description = ""
                    photoRecu = null
                }
            },
            modifier = Modifier.fillMaxWidth()
        ) {
            Text(if (aModifier != null) "Modifier l'opération" else if (estRevenu) "Enregistrer le revenu" else "Enregistrer la dépense")
        }
    }
}
