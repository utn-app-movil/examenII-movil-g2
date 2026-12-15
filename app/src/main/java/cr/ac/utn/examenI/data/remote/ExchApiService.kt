package cr.ac.utn.examenI.data.remote

import cr.ac.utn.examenI.data.remote.catalog.ExchCatalogDto
import retrofit2.Response
import retrofit2.http.Body
import retrofit2.http.DELETE
import retrofit2.http.GET
import retrofit2.http.POST
import retrofit2.http.PUT
import retrofit2.http.Path

interface ExchApiService {

    @GET("api/exchanges/catalog")
    suspend fun getCatalog(): Response<ApiResponse<ExchCatalogDto>>

    @GET("api/exchanges")
    suspend fun getAll(): Response<ApiResponse<List<ExchResponseDto>>>

    @POST("api/exchanges")
    suspend fun create(@Body item: ExchRequestDto): Response<ApiResponse<ExchResponseDto>>

    @PUT("api/exchanges/{recordId}")
    suspend fun update(
        @Path("recordId") recordId: String,
        @Body item: ExchRequestDto
    ): Response<ApiResponse<ExchResponseDto>>

    @DELETE("api/exchanges/{recordId}")
    suspend fun delete(@Path("recordId") recordId: String): Response<ApiResponse<ExchResponseDto>>
}
