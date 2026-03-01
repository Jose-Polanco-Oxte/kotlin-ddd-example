package user.app.action.query

import shared.app.Query
import java.util.*

data class GetUserById(val id: UUID) : Query
