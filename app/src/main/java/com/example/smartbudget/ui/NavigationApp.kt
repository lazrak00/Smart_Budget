package com.example.smartbudget.ui

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.systemBarsPadding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AccountBalanceWallet
import androidx.compose.material.icons.filled.History
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.MoreHoriz
import androidx.compose.material.icons.filled.Savings
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.fragment.compose.AndroidFragment
import com.example.smartbudget.Operation
import java.io.File

@Composable
fun NavigationApp(onExporter: (List<String>, (Int) -> Unit, (String, File?) -> Unit) -> Unit) {
    var page by rememberSaveable { mutableStateOf("ACCUEIL") }
    var formulaire by rememberSaveable { mutableStateOf("") }
    var afficherStatistiques by rememberSaveable { mutableStateOf(false) }
    var enModification by remember { mutableStateOf<Operation?>(null) }

    BackHandler(enabled = afficherStatistiques || formulaire != "" || page == "CONVERTISSEUR") {
        if (afficherStatistiques) {
            afficherStatistiques = false
        } else if (formulaire != "") {
            formulaire = ""
            enModification = null
        } else {
            page = "PLUS"
        }
    }

    if (afficherStatistiques) {
        AndroidFragment<StatistiquesFragment>(
            modifier = Modifier
                .fillMaxSize()
                .systemBarsPadding()
        )
    } else {
        Scaffold(
            bottomBar = {
                NavigationBar {
                    NavigationBarItem(
                        selected = page == "ACCUEIL",
                        onClick = { page = "ACCUEIL"; formulaire = "" },
                        icon = { Icon(Icons.Default.Home, contentDescription = null) },
                        label = { Text("Accueil") }
                    )
                    NavigationBarItem(
                        selected = page == "COMPTES",
                        onClick = { page = "COMPTES"; formulaire = "" },
                        icon = { Icon(Icons.Default.AccountBalanceWallet, contentDescription = null) },
                        label = { Text("Comptes") }
                    )
                    NavigationBarItem(
                        selected = page == "BUDGET",
                        onClick = { page = "BUDGET"; formulaire = "" },
                        icon = { Icon(Icons.Default.Savings, contentDescription = null) },
                        label = { Text("Budget") }
                    )
                    NavigationBarItem(
                        selected = page == "HISTORIQUE",
                        onClick = { page = "HISTORIQUE"; formulaire = "" },
                        icon = { Icon(Icons.Default.History, contentDescription = null) },
                        label = { Text("Historique") }
                    )
                    NavigationBarItem(
                        selected = page == "PLUS" || page == "CONVERTISSEUR",
                        onClick = { page = "PLUS"; formulaire = "" },
                        icon = { Icon(Icons.Default.MoreHoriz, contentDescription = null) },
                        label = { Text("Plus") }
                    )
                }
            }
        ) { padding ->
            Box(
                Modifier
                    .fillMaxSize()
                    .padding(padding)
            ) {
                if (formulaire == "REVENU" || formulaire == "DEPENSE") {
                    FormulaireScreen(
                        estRevenu = formulaire == "REVENU",
                        aModifier = enModification,
                        onRetour = {
                            formulaire = ""
                            enModification = null
                        }
                    )
                } else if (page == "ACCUEIL") {
                    AccueilScreen(
                        onAjouterRevenu = { formulaire = "REVENU" },
                        onAjouterDepense = { formulaire = "DEPENSE" },
                        onOuvrirStatistiques = { afficherStatistiques = true }
                    )
                } else if (page == "COMPTES") {
                    ComptesScreen()
                } else if (page == "BUDGET") {
                    BudgetScreen()
                } else if (page == "HISTORIQUE") {
                    HistoriqueScreen(
                        onModifier = { element ->
                            enModification = element
                            formulaire = element.type
                        },
                        onExporter = onExporter
                    )
                } else if (page == "CONVERTISSEUR") {
                    ConvertisseurScreen(onRetour = { page = "PLUS" })
                } else {
                    PlusScreen(
                        onOuvrirConvertisseur = { page = "CONVERTISSEUR" },
                        onOuvrirStatistiques = { afficherStatistiques = true }
                    )
                }
            }
        }
    }
}

@Composable
fun PlusScreen(onOuvrirConvertisseur: () -> Unit, onOuvrirStatistiques: () -> Unit) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(20.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        TitreEcran("Plus", "Autres outils de SmartBudget")
        Carte {
            Text("Convertisseur de devises", style = MaterialTheme.typography.titleMedium)
            Text("Convertir un montant avec le taux de change en ligne.")
            BoutonPrincipal("Ouvrir le convertisseur", onOuvrirConvertisseur)
        }
        Carte {
            Text("Statistiques", style = MaterialTheme.typography.titleMedium)
            Text("Voir vos revenus, dépenses et catégories de dépenses du mois.")
            BoutonPrincipal("Ouvrir les statistiques", onOuvrirStatistiques)
        }
        Text(
            "SmartBudget enregistre les comptes et les opérations en MAD. La conversion de devises est un outil à part.",
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
    }
}
