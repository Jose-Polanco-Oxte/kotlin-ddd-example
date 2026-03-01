package user.domain

import shared.domain.AggregateRoot
import user.domain.event.UserCreated
import user.domain.vo.Age
import user.domain.vo.Name
import user.domain.vo.UserId

class User private constructor(
    id: UserId,
    name: Name,
    age: Age
) : AggregateRoot<UserId>(id) {

    var name: Name = name
        private set
    var age: Age = age
        private set

    companion object {
        fun create(name: Name, age: Age): User {
            return User(UserId.generate(), name, age).apply {
                addEvent(UserCreated(id.toString(), name.fullName, age.value))
            }
        }

        fun load(id: UserId, name: Name, age: Age) = User(id, name, age)
    }

    fun changeName(name: Name) {
        this.name = name
    }

    fun changeAge(age: Age) {
        this.age = age
    }

    override fun toString() = "User(id=$id, name=$name, age=$age)"
}
