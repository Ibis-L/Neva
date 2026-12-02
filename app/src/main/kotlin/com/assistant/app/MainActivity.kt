package com.assistant.app

import android.os.Bundle
import android.view.WindowManager
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Chat
import androidx.compose.material.icons.filled.Checklist
import androidx.compose.material.icons.filled.Insights
import androidx.compose.material.icons.filled.Security
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.StopCircle
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import com.assistant.app.ui.AssistantViewModel
import com.assistant.brain.cloud.provider.CloudProviderKind
import com.assistant.core.data.audit.AuditVerifyResult
import dagger.hilt.android.AndroidEntryPoint

@AndroidEntryPoint
class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            MaterialTheme {
                AssistantRootScreen(
                    onFlagSecure = { enabled ->
                        if (enabled) {
                            window.addFlags(WindowManager.LayoutParams.FLAG_SECURE)
                        } else {
                            window.clearFlags(WindowManager.LayoutParams.FLAG_SECURE)
                        }
                    },
                )
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AssistantRootScreen(
    onFlagSecure: (Boolean) -> Unit,
    vm: AssistantViewModel = hiltViewModel(),
) {
    var tab by remember { mutableIntStateOf(0) }
    val killState by vm.killState.collectAsState()

    DisposableEffect(tab) {
        onFlagSecure(tab == 3 || tab == 4)
        onDispose { }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Phone AI Assistant") },
                actions = {
                    if (killState.active) {
                        OutlinedButton(onClick = { vm.rearmKillSwitch() }) {
                            Text("Re-arm")
                        }
                    } else {
                        IconButton(onClick = { vm.triggerKillSwitch() }) {
                            Icon(
                                Icons.Default.StopCircle,
                                contentDescription = "Kill Switch",
                                tint = MaterialTheme.colorScheme.error,
                            )
                        }
                    }
                },
            )
        },
        bottomBar = {
            NavigationBar {
                NavigationBarItem(
                    selected = tab == 0,
                    onClick = { tab = 0 },
                    icon = { Icon(Icons.AutoMirrored.Filled.Chat, contentDescription = null) },
                    label = { Text("Chat") },
                )
                NavigationBarItem(
                    selected = tab == 1,
                    onClick = { tab = 1 },
                    icon = { Icon(Icons.Default.Checklist, contentDescription = null) },
                    label = { Text("Plan") },
                )
                NavigationBarItem(
                    selected = tab == 2,
                    onClick = { tab = 2 },
                    icon = { Icon(Icons.Default.Insights, contentDescription = null) },
                    label = { Text("Activity") },
                )
                NavigationBarItem(
                    selected = tab == 3,
                    onClick = { tab = 3 },
                    icon = { Icon(Icons.Default.Security, contentDescription = null) },
                    label = { Text("Audit") },
                )
                NavigationBarItem(
                    selected = tab == 4,
                    onClick = { tab = 4 },
                    icon = { Icon(Icons.Default.Settings, contentDescription = null) },
                    label = { Text("Settings") },
                )
            }
        },
    ) { padding ->
        Column(modifier = Modifier.fillMaxSize().padding(padding).padding(16.dp)) {
            if (killState.active) {
                Card(modifier = Modifier.fillMaxWidth().padding(bottom = 12.dp)) {
                    Text(
                        text = "KILL SWITCH ACTIVE: ${killState.reason ?: "All tasks stopped"}",
                        color = MaterialTheme.colorScheme.error,
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier.padding(12.dp),
                    )
                }
            }
            when (tab) {
                0 -> ChatTab(vm)
                1 -> ChecklistTab(vm)
                2 -> ActivityTab(vm)
                3 -> AuditTab(vm)
                4 -> SettingsTab(vm)
            }
        }
    }
}

