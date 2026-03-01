package user.app.handler.command

import shared.app.EventBus
import shared.domain.DomainEvent
import user.app.data.UserInfoProjection
import user.app.repository.UserOnlyReadRepository
import user.domain.User
import user.domain.UserRepository
import user.domain.vo.UserId
import java.util.*


class FakeUserRepository : UserRepository {
    companion object {
        val users = mutableMapOf<UserId, User>()
    }

    fun clear() {
        users.clear()
    }

    override suspend fun save(user: User) {
        users[user.id] = user
    }

    override suspend fun findById(id: UserId): User? {
        return users[id]
    }
}

class FakeUserOnlyReadRepository : UserOnlyReadRepository {
    private val repo = FakeUserRepository()

    override suspend fun findById(id: UUID): UserInfoProjection? {
        val user = repo.findById(UserId.load(id)) ?: return null
        return UserInfoProjection(
            id = user.id.value,
            firstName = user.name.firstName,
            lastName = user.name.lastName,
            age = user.age.value
        )
    }
}

class FakeEventBus : EventBus {

    override suspend fun publish(event: List<DomainEvent>) {
        println("Event published: $event")
    }
}