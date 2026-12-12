package cr.ac.utn.examenI.data.remote

import cr.ac.utn.examenI.data.local.entities.BidEntity
import cr.ac.utn.examenI.data.remote.catalog.*
import retrofit2.Response
import retrofit2.http.*

interface BidApiService {
    @GET("api/bids/catalog")
    suspend fun getCatalog(): Response<ApiResponse<BidCatalogDto>>

    @GET("api/bids")
    suspend fun getAll(): Response<ApiResponse<List<BidEntity>>>

    @GET("api/bids/{recordId}")
    suspend fun getById(@Path("recordId") recordId: String): Response<ApiResponse<BidEntity>>

    @POST("api/bids")
    suspend fun create(@Body item: BidEntity): Response<ApiResponse<BidEntity>>

    @PUT("api/bids/{recordId}")
    suspend fun update(
        @Path("recordId") recordId: String,
        @Body item: BidEntity
    ): Response<ApiResponse<BidEntity>>

    @DELETE("api/bids/{recordId}")
    suspend fun delete(@Path("recordId") recordId: String): Response<ApiResponse<Any>>
}
