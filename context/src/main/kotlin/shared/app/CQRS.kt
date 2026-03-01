package shared.app

import shared.domain.DomainId
import shared.domain.Result
import shared.domain.SemanticError

interface Command
interface Query

interface Handler<in C, out R> {
    suspend fun execute(input: C): R
}

interface SimpleHandler<in C : Command> : Handler<C, Result<SemanticError, Unit>>
interface CommandHandler<in C : Command, out ID : DomainId<*>> : Handler<C, Result<SemanticError, ID>>
interface QueryHandler<in Q : Query, out R> : Handler<Q, Result<SemanticError, R>>

interface CommandBus {
    suspend fun <C : Command, R> dispatch(command: C): Result<SemanticError, R>
}

interface QueryBus {
    suspend fun <Q : Query, R> dispatch(query: Q): R
}
