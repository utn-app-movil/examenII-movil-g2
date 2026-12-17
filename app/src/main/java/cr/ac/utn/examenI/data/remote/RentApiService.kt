package cr.ac.utn.examenI.data.remote

import cr.ac.utn.examenI.data.local.entities.RentEntity
import cr.ac.utn.examenI.data.remote.catalog.*
import retrofit2.Response
import retrofit2.http.*

interface RentApiService {
    @GET("api/rentals/catalog")
    suspend fun getCatalog(): Response<ApiResponse<RentCatalogDto>>

    @GET("api/rentals")
    suspend fun getAll(): Response<ApiResponse<List<RentEntity>>>

    @POST("api/rentals")
    suspend fun create(@Body item: RentEntity): Response<ApiResponse<RentEntity>>

    @PUT("api/rentals/{id}")
    suspend fun update(@Path("id") id: String, @Body item: RentEntity): Response<ApiResponse<RentEntity>>

    @DELETE("api/rentals/{id}")
    suspend fun delete(@Path("id") id: String): Response<ApiResponse<Unit>>
}
