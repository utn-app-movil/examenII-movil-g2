package cr.ac.utn.examenI.data.remote

import cr.ac.utn.examenI.data.local.entities.PayEntity
import cr.ac.utn.examenI.data.remote.catalog.*
import retrofit2.Response
import retrofit2.http.*

interface PayApiService {

    @GET("api/payroll/catalog")
    suspend fun getCatalog(): Response<ApiResponse<PayCatalogDto>>

    @GET("api/payroll")
    suspend fun getAll(): Response<ApiResponse<List<PayEntity>>>

    @POST("api/payroll")
    suspend fun create(@Body item: PayEntity): Response<ApiResponse<PayEntity>>

    @PUT("api/payroll/{id}")
    suspend fun update(@Path("id") id: String, @Body item: PayEntity): Response<ApiResponse<PayEntity>>

    @DELETE("api/payroll/{id}")
    suspend fun delete(@Path("id") id: String): Response<ApiResponse<Unit>>
}
