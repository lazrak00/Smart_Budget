package com.example.smartbudget.data

import android.content.ContentValues
import android.content.Context
import android.database.sqlite.SQLiteDatabase
import android.database.sqlite.SQLiteOpenHelper

class ConversionDbHelper(context: Context) :
    SQLiteOpenHelper(context, "conversions.db", null, 1) {

    override fun onCreate(db: SQLiteDatabase) {
        db.execSQL(
            "CREATE TABLE conversions (" +
                    "id INTEGER PRIMARY KEY AUTOINCREMENT, " +
                    "de TEXT, " +
                    "vers TEXT, " +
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

    fun insertConversion(de: String, vers: String, montant: Double, resultat: Double, taux: Double) {
        val db = writableDatabase
        val values = ContentValues()
        values.put("de", de)
        values.put("vers", vers)
        values.put("montant", montant)
        values.put("resultat", resultat)
        values.put("taux", taux)
        values.put("date", System.currentTimeMillis())
        db.insert("conversions", null, values)
        db.close()
    }

    fun getAllConversions(): List<Conversion> {
        val liste = mutableListOf<Conversion>()
        val db = readableDatabase
        val cursor = db.rawQuery("SELECT * FROM conversions ORDER BY date DESC", null)
        while (cursor.moveToNext()) {
            liste.add(
                Conversion(
                    id = cursor.getInt(0),
                    de = cursor.getString(1),
                    vers = cursor.getString(2),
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

    fun deleteAll() {
        val db = writableDatabase
        db.delete("conversions", null, null)
        db.close()
    }
}
