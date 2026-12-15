package cr.ac.utn.examenI.data.remote

/**
 * Body of POST/PUT /api/exchanges. Only the fields the API accepts are sent:
 * recordId, exchangeRate and totalAmountToPay are calculated by the server.
 */
data class ExchRequestDto(
    val id: String,
    val name: String,
    val firstName: String,
    val lastName: String,
    val phone: String,
    val email: String,
    val address: String,
    val amountToExchange: Double,
    val currencyType: String,
    val bank: String,
    val dateTime: String,
    val createdBy: String
)
