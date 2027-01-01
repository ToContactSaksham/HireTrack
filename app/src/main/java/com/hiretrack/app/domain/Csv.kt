package com.hiretrack.app.domain

import com.hiretrack.app.data.local.JobApplication

fun List<JobApplication>.toCsv(): String {
    val header = listOf("Company", "Role", "Status", "Location", "Link", "Email", "Notes")
    val rows = map {
        listOf(it.company, it.role, it.status.name, it.location, it.jobUrl, it.recruiterEmail, it.notes)
    }
    return (listOf(header) + rows).joinToString("\r\n") { row -> row.joinToString(",", transform = ::cell) }
}

private fun cell(value: String): String {
    // A leading =, +, - or @ would be run as a formula by spreadsheet apps.
    val safe = if (value.isNotEmpty() && value[0] in "=+-@") "'$value" else value
    return "\"" + safe.replace("\"", "\"\"") + "\""
}
