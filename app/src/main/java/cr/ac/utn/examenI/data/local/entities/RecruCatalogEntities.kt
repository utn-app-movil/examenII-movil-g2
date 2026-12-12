package cr.ac.utn.examenI.data.local.entities

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "tbl_vacantes")
data class RecruVacancyCatalogEntity(
    @PrimaryKey val id: String = "",
    val name: String = "",
    val requiredDegree: String = ""
)

@Entity(tableName = "tbl_grados_academicos")
data class RecruAcademicDegreeCatalogEntity(
    @PrimaryKey val id: String = "",
    val name: String = "",
    val level: Int = 0
)
