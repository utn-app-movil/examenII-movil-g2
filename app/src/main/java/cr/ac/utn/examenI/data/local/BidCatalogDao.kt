package cr.ac.utn.examenI.data.local

import androidx.room.Dao
import androidx.room.Query
import androidx.room.Transaction
import androidx.room.Upsert
import cr.ac.utn.examenI.data.local.entities.BidArticleCatalogEntity
import cr.ac.utn.examenI.data.local.entities.BidMinIncrementCatalogEntity

@Dao
interface BidCatalogDao {
    @Query("SELECT * FROM tbl_articulos ORDER BY code")
    suspend fun bidGetArticles(): List<BidArticleCatalogEntity>

    @Query("SELECT * FROM tbl_incremento_minimo")
    suspend fun bidGetIncrements(): List<BidMinIncrementCatalogEntity>

    @Upsert
    suspend fun bidUpsertArticles(items: List<BidArticleCatalogEntity>)

    @Upsert
    suspend fun bidUpsertIncrements(items: List<BidMinIncrementCatalogEntity>)

    @Query("DELETE FROM tbl_articulos")
    suspend fun bidClearArticles()

    @Query("DELETE FROM tbl_incremento_minimo")
    suspend fun bidClearIncrements()

    // Las 4 operaciones se hacen juntas o no se hace ninguna: si falla, queda el último catálogo bueno
    @Transaction
    suspend fun bidReplaceCatalog(
        articles: List<BidArticleCatalogEntity>,
        increments: List<BidMinIncrementCatalogEntity>
    ) {
        bidClearArticles()
        bidClearIncrements()
        bidUpsertArticles(articles)
        bidUpsertIncrements(increments)
    }
}
