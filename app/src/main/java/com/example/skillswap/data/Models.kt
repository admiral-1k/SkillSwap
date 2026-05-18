package com.example.skillswap.data

data class SkillSwapUser(
    val id: String,
    val fullName: String,
    val email: String,
    val role: String = "user",
    val bio: String = "",
    val location: String = "",
    val profilePicture: String = "",
    val rating: Double = 0.0,
    val badges: List<String> = emptyList(),
    val availability: String = "",
    val preferredMode: String = "",
    val languages: List<String> = emptyList(),
    val experienceLevel: String = "",
    val xp: Int = 0,
    val level: Int = 1,
    val streakCount: Int = 0
)

data class Skill(
    val id: String,
    val userId: String,
    val ownerName: String,
    val title: String,
    val description: String,
    val type: String,
    val categoryName: String,
    val level: String,
    val tags: List<String> = emptyList(),
    val categoryId: String = "",
    val participantCount: Int = 0
)

data class SkillCategory(val id: String, val name: String, val description: String = "")

data class ExchangeRequest(
    val id: String,
    val requesterName: String,
    val receiverName: String,
    val message: String,
    val status: String,
    val requesterId: String = "",
    val receiverId: String = "",
    val offeredSkillId: String = "",
    val wantedSkillId: String = "",
    val offeredSkillTitle: String = "",
    val wantedSkillTitle: String = ""
)

data class LearningSession(
    val id: String,
    val title: String,
    val scheduledAt: String,
    val durationMinutes: Int,
    val status: String,
    val hostId: String = "",
    val learnerId: String = "",
    val hostName: String = "",
    val learnerName: String = "",
    val meetingLink: String = ""
)

data class Review(
    val id: String,
    val reviewerId: String,
    val revieweeId: String,
    val requestId: String,
    val rating: Int,
    val comment: String,
    val createdAt: String = ""
)

data class SkillMatch(
    val wantedSkillId: String,
    val wantedTitle: String,
    val wantedDescription: String,
    val offeredSkillId: String,
    val offeredTitle: String,
    val offeredDescription: String,
    val offeredLevel: String,
    val offeredTags: List<String> = emptyList(),
    val offeredUserId: String,
    val offeredOwnerName: String,
    val offeredOwnerLocation: String,
    val offeredCategoryName: String,
    val sameCategory: Boolean = false,
    val sharedTags: Boolean = false,
    val isMutualMatch: Boolean = false,
    val matchReason: String = ""
)

data class LearningProgress(
    val id: String,
    val skill: String,
    val percent: Int,
    val notes: String,
    val skillId: String = "",
    val userId: String = ""
)

data class SkillParticipant(
    val requestId: String,
    val userId: String,
    val fullName: String,
    val email: String,
    val skillId: String,
    val skillTitle: String,
    val percent: Int = 0,
    val notes: String = ""
)

data class NotificationItem(
    val id: String,
    val title: String,
    val body: String,
    val isRead: Boolean = false
)

data class ChatMessage(
    val id: String,
    val requestId: String,
    val senderName: String,
    val body: String
)
