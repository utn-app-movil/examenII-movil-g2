package cr.ac.utn.examenI.data.remote

import cr.ac.utn.examenI.data.remote.catalog.MedCatalogDto
import retrofit2.Response
import retrofit2.http.Body
import retrofit2.http.DELETE
import retrofit2.http.GET
import retrofit2.http.POST
import retrofit2.http.PUT
import retrofit2.http.Path

interface MedApiService {

    @GET("api/prescriptions/catalog")
    suspend fun getCatalog(): Response<ApiResponse<MedCatalogDto>>

    @GET("api/prescriptions")
    suspend fun getAll(): Response<ApiResponse<List<MedDto>>>

    @POST("api/prescriptions")
    suspend fun create(@Body item: MedRequest): Response<ApiResponse<MedDto>>

    @PUT("api/prescriptions/{recordId}")
    suspend fun update(
        @Path("recordId") recordId: String,
        @Body item: MedRequest
    ): Response<ApiResponse<MedDto>>

    @DELETE("api/prescriptions/{recordId}")
    suspend fun delete(@Path("recordId") recordId: String): Response<ApiResponse<MedDto>>
}