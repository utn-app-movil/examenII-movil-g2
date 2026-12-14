package cr.ac.utn.examenI.data.remote

import cr.ac.utn.examenI.data.local.CliEntity
import cr.ac.utn.examenI.data.remote.catalog.*
import retrofit2.Response
import retrofit2.http.*

interface CliApiService {
    @GET("api/clients/catalog")
    suspend fun getCatalog(): Response<ApiResponse<CliCatalogDto>>

    @GET("api/clients")
    suspend fun getAll(): Response<ApiResponse<List<CliEntity>>>

    @GET("api/clients/{id}")
    suspend fun getById(@Path("id") id: String): Response<ApiResponse<CliEntity>>

    @POST("api/clients")
    suspend fun create(@Body item: CliEntity): Response<ApiResponse<CliEntity>>

    @PUT("api/clients/{id}")
    suspend fun update(@Path("id") id: String, @Body item: CliEntity): Response<ApiResponse<CliEntity>>

    @DELETE("api/clients/{id}")
    suspend fun delete(@Path("id") id: String): Response<ApiResponse<Unit>>
}
