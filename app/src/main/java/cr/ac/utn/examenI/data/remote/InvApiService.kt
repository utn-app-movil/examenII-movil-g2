package cr.ac.utn.examenI.data.remote

import com.google.gson.JsonObject
import cr.ac.utn.examenI.data.local.entities.InvEntity
import cr.ac.utn.examenI.data.remote.catalog.*
import retrofit2.Response
import retrofit2.http.*

interface InvApiService {

    @GET("api/inventory/catalog")
    suspend fun getCatalog(): Response<ApiResponse<InvCatalogDto>>

    @GET("api/inventory")
    suspend fun getAll(): Response<ApiResponse<List<InvEntity>>>

    @GET("api/inventory/{recordId}")
    suspend fun getById(
        @Path("recordId") recordId: String
    ): Response<ApiResponse<InvEntity>>

    @POST("api/inventory")
    suspend fun create(
        @Body item: JsonObject
    ): Response<ApiResponse<InvEntity>>

    @PUT("api/inventory/{recordId}")
    suspend fun update(
        @Path("recordId") recordId: String,
        @Body item: JsonObject
    ): Response<ApiResponse<InvEntity>>

    @DELETE("api/inventory/{recordId}")
    suspend fun delete(
        @Path("recordId") recordId: String
    ): Response<ApiResponse<Unit>>
}
