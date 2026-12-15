package cr.ac.utn.examenI.domain.validation

import cr.ac.utn.examenI.util.ExchConstants
import cr.ac.utn.examenI.util.util
import java.time.LocalDateTime

/** Form fields that can be reported as invalid. */
enum class ExchField {
    ID, NAME, FIRST_NAME, LAST_NAME, PHONE, EMAIL, ADDRESS, AMOUNT, CURRENCY, BANK, DATE_TIME
}

/** Reasons a field can be rejected. The UI maps each one to a string resource. */
enum class ExchValidationError {
    REQUIRED,
    ID_FORMAT,
    PHONE_FORMAT,
    EMAIL_FORMAT,
    TOO_LONG,
    AMOUNT_NOT_POSITIVE,
    DATE_FORMAT,
    DATE_IN_FUTURE,
    CURRENCY_NOT_ALLOWED,
    DAILY_LIMIT_EXCEEDED,
    DUPLICATE_EXCHANGE
}

data class ExchValidationIssue(val field: ExchField, val error: ExchValidationError)

/** Pure (no Android, no database) validation of the exchange form. */
object ExchValidator {

    fun validate(form: ExchFormData, now: LocalDateTime): List<ExchValidationIssue> {
        val issues = mutableListOf<ExchValidationIssue>()

        if (form.id.isBlank()) {
            issues += ExchValidationIssue(ExchField.ID, ExchValidationError.REQUIRED)
        } else if (!ExchConstants.ID_REGEX.matches(form.id)) {
            issues += ExchValidationIssue(ExchField.ID, ExchValidationError.ID_FORMAT)
        }

        validateText(form.name, ExchConstants.NAME_MAX_LENGTH, ExchField.NAME, issues)
        validateText(form.firstName, ExchConstants.FIRST_NAME_MAX_LENGTH, ExchField.FIRST_NAME, issues)
        validateText(form.lastName, ExchConstants.LAST_NAME_MAX_LENGTH, ExchField.LAST_NAME, issues)
        validateText(form.address, ExchConstants.ADDRESS_MAX_LENGTH, ExchField.ADDRESS, issues)

        if (form.phone.isBlank()) {
            issues += ExchValidationIssue(ExchField.PHONE, ExchValidationError.REQUIRED)
        } else if (!ExchConstants.PHONE_REGEX.matches(form.phone)) {
            issues += ExchValidationIssue(ExchField.PHONE, ExchValidationError.PHONE_FORMAT)
        }

        if (form.email.isBlank()) {
            issues += ExchValidationIssue(ExchField.EMAIL, ExchValidationError.REQUIRED)
        } else if (form.email.length > ExchConstants.EMAIL_MAX_LENGTH) {
            issues += ExchValidationIssue(ExchField.EMAIL, ExchValidationError.TOO_LONG)
        } else if (!ExchConstants.EMAIL_REGEX.matches(form.email)) {
            issues += ExchValidationIssue(ExchField.EMAIL, ExchValidationError.EMAIL_FORMAT)
        }

        val amount = form.amountValue
        if (form.amount.isBlank()) {
            issues += ExchValidationIssue(ExchField.AMOUNT, ExchValidationError.REQUIRED)
        } else if (amount == null || !amount.isFinite() || amount <= 0.0) {
            issues += ExchValidationIssue(ExchField.AMOUNT, ExchValidationError.AMOUNT_NOT_POSITIVE)
        }

        if (form.currency.isBlank()) {
            issues += ExchValidationIssue(ExchField.CURRENCY, ExchValidationError.REQUIRED)
        } else if (form.currency.equals(ExchConstants.BASE_CURRENCY_CODE, ignoreCase = true)) {
            issues += ExchValidationIssue(ExchField.CURRENCY, ExchValidationError.CURRENCY_NOT_ALLOWED)
        }

        if (form.bank.isBlank()) {
            issues += ExchValidationIssue(ExchField.BANK, ExchValidationError.REQUIRED)
        }

        validateDateTime(form.dateTime, now, issues)
        return issues
    }

    private fun validateText(
        value: String,
        maxLength: Int,
        field: ExchField,
        issues: MutableList<ExchValidationIssue>
    ) {
        if (value.isBlank()) {
            issues += ExchValidationIssue(field, ExchValidationError.REQUIRED)
        } else if (value.length > maxLength) {
            issues += ExchValidationIssue(field, ExchValidationError.TOO_LONG)
        }
    }

    private fun validateDateTime(
        value: String,
        now: LocalDateTime,
        issues: MutableList<ExchValidationIssue>
    ) {
        if (value.isBlank()) {
            issues += ExchValidationIssue(field = ExchField.DATE_TIME, error = ExchValidationError.REQUIRED)
            return
        }
        val parsed = if (ExchConstants.DATE_TIME_REGEX.matches(value)) {
            util.parseStringToDateTimeModern(value, ExchConstants.DATE_TIME_PATTERN)
        } else {
            null
        }
        if (parsed == null || util.formatDateTime(parsed) != value) {
            issues += ExchValidationIssue(field = ExchField.DATE_TIME, error = ExchValidationError.DATE_FORMAT)
        } else if (parsed.isAfter(now)) {
            issues += ExchValidationIssue(field = ExchField.DATE_TIME, error = ExchValidationError.DATE_IN_FUTURE)
        }
    }
}
