package com.example.smartbudget.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.smartbudget.data.Operation
import com.example.smartbudget.formatDate
import com.example.smartbudget.formatMontant
import com.example.smartbudget.ui.theme.CremeFonce
import com.example.smartbudget.ui.theme.Encre
import com.example.smartbudget.ui.theme.Gris
import com.example.smartbudget.ui.theme.Ligne
import com.example.smartbudget.ui.theme.Terre
import com.example.smartbudget.ui.theme.Vert

@Composable
fun EnTete(titre: String, onRetour: (() -> Unit)? = null) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(top = 8.dp, bottom = 8.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        if (onRetour != null) {
            IconButton(onClick = onRetour) {
                Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Retour", tint = Encre)
            }
        }
        Text(text = titre, style = MaterialTheme.typography.headlineSmall, color = Encre)
    }
}

@Composable
fun Etiquette(texte: String) {
    Text(
        text = texte.uppercase(),
        fontSize = 11.sp,
        letterSpacing = 1.sp,
        color = Gris,
        fontWeight = FontWeight.Medium
    )
}

@Composable
fun ListeChoix(label: String, options: List<String>, choix: String, onChoix: (Int) -> Unit) {
    var ouvert by remember { mutableStateOf(false) }

    Column(modifier = Modifier.fillMaxWidth()) {
        Etiquette(label)
        Spacer(modifier = Modifier.height(4.dp))
        Box {
            OutlinedButton(
                onClick = { ouvert = true },
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(8.dp)
            ) {
                Text(
                    text = choix,
                    color = Encre,
                    modifier = Modifier.weight(1f),
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Text(text = "▾", color = Gris)
            }
            DropdownMenu(expanded = ouvert, onDismissRequest = { ouvert = false }) {
                options.forEachIndexed { index, option ->
                    DropdownMenuItem(
                        text = { Text(option) },
                        onClick = {
                            onChoix(index)
                            ouvert = false
                        }
                    )
                }
            }
        }
    }
}

@Composable
fun BarreProgression(fraction: Float, couleur: Color) {
    val f = if (fraction > 1f) 1f else if (fraction < 0f) 0f else fraction
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .height(8.dp)
            .background(CremeFonce, RoundedCornerShape(4.dp))
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth(f)
                .height(8.dp)
                .background(couleur, RoundedCornerShape(4.dp))
        )
    }
}

@Composable
fun LigneOperation(operation: Operation, nomCompte: String, onClick: () -> Unit) {
    val estRevenu = operation.type == "Revenu"
    val signe = if (estRevenu) "+ " else "− "
    val couleur = if (estRevenu) Vert else Terre
    val titre = if (operation.description.isNotBlank()) operation.description else operation.categorie

    Column(modifier = Modifier.clickable { onClick() }) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = 12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(8.dp)
                    .background(couleur, RoundedCornerShape(4.dp))
            )
            Spacer(modifier = Modifier.width(12.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(text = titre, color = Encre, fontSize = 15.sp, maxLines = 1, overflow = TextOverflow.Ellipsis)
                Text(
                    text = operation.categorie + " · " + nomCompte + " · " + formatDate(operation.date),
                    color = Gris,
                    fontSize = 12.sp,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
            Text(
                text = signe + formatMontant(operation.montant),
                color = couleur,
                fontWeight = FontWeight.SemiBold,
                fontSize = 15.sp
            )
        }
        HorizontalDivider(color = Ligne)
    }
}

@Composable
fun BarreNavigation(ecran: String, onChoix: (String) -> Unit) {
    val onglets = listOf(
        "accueil" to "Accueil",
        "historique" to "Historique",
        "budgets" to "Budgets",
        "stats" to "Stats"
    )

    Column(
        modifier = Modifier
            .background(MaterialTheme.colorScheme.background)
            .navigationBarsPadding()
    ) {
        HorizontalDivider(color = Ligne)
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = 8.dp)
        ) {
            for ((cle, titre) in onglets) {
                val actif = ecran == cle
                Column(
                    modifier = Modifier
                        .weight(1f)
                        .clickable { onChoix(cle) }
                        .padding(vertical = 6.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Text(
                        text = titre,
                        color = if (actif) Vert else Gris,
                        fontWeight = if (actif) FontWeight.Bold else FontWeight.Normal,
                        fontSize = 14.sp
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    Box(
                        modifier = Modifier
                            .width(18.dp)
                            .height(3.dp)
                            .background(if (actif) Vert else Color.Transparent, RoundedCornerShape(2.dp))
                    )
                }
            }
        }
    }
}
