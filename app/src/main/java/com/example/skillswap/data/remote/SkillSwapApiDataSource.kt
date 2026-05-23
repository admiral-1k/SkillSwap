package com.example.skillswap.data.remote

import android.content.Context
import com.example.skillswap.data.SkillSwapRepository

class SkillSwapApiDataSource(
    context: Context,
    private val repository: SkillSwapRepository = SkillSwapRepository(context)
) {
    suspend fun loadSkills() = repository.skills()
    suspend fun loadCategories() = repository.categories()
    suspend fun loadRequests() = repository.requests()
    suspend fun requestSkill(skill: com.example.skillswap.data.Skill, message: String) =
        repository.createExchangeRequest(skill, message)
}
