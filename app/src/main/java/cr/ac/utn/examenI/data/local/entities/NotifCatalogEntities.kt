package cr.ac.utn.examenI.data.local.entities

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "tbl_prioridades")
data class NotifPriorityCatalogEntity(
    @PrimaryKey val id: Int = 0,
    val name: String = ""
)
