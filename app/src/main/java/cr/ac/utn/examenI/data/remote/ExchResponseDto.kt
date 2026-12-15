package cr.ac.utn.examenI.data.remote

import cr.ac.utn.examenI.data.local.entities.ExchEntity

/** A CurrencyExchange returned by the API. Every field is nullable so a null never crashes Room. */
data class ExchResponseDto(
    val recordId: String? = null,
    val id: String? = null,
    val name: String? = null,
    val firstName: String? = null,
    val lastName: String? = null,
    val phone: String? = null,
    val email: String? = null,
    val address: String? = null,
    val exchangeRate: Double? = null,
    val amountToExchange: Double? = null,
    val currencyType: String? = null,
    val bank: String? = null,
    val totalAmountToPay: Double? = null,
    val dateTime: String? = null,
    val createdBy: String? = null
) {
    fun toEntity() = ExchEntity(
        recordId = recordId.orEmpty(),
        id = id.orEmpty(),
        name = name.orEmpty(),
        firstName = firstName.orEmpty(),
        lastName = lastName.orEmpty(),
        phone = phone?.trim()?.toIntOrNull() ?: 0,
        email = email.orEmpty(),
        address = address.orEmpty(),
        exchangeRate = exchangeRate ?: 0.0,
        amountToExchange = amountToExchange ?: 0.0,
        currencyType = currencyType.orEmpty(),
        bank = bank.orEmpty(),
        totalAmountToPay = totalAmountToPay ?: 0.0,
        exchangeDateTime = dateTime.orEmpty(),
        createdBy = createdBy.orEmpty()
    )
}
