package com.aimoviemaker.app

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import java.util.UUID

data class MovieProject(
    val id: String = UUID.randomUUID().toString(),
    val title: String,
    val prompt: String,
    val durationMinutes: Int,
    val language: String,
    val style: String,
    val scenes: List<String>
)

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent { MovieMakerApp() }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MovieMakerApp() {
    var page by remember { mutableStateOf("home") }
    var projects by remember { mutableStateOf(listOf<MovieProject>()) }
    var selected by remember { mutableStateOf<MovieProject?>(null) }
    var title by remember { mutableStateOf("") }
    var prompt by remember { mutableStateOf("") }
    var duration by remember { mutableStateOf("2") }
    var language by remember { mutableStateOf("Automatic (Bangla + English)") }
    var style by remember { mutableStateOf("Cartoon 3D") }
    var notice by remember { mutableStateOf("") }

    MaterialTheme {
        Scaffold(
            topBar = {
                TopAppBar(
                    title = { Text("AI Movie Maker", fontWeight = FontWeight.Bold) },
                    actions = { TextButton(onClick = { page = "projects" }) { Text("My Projects") } }
                )
            }
        ) { padding ->
            Column(
                Modifier.fillMaxSize().padding(padding).padding(18.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                when (page) {
                    "home" -> {
                        Text("Turn your idea into a movie", style = MaterialTheme.typography.headlineSmall)
                        Text("This first version creates a project and a starter scene plan on your phone.")
                        Button(onClick = { page = "create" }, modifier = Modifier.fillMaxWidth()) {
                            Text("Create New Movie")
                        }
                        OutlinedButton(onClick = { page = "projects" }, modifier = Modifier.fillMaxWidth()) {
                            Text("Open My Projects (${projects.size})")
                        }
                        OutlinedButton(onClick = { page = "settings" }, modifier = Modifier.fillMaxWidth()) {
                            Text("Settings & About")
                        }
                        if (notice.isNotBlank()) Text(notice, color = MaterialTheme.colorScheme.primary)
                        Spacer(Modifier.weight(1f))
                        Text("MVP 0.1.0 • Local project planning", style = MaterialTheme.typography.labelSmall)
                    }
                    "create" -> {
                        Text("Create a movie", style = MaterialTheme.typography.headlineSmall)
                        OutlinedTextField(title, { title = it }, label = { Text("Movie title") }, modifier = Modifier.fillMaxWidth())
                        OutlinedTextField(
                            prompt, { prompt = it },
                            label = { Text("Describe your story in Bangla or English") },
                            modifier = Modifier.fillMaxWidth(),
                            minLines = 3
                        )
                        OutlinedTextField(
                            duration, { duration = it.filter(Char::isDigit).take(3) },
                            label = { Text("Target duration (minutes)") },
                            modifier = Modifier.fillMaxWidth()
                        )
                        ChoiceField("Dialogue language", language, listOf("Automatic (Bangla + English)", "Bangla", "English")) { language = it }
                        ChoiceField("Visual style", style, listOf("Cartoon 3D", "Realistic 3D")) { style = it }
                        Button(
                            onClick = {
                                val mins = duration.toIntOrNull()?.coerceIn(1, 180) ?: 2
                                val safeTitle = title.ifBlank { "My First Movie" }
                                val scenes = makeStarterScenes(prompt.ifBlank { "A new adventure begins" }, mins, language)
                                val project = MovieProject(
                                    title = safeTitle, prompt = prompt, durationMinutes = mins,
                                    language = language, style = style, scenes = scenes
                                )
                                projects = projects + project
                                selected = project
                                page = "detail"
                            },
                            enabled = prompt.isNotBlank(),
                            modifier = Modifier.fillMaxWidth()
                        ) { Text("Create Project & Generate Scene Plan") }
                        TextButton(onClick = { page = "home" }) { Text("Cancel") }
                    }
                    "projects" -> {
                        Text("My Projects", style = MaterialTheme.typography.headlineSmall)
                        if (projects.isEmpty()) {
                            Text("No projects yet. Tap Create New Movie to start.")
                        } else {
                            LazyColumn(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                itemsIndexed(projects.reversed()) { _, project ->
                                    Card(onClick = { selected = project; page = "detail" }, modifier = Modifier.fillMaxWidth()) {
                                        Column(Modifier.padding(14.dp)) {
                                            Text(project.title, fontWeight = FontWeight.Bold)
                                            Text("${project.durationMinutes} min • ${project.style} • ${project.scenes.size} scenes")
                                        }
                                    }
                                }
                            }
                        }
                        TextButton(onClick = { page = "home" }) { Text("Back") }
                    }
                    "detail" -> {
                        val p = selected
                        if (p != null) {
                            Text(p.title, style = MaterialTheme.typography.headlineSmall)
                            Text("${p.durationMinutes} minutes • ${p.language} • ${p.style}")
                            Text("Story idea: ${p.prompt}")
                            Text("Starter scene plan", fontWeight = FontWeight.Bold)
                            LazyColumn(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                itemsIndexed(p.scenes) { index, scene ->
                                    Card(Modifier.fillMaxWidth()) {
                                        Column(Modifier.padding(12.dp)) {
                                            Text("Scene ${index + 1}", fontWeight = FontWeight.Bold)
                                            Text(scene)
                                        }
                                    }
                                }
                            }
                            Text("This MVP stores a planning outline only. Video rendering and 3D animation are not included yet.")
                            TextButton(onClick = { page = "projects" }) { Text("Back to Projects") }
                        }
                    }
                    "settings" -> {
                        Text("Settings & About", style = MaterialTheme.typography.headlineSmall)
                        Text("Beginner-friendly starter build")
                        Text("Projects and scene plans currently stay in app memory. Persistent saving, 3D rendering, voice generation and publishing will be added in later milestones.")
                        Text("Designed to begin on lower-powered Android phones with lightweight features.")
                        TextButton(onClick = { page = "home" }) { Text("Back") }
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ChoiceField(label: String, current: String, options: List<String>, onChoose: (String) -> Unit) {
    var expanded by remember { mutableStateOf(false) }
    Column {
        Text(label, style = MaterialTheme.typography.labelLarge)
        ExposedDropdownMenuBox(expanded = expanded, onExpandedChange = { expanded = !expanded }) {
            OutlinedTextField(
                value = current, onValueChange = {}, readOnly = true,
                modifier = Modifier.fillMaxWidth().menuAnchor(MenuAnchorType.PrimaryNotEditable),
                trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded) }
            )
            ExposedDropdownMenu(expanded = expanded, onDismissRequest = { expanded = false }) {
                options.forEach { option ->
                    DropdownMenuItem(text = { Text(option) }, onClick = { onChoose(option); expanded = false })
                }
            }
        }
    }
}

fun makeStarterScenes(prompt: String, duration: Int, language: String): List<String> {
    val count = when {
        duration <= 2 -> 4
        duration <= 5 -> 6
        duration <= 15 -> 8
        else -> 10
    }
    val templates = listOf(
        "Opening: introduce the main character and setting. Story idea: $prompt",
        "Inciting event: something unexpected changes the character's day.",
        "First decision: the character chooses what to do next.",
        "Challenge: an obstacle makes the goal harder.",
        "Discovery: a clue, helper, or new possibility appears.",
        "Turning point: the character takes a meaningful risk.",
        "Climax: the central problem reaches its most important moment.",
        "Resolution: show the result of the character's choices.",
        "Emotional ending: leave the audience with a memorable feeling.",
        "Closing shot: finish with a strong final image."
    )
    return templates.take(count)
}
