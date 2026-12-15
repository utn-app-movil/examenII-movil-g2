package cr.ac.utn.examenI.util

import android.content.Context
import androidx.annotation.StringRes
import cr.ac.utn.examenI.R
import cr.ac.utn.examenI.data.repository.ExchFailureReason
import cr.ac.utn.examenI.data.repository.ExchResult
import cr.ac.utn.examenI.domain.validation.ExchValidationError

/** Maps a validation error to its string resource. */
@StringRes
fun ExchValidationError.toMessageRes(): Int = when (this) {
    ExchValidationError.REQUIRED -> R.string.exch_error_required
    ExchValidationError.ID_FORMAT -> R.string.exch_error_id_format
    ExchValidationError.PHONE_FORMAT -> R.string.exch_error_phone_format
    ExchValidationError.EMAIL_FORMAT -> R.string.exch_error_email_format
    ExchValidationError.TOO_LONG -> R.string.exch_error_too_long
    ExchValidationError.AMOUNT_NOT_POSITIVE -> R.string.exch_error_amount
    ExchValidationError.DATE_FORMAT -> R.string.exch_error_date_format
    ExchValidationError.DATE_IN_FUTURE -> R.string.exch_error_date_future
    ExchValidationError.CURRENCY_NOT_ALLOWED -> R.string.exch_error_currency_not_allowed
    ExchValidationError.DAILY_LIMIT_EXCEEDED -> R.string.exch_error_daily_limit
    ExchValidationError.DUPLICATE_EXCHANGE -> R.string.TextDuplicateData
}

/** Text to show for a failed operation: API duplicate -> existing string, API message, or a fallback. */
fun ExchResult.Failure.toUserMessage(context: Context, @StringRes fallbackRes: Int): String {
    val apiMessage = message
    return when {
        code == ExchConstants.ApiCode.EXCHANGE_ALREADY_REGISTERED -> context.getString(R.string.TextDuplicateData)
        !apiMessage.isNullOrBlank() -> apiMessage
        reason == ExchFailureReason.NETWORK -> context.getString(R.string.exch_error_network)
        reason == ExchFailureReason.NO_SESSION -> context.getString(R.string.exch_error_no_session)
        else -> context.getString(fallbackRes)
    }
}
