package cr.ac.utn.examenI.data.remote

import cr.ac.utn.examenI.data.local.entities.FliEntity
import cr.ac.utn.examenI.data.remote.catalog.*
import retrofit2.Response
import retrofit2.http.*

/**
 * Retrofit API service interface for Flight operations.
 */
interface FliApiService {

    @GET("api/fli/catalog")
    suspend fun getCatalog(): Response<ApiResponse<FliCatalogDto>>

    @GET("api/fli")
    suspend fun getAll(): Response<ApiResponse<List<FliEntity>>>

    @POST("api/fli")
    suspend fun create(@Body item: FliEntity): Response<ApiResponse<FliEntity>>

    @PUT("api/fli/{id}")
    suspend fun update(@Path("id") id: String, @Body item: FliEntity): Response<ApiResponse<FliEntity>>

    @DELETE("api/fli/{id}")
    suspend fun delete(@Path("id") id: String): Response<ApiResponse<Unit>>
}
