package com.hiretrack.app.domain

import com.hiretrack.app.data.local.JobApplication

data class MergePlan(val inserts: List<JobApplication>, val updates: List<JobApplication>)

/**
 * Decides what a cloud restore should change. Records are matched by [JobApplication.uid];
 * the newer copy wins, and local-only records are never touched.
 */
fun planMerge(local: List<JobApplication>, cloud: List<JobApplication>): MergePlan {
    val byUid = local.associateBy { it.uid }
    val slugs = local.mapNotNull { it.remoteSlug }.toMutableSet()
    val inserts = mutableListOf<JobApplication>()
    val updates = mutableListOf<JobApplication>()
    for (remote in cloud) {
        val mine = byUid[remote.uid]
        if (mine == null) {
            val slug = remote.remoteSlug
            if (slug == null || slugs.add(slug)) inserts += remote.copy(id = 0)
        } else if (remote.updatedAt > mine.updatedAt) {
            updates += remote.copy(id = mine.id)
        }
    }
    return MergePlan(inserts, updates)
}
