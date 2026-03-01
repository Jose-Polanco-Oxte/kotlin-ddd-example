package user.domain.utils

import io.kotest.assertions.fail
import io.kotest.matchers.collections.shouldContainExactlyInAnyOrder
import shared.domain.Result

inline fun <E, T> Result<E, T>.shouldBeSuccess(block: (T) -> Unit) {
    this.fold(
        onFailure = { fail("should be success but got failure: ${it.joinToString()}") },
        onSuccess = block
    )
}

fun <E, T> Result<E, T>.shouldBeFailure(vararg expectedErrors: E) {
    this.fold(
        onFailure = { it shouldContainExactlyInAnyOrder expectedErrors.toList() },
        onSuccess = { fail("should be failure but got success: $it") }
    )
}