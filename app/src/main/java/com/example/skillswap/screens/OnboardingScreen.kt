package com.example.skillswap.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Check
import androidx.compose.material3.AssistChip
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExposedDropdownMenuBox
import androidx.compose.material3.ExposedDropdownMenuAnchorType
import androidx.compose.material3.ExposedDropdownMenuDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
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
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.navigation.NavController
import com.example.skillswap.data.Skill
import com.example.skillswap.navigation.Routes
import com.example.skillswap.state.SkillSwapAppState
import kotlinx.coroutines.launch

private val MODES = listOf("online", "offline", "hybrid")
private val EXPERIENCE_LEVELS = listOf("Beginner", "Intermediate", "Advanced", "Expert")
private val STEP_TITLES = listOf("Profile", "Skills you teach", "Skills you want to learn", "Done")

@Composable
fun OnboardingScreen(navController: NavController, appState: SkillSwapAppState) {
    var step by remember { mutableIntStateOf(0) }
    val scope = rememberCoroutineScope()

    LaunchedEffect(Unit) {
        appState.refresh()
    }

    val ownSkills = appState.skills.filter { it.userId == appState.user?.id }
    val offeredSkills = ownSkills.filter { it.type == "offered" }
    val wantedSkills = ownSkills.filter { it.type == "wanted" }

    Column(Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(20.dp), verticalArrangement = Arrangement.spacedBy(20.dp)) {
        Column {
            Text("SkillSwap", style = MaterialTheme.typography.headlineMedium, fontWeight = FontWeight.Black)
            Text("Let's set up your profile so we can find your best matches.", color = MaterialTheme.colorScheme.onSurfaceVariant)
        }

        Stepper(steps = STEP_TITLES, current = step)

        when (step) {
            0 -> ProfileStep(appState, onContinue = { step = 1 })
            1 -> SkillStep(
                appState = appState,
                type = "offered",
                title = "What can you teach?",
                description = "Add at least one skill you can mentor others in.",
                added = offeredSkills,
                onBack = { step = 0 },
                onContinue = { step = 2 }
            )
            2 -> SkillStep(
                appState = appState,
                type = "wanted",
                title = "What do you want to learn?",
                description = "Add at least one skill you'd like help with - this powers your matches.",
                added = wantedSkills,
                onBack = { step = 1 },
                onContinue = { step = 3 }
            )
            3 -> DoneStep(
                onFinish = {
                    scope.launch { appState.refresh() }
                    navController.navigate(Routes.DASHBOARD) { popUpTo(Routes.ONBOARDING) { inclusive = true } }
                }
            )
        }
    }
}

