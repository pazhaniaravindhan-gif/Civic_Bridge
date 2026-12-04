package com.example.ui.screens

import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.widget.Toast
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AccountBalance
import androidx.compose.material.icons.filled.AddCircle
import androidx.compose.material.icons.filled.AdminPanelSettings
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.Assignment
import androidx.compose.material.icons.filled.AssignmentTurnedIn
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.Calculate
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Clear
import androidx.compose.material.icons.filled.CloudDownload
import androidx.compose.material.icons.filled.CloudSync
import androidx.compose.material.icons.filled.ContentCopy
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.DeleteForever
import androidx.compose.material.icons.filled.DoneAll
import androidx.compose.material.icons.filled.Download
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.Engineering
import androidx.compose.material.icons.filled.FilterList
import androidx.compose.material.icons.filled.Groups
import androidx.compose.material.icons.filled.History
import androidx.compose.material.icons.filled.HowToVote
import androidx.compose.material.icons.filled.Language
import androidx.compose.material.icons.filled.Launch
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.Notifications
import androidx.compose.material.icons.filled.Pause
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Savings
import androidx.compose.material.icons.filled.School
import androidx.compose.material.icons.filled.Science
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Security
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.filled.Verified
import androidx.compose.material.icons.filled.VerifiedUser
import androidx.compose.material.icons.filled.Visibility
import androidx.compose.material.icons.filled.Wifi
import androidx.compose.material.icons.filled.WifiOff
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Divider
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.ScrollableTabRow
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Tab
import androidx.compose.material3.TabRow
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.entity.AiAuditLogEntity
import com.example.data.entity.ChallengeEntity
import com.example.data.entity.NotificationEntity
import com.example.data.entity.ProjectEntity
import com.example.data.entity.UniversityProfileEntity
import com.example.data.entity.UserEntity
import com.example.data.model.AppLanguage
import com.example.data.model.ChallengeCategory
import com.example.data.model.ChallengeStatus
import com.example.data.model.FacultyVoteDecision
import com.example.data.model.ProjectStatus
import com.example.data.model.Role
import com.example.data.model.VerificationStatus
import com.example.data.model.VotingSiteStatus
import com.example.data.repository.AppRepository
import com.example.ui.components.PriorityBadge
import com.example.ui.components.StatusBadge
import com.example.ui.theme.AccentAmber
import com.example.ui.theme.AccentSaffron
import com.example.ui.theme.PrimaryNavy
import com.example.ui.theme.PrimaryTeal
import com.example.ui.theme.PriorityCriticalRed
import com.example.ui.theme.PriorityLowGreen
import com.example.ui.theme.SecondaryContainer
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@Composable
fun AdminDashboardScreen(
    repository: AppRepository,
    currentUser: UserEntity?,
    onNavigateToChallengeDetail: (String) -> Unit,
    onNavigateToProjectDetail: (String) -> Unit = {},
    onNavigateToUniversityDashboard: () -> Unit = {},
    onNavigateToChallengeList: () -> Unit = {},
    onNavigateToReport: () -> Unit = {},
    onNavigateToOfflineQueue: () -> Unit = {},
    onBack: () -> Unit
) {
    val context = LocalContext.current
    val pendingChallenges by repository.pendingModerationChallenges.collectAsState(initial = emptyList())
    val allChallenges by repository.allChallenges.collectAsState(initial = emptyList())
    val allProjects by repository.allProjects.collectAsState(initial = emptyList())
    val allUniversities by repository.allUniversities.collectAsState(initial = emptyList())
    val allUsers by repository.allUsers.collectAsState(initial = emptyList())
    val aiLogs by repository.allAiLogs.collectAsState(initial = emptyList())
    val votingSiteStatus by repository.votingSiteStatus.collectAsState()
    val isAnalyzingBatch by repository.isAnalyzingBatch.collectAsState()
    val facultyVotesMap by repository.facultyVotes.collectAsState()
    val facultyAiMap by repository.facultyAiAnalysisMap.collectAsState()
    val isOffline by repository.isOfflineMode.collectAsState()

    var adminTab by remember { mutableStateOf(0) }
    // 0: Statewide Analytics
    // 1: Master Challenge Registry
    // 2: Moderation Queue
    // 3: Faculty Voting & AI
    // 4: Projects & Grants
    // 5: Universities & Labs
    // 6: User Directory & Masquerade
    // 7: AI Audit Logs & System Tools

    val coroutineScope = rememberCoroutineScope()

    // Interactive Dialog States
    var selectedChallengeForStatus by remember { mutableStateOf<ChallengeEntity?>(null) }
    var selectedChallengeForEdit by remember { mutableStateOf<ChallengeEntity?>(null) }
    var challengeToDelete by remember { mutableStateOf<ChallengeEntity?>(null) }
    var selectedProjectForGrant by remember { mutableStateOf<ProjectEntity?>(null) }
    var selectedProjectForStatus by remember { mutableStateOf<ProjectEntity?>(null) }

    // Search and Filters
    var challengeSearchQuery by remember { mutableStateOf("") }
    var selectedStatusFilter by remember { mutableStateOf<ChallengeStatus?>(null) }
    var userSearchQuery by remember { mutableStateOf("") }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
    ) {
        // Top Master Header
        Surface(color = PrimaryNavy, modifier = Modifier.fillMaxWidth()) {
            Column(modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        IconButton(onClick = onBack, modifier = Modifier.size(32.dp).testTag("admin_back_button")) {
                            Icon(Icons.Default.ArrowBack, contentDescription = "Back", tint = Color.White)
                        }
                        Spacer(modifier = Modifier.width(8.dp))
                        Column {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Text("Platform Admin & Governance", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold, color = Color.White)
                                Spacer(modifier = Modifier.width(6.dp))
                                Surface(shape = RoundedCornerShape(4.dp), color = AccentSaffron) {
                                    Text("MASTER ACCESS", fontSize = 9.sp, fontWeight = FontWeight.Bold, color = PrimaryNavy, modifier = Modifier.padding(horizontal = 4.dp, vertical = 2.dp))
                                }
                            }
                            Text("Universal Control • Govt of Jharkhand & Universities", style = MaterialTheme.typography.bodySmall, color = AccentAmber)
                        }
                    }

                    // 1-Click Master JSON Export
                    IconButton(
                        onClick = {
                            coroutineScope.launch {
                                val json = repository.exportFullPlatformDataJson()
                                val clipboard = context.getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
                                clipboard.setPrimaryClip(ClipData.newPlainText("Platform Master Export", json))
                                Toast.makeText(context, "Full Platform Master State copied to clipboard!", Toast.LENGTH_LONG).show()
                            }
                        }
                    ) {
                        Icon(Icons.Default.Download, contentDescription = "Export JSON", tint = AccentAmber)
                    }
                }

                Spacer(modifier = Modifier.height(8.dp))

                // Universal Quick Jump Shortcut Bar
                LazyRow(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    item {
                        AdminShortcutChip("📋 Problem Feed", PrimaryTeal) { onNavigateToChallengeList() }
                    }
                    item {
                        AdminShortcutChip("🎓 Faculty & Univ", Color(0xFF6A1B9A)) { onNavigateToUniversityDashboard() }
                    }
                    item {
                        AdminShortcutChip("✍️ Report Problem", AccentSaffron) { onNavigateToReport() }
                    }
                    item {
                        AdminShortcutChip("📡 Offline Sync Queue", Color(0xFF00897B)) { onNavigateToOfflineQueue() }
                    }
                    item {
                        AdminShortcutChip(
                            if (isOffline) "⚠️ Network: OFFLINE" else "📶 Network: ONLINE",
                            if (isOffline) PriorityCriticalRed else PriorityLowGreen
                        ) {
                            repository.setOfflineMode(!isOffline)
                        }
                    }
                }
            }
        }

        // Scrollable Master Tabs
        ScrollableTabRow(
            selectedTabIndex = adminTab,
            containerColor = MaterialTheme.colorScheme.surface,
            contentColor = PrimaryTeal,
            edgePadding = 12.dp
        ) {
            val tabs = listOf(
                "Analytics & KPIs",
                "Challenge Registry (${allChallenges.size})",
                "Moderation (${pendingChallenges.size})",
                "Faculty Voting & AI",
                "Projects & Grants (${allProjects.size})",
                "Universities (${allUniversities.size})",
                "Users & Roles (${allUsers.size})",
                "AI Audit Logs (${aiLogs.size})"
            )
            tabs.forEachIndexed { index, title ->
                Tab(
                    selected = adminTab == index,
                    onClick = { adminTab = index },
                    text = {
                        Text(
                            text = title,
                            fontSize = 11.sp,
                            fontWeight = if (adminTab == index) FontWeight.Bold else FontWeight.Normal
                        )
                    }
                )
            }
        }

        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 16.dp, vertical = 12.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            when (adminTab) {
                0 -> {
                    // TAB 0: Master Statewide Analytics
                    item {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            AdminMetricCard("Total Problems", "${allChallenges.size}", PrimaryTeal, Modifier.weight(1f))
                            AdminMetricCard("Active R&D", "${allProjects.size}", AccentSaffron, Modifier.weight(1f))
                            AdminMetricCard("Universities", "${allUniversities.size}", Color(0xFF6A1B9A), Modifier.weight(1f))
                        }
                    }

                    item {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            val totalBudgetSanctioned = allProjects.sumOf { it.budgetAllocated }
                            val totalBudgetSpent = allProjects.sumOf { it.budgetSpent }
                            AdminMetricCard("Grants Sanctioned", "₹${"%,.0f".format(totalBudgetSanctioned / 100000)}L", PrimaryNavy, Modifier.weight(1f))
                            AdminMetricCard("Grants Disbursed", "₹${"%,.0f".format(totalBudgetSpent / 100000)}L", Color(0xFF00695C), Modifier.weight(1f))
                            AdminMetricCard("AI Audit Logs", "${aiLogs.size}", AccentAmber, Modifier.weight(1f))
                        }
                    }

                    item {
                        Card(
                            shape = RoundedCornerShape(12.dp),
                            colors = CardDefaults.cardColors(containerColor = SecondaryContainer.copy(alpha = 0.5f)),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Column(modifier = Modifier.padding(14.dp)) {
                                Text("Platform Governance Quick Actions", fontWeight = FontWeight.Bold, fontSize = 13.sp, color = PrimaryTeal)
                                Spacer(modifier = Modifier.height(10.dp))
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    Button(
                                        onClick = {
                                            coroutineScope.launch {
                                                repository.runBatchFacultyAiAnalysis(allChallenges)
                                                Toast.makeText(context, "Batch AI Feasibility analysis completed across all challenges!", Toast.LENGTH_SHORT).show()
                                            }
                                        },
                                        modifier = Modifier.weight(1f),
                                        shape = RoundedCornerShape(8.dp),
                                        colors = ButtonDefaults.buttonColors(containerColor = PrimaryTeal),
                                        enabled = !isAnalyzingBatch
                                    ) {
                                        Icon(Icons.Default.AutoAwesome, contentDescription = null, modifier = Modifier.size(16.dp))
                                        Spacer(modifier = Modifier.width(4.dp))
                                        Text(if (isAnalyzingBatch) "Analyzing..." else "Batch AI Check", fontSize = 10.sp, fontWeight = FontWeight.Bold)
                                    }

                                    OutlinedButton(
                                        onClick = {
                                            coroutineScope.launch {
                                                val json = repository.exportFullPlatformDataJson()
                                                val clipboard = context.getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
                                                clipboard.setPrimaryClip(ClipData.newPlainText("Platform Master Export", json))
                                                Toast.makeText(context, "Platform state JSON exported to clipboard!", Toast.LENGTH_SHORT).show()
                                            }
                                        },
                                        modifier = Modifier.weight(1f),
                                        shape = RoundedCornerShape(8.dp)
                                    ) {
                                        Icon(Icons.Default.ContentCopy, contentDescription = null, modifier = Modifier.size(16.dp))
                                        Spacer(modifier = Modifier.width(4.dp))
                                        Text("Export JSON", fontSize = 10.sp, fontWeight = FontWeight.Bold)
                                    }
                                }
                            }
                        }
                    }

                    item {
                        Text("District-wise Problem Breakdown (24 Districts Active)", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                    }

                    val distMap = allChallenges.groupBy { it.district }
                    items(distMap.entries.toList().sortedByDescending { it.value.size }) { (dist, list) ->
                        Card(
                            shape = RoundedCornerShape(10.dp),
                            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Row(
                                modifier = Modifier.padding(12.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Icon(Icons.Default.LocationOn, contentDescription = null, tint = PrimaryTeal, modifier = Modifier.size(16.dp))
                                    Spacer(modifier = Modifier.width(6.dp))
                                    Text(dist, fontWeight = FontWeight.Bold, fontSize = 13.sp)
                                }
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Text("${list.size} Challenges", fontSize = 11.sp, fontWeight = FontWeight.SemiBold, color = PrimaryTeal)
                                    Spacer(modifier = Modifier.width(8.dp))
                                    Surface(
                                        shape = RoundedCornerShape(4.dp),
                                        color = if (list.any { it.priorityScore >= 80 }) PriorityCriticalRed.copy(alpha = 0.15f) else Color.Transparent
                                    ) {
                                        Text(
                                            text = "${list.count { it.priorityScore >= 80 }} Critical",
                                            fontSize = 10.sp,
                                            fontWeight = FontWeight.Bold,
                                            color = if (list.any { it.priorityScore >= 80 }) PriorityCriticalRed else Color.Gray,
                                            modifier = Modifier.padding(horizontal = 4.dp, vertical = 2.dp)
                                        )
                                    }
                                }
                            }
                        }
                    }
                }

                1 -> {
                    // TAB 1: Master Challenge Registry (Full CRUD & Controls)
                    item {
                        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            Text("Universal Challenge Registry", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                            
                            OutlinedTextField(
                                value = challengeSearchQuery,
                                onValueChange = { challengeSearchQuery = it },
                                placeholder = { Text("Search by title, district, or block...", fontSize = 12.sp) },
                                leadingIcon = { Icon(Icons.Default.Search, contentDescription = null, modifier = Modifier.size(18.dp)) },
                                trailingIcon = {
                                    if (challengeSearchQuery.isNotEmpty()) {
                                        IconButton(onClick = { challengeSearchQuery = "" }) {
                                            Icon(Icons.Default.Clear, contentDescription = "Clear", modifier = Modifier.size(16.dp))
                                        }
                                    }
                                },
                                modifier = Modifier.fillMaxWidth().height(50.dp),
                                shape = RoundedCornerShape(10.dp),
                                singleLine = true
                            )

                            // Status Filter Chips
                            LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                item {
                                    FilterChipSimple("All (${allChallenges.size})", selectedStatusFilter == null) {
                                        selectedStatusFilter = null
                                    }
                                }
                                ChallengeStatus.values().forEach { status ->
                                    val count = allChallenges.count { it.status == status }
                                    if (count > 0) {
                                        item {
                                            FilterChipSimple("${status.displayName} ($count)", selectedStatusFilter == status) {
                                                selectedStatusFilter = if (selectedStatusFilter == status) null else status
                                            }
                                        }
                                    }
                                }
                            }
                        }
                    }

                    val filteredChallenges = allChallenges.filter { ch ->
                        val matchesSearch = challengeSearchQuery.isEmpty() ||
                                ch.title.contains(challengeSearchQuery, ignoreCase = true) ||
                                ch.district.contains(challengeSearchQuery, ignoreCase = true) ||
                                ch.blockOrVillage.contains(challengeSearchQuery, ignoreCase = true)
                        val matchesStatus = selectedStatusFilter == null || ch.status == selectedStatusFilter
                        matchesSearch && matchesStatus
                    }

                    if (filteredChallenges.isEmpty()) {
                        item {
                            Card(
                                shape = RoundedCornerShape(10.dp),
                                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Box(modifier = Modifier.padding(24.dp), contentAlignment = Alignment.Center) {
                                    Text("No challenges match the active filter.")
                                }
                            }
                        }
                    }

                    items(filteredChallenges) { ch ->
                        Card(
                            shape = RoundedCornerShape(12.dp),
                            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Column(modifier = Modifier.padding(14.dp)) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text(ch.id, fontSize = 10.sp, fontWeight = FontWeight.Bold, color = PrimaryTeal)
                                    Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                        PriorityBadge(priority = ch.calculatedPriority, score = ch.priorityScore)
                                        StatusBadge(status = ch.status)
                                    }
                                }
                                Spacer(modifier = Modifier.height(6.dp))
                                Text(ch.title, fontWeight = FontWeight.Bold, fontSize = 14.sp)
                                Spacer(modifier = Modifier.height(4.dp))
                                Text(
                                    text = "Category: ${ch.category.displayName} • District: ${ch.district} (${ch.blockOrVillage}) • People Affected: ${ch.peopleAffected}",
                                    fontSize = 11.sp,
                                    color = Color.Gray
                                )
                                if (ch.estimatedBudget > 0) {
                                    Spacer(modifier = Modifier.height(4.dp))
                                    Text(
                                        text = "Estimated Budget: ₹${"%,.0f".format(ch.estimatedBudget)}",
                                        fontSize = 11.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = PrimaryTeal
                                    )
                                }

                                Spacer(modifier = Modifier.height(10.dp))
                                Divider(color = Color.LightGray.copy(alpha = 0.4f))
                                Spacer(modifier = Modifier.height(8.dp))

                                // Master Actions Row
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                                ) {
                                    OutlinedButton(
                                        onClick = { selectedChallengeForStatus = ch },
                                        modifier = Modifier.weight(1f).height(34.dp),
                                        shape = RoundedCornerShape(6.dp)
                                    ) {
                                        Icon(Icons.Default.Edit, contentDescription = null, modifier = Modifier.size(14.dp))
                                        Spacer(modifier = Modifier.width(3.dp))
                                        Text("Status", fontSize = 10.sp, fontWeight = FontWeight.Bold)
                                    }

                                    OutlinedButton(
                                        onClick = { selectedChallengeForEdit = ch },
                                        modifier = Modifier.weight(1f).height(34.dp),
                                        shape = RoundedCornerShape(6.dp)
                                    ) {
                                        Icon(Icons.Default.Calculate, contentDescription = null, modifier = Modifier.size(14.dp))
                                        Spacer(modifier = Modifier.width(3.dp))
                                        Text("Budget", fontSize = 10.sp, fontWeight = FontWeight.Bold)
                                    }

                                    Button(
                                        onClick = { onNavigateToChallengeDetail(ch.id) },
                                        modifier = Modifier.weight(1f).height(34.dp),
                                        shape = RoundedCornerShape(6.dp),
                                        colors = ButtonDefaults.buttonColors(containerColor = PrimaryNavy)
                                    ) {
                                        Text("View", fontSize = 10.sp, fontWeight = FontWeight.Bold, color = Color.White)
                                    }

                                    IconButton(
                                        onClick = { challengeToDelete = ch },
                                        modifier = Modifier.size(34.dp)
                                    ) {
                                        Icon(Icons.Default.Delete, contentDescription = "Delete", tint = PriorityCriticalRed, modifier = Modifier.size(18.dp))
                                    }
                                }
                            }
                        }
                    }
                }

                2 -> {
                    // TAB 2: Moderation Queue
                    item {
                        Text("Department Moderation & Validation Queue", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                    }

                    if (pendingChallenges.isEmpty()) {
                        item {
                            Card(
                                shape = RoundedCornerShape(12.dp),
                                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Box(modifier = Modifier.padding(24.dp), contentAlignment = Alignment.Center) {
                                    Text("No pending challenges in moderation queue. All clear!")
                                }
                            }
                        }
                    }

                    items(pendingChallenges) { ch ->
                        Card(
                            shape = RoundedCornerShape(12.dp),
                            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Column(modifier = Modifier.padding(14.dp)) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween
                                ) {
                                    PriorityBadge(priority = ch.calculatedPriority, score = ch.priorityScore)
                                    StatusBadge(status = ch.status)
                                }
                                Spacer(modifier = Modifier.height(6.dp))
                                Text(ch.title, fontWeight = FontWeight.Bold, fontSize = 14.sp)
                                Spacer(modifier = Modifier.height(4.dp))
                                Text("District: ${ch.district} • People: ${ch.peopleAffected}", fontSize = 11.sp, color = Color.Gray)
                                Spacer(modifier = Modifier.height(10.dp))
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    Button(
                                        onClick = {
                                            coroutineScope.launch {
                                                repository.validateChallenge(ch.id, approved = true)
                                                Toast.makeText(context, "Challenge approved for research!", Toast.LENGTH_SHORT).show()
                                            }
                                        },
                                        modifier = Modifier.weight(1f).height(36.dp),
                                        shape = RoundedCornerShape(8.dp),
                                        colors = ButtonDefaults.buttonColors(containerColor = PrimaryTeal)
                                    ) {
                                        Text("Approve & Validate", fontSize = 11.sp, fontWeight = FontWeight.Bold, color = Color.White)
                                    }

                                    OutlinedButton(
                                        onClick = { onNavigateToChallengeDetail(ch.id) },
                                        modifier = Modifier.weight(1f).height(36.dp),
                                        shape = RoundedCornerShape(8.dp)
                                    ) {
                                        Text("Review Details", fontSize = 11.sp)
                                    }
                                }
                            }
                        }
                    }
                }

                3 -> {
                    // TAB 3: Faculty Voting & AI Feasibility Console
                    item {
                        Card(
                            shape = RoundedCornerShape(12.dp),
                            colors = CardDefaults.cardColors(containerColor = PrimaryNavy),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Column(modifier = Modifier.padding(14.dp)) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Row(verticalAlignment = Alignment.CenterVertically) {
                                        Icon(Icons.Default.HowToVote, contentDescription = null, tint = AccentAmber)
                                        Spacer(modifier = Modifier.width(8.dp))
                                        Text("Statewide Faculty Voting Session", fontWeight = FontWeight.Bold, fontSize = 13.sp, color = Color.White)
                                    }
                                    Surface(
                                        shape = RoundedCornerShape(4.dp),
                                        color = if (votingSiteStatus == VotingSiteStatus.ACTIVE_VOTING) PriorityLowGreen else AccentAmber
                                    ) {
                                        Text(
                                            text = votingSiteStatus.name.replace("_", " "),
                                            fontSize = 9.sp,
                                            fontWeight = FontWeight.Bold,
                                            color = PrimaryNavy,
                                            modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                                        )
                                    }
                                }
                                Spacer(modifier = Modifier.height(10.dp))
                                Text("Session Control (Admin Override):", fontSize = 11.sp, color = Color.White.copy(alpha = 0.8f))
                                Spacer(modifier = Modifier.height(6.dp))

                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                                ) {
                                    VotingStatusSwitchButton(
                                        label = "Active",
                                        isSelected = votingSiteStatus == VotingSiteStatus.ACTIVE_VOTING,
                                        color = PriorityLowGreen,
                                        modifier = Modifier.weight(1f)
                                    ) { repository.setVotingSiteStatus(VotingSiteStatus.ACTIVE_VOTING) }

                                    VotingStatusSwitchButton(
                                        label = "Quorum",
                                        isSelected = votingSiteStatus == VotingSiteStatus.QUORUM_REACHED,
                                        color = AccentAmber,
                                        modifier = Modifier.weight(1f)
                                    ) { repository.setVotingSiteStatus(VotingSiteStatus.QUORUM_REACHED) }

                                    VotingStatusSwitchButton(
                                        label = "Concluded",
                                        isSelected = votingSiteStatus == VotingSiteStatus.VOTING_CONCLUDED,
                                        color = Color(0xFF42A5F5),
                                        modifier = Modifier.weight(1f)
                                    ) { repository.setVotingSiteStatus(VotingSiteStatus.VOTING_CONCLUDED) }

                                    VotingStatusSwitchButton(
                                        label = "Locked",
                                        isSelected = votingSiteStatus == VotingSiteStatus.GRANT_ALLOCATION_LOCKED,
                                        color = PriorityCriticalRed,
                                        modifier = Modifier.weight(1f)
                                    ) { repository.setVotingSiteStatus(VotingSiteStatus.GRANT_ALLOCATION_LOCKED) }
                                }
                            }
                        }
                    }

                    item {
                        Text("Consolidated Faculty Reviews & AI Scores", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                    }

                    items(allChallenges) { ch ->
                        val votes = facultyVotesMap[ch.id] ?: emptyList()
                        val aiAnalysis = facultyAiMap[ch.id]

                        Card(
                            shape = RoundedCornerShape(10.dp),
                            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Column(modifier = Modifier.padding(12.dp)) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text(ch.title, fontWeight = FontWeight.Bold, fontSize = 13.sp, modifier = Modifier.weight(1f))
                                    Spacer(modifier = Modifier.width(8.dp))
                                    if (aiAnalysis != null) {
                                        Surface(
                                            shape = RoundedCornerShape(4.dp),
                                            color = PrimaryTeal.copy(alpha = 0.15f)
                                        ) {
                                            Text(
                                                text = "AI Score: ${aiAnalysis.compositeReadinessScore}%",
                                                fontSize = 10.sp,
                                                fontWeight = FontWeight.Bold,
                                                color = PrimaryTeal,
                                                modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                                            )
                                        }
                                    }
                                }

                                Spacer(modifier = Modifier.height(4.dp))
                                Text("Votes Recorded: ${votes.size} faculty reviewers", fontSize = 11.sp, color = Color.Gray)

                                if (votes.isNotEmpty()) {
                                    Spacer(modifier = Modifier.height(6.dp))
                                    votes.forEach { v ->
                                        Surface(
                                            shape = RoundedCornerShape(6.dp),
                                            color = SecondaryContainer.copy(alpha = 0.4f),
                                            modifier = Modifier.fillMaxWidth().padding(vertical = 2.dp)
                                        ) {
                                            Row(
                                                modifier = Modifier.padding(8.dp),
                                                verticalAlignment = Alignment.CenterVertically,
                                                horizontalArrangement = Arrangement.SpaceBetween
                                            ) {
                                                Column(modifier = Modifier.weight(1f)) {
                                                    Text("${v.facultyName} • ${v.universityName}", fontWeight = FontWeight.Bold, fontSize = 11.sp)
                                                    Text(v.comment, fontSize = 10.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                                }
                                                Surface(shape = RoundedCornerShape(4.dp), color = PrimaryTeal) {
                                                    Text("${v.feasibilityRating}★", fontSize = 10.sp, fontWeight = FontWeight.Bold, color = Color.White, modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp))
                                                }
                                            }
                                        }
                                    }
                                }
                            }
                        }
                    }
                }

                4 -> {
                    // TAB 4: Projects & Grants Disbursal
                    item {
                        Text("University Innovation Projects & Grant Disbursals", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                    }

                    if (allProjects.isEmpty()) {
                        item {
                            Card(
                                shape = RoundedCornerShape(10.dp),
                                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Box(modifier = Modifier.padding(24.dp), contentAlignment = Alignment.Center) {
                                    Text("No active university R&D projects found.")
                                }
                            }
                        }
                    }

                    items(allProjects) { pr ->
                        Card(
                            shape = RoundedCornerShape(12.dp),
                            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Column(modifier = Modifier.padding(14.dp)) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text(pr.id, fontSize = 10.sp, fontWeight = FontWeight.Bold, color = PrimaryTeal)
                                    Surface(
                                        shape = RoundedCornerShape(4.dp),
                                        color = SecondaryContainer
                                    ) {
                                        Text(
                                            text = pr.status.name.replace("_", " "),
                                            fontSize = 9.sp,
                                            fontWeight = FontWeight.Bold,
                                            color = PrimaryTeal,
                                            modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                                        )
                                    }
                                }
                                Spacer(modifier = Modifier.height(6.dp))
                                Text(pr.title, fontWeight = FontWeight.Bold, fontSize = 14.sp)
                                Spacer(modifier = Modifier.height(4.dp))
                                Text("HEI: ${pr.universityName} • Lead: ${pr.facultyMentorName}", fontSize = 11.sp, color = Color.Gray)
                                Spacer(modifier = Modifier.height(8.dp))

                                // Budget Allocation Bar
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween
                                ) {
                                    Text("Sanctioned Grant: ₹${"%,.0f".format(pr.budgetAllocated)}", fontSize = 11.sp, fontWeight = FontWeight.Bold)
                                    Text("Disbursed: ₹${"%,.0f".format(pr.budgetSpent)}", fontSize = 11.sp, color = Color.Gray)
                                }

                                Spacer(modifier = Modifier.height(10.dp))
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    Button(
                                        onClick = { selectedProjectForGrant = pr },
                                        modifier = Modifier.weight(1f).height(36.dp),
                                        shape = RoundedCornerShape(8.dp),
                                        colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF00695C))
                                    ) {
                                        Icon(Icons.Default.Savings, contentDescription = null, modifier = Modifier.size(14.dp))
                                        Spacer(modifier = Modifier.width(4.dp))
                                        Text("Disburse Grant", fontSize = 11.sp, fontWeight = FontWeight.Bold, color = Color.White)
                                    }

                                    OutlinedButton(
                                        onClick = { selectedProjectForStatus = pr },
                                        modifier = Modifier.weight(1f).height(36.dp),
                                        shape = RoundedCornerShape(8.dp)
                                    ) {
                                        Text("Status", fontSize = 11.sp, fontWeight = FontWeight.Bold)
                                    }

                                    Button(
                                        onClick = { onNavigateToProjectDetail(pr.id) },
                                        modifier = Modifier.height(36.dp),
                                        shape = RoundedCornerShape(8.dp),
                                        colors = ButtonDefaults.buttonColors(containerColor = PrimaryNavy)
                                    ) {
                                        Text("Details", fontSize = 11.sp, color = Color.White)
                                    }
                                }
                            }
                        }
                    }
                }

                5 -> {
                    // TAB 5: Universities & Labs
                    item {
                        Text("Registered Higher Education Institutions (HEIs)", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                    }

                    items(allUniversities) { uni ->
                        Card(
                            shape = RoundedCornerShape(12.dp),
                            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Column(modifier = Modifier.padding(14.dp)) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Row(verticalAlignment = Alignment.CenterVertically) {
                                        Icon(Icons.Default.School, contentDescription = null, tint = PrimaryTeal)
                                        Spacer(modifier = Modifier.width(8.dp))
                                        Text(uni.name, fontWeight = FontWeight.Bold, fontSize = 13.sp)
                                    }
                                    Surface(shape = RoundedCornerShape(4.dp), color = SecondaryContainer) {
                                        Text(uni.code, fontSize = 10.sp, fontWeight = FontWeight.Bold, color = PrimaryTeal, modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp))
                                    }
                                }
                                Spacer(modifier = Modifier.height(6.dp))
                                Text("District: ${uni.district} • Active Projects: ${uni.activeProjectsCount}", fontSize = 11.sp, color = Color.Gray)
                                Spacer(modifier = Modifier.height(4.dp))
                                Text("Key Expertise: ${uni.keyExpertise}", fontSize = 10.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                Spacer(modifier = Modifier.height(4.dp))
                                Text("Departments: ${uni.departments}", fontSize = 10.sp, color = Color.Gray)
                            }
                        }
                    }
                }

                6 -> {
                    // TAB 6: User Directory & Persona Masquerade
                    item {
                        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            Text("User Directory & Persona Masquerade", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                            Text("Click 'Switch Persona' to instantly test the platform as that user role.", fontSize = 11.sp, color = Color.Gray)
                            
                            OutlinedTextField(
                                value = userSearchQuery,
                                onValueChange = { userSearchQuery = it },
                                placeholder = { Text("Search users by name, role, or phone...", fontSize = 12.sp) },
                                leadingIcon = { Icon(Icons.Default.Search, contentDescription = null, modifier = Modifier.size(18.dp)) },
                                modifier = Modifier.fillMaxWidth().height(50.dp),
                                shape = RoundedCornerShape(10.dp),
                                singleLine = true
                            )
                        }
                    }

                    val filteredUsers = allUsers.filter { u ->
                        userSearchQuery.isEmpty() ||
                                u.name.contains(userSearchQuery, ignoreCase = true) ||
                                u.role.name.contains(userSearchQuery, ignoreCase = true) ||
                                u.district.contains(userSearchQuery, ignoreCase = true)
                    }

                    items(filteredUsers) { user ->
                        val isCurrent = user.id == currentUser?.id
                        Card(
                            shape = RoundedCornerShape(10.dp),
                            colors = CardDefaults.cardColors(
                                containerColor = if (isCurrent) SecondaryContainer.copy(alpha = 0.5f) else MaterialTheme.colorScheme.surface
                            ),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Row(
                                modifier = Modifier.padding(12.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Row(verticalAlignment = Alignment.CenterVertically) {
                                        Text(user.name, fontWeight = FontWeight.Bold, fontSize = 13.sp)
                                        if (isCurrent) {
                                            Spacer(modifier = Modifier.width(6.dp))
                                            Surface(shape = RoundedCornerShape(4.dp), color = PrimaryTeal) {
                                                Text("ACTIVE NOW", fontSize = 8.sp, fontWeight = FontWeight.Bold, color = Color.White, modifier = Modifier.padding(horizontal = 4.dp, vertical = 2.dp))
                                            }
                                        }
                                    }
                                    Spacer(modifier = Modifier.height(2.dp))
                                    Text("${user.role.displayName} • ${user.district}", fontSize = 11.sp, color = PrimaryTeal, fontWeight = FontWeight.SemiBold)
                                    Text("Phone: ${user.phone} • ${user.designation}", fontSize = 10.sp, color = Color.Gray)
                                }

                                Button(
                                    onClick = {
                                        repository.switchUserRole(user.role)
                                        Toast.makeText(context, "Switched role to ${user.name} (${user.role.displayName})", Toast.LENGTH_SHORT).show()
                                    },
                                    modifier = Modifier.height(34.dp),
                                    shape = RoundedCornerShape(6.dp),
                                    colors = ButtonDefaults.buttonColors(
                                        containerColor = if (isCurrent) Color.Gray else PrimaryTeal
                                    ),
                                    enabled = !isCurrent
                                ) {
                                    Text(if (isCurrent) "Current" else "Switch Persona", fontSize = 10.sp, fontWeight = FontWeight.Bold)
                                }
                            }
                        }
                    }
                }

                7 -> {
                    // TAB 7: AI Audit Logs & System Diagnostics
                    item {
                        Card(
                            shape = RoundedCornerShape(12.dp),
                            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Column(modifier = Modifier.padding(14.dp)) {
                                Text("System Diagnostics & Settings", fontWeight = FontWeight.Bold, fontSize = 13.sp, color = PrimaryTeal)
                                Spacer(modifier = Modifier.height(8.dp))
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.SpaceBetween
                                ) {
                                    Column {
                                        Text("Simulated Offline Mode", fontWeight = FontWeight.Bold, fontSize = 12.sp)
                                        Text("Toggle to test Room local caching & background sync", fontSize = 10.sp, color = Color.Gray)
                                    }
                                    Switch(
                                        checked = isOffline,
                                        onCheckedChange = { repository.setOfflineMode(it) }
                                    )
                                }
                            }
                        }
                    }

                    item {
                        Text("AI System Audit Logs (Section 7A Auditable Log)", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                    }

                    items(aiLogs) { log ->
                        Card(
                            shape = RoundedCornerShape(10.dp),
                            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Column(modifier = Modifier.padding(12.dp)) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text(log.action, fontWeight = FontWeight.Bold, fontSize = 12.sp, color = PrimaryTeal)
                                    Surface(
                                        shape = RoundedCornerShape(4.dp),
                                        color = if (log.wasFallbackUsed) Color(0xFFFFF3E0) else Color(0xFFE8F5E9)
                                    ) {
                                        Text(
                                            text = if (log.wasFallbackUsed) "Fallback Rule" else "Gemini Flash API",
                                            fontSize = 9.sp,
                                            fontWeight = FontWeight.Bold,
                                            color = if (log.wasFallbackUsed) AccentSaffron else PriorityLowGreen,
                                            modifier = Modifier.padding(horizontal = 4.dp, vertical = 2.dp)
                                        )
                                    }
                                }
                                Spacer(modifier = Modifier.height(4.dp))
                                Text("Model: ${log.modelName} • Latency: ${log.latencyMs}ms", fontSize = 10.sp, color = Color.Gray)
                                Spacer(modifier = Modifier.height(4.dp))
                                Text("Input: ${log.inputSummary}", fontSize = 11.sp)
                                Text("Output: ${log.outputSummary}", fontSize = 11.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                            }
                        }
                    }
                }
            }

            item {
                Spacer(modifier = Modifier.height(24.dp))
            }
        }
    }

    // --- Interactive Admin Dialogs ---

    // 1. Challenge Status Dialog
    if (selectedChallengeForStatus != null) {
        val ch = selectedChallengeForStatus!!
        AlertDialog(
            onDismissRequest = { selectedChallengeForStatus = null },
            title = { Text("Change Challenge Status") },
            text = {
                Column(modifier = Modifier.verticalScroll(rememberScrollState())) {
                    Text(ch.title, fontWeight = FontWeight.Bold, fontSize = 13.sp)
                    Spacer(modifier = Modifier.height(8.dp))
                    ChallengeStatus.values().forEach { st ->
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable {
                                    coroutineScope.launch {
                                        repository.adminUpdateChallengeStatus(ch.id, st)
                                        selectedChallengeForStatus = null
                                        Toast.makeText(context, "Status updated to ${st.displayName}", Toast.LENGTH_SHORT).show()
                                    }
                                }
                                .padding(vertical = 8.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = st.displayName,
                                fontSize = 12.sp,
                                fontWeight = if (st == ch.status) FontWeight.Bold else FontWeight.Normal,
                                color = if (st == ch.status) PrimaryTeal else MaterialTheme.colorScheme.onSurface
                            )
                        }
                    }
                }
            },
            confirmButton = {},
            dismissButton = {
                TextButton(onClick = { selectedChallengeForStatus = null }) {
                    Text("Cancel")
                }
            }
        )
    }

    // 2. Budget & Priority Override Dialog
    if (selectedChallengeForEdit != null) {
        val ch = selectedChallengeForEdit!!
        var priorityText by remember { mutableStateOf(ch.priorityScore.toString()) }
        var budgetText by remember { mutableStateOf(ch.estimatedBudget.toLong().toString()) }

        AlertDialog(
            onDismissRequest = { selectedChallengeForEdit = null },
            title = { Text("Override Priority & Budget") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text(ch.title, fontWeight = FontWeight.Bold, fontSize = 12.sp)
                    OutlinedTextField(
                        value = priorityText,
                        onValueChange = { priorityText = it },
                        label = { Text("Priority Score (0 - 100)") },
                        modifier = Modifier.fillMaxWidth()
                    )
                    OutlinedTextField(
                        value = budgetText,
                        onValueChange = { budgetText = it },
                        label = { Text("Estimated Grant Budget (₹)") },
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        val p = priorityText.toIntOrNull() ?: ch.priorityScore
                        val b = budgetText.toDoubleOrNull() ?: ch.estimatedBudget
                        coroutineScope.launch {
                            repository.adminUpdateChallengePriorityAndBudget(ch.id, p, b)
                            selectedChallengeForEdit = null
                            Toast.makeText(context, "Challenge priority & budget updated!", Toast.LENGTH_SHORT).show()
                        }
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = PrimaryTeal)
                ) {
                    Text("Save Changes")
                }
            },
            dismissButton = {
                TextButton(onClick = { selectedChallengeForEdit = null }) {
                    Text("Cancel")
                }
            }
        )
    }

    // 3. Grant Disbursal Dialog
    if (selectedProjectForGrant != null) {
        val pr = selectedProjectForGrant!!
        var grantAmountText by remember { mutableStateOf("150000") }

        AlertDialog(
            onDismissRequest = { selectedProjectForGrant = null },
            title = { Text("Sanction & Disburse Grant Funds") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text("Project: ${pr.title}", fontWeight = FontWeight.Bold, fontSize = 12.sp)
                    Text("Institution: ${pr.universityName}", fontSize = 11.sp, color = Color.Gray)
                    Text("Current Sanctioned: ₹${"%,.0f".format(pr.budgetAllocated)}", fontSize = 11.sp, fontWeight = FontWeight.SemiBold)
                    OutlinedTextField(
                        value = grantAmountText,
                        onValueChange = { grantAmountText = it },
                        label = { Text("Additional Grant Amount (₹)") },
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        val amount = grantAmountText.toDoubleOrNull() ?: 0.0
                        if (amount > 0) {
                            coroutineScope.launch {
                                repository.adminDisburseGrant(pr.id, amount)
                                selectedProjectForGrant = null
                                Toast.makeText(context, "₹${"%,.0f".format(amount)} grant sanctioned!", Toast.LENGTH_SHORT).show()
                            }
                        }
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF00695C))
                ) {
                    Text("Disburse Funds")
                }
            },
            dismissButton = {
                TextButton(onClick = { selectedProjectForGrant = null }) {
                    Text("Cancel")
                }
            }
        )
    }

    // 4. Project Status Dialog
    if (selectedProjectForStatus != null) {
        val pr = selectedProjectForStatus!!
        AlertDialog(
            onDismissRequest = { selectedProjectForStatus = null },
            title = { Text("Change Project Milestone Status") },
            text = {
                Column(modifier = Modifier.verticalScroll(rememberScrollState())) {
                    Text(pr.title, fontWeight = FontWeight.Bold, fontSize = 13.sp)
                    Spacer(modifier = Modifier.height(8.dp))
                    ProjectStatus.values().forEach { st ->
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable {
                                    coroutineScope.launch {
                                        repository.adminUpdateProjectStatus(pr.id, st)
                                        selectedProjectForStatus = null
                                        Toast.makeText(context, "Project status updated to ${st.name}", Toast.LENGTH_SHORT).show()
                                    }
                                }
                                .padding(vertical = 8.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = st.name.replace("_", " "),
                                fontSize = 12.sp,
                                fontWeight = if (st == pr.status) FontWeight.Bold else FontWeight.Normal,
                                color = if (st == pr.status) PrimaryTeal else MaterialTheme.colorScheme.onSurface
                            )
                        }
                    }
                }
            },
            confirmButton = {},
            dismissButton = {
                TextButton(onClick = { selectedProjectForStatus = null }) {
                    Text("Cancel")
                }
            }
        )
    }

    // 5. Delete Challenge Dialog
    if (challengeToDelete != null) {
        val ch = challengeToDelete!!
        AlertDialog(
            onDismissRequest = { challengeToDelete = null },
            title = { Text("Delete Challenge?") },
            text = {
                Text("Are you sure you want to permanently delete '${ch.title}' (${ch.id}) from the database?")
            },
            confirmButton = {
                Button(
                    onClick = {
                        coroutineScope.launch {
                            repository.adminDeleteChallenge(ch.id)
                            challengeToDelete = null
                            Toast.makeText(context, "Challenge deleted from system", Toast.LENGTH_SHORT).show()
                        }
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = PriorityCriticalRed)
                ) {
                    Text("Delete")
                }
            },
            dismissButton = {
                TextButton(onClick = { challengeToDelete = null }) {
                    Text("Cancel")
                }
            }
        )
    }
}

