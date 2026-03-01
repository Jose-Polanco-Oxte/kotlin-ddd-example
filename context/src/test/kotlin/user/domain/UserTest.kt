package user.domain

import io.kotest.core.spec.style.BehaviorSpec
import io.kotest.matchers.shouldBe
import user.domain.event.UserCreated
import user.domain.vo.Age
import user.domain.vo.Name
import user.domain.vo.UserId

class UserTest : BehaviorSpec({
    given("a User aggregate") {
        `when`("providing valid value objects") {
            val name = Name.load("John", "Doe")
            val age = Age.load(30)
            then("on creation should return a valid User instance") {
                val user = User.create(name, age)
                user.name shouldBe name
                user.age shouldBe age
                user.pullEvents() shouldBe listOf(UserCreated(user.id.toString(), name.fullName, age.value))
                user.pullEvents() shouldBe emptyList()
                user.toString() shouldBe "User(id=${user.id}, name=$name, age=$age)"
                user.hashCode() shouldBe user.id.hashCode()
            }
            then("on load should return a valid User instance") {
                val id = UserId.generate()
                val user = User.load(id, name, age)
                user.id shouldBe id
                user.name shouldBe name
                user.age shouldBe age
                user.pullEvents() shouldBe emptyList()
                user.toString() shouldBe "User(id=$id, name=$name, age=$age)"
                user.hashCode() shouldBe user.id.hashCode()
            }
        }
        `when`("providing a valid User instance") {
            var user: User = User.create(Name.load("John", "Doe"), Age.load(30))
            beforeEach {
                user = User.create(Name.load("John", "Doe"), Age.load(30))
            }
            then("should allow changing the name") {
                val newName = Name.load("Jane", "Smith")
                user.changeName(newName)
                user.name shouldBe newName
            }
            then("should allow changing the age") {
                val newAge = Age.load(25)
                user.changeAge(newAge)
                user.age shouldBe newAge
            }
        }
    }
})
