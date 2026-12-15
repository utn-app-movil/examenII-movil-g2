package cr.ac.utn.examenI.data.local

import androidx.room.Dao
import androidx.room.Query
import androidx.room.Upsert
import cr.ac.utn.examenI.data.local.entities.FliAirlineCatalogEntity
import cr.ac.utn.examenI.data.local.entities.FliAirportCatalogEntity
import kotlinx.coroutines.flow.Flow


//Room Data Access Object For Flight Catalog entities
@Dao
interface FliCatalogDao {

    @Upsert
    suspend fun  upserAirports(airports: List<FliAirportCatalogEntity>)

    @Query("SELECT * FROM tbl_aeropuertos")
    suspend fun getAirports(): List<FliAirportCatalogEntity>


    @Query("SELECT * FROM tbl_aeropuertos")
    fun getAirportsFlow(): Flow<List<FliAirportCatalogEntity>>

    @Upsert
    suspend fun upserAirlines(airlines: List<FliAirportCatalogEntity>)

    @Query("SELECT * FROM tbl_aeropuertos")
    suspend fun getAirlines(): List<FliAirportCatalogEntity>

    @Query("SELECT * FROM tbl_aeropuertos")
    fun getAirlinesFlow(): Flow<List<FliAirlineCatalogEntity>>
}
