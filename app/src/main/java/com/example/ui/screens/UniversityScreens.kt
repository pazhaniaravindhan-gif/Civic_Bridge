package com.example.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.border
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
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.Assignment
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Calculate
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.DateRange
import androidx.compose.material.icons.filled.Group
import androidx.compose.material.icons.filled.Groups
import androidx.compose.material.icons.filled.LocalAtm
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material.icons.filled.Pending
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.RadioButtonUnchecked
import androidx.compose.material.icons.filled.Savings
import androidx.compose.material.icons.filled.School
import androidx.compose.material.icons.filled.TrendingUp
import androidx.compose.material.icons.filled.Verified
import com.example.data.model.FacultyAiAnalysisResult
import com.example.data.model.FacultyVoteDecision
import com.example.data.model.FacultyVoteRecord
import com.example.data.model.VotingSiteStatus
import com.example.ui.components.FacultyAiAssistantSection
import com.example.ui.components.FacultyBudgetCalculatorDialog
import com.example.ui.components.FacultyAiAnalysisDialog
import com.example.ui.components.FacultyVoteDialog
import com.example.ui.components.FacultyVotingChallengeCard
import com.example.ui.components.VotingSiteControlBar
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Divider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Tab
import androidx.compose.material3.TabRow
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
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
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.entity.ChallengeEntity
import com.example.data.entity.MilestoneEntity
import com.example.data.entity.ProjectEntity
import com.example.data.entity.UserEntity
import com.example.data.model.ChallengeCategory
import com.example.data.model.MilestoneStatus
import com.example.data.model.ProjectStatus
import com.example.data.repository.AppRepository
import com.example.ui.components.PriorityBadge
import com.example.ui.components.StatusBadge
import com.example.ui.theme.AccentAmber
import com.example.ui.theme.AccentSaffron
import com.example.ui.theme.PrimaryNavy
import com.example.ui.theme.PrimaryTeal
import com.example.ui.theme.PriorityLowGreen
import com.example.ui.theme.SecondaryContainer
import kotlinx.coroutines.launch

