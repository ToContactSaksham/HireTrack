package com.hiretrack.app.data.remote

import com.google.gson.annotations.SerializedName
import com.hiretrack.app.domain.RemoteJob

// Every field is nullable because Gson ignores Kotlin's null-safety.
data class JobResponseDto(val data: List<JobDto>?, val links: LinksDto?)

data class LinksDto(val next: String?)

data class JobDto(
    val slug: String?,
    val title: String?,
    @SerializedName("company_name") val companyName: String?,
    val location: String?,
    val url: String?,
    val remote: Boolean?,
    val tags: List<String>?,
    val description: String?
) {
    /** Returns null for entries that are too incomplete to show. */
    fun toDomain(): RemoteJob? {
        return RemoteJob(
            slug = slug?.takeIf { it.isNotBlank() } ?: return null,
            title = title?.takeIf { it.isNotBlank() } ?: return null,
            company = companyName.orEmpty(),
            location = location.orEmpty(),
            url = url.orEmpty(),
            remote = remote ?: false,
            tags = tags.orEmpty(),
            description = description.orEmpty()
        )
    }
}
