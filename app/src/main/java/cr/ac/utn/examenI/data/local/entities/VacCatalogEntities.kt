package cr.ac.utn.examenI.data.local.entities

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "tbl_catalogo_vacunas")
data class VacVaccineCatalogEntity(
    @PrimaryKey val id: String = "",
    val name: String = "",
    val totalDoses: Int = 0
)

@Entity(tableName = "tbl_intervalo_refuerzo")
data class VacBoosterIntervalCatalogEntity(
    @PrimaryKey val vaccine: String = "",
    val months: Int = 0
)
