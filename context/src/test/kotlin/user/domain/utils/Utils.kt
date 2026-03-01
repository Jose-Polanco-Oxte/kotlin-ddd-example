package user.domain.utils

import shared.domain.DomainId
import java.util.*

@JvmInline
value class TestId private constructor(override val value: String) : DomainId<String> {
    companion object {
        fun generate(): TestId = TestId(UUID.randomUUID().toString())
    }
}

fun calculateInternalHash(vararg values: Any): Int {
    return values.fold(0) { acc, value ->
        31 * acc + value.hashCode()
    }
}