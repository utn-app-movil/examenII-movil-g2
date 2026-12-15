package cr.ac.utn.examenI.util

/** Single place for every fixed value used by the Exchange (exch) scenario. */
object ExchConstants {
    const val DATE_TIME_PATTERN = "yyyy-MM-dd HH:mm"
    const val DATE_LENGTH = 10

    /** Base currency of the API: it can never be exchanged. */
    const val BASE_CURRENCY_CODE = "CRC"

    const val ID_MIN_DIGITS = 9
    const val ID_MAX_DIGITS = 12
    const val PHONE_DIGITS = 8
    const val NAME_MAX_LENGTH = 100
    const val FIRST_NAME_MAX_LENGTH = 60
    const val LAST_NAME_MAX_LENGTH = 60
    const val EMAIL_MAX_LENGTH = 120
    const val ADDRESS_MAX_LENGTH = 255

    const val HTTP_NOT_FOUND = 404

    val ID_REGEX = Regex("^\\d{$ID_MIN_DIGITS,$ID_MAX_DIGITS}$")
    val PHONE_REGEX = Regex("^\\d{$PHONE_DIGITS}$")
    val EMAIL_REGEX = Regex("^[^\\s@]+@[^\\s@]+\\.[^\\s@]+$")
    val DATE_TIME_REGEX = Regex("^\\d{4}-\\d{2}-\\d{2} \\d{2}:\\d{2}$")

    /** Response codes published by the API (responseCode field). */
    object ApiCode {
        const val EXCHANGE_ALREADY_REGISTERED = "EXCHANGE_ALREADY_REGISTERED"
    }
}
