package user.app.handler.command

import shared.app.CommandHandler
import shared.app.EventBus
import shared.domain.Result
import shared.domain.combineWith
import user.app.action.command.CreateUser
import user.app.error.UserAppError
import user.domain.User
import user.domain.UserRepository
import user.domain.vo.Age
import user.domain.vo.Name
import user.domain.vo.UserId

class CreateUserHandler(
    private val userRepository: UserRepository,
    private val eventBus: EventBus
) : CommandHandler<CreateUser, UserId> {
    override suspend fun execute(input: CreateUser): Result<UserAppError, UserId> {
        return Name.create(input.firstName, input.lastName)
            .combineWith(Age.create(input.age)) { name, age ->
                User.create(
                    name = name,
                    age = age
                )
            }
            .mapError { errors -> UserAppError.InvalidUserData(errors) }
            .map { user ->
                userRepository.save(user)
                eventBus.publish(user.pullEvents())
                user.id
            }
    }
}