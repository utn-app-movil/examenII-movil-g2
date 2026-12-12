package cr.ac.utn.examenI.data.remote

import cr.ac.utn.examenI.data.remote.catalog.*
import retrofit2.Response
import retrofit2.http.*

interface PhaApiService {

    @GET("api/pharmacy-stock/catalog")
    suspend fun getCatalog(): Response<ApiResponse<PhaCatalogDto>>

    @GET("api/pharmacy-stock")
    suspend fun getAll(): Response<ApiResponse<List<PhaDto>>>

    @GET("api/pharmacy-stock/{recordId}")
    suspend fun getById(
        @Path("recordId") id: String
    ): Response<ApiResponse<PhaDto>>

    @POST("api/pharmacy-stock")
    suspend fun create(
        @Body item: PhaDto
    ): Response<ApiResponse<PhaDto>>

    @PUT("api/pharmacy-stock/{recordId}")
    suspend fun update(
        @Path("recordId") id: String,
        @Body item: PhaDto
    ): Response<ApiResponse<PhaDto>>

    @DELETE("api/pharmacy-stock/{recordId}")
    suspend fun delete(
        @Path("recordId") id: String
    ): Response<ApiResponse<Unit>>
}