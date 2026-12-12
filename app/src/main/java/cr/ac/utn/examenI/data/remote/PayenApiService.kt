package cr.ac.utn.examenI.data.remote

import cr.ac.utn.examenI.data.local.entities.PayenEntity
import cr.ac.utn.examenI.data.remote.catalog.*
import retrofit2.Response
import retrofit2.http.*

interface PayenApiService {

    @GET("api/insurance-payments/catalog")
    suspend fun getCatalog(): Response<ApiResponse<PayenCatalogDto>>

    @GET("api/insurance-payments")
    suspend fun getAll(): Response<ApiResponse<List<PayenEntity>>>

    @POST("api/insurance-payments")
    suspend fun create(@Body item: PayenEntity): Response<ApiResponse<PayenEntity>>

    @PUT("api/insurance-payments/{id}")
    suspend fun update(@Path("id") id: String, @Body item: PayenEntity): Response<ApiResponse<PayenEntity>>

    @DELETE("api/insurance-payments/{id}")
    suspend fun delete(@Path("id") id: String): Response<ApiResponse<Unit>>
}
