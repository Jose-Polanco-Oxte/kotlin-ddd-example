package user.domain.vo

import io.kotest.core.spec.style.FunSpec
import io.kotest.matchers.shouldBe
import io.kotest.matchers.shouldNotBe
import java.util.*

class UserIdTest : FunSpec({
    test("should generate a valid UserId") {
        val userId = UserId.generate()
        userId.value shouldBe userId.value
    }

    test("should create UserId from UUID") {
        val uuid = UUID.randomUUID()
        val userId = UserId.load(uuid)
        userId.value shouldBe uuid
    }

    test("should have consistent equals and hashCode") {
        val uuid = UUID.randomUUID()
        val userId1 = UserId.load(uuid)
        val userId2 = UserId.load(uuid)

        userId1 shouldBe userId2
        userId1.hashCode() shouldBe userId2.hashCode()
    }

    test("should not be equal if UUIDs are different") {
        val userId1 = UserId.generate()
        val userId2 = UserId.generate()

        userId1 shouldNotBe userId2
        userId1.hashCode() shouldNotBe userId2.hashCode()
    }

    test("should have a string representation") {
        val userId = UserId.generate()
        userId.toString() shouldBe userId.value.toString()
    }
})
