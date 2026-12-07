package com.example.smartbudget.ui.ecrans

import android.widget.Toast
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.smartbudget.data.Compte
import com.example.smartbudget.formatMontant
import com.example.smartbudget.typesCompte
import com.example.smartbudget.ui.EnTete
import com.example.smartbudget.ui.ListeChoix
import com.example.smartbudget.ui.theme.Encre
import com.example.smartbudget.ui.theme.Gris
import com.example.smartbudget.ui.theme.Ligne
import com.example.smartbudget.ui.theme.Terre
import com.example.smartbudget.ui.theme.Vert
import com.example.smartbudget.viewmodel.CompteViewModel

@Composable
fun ComptesScreen(onRetour: () -> Unit) {
    val vm: CompteViewModel = viewModel()
    val context = LocalContext.current

    val comptes by vm.comptes.collectAsState(initial = emptyList())
    val revenus by vm.revenus.collectAsState(initial = emptyList())
    val depenses by vm.depenses.collectAsState(initial = emptyList())

    var afficherDialogue by remember { mutableStateOf(false) }
    var compteChoisi by remember { mutableStateOf<Compte?>(null) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = 16.dp)
    ) {
        EnTete("Mes comptes", onRetour)

        Button(
            onClick = {
                compteChoisi = null
                afficherDialogue = true
            },
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(8.dp)
        ) {
            Text("+ Nouveau compte")
        }

        Spacer(modifier = Modifier.height(12.dp))

        if (comptes.isEmpty()) {
            Text(text = "Aucun compte. Créez-en un pour commencer.", color = Gris)
        }

        LazyColumn {
            items(comptes) { compte ->
                val solde = vm.solde(compte, revenus, depenses)
                Column(
                    modifier = Modifier.clickable {
                        compteChoisi = compte
                        afficherDialogue = true
                    }
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 14.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(text = compte.nom, color = Encre, fontSize = 16.sp, fontWeight = FontWeight.SemiBold)
                            Text(text = compte.type, color = Gris, fontSize = 13.sp)
                        }
                        Text(
                            text = formatMontant(solde),
                            color = if (solde < 0) Terre else Vert,
                            fontWeight = FontWeight.SemiBold
                        )
                    }
                    HorizontalDivider(color = Ligne)
                }
            }
        }
    }

    if (afficherDialogue) {
        DialogueCompte(
            compte = compteChoisi,
            onFermer = { afficherDialogue = false },
            onEnregistrer = { compte ->
                vm.enregistrer(compte)
                afficherDialogue = false
            },
            onSupprimer = { compte ->
                val nb = vm.nombreOperations(compte, revenus, depenses)
                if (nb > 0) {
                    Toast.makeText(
                        context,
                        "Impossible : ce compte a encore $nb opération(s)",
                        Toast.LENGTH_LONG
                    ).show()
                } else {
                    vm.supprimer(compte)
                    afficherDialogue = false
                }
            }
        )
    }
}

@Composable
fun DialogueCompte(
    compte: Compte?,
    onFermer: () -> Unit,
    onEnregistrer: (Compte) -> Unit,
    onSupprimer: (Compte) -> Unit
) {
    var nom by remember { mutableStateOf(compte?.nom ?: "") }
    var type by remember { mutableStateOf(compte?.type ?: typesCompte[0]) }
    var solde by remember { mutableStateOf(if (compte != null) compte.soldeInitial.toString() else "") }
    var erreur by remember { mutableStateOf("") }

    AlertDialog(
        onDismissRequest = onFermer,
        title = { Text(if (compte == null) "Nouveau compte" else "Modifier le compte") },
        text = {
            Column {
                OutlinedTextField(
                    value = nom,
                    onValueChange = { nom = it },
                    label = { Text("Nom du compte") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                Spacer(modifier = Modifier.height(10.dp))
                ListeChoix("Type", typesCompte, type) { index -> type = typesCompte[index] }
                Spacer(modifier = Modifier.height(10.dp))
                OutlinedTextField(
                    value = solde,
                    onValueChange = { solde = it },
                    label = { Text("Solde initial (DH)") },
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                    modifier = Modifier.fillMaxWidth()
                )
                if (erreur.isNotEmpty()) {
                    Text(text = erreur, color = Terre, fontSize = 13.sp)
                }
                if (compte != null) {
                    TextButton(onClick = { onSupprimer(compte) }) {
                        Text("Supprimer ce compte", color = Terre)
                    }
                }
            }
        },
        confirmButton = {
            TextButton(onClick = {
                val valeur = solde.replace(",", ".").toDoubleOrNull()
                if (nom.isBlank()) {
                    erreur = "Le nom est obligatoire"
                } else if (valeur == null) {
                    erreur = "Solde initial invalide"
                } else {
                    onEnregistrer(Compte(id = compte?.id ?: 0, nom = nom.trim(), type = type, soldeInitial = valeur))
                }
            }) {
                Text("Enregistrer")
            }
        },
        dismissButton = {
            TextButton(onClick = onFermer) {
                Text("Annuler")
            }
        }
    )
}
