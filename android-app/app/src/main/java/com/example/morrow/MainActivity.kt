/*
THESIS: A personal hub starts with a thought, then helps turn it into a next step.
OWN-WORLD: Material 3 surfaces use a calm green palette, compact navigation, and text-led lists.
STORY: Capture a memory, revisit it, or send it to a connected assistant as context.
FIRST VIEWPORT: A clear home statement leads to assistant access, one capture field, recent memories, and routines.
FORM: Native Android Operate surface; four Material navigation destinations, with the Today view as the entry point.
*/
package com.example.morrow

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.BackHandler
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.Send
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.BookmarkBorder
import androidx.compose.material.icons.filled.Bolt
import androidx.compose.material.icons.filled.ChatBubbleOutline
import androidx.compose.material.icons.filled.DeleteOutline
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.example.morrow.data.AssistantClient
import com.example.morrow.data.Automation
import com.example.morrow.data.HubStore
import com.example.morrow.data.Memory
import com.example.morrow.ui.MorrowTheme
import kotlinx.coroutines.launch
import java.io.IOException
import java.text.DateFormat
import java.util.Date

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        val store = HubStore(applicationContext)
        setContent {
            MorrowTheme {
                MorrowApp(store)
            }
        }
    }
}

private enum class Destination(val label: String) {
    Today("Today"),
    Assistant("Assistant"),
    Memories("Memories"),
    Automations("Automations"),
}

private data class ChatMessage(val fromUser: Boolean, val text: String)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun MorrowApp(store: HubStore) {
    var destination by rememberSaveable { mutableStateOf(Destination.Today) }
    var settingsOpen by rememberSaveable { mutableStateOf(false) }
    var memories by remember { mutableStateOf(store.memories()) }
    var automations by remember { mutableStateOf(store.automations()) }
    var endpoint by remember { mutableStateOf(store.endpoint()) }
    var messages by remember { mutableStateOf(emptyList<ChatMessage>()) }
    var assistantBusy by remember { mutableStateOf(false) }
    var memoryDraft by rememberSaveable { mutableStateOf("") }
    val snackbar = remember { SnackbarHostState() }
    val scope = rememberCoroutineScope()

    BackHandler(enabled = settingsOpen) { settingsOpen = false }

    fun addMemory(text: String) {
        val cleanText = text.trim()
        if (cleanText.isEmpty()) return
        memories = listOf(Memory(text = cleanText)) + memories
        store.saveMemories(memories)
        memoryDraft = ""
        scope.launch { snackbar.showSnackbar("Saved to Memories on this device") }
    }

    fun runAi(prompt: String, returnToAssistant: Boolean = true) {
        if (endpoint.isBlank()) {
            scope.launch {
                snackbar.showSnackbar("Add an AI server in Settings before running this.")
            }
            settingsOpen = true
            return
        }
        messages = messages + ChatMessage(fromUser = true, text = prompt)
        assistantBusy = true
        scope.launch {
            try {
                val answer = AssistantClient.reply(endpoint, prompt, memories)
                messages = messages + ChatMessage(fromUser = false, text = answer)
                if (returnToAssistant) destination = Destination.Assistant
            } catch (error: IOException) {
                snackbar.showSnackbar(error.message ?: "Could not reach the AI server.")
            } finally {
                assistantBusy = false
            }
        }
    }

