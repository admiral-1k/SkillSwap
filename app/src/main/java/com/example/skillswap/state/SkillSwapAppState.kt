package com.example.skillswap.state

import android.content.Context
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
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
import com.example.skillswap.data.SkillSwapRepository
import com.example.skillswap.data.SkillSwapUser
import java.util.UUID

class SkillSwapAppState(
    context: Context,
    private val repository: SkillSwapRepository = SkillSwapRepository(context)
) {
    var user by mutableStateOf<SkillSwapUser?>(null)
        private set
    var loading by mutableStateOf(false)
        private set
    var message by mutableStateOf("")
        private set

    val skills = mutableStateListOf<Skill>()
    val categories = mutableStateListOf<SkillCategory>()
    val requests = mutableStateListOf<ExchangeRequest>()
    val sessions = mutableStateListOf<LearningSession>()
    val progress = mutableStateListOf<LearningProgress>()
    val participants = mutableStateListOf<SkillParticipant>()
    val notifications = mutableStateListOf<NotificationItem>()
    val users = mutableStateListOf<SkillSwapUser>()
    val bookmarks = mutableStateListOf<String>()
    val messages = mutableStateListOf<ChatMessage>()
    val matches = mutableStateListOf<SkillMatch>()
    val reviews = mutableStateListOf<Review>()
    var apiMode by mutableStateOf("Demo ready")
        private set

    suspend fun restoreSession(): Boolean {
        val stored = repository.restoreToken()
        if (stored.isBlank()) return false
        return runBusy {
            user = repository.me()
            refresh()
            apiMode = repository.sourceLabel
        }
    }

    suspend fun login(email: String, password: String): Boolean = runBusy {
        user = repository.login(email, password)
        refresh()
        apiMode = repository.sourceLabel
        message = "Logged in successfully"
    }

    suspend fun register(fullName: String, email: String, password: String): Boolean = runBusy {
        user = repository.register(fullName, email, password)
        apiMode = repository.sourceLabel
        message = "Account created"
    }

    suspend fun forgotPassword(email: String): Boolean = runBusy {
        message = repository.forgotPassword(email)
        apiMode = repository.sourceLabel
    }

    suspend fun resetPassword(token: String, password: String): Boolean = runBusy {
        message = repository.resetPassword(token, password)
        apiMode = repository.sourceLabel
    }

    suspend fun changePassword(currentPassword: String, newPassword: String, confirmPassword: String): Boolean = runBusy {
        message = repository.changePassword(currentPassword, newPassword, confirmPassword)
        apiMode = repository.sourceLabel
    }

    suspend fun refresh(): Boolean = runBusy {
        skills.replaceAll(repository.skills())
        categories.replaceAll(repository.categories())
        requests.replaceAll(repository.requests())
        sessions.replaceAll(repository.sessions())
        progress.replaceAll(repository.progress())
        participants.replaceAll(loadOwnSkillParticipants())
        notifications.replaceAll(repository.notifications())
        bookmarks.replaceAll(repository.listBookmarks().map { it.id })
        matches.replaceAll(repository.matches())
        user = user?.copy(badges = repository.badges())
        apiMode = repository.sourceLabel
    }

    fun isOnboardingComplete(): Boolean {
        val current = user ?: return false
        if (current.role == "superadmin") return true
        val hasProfile = current.bio.isNotBlank() && current.location.isNotBlank() &&
            current.experienceLevel.isNotBlank() && current.preferredMode.isNotBlank()
        val hasOffered = skills.any { it.userId == current.id && it.type == "offered" }
        val hasWanted = skills.any { it.userId == current.id && it.type == "wanted" }
        return hasProfile && hasOffered && hasWanted
    }

    suspend fun addSkill(title: String, type: String, category: String, level: String, description: String, tags: String): Boolean = runBusy {
        val selectedCategory = categories.firstOrNull { it.name == category }
        val nextSkill = Skill(
            id = UUID.randomUUID().toString(),
            userId = user?.id ?: "local",
            ownerName = user?.fullName ?: "You",
            title = title,
            description = description,
            type = type,
            categoryName = category,
            level = level,
            tags = tags.split(",").map { it.trim() }.filter { it.isNotBlank() },
            categoryId = selectedCategory?.id.orEmpty(),
            participantCount = 0
        )
        skills.add(0, repository.createSkill(nextSkill))
        apiMode = repository.sourceLabel
        message = "Skill saved"
    }

    suspend fun updateSkill(skill: Skill, title: String, type: String, category: String, level: String, description: String, tags: String): Boolean = runBusy {
        val selectedCategory = categories.firstOrNull { it.name == category }
        val updatedSkill = skill.copy(
            title = title,
            description = description,
            type = type,
            categoryName = category,
            level = level,
            tags = tags.split(",").map { it.trim() }.filter { it.isNotBlank() },
            categoryId = selectedCategory?.id.orEmpty()
        )
        val savedSkill = repository.updateSkill(updatedSkill)
        val index = skills.indexOfFirst { it.id == skill.id }
        if (index >= 0) skills[index] = savedSkill
        apiMode = repository.sourceLabel
        message = "Skill updated"
    }

    suspend fun deleteSkill(skill: Skill): Boolean = runBusy {
        repository.deleteSkill(skill.id)
        skills.removeAll { it.id == skill.id }
        apiMode = repository.sourceLabel
        message = "Skill deleted"
    }

    suspend fun requestSkill(skill: Skill, offeredSkillId: String? = null, message: String? = null): Boolean = runBusy {
        val defaultMessage = if (!offeredSkillId.isNullOrBlank()) {
            "Hi ${skill.ownerName}, I'd like to learn ${skill.title} in exchange for teaching you one of my skills."
        } else {
            "Hi ${skill.ownerName}, I'd like to learn ${skill.title} from you."
        }
        val request = repository.createExchangeRequest(skill, message?.takeIf { it.isNotBlank() } ?: defaultMessage, offeredSkillId)
        requests.add(0, request)
        apiMode = repository.sourceLabel
        this.message = "Exchange request sent"
    }

    suspend fun updateRequest(id: String, status: String): Boolean = runBusy {
        repository.updateRequestStatus(id, status)
        val index = requests.indexOfFirst { it.id == id }
        if (index >= 0) requests[index] = requests[index].copy(status = status)
        if (status == "accepted" || status == "completed") {
            participants.replaceAll(loadOwnSkillParticipants())
        }
        apiMode = repository.sourceLabel
        message = when (status) {
            "accepted" -> "Request accepted"
            "declined" -> "Request declined"
            "completed" -> "Exchange marked complete"
            else -> "Request updated"
        }
    }

    suspend fun sendMessage(request: ExchangeRequest, body: String): Boolean = runBusy {
        val sentMessage = repository.sendMessage(request.id, body)
        addMessage(sentMessage)
        apiMode = repository.sourceLabel
        val currentUserId = user?.id.orEmpty()
        val recipient = if (request.requesterId == currentUserId) request.receiverName else request.requesterName
        message = "Message sent to $recipient"
    }

    suspend fun createReview(request: ExchangeRequest, rating: Int, comment: String): Boolean = runBusy {
        val currentUserId = user?.id.orEmpty()
        val revieweeId = if (request.requesterId == currentUserId) request.receiverId else request.requesterId
        repository.createReview(revieweeId, request.id, rating, comment)
        user = user?.copy(badges = repository.badges())
        apiMode = repository.sourceLabel
        message = if (rating >= 4) "Review saved. Helpful Mentor badge can be earned." else "Review saved"
    }

    suspend fun loadReviews(): Boolean = runBusy {
        val currentUserId = user?.id.orEmpty()
        if (currentUserId.isNotBlank()) {
            reviews.replaceAll(repository.listReviews(currentUserId))
        }
        apiMode = repository.sourceLabel
    }

    suspend fun saveProgress(skill: Skill, request: ExchangeRequest?, percent: Int, notes: String, badgeName: String = ""): Boolean = runBusy {
        val currentUserId = user?.id.orEmpty()
        val targetUserId = request?.let {
            if (it.requesterId == currentUserId) it.receiverId else it.requesterId
        }.orEmpty()
        val savedProgress = repository.saveProgress(skill.id, skill.title, targetUserId, percent, notes, badgeName)
        val index = progress.indexOfFirst { it.skillId == skill.id && it.userId == targetUserId }
        if (index >= 0) {
            progress[index] = savedProgress
        } else {
            progress.add(0, savedProgress)
        }
        val participantIndex = participants.indexOfFirst { it.skillId == skill.id && it.userId == targetUserId }
        if (participantIndex >= 0) {
            participants[participantIndex] = participants[participantIndex].copy(percent = savedProgress.percent, notes = savedProgress.notes)
        }
        user = user?.copy(badges = repository.badges())
        apiMode = repository.sourceLabel
        message = if (percent >= 100 && badgeName.isNotBlank()) "Progress completed and $badgeName awarded" else "Progress saved"
    }

    suspend fun createSession(request: ExchangeRequest, title: String, scheduledAt: String, durationMinutes: Int): Boolean = runBusy {
        val currentUserId = user?.id.orEmpty()
        val learnerId = if (request.requesterId == currentUserId) request.receiverId else request.requesterId
        val session = repository.createSession(request, learnerId, title, scheduledAt, durationMinutes)
        sessions.add(0, session)
        apiMode = repository.sourceLabel
        message = "Session scheduled"
    }

    suspend fun updateSessionStatus(session: LearningSession, status: String): Boolean = runBusy {
        val updated = repository.updateSessionStatus(session.id, status)
        val index = sessions.indexOfFirst { it.id == session.id }
        if (index >= 0) sessions[index] = updated
        apiMode = repository.sourceLabel
        message = if (status == "completed") "Session marked complete" else "Session cancelled"
    }

    fun connectRealtime() {
        repository.connectRealtime { incoming ->
            addMessage(incoming)
            apiMode = repository.sourceLabel
            message = "New message from ${incoming.senderName}"
        }
        apiMode = repository.sourceLabel
    }

    fun openConversation(requestId: String) {
        repository.joinRequest(requestId)
    }

    suspend fun loadMessages(requestId: String): Boolean = runBusy {
        repository.messages(requestId).forEach { addMessage(it) }
        apiMode = repository.sourceLabel
    }

    suspend fun bookmark(skillId: String): Boolean = runBusy {
        val nowBookmarked = repository.toggleBookmark(skillId)
        if (nowBookmarked) {
            if (!bookmarks.contains(skillId)) bookmarks.add(skillId)
            message = "Skill bookmarked"
        } else {
            bookmarks.remove(skillId)
            message = "Removed bookmark"
        }
        apiMode = repository.sourceLabel
    }

    suspend fun markNotificationRead(id: String): Boolean = runBusy {
        repository.markNotificationRead(id)
        val index = notifications.indexOfFirst { it.id == id }
        if (index >= 0) notifications[index] = notifications[index].copy(isRead = true)
        apiMode = repository.sourceLabel
    }

    suspend fun markAllNotificationsRead(): Boolean = runBusy {
        repository.markAllNotificationsRead()
        notifications.replaceAll(notifications.map { it.copy(isRead = true) })
        apiMode = repository.sourceLabel
    }

    suspend fun updateProfile(
        fullName: String,
        location: String,
        bio: String,
        availability: String = user?.availability.orEmpty(),
        preferredMode: String = user?.preferredMode.orEmpty(),
        languages: String = user?.languages?.joinToString(", ").orEmpty(),
        experienceLevel: String = user?.experienceLevel.orEmpty()
    ): Boolean = runBusy {
        user = repository.updateProfile(fullName, bio, location, availability, preferredMode, languages, experienceLevel)
        apiMode = repository.sourceLabel
        message = "Profile updated"
    }

    fun logout() {
        repository.disconnectRealtime()
        repository.clearToken()
        user = null
        message = "Logged out"
    }

    private fun addMessage(chatMessage: ChatMessage) {
        if (chatMessage.id.isBlank() || messages.none { it.id == chatMessage.id }) {
            messages.add(chatMessage)
        }
    }

    private suspend fun loadOwnSkillParticipants(): List<SkillParticipant> {
        val currentUserId = user?.id.orEmpty()
        return skills
            .filter { it.userId == currentUserId }
            .flatMap { skill -> repository.participants(skill.id) }
    }

    private suspend fun runBusy(block: suspend () -> Unit): Boolean {
        loading = true
        return try {
            block()
            true
        } catch (error: Exception) {
            message = error.message ?: "Something went wrong"
            false
        } finally {
            loading = false
        }
    }
}

private fun <T> MutableList<T>.replaceAll(items: List<T>) {
    clear()
    addAll(items)
}
