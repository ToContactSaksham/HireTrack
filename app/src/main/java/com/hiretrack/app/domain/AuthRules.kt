package com.hiretrack.app.domain

data class AuthErrors(
    val name: FieldError? = null,
    val email: FieldError? = null,
    val password: FieldError? = null,
    val confirm: FieldError? = null
) {
    val isValid: Boolean get() = name == null && email == null && password == null && confirm == null
}

fun validateAuth(
    registering: Boolean,
    name: String,
    email: String,
    password: String,
    confirm: String
) = AuthErrors(
    name = if (registering && name.isBlank()) FieldError.REQUIRED else null,
    email = if (email.isBlank()) FieldError.REQUIRED else Validator.validate("-", "-", email, "").email,
    password = when {
        password.isEmpty() -> FieldError.REQUIRED
        registering && (password.length < 8 || password.none { it.isDigit() } || password.none { it.isLetter() }) ->
            FieldError.WEAK_PASSWORD
        else -> null
    },
    confirm = if (registering && confirm != password) FieldError.MISMATCH else null
)