    Scaffold(
        modifier = Modifier.fillMaxSize(),
        topBar = {
            TopAppBar(
                title = {
                    if (settingsOpen) {
                        Text("Connections")
                    } else {
                        Text("Morrow", fontWeight = FontWeight.SemiBold)
                    }
                },
                navigationIcon = {
                    if (settingsOpen) {
                        IconButton(onClick = { settingsOpen = false }) {
                            Icon(Icons.AutoMirrored.Filled.ArrowBack, "Back")
                        }
                    }
                },
                actions = {
                    if (!settingsOpen) {
                        IconButton(onClick = { settingsOpen = true }) {
                            Icon(Icons.Default.Settings, "Settings")
                        }
                    }
                },
            )
        },
        bottomBar = {
            if (!settingsOpen) {
                NavigationBar {
                    Destination.entries.forEach { item ->
                        NavigationBarItem(
                            selected = destination == item,
                            onClick = { destination = item },
                            icon = {
                                Icon(
                                    imageVector = when (item) {
                                        Destination.Today -> Icons.Default.Home
                                        Destination.Assistant -> Icons.Default.ChatBubbleOutline
                                        Destination.Memories -> Icons.Default.BookmarkBorder
                                        Destination.Automations -> Icons.Default.Bolt
                                    },
                                    contentDescription = item.label,
                                )
                            },
                            label = { Text(item.label) },
                        )
                    }
                }
            }
        },
        snackbarHost = { SnackbarHost(snackbar) },
    ) { padding ->
        if (settingsOpen) {
            ConnectionsScreen(
                endpoint = endpoint,
                onSaveEndpoint = { value ->
                    endpoint = value.trim()
                    store.saveEndpoint(endpoint)
                    settingsOpen = false
                    scope.launch { snackbar.showSnackbar("AI server settings saved") }
                },
                modifier = Modifier.padding(padding),
            )
        } else {
            when (destination) {
                Destination.Today -> TodayScreen(
                    memories = memories,
                    automations = automations,
                    endpointConnected = endpoint.isNotBlank(),
                    memoryDraft = memoryDraft,
                    onMemoryDraftChange = { memoryDraft = it },
                    onSaveMemory = { addMemory(memoryDraft) },
                    onOpenAssistant = { destination = Destination.Assistant },
                    onOpenMemories = { destination = Destination.Memories },
                    onRunAutomation = { runAi(it.instruction) },
                    modifier = Modifier.padding(padding),
                )

                Destination.Assistant -> AssistantScreen(
                    messages = messages,
                    busy = assistantBusy,
                    endpointConnected = endpoint.isNotBlank(),
                    onSend = { runAi(it, returnToAssistant = false) },
                    onOpenSettings = { settingsOpen = true },
                    modifier = Modifier.padding(padding),
                )

                Destination.Memories -> MemoriesScreen(
                    memories = memories,
                    onDelete = { memory ->
                        memories = memories.filterNot { it.id == memory.id }
                        store.saveMemories(memories)
                    },
                    modifier = Modifier.padding(padding),
                )

                Destination.Automations -> AutomationsScreen(
                    automations = automations,
                    endpointConnected = endpoint.isNotBlank(),
                    onCreate = { title, instruction ->
                        automations = listOf(Automation(title = title, instruction = instruction)) + automations
                        store.saveAutomations(automations)
                    },
                    onToggle = { automation ->
                        automations = automations.map {
                            if (it.id == automation.id) it.copy(enabled = !it.enabled) else it
                        }
                        store.saveAutomations(automations)
                    },
                    onDelete = { automation ->
                        automations = automations.filterNot { it.id == automation.id }
                        store.saveAutomations(automations)
                    },
                    onRun = { runAi(it.instruction) },
                    modifier = Modifier.padding(padding),
                )
            }
        }
    }
}