@Composable
private fun Stepper(steps: List<String>, current: Int) {
    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        steps.forEachIndexed { index, label ->
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                Surface(
                    shape = CircleShape,
                    color = if (index <= current) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.surfaceVariant
                ) {
                    StepBadge(index, current)
                }
                Text(
                    label,
                    style = MaterialTheme.typography.labelMedium,
                    color = if (index == current) MaterialTheme.colorScheme.onSurface else MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
    }
}

@Composable
private fun StepBadge(index: Int, current: Int) {
    androidx.compose.foundation.layout.Box(
        modifier = Modifier.size(24.dp),
        contentAlignment = Alignment.Center
    ) {
        if (index < current) {
            Icon(Icons.Outlined.Check, contentDescription = null, tint = MaterialTheme.colorScheme.onPrimary, modifier = Modifier.size(14.dp))
        } else {
            Text(
                (index + 1).toString(),
                style = MaterialTheme.typography.labelSmall,
                color = if (index <= current) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}

@Composable
private fun ProfileStep(appState: SkillSwapAppState, onContinue: () -> Unit) {
    val user = appState.user
    var bio by remember(user) { mutableStateOf(user?.bio ?: "") }
    var location by remember(user) { mutableStateOf(user?.location ?: "") }
    var availability by remember(user) { mutableStateOf(user?.availability ?: "") }
    var preferredMode by remember(user) { mutableStateOf(user?.preferredMode?.ifBlank { "online" } ?: "online") }
    var experienceLevel by remember(user) { mutableStateOf(user?.experienceLevel?.ifBlank { "Beginner" } ?: "Beginner") }
    var languages by remember(user) { mutableStateOf(user?.languages?.joinToString(", ") ?: "") }
    val scope = rememberCoroutineScope()

    Card(shape = RoundedCornerShape(18.dp), modifier = Modifier.fillMaxWidth()) {
        Column(Modifier.padding(18.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
            OutlinedTextField(bio, { bio = it }, label = { Text("Bio") }, modifier = Modifier.fillMaxWidth(), minLines = 3, placeholder = { Text("Tell people what you're passionate about teaching or learning") })
            OutlinedTextField(location, { location = it }, label = { Text("Location") }, modifier = Modifier.fillMaxWidth(), placeholder = { Text("City, Country") })
            OutlinedTextField(availability, { availability = it }, label = { Text("Availability") }, modifier = Modifier.fillMaxWidth(), placeholder = { Text("e.g. Weekday evenings") })
            OnboardingDropdown(label = "Preferred learning mode", value = preferredMode, options = MODES, onSelected = { preferredMode = it })
            OnboardingDropdown(label = "Experience level", value = experienceLevel, options = EXPERIENCE_LEVELS, onSelected = { experienceLevel = it })
            OutlinedTextField(languages, { languages = it }, label = { Text("Languages") }, modifier = Modifier.fillMaxWidth(), supportingText = { Text("Comma separated, e.g. English, Spanish") })
            Row(horizontalArrangement = Arrangement.End, modifier = Modifier.fillMaxWidth()) {
                Button(
                    onClick = {
                        scope.launch {
                            if (appState.updateProfile(
                                    fullName = user?.fullName.orEmpty(),
                                    location = location,
                                    bio = bio,
                                    availability = availability,
                                    preferredMode = preferredMode,
                                    languages = languages,
                                    experienceLevel = experienceLevel
                                )
                            ) {
                                onContinue()
                            }
                        }
                    },
                    enabled = !appState.loading
                ) { Text(if (appState.loading) "Saving..." else "Continue") }
            }
        }
    }
}

@Composable
private fun SkillStep(
    appState: SkillSwapAppState,
    type: String,
    title: String,
    description: String,
    added: List<Skill>,
    onBack: () -> Unit,
    onContinue: () -> Unit
) {
    var skillTitle by remember(type) { mutableStateOf("") }
    var category by remember(type) { mutableStateOf(appState.categories.firstOrNull()?.name ?: "Development") }
    var level by remember(type) { mutableStateOf("Beginner") }
    var description2 by remember(type) { mutableStateOf("") }
    var tags by remember(type) { mutableStateOf("") }
    var adding by remember(type) { mutableStateOf(false) }
    val scope = rememberCoroutineScope()

    Card(shape = RoundedCornerShape(18.dp), modifier = Modifier.fillMaxWidth()) {
        Column(Modifier.padding(18.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
            Text(title, style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
            Text(description, color = MaterialTheme.colorScheme.onSurfaceVariant)

            if (added.isNotEmpty()) {
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    added.forEach { skill ->
                        AssistChip(onClick = {}, label = { Text(skill.title) }, leadingIcon = { Icon(Icons.Outlined.Check, contentDescription = null) })
                    }
                }
            }

            OutlinedTextField(skillTitle, { skillTitle = it }, label = { Text("Skill title") }, modifier = Modifier.fillMaxWidth())
            OnboardingDropdown(
                label = "Category",
                value = category,
                options = appState.categories.map { it.name }.ifEmpty { listOf("Development", "Design", "Business", "Language") },
                onSelected = { category = it }
            )
            OnboardingDropdown(label = "Level", value = level, options = listOf("Beginner", "Intermediate", "Advanced"), onSelected = { level = it })
            OutlinedTextField(description2, { description2 = it }, label = { Text("Description") }, modifier = Modifier.fillMaxWidth(), minLines = 2)
            OutlinedTextField(tags, { tags = it }, label = { Text("Tags, comma separated") }, modifier = Modifier.fillMaxWidth())

            Button(
                onClick = {
                    adding = true
                    scope.launch {
                        if (appState.addSkill(skillTitle, type, category, level, description2, tags)) {
                            skillTitle = ""
                            description2 = ""
                            tags = ""
                        }
                        adding = false
                    }
                },
                enabled = skillTitle.isNotBlank() && description2.isNotBlank() && !adding
            ) { Text(if (adding) "Adding..." else "Add skill") }

            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                OutlinedButton(onClick = onBack) { Text("Back") }
                Column(horizontalAlignment = Alignment.End) {
                    if (added.isEmpty()) Text("Add at least one to continue", color = MaterialTheme.colorScheme.onSurfaceVariant, style = MaterialTheme.typography.bodySmall)
                    Button(onClick = onContinue, enabled = added.isNotEmpty()) { Text("Continue") }
                }
            }
        }
    }
}

@Composable
private fun DoneStep(onFinish: () -> Unit) {
    Card(shape = RoundedCornerShape(18.dp), modifier = Modifier.fillMaxWidth()) {
        Column(
            Modifier.padding(32.dp).fillMaxWidth(),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Surface(shape = CircleShape, color = MaterialTheme.colorScheme.primaryContainer) {
                Icon(
                    Icons.Outlined.Check,
                    contentDescription = null,
                    modifier = Modifier.padding(14.dp).size(28.dp),
                    tint = MaterialTheme.colorScheme.onPrimaryContainer
                )
            }
            Text("You're all set!", style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.Bold)
            Text(
                "Your profile is ready. We'll start surfacing matches based on what you teach and want to learn.",
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            Button(onClick = onFinish) { Text("Go to dashboard") }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun OnboardingDropdown(label: String, value: String, options: List<String>, onSelected: (String) -> Unit) {
    var expanded by remember { mutableStateOf(false) }
    ExposedDropdownMenuBox(expanded = expanded, onExpandedChange = { expanded = !expanded }) {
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
                DropdownMenuItem(text = { Text(option) }, onClick = { onSelected(option); expanded = false })
            }
        }
    }
}