@Composable
private fun ChatTab(vm: AssistantViewModel) {
    var prompt by remember { mutableStateOf("") }
    val tasks by vm.tasks.collectAsState()
    val approvals by vm.pendingApprovals.collectAsState()

    Column(modifier = Modifier.fillMaxSize()) {
        approvals.forEach { ap ->
            Card(modifier = Modifier.fillMaxWidth().padding(bottom = 8.dp)) {
                Column(modifier = Modifier.padding(12.dp)) {
                    Text("Approval Required", fontWeight = FontWeight.Bold)
                    Text(ap.reason, style = MaterialTheme.typography.bodySmall)
                    Text("Args: ${ap.argsPreviewJson}", style = MaterialTheme.typography.bodySmall)
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        Button(onClick = { vm.approve(ap.id, ap.taskId) }) { Text("Approve") }
                        OutlinedButton(onClick = { vm.deny(ap.id) }) { Text("Deny") }
                    }
                }
            }
        }

        LazyColumn(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            items(tasks, key = { it.id }) { t ->
                Card(
                    onClick = { vm.selectTask(t.id) },
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    Column(modifier = Modifier.padding(12.dp)) {
                        Text(t.userPrompt, fontWeight = FontWeight.Medium)
                        Text("Status: ${t.status}", style = MaterialTheme.typography.labelMedium)
                    }
                }
            }
        }

        Spacer(Modifier.height(8.dp))
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            OutlinedTextField(
                value = prompt,
                onValueChange = { prompt = it },
                placeholder = { Text("Ask anything (e.g. Plan my Saturday)") },
                modifier = Modifier.weight(1f),
            )
            Button(
                onClick = {
                    vm.submitPrompt(prompt)
                    prompt = ""
                },
            ) {
                Text("Run")
            }
        }
    }
}

@Composable
private fun ChecklistTab(vm: AssistantViewModel) {
    val steps by vm.selectedTaskSteps.collectAsState()
    if (steps.isEmpty()) {
        Text("Select or run a task in Chat to inspect its durable checklist.")
        return
    }
    LazyColumn(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        items(steps, key = { it.id }) { s ->
            Card(modifier = Modifier.fillMaxWidth()) {
                Column(modifier = Modifier.padding(12.dp)) {
                    Text("${s.orderIndex + 1}. ${s.toolName} [${s.kind}]", fontWeight = FontWeight.Bold)
                    Text("Status: ${s.status} | Risk: ${s.riskTier} | Attempts: ${s.attemptCount}")
                    s.errorCode?.let { Text("Error: $it", color = MaterialTheme.colorScheme.error) }
                }
            }
        }
    }
}