@Composable
private fun TodayScreen(
    memories: List<Memory>,
    automations: List<Automation>,
    endpointConnected: Boolean,
    memoryDraft: String,
    onMemoryDraftChange: (String) -> Unit,
    onSaveMemory: () -> Unit,
    onOpenAssistant: () -> Unit,
    onOpenMemories: () -> Unit,
    onRunAutomation: (Automation) -> Unit,
    modifier: Modifier = Modifier,
) {
    Column(
        modifier = modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 24.dp, vertical = 16.dp),
        verticalArrangement = Arrangement.spacedBy(24.dp),
    ) {
        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Text("Make room for what matters.", style = MaterialTheme.typography.headlineMedium)
            Text(
                "A place for your thoughts, plans, and the routines that move them forward.",
                style = MaterialTheme.typography.bodyLarge,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }

        Surface(
            color = MaterialTheme.colorScheme.primaryContainer,
            shape = RoundedCornerShape(28.dp),
            onClick = onOpenAssistant,
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(20.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(16.dp),
            ) {
                Icon(
                    Icons.Default.AutoAwesome,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.onPrimaryContainer,
                    modifier = Modifier.size(28.dp),
                )
                Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    Text("Talk it through", style = MaterialTheme.typography.titleMedium)
                    Text(
                        if (endpointConnected) "Your saved memories can inform the conversation."
                        else "Connect an AI server to use your saved memories in chat.",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
                TextButton(onClick = onOpenAssistant) { Text("Ask") }
            }
        }

        Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
            SectionTitle("Save a thought")
            OutlinedTextField(
                value = memoryDraft,
                onValueChange = onMemoryDraftChange,
                modifier = Modifier.fillMaxWidth(),
                placeholder = { Text("Something you want to remember…") },
                minLines = 2,
                maxLines = 4,
                keyboardOptions = KeyboardOptions(capitalization = KeyboardCapitalization.Sentences),
            )
            Button(
                onClick = onSaveMemory,
                enabled = memoryDraft.isNotBlank(),
                modifier = Modifier.align(Alignment.End),
            ) {
                Icon(Icons.Default.Add, contentDescription = null)
                Spacer(Modifier.width(8.dp))
                Text("Save memory")
            }
        }

        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                SectionTitle("Recent memories", Modifier.weight(1f))
                TextButton(onClick = onOpenMemories) { Text("See all") }
            }
            if (memories.isEmpty()) {
                Text(
                    "Your saved thoughts will show up here.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            } else {
                memories.take(2).forEach { MemoryRow(it) }
            }
        }

        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
            SectionTitle("Your automations")
            val enabled = automations.filter { it.enabled }
            if (enabled.isEmpty()) {
                Text(
                    "Create a routine for the things you ask your assistant to do again.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            } else {
                enabled.take(2).forEach { automation ->
                    AutomationPreview(automation, endpointConnected) { onRunAutomation(automation) }
                }
            }
        }
        Spacer(Modifier.height(8.dp))
    }
}