@Composable
fun UniversityDashboardScreen(
    repository: AppRepository,
    currentUser: UserEntity?,
    onNavigateToChallengeDetail: (String) -> Unit,
    onNavigateToProjectDetail: (String) -> Unit,
    onNavigateToTeamFormation: (String, String) -> Unit,
    onBack: () -> Unit
) {
    val allChallenges by repository.allChallenges.collectAsState(initial = emptyList())
    val allProjects by repository.allProjects.collectAsState(initial = emptyList())
    val universities by repository.allUniversities.collectAsState(initial = emptyList())
    val votingSiteStatus by repository.votingSiteStatus.collectAsState()
    val facultyVotes by repository.facultyVotes.collectAsState()
    val facultyAiAnalysisMap by repository.facultyAiAnalysisMap.collectAsState()
    val isBatchAnalyzing by repository.isAnalyzingBatch.collectAsState()
    val coroutineScope = rememberCoroutineScope()

    var selectedTab by remember { mutableStateOf(0) } // 0: Faculty Voting & Problems, 1: Active Projects, 2: University Roster, 3: AI Assistant
    var selectedFilterMode by remember { mutableStateOf("ALL") } // ALL, HIGH_AI, OPEN_VOTING, VOTED
    var selectedCategoryFilter by remember { mutableStateOf<ChallengeCategory?>(null) }
    var assistantPreselectedChallengeId by remember { mutableStateOf<String?>(null) }
    
    var challengeForBudgetCalculation by remember { mutableStateOf<ChallengeEntity?>(null) }
    var challengeForAiAnalysis by remember { mutableStateOf<ChallengeEntity?>(null) }
    var isAiAnalyzingCurrent by remember { mutableStateOf(false) }
    var challengeForVote by remember { mutableStateOf<ChallengeEntity?>(null) }

    val filteredChallenges = allChallenges.filter { ch ->
        val matchesCategory = selectedCategoryFilter == null || ch.category == selectedCategoryFilter
        val hasVotes = (facultyVotes[ch.id]?.size ?: 0) > 0
        val aiScore = facultyAiAnalysisMap[ch.id]?.compositeReadinessScore ?: 0
        
        val matchesMode = when (selectedFilterMode) {
            "HIGH_AI" -> aiScore >= 80
            "OPEN_VOTING" -> !hasVotes
            "VOTED" -> hasVotes
            else -> true
        }
        matchesCategory && matchesMode
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
    ) {
        // App Bar
        Surface(color = PrimaryNavy, modifier = Modifier.fillMaxWidth()) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 14.dp, vertical = 12.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                IconButton(onClick = onBack, modifier = Modifier.size(32.dp).testTag("uni_back_button")) {
                    Icon(Icons.Default.ArrowBack, contentDescription = "Back", tint = Color.White)
                }
                Spacer(modifier = Modifier.width(8.dp))
                Column {
                    Text(
                        text = "University Innovation & Faculty Portal",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        color = Color.White
                    )
                    Text(
                        text = "Problems View • R&D Spending Calculator • Project Matching",
                        style = MaterialTheme.typography.bodySmall,
                        color = AccentAmber
                    )
                }
            }
        }

        // Tabs
        TabRow(
            selectedTabIndex = selectedTab,
            containerColor = MaterialTheme.colorScheme.surface,
            contentColor = PrimaryTeal
        ) {
            Tab(
                selected = selectedTab == 0,
                onClick = { selectedTab = 0 },
                text = { Text("Problems & Spending (${allChallenges.size})", fontSize = 11.sp, fontWeight = FontWeight.Bold) }
            )
            Tab(
                selected = selectedTab == 1,
                onClick = { selectedTab = 1 },
                text = { Text("Active Projects (${allProjects.size})", fontSize = 11.sp, fontWeight = FontWeight.Bold) }
            )
            Tab(
                selected = selectedTab == 2,
                onClick = { selectedTab = 2 },
                text = { Text("HEI Roster (${universities.size})", fontSize = 11.sp, fontWeight = FontWeight.Bold) }
            )
            Tab(
                selected = selectedTab == 3,
                onClick = { selectedTab = 3 },
                text = { Text("✨ AI Assistant", fontSize = 11.sp, fontWeight = FontWeight.Bold) }
            )
        }

        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 16.dp, vertical = 12.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            if (selectedTab == 0) {
                // 1. Voting Site Top Control Bar
                item {
                    VotingSiteControlBar(
                        siteStatus = votingSiteStatus,
                        onStatusChange = { newStatus ->
                            repository.setVotingSiteStatus(newStatus)
                        },
                        totalChallenges = allChallenges.size,
                        totalVoted = allChallenges.count { (facultyVotes[it.id]?.size ?: 0) > 0 },
                        onRunBatchAi = {
                            coroutineScope.launch {
                                repository.runBatchFacultyAiAnalysis(allChallenges)
                            }
                        },
                        isBatchAnalyzing = isBatchAnalyzing
                    )
                }

                // 2. Filter Modes: All, High AI Feasibility, Open Voting, Voted
                item {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Surface(
                            shape = RoundedCornerShape(8.dp),
                            color = if (selectedFilterMode == "ALL") PrimaryTeal else Color(0xFFF1F5F9),
                            modifier = Modifier
                                .clip(RoundedCornerShape(8.dp))
                                .clickable { selectedFilterMode = "ALL" }
                        ) {
                            Text(
                                text = "All (${allChallenges.size})",
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Bold,
                                color = if (selectedFilterMode == "ALL") Color.White else Color.DarkGray,
                                modifier = Modifier.padding(horizontal = 9.dp, vertical = 6.dp)
                            )
                        }

                        Surface(
                            shape = RoundedCornerShape(8.dp),
                            color = if (selectedFilterMode == "HIGH_AI") PriorityLowGreen else Color(0xFFF1F5F9),
                            modifier = Modifier
                                .clip(RoundedCornerShape(8.dp))
                                .clickable { selectedFilterMode = "HIGH_AI" }
                        ) {
                            Text(
                                text = "⭐ High AI (≥80%)",
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Bold,
                                color = if (selectedFilterMode == "HIGH_AI") Color.White else Color.DarkGray,
                                modifier = Modifier.padding(horizontal = 9.dp, vertical = 6.dp)
                            )
                        }

                        Surface(
                            shape = RoundedCornerShape(8.dp),
                            color = if (selectedFilterMode == "OPEN_VOTING") AccentAmber else Color(0xFFF1F5F9),
                            modifier = Modifier
                                .clip(RoundedCornerShape(8.dp))
                                .clickable { selectedFilterMode = "OPEN_VOTING" }
                        ) {
                            Text(
                                text = "🗳️ Open for Vote",
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Bold,
                                color = if (selectedFilterMode == "OPEN_VOTING") Color.White else Color.DarkGray,
                                modifier = Modifier.padding(horizontal = 9.dp, vertical = 6.dp)
                            )
                        }

                        Surface(
                            shape = RoundedCornerShape(8.dp),
                            color = if (selectedFilterMode == "VOTED") PrimaryNavy else Color(0xFFF1F5F9),
                            modifier = Modifier
                                .clip(RoundedCornerShape(8.dp))
                                .clickable { selectedFilterMode = "VOTED" }
                        ) {
                            Text(
                                text = "✅ Voted",
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Bold,
                                color = if (selectedFilterMode == "VOTED") Color.White else Color.DarkGray,
                                modifier = Modifier.padding(horizontal = 9.dp, vertical = 6.dp)
                            )
                        }
                    }
                }

                // 3. Category Filter Chips
                item {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Surface(
                            shape = RoundedCornerShape(8.dp),
                            color = if (selectedCategoryFilter == null) PrimaryNavy.copy(alpha = 0.1f) else Color.Transparent,
                            border = androidx.compose.foundation.BorderStroke(1.dp, if (selectedCategoryFilter == null) PrimaryNavy else Color(0xFFE2E8F0)),
                            modifier = Modifier
                                .clip(RoundedCornerShape(8.dp))
                                .clickable { selectedCategoryFilter = null }
                        ) {
                            Text(
                                text = "All Categories",
                                fontSize = 10.sp,
                                fontWeight = FontWeight.Bold,
                                color = PrimaryNavy,
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                            )
                        }
                        ChallengeCategory.values().take(4).forEach { cat ->
                            Surface(
                                shape = RoundedCornerShape(8.dp),
                                color = if (selectedCategoryFilter == cat) PrimaryTeal.copy(alpha = 0.15f) else Color.Transparent,
                                border = androidx.compose.foundation.BorderStroke(1.dp, if (selectedCategoryFilter == cat) PrimaryTeal else Color(0xFFE2E8F0)),
                                modifier = Modifier
                                    .clip(RoundedCornerShape(8.dp))
                                    .clickable { selectedCategoryFilter = cat }
                            ) {
                                Text(
                                    text = cat.displayName.take(14),
                                    fontSize = 10.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = if (selectedCategoryFilter == cat) PrimaryTeal else Color.DarkGray,
                                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                                )
                            }
                        }
                    }
                }

                // Challenge Cards for Faculty Evaluation & Voting
                items(filteredChallenges) { ch ->
                    val votes = facultyVotes[ch.id] ?: emptyList()
                    val aiAnalysis = facultyAiAnalysisMap[ch.id]

                    FacultyVotingChallengeCard(
                        challenge = ch,
                        votes = votes,
                        aiAnalysis = aiAnalysis,
                        onRunAiAnalysis = {
                            challengeForAiAnalysis = ch
                            isAiAnalyzingCurrent = true
                            coroutineScope.launch {
                                repository.runFacultyAiAnalysis(ch)
                                isAiAnalyzingCurrent = false
                            }
                        },
                        onOpenVoteDialog = {
                            challengeForVote = ch
                        },
                        onCalculateBudget = {
                            challengeForBudgetCalculation = ch
                        },
                        onFormTeam = {
                            onNavigateToTeamFormation(ch.id, "uni-bau-002")
                        },
                        onNavigateDetail = {
                            onNavigateToChallengeDetail(ch.id)
                        },
                        onOpenAiAssistant = {
                            assistantPreselectedChallengeId = ch.id
                            selectedTab = 3
                        }
                    )
                }
            } else if (selectedTab == 1) {
                items(allProjects) { prj ->
                    Card(
                        shape = RoundedCornerShape(12.dp),
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable { onNavigateToProjectDetail(prj.id) }
                    ) {
                        Column(modifier = Modifier.padding(14.dp)) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Surface(
                                    shape = RoundedCornerShape(6.dp),
                                    color = PrimaryTeal.copy(alpha = 0.1f)
                                ) {
                                    Text(
                                        text = prj.universityName,
                                        fontSize = 11.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = PrimaryTeal,
                                        modifier = Modifier.padding(horizontal = 6.dp, vertical = 3.dp)
                                    )
                                }
                                Surface(
                                    shape = RoundedCornerShape(6.dp),
                                    color = if (prj.status == ProjectStatus.COMPLETED) Color(0xFFE8F5E9) else Color(0xFFFFF3E0)
                                ) {
                                    Text(
                                        text = prj.status.displayName,
                                        fontSize = 11.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = if (prj.status == ProjectStatus.COMPLETED) PriorityLowGreen else AccentSaffron,
                                        modifier = Modifier.padding(horizontal = 6.dp, vertical = 3.dp)
                                    )
                                }
                            }
                            Spacer(modifier = Modifier.height(8.dp))
                            Text(prj.title, fontWeight = FontWeight.Bold, fontSize = 15.sp)
                            Spacer(modifier = Modifier.height(4.dp))
                            Text("Addressing: ${prj.challengeTitle}", fontSize = 12.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                            Spacer(modifier = Modifier.height(8.dp))

                            // Spending & Budget Status Bar
                            Surface(
                                shape = RoundedCornerShape(8.dp),
                                color = Color(0xFFF8FAFC),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Column(modifier = Modifier.padding(8.dp)) {
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.SpaceBetween
                                    ) {
                                        Text("Allocated: ₹${"%,.0f".format(prj.budgetAllocated)}", fontSize = 10.sp, fontWeight = FontWeight.Bold, color = PrimaryNavy)
                                        Text("Spent: ₹${"%,.0f".format(prj.budgetSpent)}", fontSize = 10.sp, color = AccentSaffron, fontWeight = FontWeight.Bold)
                                        Text("Bal: ₹${"%,.0f".format(prj.budgetAllocated - prj.budgetSpent)}", fontSize = 10.sp, color = PriorityLowGreen, fontWeight = FontWeight.Bold)
                                    }
                                }
                            }

                            Spacer(modifier = Modifier.height(8.dp))

                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Text("Progress", fontSize = 11.sp, color = Color.Gray)
                                Text("${prj.progressPercentage}%", fontSize = 11.sp, fontWeight = FontWeight.Bold, color = PrimaryTeal)
                            }
                            Spacer(modifier = Modifier.height(4.dp))
                            LinearProgressIndicator(
                                progress = { prj.progressPercentage / 100f },
                                modifier = Modifier.fillMaxWidth().height(6.dp).clip(RoundedCornerShape(3.dp)),
                                color = PrimaryTeal,
                                trackColor = Color(0xFFE2E8F0)
                            )
                            Spacer(modifier = Modifier.height(8.dp))
                            Text(
                                text = "Mentor: ${prj.facultyMentorName} • Team: ${prj.teamMembersCount} Students",
                                fontSize = 11.sp,
                                color = Color.DarkGray
                            )
                        }
                    }
                }
            } else if (selectedTab == 2) {
                items(universities) { uni ->
                    Card(
                        shape = RoundedCornerShape(12.dp),
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(modifier = Modifier.padding(14.dp)) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Surface(
                                    shape = CircleShape,
                                    color = PrimaryTeal,
                                    modifier = Modifier.size(36.dp)
                                ) {
                                    Box(contentAlignment = Alignment.Center) {
                                        Icon(Icons.Default.School, contentDescription = null, tint = Color.White, modifier = Modifier.size(20.dp))
                                    }
                                }
                                Spacer(modifier = Modifier.width(10.dp))
                                Column {
                                    Text(uni.name, fontWeight = FontWeight.Bold, fontSize = 14.sp)
                                    Text("${uni.district} • Code: ${uni.code}", fontSize = 11.sp, color = Color.Gray)
                                }
                            }
                            Spacer(modifier = Modifier.height(8.dp))
                            Text("Key Departments: ${uni.departments}", fontSize = 11.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                            Spacer(modifier = Modifier.height(4.dp))
                            Text("Key Expertise: ${uni.keyExpertise}", fontSize = 11.sp, color = PrimaryTeal, fontWeight = FontWeight.Medium)
                            Spacer(modifier = Modifier.height(8.dp))
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Text("Active Projects: ${uni.activeProjectsCount}", fontSize = 11.sp, fontWeight = FontWeight.Bold)
                                Text("Completed Solutions: ${uni.completedSolutionsCount}", fontSize = 11.sp, fontWeight = FontWeight.Bold, color = PriorityLowGreen)
                            }
                        }
                    }
                }
            } else if (selectedTab == 3) {
                item {
                    FacultyAiAssistantSection(
                        challenges = allChallenges,
                        currentUser = currentUser,
                        initialSelectedChallengeId = assistantPreselectedChallengeId,
                        onNavigateToTeamFormation = onNavigateToTeamFormation
                    )
                }
            }

            item {
                Spacer(modifier = Modifier.height(20.dp))
            }
        }

        // Faculty Spending Calculator Dialog
        if (challengeForBudgetCalculation != null) {
            FacultyBudgetCalculatorDialog(
                challenge = challengeForBudgetCalculation!!,
                currentFacultyName = currentUser?.name ?: "Dr. Alok Verma (BIT Mesra / BAU)",
                onDismiss = { challengeForBudgetCalculation = null },
                onSaveBudget = { spendingAmount, breakdownSummary, facultyName ->
                    val chId = challengeForBudgetCalculation!!.id
                    coroutineScope.launch {
                        repository.setFacultyBudgetForChallenge(
                            challengeId = chId,
                            spendingAmount = spendingAmount,
                            breakdownText = breakdownSummary,
                            facultyName = facultyName
                        )
                        challengeForBudgetCalculation = null
                    }
                }
            )
        }

        // Faculty AI Feasibility Analyzer Dialog
        if (challengeForAiAnalysis != null) {
            val ch = challengeForAiAnalysis!!
            val analysis = facultyAiAnalysisMap[ch.id]
            FacultyAiAnalysisDialog(
                challenge = ch,
                analysisResult = analysis,
                isLoading = isAiAnalyzingCurrent,
                onDismiss = { challengeForAiAnalysis = null },
                onApplyBudgetToCalculator = { recommendedBudget ->
                    challengeForBudgetCalculation = ch
                },
                onOpenVoteDialog = {
                    challengeForVote = ch
                }
            )
        }

        // Faculty Vote Casting Dialog
        if (challengeForVote != null) {
            val ch = challengeForVote!!
            FacultyVoteDialog(
                challenge = ch,
                currentUser = currentUser,
                onDismiss = { challengeForVote = null },
                onSubmitVote = { rating, decision, comment ->
                    val facultyName = currentUser?.name ?: "Dr. Alok Verma"
                    val uniName = currentUser?.organizationName ?: "BIT Mesra"
                    val dept = currentUser?.designation ?: "Department of Applied Science"
                    coroutineScope.launch {
                        repository.submitFacultyVote(
                            challengeId = ch.id,
                            facultyName = facultyName,
                            universityName = uniName,
                            department = dept,
                            rating = rating,
                            decision = decision,
                            comment = comment
                        )
                        challengeForVote = null
                    }
                }
            )
        }
    }
}

