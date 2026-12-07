package com.example.smartbudget.ui.ecrans

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowLeft
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.smartbudget.formatMontant
import com.example.smartbudget.moisActuel
import com.example.smartbudget.moisDecale
import com.example.smartbudget.nomMois
import com.example.smartbudget.nomMoisCourt
import com.example.smartbudget.ui.EnTete
import com.example.smartbudget.ui.Etiquette
import com.example.smartbudget.ui.theme.Encre
import com.example.smartbudget.ui.theme.Gris
import com.example.smartbudget.ui.theme.Ligne
import com.example.smartbudget.ui.theme.Terre
import com.example.smartbudget.ui.theme.Vert
import com.example.smartbudget.ui.theme.couleursGraphique
import com.example.smartbudget.viewmodel.StatsViewModel

@Composable
fun StatsScreen(vm: StatsViewModel) {
    val comptes by vm.comptes.collectAsState(initial = emptyList())
    val revenus by vm.revenus.collectAsState(initial = emptyList())
    val depenses by vm.depenses.collectAsState(initial = emptyList())

    var mois by remember { mutableStateOf(moisActuel()) }

    val totalRevenus = vm.totalRevenus(revenus, mois)
    val totalDepenses = vm.totalDepenses(depenses, mois)
    val soldeGlobal = vm.soldeGlobal(comptes, revenus, depenses)
    val categories = vm.parCategorie(depenses, mois)
    val sixMois = vm.derniersMois(mois, 6)

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 16.dp)
    ) {
        EnTete("Statistiques")

        Row(modifier = Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
            IconButton(onClick = { mois = moisDecale(mois, -1) }) {
                Icon(Icons.AutoMirrored.Filled.KeyboardArrowLeft, contentDescription = "Mois précédent", tint = Encre)
            }
            Text(
                text = nomMois(mois),
                style = MaterialTheme.typography.titleMedium,
                color = Encre,
                textAlign = TextAlign.Center,
                modifier = Modifier.weight(1f)
            )
            IconButton(onClick = { mois = moisDecale(mois, 1) }) {
                Icon(Icons.AutoMirrored.Filled.KeyboardArrowRight, contentDescription = "Mois suivant", tint = Encre)
            }
        }

        Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            CaseChiffre("Revenus", formatMontant(totalRevenus), Vert, Modifier.weight(1f))
            CaseChiffre("Dépenses", formatMontant(totalDepenses), Terre, Modifier.weight(1f))
        }
        Spacer(modifier = Modifier.height(10.dp))
        Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            val soldeMois = totalRevenus - totalDepenses
            CaseChiffre("Solde du mois", formatMontant(soldeMois), if (soldeMois < 0) Terre else Encre, Modifier.weight(1f))
            CaseChiffre("Solde global", formatMontant(soldeGlobal), Encre, Modifier.weight(1f))
        }

        Spacer(modifier = Modifier.height(24.dp))
        Etiquette("Dépenses par catégorie")
        Spacer(modifier = Modifier.height(10.dp))

        if (categories.isEmpty()) {
            Text(text = "Aucune dépense ce mois-ci.", color = Gris, fontSize = 14.sp)
        } else {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Canvas(modifier = Modifier.size(150.dp)) {
                    val epaisseur = 36f
                    var debut = -90f
                    for (i in categories.indices) {
                        val angle = (categories[i].second / totalDepenses * 360).toFloat()
                        drawArc(
                            color = couleursGraphique[i % couleursGraphique.size],
                            startAngle = debut,
                            sweepAngle = angle,
                            useCenter = false,
                            topLeft = Offset(epaisseur / 2, epaisseur / 2),
                            size = Size(size.width - epaisseur, size.height - epaisseur),
                            style = Stroke(width = epaisseur)
                        )
                        debut += angle
                    }
                }
                Spacer(modifier = Modifier.width(16.dp))
                Column {
                    for (i in categories.indices) {
                        val (nom, montant) = categories[i]
                        val pourcentage = (montant / totalDepenses * 100).toInt()
                        Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.padding(vertical = 3.dp)) {
                            Box(
                                modifier = Modifier
                                    .size(10.dp)
                                    .background(couleursGraphique[i % couleursGraphique.size], RoundedCornerShape(2.dp))
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(text = "$nom  $pourcentage %", color = Encre, fontSize = 13.sp)
                        }
                    }
                }
            }
            Spacer(modifier = Modifier.height(10.dp))
            for (c in categories) {
                Row(modifier = Modifier.fillMaxWidth().padding(vertical = 3.dp)) {
                    Text(text = c.first, color = Gris, fontSize = 14.sp, modifier = Modifier.weight(1f))
                    Text(text = formatMontant(c.second), color = Encre, fontSize = 14.sp)
                }
            }
        }

        Spacer(modifier = Modifier.height(24.dp))
        Etiquette("Comparaison sur 6 mois")
        Spacer(modifier = Modifier.height(6.dp))
        Row(verticalAlignment = Alignment.CenterVertically) {
            Box(modifier = Modifier.size(10.dp).background(Vert, RoundedCornerShape(2.dp)))
            Text(text = " Revenus    ", color = Gris, fontSize = 12.sp)
            Box(modifier = Modifier.size(10.dp).background(Terre, RoundedCornerShape(2.dp)))
            Text(text = " Dépenses", color = Gris, fontSize = 12.sp)
        }
        Spacer(modifier = Modifier.height(10.dp))

        val valeursRevenus = sixMois.map { vm.totalRevenus(revenus, it) }
        val valeursDepenses = sixMois.map { vm.totalDepenses(depenses, it) }
        val plusGrand = (valeursRevenus + valeursDepenses).maxOrNull() ?: 0.0
        val maximum = if (plusGrand == 0.0) 1.0 else plusGrand

        Canvas(
            modifier = Modifier
                .fillMaxWidth()
                .height(170.dp)
        ) {
            val largeurGroupe = size.width / sixMois.size
            val largeurBarre = largeurGroupe * 0.28f
            for (i in sixMois.indices) {
                val hRevenu = (valeursRevenus[i] / maximum * size.height).toFloat()
                val hDepense = (valeursDepenses[i] / maximum * size.height).toFloat()
                val x = i * largeurGroupe + largeurGroupe * 0.18f
                drawRect(
                    color = Vert,
                    topLeft = Offset(x, size.height - hRevenu),
                    size = Size(largeurBarre, hRevenu)
                )
                drawRect(
                    color = Terre,
                    topLeft = Offset(x + largeurBarre + 6f, size.height - hDepense),
                    size = Size(largeurBarre, hDepense)
                )
            }
            drawLine(
                color = Ligne,
                start = Offset(0f, size.height),
                end = Offset(size.width, size.height),
                strokeWidth = 2f
            )
        }
        Row(modifier = Modifier.fillMaxWidth()) {
            for (m in sixMois) {
                Text(
                    text = nomMoisCourt(m),
                    color = if (m == mois) Encre else Gris,
                    fontWeight = if (m == mois) FontWeight.Bold else FontWeight.Normal,
                    fontSize = 12.sp,
                    textAlign = TextAlign.Center,
                    modifier = Modifier.weight(1f)
                )
            }
        }
        Spacer(modifier = Modifier.height(24.dp))
    }
}

@Composable
fun CaseChiffre(titre: String, valeur: String, couleur: Color, modifier: Modifier) {
    Column(
        modifier = modifier
            .border(1.dp, Ligne, RoundedCornerShape(10.dp))
            .padding(12.dp)
    ) {
        Text(text = titre, color = Gris, fontSize = 12.sp)
        Text(text = valeur, color = couleur, fontWeight = FontWeight.Bold, fontSize = 16.sp)
    }
}
