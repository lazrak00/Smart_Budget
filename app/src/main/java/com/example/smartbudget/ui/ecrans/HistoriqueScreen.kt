package com.example.smartbudget.ui.ecrans

import android.widget.Toast
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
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
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.smartbudget.categoriesDepense
import com.example.smartbudget.categoriesRevenu
import com.example.smartbudget.data.Operation
import com.example.smartbudget.formatMontant
import com.example.smartbudget.ui.BarreProgression
import com.example.smartbudget.ui.EnTete
import com.example.smartbudget.ui.LigneOperation
import com.example.smartbudget.ui.ListeChoix
import com.example.smartbudget.ui.theme.Encre
import com.example.smartbudget.ui.theme.Gris
import com.example.smartbudget.ui.theme.Vert
import com.example.smartbudget.viewmodel.OperationViewModel

@Composable
fun HistoriqueScreen(
    onModifier: (Operation) -> Unit,
    onExporter: (List<String>, (Int) -> Unit, (String) -> Unit) -> Unit
) {
    val vm: OperationViewModel = viewModel()
    val context = LocalContext.current

    val comptes by vm.comptes.collectAsState(initial = emptyList())
    val revenus by vm.revenus.collectAsState(initial = emptyList())
    val depenses by vm.depenses.collectAsState(initial = emptyList())

    var recherche by remember { mutableStateOf("") }
    var type by remember { mutableStateOf("Tout") }
    var categorie by remember { mutableStateOf("Toutes") }
    var compteId by remember { mutableIntStateOf(0) }
    var periode by remember { mutableStateOf("Tout") }
    var tri by remember { mutableStateOf("Date") }
    var afficherFiltres by remember { mutableStateOf(false) }
    var progression by remember { mutableIntStateOf(-1) }

    val types = listOf("Tout", "Revenu", "Dépense")
    val categories = listOf("Toutes") + (categoriesDepense + categoriesRevenu).distinct()
    val nomsComptes = listOf("Tous") + comptes.map { it.nom }
    val periodes = listOf("Tout", "Ce mois", "Mois dernier", "3 derniers mois")
    val tris = listOf("Date", "Montant ↓", "Montant ↑")

    val operations = vm.toutesOperations(revenus, depenses)
    val resultat = vm.filtrer(operations, recherche, type, categorie, compteId, periode, tri)
    val total = resultat.sumOf { if (it.type == "Revenu") it.montant else -it.montant }
    val nomCompteChoisi = comptes.find { it.id == compteId }?.nom ?: "Tous"

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = 16.dp)
    ) {
        EnTete("Historique")

        OutlinedTextField(
            value = recherche,
            onValueChange = { recherche = it },
            label = { Text("Rechercher une description") },
            singleLine = true,
            modifier = Modifier.fillMaxWidth()
        )

        Row(modifier = Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
            TextButton(onClick = { afficherFiltres = !afficherFiltres }) {
                Text(text = if (afficherFiltres) "Masquer les filtres" else "Filtres et tri", color = Vert)
            }
            Box(modifier = Modifier.weight(1f))
            TextButton(onClick = {
                if (resultat.isEmpty()) {
                    Toast.makeText(context, "Aucune opération à exporter", Toast.LENGTH_SHORT).show()
                } else {
                    progression = 0
                    onExporter(
                        vm.lignesCsv(resultat, comptes),
                        { p -> progression = p },
                        { chemin ->
                            progression = -1
                            Toast.makeText(context, "Fichier enregistré : $chemin", Toast.LENGTH_LONG).show()
                        }
                    )
                }
            }) {
                Text(text = "Exporter CSV", color = Vert)
            }
        }

        if (progression >= 0) {
            Text(text = "Export en cours... $progression %", color = Gris, fontSize = 13.sp)
            Spacer(modifier = Modifier.height(4.dp))
            BarreProgression(progression / 100f, Vert)
            Spacer(modifier = Modifier.height(8.dp))
        }

        if (afficherFiltres) {
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                Box(modifier = Modifier.weight(1f)) {
                    ListeChoix("Type", types, type) { index -> type = types[index] }
                }
                Box(modifier = Modifier.weight(1f)) {
                    ListeChoix("Catégorie", categories, categorie) { index -> categorie = categories[index] }
                }
            }
            Spacer(modifier = Modifier.height(8.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                Box(modifier = Modifier.weight(1f)) {
                    ListeChoix("Compte", nomsComptes, nomCompteChoisi) { index ->
                        compteId = if (index == 0) 0 else comptes[index - 1].id
                    }
                }
                Box(modifier = Modifier.weight(1f)) {
                    ListeChoix("Période", periodes, periode) { index -> periode = periodes[index] }
                }
            }
            Spacer(modifier = Modifier.height(8.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.Bottom) {
                Box(modifier = Modifier.weight(1f)) {
                    ListeChoix("Trier par", tris, tri) { index -> tri = tris[index] }
                }
                OutlinedButton(
                    onClick = {
                        recherche = ""
                        type = "Tout"
                        categorie = "Toutes"
                        compteId = 0
                        periode = "Tout"
                        tri = "Date"
                    },
                    modifier = Modifier.weight(1f),
                    shape = RoundedCornerShape(8.dp)
                ) {
                    Text("Réinitialiser", color = Encre)
                }
            }
            Spacer(modifier = Modifier.height(8.dp))
        }

        Text(
            text = resultat.size.toString() + " opération(s) · total " + formatMontant(total),
            color = Gris,
            fontSize = 13.sp
        )

        LazyColumn(modifier = Modifier.fillMaxSize()) {
            items(resultat) { op ->
                val compte = comptes.find { it.id == op.compteId }
                LigneOperation(op, if (compte != null) compte.nom else "?", onClick = { onModifier(op) })
            }
        }
    }
}
