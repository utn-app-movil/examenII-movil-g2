package cr.ac.utn.examenI.domain.validation

import cr.ac.utn.examenI.domain.model.ExchModel

/** Raw text typed by the user, before any parsing. */
data class ExchFormData(
    val id: String,
    val name: String,
    val firstName: String,
    val lastName: String,
    val phone: String,
    val email: String,
    val address: String,
    val amount: String,
    val currency: String,
    val bank: String,
    val dateTime: String
) {
    val amountValue: Double?
        get() = amount.trim().replace(',', '.').toDoubleOrNull()

    /** Returns null when the text cannot be converted (validate first). */
    fun toModel(recordId: String): ExchModel? {
        val amountToExchange = amountValue ?: return null
        val phoneNumber = phone.trim().toIntOrNull() ?: return null
        return ExchModel(
            recordId = recordId,
            id = id.trim(),
            name = name.trim(),
            firstName = firstName.trim(),
            lastName = lastName.trim(),
            phone = phoneNumber,
            email = email.trim(),
            address = address.trim(),
            amountToExchange = amountToExchange,
            currencyType = currency.trim(),
            bank = bank.trim(),
            exchangeDateTime = dateTime.trim()
        )
    }
}