@Composable
private fun ActivityTab(vm: AssistantViewModel) {
    val context = LocalContext.current
    val energyState by vm.energyState.collectAsState()
    val report by vm.dailyReport.collectAsState()

    Column(modifier = Modifier.fillMaxSize(), verticalArrangement = Arrangement.spacedBy(10.dp)) {
        Card(modifier = Modifier.fillMaxWidth()) {
            Column(modifier = Modifier.padding(12.dp)) {
                Text("Energy Governor: $energyState", fontWeight = FontWeight.Bold)
                Text(
                    "Usage Access: ${if (vm.hasUsageAccess()) "Granted" else "Not granted"} | " +
                        "Notifications: ${if (vm.hasNotificationAccess()) "Granted" else "Not granted"}",
                    style = MaterialTheme.typography.bodySmall,
                )
                Spacer(Modifier.height(6.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    if (!vm.hasUsageAccess()) {
                        OutlinedButton(onClick = { context.startActivity(vm.usageAccessIntent()) }) {
                            Text("Grant Usage")
                        }
                    }
                    if (!vm.hasNotificationAccess()) {
                        OutlinedButton(onClick = { context.startActivity(vm.notificationAccessIntent()) }) {
                            Text("Grant Notif")
                        }
                    }
                    Button(onClick = { vm.refreshActivityReport() }) {
                        Text("Sync & Report")
                    }
                }
            }
        }

        report?.let { r ->
            Card(modifier = Modifier.fillMaxWidth()) {
                Column(modifier = Modifier.padding(12.dp)) {
                    Text("Daily Report (${r.date})", fontWeight = FontWeight.Bold)
                    Text(r.summary, style = MaterialTheme.typography.bodyMedium)
                    Spacer(Modifier.height(6.dp))
                    r.categoryBreakdownMs.forEach { (cat, ms) ->
                        Text("$cat: ${ms / 60_000} min", style = MaterialTheme.typography.bodySmall)
                    }
                }
            }
            LazyColumn(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                items(r.topApps, key = { it.app }) { app ->
                    Card(modifier = Modifier.fillMaxWidth()) {
                        Row(
                            modifier = Modifier.fillMaxWidth().padding(10.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                        ) {
                            Text(app.app.substringAfterLast('.'), fontWeight = FontWeight.Medium)
                            Text("${app.durationMs / 60_000}m (${app.category})")
                        }
                    }
                }
            }
        } ?: Text("Tap 'Sync & Report' to build today's activity timeline.")
    }
}

@Composable
private fun AuditTab(vm: AssistantViewModel) {
    val logs by vm.auditLogs.collectAsState()
    val verifyResult by vm.verifyResult.collectAsState()

    Column(modifier = Modifier.fillMaxSize()) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Button(onClick = { vm.verifyAuditChain() }) { Text("Verify Chain") }
            verifyResult?.let { res ->
                val label = when (res) {
                    is AuditVerifyResult.Valid -> "Valid (${res.entriesChecked} entries, ${res.checkpointsChecked} checkpoints)"
                    is AuditVerifyResult.Tampered -> "TAMPERED at seq=${res.seq}: ${res.reason}"
                }
                Text(label, style = MaterialTheme.typography.bodySmall)
            }
        }
        Spacer(Modifier.height(8.dp))
        LazyColumn(verticalArrangement = Arrangement.spacedBy(6.dp)) {
            items(logs, key = { it.seq }) { entry ->
                Card(modifier = Modifier.fillMaxWidth()) {
                    Column(modifier = Modifier.padding(10.dp)) {
                        Text("#${entry.seq} ${entry.actionType} ${entry.toolName.orEmpty()}", fontWeight = FontWeight.SemiBold)
                        entry.resultSummary?.let { Text(it, style = MaterialTheme.typography.bodySmall) }
                    }
                }
            }
        }
    }
}

@Composable
private fun SettingsTab(vm: AssistantViewModel) {
    var provider by remember { mutableStateOf(vm.currentProvider()) }
    var apiKey by remember { mutableStateOf("") }
    var excludePrivate by remember { mutableStateOf(vm.excludePrivate()) }
    var allowlist by remember { mutableStateOf(vm.hostAllowlistCsv()) }
    var savedMsg by remember { mutableStateOf<String?>(null) }

    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        Text("Cloud Provider", fontWeight = FontWeight.Bold)
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            CloudProviderKind.entries.forEach { kind ->
                OutlinedButton(
                    onClick = { provider = kind },
                    colors = if (provider == kind) {
                        ButtonDefaults.outlinedButtonColors(containerColor = MaterialTheme.colorScheme.primaryContainer)
                    } else {
                        ButtonDefaults.outlinedButtonColors()
                    },
                ) {
                    Text(kind.name)
                }
            }
        }

        OutlinedTextField(
            value = apiKey,
            onValueChange = { apiKey = it },
            label = { Text(if (vm.hasApiKey()) "API Key (stored encrypted; leave blank to keep)" else "API Key") },
            visualTransformation = PasswordVisualTransformation(),
            modifier = Modifier.fillMaxWidth(),
        )

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Text("Exclude PRIVATE data from cloud calls")
            Switch(checked = excludePrivate, onCheckedChange = { excludePrivate = it })
        }

        OutlinedTextField(
            value = allowlist,
            onValueChange = { allowlist = it },
            label = { Text("Allowed web.fetch hosts (comma-separated)") },
            modifier = Modifier.fillMaxWidth(),
        )

        Button(
            onClick = {
                vm.saveSettings(provider, apiKey, excludePrivate, allowlist)
                apiKey = ""
                savedMsg = "Saved securely with Tink AEAD."
            },
        ) {
            Text("Save Settings")
        }

        savedMsg?.let { Text(it, color = MaterialTheme.colorScheme.primary) }
    }
}
