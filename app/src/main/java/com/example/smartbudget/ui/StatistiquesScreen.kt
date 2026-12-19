package com.example.smartbudget.ui

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.smartbudget.derniersMois
import com.example.smartbudget.formatMontant
import com.example.smartbudget.moisActuel
import com.example.smartbudget.viewmodel.StatsViewModel

@Composable
fun StatistiquesScreen(onRetour: () -> Unit) {
    val vm: StatsViewModel = viewModel()
    val revenus by vm.revenus.collectAsStateWithLifecycle()
    val depenses by vm.depenses.collectAsStateWithLifecycle()

    val mois = moisActuel()
    val totalRevenus = vm.revenusDuMois(revenus, mois)
    val totalDepenses = vm.depensesDuMois(depenses, mois)
    val categories = vm.totauxParCategorie(depenses, mois)
    val listeMois = derniersMois(6)

    val couleurs = listOf(
        Color(0xFF245C46), Color(0xFF6D8D7B), Color(0xFFB6C9BD),
        Color(0xFF9BA9A0), Color(0xFFD8E1DA), Color(0xFF3E7A61)
    )

    var maximum = 1.0
    for (m in listeMois) {
        val i = vm.revenusDuMois(revenus, m)
        val e = vm.depensesDuMois(depenses, m)
        if (i > maximum) maximum = i
        if (e > maximum) maximum = e
    }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(20.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                TitreEcran("Statistiques", "Votre activité ce mois-ci")
                TextButton(onClick = onRetour) { Text("Retour") }
            }
        }
        item {
            Carte {
                Text("Revenus : ${formatMontant(totalRevenus)}", color = MaterialTheme.colorScheme.primary)
                Text("Dépenses : ${formatMontant(totalDepenses)}", color = MaterialTheme.colorScheme.error)
                Text("Différence : ${formatMontant(totalRevenus - totalDepenses)}", style = MaterialTheme.typography.titleMedium)
            }
        }
        item {
            Carte {
                Text("Dépenses par catégorie", style = MaterialTheme.typography.titleMedium)
                if (categories.isEmpty()) {
                    Text("Aucune dépense ce mois-ci.")
                } else {
                    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.Center) {
                        Canvas(Modifier.size(180.dp)) {
                            var debut = -90f
                            for (i in categories.indices) {
                                val angle = (categories[i].total / totalDepenses * 360).toFloat()
                                drawArc(
                                    color = couleurs[i % couleurs.size],
                                    startAngle = debut,
                                    sweepAngle = angle,
                                    useCenter = false,
                                    style = Stroke(width = 28.dp.toPx())
                                )
                                debut += angle
                            }
                        }
                    }
                    for (i in categories.indices) {
                        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                            Text("■ " + categories[i].categorie, color = couleurs[i % couleurs.size])
                            Text(formatMontant(categories[i].total))
                        }
                    }
                }
            }
        }
        item {
            Carte {
                Text("Comparaison mensuelle", style = MaterialTheme.typography.titleMedium)
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(150.dp),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.Bottom
                ) {
                    for (m in listeMois) {
                        val revenuMois = vm.revenusDuMois(revenus, m)
                        val depenseMois = vm.depensesDuMois(depenses, m)
                        Column(
                            modifier = Modifier.weight(1f),
                            verticalArrangement = Arrangement.Bottom,
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            Canvas(
                                Modifier
                                    .fillMaxWidth()
                                    .height(110.dp)
                            ) {
                                val hauteurRevenu = (size.height * revenuMois / maximum).toFloat()
                                val hauteurDepense = (size.height * depenseMois / maximum).toFloat()
                                drawRect(
                                    color = Color(0xFF245C46),
                                    topLeft = Offset(size.width * 0.12f, size.height - hauteurRevenu),
                                    size = Size(size.width * 0.32f, hauteurRevenu)
                                )
                                drawRect(
                                    color = Color(0xFFB6C9BD),
                                    topLeft = Offset(size.width * 0.56f, size.height - hauteurDepense),
                                    size = Size(size.width * 0.32f, hauteurDepense)
                                )
                            }
                            Text(m.takeLast(2), style = MaterialTheme.typography.labelSmall)
                        }
                    }
                }
                Row(horizontalArrangement = Arrangement.spacedBy(14.dp)) {
                    Text("■ Revenu", color = Color(0xFF245C46))
                    Text("■ Dépense", color = Color(0xFF9BA9A0))
                }
            }
        }
    }
}
