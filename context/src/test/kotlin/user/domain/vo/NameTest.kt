package user.domain.vo

import io.kotest.assertions.throwables.shouldThrow
import io.kotest.core.spec.style.BehaviorSpec
import io.kotest.matchers.shouldBe
import io.kotest.matchers.shouldNotBe
import shared.domain.DataCorruption
import user.domain.NameError
import user.domain.utils.calculateInternalHash
import user.domain.utils.shouldBeFailure
import user.domain.utils.shouldBeSuccess

class NameTest : BehaviorSpec({
    given("a Name value object") {
        `when`("providing valid data") {
            val firstName = "John"
            val lastName = "Doe"
            then("on creation should return a valid Name instance") {
                Name.create(firstName, lastName).shouldBeSuccess { name ->
                    name.firstName shouldBe firstName
                    name.lastName shouldBe lastName
                    name.fullName shouldBe "$firstName $lastName"
                }
            }
            then("on load should return a valid Name instance") {
                val name = Name.load(firstName, lastName)
                name.firstName shouldBe firstName
                name.lastName shouldBe lastName
                name.fullName shouldBe "$firstName $lastName"
            }
        }
        `when`("providing invalid data") {
            // 1: first name, 2: last name, 3: expected error
            listOf(
                Triple("John3", "Doe", NameError.FirstNameHasDigits),
                Triple("John", "Doe4", NameError.LastNameHasDigits),
                Triple(" John", "Doe", NameError.FirstNameStartWithSpaces),
                Triple("John", " Doe", NameError.LastNameStartWithSpaces),
                Triple("John ", "Doe", NameError.FirstNameEndWithSpaces),
                Triple("John", "Doe ", NameError.LastNameEndWithSpaces),
                Triple("", "Doe", NameError.FirstNameEmpty),
                Triple("John", "   ", NameError.LastNameEmpty)
            ).forEach { (firstName, lastName, expectedError) ->
                then("on creation should fail with ${expectedError::class.simpleName} for input: '$firstName', '$lastName'") {
                    Name.create(firstName, lastName).shouldBeFailure(expectedError)
                }
                then("on creation should throw a DataCorruption exception for input: '$firstName', '$lastName'") {
                    shouldThrow<DataCorruption> {
                        Name.load(firstName, lastName)
                    }
                }
            }
        }
        `when`("providing a valid Name instance") {
            val firstName = "John"
            val lastName = "Doe"
            var name: Name = Name.load(firstName, lastName)
            then("should have a consistent toString representation") {
                name.toString() shouldBe "Name(firstName=$firstName, lastName=$lastName)"
            }
            then("should have a consistent hashCode implementation") {
                name.hashCode() shouldBe calculateInternalHash(firstName, lastName)
            }
            then("Two Name instances with the same first and last name should be considered equal") {
                val name1 = Name.load(firstName, lastName)
                val name2 = Name.load(firstName, lastName)
                name1 shouldBe name2
            }
            then("Two Name instances with different first or last names should not be considered equal") {
                val name1 = Name.load(firstName, lastName)
                val name2 = Name.load("Jane", "Smith")
                name1 shouldNotBe name2
            }
        }
    }
})

