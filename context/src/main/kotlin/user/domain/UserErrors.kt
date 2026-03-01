package user.domain

import shared.domain.SemanticError

sealed interface NameError : UserError {
    data object FirstNameHasDigits : NameError
    data object LastNameHasDigits : NameError
    data object FirstNameStartWithSpaces : NameError
    data object LastNameStartWithSpaces : NameError
    data object FirstNameEndWithSpaces : NameError
    data object LastNameEndWithSpaces : NameError
    data object FirstNameEmpty : NameError
    data object LastNameEmpty : NameError
}

sealed interface AgeError : UserError {
    data object Negative : AgeError
    data object Zero : AgeError
}

sealed interface UserError : SemanticError