package com.example.smartbudget.data

import androidx.room.Embedded
import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey
import androidx.room.Relation

@Entity(tableName = "comptes")
data class Compte(
    @PrimaryKey(autoGenerate = true)
    val id: Int = 0,
    val nom: String,
    val type: String,
    val soldeInitial: Double
)

@Entity(
    tableName = "revenus",
    foreignKeys = [
        ForeignKey(
            entity = Compte::class,
            parentColumns = ["id"],
            childColumns = ["compteId"],
            onDelete = ForeignKey.RESTRICT
        )
    ],
    indices = [Index("compteId")]
)
data class Revenu(
    @PrimaryKey(autoGenerate = true)
    val id: Int = 0,
    val compteId: Int,
    val categorie: String,
    val montant: Double,
    val date: Long,
    val description: String
)

@Entity(
    tableName = "depenses",
    foreignKeys = [
        ForeignKey(
            entity = Compte::class,
            parentColumns = ["id"],
            childColumns = ["compteId"],
            onDelete = ForeignKey.RESTRICT
        )
    ],
    indices = [Index("compteId")]
)
data class Depense(
    @PrimaryKey(autoGenerate = true)
    val id: Int = 0,
    val compteId: Int,
    val categorie: String,
    val montant: Double,
    val date: Long,
    val description: String,
    val photoRecu: String?
)

@Entity(tableName = "budgets")
data class Budget(
    @PrimaryKey(autoGenerate = true)
    val id: Int = 0,
    val mois: String,
    val categorie: String?,
    val limite: Double
)

data class CompteAvecOperations(
    @Embedded
    val compte: Compte,
    @Relation(
        parentColumn = "id",
        entityColumn = "compteId"
    )
    val revenus: List<Revenu>,
    @Relation(
        parentColumn = "id",
        entityColumn = "compteId"
    )
    val depenses: List<Depense>
)
