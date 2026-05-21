package com.example.skillswap.domain.repository

import com.example.skillswap.data.ExchangeRequest
import com.example.skillswap.data.ChatMessage
import com.example.skillswap.data.LearningProgress
import com.example.skillswap.data.LearningSession
import com.example.skillswap.data.NotificationItem
import com.example.skillswap.data.Review
import com.example.skillswap.data.Skill
import com.example.skillswap.data.SkillCategory
import com.example.skillswap.data.SkillMatch
import com.example.skillswap.data.SkillParticipant
import com.example.skillswap.data.SkillSwapUser

interface SkillSwapRepositoryContract {
    suspend fun login(email: String, password: String): SkillSwapUser
    suspend fun register(fullName: String, email: String, password: String): SkillSwapUser
    suspend fun forgotPassword(email: String): String
    suspend fun resetPassword(token: String, password: String): String
    suspend fun changePassword(currentPassword: String, newPassword: String, confirmPassword: String): String
    suspend fun me(): SkillSwapUser
    fun restoreToken(): String
    fun clearToken()
    suspend fun skills(): List<Skill>
    suspend fun categories(): List<SkillCategory>
    suspend fun requests(): List<ExchangeRequest>
    suspend fun sessions(): List<LearningSession>
    suspend fun progress(): List<LearningProgress>
    suspend fun participants(skillId: String): List<SkillParticipant>
    suspend fun badges(): List<String>
    suspend fun matches(): List<SkillMatch>
    suspend fun recommendations(): List<SkillMatch>
    suspend fun createSkill(skill: Skill): Skill
    suspend fun updateSkill(skill: Skill): Skill
    suspend fun deleteSkill(skillId: String)
    suspend fun createExchangeRequest(skill: Skill, message: String, offeredSkillId: String? = null): ExchangeRequest
    suspend fun updateRequestStatus(id: String, status: String)
    suspend fun messages(requestId: String): List<ChatMessage>
    suspend fun sendMessage(requestId: String, body: String): ChatMessage
    suspend fun createReview(revieweeId: String, requestId: String, rating: Int, comment: String, badgeName: String = ""): String
    suspend fun listReviews(userId: String): List<Review>
    suspend fun saveProgress(skillId: String, skillTitle: String, targetUserId: String, percent: Int, notes: String, badgeName: String = ""): LearningProgress
    suspend fun createSession(request: ExchangeRequest, learnerId: String, title: String, scheduledAt: String, durationMinutes: Int): LearningSession
    suspend fun updateSessionStatus(id: String, status: String): LearningSession
    suspend fun toggleBookmark(skillId: String): Boolean
    suspend fun listBookmarks(): List<Skill>
    suspend fun notifications(): List<NotificationItem>
    suspend fun markNotificationRead(id: String)
    suspend fun markAllNotificationsRead()
    suspend fun updateProfile(
        fullName: String,
        bio: String,
        location: String,
        availability: String,
        preferredMode: String,
        languages: String,
        experienceLevel: String
    ): SkillSwapUser
    fun connectRealtime(onMessage: (ChatMessage) -> Unit)
    fun joinRequest(requestId: String)
    fun disconnectRealtime()
}
