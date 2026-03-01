package user.domain.vo

import shared.domain.*
import user.domain.NameError

@ConsistentCopyVisibility
data class Name private constructor(val firstName: String, val lastName: String) {

    val fullName: String get() = "$firstName $lastName"

    companion object {
        fun create(firstName: String, lastName: String): Result<NameError, Name> {
            return validate(firstName, Field.FirstName)
                .combine(validate(lastName, Field.LastName)) { validFirstName, validLastName ->
                    Name(validFirstName, validLastName)
                }
        }

        fun load(firstName: String, lastName: String): Name {
            return create(firstName, lastName).getOrElseThrow { DataCorruption() }
        }

        private fun validate(value: String, fieldName: Field): Result<NameError, String> {
            return Result.check<NameError, String>(value)
                .mustNot(::isEmpty) {
                    if (fieldName == Field.FirstName) NameError.FirstNameEmpty
                    else NameError.LastNameEmpty
                }
                .mustNot(::hasDigits) {
                    if (fieldName == Field.FirstName) NameError.FirstNameHasDigits
                    else NameError.LastNameHasDigits
                }
                .mustNot(::startsWithSpaces) {
                    if (fieldName == Field.FirstName) NameError.FirstNameStartWithSpaces
                    else NameError.LastNameStartWithSpaces
                }
                .mustNot(::endsWithSpaces) {
                    if (fieldName == Field.FirstName) NameError.FirstNameEndWithSpaces
                    else NameError.LastNameEndWithSpaces
                }
        }

        private enum class Field { FirstName, LastName }
    }
}