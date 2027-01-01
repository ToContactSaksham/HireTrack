package com.hiretrack.app.domain

enum class FieldError { REQUIRED, INVALID_EMAIL, INVALID_URL, WEAK_PASSWORD, MISMATCH }

data class FormErrors(
    val company: FieldError? = null,
    val role: FieldError? = null,
    val email: FieldError? = null,
    val url: FieldError? = null
) {
    val isValid: Boolean get() = company == null && role == null && email == null && url == null
}

object Validator {
    private val EMAIL = Regex("^[A-Za-z0-9._%+-]+@[A-Za-z0-9.-]+\\.[A-Za-z]{2,}$")
    private val URL = Regex("^https?://\\S+$", RegexOption.IGNORE_CASE)

    fun isWebUrl(value: String): Boolean = URL.matches(value.trim())

    fun validate(company: String, role: String, email: String, url: String) = FormErrors(
        company = if (company.isBlank()) FieldError.REQUIRED else null,
        role = if (role.isBlank()) FieldError.REQUIRED else null,
        email = if (email.isNotBlank() && !EMAIL.matches(email.trim())) FieldError.INVALID_EMAIL else null,
        url = if (url.isNotBlank() && !isWebUrl(url)) FieldError.INVALID_URL else null
    )
}
