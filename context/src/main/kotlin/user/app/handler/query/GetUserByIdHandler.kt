package user.app.handler.query

import shared.app.QueryHandler
import shared.domain.Result
import user.app.action.query.GetUserById
import user.app.data.UserInfoProjection
import user.app.error.UserAppError
import user.app.repository.UserOnlyReadRepository

class GetUserByIdHandler(
    private val userOnlyReadRepository: UserOnlyReadRepository
) : QueryHandler<GetUserById, UserInfoProjection> {
    override suspend fun execute(input: GetUserById): Result<UserAppError, UserInfoProjection> {
        return userOnlyReadRepository.findById(input.id)?.let { Result.success(it) }
            ?: Result.failure(UserAppError.UserNotFound(input.id))
    }
}