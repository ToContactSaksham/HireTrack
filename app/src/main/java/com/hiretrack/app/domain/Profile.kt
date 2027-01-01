package com.hiretrack.app.domain

// Every property has a default, so Gson can read files written by older versions.

/** One job or one qualification. */
data class Entry(
    val title: String = "",
    val organization: String = "",
    val period: String = "",
    val description: String = ""
)

data class Attachment(val fileName: String = "", val displayName: String = "")

data class Profile(
    val headline: String = "",
    val about: String = "",
    val skills: List<String> = emptyList(),
    val experience: List<Entry> = emptyList(),
    val education: List<Entry> = emptyList(),
    val resume: Attachment? = null,
    val video: Attachment? = null
) {
    val completeness: Int
        get() {
            val parts = listOf(
                headline.isNotBlank(), about.isNotBlank(), skills.isNotEmpty(), experience.isNotEmpty(),
                education.isNotEmpty(), resume != null, video != null
            )
            return parts.count { it } * 100 / parts.size
        }
}

const val MAX_VIDEO_MS = 120_000L

/** Cameras often run a fraction of a second over the limit, so allow one second. */
fun isAllowedVideoLength(durationMs: Long): Boolean = durationMs in 1..(MAX_VIDEO_MS + 1_000)

fun Profile.asText(name: String, email: String): String = buildString {
    appendLine(name)
    if (headline.isNotBlank()) appendLine(headline)
    appendLine(email)
    if (about.isNotBlank()) appendLine("\n$about")
    if (skills.isNotEmpty()) appendLine("\nSKILLS\n" + skills.joinToString(", "))
    fun section(title: String, entries: List<Entry>) {
        if (entries.isEmpty()) return
        appendLine("\n$title")
        entries.forEach { e ->
            appendLine(listOf(e.title, e.organization, e.period).filter { it.isNotBlank() }.joinToString(" | "))
            if (e.description.isNotBlank()) appendLine(e.description)
        }
    }
    section("EXPERIENCE", experience)
    section("EDUCATION", education)
}.trim()
