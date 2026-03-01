package shared.domain


/**
 * Result optimizado:
 * - E: El tipo de error (puede ser cualquier cosa: Sealed Class, String, etc.)
 * - T: El tipo de éxito.
 */
sealed class Result<out E, out T> {
    companion object {
        fun <E, T> success(value: T): Result<E, T> = Success(value)
        fun <E, T> check(value: T): Result<E, T> = Success(value)
        fun <E> success(): Result<E, Unit> = Success(Unit)

        fun <E, T> failure(error: E, value: T? = null): Result<E, T> = Failure(listOf(error), value)
        fun <E, T> failure(errors: List<E>, value: T? = null): Result<E, T> = Failure(errors, value)
    }

    val isSuccess: Boolean get() = this is Success
    val isFailure: Boolean get() = this is Failure

    fun get(): T = when (this) {
        is Success -> value
        is Failure -> throw NoSuchElementException("No value present in Failure: ${errors.joinToString()}")
    }

    // --- Transformaciones ---


    inline fun <U, R> combine(other: Result<@UnsafeVariance E, U>, transform: (T, U) -> R): Result<E, R> = when (this) {
        is Success -> when (other) {
            is Success -> success(transform(value, other.value))
            is Failure -> Failure(other.errors, null)
        }

        is Failure -> when (other) {
            is Success -> Failure(errors, null)
            is Failure -> Failure(errors + other.errors, null)
        }
    }

    inline fun <U> map(transform: (T) -> U): Result<E, U> = when (this) {
        is Success -> success(transform(value))
        is Failure -> Failure(errors, null)
    }

    inline fun <O> mapErrors(transform: (List<E>) -> List<@UnsafeVariance O>): Result<O, T> = when (this) {
        is Success -> this
        is Failure -> Failure(transform(errors), value)
    }

    inline fun <O> mapError(transform: (List<E>) -> O): Result<O, T> = when (this) {
        is Success -> this
        is Failure -> Failure(listOf(transform(errors)), value)
    }

    @Suppress("UNCHECKED_CAST")
    inline fun <U> flatMap(transform: (T) -> Result<@UnsafeVariance E, U>): Result<E, U> = when (this) {
        is Success -> transform(value)
        is Failure -> this as Result<E, U>
    }

    inline fun must(predicate: (T) -> Boolean, error: () -> @UnsafeVariance E): Result<E, T> = when (this) {
        is Success -> if (predicate(value)) this else failure(error(), value)
        is Failure -> {
            return this
        }
    }

    inline fun must(condition: Boolean, error: () -> @UnsafeVariance E): Result<E, T> = when (this) {
        is Success -> if (condition) this else failure(error(), value)
        is Failure -> {
            return this
        }
    }

    inline fun mustNot(predicate: (T) -> Boolean, error: () -> @UnsafeVariance E): Result<E, T> = when (this) {
        is Success -> if (!predicate(value)) this else failure(error(), value)
        is Failure -> {
            return this
        }
    }

    inline fun mustNot(condition: Boolean, error: () -> @UnsafeVariance E): Result<E, T> = when (this) {
        is Success -> if (!condition) this else failure(error(), value)
        is Failure -> {
            return this
        }
    }

    // --- Consumo ---

    inline fun <R> fold(onFailure: (List<E>) -> R, onSuccess: (T) -> R): R = when (this) {
        is Success -> onSuccess(value)
        is Failure -> onFailure(errors)
    }

    inline fun getOrElseThrow(onFailure: (List<E>) -> Throwable): T = when (this) {
        is Success -> value
        is Failure -> throw onFailure(errors)
    }
}

data class Success<out T>(val value: T) : Result<Nothing, T>()

data class Failure<out E, out T>(val errors: List<E>, val value: T?) : Result<E, T>()

// --- Extensiones de flujo ---
inline fun <E, T> Result<E, T>.onSuccess(action: (T) -> Unit): Result<E, T> {
    if (this is Success) action(value)
    return this
}

inline fun <E, T> Result<E, T>.onFailure(action: (List<E>) -> Unit): Result<E, T> {
    if (this is Failure) action(errors)
    return this
}

inline fun <E, EA : E, EB : E, A, B, C> Result<EA, A>.combineWith(
    other: Result<EB, B>,
    transform: (A, B) -> C
): Result<E, C> = when (this) {
    is Success -> when (other) {
        is Success -> Result.success(transform(value, other.value))
        is Failure -> Failure(other.errors, null)
    }

    is Failure -> when (other) {
        is Success -> Failure(errors, null)
        is Failure -> Failure(errors + other.errors, null)
    }
}
