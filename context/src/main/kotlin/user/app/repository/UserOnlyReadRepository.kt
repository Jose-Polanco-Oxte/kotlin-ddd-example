package user.app.repository

import user.app.data.UserInfoProjection
import java.util.*

interface UserOnlyReadRepository {
    suspend fun findById(id: UUID): UserInfoProjection?
}