@Composable
private fun AdminShortcutChip(label: String, color: Color, onClick: () -> Unit) {
    Surface(
        shape = RoundedCornerShape(14.dp),
        color = color.copy(alpha = 0.2f),
        border = androidx.compose.foundation.BorderStroke(1.dp, color),
        modifier = Modifier.clickable(onClick = onClick)
    ) {
        Text(
            text = label,
            fontSize = 11.sp,
            fontWeight = FontWeight.Bold,
            color = Color.White,
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp)
        )
    }
}

@Composable
private fun FilterChipSimple(label: String, isSelected: Boolean, onClick: () -> Unit) {
    Surface(
        shape = RoundedCornerShape(14.dp),
        color = if (isSelected) PrimaryTeal else MaterialTheme.colorScheme.surface,
        border = androidx.compose.foundation.BorderStroke(1.dp, if (isSelected) PrimaryTeal else Color.LightGray),
        modifier = Modifier.clickable(onClick = onClick)
    ) {
        Text(
            text = label,
            fontSize = 11.sp,
            fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Normal,
            color = if (isSelected) Color.White else MaterialTheme.colorScheme.onSurface,
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp)
        )
    }
}

@Composable
private fun VotingStatusSwitchButton(
    label: String,
    isSelected: Boolean,
    color: Color,
    modifier: Modifier = Modifier,
    onClick: () -> Unit
) {
    Surface(
        shape = RoundedCornerShape(6.dp),
        color = if (isSelected) color else Color.White.copy(alpha = 0.15f),
        modifier = modifier.clickable(onClick = onClick)
    ) {
        Box(modifier = Modifier.padding(vertical = 6.dp), contentAlignment = Alignment.Center) {
            Text(
                text = label,
                fontSize = 10.sp,
                fontWeight = FontWeight.Bold,
                color = if (isSelected) PrimaryNavy else Color.White
            )
        }
    }
}

