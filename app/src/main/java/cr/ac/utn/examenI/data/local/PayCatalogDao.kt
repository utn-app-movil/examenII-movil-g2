package cr.ac.utn.examenI.data.local

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import cr.ac.utn.examenI.data.local.entities.PayPositionCatalogEntity
import cr.ac.utn.examenI.data.local.entities.PayLegalDeductionCatalogEntity

@Dao
interface PayCatalogDao {
    @Query("SELECT * FROM tbl_puestos")
    suspend fun getPositions(): List<PayPositionCatalogEntity>

    @Query("SELECT * FROM tbl_porcentajes_ley")
    suspend fun getLegalDeductions(): List<PayLegalDeductionCatalogEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertPositions(positions: List<PayPositionCatalogEntity>)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertLegalDeductions(deductions: List<PayLegalDeductionCatalogEntity>)
}
