package shared.domain

import java.util.*
import kotlin.time.Clock
import kotlin.time.Instant

interface DomainEvent {
    val id: UUID get() = UUID.randomUUID()
    val aggregateId: String
    val occurredAt: Instant get() = Clock.System.now()
}