package com.booker.domain.model

enum class ImportError {
    UNSUPPORTED_FORMAT,
    UNREADABLE,
    PASSWORD_PROTECTED,
    NOT_ENOUGH_SPACE,
    NOT_SIGNED_IN,
    UNKNOWN,
}

class ImportException(
    val error: ImportError,
    cause: Throwable? = null,
) : Exception(error.name, cause)

fun Throwable.toImportError(): ImportError = (this as? ImportException)?.error ?: ImportError.UNKNOWN
