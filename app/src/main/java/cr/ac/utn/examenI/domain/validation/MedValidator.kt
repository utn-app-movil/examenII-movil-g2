package cr.ac.utn.examenI.domain.validation

import android.util.Patterns
import cr.ac.utn.examenI.domain.model.MedModel
import cr.ac.utn.examenI.util.util

enum class MedField {
    ID, NAME, FIRST_NAME, LAST_NAME, PHONE, EMAIL, ADDRESS,
    BLOOD_PRESSURE, WEIGHT, HEIGHT, OXYGEN, DATE_TIME
}

object MedValidator {

    private val ID_REGEX = Regex("^\\d{9,12}$")
    private val PHONE_REGEX = Regex("^\\d{8}$")
    private val PRESSURE_REGEX = Regex("^(\\d{2,3})/(\\d{2,3})$")
    private val SYSTOLIC_RANGE = 70..250
    private val DIASTOLIC_RANGE = 40..150
    private const val MAX_WEIGHT_KG = 500.0
    private const val MAX_HEIGHT_METERS = 3.0
    private const val MAX_OXYGEN_PERCENT = 100.0

    fun validate(model: MedModel): Map<MedField, String> {
        val errors = linkedMapOf<MedField, String>()

        if (!ID_REGEX.matches(model.id)) errors[MedField.ID] = "Cedula invalida (9 a 12 digitos)"
        if (model.name.isBlank()) errors[MedField.NAME] = "El nombre es requerido"
        if (model.firstName.isBlank()) errors[MedField.FIRST_NAME] = "El primer apellido es requerido"
        if (model.lastName.isBlank()) errors[MedField.LAST_NAME] = "El segundo apellido es requerido"
        if (!PHONE_REGEX.matches(model.phoneNumber)) errors[MedField.PHONE] = "Telefono invalido (8 digitos)"
        if (!Patterns.EMAIL_ADDRESS.matcher(model.email).matches()) {
            errors[MedField.EMAIL] = "Correo electronico invalido"
        }
        if (model.address.isBlank()) errors[MedField.ADDRESS] = "La direccion es requerida"

        pressureError(model.bloodPressure)?.let { errors[MedField.BLOOD_PRESSURE] = it }
        if (!isInRange(model.weight, MAX_WEIGHT_KG)) errors[MedField.WEIGHT] = "Peso fuera de rango (0.1 - 500.0 kg)"
        if (!isInRange(model.height, MAX_HEIGHT_METERS)) errors[MedField.HEIGHT] = "Estatura fuera de rango (0.1 - 3.0 m)"
        if (!isInRange(model.oxygen, MAX_OXYGEN_PERCENT)) errors[MedField.OXYGEN] = "Saturacion de oxigeno invalida (0.1 - 100%)"
        if (util.parseStringToDateTimeModern(model.dateTime) == null) {
            errors[MedField.DATE_TIME] = "Fecha/Hora invalida (yyyy-MM-dd HH:mm)"
        }

        return errors
    }

    private fun pressureError(value: String): String? {
        val match = PRESSURE_REGEX.matchEntire(value) ?: return "Formato de presion invalido (ej: 120/80)"
        val systolic = match.groupValues[1].toInt()
        val diastolic = match.groupValues[2].toInt()
        val valid = systolic in SYSTOLIC_RANGE && diastolic in DIASTOLIC_RANGE && systolic > diastolic
        return if (valid) null else "Valores de presion arterial fuera de rango clinico"
    }

    private fun isInRange(value: Double, max: Double): Boolean = value > 0.0 && value <= max
}