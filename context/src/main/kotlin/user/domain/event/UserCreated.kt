package user.domain.event

import shared.domain.DomainEvent

data class UserCreated(
    override val aggregateId: String,
    val name: String,
    val age: Int
) : DomainEvent