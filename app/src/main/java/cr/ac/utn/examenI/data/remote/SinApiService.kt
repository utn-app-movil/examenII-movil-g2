package cr.ac.utn.examenI.data.remote

import cr.ac.utn.examenI.data.local.entities.SinEntity
import cr.ac.utn.examenI.data.remote.catalog.*
import retrofit2.Response
import retrofit2.http.*

interface SinApiService {

    @GET("api/sinpe-transactions/catalog")
    suspend fun getCatalog(): Response<ApiResponse<SinCatalogDto>>

    @GET("api/sinpe-transactions")
    suspend fun getAll(): Response<ApiResponse<List<SinEntity>>>

    @GET("api/sinpe-transactions/{recordId}")
    suspend fun getById(@Path("recordId") recordId: String): Response<ApiResponse<SinEntity>>

    @POST("api/sinpe-transactions")
    suspend fun create(@Body item: SinEntity): Response<ApiResponse<SinEntity>>

    @PUT("api/sinpe-transactions/{recordId}")
    suspend fun update(@Path("recordId") recordId: String, @Body item: SinEntity): Response<ApiResponse<SinEntity>>

    @DELETE("api/sinpe-transactions/{recordId}")
    suspend fun delete(@Path("recordId") recordId: String): Response<ApiResponse<Unit>>
}
