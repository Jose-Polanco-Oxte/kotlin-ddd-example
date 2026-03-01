package user.domain.vo

import shared.domain.DataCorruption
import shared.domain.Result
import user.domain.AgeError

@JvmInline
value class Age private constructor(val value: Int) {

    companion object {
        fun create(age: Int): Result<AgeError, Age> {
            return Result.check<AgeError, Int>(age)
                .mustNot(age < 0) { AgeError.Negative }
                .mustNot(age == 0) { AgeError.Zero }
                .map { Age(it) }
        }

        fun load(age: Int): Age {
            return create(age).getOrElseThrow { DataCorruption() }
        }
    }
}