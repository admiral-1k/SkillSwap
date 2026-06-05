package com.example.skillswap.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.ArrowForward
import androidx.compose.material.icons.automirrored.outlined.Logout
import androidx.compose.material.icons.automirrored.outlined.Send
import androidx.compose.material.icons.outlined.Add
import androidx.compose.material.icons.outlined.AdminPanelSettings
import androidx.compose.material.icons.outlined.CalendarMonth
import androidx.compose.material.icons.outlined.ChatBubbleOutline
import androidx.compose.material.icons.outlined.CheckCircle
import androidx.compose.material.icons.outlined.Dashboard
import androidx.compose.material.icons.outlined.FilterList
import androidx.compose.material.icons.outlined.Groups
import androidx.compose.material.icons.outlined.Handshake
import androidx.compose.material.icons.outlined.MilitaryTech
import androidx.compose.material.icons.outlined.Notifications
import androidx.compose.material.icons.outlined.Person
import androidx.compose.material.icons.outlined.School
import androidx.compose.material.icons.outlined.Search
import androidx.compose.material.icons.outlined.Star
import androidx.compose.material.icons.outlined.Timeline
import androidx.compose.material3.AssistChip
import androidx.compose.material3.AssistChipDefaults
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExposedDropdownMenuBox
import androidx.compose.material3.ExposedDropdownMenuAnchorType
import androidx.compose.material3.ExposedDropdownMenuDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.navigation.NavController
import com.example.skillswap.components.EmptyState
import com.example.skillswap.components.ProgressRow
import com.example.skillswap.components.SearchBox
import com.example.skillswap.components.SectionHeader
import com.example.skillswap.components.SkillCard
import com.example.skillswap.components.StatCard
import com.example.skillswap.data.ExchangeRequest
import com.example.skillswap.data.LearningSession
import com.example.skillswap.data.Skill
import com.example.skillswap.data.SkillMatch
import com.example.skillswap.data.SkillParticipant
import com.example.skillswap.navigation.Routes
import com.example.skillswap.state.SkillSwapAppState
import kotlinx.coroutines.launch

private data class AppTab(val title: String, val icon: ImageVector)
private data class QuickTool(val title: String, val icon: ImageVector, val tabIndex: Int)

private val completionBadges = listOf(
    "Skill Champion",
    "Fast Finisher",
    "Practice Master",
    "Creative Builder",
    "Consistent Learner"
)

