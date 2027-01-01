package com.hiretrack.app.domain

data class RemoteJob(
    val slug: String,
    val title: String,
    val company: String,
    val location: String,
    val url: String,
    val remote: Boolean,
    val tags: List<String>,
    /** HTML from the feed. */
    val description: String = ""
)
