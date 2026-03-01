package user.app.error

import shared.domain.SemanticError
import user.domain.UserError
import java.util.*

sealed interface UserAppError : SemanticError {
    data class UserNotFound(val id: UUID) : UserAppError
    data class InvalidUserData(val errors: Set<UserError>) : UserAppError {
        constructor(errors: List<UserError>) : this(errors.toSet())
        constructor(vararg errors: UserError) : this(errors.toSet())
    }
}