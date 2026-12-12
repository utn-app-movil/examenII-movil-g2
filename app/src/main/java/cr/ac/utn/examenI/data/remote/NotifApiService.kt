package cr.ac.utn.examenI.data.remote

import cr.ac.utn.examenI.data.local.entities.NotifEntity
import cr.ac.utn.examenI.data.remote.catalog.*
import retrofit2.Response
import retrofit2.http.*

interface NotifApiService {

    @GET("api/notifications/catalog")
    suspend fun getCatalog(): Response<ApiResponse<NotifCatalogDto>>

    @GET("api/notifications")
    suspend fun getAll(): Response<ApiResponse<List<NotifEntity>>>

    @POST("api/notifications")
    suspend fun create( item: NotifEntity): Response<ApiResponse<NotifEntity>>

    @PUT("api/notifications/{recordId}")
    suspend fun update(@Path("recordId") id: String, @Body item: NotifEntity): Response<ApiResponse<NotifEntity>>

    @DELETE("api/notifications/{recordId}")
    suspend fun delete(@Path("recordId") id: String): Response<ApiResponse<Unit>>
}
