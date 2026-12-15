package cr.ac.utn.examenI.data.remote

import cr.ac.utn.examenI.data.local.entities.RecruEntity
import cr.ac.utn.examenI.data.remote.catalog.*
import retrofit2.Response
import retrofit2.http.*

interface RecruApiService {

    @GET("api/recruitment/catalog")
    suspend fun getCatalog(): Response<ApiResponse<RecruCatalogDto>>

    @GET("api/recruitment")
    suspend fun getAll(): Response<ApiResponse<List<RecruEntity>>>

    @GET("api/recruitment/{recordId}")
    suspend fun getById(
        @Path("recordId") recordId: String
    ): Response<ApiResponse<RecruEntity>>

    @POST("api/recruitment")
    suspend fun create(
        @Body item: Map<String, @JvmSuppressWildcards Any>
    ): Response<ApiResponse<RecruEntity>>

    @PUT("api/recruitment/{id}")
    suspend fun update(
        @Path("id") id: String,
        @Body item: Map<String, @JvmSuppressWildcards Any>
    ): Response<ApiResponse<RecruEntity>>

    @DELETE("api/recruitment/{id}")
    suspend fun delete(
        @Path("id") id: String
    ): Response<ApiResponse<Unit>>
}