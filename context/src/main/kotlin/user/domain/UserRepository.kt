package user.domain

import user.domain.vo.UserId

interface UserRepository {
    suspend fun save(user: User)
    suspend fun findById(id: UserId): User?
}