@Composable
fun TeamFormationScreen(
    challengeId: String,
    universityId: String,
    repository: AppRepository,
    onProjectCreated: (String) -> Unit,
    onBack: () -> Unit
) {
    val challengeFlow = remember(challengeId) { repository.getChallengeById(challengeId) }
    val challenge by challengeFlow.collectAsState(initial = null)
    val coroutineScope = rememberCoroutineScope()
    val scrollState = rememberScrollState()

    var projectTitle by remember { mutableStateOf("") }
    var facultyMentor by remember { mutableStateOf("Dr. Alok Verma (BIT Mesra / BAU)") }
    var studentLead by remember { mutableStateOf("Anjali Kumari (B.Tech 4th Year)") }
    var teamMembers by remember {
        mutableStateOf("Anjali Kumari (Agri/CS Lead), Rahul Soren (IoT & Hardware), Priya Bhagat (Biotech), Amit Mundu (Agronomy)")
    }
    var isSubmitting by remember { mutableStateOf(false) }

    LaunchedEffect(challenge) {
        val ch = challenge
        if (ch != null && projectTitle.isEmpty()) {
            projectTitle = "Decentralized Solution for ${ch.title}"
        }
    }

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
                IconButton(onClick = onBack, modifier = Modifier.size(32.dp).testTag("team_back_button")) {
                    Icon(Icons.Default.ArrowBack, contentDescription = "Back", tint = Color.White)
                }
                Spacer(modifier = Modifier.width(8.dp))
                Column {
                    Text("Form Multidisciplinary Innovation Team", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold, color = Color.White)
                    Text("Challenge: ${challenge?.id ?: challengeId}", style = MaterialTheme.typography.bodySmall, color = AccentAmber)
                }
            }
        }

        Column(
            modifier = Modifier
                .weight(1f)
                .verticalScroll(scrollState)
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            // Selected Challenge Summary
            Card(
                shape = RoundedCornerShape(12.dp),
                colors = CardDefaults.cardColors(containerColor = SecondaryContainer.copy(alpha = 0.5f)),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(12.dp)) {
                    Text("TARGET CHALLENGE", fontSize = 10.sp, fontWeight = FontWeight.Bold, color = PrimaryTeal)
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(challenge?.title ?: "Grassroots Challenge", fontWeight = FontWeight.Bold, fontSize = 14.sp)
                    Text("District: ${challenge?.district} • Category: ${challenge?.category?.displayName}", fontSize = 11.sp, color = Color.DarkGray)
                }
            }

            OutlinedTextField(
                value = projectTitle,
                onValueChange = { projectTitle = it },
                label = { Text("Innovation Project Title") },
                modifier = Modifier.fillMaxWidth().testTag("team_proj_title_input"),
                shape = RoundedCornerShape(12.dp)
            )

            OutlinedTextField(
                value = facultyMentor,
                onValueChange = { facultyMentor = it },
                label = { Text("Assigned Faculty Mentor") },
                leadingIcon = { Icon(Icons.Default.School, contentDescription = null, tint = PrimaryTeal) },
                modifier = Modifier.fillMaxWidth().testTag("team_mentor_input"),
                shape = RoundedCornerShape(12.dp)
            )

            OutlinedTextField(
                value = studentLead,
                onValueChange = { studentLead = it },
                label = { Text("Lead Student Innovator") },
                leadingIcon = { Icon(Icons.Default.Person, contentDescription = null, tint = PrimaryTeal) },
                modifier = Modifier.fillMaxWidth().testTag("team_lead_input"),
                shape = RoundedCornerShape(12.dp)
            )

            OutlinedTextField(
                value = teamMembers,
                onValueChange = { teamMembers = it },
                label = { Text("Multidisciplinary Student Roster (Comma-separated)") },
                leadingIcon = { Icon(Icons.Default.Group, contentDescription = null, tint = PrimaryTeal) },
                modifier = Modifier.fillMaxWidth().height(120.dp).testTag("team_members_input"),
                shape = RoundedCornerShape(12.dp),
                maxLines = 4
            )

            Card(
                shape = RoundedCornerShape(10.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(12.dp)) {
                    Text("AUTOMATIC 5-STAGE MILESTONE ROADMAP", fontSize = 10.sp, fontWeight = FontWeight.Bold, color = PrimaryTeal)
                    Spacer(modifier = Modifier.height(6.dp))
                    Text("1. Field Survey & Root Cause Analysis (Day 10)", fontSize = 11.sp)
                    Text("2. Prototype Design & Bench Testing (Day 25)", fontSize = 11.sp)
                    Text("3. Community Pilot Demonstration (Day 45)", fontSize = 11.sp)
                    Text("4. Efficacy Verification & Report (Day 65)", fontSize = 11.sp)
                    Text("5. Statewide Scaling & Tech Transfer (Day 90)", fontSize = 11.sp)
                }
            }

            Spacer(modifier = Modifier.height(10.dp))

            Button(
                onClick = {
                    coroutineScope.launch {
                        isSubmitting = true
                        val project = repository.acceptChallengeAndCreateProject(
                            challengeId = challengeId,
                            universityId = universityId,
                            projectTitle = projectTitle.ifEmpty { "Innovation Project for $challengeId" },
                            facultyMentor = facultyMentor,
                            studentLead = studentLead,
                            teamMembers = teamMembers
                        )
                        isSubmitting = false
                        onProjectCreated(project.id)
                    }
                },
                modifier = Modifier.fillMaxWidth().height(50.dp).testTag("create_project_button"),
                shape = RoundedCornerShape(12.dp),
                colors = ButtonDefaults.buttonColors(containerColor = AccentSaffron)
            ) {
                if (isSubmitting) {
                    CircularProgressIndicator(color = Color.White, modifier = Modifier.size(20.dp))
                } else {
                    Icon(Icons.Default.CheckCircle, contentDescription = null, tint = Color.White)
                    Spacer(modifier = Modifier.width(8.dp))
                    Text("Initialize Project & Start Milestones", fontWeight = FontWeight.Bold, color = Color.White)
                }
            }
        }
    }
}

