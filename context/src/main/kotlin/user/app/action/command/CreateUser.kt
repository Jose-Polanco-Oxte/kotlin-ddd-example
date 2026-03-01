package user.app.action.command

import shared.app.Command

data class CreateUser(
    val firstName: String,
    val lastName: String,
    val age: Int
) : Command