@Composable
private fun AssistantScreen(
    messages: List<ChatMessage>,
    busy: Boolean,
    endpointConnected: Boolean,
    onSend: (String) -> Unit,
    onOpenSettings: () -> Unit,
    modifier: Modifier = Modifier,
) {
    var draft by rememberSaveable { mutableStateOf("") }
    Column(modifier = modifier.fillMaxSize()) {
        if (!endpointConnected) {
            Surface(
                color = MaterialTheme.colorScheme.secondaryContainer,
                modifier = Modifier.fillMaxWidth(),
            ) {
                Column(
                    modifier = Modifier.padding(horizontal = 20.dp, vertical = 12.dp),
                    verticalArrangement = Arrangement.spacedBy(4.dp),
                ) {
                    Text("AI server not connected", style = MaterialTheme.typography.titleSmall)
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text(
                            "Add an HTTPS server URL to start a conversation.",
                            modifier = Modifier.weight(1f),
                            style = MaterialTheme.typography.bodySmall,
                        )
                        TextButton(onClick = onOpenSettings) { Text("Set up") }
                    }
                }
            }
        }
        if (messages.isEmpty()) {
            Column(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth()
                    .padding(28.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.Center,
            ) {
                Icon(
                    Icons.Default.AutoAwesome,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.size(36.dp),
                )
                Spacer(Modifier.height(16.dp))
                Text("What’s on your mind?", style = MaterialTheme.typography.headlineSmall)
                Spacer(Modifier.height(8.dp))
                Text(
                    "When connected, the assistant can use up to 50 of your saved memories as context.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
        } else {
            Column(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState())
                    .padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                messages.forEach { message -> MessageBubble(message) }
                if (busy) {
                    Text("Thinking…", color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
            }
        }
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 12.dp),
            verticalAlignment = Alignment.Bottom,
            horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            OutlinedTextField(
                value = draft,
                onValueChange = { draft = it },
                modifier = Modifier.weight(1f),
                placeholder = { Text("Message your assistant") },
                maxLines = 4,
                keyboardOptions = KeyboardOptions(
                    capitalization = KeyboardCapitalization.Sentences,
                    keyboardType = KeyboardType.Text,
                ),
            )
            IconButton(
                onClick = {
                    val prompt = draft.trim()
                    if (prompt.isNotEmpty() && !busy) {
                        draft = ""
                        onSend(prompt)
                    }
                },
                enabled = draft.isNotBlank() && !busy && endpointConnected,
                modifier = Modifier.size(52.dp),
            ) {
                Icon(Icons.AutoMirrored.Filled.Send, contentDescription = "Send message")
            }
        }
    }
}

@Composable
private fun MemoriesScreen(
    memories: List<Memory>,
    onDelete: (Memory) -> Unit,
    modifier: Modifier = Modifier,
) {
    var query by rememberSaveable { mutableStateOf("") }
    val filtered = memories.filter { it.text.contains(query, ignoreCase = true) }
    Column(
        modifier = modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 24.dp, vertical = 12.dp),
    ) {
        Text("Memories", style = MaterialTheme.typography.headlineMedium)
        Text(
            "Saved on this device. Choose what you keep.",
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
        Spacer(Modifier.height(16.dp))
        OutlinedTextField(
            value = query,
            onValueChange = { query = it },
            modifier = Modifier.fillMaxWidth(),
            placeholder = { Text("Search memories") },
            leadingIcon = { Icon(Icons.Default.Search, contentDescription = null) },
            singleLine = true,
        )
        Spacer(Modifier.height(12.dp))
        if (filtered.isEmpty()) {
            Text(
                if (memories.isEmpty()) "Nothing saved yet. Capture a thought from Today."
                else "No memories match “$query”.",
                modifier = Modifier.padding(vertical = 24.dp),
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        } else {
            filtered.forEach { memory ->
                MemoryRow(memory, onDelete = { onDelete(memory) })
                HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
            }
        }
    }
}

@Composable
private fun AutomationsScreen(
    automations: List<Automation>,
    endpointConnected: Boolean,
    onCreate: (String, String) -> Unit,
    onToggle: (Automation) -> Unit,
    onDelete: (Automation) -> Unit,
    onRun: (Automation) -> Unit,
    modifier: Modifier = Modifier,
) {
    var showCreateDialog by rememberSaveable { mutableStateOf(false) }
    Column(
        modifier = modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 24.dp, vertical = 12.dp),
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Column(modifier = Modifier.weight(1f)) {
                Text("Automations", style = MaterialTheme.typography.headlineMedium)
                Text(
                    "Reusable instructions for your assistant. Run them when you need them.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
            IconButton(onClick = { showCreateDialog = true }) {
                Icon(Icons.Default.Add, contentDescription = "Create automation")
            }
        }
        Spacer(Modifier.height(12.dp))
        if (automations.isEmpty()) {
            Text(
                "No routines yet. Create one for a task you repeat.",
                modifier = Modifier.padding(vertical = 24.dp),
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
            OutlinedButton(onClick = { showCreateDialog = true }) {
                Icon(Icons.Default.Add, contentDescription = null)
                Spacer(Modifier.width(8.dp))
                Text("Create automation")
            }
        } else {
            automations.forEach { automation ->
                AutomationRow(
                    automation = automation,
                    endpointConnected = endpointConnected,
                    onToggle = { onToggle(automation) },
                    onDelete = { onDelete(automation) },
                    onRun = { onRun(automation) },
                )
                HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
            }
        }
    }
    if (showCreateDialog) {
        CreateAutomationDialog(
            onDismiss = { showCreateDialog = false },
            onCreate = { title, instruction ->
                onCreate(title, instruction)
                showCreateDialog = false
            },
        )
    }
}

@Composable
private fun ConnectionsScreen(
    endpoint: String,
    onSaveEndpoint: (String) -> Unit,
    modifier: Modifier = Modifier,
) {
    var draft by rememberSaveable(endpoint) { mutableStateOf(endpoint) }
    Column(
        modifier = modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 24.dp, vertical = 16.dp),
        verticalArrangement = Arrangement.spacedBy(20.dp),
    ) {
        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Text("AI server", style = MaterialTheme.typography.titleLarge)
            Text(
                "Connect a backend you control. Morrow sends your prompt and up to 50 saved memory strings to it.",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
            OutlinedTextField(
                value = draft,
                onValueChange = { draft = it },
                modifier = Modifier.fillMaxWidth(),
                label = { Text("HTTPS server URL") },
                placeholder = { Text("https://your-server.example") },
                singleLine = true,
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Uri),
            )
            Button(
                onClick = { onSaveEndpoint(draft) },
                enabled = draft.isBlank() || draft.startsWith("https://", ignoreCase = true),
            ) {
                Text("Save server")
            }
        }
        HorizontalDivider()
        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Text("OneDrive memory sync", style = MaterialTheme.typography.titleLarge)
            Text(
                "Not connected. Memories stay on this device for now. Enabling sync requires a Microsoft Entra public-client app registration and OneDrive app-folder permission.",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
        HorizontalDivider()
        Text(
            "Your memories are included in AI requests only when you send a message or run an automation.",
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
    }
}

@Composable
private fun AutomationRow(
    automation: Automation,
    endpointConnected: Boolean,
    onToggle: () -> Unit,
    onDelete: () -> Unit,
    onRun: () -> Unit,
) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 12.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Column(modifier = Modifier.weight(1f)) {
                Text(automation.title, style = MaterialTheme.typography.titleMedium)
                Text(
                    automation.instruction,
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
            Switch(checked = automation.enabled, onCheckedChange = { onToggle() })
            IconButton(onClick = onDelete) {
                Icon(Icons.Default.DeleteOutline, contentDescription = "Delete ${automation.title}")
            }
        }
        OutlinedButton(
            onClick = onRun,
            enabled = automation.enabled && endpointConnected,
        ) {
            Icon(Icons.Default.PlayArrow, contentDescription = null)
            Spacer(Modifier.width(6.dp))
            Text("Run with AI")
        }
    }
}

@Composable
private fun AutomationPreview(
    automation: Automation,
    endpointConnected: Boolean,
    onRun: () -> Unit,
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 8.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Column(modifier = Modifier.weight(1f)) {
            Text(automation.title, style = MaterialTheme.typography.titleSmall)
            Text(
                automation.instruction,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                maxLines = 2,
            )
        }
        TextButton(onClick = onRun, enabled = endpointConnected) { Text("Run") }
    }
}

@Composable
private fun CreateAutomationDialog(
    onDismiss: () -> Unit,
    onCreate: (String, String) -> Unit,
) {
    var title by rememberSaveable { mutableStateOf("") }
    var instruction by rememberSaveable { mutableStateOf("") }
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Create automation") },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                OutlinedTextField(
                    value = title,
                    onValueChange = { title = it },
                    label = { Text("Name") },
                    singleLine = true,
                )
                OutlinedTextField(
                    value = instruction,
                    onValueChange = { instruction = it },
                    label = { Text("What should the assistant do?") },
                    minLines = 3,
                    maxLines = 5,
                    keyboardOptions = KeyboardOptions(capitalization = KeyboardCapitalization.Sentences),
                )
            }
        },
        confirmButton = {
            TextButton(
                onClick = { onCreate(title.trim(), instruction.trim()) },
                enabled = title.isNotBlank() && instruction.isNotBlank(),
            ) {
                Text("Save")
            }
        },
        dismissButton = { TextButton(onClick = onDismiss) { Text("Cancel") } },
    )
}