@Composable
fun ProjectDetailScreen(
    projectId: String,
    repository: AppRepository,
    currentUser: UserEntity?,
    onBack: () -> Unit
) {
    val projectFlow = remember(projectId) { repository.getProjectById(projectId) }
    val project by projectFlow.collectAsState(initial = null)
    val milestones by repository.getMilestonesForProject(projectId).collectAsState(initial = emptyList())

    val coroutineScope = rememberCoroutineScope()
    var selectedMilestoneForUpdate by remember { mutableStateOf<MilestoneEntity?>(null) }
    var updateNotes by remember { mutableStateOf("") }

    if (project == null) {
        Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
            Text("Loading Project Details...")
        }
        return
    }

    val prj = project!!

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
                IconButton(onClick = onBack, modifier = Modifier.size(32.dp).testTag("project_back_button")) {
                    Icon(Icons.Default.ArrowBack, contentDescription = "Back", tint = Color.White)
                }
                Spacer(modifier = Modifier.width(8.dp))
                Column {
                    Text(prj.id, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold, color = Color.White)
                    Text(prj.universityName, style = MaterialTheme.typography.bodySmall, color = AccentAmber)
                }
            }
        }

        LazyColumn(
            modifier = Modifier
                .weight(1f)
                .padding(horizontal = 16.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            item {
                Spacer(modifier = Modifier.height(6.dp))
                // Project Overview Card
                Card(
                    shape = RoundedCornerShape(14.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Surface(
                                shape = RoundedCornerShape(6.dp),
                                color = PrimaryTeal.copy(alpha = 0.1f)
                            ) {
                                Text(
                                    text = prj.challengeCategory.displayName,
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = PrimaryTeal,
                                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                                )
                            }
                            Surface(
                                shape = RoundedCornerShape(6.dp),
                                color = if (prj.status == ProjectStatus.COMPLETED) Color(0xFFE8F5E9) else Color(0xFFFFF3E0)
                            ) {
                                Text(
                                    text = prj.status.displayName,
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = if (prj.status == ProjectStatus.COMPLETED) PriorityLowGreen else AccentSaffron,
                                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                                )
                            }
                        }

                        Spacer(modifier = Modifier.height(10.dp))
                        Text(prj.title, style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
                        Spacer(modifier = Modifier.height(6.dp))
                        Text(prj.summary, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)

                        Spacer(modifier = Modifier.height(12.dp))
                        Divider(color = Color(0xFFE2E8F0))
                        Spacer(modifier = Modifier.height(12.dp))

                        // Progress bar
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text("Overall Project Completion", fontSize = 12.sp, fontWeight = FontWeight.Bold)
                            Text("${prj.progressPercentage}%", fontSize = 12.sp, fontWeight = FontWeight.Bold, color = PrimaryTeal)
                        }
                        Spacer(modifier = Modifier.height(6.dp))
                        LinearProgressIndicator(
                            progress = { prj.progressPercentage / 100f },
                            modifier = Modifier.fillMaxWidth().height(8.dp).clip(RoundedCornerShape(4.dp)),
                            color = PrimaryTeal,
                            trackColor = Color(0xFFE2E8F0)
                        )

                        Spacer(modifier = Modifier.height(14.dp))
                        Text("Faculty Mentor: ${prj.facultyMentorName}", fontSize = 12.sp, fontWeight = FontWeight.SemiBold)
                        Text("Lead Student: ${prj.studentLeadName}", fontSize = 12.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        Text("Team: ${prj.teamMembers}", fontSize = 11.sp, color = Color.Gray)
                        Spacer(modifier = Modifier.height(8.dp))
                        Text("Direct Beneficiaries Target: ${prj.directBeneficiaries} citizens", fontSize = 12.sp, fontWeight = FontWeight.Bold, color = PrimaryTeal)
                    }
                }
            }

            // Milestone Progression List
            item {
                Text(
                    text = "Project Milestones & Deliverables",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold
                )
            }

            items(milestones) { m ->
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
                                Surface(
                                    shape = CircleShape,
                                    color = if (m.status == MilestoneStatus.COMPLETED || m.status == MilestoneStatus.APPROVED) PriorityLowGreen else if (m.status == MilestoneStatus.IN_PROGRESS) AccentSaffron else Color.LightGray,
                                    modifier = Modifier.size(24.dp)
                                ) {
                                    Box(contentAlignment = Alignment.Center) {
                                        if (m.status == MilestoneStatus.COMPLETED || m.status == MilestoneStatus.APPROVED) {
                                            Icon(Icons.Default.CheckCircle, contentDescription = null, tint = Color.White, modifier = Modifier.size(16.dp))
                                        } else {
                                            Text("${m.orderIndex}", color = Color.White, fontSize = 11.sp, fontWeight = FontWeight.Bold)
                                        }
                                    }
                                }
                                Spacer(modifier = Modifier.width(8.dp))
                                Text("Milestone ${m.orderIndex}: ${m.title}", fontWeight = FontWeight.Bold, fontSize = 13.sp)
                            }

                            Surface(
                                shape = RoundedCornerShape(4.dp),
                                color = if (m.status == MilestoneStatus.COMPLETED || m.status == MilestoneStatus.APPROVED) Color(0xFFE8F5E9) else Color(0xFFFFF3E0)
                            ) {
                                Text(
                                    text = m.status.displayName,
                                    fontSize = 10.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = if (m.status == MilestoneStatus.COMPLETED || m.status == MilestoneStatus.APPROVED) PriorityLowGreen else AccentSaffron,
                                    modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                                )
                            }
                        }

                        Spacer(modifier = Modifier.height(6.dp))
                        Text(m.description, fontSize = 12.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)

                        if (m.verificationNotes.isNotEmpty()) {
                            Spacer(modifier = Modifier.height(6.dp))
                            Surface(
                                shape = RoundedCornerShape(6.dp),
                                color = Color(0xFFF1F5F9),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Text(
                                    text = "Notes: ${m.verificationNotes}",
                                    fontSize = 10.sp,
                                    color = PrimaryTeal,
                                    modifier = Modifier.padding(6.dp)
                                )
                            }
                        }

                        Spacer(modifier = Modifier.height(8.dp))

                        // Action button to progress milestone
                        if (m.status != MilestoneStatus.COMPLETED && m.status != MilestoneStatus.APPROVED) {
                            OutlinedButton(
                                onClick = {
                                    selectedMilestoneForUpdate = m
                                    updateNotes = ""
                                },
                                modifier = Modifier.fillMaxWidth().height(36.dp).testTag("update_milestone_${m.id}"),
                                shape = RoundedCornerShape(8.dp)
                            ) {
                                Text("Update Status / Submit Deliverable", fontSize = 11.sp, fontWeight = FontWeight.Bold)
                            }
                        }
                    }
                }
            }

            item {
                Spacer(modifier = Modifier.height(20.dp))
            }
        }
    }

    // Milestone Update Dialog
    if (selectedMilestoneForUpdate != null) {
        val target = selectedMilestoneForUpdate!!
        AlertDialog(
            onDismissRequest = { selectedMilestoneForUpdate = null },
            title = { Text("Update Milestone ${target.orderIndex}") },
            text = {
                Column {
                    Text(target.title, fontWeight = FontWeight.Bold, fontSize = 13.sp)
                    Spacer(modifier = Modifier.height(10.dp))
                    OutlinedTextField(
                        value = updateNotes,
                        onValueChange = { updateNotes = it },
                        label = { Text("Verification notes or deliverable link") },
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(8.dp)
                    )
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        coroutineScope.launch {
                            val nextStatus = if (target.status == MilestoneStatus.NOT_STARTED) MilestoneStatus.IN_PROGRESS else MilestoneStatus.COMPLETED
                            repository.updateMilestoneStatus(target.id, nextStatus, updateNotes)
                            selectedMilestoneForUpdate = null
                        }
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = PrimaryTeal)
                ) {
                    Text("Mark Completed")
                }
            },
            dismissButton = {
                TextButton(onClick = { selectedMilestoneForUpdate = null }) {
                    Text("Cancel")
                }
            }
        )
    }
}
