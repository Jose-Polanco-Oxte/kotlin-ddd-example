package user.domain.vo

import shared.domain.DomainId
import java.util.*

@JvmInline
value class UserId private constructor(override val value: UUID) : DomainId<UUID> {
    override fun toString(): String = value.toString()

    companion object {
        fun generate(): UserId = UserId(UUID.randomUUID())
        fun load(value: UUID): UserId = UserId(value)
    }
}