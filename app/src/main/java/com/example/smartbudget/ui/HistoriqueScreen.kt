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
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.smartbudget.Operation
import com.example.smartbudget.categoriesDepense
import com.example.smartbudget.categoriesRevenu
import com.example.smartbudget.formatDate
import com.example.smartbudget.formatMontant
import com.example.smartbudget.lireDate
import com.example.smartbudget.partagerCsv
import com.example.smartbudget.listeOperations
import com.example.smartbudget.viewmodel.OperationViewModel
import java.io.File

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HistoriqueScreen(
    onModifier: (Operation) -> Unit,
    onExporter: (List<String>, (Int) -> Unit, (String, File?) -> Unit) -> Unit
) {
    val vm: OperationViewModel = viewModel()
    val context = LocalContext.current

    val comptes by vm.comptes.collectAsStateWithLifecycle()
    val revenus by vm.revenus.collectAsStateWithLifecycle()
    val depenses by vm.depenses.collectAsStateWithLifecycle()

    var recherche by remember { mutableStateOf("") }
    var dateDebutTexte by remember { mutableStateOf("") }
    var dateFinTexte by remember { mutableStateOf("") }
    var tri by remember { mutableStateOf("DATE") }
    var compteChoisi by remember { mutableStateOf<Int?>(null) }
    var categorieChoisie by remember { mutableStateOf<String?>(null) }

    var progressionExport by remember { mutableIntStateOf(0) }
    var messageExport by remember { mutableStateOf("Prêt pour l'export.") }
    var aSupprimer by remember { mutableStateOf<Operation?>(null) }


    val dateDebut = lireDate(dateDebutTexte) ?: 0L
    val dateFinLue = lireDate(dateFinTexte)
    val dateFin = if (dateFinLue == null) Long.MAX_VALUE else dateFinLue + 86399999L

    val toutes = listeOperations(revenus, depenses)
    val categories = (categoriesRevenu + categoriesDepense + toutes.map { it.categorie }).distinct().filter { it != "Autre" }
    val resultats = vm.filtrer(toutes, recherche, compteChoisi, categorieChoisie, dateDebut, dateFin, tri)

    val texteCompte = comptes.find { it.id == compteChoisi }?.nom ?: "Tous les comptes"
    val texteCategorie = categorieChoisie ?: "Toutes les catégories"

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(20.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        item { TitreEcran("Historique des opérations", "Recherchez et filtrez vos opérations") }
        item {
            OutlinedTextField(
                value = recherche,
                onValueChange = { recherche = it },
                label = { Text("Rechercher une description") },
                modifier = Modifier.fillMaxWidth()
            )
        }
        item {
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                BoutonChoix(
                    text = texteCompte,
                    options = listOf("Tous les comptes") + comptes.map { it.nom },
                    onChoix = { index -> compteChoisi = if (index == 0) null else comptes[index - 1].id },
                    modifier = Modifier.weight(1f)
                )
                BoutonChoix(
                    text = texteCategorie,
                    options = listOf("Toutes les catégories") + categories,
                    onChoix = { index -> categorieChoisie = if (index == 0) null else categories[index - 1] },
                    modifier = Modifier.weight(1f)
                )
            }
        }
        item {
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedTextField(
                    value = dateDebutTexte,
                    onValueChange = { dateDebutTexte = it },
                    label = { Text("Du (aaaa-mm-jj)") },
                    modifier = Modifier.weight(1f)
                )
                OutlinedTextField(
                    value = dateFinTexte,
                    onValueChange = { dateFinTexte = it },
                    label = { Text("Au (aaaa-mm-jj)") },
                    modifier = Modifier.weight(1f)
                )
            }
        }
        item {
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                FilterChip(selected = tri == "DATE", onClick = { tri = "DATE" }, label = { Text("Date") })
                FilterChip(selected = tri == "MONTANT", onClick = { tri = "MONTANT" }, label = { Text("Montant") })
            }
        }
        item {
            Carte {
                Text("Export CSV", style = MaterialTheme.typography.titleMedium)
                Text(messageExport, style = MaterialTheme.typography.bodySmall)
                LinearProgressIndicator(
                    progress = { progressionExport / 100f },
                    modifier = Modifier.fillMaxWidth()
                )
                Button(
                    onClick = {
                        progressionExport = 0
                        messageExport = "Export en cours..."
                        onExporter(
                            vm.lignesCsv(resultats, comptes),
                            { pourcentage -> progressionExport = pourcentage },
                            { texte, fichier ->
                                messageExport = texte
                                if (fichier != null) {
                                    partagerCsv(context, fichier)
                                }
                            }
                        )
                    },
                    enabled = resultats.isNotEmpty()
                ) {
                    Text("Exporter les opérations affichées")
                }
            }
        }
        if (resultats.isEmpty()) {
            item { Text("Aucune opération ne correspond à ces filtres.") }
        }
        items(resultats) { ligne ->
            LigneOperation(ligne, onModifier = { onModifier(ligne) }, onSupprimer = { aSupprimer = ligne })
        }
    }

    val operationASupprimer = aSupprimer
    if (operationASupprimer != null) {
        AlertDialog(
            onDismissRequest = { aSupprimer = null },
            title = { Text("Supprimer l'opération ?") },
            text = { Text("Cette opération de " + formatMontant(operationASupprimer.montant) + " sera supprimée.") },
            confirmButton = {
                TextButton(onClick = {
                    vm.supprimer(operationASupprimer)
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
}

@Composable
fun LigneOperation(ligne: Operation, onModifier: () -> Unit, onSupprimer: () -> Unit) {
    Carte {
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
            Column(Modifier.weight(1f)) {
                Text(if (ligne.description.isBlank()) ligne.categorie else ligne.description, style = MaterialTheme.typography.titleSmall)
                Text(formatDate(ligne.date), style = MaterialTheme.typography.bodySmall)
                Text(
                    if (ligne.type == "REVENU") "Revenu · " + ligne.categorie else "Dépense · " + ligne.categorie,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
            Column(horizontalAlignment = Alignment.End) {
                if (ligne.type == "REVENU") {
                    Text("+" + formatMontant(ligne.montant), color = MaterialTheme.colorScheme.primary)
                } else {
                    Text("-" + formatMontant(ligne.montant), color = MaterialTheme.colorScheme.error)
                }
                Row {
                    TextButton(onClick = onModifier) { Text("Modifier") }
                    TextButton(onClick = onSupprimer) { Text("Supprimer") }
                }
            }
        }
    }
}
