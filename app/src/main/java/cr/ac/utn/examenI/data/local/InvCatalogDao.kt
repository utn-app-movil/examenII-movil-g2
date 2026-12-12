package cr.ac.utn.examenI.data.local

import androidx.room.Dao
import androidx.room.Query
import androidx.room.Upsert
import cr.ac.utn.examenI.data.local.entities.InvSupplierCatalogEntity

@Dao
interface InvCatalogDao {

    @Upsert
    suspend fun upsertAll(items: List<InvSupplierCatalogEntity>)

    @Query("SELECT * FROM tbl_proveedores")
    suspend fun getAll(): List<InvSupplierCatalogEntity>
}