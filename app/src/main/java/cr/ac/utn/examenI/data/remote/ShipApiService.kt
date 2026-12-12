package cr.ac.utn.examenI.data.remote

import cr.ac.utn.examenI.data.local.entities.ShipEntity
import cr.ac.utn.examenI.data.remote.catalog.*
import retrofit2.Response
import retrofit2.http.*

interface ShipApiService {

    @GET("api/shipments/catalog")
    suspend fun getCatalog(): Response<ApiResponse<ShipCatalogDto>>

    @GET("api/shipments")
    suspend fun getAll(): Response<ApiResponse<List<ShipEntity>>>

    @GET("api/shipments/{id}")
    suspend fun getById(@Path("id") id: String): Response<ApiResponse<ShipEntity>>

    @POST("api/shipments")
    suspend fun create(@Body item: ShipRequestDto): Response<ApiResponse<ShipEntity>>

    @PUT("api/shipments/{id}")
    suspend fun update(@Path("id") id: String, @Body item: ShipRequestDto): Response<ApiResponse<ShipEntity>>

    @DELETE("api/shipments/{id}")
    suspend fun delete(@Path("id") id: String): Response<Unit>
}

data class ShipRequestDto(
    val id: String,
    val name: String,
    val firstName: String,
    val lastName: String,
    val phone: String,
    val email: String,
    val address: String,
    val containerNum: String,
    val containerType: String,
    val temp: Double,
    val weight: Double,
    val product: String,
    val dateTime: String,
    val createdBy: String
)