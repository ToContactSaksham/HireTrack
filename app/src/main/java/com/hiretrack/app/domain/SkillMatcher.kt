package com.hiretrack.app.domain

data class RankedJob(val job: RemoteJob, val matched: List<String>)

fun parseSkills(text: String): List<String> =
    text.split(',', '\n').map { it.trim() }.filter { it.isNotEmpty() }.distinctBy { it.lowercase() }

/** Whole-word matching, so "Java" does not match "JavaScript" and "C" does not match "C++". */
fun matchedSkills(job: RemoteJob, skills: List<String>): List<String> {
    val text = (listOf(job.title, job.description.replace(Regex("<[^>]*>"), " ")) + job.tags).joinToString(" ")
    return skills.filter { skill ->
        Regex(
            "(?<![A-Za-z0-9+#])${Regex.escape(skill)}(?![A-Za-z0-9+#])",
            RegexOption.IGNORE_CASE
        ).containsMatchIn(text)
    }
}
