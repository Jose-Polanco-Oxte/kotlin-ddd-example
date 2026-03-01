package shared.domain

abstract class AggregateRoot<ID : DomainId<*>> protected constructor(val id: ID) {
    private val events: MutableList<DomainEvent> = mutableListOf()

    protected fun addEvent(event: DomainEvent) {
        events.add(event)
    }

    fun pullEvents(): List<DomainEvent> {
        val inmutableEvents = events.toList()
        events.clear()
        return inmutableEvents
    }

    override fun equals(other: Any?): Boolean {
        if (this === other) return true
        if (other !is AggregateRoot<*>) return false

        if (id != other.id) return false

        return true
    }

    override fun hashCode(): Int {
        return id.hashCode()
    }
}
