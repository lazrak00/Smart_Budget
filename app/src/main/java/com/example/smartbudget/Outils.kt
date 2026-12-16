package com.example.smartbudget

import android.Manifest
import android.app.NotificationChannel
import android.app.NotificationManager
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.net.Uri
import android.os.Build
import androidx.core.app.NotificationCompat
import androidx.core.content.ContextCompat
import androidx.core.content.FileProvider
import com.example.smartbudget.data.Depense
import com.example.smartbudget.data.Revenu
import java.io.File
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale

val categoriesRevenu = listOf("Salaire", "Bourse", "Autre")
val categoriesDepense = listOf("Alimentation", "Transport", "Logement", "Santé", "Shopping", "Loisirs", "Autre")
val typesCompte = listOf("Banque", "Espèces", "Épargne")
val devises = listOf("MAD", "EUR", "USD", "GBP", "CHF", "JPY", "CAD", "AUD", "PLN", "SEK", "NOK")

data class Operation(
    val id: Int,
    val type: String,
    val compteId: Int,
    val categorie: String,
    val montant: Double,
    val date: Long,
    val description: String,
    val photoRecu: String?
)

fun listeOperations(revenus: List<Revenu>, depenses: List<Depense>): List<Operation> {
    val liste = mutableListOf<Operation>()
    for (i in revenus) {
        liste.add(Operation(i.id, "REVENU", i.compteId, i.categorie, i.montant, i.date, i.description, null))
    }
    for (e in depenses) {
        liste.add(Operation(e.id, "DEPENSE", e.compteId, e.categorie, e.montant, e.date, e.description, e.photoRecu))
    }
    return liste.sortedByDescending { it.date }
}

fun formatMontant(montant: Double): String {
    return String.format(Locale.getDefault(), "%,.2f DH", montant)
}

fun lireMontant(text: String): Double? {
    return text.replace(",", ".").toDoubleOrNull()
}

fun formatDate(temps: Long): String {
    return SimpleDateFormat("dd/MM/yyyy", Locale.getDefault()).format(Date(temps))
}

fun formatDateSaisie(temps: Long): String {
    return SimpleDateFormat("yyyy-MM-dd", Locale.getDefault()).format(Date(temps))
}

fun lireDate(text: String): Long? {
    val format = SimpleDateFormat("yyyy-MM-dd", Locale.getDefault())
    format.isLenient = false
    return try {
        format.parse(text)?.time
    } catch (e: Exception) {
        null
    }
}

fun cleMois(temps: Long): String {
    return SimpleDateFormat("yyyy-MM", Locale.getDefault()).format(Date(temps))
}

fun moisActuel(): String {
    return cleMois(System.currentTimeMillis())
}

fun derniersMois(nombre: Int): List<String> {
    val liste = mutableListOf<String>()
    for (i in nombre - 1 downTo 0) {
        val calendrier = Calendar.getInstance()
        calendrier.set(Calendar.DAY_OF_MONTH, 1)
        calendrier.add(Calendar.MONTH, -i)
        liste.add(cleMois(calendrier.timeInMillis))
    }
    return liste
}

fun creerFichierPhoto(context: Context): File {
    return File(context.filesDir, "recu_" + System.currentTimeMillis() + ".jpg")
}

fun uriDuFichier(context: Context, fichier: File): Uri {
    return FileProvider.getUriForFile(context, context.packageName + ".fileprovider", fichier)
}

fun chargerPhoto(chemin: String): Bitmap? {
    val options = BitmapFactory.Options()
    options.inSampleSize = 4
    return BitmapFactory.decodeFile(chemin, options)
}

fun partagerCsv(context: Context, fichier: File) {
    val intent = Intent(Intent.ACTION_SEND)
    intent.type = "text/csv"
    intent.putExtra(Intent.EXTRA_STREAM, uriDuFichier(context, fichier))
    intent.addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
    context.startActivity(Intent.createChooser(intent, "Partager le fichier CSV"))
}

fun envoyerNotificationBudget(context: Context, text: String) {
    if (Build.VERSION.SDK_INT >= 33 &&
        ContextCompat.checkSelfPermission(context, Manifest.permission.POST_NOTIFICATIONS) != PackageManager.PERMISSION_GRANTED
    ) {
        return
    }

    val gestionnaire = context.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager

    if (Build.VERSION.SDK_INT >= 26) {
        val channel = NotificationChannel("budget_alerts", "Alertes budget", NotificationManager.IMPORTANCE_DEFAULT)
        gestionnaire.createNotificationChannel(channel)
    }

    val notification = NotificationCompat.Builder(context, "budget_alerts")
        .setSmallIcon(android.R.drawable.ic_dialog_alert)
        .setContentTitle("Limite de budget dépassée")
        .setContentText(text)
        .setAutoCancel(true)
        .build()

    gestionnaire.notify(1001, notification)
}