private val tabs = listOf(
    AppTab("Home", Icons.Outlined.Dashboard),
    AppTab("Skills", Icons.Outlined.School),
    AppTab("Matches", Icons.Outlined.Handshake),
    AppTab("Requests", Icons.Outlined.Notifications),
    AppTab("Chat", Icons.Outlined.ChatBubbleOutline),
    AppTab("Calendar", Icons.Outlined.CalendarMonth),
    AppTab("Progress", Icons.Outlined.Timeline),
    AppTab("Profile", Icons.Outlined.Person),
    AppTab("Admin", Icons.Outlined.AdminPanelSettings)
)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DashboardScreen(navController: NavController, appState: SkillSwapAppState) {
    var selectedTab by remember { mutableIntStateOf(0) }
    val snackbarHostState = remember { SnackbarHostState() }
    val offeredCount = appState.skills.count { it.type == "offered" }
    val wantedCount = appState.skills.count { it.type == "wanted" }
    val matchCount = appState.matches.size
    val appBarSubtitle = when (selectedTab) {
        0 -> "$offeredCount offered - $wantedCount wanted - $matchCount matches"
        1 -> "${appState.skills.size} skills - ${appState.categories.size} categories"
        2 -> "$matchCount suggested matches"
        3 -> "${appState.requests.size} exchange requests"
        4 -> "${appState.messages.size} messages"
        else -> appState.user?.fullName ?: "Skill exchange"
    }

    LaunchedEffect(Unit) {
        appState.refresh()
        appState.connectRealtime()
    }
    LaunchedEffect(appState.message) {
        if (appState.message.isNotBlank()) {
            snackbarHostState.showSnackbar(appState.message)
        }
    }

    Scaffold(
        snackbarHost = { SnackbarHost(snackbarHostState) },
        topBar = {
            TopAppBar(
                title = {
                    Column(modifier = Modifier.fillMaxWidth()) {
                        Text(tabs[selectedTab].title, fontWeight = FontWeight.ExtraBold)
                        Text(
                            appBarSubtitle,
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                },
                actions = {
                    IconButton(onClick = { selectedTab = 3 }) {
                        Icon(Icons.Outlined.Notifications, contentDescription = "Requests")
                    }
                    IconButton(onClick = { selectedTab = 7 }) {
                        Icon(Icons.Outlined.Person, contentDescription = "Profile")
                    }
                    IconButton(onClick = {
                        appState.logout()
                        navController.navigate(Routes.LOGIN) { popUpTo(Routes.DASHBOARD) { inclusive = true } }
                    }) {
                        Icon(Icons.AutoMirrored.Outlined.Logout, contentDescription = "Logout")
                    }
                }
            )
        },
        bottomBar = {
            NavigationBar {
                tabs.take(5).forEachIndexed { index, tab ->
                    NavigationBarItem(
                        selected = selectedTab == index,
                        onClick = { selectedTab = index },
                        icon = { Icon(tab.icon, contentDescription = tab.title) },
                        label = { Text(tab.title) }
                    )
                }
            }
        }
    ) { padding ->
        Column(modifier = Modifier.fillMaxSize().padding(padding)) {
            if (appState.loading) {
                LinearProgressIndicator(modifier = Modifier.fillMaxWidth())
            }
            when (selectedTab) {
                0 -> HomeTab(appState, onNavigate = { selectedTab = it })
                1 -> SkillsTab(appState)
                2 -> MatchesTab(appState)
                3 -> RequestsTab(appState)
                4 -> ChatTab(appState)
                5 -> CalendarTab(appState)
                6 -> ProgressTab(appState)
                7 -> ProfileTab(appState)
                8 -> AdminTab(appState)
            }
        }
    }
}

@Composable
private fun HomeTab(appState: SkillSwapAppState, onNavigate: (Int) -> Unit) {
    val scope = rememberCoroutineScope()
    var requestingSkill by remember { mutableStateOf<Skill?>(null) }
    val offered = appState.skills.count { it.type == "offered" }
    val wanted = appState.skills.count { it.type == "wanted" }
    val pendingRequests = appState.requests.count { it.status == "pending" }
    val activeParticipants = appState.participants.size
    val needsProgress = appState.participants.count { it.percent < 100 }
    val matches = appState.matches

    LazyColumn(contentPadding = PaddingValues(14.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
        item {
            Card(shape = RoundedCornerShape(18.dp), colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primaryContainer)) {
                Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Text("Skill exchange workspace", style = MaterialTheme.typography.labelLarge, color = MaterialTheme.colorScheme.primary)
                    Text("Find, request and learn faster.", style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.Bold)
                    Row(horizontalArrangement = Arrangement.spacedBy(10.dp), modifier = Modifier.fillMaxWidth()) {
                        Button(onClick = { onNavigate(1) }, modifier = Modifier.weight(1f)) {
                            Icon(Icons.Outlined.Search, contentDescription = null)
                            Spacer(Modifier.width(6.dp))
                            Text("Find skills")
                        }
                        OutlinedButton(onClick = { onNavigate(3) }, modifier = Modifier.weight(1f)) {
                            Icon(Icons.Outlined.Handshake, contentDescription = null)
                            Spacer(Modifier.width(6.dp))
                            Text("Requests")
                        }
                    }
                }
            }
        }
        item {
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
                StatCard("Offered", offered.toString(), "Teaching", Modifier.weight(1f))
                StatCard("Wanted", wanted.toString(), "Learning", Modifier.weight(1f))
            }
        }
        item {
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
                StatCard("Matches", matches.size.toString(), "Suggested", Modifier.weight(1f))
                StatCard("Joined", activeParticipants.toString(), "$needsProgress in progress", Modifier.weight(1f))
            }
        }
        if (appState.participants.isNotEmpty()) {
            item { SectionHeader("Your participants", "Accepted learners across your skills") }
            items(appState.participants.take(3)) { participant ->
                ParticipantProgressCard(participant = participant, onOpen = { onNavigate(6) })
            }
        } else if (pendingRequests > 0) {
            item { InfoCard("Pending approvals", "$pendingRequests request(s) are waiting for action.") }
        }
        if (matches.isNotEmpty()) {
            item { SectionHeader("Skill based matches", "Tap Matches to review all") }
            items(matches.take(2)) { match ->
                MatchPreviewCard(
                    wantedTitle = match.wantedTitle,
                    offeredTitle = match.offeredTitle,
                    ownerName = match.offeredOwnerName,
                    onOpen = { onNavigate(2) }
                )
            }
        }
        item {
            SectionHeader("Quick tools", "Everything you need in one tap")
        }
        item {
            val tools = buildList {
                add(QuickTool("Skills", Icons.Outlined.School, 1))
                add(QuickTool("Matches", Icons.Outlined.Handshake, 2))
                add(QuickTool("Requests", Icons.Outlined.Notifications, 3))
                add(QuickTool("Messages", Icons.Outlined.ChatBubbleOutline, 4))
                add(QuickTool("Calendar", Icons.Outlined.CalendarMonth, 5))
                add(QuickTool("Progress", Icons.Outlined.Timeline, 6))
                add(QuickTool("Profile", Icons.Outlined.Person, 7))
                add(QuickTool("Badges", Icons.Outlined.MilitaryTech, 6))
                if (appState.user?.role == "superadmin") add(QuickTool("Admin", Icons.Outlined.AdminPanelSettings, 8))
            }
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                tools.chunked(3).forEach { row ->
                    Row(horizontalArrangement = Arrangement.spacedBy(10.dp), modifier = Modifier.fillMaxWidth()) {
                        row.forEach { tool ->
                            QuickToolCard(tool = tool, onClick = { onNavigate(tool.tabIndex) }, modifier = Modifier.weight(1f))
                        }
                        repeat(3 - row.size) {
                            Spacer(Modifier.weight(1f))
                        }
                    }
                }
            }
        }
        item { SectionHeader("Recommended skills", "Based on categories and tags") }
        items(appState.skills.filter { it.type == "offered" && it.userId != appState.user?.id }.take(3)) { skill ->
            val existingRequest = appState.requests.firstOrNull {
                it.requesterId == appState.user?.id && (it.wantedSkillId == skill.id || it.offeredSkillId == skill.id)
            }
            SkillCard(
                skill = skill,
                bookmarked = appState.bookmarks.contains(skill.id),
                onBookmark = { scope.launch { appState.bookmark(skill.id) } },
                onRequest = { requestingSkill = skill },
                requestStatus = existingRequest?.status
            )
        }
        item {
            val unreadCount = appState.notifications.count { !it.isRead }
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                SectionHeader("Notifications", if (unreadCount > 0) "$unreadCount unread" else "You're all caught up")
                if (unreadCount > 0) {
                    TextButton(onClick = { scope.launch { appState.markAllNotificationsRead() } }) { Text("Mark all read") }
                }
            }
        }
        items(appState.notifications) { notification ->
            NotificationCard(notification = notification, onClick = { scope.launch { appState.markNotificationRead(notification.id) } })
        }
    }

    requestingSkill?.let { skill ->
        RequestSheet(appState = appState, skill = skill, onClose = { requestingSkill = null })
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun SkillsTab(appState: SkillSwapAppState) {
    var query by remember { mutableStateOf("") }
    var selectedType by remember { mutableStateOf("All") }
    var selectedCategory by remember { mutableStateOf("All") }
    var selectedSection by remember { mutableStateOf("Discover") }
    var showAdd by remember { mutableStateOf(false) }
    var showFilters by remember { mutableStateOf(false) }
    var editingSkill by remember { mutableStateOf<Skill?>(null) }
    var participantSkill by remember { mutableStateOf<Skill?>(null) }
    var requestingSkill by remember { mutableStateOf<Skill?>(null) }
    val scope = rememberCoroutineScope()
    val ownSkills = appState.skills.filter { it.userId == appState.user?.id }
    val discoverSkills = appState.skills.filter { it.userId != appState.user?.id }
    val savedSkills = appState.skills.filter { appState.bookmarks.contains(it.id) }
    val sourceSkills = when (selectedSection) {
        "My Skills" -> ownSkills
        "Saved" -> savedSkills
        else -> discoverSkills
    }
    val visible = sourceSkills.filter {
        val matchesQuery = "${it.title} ${it.description} ${it.categoryName} ${it.tags.joinToString()}".contains(query, ignoreCase = true)
        val matchesType = selectedType == "All" || it.type.equals(selectedType, ignoreCase = true)
        val matchesCategory = selectedCategory == "All" || it.categoryName == selectedCategory
        matchesQuery && matchesType && matchesCategory
    }

    Box(Modifier.fillMaxSize()) {
        Column(Modifier.fillMaxSize()) {
            Row(
                modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 8.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                SearchBox(query, { query = it }, "Search skills", Modifier.weight(1f))
                IconButton(onClick = { showAdd = true }) {
                    Icon(Icons.Outlined.Add, contentDescription = "Add skill")
                }
            }
            Row(Modifier.fillMaxWidth().padding(horizontal = 16.dp), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                FilterChip(selected = selectedSection == "Discover", onClick = { selectedSection = "Discover" }, label = { Text("Discover") }, modifier = Modifier.weight(1f))
                FilterChip(selected = selectedSection == "My Skills", onClick = { selectedSection = "My Skills" }, label = { Text("My skills") }, modifier = Modifier.weight(1f))
                FilterChip(selected = selectedSection == "Saved", onClick = { selectedSection = "Saved" }, label = { Text("Saved (${appState.bookmarks.size})") }, modifier = Modifier.weight(1f))
            }
            LazyColumn(contentPadding = PaddingValues(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                items(visible) { skill ->
                    val isOwner = skill.userId == appState.user?.id
                    val existingRequest = appState.requests.firstOrNull {
                        it.requesterId == appState.user?.id && (it.wantedSkillId == skill.id || it.offeredSkillId == skill.id)
                    }
                    SkillCard(
                        skill = skill,
                        bookmarked = appState.bookmarks.contains(skill.id),
                        onBookmark = { scope.launch { appState.bookmark(skill.id) } },
                        onRequest = { requestingSkill = skill },
                        isOwner = isOwner,
                        requestStatus = existingRequest?.status,
                        onEdit = { editingSkill = skill },
                        onDelete = { scope.launch { appState.deleteSkill(skill) } },
                        onParticipants = if (isOwner) ({ participantSkill = skill }) else null
                    )
                }
                if (visible.isEmpty()) item {
                    EmptyState(
                        when (selectedSection) {
                            "My Skills" -> "You have not created any skills yet."
                            "Saved" -> "You have not saved any skills yet."
                            else -> "No discoverable skills matched your search."
                        }
                    )
                }
            }
        }
        FloatingActionButton(
            onClick = { showFilters = true },
            modifier = Modifier.align(Alignment.BottomEnd).padding(18.dp)
        ) {
            Icon(Icons.Outlined.FilterList, contentDescription = "Filter skills")
        }
    }

    if (showAdd) {
        AddSkillSheet(appState, onClose = { showAdd = false })
    }
    editingSkill?.let { skill ->
        AddSkillSheet(appState, editingSkill = skill, onClose = { editingSkill = null })
    }
    participantSkill?.let { skill ->
        ParticipantsSheet(appState = appState, skill = skill, onClose = { participantSkill = null })
    }
    requestingSkill?.let { skill ->
        RequestSheet(appState = appState, skill = skill, onClose = { requestingSkill = null })
    }
    if (showFilters) {
        ModalBottomSheet(onDismissRequest = { showFilters = false }) {
            Column(Modifier.padding(20.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                Text("Filter skills", style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
                FilterStrip(
                    title = "Type",
                    options = listOf("All", "offered", "wanted"),
                    selected = selectedType,
                    onSelected = { selectedType = it }
                )
                FilterStrip(
                    title = "Category",
                    options = listOf("All") + appState.categories.map { it.name },
                    selected = selectedCategory,
                    onSelected = { selectedCategory = it }
                )
                Button(onClick = { showFilters = false }, modifier = Modifier.fillMaxWidth()) { Text("Apply filters") }
            }
        }
    }
}

@Composable
private fun FilterStrip(title: String, options: List<String>, selected: String, onSelected: (String) -> Unit) {
    LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        item {
            AssistChip(onClick = {}, label = {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Outlined.FilterList, contentDescription = null)
                    Spacer(Modifier.width(6.dp))
                    Text(title)
                }
            })
        }
        items(options) { option ->
            FilterChip(
                selected = selected == option,
                onClick = { onSelected(option) },
                label = { Text(option.replaceFirstChar { it.uppercase() }) }
            )
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun AddSkillSheet(appState: SkillSwapAppState, editingSkill: Skill? = null, onClose: () -> Unit) {
    var title by remember(editingSkill) { mutableStateOf(editingSkill?.title ?: "") }
    var type by remember(editingSkill) { mutableStateOf(editingSkill?.type ?: "offered") }
    var category by remember(editingSkill) { mutableStateOf(editingSkill?.categoryName ?: appState.categories.firstOrNull()?.name ?: "Development") }
    var level by remember(editingSkill) { mutableStateOf(editingSkill?.level ?: "Beginner") }
    var description by remember(editingSkill) { mutableStateOf(editingSkill?.description ?: "") }
    var tags by remember(editingSkill) { mutableStateOf(editingSkill?.tags?.joinToString(", ") ?: "") }
    val scope = rememberCoroutineScope()

    ModalBottomSheet(onDismissRequest = onClose) {
        Column(Modifier.padding(20.dp).verticalScroll(rememberScrollState()), verticalArrangement = Arrangement.spacedBy(12.dp)) {
            Text(if (editingSkill == null) "Create skill listing" else "Edit skill listing", style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
            OutlinedTextField(title, { title = it }, label = { Text("Title") }, modifier = Modifier.fillMaxWidth())
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
                FilterChip(
                    selected = type == "offered",
                    onClick = { type = "offered" },
                    label = { Text("Offered") },
                    leadingIcon = if (type == "offered") {
                        { Icon(Icons.Outlined.CheckCircle, contentDescription = null) }
                    } else null,
                    colors = FilterChipDefaults.filterChipColors(
                        selectedContainerColor = MaterialTheme.colorScheme.primaryContainer,
                        selectedLabelColor = MaterialTheme.colorScheme.onPrimaryContainer,
                        selectedLeadingIconColor = MaterialTheme.colorScheme.onPrimaryContainer
                    ),
                    modifier = Modifier.weight(1f)
                )
                FilterChip(
                    selected = type == "wanted",
                    onClick = { type = "wanted" },
                    label = { Text("Wanted") },
                    leadingIcon = if (type == "wanted") {
                        { Icon(Icons.Outlined.CheckCircle, contentDescription = null) }
                    } else null,
                    colors = FilterChipDefaults.filterChipColors(
                        selectedContainerColor = MaterialTheme.colorScheme.secondaryContainer,
                        selectedLabelColor = MaterialTheme.colorScheme.onSecondaryContainer,
                        selectedLeadingIconColor = MaterialTheme.colorScheme.onSecondaryContainer
                    ),
                    modifier = Modifier.weight(1f)
                )
            }
            DropdownField(
                label = "Category",
                value = category,
                options = appState.categories.map { it.name }.ifEmpty { listOf("Development", "Design", "Business", "Language") },
                onSelected = { category = it }
            )
            DropdownField(
                label = "Level",
                value = level,
                options = listOf("Beginner", "Intermediate", "Advanced"),
                onSelected = { level = it }
            )
            OutlinedTextField(description, { description = it }, label = { Text("Description") }, modifier = Modifier.fillMaxWidth(), minLines = 3)
            OutlinedTextField(tags, { tags = it }, label = { Text("Tags, comma separated") }, modifier = Modifier.fillMaxWidth())
            Button(
                onClick = {
                    scope.launch {
                        val saved = if (editingSkill == null) {
                            appState.addSkill(title, type, category, level, description, tags)
                        } else {
                            appState.updateSkill(editingSkill, title, type, category, level, description, tags)
                        }
                        if (saved) onClose()
                    }
                },
                enabled = title.isNotBlank() && description.isNotBlank(),
                modifier = Modifier.fillMaxWidth()
            ) { Text(if (editingSkill == null) "Save skill" else "Update skill") }
        }
    }
}

@Composable
private fun MatchesTab(appState: SkillSwapAppState) {
    var requestingSkill by remember { mutableStateOf<Skill?>(null) }
    val matches = appState.matches
    LazyColumn(contentPadding = PaddingValues(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
        item {
            Row(horizontalArrangement = Arrangement.spacedBy(10.dp), modifier = Modifier.fillMaxWidth()) {
                StatCard("Matches", matches.size.toString(), "Ready to request", Modifier.weight(1f))
                StatCard("Perfect", matches.count { it.isMutualMatch }.toString(), "Mutual matches", Modifier.weight(1f))
            }
        }
        item { SectionHeader("Skill based matches", "People who can help with your wanted skills") }
        items(matches) { match ->
            MatchCard(match, onRequest = { requestingSkill = match.toOfferedSkill() })
        }
        if (matches.isEmpty()) item { EmptyState("Add a wanted skill to get match suggestions.") }
    }
    requestingSkill?.let { skill ->
        RequestSheet(appState = appState, skill = skill, onClose = { requestingSkill = null })
    }
}

@Composable
private fun RequestsTab(appState: SkillSwapAppState) {
    val scope = rememberCoroutineScope()
    var selectedStatus by remember { mutableStateOf("All") }
    var reviewRequest by remember { mutableStateOf<ExchangeRequest?>(null) }
    val visibleRequests = appState.requests.filter { selectedStatus == "All" || it.status.equals(selectedStatus, ignoreCase = true) }
    LazyColumn(contentPadding = PaddingValues(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
        item {
            Row(horizontalArrangement = Arrangement.spacedBy(10.dp), modifier = Modifier.fillMaxWidth()) {
                StatCard("Pending", appState.requests.count { it.status == "pending" }.toString(), "Needs action", Modifier.weight(1f))
                StatCard("Active", appState.requests.count { it.status == "accepted" }.toString(), "Can message", Modifier.weight(1f))
            }
        }
        item {
            FilterStrip(
                title = "Status",
                options = listOf("All", "pending", "accepted", "completed", "declined"),
                selected = selectedStatus,
                onSelected = { selectedStatus = it }
            )
        }
        items(visibleRequests) { request ->
            RequestCard(
                request = request,
                currentUserId = appState.user?.id.orEmpty(),
                loading = appState.loading,
                onStatus = { status ->
                    scope.launch {
                        if (appState.updateRequest(request.id, status) && status == "completed") {
                            reviewRequest = request.copy(status = "completed")
                        }
                    }
                }
            )
        }
        if (visibleRequests.isEmpty()) item { EmptyState("No requests found for this status.") }
    }
    reviewRequest?.let { request ->
        ReviewSheet(
            request = request,
            onClose = { reviewRequest = null },
            onSubmit = { rating, comment ->
                scope.launch {
                    if (appState.createReview(request, rating, comment)) reviewRequest = null
                }
            }
        )
    }
}

@Composable
private fun ChatTab(appState: SkillSwapAppState) {
    var input by remember { mutableStateOf("") }
    var selectedRequestId by remember { mutableStateOf<String?>(null) }
    val scope = rememberCoroutineScope()
    val conversations = appState.requests.filter { it.status == "accepted" || it.status == "pending" }
    val selectedRequest = conversations.firstOrNull { it.id == selectedRequestId }
    val visibleMessages = appState.messages.filter { it.requestId == selectedRequestId }
    val currentUserId = appState.user?.id.orEmpty()

    LaunchedEffect(conversations.map { it.id }.joinToString()) {
        if (selectedRequestId == null && conversations.isNotEmpty()) {
            selectedRequestId = conversations.first().id
        }
    }

    LaunchedEffect(selectedRequestId) {
        selectedRequestId?.let {
            appState.openConversation(it)
            appState.loadMessages(it)
        }
    }

    Column(Modifier.fillMaxSize().padding(12.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
        if (conversations.isEmpty()) {
            EmptyState("No exchange requests yet. Request a skill first, then message the person here.")
            return@Column
        }

        if (selectedRequest == null) {
            EmptyState("Choose a person above to open the conversation.")
            return@Column
        }

        LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp), contentPadding = PaddingValues(horizontal = 2.dp)) {
            items(conversations) { request ->
                ConversationCard(
                    request = request,
                    currentUserId = currentUserId,
                    selected = selectedRequestId == request.id,
                    onClick = { selectedRequestId = request.id }
                )
            }
        }
        ChatHeaderCard(selectedRequest, currentUserId)

        Surface(
            modifier = Modifier.fillMaxWidth().weight(1f),
            shape = RoundedCornerShape(18.dp),
            color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.35f)
        ) {
            LazyColumn(
                modifier = Modifier.fillMaxSize().padding(12.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
            if (visibleMessages.isEmpty()) {
                item {
                    Box(Modifier.fillMaxWidth().padding(top = 32.dp), contentAlignment = Alignment.Center) {
                        Text("No messages yet. Start the conversation below.", color = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                }
            }
            items(visibleMessages) { message ->
                MessageBubble(
                    sender = message.senderName,
                    body = message.body,
                    isMine = message.senderName == appState.user?.fullName || message.senderName == "You"
                )
            }
            }
        }

        Row(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.CenterVertically) {
            OutlinedTextField(
                value = input,
                onValueChange = { input = it },
                placeholder = { Text("Write message to ${selectedRequest.otherName(currentUserId)}") },
                modifier = Modifier.weight(1f)
            )
            Button(
                onClick = {
                    if (input.isNotBlank()) {
                        val body = input
                        input = ""
                        scope.launch { appState.sendMessage(selectedRequest, body) }
                    }
                },
                enabled = input.isNotBlank() && !appState.loading
            ) {
                Icon(Icons.AutoMirrored.Outlined.Send, contentDescription = null)
                Spacer(Modifier.width(4.dp))
                Text(if (appState.loading) "Sending" else "Send")
            }
        }
    }
}

@Composable
private fun CalendarTab(appState: SkillSwapAppState) {
    val acceptedRequests = appState.requests.filter { it.status == "accepted" }
    var requestLabel by remember(acceptedRequests.size) {
        mutableStateOf(acceptedRequests.firstOrNull()?.let { "${it.requesterName} / ${it.receiverName}" } ?: "")
    }
    var title by remember { mutableStateOf("Skill exchange session") }
    var scheduledAt by remember { mutableStateOf("2026-07-27T10:00:00") }
    var duration by remember { mutableStateOf("60") }
    val selectedRequest = acceptedRequests.firstOrNull { "${it.requesterName} / ${it.receiverName}" == requestLabel }
    val scope = rememberCoroutineScope()

    LazyColumn(contentPadding = PaddingValues(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
        item { SectionHeader("Session calendar", "Schedule sessions from accepted requests") }
        item {
            Card(shape = RoundedCornerShape(18.dp), modifier = Modifier.fillMaxWidth()) {
                Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    if (acceptedRequests.isEmpty()) {
                        Text("Accept an exchange request first, then schedule a session here.", color = MaterialTheme.colorScheme.onSurfaceVariant)
                    } else {
                        DropdownField(
                            label = "Exchange",
                            value = requestLabel,
                            options = acceptedRequests.map { "${it.requesterName} / ${it.receiverName}" },
                            onSelected = { requestLabel = it }
                        )
                        OutlinedTextField(title, { title = it }, label = { Text("Session title") }, modifier = Modifier.fillMaxWidth())
                        OutlinedTextField(scheduledAt, { scheduledAt = it }, label = { Text("Date and time") }, supportingText = { Text("Example: 2026-07-27T10:00:00") }, modifier = Modifier.fillMaxWidth())
                        OutlinedTextField(duration, { duration = it.filter { char -> char.isDigit() }.take(3) }, label = { Text("Duration minutes") }, modifier = Modifier.fillMaxWidth())
                        Button(
                            onClick = {
                                selectedRequest?.let { request ->
                                    scope.launch { appState.createSession(request, title, scheduledAt, duration.toIntOrNull() ?: 60) }
                                }
                            },
                            enabled = selectedRequest != null && title.isNotBlank() && scheduledAt.isNotBlank() && !appState.loading,
                            modifier = Modifier.fillMaxWidth()
                        ) { Text(if (appState.loading) "Scheduling..." else "Schedule session") }
                    }
                }
            }
        }
        items(appState.sessions) { session ->
            val currentUserId = appState.user?.id.orEmpty()
            val canManage = session.status == "scheduled" && (session.hostId == currentUserId || session.learnerId == currentUserId)
            SessionCard(
                session = session,
                canManage = canManage,
                loading = appState.loading,
                onStatus = { status -> scope.launch { appState.updateSessionStatus(session, status) } }
            )
        }
        if (appState.sessions.isEmpty()) item { EmptyState("No scheduled sessions yet.") }
    }
}

@Composable
private fun SessionCard(session: LearningSession, canManage: Boolean, loading: Boolean, onStatus: (String) -> Unit) {
    Card(shape = RoundedCornerShape(18.dp), modifier = Modifier.fillMaxWidth()) {
        Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(session.title, fontWeight = FontWeight.Bold)
                    Text("${session.scheduledAt} - ${session.durationMinutes} min", color = MaterialTheme.colorScheme.onSurfaceVariant, style = MaterialTheme.typography.bodySmall)
                }
                StatusChip(session.status)
            }
            if (canManage) {
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    Button(onClick = { onStatus("completed") }, enabled = !loading) { Text("Complete") }
                    OutlinedButton(
                        onClick = { onStatus("cancelled") },
                        enabled = !loading,
                        colors = ButtonDefaults.outlinedButtonColors(contentColor = MaterialTheme.colorScheme.error)
                    ) { Text("Cancel") }
                }
            }
        }
    }
}

@Composable
private fun ProgressTab(appState: SkillSwapAppState) {
    val ownSkills = appState.skills.filter { it.userId == appState.user?.id }
    val participants = appState.participants
    var skillTitle by remember(ownSkills.size) { mutableStateOf(ownSkills.firstOrNull()?.title ?: "") }
    val selectedSkill = ownSkills.firstOrNull { it.title == skillTitle }
    val skillParticipants = selectedSkill?.let { skill -> participants.filter { it.skillId == skill.id } }.orEmpty()
    var participantName by remember(skillTitle, skillParticipants.size) { mutableStateOf(skillParticipants.firstOrNull()?.fullName ?: "") }
    val selectedParticipant = skillParticipants.firstOrNull { it.fullName == participantName }
    var percent by remember { mutableStateOf("50") }
    var notes by remember { mutableStateOf("") }
    var completionBadge by remember { mutableStateOf(completionBadges.first()) }
    val scope = rememberCoroutineScope()
    LaunchedEffect(selectedParticipant?.userId, selectedParticipant?.percent, selectedParticipant?.notes) {
        selectedParticipant?.let {
            percent = it.percent.toString()
            notes = it.notes
        }
    }

    LazyColumn(contentPadding = PaddingValues(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
        item { SectionHeader("Learning progress", "Update progress for learners in your accepted exchanges") }
        item {
            Card(shape = RoundedCornerShape(18.dp), modifier = Modifier.fillMaxWidth()) {
                Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    if (ownSkills.isEmpty()) {
                        Text("Create a skill and accept an exchange request before assigning progress.", color = MaterialTheme.colorScheme.onSurfaceVariant)
                    } else {
                        DropdownField(
                            label = "Your skill",
                            value = skillTitle.ifBlank { "Select skill" },
                            options = ownSkills.map { it.title },
                            onSelected = { skillTitle = it }
                        )
                        if (skillParticipants.isEmpty()) {
                            Text("No accepted participants for this skill yet.", color = MaterialTheme.colorScheme.onSurfaceVariant)
                        } else {
                            DropdownField(
                                label = "Participant",
                                value = participantName.ifBlank { "Select participant" },
                                options = skillParticipants.map { it.fullName },
                                onSelected = { participantName = it }
                            )
                            selectedParticipant?.let {
                                Text("Updating progress for ${it.fullName}", color = MaterialTheme.colorScheme.onSurfaceVariant)
                            }
                        }
                        OutlinedTextField(percent, { percent = it.filter { char -> char.isDigit() }.take(3) }, label = { Text("Completion %") }, modifier = Modifier.fillMaxWidth())
                        OutlinedTextField(notes, { notes = it }, label = { Text("Progress notes") }, modifier = Modifier.fillMaxWidth(), minLines = 2)
                        if ((percent.toIntOrNull() ?: 0) >= 100) {
                            DropdownField(
                                label = "Completion badge",
                                value = completionBadge,
                                options = completionBadges,
                                onSelected = { completionBadge = it }
                            )
                        }
                        Button(
                            onClick = {
                                val nextPercent = percent.toIntOrNull()?.coerceIn(0, 100) ?: 0
                                val selectedRequest = selectedParticipant?.let { participant ->
                                    appState.requests.firstOrNull { it.id == participant.requestId }
                                }
                                if (selectedSkill != null && selectedRequest != null) {
                                    scope.launch {
                                        appState.saveProgress(
                                            selectedSkill,
                                            selectedRequest,
                                            nextPercent,
                                            notes,
                                            if (nextPercent >= 100) completionBadge else ""
                                        )
                                    }
                                }
                            },
                            enabled = selectedSkill != null && selectedParticipant != null && !appState.loading,
                            modifier = Modifier.fillMaxWidth()
                        ) { Text(if (appState.loading) "Saving..." else "Save learner progress") }
                    }
                }
            }
        }
        items(participants) { participant ->
            ParticipantProgressCard(participant = participant, onOpen = {})
        }
        if (participants.isEmpty()) {
            item { EmptyState("No participant progress yet. Accepted learners will appear here.") }
        }
        item { SectionHeader("Badges", "${appState.user?.badges.orEmpty().size} earned") }
        item {
            val badges = appState.user?.badges.orEmpty()
            if (badges.isEmpty()) {
                EmptyState("No badges yet. Complete a skill exchange or receive a helpful review to earn one.")
            } else {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    badges.chunked(2).forEach { row ->
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
                            row.forEach { badge ->
                                BadgeCard(badge = badge, modifier = Modifier.weight(1f))
                            }
                            if (row.size == 1) Spacer(Modifier.weight(1f))
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun ProfileTab(appState: SkillSwapAppState) {
    var fullName by remember(appState.user) { mutableStateOf(appState.user?.fullName ?: "") }
    var location by remember(appState.user) { mutableStateOf(appState.user?.location ?: "") }
    var bio by remember(appState.user) { mutableStateOf(appState.user?.bio ?: "") }
    var availability by remember(appState.user) { mutableStateOf(appState.user?.availability ?: "") }
    var preferredMode by remember(appState.user) { mutableStateOf(appState.user?.preferredMode?.ifBlank { "online" } ?: "online") }
    var experienceLevel by remember(appState.user) { mutableStateOf(appState.user?.experienceLevel?.ifBlank { "Beginner" } ?: "Beginner") }
    var languages by remember(appState.user) { mutableStateOf(appState.user?.languages?.joinToString(", ") ?: "") }
    var currentPassword by remember { mutableStateOf("") }
    var newPassword by remember { mutableStateOf("") }
    var confirmPassword by remember { mutableStateOf("") }
    val scope = rememberCoroutineScope()

    LaunchedEffect(appState.user?.id) {
        appState.loadReviews()
    }

    val xp = appState.user?.xp ?: 0
    val level = appState.user?.level ?: 1
    val xpIntoLevel = xp % 100
    val streak = appState.user?.streakCount ?: 0
    val averageRating = appState.reviews.map { it.rating }.average().let { if (it.isNaN()) 0.0 else it }

    Column(Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
        Card(shape = RoundedCornerShape(20.dp), colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primaryContainer), modifier = Modifier.fillMaxWidth()) {
            Row(Modifier.padding(16.dp), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                Surface(shape = RoundedCornerShape(18.dp), color = MaterialTheme.colorScheme.primary) {
                    Icon(Icons.Outlined.Person, contentDescription = null, modifier = Modifier.padding(14.dp).size(32.dp), tint = MaterialTheme.colorScheme.onPrimary)
                }
                Column {
                    Text(appState.user?.fullName ?: "SkillSwap user", style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
                    Text(appState.user?.email.orEmpty(), color = MaterialTheme.colorScheme.onPrimaryContainer)
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        AssistChip(onClick = {}, label = { Text(appState.user?.role ?: "user") })
                        AssistChip(onClick = {}, label = { Text("${appState.user?.badges.orEmpty().size} badges") })
                    }
                }
            }
        }
        Card(shape = RoundedCornerShape(18.dp), modifier = Modifier.fillMaxWidth()) {
            Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                SectionHeader("Level & streak", "Earn XP from skills, badges and completed exchanges")
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                    Surface(shape = RoundedCornerShape(12.dp), color = MaterialTheme.colorScheme.secondaryContainer) {
                        Box(modifier = Modifier.size(48.dp), contentAlignment = Alignment.Center) {
                            Text(level.toString(), style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Black, color = MaterialTheme.colorScheme.onSecondaryContainer)
                        }
                    }
                    Column(modifier = Modifier.weight(1f)) {
                        Text("Level $level", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        Text("$xp XP", style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Black)
                        Text("$xpIntoLevel / 100 XP to level ${level + 1}", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        LinearProgressIndicator(progress = { xpIntoLevel / 100f }, modifier = Modifier.fillMaxWidth())
                    }
                }
                AssistChip(
                    onClick = {},
                    label = { Text("$streak-day streak") },
                    colors = AssistChipDefaults.assistChipColors(
                        containerColor = MaterialTheme.colorScheme.tertiaryContainer,
                        labelColor = MaterialTheme.colorScheme.onTertiaryContainer
                    )
                )
            }
        }
        Card(shape = RoundedCornerShape(18.dp), modifier = Modifier.fillMaxWidth()) {
            Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                SectionHeader("Public profile", "Shown to people you exchange skills with")
                OutlinedTextField(fullName, { fullName = it }, label = { Text("Full name") }, modifier = Modifier.fillMaxWidth())
                OutlinedTextField(location, { location = it }, label = { Text("Location") }, modifier = Modifier.fillMaxWidth())
                OutlinedTextField(bio, { bio = it }, label = { Text("Bio") }, modifier = Modifier.fillMaxWidth(), minLines = 4)
                OutlinedTextField(availability, { availability = it }, label = { Text("Availability") }, modifier = Modifier.fillMaxWidth())
                DropdownField(label = "Preferred learning mode", value = preferredMode, options = listOf("online", "offline", "hybrid"), onSelected = { preferredMode = it })
                DropdownField(label = "Experience level", value = experienceLevel, options = listOf("Beginner", "Intermediate", "Advanced", "Expert"), onSelected = { experienceLevel = it })
                OutlinedTextField(languages, { languages = it }, label = { Text("Languages") }, modifier = Modifier.fillMaxWidth(), supportingText = { Text("Comma separated") })
                Button(
                    onClick = {
                        scope.launch {
                            appState.updateProfile(fullName, location, bio, availability, preferredMode, languages, experienceLevel)
                        }
                    },
                    enabled = !appState.loading,
                    modifier = Modifier.fillMaxWidth()
                ) { Text(if (appState.loading) "Saving..." else "Save profile") }
            }
        }
        Card(shape = RoundedCornerShape(18.dp), modifier = Modifier.fillMaxWidth()) {
            Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                SectionHeader("Reviews received", if (appState.reviews.isNotEmpty()) "%.1f average (%d reviews)".format(averageRating, appState.reviews.size) else "No reviews yet")
                if (appState.reviews.isEmpty()) {
                    Text("Complete exchanges to start collecting reviews.", color = MaterialTheme.colorScheme.onSurfaceVariant)
                } else {
                    appState.reviews.take(5).forEach { review ->
                        Surface(shape = RoundedCornerShape(12.dp), color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.4f), modifier = Modifier.fillMaxWidth()) {
                            Column(Modifier.padding(12.dp)) {
                                Text("★".repeat(review.rating) + "☆".repeat(5 - review.rating), color = MaterialTheme.colorScheme.tertiary)
                                if (review.comment.isNotBlank()) {
                                    Text(review.comment, color = MaterialTheme.colorScheme.onSurfaceVariant, style = MaterialTheme.typography.bodySmall)
                                }
                            }
                        }
                    }
                }
            }
        }
        Card(shape = RoundedCornerShape(18.dp), modifier = Modifier.fillMaxWidth()) {
            Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                SectionHeader("Security", "Change your account password")
                OutlinedTextField(currentPassword, { currentPassword = it }, label = { Text("Current password") }, modifier = Modifier.fillMaxWidth())
                OutlinedTextField(newPassword, { newPassword = it }, label = { Text("New password") }, modifier = Modifier.fillMaxWidth())
                OutlinedTextField(confirmPassword, { confirmPassword = it }, label = { Text("Confirm new password") }, modifier = Modifier.fillMaxWidth())
                Button(
                    onClick = {
                        scope.launch {
                            appState.changePassword(currentPassword, newPassword, confirmPassword)
                            currentPassword = ""
                            newPassword = ""
                            confirmPassword = ""
                        }
                    },
                    enabled = currentPassword.isNotBlank() && newPassword.length >= 8 && confirmPassword == newPassword && !appState.loading,
                    modifier = Modifier.fillMaxWidth()
                ) { Text(if (appState.loading) "Updating..." else "Change password") }
            }
        }
        Text(appState.message, color = MaterialTheme.colorScheme.onSurfaceVariant)
    }
}

@Composable
private fun AdminTab(appState: SkillSwapAppState) {
    if (appState.user?.role != "superadmin") {
        LazyColumn(contentPadding = PaddingValues(16.dp)) {
            item { EmptyState("Superadmin access is required.") }
        }
        return
    }
    LazyColumn(contentPadding = PaddingValues(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
        item { SectionHeader("Superadmin dashboard", "Manage users, roles, categories and platform overview") }
        item {
            Row(horizontalArrangement = Arrangement.spacedBy(12.dp), modifier = Modifier.fillMaxWidth()) {
                StatCard("Users", appState.users.size.toString(), "Registered", Modifier.weight(1f))
                StatCard("Skills", appState.skills.size.toString(), "Listings", Modifier.weight(1f))
            }
        }
        items(appState.users) { user ->
            InfoCard(user.fullName, "${user.email} - ${user.role} - ${user.location}")
        }
        item { SectionHeader("Categories") }
        items(appState.categories) { category ->
            InfoCard(category.name, category.description)
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun ParticipantsSheet(appState: SkillSwapAppState, skill: Skill, onClose: () -> Unit) {
    val participants = appState.participants.filter { it.skillId == skill.id }
    var selectedUserId by remember(skill.id, participants.size) { mutableStateOf(participants.firstOrNull()?.userId.orEmpty()) }
    val selectedParticipant = participants.firstOrNull { it.userId == selectedUserId }
    var percent by remember(selectedParticipant?.userId, selectedParticipant?.percent) { mutableStateOf((selectedParticipant?.percent ?: 0).toString()) }
    var notes by remember(selectedParticipant?.userId, selectedParticipant?.notes) { mutableStateOf(selectedParticipant?.notes.orEmpty()) }
    var completionBadge by remember { mutableStateOf(completionBadges.first()) }
    val scope = rememberCoroutineScope()

    ModalBottomSheet(onDismissRequest = onClose) {
        Column(Modifier.padding(20.dp).verticalScroll(rememberScrollState()), verticalArrangement = Arrangement.spacedBy(12.dp)) {
            Text("Participants", style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
            Text(skill.title, color = MaterialTheme.colorScheme.onSurfaceVariant)
            if (participants.isEmpty()) {
                EmptyState("No accepted participants yet. Accept a request first, then learners will appear here.")
            } else {
                DropdownField(
                    label = "Participant",
                    value = selectedParticipant?.fullName ?: "Select participant",
                    options = participants.map { it.fullName },
                    onSelected = { name ->
                        selectedUserId = participants.firstOrNull { it.fullName == name }?.userId.orEmpty()
                    }
                )
                selectedParticipant?.let { participant ->
                    ParticipantProgressCard(participant = participant, onOpen = {})
                    OutlinedTextField(
                        value = percent,
                        onValueChange = { percent = it.filter { char -> char.isDigit() }.take(3) },
                        label = { Text("Completion %") },
                        modifier = Modifier.fillMaxWidth()
                    )
                    OutlinedTextField(notes, { notes = it }, label = { Text("Progress notes") }, modifier = Modifier.fillMaxWidth(), minLines = 2)
                    if ((percent.toIntOrNull() ?: 0) >= 100) {
                        DropdownField(
                            label = "Completion badge",
                            value = completionBadge,
                            options = completionBadges,
                            onSelected = { completionBadge = it }
                        )
                    }
                    Button(
                        onClick = {
                            val nextPercent = percent.toIntOrNull()?.coerceIn(0, 100) ?: 0
                            val request = appState.requests.firstOrNull { it.id == participant.requestId }
                            scope.launch {
                                appState.saveProgress(
                                    skill,
                                    request,
                                    nextPercent,
                                    notes,
                                    if (nextPercent >= 100) completionBadge else ""
                                )
                            }
                        },
                        enabled = !appState.loading,
                        modifier = Modifier.fillMaxWidth()
                    ) { Text(if (appState.loading) "Saving..." else "Save progress for ${participant.fullName}") }
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun RequestSheet(appState: SkillSwapAppState, skill: Skill, onClose: () -> Unit) {
    val myOfferedSkills = appState.skills.filter { it.userId == appState.user?.id && it.type == "offered" }
    var mode by remember(skill.id) { mutableStateOf("direct") }
    var offeredSkillId by remember(skill.id) { mutableStateOf(myOfferedSkills.firstOrNull()?.id ?: "") }
    var message by remember(skill.id) { mutableStateOf("") }
    var sending by remember { mutableStateOf(false) }
    val scope = rememberCoroutineScope()
    val defaultMessage = if (mode == "exchange") {
        "I'd like to learn ${skill.title} in exchange for teaching you one of my skills."
    } else {
        "I'd like to learn ${skill.title} from you."
    }

    ModalBottomSheet(onDismissRequest = onClose) {
        Column(Modifier.padding(20.dp).verticalScroll(rememberScrollState()), verticalArrangement = Arrangement.spacedBy(12.dp)) {
            Text("Request \"${skill.title}\"", style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
            Row(horizontalArrangement = Arrangement.spacedBy(10.dp), modifier = Modifier.fillMaxWidth()) {
                Card(
                    onClick = { mode = "direct" },
                    modifier = Modifier.weight(1f),
                    colors = CardDefaults.cardColors(
                        containerColor = if (mode == "direct") MaterialTheme.colorScheme.primaryContainer else MaterialTheme.colorScheme.surface
                    )
                ) {
                    Column(Modifier.padding(12.dp)) {
                        Text("Direct teaching", fontWeight = FontWeight.Bold, style = MaterialTheme.typography.bodyMedium)
                        Text("Ask to learn - no skill offered back.", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                }
                Card(
                    onClick = { if (myOfferedSkills.isNotEmpty()) mode = "exchange" },
                    modifier = Modifier.weight(1f),
                    colors = CardDefaults.cardColors(
                        containerColor = if (mode == "exchange") MaterialTheme.colorScheme.primaryContainer else MaterialTheme.colorScheme.surface
                    )
                ) {
                    Column(Modifier.padding(12.dp)) {
                        Text("Skill exchange", fontWeight = FontWeight.Bold, style = MaterialTheme.typography.bodyMedium)
                        Text(
                            if (myOfferedSkills.isNotEmpty()) "Offer one of your skills in return." else "Add an offered skill first.",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }
            if (mode == "exchange") {
                DropdownField(
                    label = "Skill you'll teach in return",
                    value = myOfferedSkills.firstOrNull { it.id == offeredSkillId }?.title ?: "Select a skill",
                    options = myOfferedSkills.map { it.title },
                    onSelected = { title -> offeredSkillId = myOfferedSkills.firstOrNull { it.title == title }?.id.orEmpty() }
                )
            }
            OutlinedTextField(
                value = message,
                onValueChange = { message = it },
                label = { Text("Message") },
                placeholder = { Text(defaultMessage) },
                modifier = Modifier.fillMaxWidth(),
                minLines = 2
            )
            Button(
                onClick = {
                    sending = true
                    scope.launch {
                        val sent = appState.requestSkill(
                            skill,
                            offeredSkillId = if (mode == "exchange") offeredSkillId else null,
                            message = message.trim().ifBlank { defaultMessage }
                        )
                        sending = false
                        if (sent) onClose()
                    }
                },
                enabled = !sending && (mode != "exchange" || offeredSkillId.isNotBlank()),
                modifier = Modifier.fillMaxWidth()
            ) { Text(if (sending) "Sending..." else "Send request") }
        }
    }
}

@Composable
private fun ParticipantProgressCard(participant: SkillParticipant, onOpen: () -> Unit) {
    Card(onClick = onOpen, shape = RoundedCornerShape(16.dp), modifier = Modifier.fillMaxWidth()) {
        Column(Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(participant.fullName, fontWeight = FontWeight.Bold, maxLines = 1, overflow = TextOverflow.Ellipsis)
                    Text(participant.skillTitle, color = MaterialTheme.colorScheme.onSurfaceVariant, style = MaterialTheme.typography.bodySmall, maxLines = 1, overflow = TextOverflow.Ellipsis)
                }
                AssistChip(
                    onClick = {},
                    label = { Text(if (participant.percent >= 100) "Completed" else "${participant.percent}%") }
                )
            }
            Text("Learning completion", color = MaterialTheme.colorScheme.onSurfaceVariant, style = MaterialTheme.typography.labelMedium)
            if (participant.notes.isNotBlank()) {
                Text(participant.notes, color = MaterialTheme.colorScheme.onSurfaceVariant, style = MaterialTheme.typography.bodySmall, maxLines = 2, overflow = TextOverflow.Ellipsis)
            }
            LinearProgressIndicator(progress = { participant.percent / 100f }, modifier = Modifier.fillMaxWidth())
        }
    }
}

@Composable
private fun BadgeCard(badge: String, modifier: Modifier = Modifier) {
    Card(
        modifier = modifier,
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.tertiaryContainer)
    ) {
        Row(
            Modifier.fillMaxWidth().padding(12.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Surface(shape = RoundedCornerShape(14.dp), color = MaterialTheme.colorScheme.tertiary) {
                Icon(
                    Icons.Outlined.MilitaryTech,
                    contentDescription = null,
                    modifier = Modifier.padding(8.dp).size(20.dp),
                    tint = MaterialTheme.colorScheme.onTertiary
                )
            }
            Column(modifier = Modifier.weight(1f)) {
                Text(badge, fontWeight = FontWeight.Bold, maxLines = 1, overflow = TextOverflow.Ellipsis)
                Text("Achievement", color = MaterialTheme.colorScheme.onTertiaryContainer, style = MaterialTheme.typography.bodySmall)
            }
        }
    }
}

@Composable
private fun InfoCard(title: String, body: String) {
    Card(shape = RoundedCornerShape(18.dp), modifier = Modifier.fillMaxWidth()) {
        Column(Modifier.padding(16.dp)) {
            Text(title, fontWeight = FontWeight.Bold)
            Text(body, color = MaterialTheme.colorScheme.onSurfaceVariant, maxLines = 4, overflow = TextOverflow.Ellipsis)
        }
    }
}

@Composable
private fun NotificationCard(notification: com.example.skillswap.data.NotificationItem, onClick: () -> Unit) {
    Card(
        onClick = onClick,
        shape = RoundedCornerShape(18.dp),
        colors = CardDefaults.cardColors(
            containerColor = if (notification.isRead) MaterialTheme.colorScheme.surface else MaterialTheme.colorScheme.primaryContainer
        ),
        modifier = Modifier.fillMaxWidth()
    ) {
        Row(Modifier.padding(16.dp), horizontalArrangement = Arrangement.spacedBy(10.dp), verticalAlignment = Alignment.CenterVertically) {
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    notification.title,
                    fontWeight = FontWeight.Bold,
                    color = if (notification.isRead) MaterialTheme.colorScheme.onSurface else MaterialTheme.colorScheme.onPrimaryContainer
                )
                Text(
                    notification.body,
                    maxLines = 3,
                    overflow = TextOverflow.Ellipsis,
                    color = if (notification.isRead) MaterialTheme.colorScheme.onSurfaceVariant else MaterialTheme.colorScheme.onPrimaryContainer
                )
            }
            if (!notification.isRead) {
                Surface(shape = RoundedCornerShape(50), color = MaterialTheme.colorScheme.primary, modifier = Modifier.size(10.dp)) {}
            }
        }
    }
}

@Composable
private fun QuickToolCard(tool: QuickTool, onClick: () -> Unit, modifier: Modifier = Modifier) {
    Card(
        onClick = onClick,
        modifier = modifier,
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
    ) {
        Column(
            modifier = Modifier.fillMaxWidth().padding(vertical = 14.dp, horizontal = 8.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Surface(
                shape = RoundedCornerShape(14.dp),
                color = MaterialTheme.colorScheme.primaryContainer
            ) {
                Icon(
                    imageVector = tool.icon,
                    contentDescription = null,
                    modifier = Modifier.padding(10.dp).size(26.dp),
                    tint = MaterialTheme.colorScheme.onPrimaryContainer
                )
            }
            Text(
                tool.title,
                style = MaterialTheme.typography.bodyMedium,
                fontWeight = FontWeight.SemiBold,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun DropdownField(label: String, value: String, options: List<String>, onSelected: (String) -> Unit) {
    var expanded by remember { mutableStateOf(false) }
    ExposedDropdownMenuBox(
        expanded = expanded,
        onExpandedChange = { expanded = !expanded }
    ) {
        OutlinedTextField(
            value = value,
            onValueChange = {},
            readOnly = true,
            label = { Text(label) },
            trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = expanded) },
            modifier = Modifier.menuAnchor(ExposedDropdownMenuAnchorType.PrimaryNotEditable).fillMaxWidth()
        )
        ExposedDropdownMenu(expanded = expanded, onDismissRequest = { expanded = false }) {
            options.forEach { option ->
                DropdownMenuItem(
                    text = { Text(option) },
                    onClick = {
                        onSelected(option)
                        expanded = false
                    }
                )
            }
        }
    }
}

@Composable
private fun MatchPreviewCard(wantedTitle: String, offeredTitle: String, ownerName: String, onOpen: () -> Unit) {
    Card(shape = RoundedCornerShape(16.dp), modifier = Modifier.fillMaxWidth()) {
        Row(
            modifier = Modifier.fillMaxWidth().padding(14.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(3.dp)) {
                Text(wantedTitle, style = MaterialTheme.typography.labelLarge, color = MaterialTheme.colorScheme.onSurfaceVariant)
                Text(offeredTitle, fontWeight = FontWeight.Bold, maxLines = 1, overflow = TextOverflow.Ellipsis)
                Text("By $ownerName", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
            IconButton(onClick = onOpen) {
                Icon(Icons.AutoMirrored.Outlined.ArrowForward, contentDescription = "Open matches")
            }
        }
    }
}

@Composable
private fun MessageBubble(sender: String, body: String, isMine: Boolean) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = if (isMine) Arrangement.End else Arrangement.Start
    ) {
        Surface(
            modifier = Modifier.fillMaxWidth(0.86f),
            shape = RoundedCornerShape(16.dp),
            color = if (isMine) MaterialTheme.colorScheme.primaryContainer else MaterialTheme.colorScheme.surface
        ) {
            Column(Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                Text(
                    if (isMine) "You" else sender,
                    style = MaterialTheme.typography.labelMedium,
                    fontWeight = FontWeight.Bold,
                    color = if (isMine) MaterialTheme.colorScheme.onPrimaryContainer else MaterialTheme.colorScheme.primary
                )
                Text(
                    body,
                    color = if (isMine) MaterialTheme.colorScheme.onPrimaryContainer else MaterialTheme.colorScheme.onSurface
                )
            }
        }
    }
}

@Composable
private fun ConversationCard(request: ExchangeRequest, currentUserId: String, selected: Boolean, onClick: () -> Unit) {
    Card(
        onClick = onClick,
        shape = RoundedCornerShape(18.dp),
        colors = CardDefaults.cardColors(
            containerColor = if (selected) MaterialTheme.colorScheme.primaryContainer else MaterialTheme.colorScheme.surface
        ),
        modifier = Modifier.width(170.dp)
    ) {
        Row(
            Modifier.padding(12.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Surface(shape = RoundedCornerShape(50), color = MaterialTheme.colorScheme.primary) {
                Text(
                    request.otherName(currentUserId).take(1).uppercase(),
                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                    color = MaterialTheme.colorScheme.onPrimary,
                    fontWeight = FontWeight.Bold
                )
            }
            Column(modifier = Modifier.weight(1f)) {
                Text(request.otherName(currentUserId), fontWeight = FontWeight.Bold, maxLines = 1, overflow = TextOverflow.Ellipsis)
                Text(request.status.replaceFirstChar { it.uppercase() }, color = MaterialTheme.colorScheme.onSurfaceVariant, style = MaterialTheme.typography.bodySmall)
            }
        }
    }
}

@Composable
private fun ChatHeaderCard(request: ExchangeRequest, currentUserId: String) {
    Card(shape = RoundedCornerShape(16.dp), modifier = Modifier.fillMaxWidth()) {
        Row(
            modifier = Modifier.fillMaxWidth().padding(14.dp),
            horizontalArrangement = Arrangement.spacedBy(10.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Surface(shape = RoundedCornerShape(14.dp), color = MaterialTheme.colorScheme.primaryContainer) {
                Icon(Icons.Outlined.Groups, contentDescription = null, modifier = Modifier.padding(10.dp), tint = MaterialTheme.colorScheme.onPrimaryContainer)
            }
            Column(modifier = Modifier.weight(1f)) {
                Text(request.otherName(currentUserId), fontWeight = FontWeight.Bold)
                Text("Skill exchange conversation", color = MaterialTheme.colorScheme.onSurfaceVariant, maxLines = 1, overflow = TextOverflow.Ellipsis)
            }
            StatusChip(request.status)
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun ReviewSheet(request: ExchangeRequest, onClose: () -> Unit, onSubmit: (Int, String) -> Unit) {
    var rating by remember { mutableStateOf(5) }
    var comment by remember { mutableStateOf("Helpful mentor") }
    ModalBottomSheet(onDismissRequest = onClose) {
        Column(Modifier.padding(20.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
            Text("Review this exchange", style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
            Text("High ratings can help the other user earn the Helpful Mentor badge.", color = MaterialTheme.colorScheme.onSurfaceVariant)
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                (1..5).forEach { value ->
                    FilterChip(
                        selected = rating == value,
                        onClick = { rating = value },
                        label = { Text(value.toString()) },
                        leadingIcon = if (rating == value) {
                            { Icon(Icons.Outlined.Star, contentDescription = null) }
                        } else null
                    )
                }
            }
            OutlinedTextField(comment, { comment = it }, label = { Text("Feedback") }, modifier = Modifier.fillMaxWidth(), minLines = 3)
            Button(onClick = { onSubmit(rating, comment) }, modifier = Modifier.fillMaxWidth()) { Text("Submit review") }
        }
    }
}

private fun SkillMatch.toOfferedSkill() = Skill(
    id = offeredSkillId,
    userId = offeredUserId,
    ownerName = offeredOwnerName,
    title = offeredTitle,
    description = offeredDescription,
    type = "offered",
    categoryName = offeredCategoryName,
    level = offeredLevel,
    tags = offeredTags
)

@Composable
private fun MatchCard(match: SkillMatch, onRequest: () -> Unit) {
    Card(shape = RoundedCornerShape(18.dp), modifier = Modifier.fillMaxWidth()) {
        Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                Column(modifier = Modifier.weight(1f)) {
                    Text("You want", color = MaterialTheme.colorScheme.onSurfaceVariant, style = MaterialTheme.typography.bodySmall)
                    Text(match.wantedTitle, fontWeight = FontWeight.Bold)
                }
                if (match.isMutualMatch) {
                    AssistChip(
                        onClick = {},
                        label = { Text("Perfect match") },
                        colors = AssistChipDefaults.assistChipColors(
                            containerColor = MaterialTheme.colorScheme.tertiaryContainer,
                            labelColor = MaterialTheme.colorScheme.onTertiaryContainer
                        )
                    )
                } else {
                    AssistChip(onClick = {}, label = { Text("Suggested") })
                }
            }
            Surface(shape = RoundedCornerShape(14.dp), color = MaterialTheme.colorScheme.primaryContainer, modifier = Modifier.fillMaxWidth()) {
                Column(Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    Text("Best match", style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.onPrimaryContainer)
                    Text(match.offeredTitle, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.onPrimaryContainer)
                    Text("${match.offeredOwnerName} - ${match.offeredOwnerLocation}", color = MaterialTheme.colorScheme.onPrimaryContainer)
                    Text(match.matchReason, color = MaterialTheme.colorScheme.onPrimaryContainer, style = MaterialTheme.typography.bodySmall)
                }
            }
            Button(onClick = onRequest, modifier = Modifier.align(Alignment.End)) { Text("Request") }
        }
    }
}

@Composable
private fun RequestCard(request: ExchangeRequest, currentUserId: String, loading: Boolean, onStatus: (String) -> Unit) {
    val isReceiver = request.receiverId == currentUserId
    val isRequester = request.requesterId == currentUserId
    Card(shape = RoundedCornerShape(18.dp), modifier = Modifier.fillMaxWidth()) {
        Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(if (isRequester) "Requested ${request.receiverName}" else "${request.requesterName} requested you", fontWeight = FontWeight.Bold)
                    Text(
                        when {
                            isRequester && request.status == "pending" -> "Waiting for ${request.receiverName} to accept"
                            isReceiver && request.status == "pending" -> "Accept or decline this request"
                            request.status == "accepted" -> "Accepted - you can message and schedule"
                            request.status == "completed" -> "Completed - review can be submitted"
                            else -> "Skill exchange request"
                        },
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        style = MaterialTheme.typography.bodySmall
                    )
                }
                StatusChip(request.status)
            }
            Text(request.message, color = MaterialTheme.colorScheme.onSurfaceVariant)
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                if (isReceiver && request.status == "pending") {
                    Button(
                        onClick = { onStatus("accepted") },
                        enabled = !loading
                    ) {
                        Icon(Icons.Outlined.CheckCircle, contentDescription = null)
                        Spacer(Modifier.width(4.dp))
                        Text("Accept")
                    }
                    OutlinedButton(
                        onClick = { onStatus("declined") },
                        enabled = !loading,
                        colors = ButtonDefaults.outlinedButtonColors(contentColor = MaterialTheme.colorScheme.error)
                    ) { Text("Decline") }
                }
                if (request.status == "accepted") {
                    OutlinedButton(
                        onClick = { onStatus("completed") },
                        enabled = !loading
                    ) {
                        Text("Complete")
                        Spacer(Modifier.width(4.dp))
                        Icon(Icons.AutoMirrored.Outlined.ArrowForward, contentDescription = null)
                    }
                }
                if (isRequester && request.status == "pending") {
                    AssistChip(onClick = {}, label = { Text("Pending approval") })
                }
            }
        }
    }
}

@Composable
private fun StatusChip(status: String) {
    val scheme = MaterialTheme.colorScheme
    AssistChip(
        onClick = {},
        label = { Text(status.uppercase()) },
        colors = AssistChipDefaults.assistChipColors(
            containerColor = when (status.lowercase()) {
                "accepted" -> scheme.primaryContainer
                "declined" -> scheme.errorContainer
                "completed" -> scheme.tertiaryContainer
                else -> scheme.secondaryContainer
            },
            labelColor = when (status.lowercase()) {
                "accepted" -> scheme.onPrimaryContainer
                "declined" -> scheme.onErrorContainer
                "completed" -> scheme.onTertiaryContainer
                else -> scheme.onSecondaryContainer
            }
        )
    )
}

private fun ExchangeRequest.otherName(currentUserId: String): String =
    if (requesterId == currentUserId) receiverName.ifBlank { "Skill owner" } else requesterName.ifBlank { "Learner" }
