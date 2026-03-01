package shared.domain

fun isEmpty(value: String) = value.isBlank()
fun hasDigits(value: String) = value.any { it.isDigit() }
fun startsWithSpaces(value: String) = value.startsWith(" ")
fun endsWithSpaces(value: String) = value.endsWith(" ")