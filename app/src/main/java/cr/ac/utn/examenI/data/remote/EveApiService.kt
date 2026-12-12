package cr.ac.utn.examenI.data.remote

import cr.ac.utn.examenI.data.local.entities.EveEntity
import cr.ac.utn.examenI.data.remote.catalog.*
import retrofit2.Response
import retrofit2.http.*

interface EveApiService {
    @GET("api/events/catalog")
    suspend fun getCatalog(): Response<ApiResponse<EveCatalogDto>>
    @GET("api/events")
    suspend fun getAll(): Response<ApiResponse<List<EveEntity>>>
    @POST("api/events")
    suspend fun create(@Body item: EveEntity): Response<ApiResponse<EveEntity>>
    @PUT("api/events/{id}")
    suspend fun update(@Path("id") id: String, @Body item: EveEntity): Response<ApiResponse<EveEntity>>
    @DELETE("api/events/{id}")
    suspend fun delete(@Path("id") id: String): Response<ApiResponse<Unit>>
}
