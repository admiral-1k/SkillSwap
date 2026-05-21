package com.example.skillswap.data

import android.content.Context
import android.os.Handler
import android.os.Looper
import io.socket.client.IO
import io.socket.client.Socket
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import org.json.JSONArray
import org.json.JSONObject
import java.io.OutputStreamWriter
import java.net.HttpURLConnection
import java.net.URL
import com.example.skillswap.BuildConfig
import com.example.skillswap.data.local.AppPreferencesDataSource
import com.example.skillswap.domain.repository.SkillSwapRepositoryContract

class SkillSwapRepository(
    context: Context,
    private val baseUrl: String = BuildConfig.API_BASE_URL
) : SkillSwapRepositoryContract {
    private val preferences = AppPreferencesDataSource(context.applicationContext)
    private var token: String? = null
    private var socket: Socket? = null
    private val mainHandler = Handler(Looper.getMainLooper())
    var sourceLabel: String = "Demo data"
        private set

    override fun restoreToken(): String {
        val stored = preferences.token()
        if (stored.isNotBlank()) token = stored
        return stored
    }

    override fun clearToken() {
        preferences.clear()
        token = null
    }

    private fun persistToken(value: String) {
        token = value
        if (value.isNotBlank()) preferences.saveToken(value)
    }

    override suspend fun login(email: String, password: String): SkillSwapUser = withContext(Dispatchers.IO) {
        runCatching {
            val json = post("/auth/login", JSONObject().put("email", email).put("password", password))
            persistToken(json.optString("token"))
            sourceLabel = "Connected to API"
            json.getJSONObject("user").toUser()
        }.getOrElse { error ->
            if ((error as? ApiRequestException)?.statusCode == 401) {
                throw IllegalStateException("Invalid email or password")
            }
            sourceLabel = "API error"
            throw IllegalStateException(error.cleanMessage("Login failed"))
        }
    }

    override suspend fun register(fullName: String, email: String, password: String): SkillSwapUser = withContext(Dispatchers.IO) {
        runCatching {
            val json = post(
                "/auth/register",
                JSONObject().put("fullName", fullName).put("email", email).put("password", password)
            )
            persistToken(json.optString("token"))
            sourceLabel = "Connected to API"
            json.getJSONObject("user").toUser()
        }.getOrElse { error ->
            sourceLabel = "API error"
            throw IllegalStateException(error.cleanMessage("Registration failed"))
        }
    }

    override suspend fun forgotPassword(email: String): String = withContext(Dispatchers.IO) {
        runCatching {
            sourceLabel = "Connected to API"
            val json = post("/auth/forgot-password", JSONObject().put("email", email))
            val token = json.optString("resetToken")
            if (token.isBlank()) json.optString("message") else "Reset token: $token"
        }.getOrElse { error ->
            sourceLabel = "API error"
            throw IllegalStateException(error.cleanMessage("Password recovery failed"))
        }
    }

    override suspend fun resetPassword(token: String, password: String): String = withContext(Dispatchers.IO) {
        runCatching {
            val json = post("/auth/reset-password", JSONObject().put("token", token).put("password", password))
            persistToken(json.optString("token"))
            sourceLabel = "Connected to API"
            "Password reset successfully"
        }.getOrElse { error ->
            sourceLabel = "API error"
            throw IllegalStateException(error.cleanMessage("Password reset failed"))
        }
    }

    override suspend fun changePassword(currentPassword: String, newPassword: String, confirmPassword: String): String = withContext(Dispatchers.IO) {
        runCatching {
            patch(
                "/users/me/password",
                JSONObject()
                    .put("currentPassword", currentPassword)
                    .put("newPassword", newPassword)
                    .put("confirmPassword", confirmPassword)
            ).optString("message", "Password changed successfully")
        }.getOrElse { error ->
            sourceLabel = "API error"
            throw IllegalStateException(error.cleanMessage("Password change failed"))
        }
    }

    override suspend fun me(): SkillSwapUser = withContext(Dispatchers.IO) {
        runCatching {
            sourceLabel = "Connected to API"
            get("/users/me").getJSONObject("user").toUser()
        }.getOrElse { error ->
            sourceLabel = "API error"
            throw IllegalStateException(error.cleanMessage("Session could not be restored"))
        }
    }

    override suspend fun skills(): List<Skill> = withContext(Dispatchers.IO) {
        runCatching {
            sourceLabel = "Connected to API"
            get("/skills").getJSONArray("skills").toSkills()
        }.getOrElse { error ->
            sourceLabel = "API error"
            throw IllegalStateException(error.cleanMessage("Skills could not be loaded"))
        }
    }

    override suspend fun categories(): List<SkillCategory> = withContext(Dispatchers.IO) {
        runCatching {
            sourceLabel = "Connected to API"
            val array = get("/categories").getJSONArray("categories")
            List(array.length()) { index ->
                val item = array.getJSONObject(index)
                SkillCategory(item.optString("id"), item.optString("name"), item.optString("description"))
            }
        }.getOrElse { error ->
            sourceLabel = "API error"
            throw IllegalStateException(error.cleanMessage("Categories could not be loaded"))
        }
    }

    override suspend fun requests(): List<ExchangeRequest> = withContext(Dispatchers.IO) {
        runCatching {
            sourceLabel = "Connected to API"
            val array = get("/exchanges").getJSONArray("requests")
            List(array.length()) { index -> array.getJSONObject(index).toExchangeRequest() }
        }.getOrElse { error ->
            sourceLabel = "API error"
            throw IllegalStateException(error.cleanMessage("Exchange requests could not be loaded"))
        }
    }

    override suspend fun sessions(): List<LearningSession> = withContext(Dispatchers.IO) {
        runCatching {
            sourceLabel = "Connected to API"
            val array = get("/activity/sessions").getJSONArray("sessions")
            List(array.length()) { index -> array.getJSONObject(index).toSession() }
        }.getOrElse { error ->
            sourceLabel = "API error"
            throw IllegalStateException(error.cleanMessage("Sessions could not be loaded"))
        }
    }

    override suspend fun progress(): List<LearningProgress> = withContext(Dispatchers.IO) {
        runCatching {
            sourceLabel = "Connected to API"
            val array = get("/activity/progress").getJSONArray("progress")
            List(array.length()) { index ->
                val item = array.getJSONObject(index)
                LearningProgress(
                    id = item.optString("id"),
                    skill = item.optString("skill", item.optString("skillId", item.optString("skill_id", "Skill"))),
                    percent = item.optInt("percent"),
                    notes = item.optString("notes"),
                    skillId = item.optString("skillId", item.optString("skill_id")),
                    userId = item.optString("userId", item.optString("user_id"))
                )
            }
        }.getOrElse { error ->
            sourceLabel = "API error"
            throw IllegalStateException(error.cleanMessage("Progress could not be loaded"))
        }
    }

    override suspend fun participants(skillId: String): List<SkillParticipant> = withContext(Dispatchers.IO) {
        runCatching {
            sourceLabel = "Connected to API"
            val array = get("/skills/$skillId/participants").getJSONArray("participants")
            List(array.length()) { index ->
                val item = array.getJSONObject(index)
                SkillParticipant(
                    requestId = item.optString("requestId"),
                    userId = item.optString("userId"),
                    fullName = item.optString("fullName"),
                    email = item.optString("email"),
                    skillId = item.optString("skillId", skillId),
                    skillTitle = item.optString("skillTitle"),
                    percent = item.optInt("percent"),
                    notes = item.optString("notes")
                )
            }
        }.getOrElse { error ->
            sourceLabel = "API error"
            throw IllegalStateException(error.cleanMessage("Participants could not be loaded"))
        }
    }

    override suspend fun badges(): List<String> = withContext(Dispatchers.IO) {
        runCatching {
            sourceLabel = "Connected to API"
            val array = get("/activity/badges").getJSONArray("badges")
            List(array.length()) { index -> array.getJSONObject(index).optString("name") }.filter { it.isNotBlank() }
        }.getOrElse { error ->
            sourceLabel = "API error"
            throw IllegalStateException(error.cleanMessage("Badges could not be loaded"))
        }
    }

    override suspend fun matches(): List<SkillMatch> = withContext(Dispatchers.IO) {
        runCatching {
            sourceLabel = "Connected to API"
            get("/skills/matches").getJSONArray("matches").toSkillMatches()
        }.getOrElse { error ->
            sourceLabel = "API error"
            throw IllegalStateException(error.cleanMessage("Matches could not be loaded"))
        }
    }

    override suspend fun recommendations(): List<SkillMatch> = withContext(Dispatchers.IO) {
        runCatching {
            sourceLabel = "Connected to API"
            get("/skills/recommendations").getJSONArray("recommendations").toSkillMatches()
        }.getOrElse { error ->
            sourceLabel = "API error"
            throw IllegalStateException(error.cleanMessage("Recommendations could not be loaded"))
        }
    }

    override suspend fun createSkill(skill: Skill): Skill = withContext(Dispatchers.IO) {
        runCatching {
            post("/skills", skill.toRequestJson())
            sourceLabel = "Connected to API"
            skill
        }.getOrElse { error ->
            sourceLabel = "API error"
            throw IllegalStateException(error.cleanMessage("Skill could not be saved"))
        }
    }

    override suspend fun updateSkill(skill: Skill): Skill = withContext(Dispatchers.IO) {
        runCatching {
            put("/skills/${skill.id}", skill.toRequestJson())
            sourceLabel = "Connected to API"
            skill
        }.getOrElse { error ->
            sourceLabel = "API error"
            throw IllegalStateException(error.cleanMessage("Skill could not be updated"))
        }
    }

    override suspend fun deleteSkill(skillId: String) {
        withContext(Dispatchers.IO) {
            runCatching {
                delete("/skills/$skillId")
                sourceLabel = "Connected to API"
            }.getOrElse { error ->
                sourceLabel = "API error"
                throw IllegalStateException(error.cleanMessage("Skill could not be deleted"))
            }
        }
    }

    override suspend fun createExchangeRequest(skill: Skill, message: String, offeredSkillId: String?): ExchangeRequest = withContext(Dispatchers.IO) {
        runCatching {
            val body = JSONObject()
                .put("receiverId", skill.userId)
                .put("wantedSkillId", skill.id)
                .put("message", message)
            if (!offeredSkillId.isNullOrBlank()) body.put("offeredSkillId", offeredSkillId)
            val json = post("/exchanges", body).getJSONObject("request")
            sourceLabel = "Connected to API"
            ExchangeRequest(
                id = json.optString("id"),
                requesterName = json.optString("requesterName", "You"),
                receiverName = skill.ownerName,
                message = json.optString("message", message),
                status = json.optString("status", "pending"),
                requesterId = json.optString("requesterId"),
                receiverId = json.optString("receiverId", skill.userId),
                offeredSkillId = json.optString("offeredSkillId"),
                wantedSkillId = json.optString("wantedSkillId", skill.id)
            )
        }.getOrElse { error ->
            sourceLabel = "API error"
            throw IllegalStateException(error.cleanMessage("Exchange request could not be sent"))
        }
    }

    override suspend fun updateRequestStatus(id: String, status: String) {
        withContext(Dispatchers.IO) {
            runCatching {
                patch("/exchanges/$id/status", JSONObject().put("status", status))
                sourceLabel = "Connected to API"
            }.getOrElse { error ->
                sourceLabel = "API error"
                throw IllegalStateException(error.cleanMessage("Request status could not be updated"))
            }
        }
    }

    override suspend fun messages(requestId: String): List<ChatMessage> = withContext(Dispatchers.IO) {
        runCatching {
            sourceLabel = "Connected to API"
            val array = get("/activity/messages/request/$requestId").getJSONArray("messages")
            List(array.length()) { index -> array.getJSONObject(index).toChatMessage() }
        }.getOrElse { error ->
            sourceLabel = "API error"
            throw IllegalStateException(error.cleanMessage("Messages could not be loaded"))
        }
    }

    override suspend fun sendMessage(requestId: String, body: String): ChatMessage = withContext(Dispatchers.IO) {
        runCatching {
            val json = post(
                "/activity/messages",
                JSONObject()
                    .put("requestId", requestId)
                    .put("body", body)
            ).getJSONObject("message")
            sourceLabel = "Connected to API"
            ChatMessage(
                id = json.optString("id"),
                requestId = json.optString("requestId", requestId),
                senderName = json.optString("senderName", "You"),
                body = json.optString("body", body)
            )
        }.getOrElse { error ->
            sourceLabel = "API error"
            throw IllegalStateException(error.cleanMessage("Message could not be sent"))
        }
    }

    override suspend fun createReview(revieweeId: String, requestId: String, rating: Int, comment: String, badgeName: String): String = withContext(Dispatchers.IO) {
        runCatching {
            post(
                "/activity/reviews",
                JSONObject()
                    .put("revieweeId", revieweeId)
                    .put("requestId", requestId)
                    .put("rating", rating)
                    .put("comment", comment)
                    .put("badgeName", badgeName)
            )
            sourceLabel = "Connected to API"
            "Review saved"
        }.getOrElse { error ->
            sourceLabel = "API error"
            throw IllegalStateException(error.cleanMessage("Review could not be saved"))
        }
    }

    override suspend fun listReviews(userId: String): List<Review> = withContext(Dispatchers.IO) {
        runCatching {
            sourceLabel = "Connected to API"
            val array = get("/activity/reviews/$userId").getJSONArray("reviews")
            List(array.length()) { index ->
                val item = array.getJSONObject(index)
                Review(
                    id = item.optString("id"),
                    reviewerId = item.optString("reviewerId", item.optString("reviewer_id")),
                    revieweeId = item.optString("revieweeId", item.optString("reviewee_id")),
                    requestId = item.optString("requestId", item.optString("request_id")),
                    rating = item.optInt("rating"),
                    comment = item.optString("comment"),
                    createdAt = item.optString("createdAt", item.optString("created_at"))
                )
            }
        }.getOrElse { error ->
            sourceLabel = "API error"
            throw IllegalStateException(error.cleanMessage("Reviews could not be loaded"))
        }
    }

    override suspend fun saveProgress(skillId: String, skillTitle: String, targetUserId: String, percent: Int, notes: String, badgeName: String): LearningProgress = withContext(Dispatchers.IO) {
        runCatching {
            val json = post(
                "/activity/progress",
                JSONObject()
                    .put("userId", targetUserId)
                    .put("skillId", skillId)
                    .put("percent", percent)
                    .put("notes", notes)
                    .put("badgeName", badgeName)
            ).getJSONObject("progress")
            sourceLabel = "Connected to API"
            LearningProgress(
                id = json.optString("id"),
                skill = skillTitle,
                percent = json.optInt("percent", percent),
                notes = json.optString("notes", notes),
                skillId = json.optString("skill_id", json.optString("skillId", skillId)),
                userId = json.optString("user_id", json.optString("userId", targetUserId))
            )
        }.getOrElse { error ->
            sourceLabel = "API error"
            throw IllegalStateException(error.cleanMessage("Progress could not be saved"))
        }
    }

    override suspend fun createSession(request: ExchangeRequest, learnerId: String, title: String, scheduledAt: String, durationMinutes: Int): LearningSession = withContext(Dispatchers.IO) {
        runCatching {
            val json = post(
                "/activity/sessions",
                JSONObject()
                    .put("requestId", request.id)
                    .put("learnerId", learnerId)
                    .put("title", title)
                    .put("scheduledAt", scheduledAt)
                    .put("durationMinutes", durationMinutes)
            ).getJSONObject("session")
            sourceLabel = "Connected to API"
            json.toSession()
        }.getOrElse { error ->
            sourceLabel = "API error"
            throw IllegalStateException(error.cleanMessage("Session could not be scheduled"))
        }
    }

    override suspend fun updateSessionStatus(id: String, status: String): LearningSession = withContext(Dispatchers.IO) {
        runCatching {
            val json = patch("/activity/sessions/$id/status", JSONObject().put("status", status)).getJSONObject("session")
            sourceLabel = "Connected to API"
            json.toSession()
        }.getOrElse { error ->
            sourceLabel = "API error"
            throw IllegalStateException(error.cleanMessage("Session could not be updated"))
        }
    }

    override suspend fun toggleBookmark(skillId: String): Boolean = withContext(Dispatchers.IO) {
        runCatching {
            val json = post("/activity/bookmarks/$skillId", JSONObject())
            sourceLabel = "Connected to API"
            json.optBoolean("bookmarked")
        }.getOrElse { error ->
            sourceLabel = "API error"
            throw IllegalStateException(error.cleanMessage("Bookmark could not be updated"))
        }
    }

    override suspend fun listBookmarks(): List<Skill> = withContext(Dispatchers.IO) {
        runCatching {
            sourceLabel = "Connected to API"
            get("/activity/bookmarks").getJSONArray("bookmarks").toSkills()
        }.getOrElse { error ->
            sourceLabel = "API error"
            throw IllegalStateException(error.cleanMessage("Bookmarks could not be loaded"))
        }
    }

    override suspend fun notifications(): List<NotificationItem> = withContext(Dispatchers.IO) {
        runCatching {
            sourceLabel = "Connected to API"
            val array = get("/activity/notifications").getJSONArray("notifications")
            List(array.length()) { index ->
                val item = array.getJSONObject(index)
                NotificationItem(
                    id = item.optString("id"),
                    title = item.optString("title"),
                    body = item.optString("body"),
                    isRead = item.optBoolean("isRead")
                )
            }
        }.getOrElse { error ->
            sourceLabel = "API error"
            throw IllegalStateException(error.cleanMessage("Notifications could not be loaded"))
        }
    }

    override suspend fun markNotificationRead(id: String) {
        withContext(Dispatchers.IO) {
            runCatching {
                patch("/activity/notifications/$id/read", JSONObject())
                sourceLabel = "Connected to API"
            }.getOrElse { error ->
                sourceLabel = "API error"
                throw IllegalStateException(error.cleanMessage("Notification could not be updated"))
            }
        }
    }

    override suspend fun markAllNotificationsRead() {
        withContext(Dispatchers.IO) {
            runCatching {
                patch("/activity/notifications/read-all", JSONObject())
                sourceLabel = "Connected to API"
            }.getOrElse { error ->
                sourceLabel = "API error"
                throw IllegalStateException(error.cleanMessage("Notifications could not be updated"))
            }
        }
    }

    override suspend fun updateProfile(
        fullName: String,
        bio: String,
        location: String,
        availability: String,
        preferredMode: String,
        languages: String,
        experienceLevel: String
    ): SkillSwapUser = withContext(Dispatchers.IO) {
        runCatching {
            val languageArray = JSONArray(languages.split(",").map { it.trim() }.filter { it.isNotBlank() })
            val json = put(
                "/users/me",
                JSONObject()
                    .put("fullName", fullName)
                    .put("bio", bio)
                    .put("location", location)
                    .put("availability", availability)
                    .put("preferredMode", preferredMode)
                    .put("languages", languageArray)
                    .put("experienceLevel", experienceLevel)
            ).getJSONObject("user")
            sourceLabel = "Connected to API"
            json.toUser()
        }.getOrElse { error ->
            sourceLabel = "API error"
            throw IllegalStateException(error.cleanMessage("Profile could not be updated"))
        }
    }

    override fun connectRealtime(onMessage: (ChatMessage) -> Unit) {
        if (socket?.connected() == true) return
        val nextSocket = IO.socket(BuildConfig.SOCKET_BASE_URL)
        socket = nextSocket

        nextSocket.on(Socket.EVENT_CONNECT) {
            sourceLabel = "Realtime connected"
        }
        nextSocket.on(Socket.EVENT_CONNECT_ERROR) {
            sourceLabel = "API offline"
        }
        nextSocket.on("socket:ready") {
            sourceLabel = "Realtime connected"
        }
        nextSocket.on("message:new") { args ->
            val payload = args.firstOrNull() as? JSONObject ?: return@on
            val message = payload.toChatMessage()
            mainHandler.post {
                sourceLabel = "Realtime connected"
                onMessage(message)
            }
        }
        nextSocket.connect()
    }

    override fun joinRequest(requestId: String) {
        if (requestId.isNotBlank()) socket?.emit("join_request", requestId)
    }

    override fun disconnectRealtime() {
        socket?.disconnect()
        socket = null
    }

    private fun get(path: String): JSONObject = request("GET", path, null)
    private fun post(path: String, body: JSONObject): JSONObject = request("POST", path, body)
    private fun put(path: String, body: JSONObject): JSONObject = request("PUT", path, body)
    private fun patch(path: String, body: JSONObject): JSONObject = request("PATCH", path, body)
    private fun delete(path: String): JSONObject = request("DELETE", path, null)

    private fun request(method: String, path: String, body: JSONObject?): JSONObject {
        val connection = (URL("$baseUrl$path").openConnection() as HttpURLConnection).apply {
            requestMethod = method
            connectTimeout = 2500
            readTimeout = 2500
            setRequestProperty("Content-Type", "application/json")
            token?.let { setRequestProperty("Authorization", "Bearer $it") }
            if (body != null) {
                doOutput = true
                OutputStreamWriter(outputStream).use { it.write(body.toString()) }
            }
        }
        val stream = if (connection.responseCode in 200..299) connection.inputStream else connection.errorStream
        val text = stream.bufferedReader().use { it.readText() }
        if (connection.responseCode !in 200..299) throw ApiRequestException(connection.responseCode, text)
        return JSONObject(text)
    }

    private fun JSONObject.toUser() = SkillSwapUser(
        id = optString("id"),
        fullName = optString("fullName"),
        email = optString("email"),
        role = optString("role", "user"),
        bio = optString("bio"),
        location = optString("location"),
        profilePicture = optString("profilePicture"),
        badges = optJSONArray("badges")?.let { array -> List(array.length()) { array.optString(it) } } ?: emptyList(),
        availability = optString("availability"),
        preferredMode = optString("preferredMode"),
        languages = optJSONArray("languages")?.let { array -> List(array.length()) { array.optString(it) } } ?: emptyList(),
        experienceLevel = optString("experienceLevel"),
        xp = optInt("xp"),
        level = optInt("level", 1),
        streakCount = optInt("streakCount")
    )

    private fun JSONArray.toSkills(): List<Skill> = List(length()) { index ->
        val item = getJSONObject(index)
        val tags = item.optJSONArray("tags") ?: JSONArray()
        Skill(
            id = item.optString("id"),
            userId = item.optString("userId"),
            ownerName = item.optString("ownerName"),
            title = item.optString("title"),
            description = item.optString("description"),
            type = item.optString("type"),
            categoryName = item.optString("categoryName"),
            level = item.optString("level"),
            tags = List(tags.length()) { tags.optString(it) },
            categoryId = item.optString("categoryId"),
            participantCount = item.optInt("participantCount")
        )
    }

    private fun JSONArray.toSkillMatches(): List<SkillMatch> = List(length()) { index ->
        val item = getJSONObject(index)
        val tags = item.optJSONArray("offeredTags") ?: JSONArray()
        SkillMatch(
            wantedSkillId = item.optString("wantedSkillId"),
            wantedTitle = item.optString("wantedTitle"),
            wantedDescription = item.optString("wantedDescription"),
            offeredSkillId = item.optString("offeredSkillId"),
            offeredTitle = item.optString("offeredTitle"),
            offeredDescription = item.optString("offeredDescription"),
            offeredLevel = item.optString("offeredLevel"),
            offeredTags = List(tags.length()) { tags.optString(it) },
            offeredUserId = item.optString("offeredUserId"),
            offeredOwnerName = item.optString("offeredOwnerName"),
            offeredOwnerLocation = item.optString("offeredOwnerLocation"),
            offeredCategoryName = item.optString("offeredCategoryName"),
            sameCategory = item.optBoolean("sameCategory"),
            sharedTags = item.optBoolean("sharedTags"),
            isMutualMatch = item.optBoolean("isMutualMatch"),
            matchReason = item.optString("matchReason")
        )
    }

    private fun Skill.toRequestJson() = JSONObject()
        .put("title", title)
        .put("description", description)
        .put("type", type)
        .put("level", level)
        .put("categoryId", categoryId)
        .put("tags", JSONArray(tags))

    private fun JSONObject.toChatMessage() = ChatMessage(
        id = optString("id"),
        requestId = optString("requestId"),
        senderName = optString("senderName", "Member"),
        body = optString("body")
    )

    private fun JSONObject.toExchangeRequest() = ExchangeRequest(
        id = optString("id"),
        requesterName = optString("requesterName"),
        receiverName = optString("receiverName"),
        message = optString("message"),
        status = optString("status", "pending"),
        requesterId = optString("requesterId"),
        receiverId = optString("receiverId"),
        offeredSkillId = optString("offeredSkillId"),
        wantedSkillId = optString("wantedSkillId"),
        offeredSkillTitle = optString("offeredSkillTitle"),
        wantedSkillTitle = optString("wantedSkillTitle")
    )

    private fun JSONObject.toSession() = LearningSession(
        id = optString("id"),
        title = optString("title"),
        scheduledAt = optString("scheduledAt"),
        durationMinutes = optInt("durationMinutes", 60),
        status = optString("status", "scheduled"),
        hostId = optString("hostId"),
        learnerId = optString("learnerId"),
        hostName = optString("hostName"),
        learnerName = optString("learnerName"),
        meetingLink = optString("meetingLink")
    )

    private fun Throwable.cleanMessage(fallback: String): String {
        val raw = message.orEmpty()
        return runCatching {
            JSONObject(raw).optString("message").ifBlank { fallback }
        }.getOrDefault(raw.ifBlank { fallback })
    }
}

private class ApiRequestException(val statusCode: Int, responseBody: String) : Exception(responseBody)
