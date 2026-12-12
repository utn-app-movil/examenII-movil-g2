package cr.ac.utn.examenI.data.remote

import cr.ac.utn.examenI.data.remote.catalog.*
import retrofit2.Response
import retrofit2.http.*

interface LicApiService {

    @GET("api/licenses/catalog")
    suspend fun getCatalog(): Response<ApiResponse<LicCatalogDto>>

    @GET("api/licenses")
    suspend fun getAll(): Response<ApiResponse<List<LicDto>>>

    @POST("api/licenses")
    suspend fun create(
        @Body item: LicDto
    ): Response<ApiResponse<LicDto>>

    @PUT("api/licenses/{recordId}")
    suspend fun update(
        @Path("recordId") id: String,
        @Body item: LicDto
    ): Response<ApiResponse<LicDto>>

    @DELETE("api/licenses/{recordId}")
    suspend fun delete(
        @Path("recordId") id: String
    ): Response<ApiResponse<Unit>>
}