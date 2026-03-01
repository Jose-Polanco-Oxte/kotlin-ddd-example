package user.domain.vo

import io.kotest.assertions.throwables.shouldThrow
import io.kotest.core.spec.style.BehaviorSpec
import io.kotest.matchers.shouldBe
import io.kotest.matchers.shouldNotBe
import shared.domain.DataCorruption
import user.domain.AgeError
import user.domain.utils.shouldBeFailure
import user.domain.utils.shouldBeSuccess

class AgeTest : BehaviorSpec({
    given("a Age value object") {
        `when`("providing valid data") {
            val ageValue = 30
            then("on creation should return a valid Age instance") {
                Age.create(ageValue).shouldBeSuccess { age ->
                    age.value shouldBe ageValue
                }
            }
            then("on load should return a valid Age instance") {
                val age = Age.load(ageValue)
                age.value shouldBe ageValue
            }
        }
        `when`("providing invalid data") {
            // 1: age value, 2: expected error
            listOf(
                Pair(-1, AgeError.Negative),
                Pair(0, AgeError.Zero)
            ).forEach { (ageValue, expectedError) ->
                then("on creation should fail with ${expectedError::class.simpleName} for input: $ageValue") {
                    Age.create(ageValue).shouldBeFailure(expectedError)
                }
                then("on load should throw a DataCorruption exception for input: $ageValue") {
                    shouldThrow<DataCorruption> {
                        Age.load(ageValue)
                    }
                }
            }
        }
        `when`("providing a valid Age instance") {
            val ageValue = 30
            var age: Age = Age.load(ageValue)
            then("should have a consistent toString representation") {
                age.toString() shouldBe "Age(value=$ageValue)"
            }
            then("should have a consistent hashCode implementation") {
                age.hashCode() shouldBe ageValue.hashCode()
            }
            then("Two Age instances with the same value should be considered equal") {
                val age1 = Age.load(ageValue)
                val age2 = Age.load(ageValue)
                age1 shouldBe age2
            }
            then("Two Age instances with different values should not be considered equal") {
                val age1 = Age.load(ageValue)
                val age2 = Age.load(ageValue + 1)
                age1 shouldNotBe age2
            }
        }
    }
})
