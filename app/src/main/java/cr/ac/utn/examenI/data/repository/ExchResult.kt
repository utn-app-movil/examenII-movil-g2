package cr.ac.utn.examenI.data.repository

/** Why an API operation failed (used when the server did not send a message). */
enum class ExchFailureReason { SERVER, NETWORK, INVALID_RESPONSE, NO_SESSION }

/** Outcome of a repository operation, with enough detail to explain a failure to the user. */
sealed class ExchResult<out T> {
    data class Success<out T>(val data: T) : ExchResult<T>()

    data class Failure(
        val code: String? = null,
        val message: String? = null,
        val httpStatus: Int? = null,
        val reason: ExchFailureReason = ExchFailureReason.SERVER
    ) : ExchResult<Nothing>()
}
