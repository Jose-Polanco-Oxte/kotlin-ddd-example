package user.app.data

import java.util.*

data class UserInfoProjection(
    val id: UUID,
    val firstName: String,
    val lastName: String,
    val age: Int
)
