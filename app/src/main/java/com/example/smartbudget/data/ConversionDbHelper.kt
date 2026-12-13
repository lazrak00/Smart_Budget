package com.example.smartbudget.data

import android.content.ContentValues
import android.content.Context
import android.database.sqlite.SQLiteDatabase
import android.database.sqlite.SQLiteOpenHelper

data class Conversion(
    val id: Int,
    val deviseDe: String,
    val deviseVers: String,
    val montant: Double,
    val resultat: Double,
    val taux: Double,
    val date: Long
)

class ConversionDbHelper(context: Context) :
    SQLiteOpenHelper(context, "historique_conversions.db", null, 1) {

    override fun onCreate(db: SQLiteDatabase) {
        db.execSQL(
            "CREATE TABLE conversions (" +
                    "id INTEGER PRIMARY KEY AUTOINCREMENT, " +
                    "devise_de TEXT, " +
                    "devise_vers TEXT, " +
                    "montant REAL, " +
                    "resultat REAL, " +
                    "taux REAL, " +
                    "date INTEGER)"
        )
    }

    override fun onUpgrade(db: SQLiteDatabase, oldVersion: Int, newVersion: Int) {
        db.execSQL("DROP TABLE IF EXISTS conversions")
        onCreate(db)
    }

    fun insererConversion(de: String, vers: String, montant: Double, resultat: Double, taux: Double) {
        val db = writableDatabase
        val values = ContentValues()
        values.put("devise_de", de)
        values.put("devise_vers", vers)
        values.put("montant", montant)
        values.put("resultat", resultat)
        values.put("taux", taux)
        values.put("date", System.currentTimeMillis())
        db.insert("conversions", null, values)
        db.close()
    }

    fun obtenirConversions(): List<Conversion> {
        val liste = mutableListOf<Conversion>()
        val db = readableDatabase
        val cursor = db.rawQuery("SELECT * FROM conversions ORDER BY date DESC", null)
        while (cursor.moveToNext()) {
            liste.add(
                Conversion(
                    id = cursor.getInt(0),
                    deviseDe = cursor.getString(1),
                    deviseVers = cursor.getString(2),
                    montant = cursor.getDouble(3),
                    resultat = cursor.getDouble(4),
                    taux = cursor.getDouble(5),
                    date = cursor.getLong(6)
                )
            )
        }
        cursor.close()
        db.close()
        return liste
    }

    fun toutSupprimer() {
        val db = writableDatabase
        db.delete("conversions", null, null)
        db.close()
    }
}
