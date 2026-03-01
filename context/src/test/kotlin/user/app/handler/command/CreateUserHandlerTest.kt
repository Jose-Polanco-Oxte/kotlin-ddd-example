package user.app.handler.command

import io.kotest.core.spec.style.FunSpec
import io.kotest.matchers.shouldBe
import io.kotest.matchers.shouldNotBe
import user.app.action.command.CreateUser
import user.app.error.UserAppError
import user.domain.AgeError
import user.domain.NameError
import user.domain.utils.shouldBeFailure
import user.domain.utils.shouldBeSuccess

class CreateUserHandlerTest : FunSpec({
    val userRepository = FakeUserRepository()
    val eventBus = FakeEventBus()
    var handler = CreateUserHandler(userRepository, eventBus)

    beforeTest {
        handler = CreateUserHandler(userRepository, eventBus)
    }

    test("should create user successfully") {
        val firstName = "John"
        val lastName = "Doe"
        val age = 30
        val command = CreateUser(
            firstName = firstName,
            lastName = lastName,
            age = age
        )
        val result = handler.execute(command)
        result.shouldBeSuccess {
            it shouldNotBe null
            val savedUser = userRepository.findById(it)
            savedUser shouldNotBe null
            savedUser?.name?.firstName shouldBe firstName
            savedUser?.name?.lastName shouldBe lastName
            savedUser?.age?.value shouldBe age
        }
    }

    test("should fail to create user with invalid age") {
        val command = CreateUser(
            firstName = "John",
            lastName = "Doe",
            age = -1
        )
        val result = handler.execute(command)
        result.shouldBeFailure(UserAppError.InvalidUserData(AgeError.Negative))
    }

    test("Should fail to create user with multiple errors") {
        val command = CreateUser(
            firstName = "",
            lastName = "",
            age = 0
        )
        val result = handler.execute(command)
        result.shouldBeFailure(
            UserAppError.InvalidUserData(
                AgeError.Zero,
                NameError.FirstNameEmpty,
                NameError.LastNameEmpty
            )
        )
    }
})