@Composable
private fun MemoryRow(memory: Memory, onDelete: (() -> Unit)? = null) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 12.dp),
        verticalAlignment = Alignment.Top,
    ) {
        Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(4.dp)) {
            Text(memory.text, style = MaterialTheme.typography.bodyLarge)
            Text(
                DateFormat.getDateTimeInstance(DateFormat.MEDIUM, DateFormat.SHORT)
                    .format(Date(memory.createdAt)),
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
        if (onDelete != null) {
            IconButton(onClick = onDelete) {
                Icon(Icons.Default.DeleteOutline, contentDescription = "Delete memory")
            }
        }
    }
}

@Composable
private fun MessageBubble(message: ChatMessage) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = if (message.fromUser) Arrangement.End else Arrangement.Start,
    ) {
        Surface(
            color = if (message.fromUser) MaterialTheme.colorScheme.primaryContainer
            else MaterialTheme.colorScheme.surfaceVariant,
            shape = RoundedCornerShape(20.dp),
            modifier = Modifier.fillMaxWidth(0.88f),
        ) {
            Text(
                message.text,
                modifier = Modifier.padding(horizontal = 16.dp, vertical = 12.dp),
                style = MaterialTheme.typography.bodyLarge,
            )
        }
    }
}

@Composable
private fun SectionTitle(text: String, modifier: Modifier = Modifier) {
    Text(text, modifier = modifier, style = MaterialTheme.typography.titleLarge)
}
