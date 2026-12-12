package cr.ac.utn.examenI.data.remote

import cr.ac.utn.examenI.data.remote.catalog.*
import cr.ac.utn.examenI.domain.model.EnsModel
import retrofit2.Response
import retrofit2.http.*

data class EnsDto(
    val recordId: String = "",
    val id: String = "",
    val name: String = "",
    val firstName: String = "",
    val lastName: String = "",
    val phone: String = "",
    val email: String = "",
    val address: String = "",
    val policyNum: String = "",
    val company: String = "",
    val insuranceType: String = "",
    val premium: Double = 0.0,
    val startDate: String = "",
    val expirationDate: String = "",
    val createdBy: String = ""
) {
    fun toDomain() = EnsModel(
        recordId = recordId,
        id = id,
        name = name,
        firstName = firstName,
        lastName = lastName,
        phone = phone.toIntOrNull() ?: 0,
        email = email,
        address = address,
        policyNum = policyNum,
        company = company,
        insuranceType = insuranceType,
        premium = premium,
        startDate = startDate,
        expirationDate = expirationDate,
        createdBy = createdBy
    )
}

fun EnsModel.toDto() = EnsDto(
    recordId = recordId,
    id = id,
    name = name,
    firstName = firstName,
    lastName = lastName,
    phone = if (phone > 0) phone.toString() else "",
    email = email,
    address = address,
    policyNum = policyNum,
    company = company,
    insuranceType = insuranceType,
    premium = premium,
    startDate = startDate,
    expirationDate = expirationDate,
    createdBy = createdBy
)

interface EnsApiService {

    @GET("api/lab-tests/catalog")
    suspend fun getCatalog(): Response<ApiResponse<EnsCatalogDto>>

    @GET("api/lab-tests")
    suspend fun getAll(@Query("policyNum") policyNum: String?): Response<ApiResponse<List<EnsDto>>>

    @GET("api/lab-tests/{recordId}")
    suspend fun getById(@Path("recordId") recordId: String): Response<ApiResponse<EnsDto>>

    @POST("api/lab-tests")
    suspend fun create(@Body item: EnsDto): Response<ApiResponse<EnsDto>>

    @PUT("api/lab-tests/{recordId}")
    suspend fun update(@Path("recordId") recordId: String, @Body item: EnsDto): Response<ApiResponse<EnsDto>>

    @DELETE("api/lab-tests/{recordId}")
    suspend fun delete(@Path("recordId") recordId: String): Response<ApiResponse<EnsDto>>
}
