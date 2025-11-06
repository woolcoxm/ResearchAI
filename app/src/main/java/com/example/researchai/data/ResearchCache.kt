package com.example.researchai.data

import com.example.researchai.data.model.ResearchReport
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class ResearchCache @Inject constructor() {

    private val cache = mutableMapOf<String, ResearchReport>()

    fun get(query: String): ResearchReport? {
        return cache[query.lowercase().trim()]
    }

    fun put(query: String, report: ResearchReport) {
        cache[query.lowercase().trim()] = report
    }

    fun getAll(): List<Pair<String, ResearchReport>> {
        return cache.toList()
    }

    fun clear() {
        cache.clear()
    }
}
