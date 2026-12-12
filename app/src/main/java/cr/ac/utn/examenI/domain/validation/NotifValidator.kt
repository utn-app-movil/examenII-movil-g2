package cr.ac.utn.examenI.domain.validation

import android.util.Patterns
import cr.ac.utn.examenI.domain.model.NotifModel

object NotifValidator {

    private const val PHONE_LENGTH = 8
    private const val ID_MIN_LENGTH = 9
    private const val ID_MAX_LENGTH = 12
    const val MSG_REQUIRED = "complete todos los campos requeridos."
    const val MSG_ID = "La cédula debe contener solo números (9 a 12 dígitos)."
    const val MSG_PHONE = "El teléfono debe tener 8 dígitos."
    const val MSG_EMAIL = "El correo electrónico no es válido."
    const val MSG_PRIORITY = "Seleccione una prioridad."
    const val MSG_DUPLICATE = "Ya existe una notificación con esa cédula."
    const val MSG_CATALOG = "No se pudo cargar el catálogo de prioridades."

    fun validate(model: NotifModel): String? {
        if (model.id.isBlank() || model.name.isBlank() || model.firstName.isBlank() ||
            model.lastName.isBlank() || model.address.isBlank() ||
            model.title.isBlank() || model.message.isBlank()
        ) return MSG_REQUIRED
        if (!model.id.all { it.isDigit() } || model.id.length !in ID_MIN_LENGTH..ID_MAX_LENGTH) return MSG_ID
        if (model.phone.toString().length != PHONE_LENGTH) return MSG_PHONE
        if (!Patterns.EMAIL_ADDRESS.matcher(model.email).matches()) return MSG_EMAIL
        if (model.priority.isBlank()) return MSG_PRIORITY
        return null
    }
}