@Composable
private fun AdminMetricCard(title: String, value: String, color: Color, modifier: Modifier = Modifier) {
    Card(
        shape = RoundedCornerShape(10.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        modifier = modifier
    ) {
        Column(modifier = Modifier.padding(10.dp)) {
            Text(value, fontSize = 16.sp, fontWeight = FontWeight.Bold, color = color)
            Text(title, fontSize = 9.sp, color = Color.Gray)
        }
    }
}

@Composable
fun OfflineSyncQueueScreen(
    repository: AppRepository,
    onNavigateToDetail: (String) -> Unit,
    onBack: () -> Unit
) {
    val drafts by repository.offlineDrafts.collectAsState(initial = emptyList())
    val isOffline by repository.isOfflineMode.collectAsState()
    val syncMessage by repository.syncMessage.collectAsState()
    val coroutineScope = rememberCoroutineScope()
    var isSyncing by remember { mutableStateOf(false) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
    ) {
        Surface(color = PrimaryNavy, modifier = Modifier.fillMaxWidth()) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 14.dp, vertical = 12.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                IconButton(onClick = onBack, modifier = Modifier.size(32.dp)) {
                    Icon(Icons.Default.ArrowBack, contentDescription = "Back", tint = Color.White)
                }
                Spacer(modifier = Modifier.width(8.dp))
                Column {
                    Text("Offline Drafts & Sync Queue", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold, color = Color.White)
                    Text("${drafts.size} drafts waiting for cloud sync", style = MaterialTheme.typography.bodySmall, color = AccentAmber)
                }
            }
        }

        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            // Offline Mode Simulation Switch
            Card(
                shape = RoundedCornerShape(12.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier.padding(14.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            if (isOffline) Icons.Default.WifiOff else Icons.Default.Wifi,
                            contentDescription = null,
                            tint = if (isOffline) AccentSaffron else PriorityLowGreen
                        )
                        Spacer(modifier = Modifier.width(10.dp))
                        Column {
                            Text(
                                text = if (isOffline) "Simulated Offline Mode: ACTIVE" else "Network Status: ONLINE",
                                fontWeight = FontWeight.Bold,
                                fontSize = 13.sp
                            )
                            Text("Toggle to test offline caching & auto-sync", fontSize = 11.sp, color = Color.Gray)
                        }
                    }
                    Switch(
                        checked = isOffline,
                        onCheckedChange = { repository.setOfflineMode(it) },
                        colors = SwitchDefaults.colors(checkedThumbColor = AccentSaffron)
                    )
                }
            }

            if (syncMessage != null) {
                Surface(
                    shape = RoundedCornerShape(8.dp),
                    color = SecondaryContainer,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(
                        text = syncMessage ?: "",
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold,
                        color = PrimaryTeal,
                        modifier = Modifier.padding(10.dp)
                    )
                }
            }

            Button(
                onClick = {
                    coroutineScope.launch {
                        isSyncing = true
                        repository.syncOfflineDrafts()
                        isSyncing = false
                    }
                },
                modifier = Modifier.fillMaxWidth().height(48.dp).testTag("sync_all_button"),
                shape = RoundedCornerShape(10.dp),
                colors = ButtonDefaults.buttonColors(containerColor = PrimaryTeal),
                enabled = drafts.isNotEmpty() && !isSyncing
            ) {
                if (isSyncing) {
                    CircularProgressIndicator(color = Color.White, modifier = Modifier.size(20.dp))
                } else {
                    Icon(Icons.Default.CloudSync, contentDescription = null, tint = Color.White)
                    Spacer(modifier = Modifier.width(8.dp))
                    Text("Sync All Offline Drafts Now", fontWeight = FontWeight.Bold, color = Color.White)
                }
            }

            Text("PENDING DRAFTS", fontSize = 11.sp, fontWeight = FontWeight.Bold, color = Color.Gray)

            LazyColumn(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                if (drafts.isEmpty()) {
                    item {
                        Box(
                            modifier = Modifier.fillMaxWidth().padding(top = 30.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Text("No pending drafts. All data is synchronized.", color = Color.Gray)
                        }
                    }
                }

                items(drafts) { draft ->
                    Card(
                        shape = RoundedCornerShape(10.dp),
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                        modifier = Modifier.fillMaxWidth().clickable { onNavigateToDetail(draft.id) }
                    ) {
                        Column(modifier = Modifier.padding(12.dp)) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Text(draft.id, fontWeight = FontWeight.Bold, fontSize = 12.sp, color = PrimaryTeal)
                                Text("Pending Sync", fontSize = 10.sp, color = AccentSaffron, fontWeight = FontWeight.Bold)
                            }
                            Spacer(modifier = Modifier.height(4.dp))
                            Text(draft.title, fontWeight = FontWeight.Bold, fontSize = 13.sp)
                            Text("${draft.district} • ${draft.category.displayName}", fontSize = 11.sp, color = Color.Gray)
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun NotificationsScreen(
    repository: AppRepository,
    currentUser: UserEntity?,
    onNavigateToChallengeDetail: (String) -> Unit,
    onNavigateToProjectDetail: (String) -> Unit,
    onBack: () -> Unit
) {
    val userId = currentUser?.id ?: "usr-cit-001"
    val notifications by repository.getNotificationsForUser(userId).collectAsState(initial = emptyList())
    val coroutineScope = rememberCoroutineScope()

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
    ) {
        Surface(color = PrimaryNavy, modifier = Modifier.fillMaxWidth()) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 14.dp, vertical = 12.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    IconButton(onClick = onBack, modifier = Modifier.size(32.dp)) {
                        Icon(Icons.Default.ArrowBack, contentDescription = "Back", tint = Color.White)
                    }
                    Spacer(modifier = Modifier.width(8.dp))
                    Text("Notifications & Alerts", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold, color = Color.White)
                }

                TextButton(
                    onClick = {
                        coroutineScope.launch {
                            repository.markAllNotificationsAsRead(userId)
                        }
                    }
                ) {
                    Text("Mark All Read", color = AccentAmber, fontSize = 11.sp, fontWeight = FontWeight.Bold)
                }
            }
        }

        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            if (notifications.isEmpty()) {
                item {
                    Box(modifier = Modifier.fillMaxWidth().padding(top = 40.dp), contentAlignment = Alignment.Center) {
                        Text("No notifications yet.", color = Color.Gray)
                    }
                }
            }

            items(notifications) { notif ->
                Card(
                    shape = RoundedCornerShape(10.dp),
                    colors = CardDefaults.cardColors(
                        containerColor = if (notif.isRead) MaterialTheme.colorScheme.surface else SecondaryContainer.copy(alpha = 0.6f)
                    ),
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable {
                            if (notif.relatedChallengeId.isNotEmpty()) {
                                onNavigateToChallengeDetail(notif.relatedChallengeId)
                            } else if (notif.relatedProjectId.isNotEmpty()) {
                                onNavigateToProjectDetail(notif.relatedProjectId)
                            }
                        }
                ) {
                    Column(modifier = Modifier.padding(12.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text(notif.title, fontWeight = FontWeight.Bold, fontSize = 13.sp)
                            if (!notif.isRead) {
                                Box(modifier = Modifier.size(8.dp).clip(CircleShape).background(AccentSaffron))
                            }
                        }
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(notif.message, fontSize = 12.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        Spacer(modifier = Modifier.height(6.dp))
                        Text(
                            text = SimpleDateFormat("dd MMM yyyy, hh:mm a", Locale.getDefault()).format(Date(notif.createdAt)),
                            fontSize = 9.sp,
                            color = Color.Gray
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun UserProfileScreen(
    repository: AppRepository,
    currentUser: UserEntity?,
    onBack: () -> Unit,
    onLogout: () -> Unit
) {
    val context = LocalContext.current
    val isOffline by repository.isOfflineMode.collectAsState()
    val currentLang by repository.currentLanguage.collectAsState()
    val coroutineScope = rememberCoroutineScope()
    val scrollState = rememberScrollState()

    var showDeleteConfirm by remember { mutableStateOf(false) }
    var exportedJsonPreview by remember { mutableStateOf<String?>(null) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
    ) {
        Surface(color = PrimaryNavy, modifier = Modifier.fillMaxWidth()) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 14.dp, vertical = 12.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                IconButton(onClick = onBack, modifier = Modifier.size(32.dp)) {
                    Icon(Icons.Default.ArrowBack, contentDescription = "Back", tint = Color.White)
                }
                Spacer(modifier = Modifier.width(8.dp))
                Text("Profile & DPDP Act Privacy Settings", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold, color = Color.White)
            }
        }

        Column(
            modifier = Modifier
                .weight(1f)
                .verticalScroll(scrollState)
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            // User Card
            Card(
                shape = RoundedCornerShape(14.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Surface(
                            shape = CircleShape,
                            color = PrimaryTeal,
                            modifier = Modifier.size(48.dp)
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Icon(Icons.Default.Person, contentDescription = null, tint = Color.White, modifier = Modifier.size(28.dp))
                            }
                        }
                        Spacer(modifier = Modifier.width(12.dp))
                        Column {
                            Text(currentUser?.name ?: "User", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                            Text("${currentUser?.role?.displayName} • ${currentUser?.district}", fontSize = 12.sp, color = PrimaryTeal, fontWeight = FontWeight.SemiBold)
                            Text(currentUser?.phone ?: "", fontSize = 11.sp, color = Color.Gray)
                        }
                    }
                    if (currentUser?.organizationName?.isNotEmpty() == true) {
                        Spacer(modifier = Modifier.height(10.dp))
                        Text("Affiliation: ${currentUser.organizationName}", fontSize = 11.sp, color = Color.DarkGray)
                    }
                }
            }

            // Language Preference
            Card(
                shape = RoundedCornerShape(12.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier.padding(14.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Default.Language, contentDescription = null, tint = PrimaryTeal)
                        Spacer(modifier = Modifier.width(10.dp))
                        Column {
                            Text("Language (भाषा)", fontWeight = FontWeight.Bold, fontSize = 13.sp)
                            Text(if (currentLang == AppLanguage.HINDI) "वर्तमान भाषा: हिन्दी" else "Current: English", fontSize = 11.sp, color = Color.Gray)
                        }
                    }
                    Button(
                        onClick = {
                            repository.setLanguage(if (currentLang == AppLanguage.ENGLISH) AppLanguage.HINDI else AppLanguage.ENGLISH)
                        },
                        shape = RoundedCornerShape(8.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = PrimaryTeal)
                    ) {
                        Text(if (currentLang == AppLanguage.ENGLISH) "Switch to हिन्दी" else "Switch to English", fontSize = 11.sp, color = Color.White)
                    }
                }
            }

            // DPDP Act 2023 Compliance Panel (Section 28)
            Card(
                shape = RoundedCornerShape(12.dp),
                colors = CardDefaults.cardColors(containerColor = SecondaryContainer.copy(alpha = 0.5f)),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(14.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Default.VerifiedUser, contentDescription = null, tint = PrimaryTeal)
                        Spacer(modifier = Modifier.width(8.dp))
                        Text("DPDP Act 2023 Data Rights", fontWeight = FontWeight.Bold, fontSize = 13.sp, color = PrimaryTeal)
                    }
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(
                        text = "Under the Digital Personal Data Protection Act, 2023, you have the statutory right to access, export, and erase all personal geolocation and problem logging records associated with your account.",
                        fontSize = 11.sp,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        lineHeight = 15.sp
                    )

                    Spacer(modifier = Modifier.height(12.dp))

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        OutlinedButton(
                            onClick = {
                                coroutineScope.launch {
                                    val json = repository.exportUserDataJson(currentUser?.id ?: "usr-cit-001")
                                    exportedJsonPreview = json
                                    val clipboard = context.getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
                                    clipboard.setPrimaryClip(ClipData.newPlainText("DPDP Export", json))
                                    Toast.makeText(context, "Data export copied to clipboard!", Toast.LENGTH_SHORT).show()
                                }
                            },
                            modifier = Modifier.weight(1f).height(40.dp),
                            shape = RoundedCornerShape(8.dp)
                        ) {
                            Icon(Icons.Default.Download, contentDescription = null, modifier = Modifier.size(16.dp))
                            Spacer(modifier = Modifier.width(4.dp))
                            Text("Export JSON", fontSize = 11.sp, fontWeight = FontWeight.Bold)
                        }

                        Button(
                            onClick = { showDeleteConfirm = true },
                            modifier = Modifier.weight(1f).height(40.dp),
                            shape = RoundedCornerShape(8.dp),
                            colors = ButtonDefaults.buttonColors(containerColor = PriorityCriticalRed)
                        ) {
                            Icon(Icons.Default.DeleteForever, contentDescription = null, tint = Color.White, modifier = Modifier.size(16.dp))
                            Spacer(modifier = Modifier.width(4.dp))
                            Text("Erase Data", fontSize = 11.sp, fontWeight = FontWeight.Bold, color = Color.White)
                        }
                    }
                }
            }

            if (exportedJsonPreview != null) {
                Card(
                    shape = RoundedCornerShape(10.dp),
                    colors = CardDefaults.cardColors(containerColor = Color(0xFF1E293B)),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(modifier = Modifier.padding(10.dp)) {
                        Text("DPDP ACT COMPLIANT EXPORT PREVIEW (JSON)", color = AccentAmber, fontSize = 9.sp, fontWeight = FontWeight.Bold)
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = exportedJsonPreview ?: "",
                            color = Color(0xFFE2E8F0),
                            fontSize = 9.sp,
                            maxLines = 8
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(10.dp))

            Button(
                onClick = onLogout,
                modifier = Modifier.fillMaxWidth().height(46.dp),
                shape = RoundedCornerShape(10.dp),
                colors = ButtonDefaults.buttonColors(containerColor = PrimaryNavy)
            ) {
                Text("Switch / Sign Out", fontWeight = FontWeight.Bold, color = Color.White)
            }
        }
    }

    if (showDeleteConfirm) {
        AlertDialog(
            onDismissRequest = { showDeleteConfirm = false },
            title = { Text("Erase All Data & Account?") },
            text = {
                Text("In compliance with DPDP Act 2023, your personal identity, phone, and unassigned submissions will be permanently wiped from the database.")
            },
            confirmButton = {
                Button(
                    onClick = {
                        coroutineScope.launch {
                            repository.deleteUserAccountAndErasePii(currentUser?.id ?: "usr-cit-001")
                            showDeleteConfirm = false
                            onLogout()
                        }
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = PriorityCriticalRed)
                ) {
                    Text("Permanently Erase")
                }
            },
            dismissButton = {
                TextButton(onClick = { showDeleteConfirm = false }) {
                    Text("Cancel")
                }
            }
        )
    }
}
