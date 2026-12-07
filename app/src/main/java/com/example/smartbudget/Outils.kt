package com.example.smartbudget

import android.app.DatePickerDialog
import android.content.Context
import android.graphics.Bitmap
import java.io.File
import java.io.FileOutputStream
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale

val categoriesDepense = listOf(
    "Alimentation", "Transport", "Logement", "Factures", "Santé",
    "Loisirs", "Shopping", "Études", "Autre"
)

val categoriesRevenu = listOf("Salaire", "Bourse", "Freelance", "Cadeau", "Autre")

val typesCompte = listOf("Espèces", "Banque", "Épargne", "Carte")

val devises = listOf("MAD", "EUR", "USD", "GBP", "CAD", "CHF", "SAR", "AED", "TRY", "JPY")

fun formatMontant(montant: Double): String {
    return String.format(Locale.FRANCE, "%,.2f DH", montant)
}

fun formatDate(date: Long): String {
    val format = SimpleDateFormat("dd/MM/yyyy", Locale.FRANCE)
    return format.format(Date(date))
}

fun moisDe(date: Long): String {
    val format = SimpleDateFormat("yyyy-MM", Locale.FRANCE)
    return format.format(Date(date))
}

fun moisActuel(): String {
    return moisDe(System.currentTimeMillis())
}

fun moisDecale(mois: String, n: Int): String {
    val annee = mois.substring(0, 4).toInt()
    val m = mois.substring(5, 7).toInt()
    val cal = Calendar.getInstance()
    cal.set(annee, m - 1, 1)
    cal.add(Calendar.MONTH, n)
    return moisDe(cal.timeInMillis)
}

fun nomMois(mois: String): String {
    val annee = mois.substring(0, 4).toInt()
    val m = mois.substring(5, 7).toInt()
    val cal = Calendar.getInstance()
    cal.set(annee, m - 1, 1)
    val format = SimpleDateFormat("MMMM yyyy", Locale.FRANCE)
    return format.format(cal.time).replaceFirstChar { it.uppercase() }
}

fun nomMoisCourt(mois: String): String {
    val annee = mois.substring(0, 4).toInt()
    val m = mois.substring(5, 7).toInt()
    val cal = Calendar.getInstance()
    cal.set(annee, m - 1, 1)
    val format = SimpleDateFormat("MMM", Locale.FRANCE)
    return format.format(cal.time)
}

fun choisirDate(context: Context, date: Long, onDate: (Long) -> Unit) {
    val cal = Calendar.getInstance()
    cal.timeInMillis = date
    DatePickerDialog(
        context,
        { _, annee, mois, jour ->
            val nouvelle = Calendar.getInstance()
            nouvelle.set(annee, mois, jour)
            onDate(nouvelle.timeInMillis)
        },
        cal.get(Calendar.YEAR),
        cal.get(Calendar.MONTH),
        cal.get(Calendar.DAY_OF_MONTH)
    ).show()
}

fun sauverPhoto(context: Context, bitmap: Bitmap): String {
    val fichier = File(context.filesDir, "recu_" + System.currentTimeMillis() + ".jpg")
    val sortie = FileOutputStream(fichier)
    bitmap.compress(Bitmap.CompressFormat.JPEG, 90, sortie)
    sortie.close()
    return fichier.absolutePath
}
