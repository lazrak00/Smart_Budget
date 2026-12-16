package com.example.smartbudget.ui

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.smartbudget.data.Compte
import com.example.smartbudget.data.CompteAvecOperations
import com.example.smartbudget.formatMontant
import com.example.smartbudget.typesCompte
import com.example.smartbudget.viewmodel.CompteViewModel
import kotlinx.coroutines.delay

@Composable
fun ComptesScreen() {
    val vm: CompteViewModel = viewModel()
    val comptes by vm.comptes.collectAsStateWithLifecycle()
    val message by vm.message.collectAsStateWithLifecycle()
    val estErreur by vm.estErreur.collectAsStateWithLifecycle()
    val erreurSaisie by vm.erreurSaisie.collectAsStateWithLifecycle()

    var afficherDialogue by remember { mutableStateOf(false) }
    var enModification by remember { mutableStateOf<Compte?>(null) }
    var aSupprimer by remember { mutableStateOf<CompteAvecOperations?>(null) }

    LaunchedEffect(message) {
        if (message.isNotBlank()) {
            delay(3000)
            vm.effacerMessage()
        }
    }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(20.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                TitreEcran("Mes comptes", "Gérez vos comptes")
                Button(onClick = {
                    enModification = null
                    vm.effacerErreurSaisie()
                    afficherDialogue = true
                }) {
                    Text("+ Ajouter")
                }
            }
        }
        if (message.isNotBlank()) {
            item {
                Text(
                    message,
                    color = if (estErreur) MaterialTheme.colorScheme.error else MaterialTheme.colorScheme.primary
                )
            }
        }
        if (comptes.isEmpty()) {
            item { Text("Aucun compte. Ajoutez votre premier compte.") }
        }
        items(comptes) { ligne ->
            Carte {
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                    Column(Modifier.weight(1f)) {
                        Text(ligne.compte.nom, style = MaterialTheme.typography.titleMedium)
                        Text(ligne.compte.type, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        Text("Initial : ${formatMontant(ligne.compte.soldeInitial)}", style = MaterialTheme.typography.bodySmall)
                        Text("Solde : ${formatMontant(vm.solde(ligne))}", color = MaterialTheme.colorScheme.primary)
                    }
                    Column {
                        TextButton(onClick = {
                            enModification = ligne.compte
                            vm.effacerErreurSaisie()
                            afficherDialogue = true
                        }) {
                            Text("Modifier")
                        }
                        TextButton(onClick = { aSupprimer = ligne }) {
                            Text("Supprimer")
                        }
                    }
                }
            }
        }
    }

    val ligneASupprimer = aSupprimer
    if (ligneASupprimer != null) {
        AlertDialog(
            onDismissRequest = { aSupprimer = null },
            title = { Text("Supprimer le compte ?") },
            text = { Text("Voulez-vous vraiment supprimer le compte « " + ligneASupprimer.compte.nom + " » ?") },
            confirmButton = {
                TextButton(onClick = {
                    vm.supprimer(ligneASupprimer)
                    aSupprimer = null
                }) {
                    Text("Supprimer")
                }
            },
            dismissButton = {
                TextButton(onClick = { aSupprimer = null }) { Text("Annuler") }
            }
        )
    }

    if (afficherDialogue) {
        DialogueCompte(
            compte = enModification,
            erreur = erreurSaisie,
            onFermer = { afficherDialogue = false },
            onEnregistrer = { nom, type, montant ->
                if (vm.enregistrer(enModification?.id ?: 0, nom, type, montant)) {
                    afficherDialogue = false
                }
            }
        )
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DialogueCompte(compte: Compte?, erreur: String, onFermer: () -> Unit, onEnregistrer: (String, String, String) -> Unit) {
    var nom by remember { mutableStateOf(compte?.nom ?: "") }
    var type by remember { mutableStateOf(compte?.type ?: "Banque") }
    var montant by remember { mutableStateOf(if (compte == null) "" else compte.soldeInitial.toString()) }

    AlertDialog(
        onDismissRequest = onFermer,
        title = { Text(if (compte == null) "Nouveau compte" else "Modifier le compte") },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedTextField(value = nom, onValueChange = { nom = it }, label = { Text("Nom du compte") })
                OutlinedTextField(value = montant, onValueChange = { montant = it }, label = { Text("Solde initial (DH)") })
                Text("Type de compte")
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    for (t in typesCompte) {
                        FilterChip(selected = type == t, onClick = { type = t }, label = { Text(t) })
                    }
                }
                if (erreur.isNotBlank()) {
                    Text(erreur, color = MaterialTheme.colorScheme.error)
                }
            }
        },
        confirmButton = {
            TextButton(onClick = { onEnregistrer(nom, type, montant) }) {
                Text("Enregistrer")
            }
        },
        dismissButton = {
            TextButton(onClick = onFermer) { Text("Annuler") }
        }
    )
}
