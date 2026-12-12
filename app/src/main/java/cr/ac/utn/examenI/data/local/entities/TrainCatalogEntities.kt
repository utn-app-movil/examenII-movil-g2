package cr.ac.utn.examenI.data.local.entities

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "tbl_cursos")
data class TrainCourseCatalogEntity(
    @PrimaryKey val id: String = "",
    val name: String = "",
    val hours: Int = 0
)

@Entity(tableName = "tbl_nota_minima")
data class TrainMinimumGradeCatalogEntity(
    @PrimaryKey val id: String = "",
    val minGrade: Double = 0.0
)
