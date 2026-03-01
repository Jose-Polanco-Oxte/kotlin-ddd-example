package user.app.handler.query

import io.kotest.core.spec.style.FunSpec
import io.kotest.matchers.shouldBe
import io.kotest.matchers.shouldNotBe
import user.app.action.query.GetUserById
import user.app.error.UserAppError
import user.app.handler.command.FakeUserOnlyReadRepository
import user.app.handler.command.FakeUserRepository
import user.domain.User
import user.domain.utils.shouldBeFailure
import user.domain.utils.shouldBeSuccess
import user.domain.vo.Age
import user.domain.vo.Name
import user.domain.vo.UserId

class GetUserByIdHandlerTest : FunSpec({
    val userRepository = FakeUserRepository()
    val userOnlyReadRepository = FakeUserOnlyReadRepository()
    GetUserByIdHandler(userOnlyReadRepository)

    beforeTest {
        userRepository.clear()
    }

    test("should return user info when user exists") {
        // Create a user and save it to the repository
        val userId = UserId.generate()
        val user = User.load(userId, Name.load("John", "Doe"), Age.load(30))
        userRepository.save(user)

        val query = GetUserById(userId.value)
        // Execute the handler to get user info
        val handler = GetUserByIdHandler(userOnlyReadRepository)
        val response = handler.execute(query)
        response.shouldBeSuccess {
            it shouldNotBe null
            it.id shouldBe userId.value
            it.firstName shouldBe "John"
            it.lastName shouldBe "Doe"
            it.age shouldBe 30
        }
    }

    test("should throw an exception when user does not exist") {
        val nonExistentUserId = UserId.generate()
        val query = GetUserById(nonExistentUserId.value)
        val handler = GetUserByIdHandler(userOnlyReadRepository)
        val result = handler.execute(query)
        result.shouldBeFailure(UserAppError.UserNotFound(nonExistentUserId.value))
    }
})
