package shared.app

import shared.domain.DomainEvent

interface EventBus {
    suspend fun publish(event: List<DomainEvent>)
}