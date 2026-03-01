package shared.domain

import io.kotest.core.spec.style.BehaviorSpec
import io.kotest.matchers.shouldBe
import io.kotest.matchers.shouldNotBe
import user.domain.utils.TestId

class AggregateTest : BehaviorSpec({
    class TestAggregateRoot(id: TestId) : AggregateRoot<TestId>(id) {
        fun publicAddEvent(event: DomainEvent) {
            super.addEvent(event)
        }
    }
    given("a concrete implementation of Aggregate") {
        `when`("creating an instance") {
            val id = TestId.generate()
            val aggregate = TestAggregateRoot(id)
            then("should have the correct id") {
                aggregate.id shouldBe id
            }
        }
        `when`("pulling events") {
            val id = TestId.generate()
            val aggregate = TestAggregateRoot(id)
            val event1 = object : DomainEvent {
                override val aggregateId: String
                    get() = id.toString()
            }
            val event2 = object : DomainEvent {
                override val aggregateId: String
                    get() = id.toString()
            }
            aggregate.publicAddEvent(event1)
            aggregate.publicAddEvent(event2)
            then("should return the added events and clear the event list") {
                aggregate.pullEvents() shouldBe listOf(event1, event2)
                aggregate.pullEvents() shouldBe emptyList()
            }
        }
        `when`("comparing two instances with the same id") {
            val id = TestId.generate()
            val aggregate1 = TestAggregateRoot(id)
            val aggregate2 = TestAggregateRoot(id)
            then("should be considered equal") {
                aggregate1 shouldBe aggregate2
            }
        }
        `when`("comparing two instances with different ids") {
            val aggregate1 = TestAggregateRoot(TestId.generate())
            val aggregate2 = TestAggregateRoot(TestId.generate())
            then("should not be considered equal") {
                aggregate1 shouldNotBe aggregate2
            }
        }
        `when`("checking hash codes") {
            val id = TestId.generate()
            val aggregate1 = TestAggregateRoot(id)
            val aggregate2 = TestAggregateRoot(id)
            then("should have the same hash code") {
                aggregate1.hashCode() shouldBe aggregate2.hashCode()
            }
        }
    }
})
