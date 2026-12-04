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
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AccountBalance
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.Assignment
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.Business
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.ContentCopy
import androidx.compose.material.icons.filled.Description
import androidx.compose.material.icons.filled.Download
import androidx.compose.material.icons.filled.Handshake
import androidx.compose.material.icons.filled.Lightbulb
import androidx.compose.material.icons.filled.LocalAtm
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.People
import androidx.compose.material.icons.filled.Policy
import androidx.compose.material.icons.filled.Savings
import androidx.compose.material.icons.filled.School
import androidx.compose.material.icons.filled.Science
import androidx.compose.material.icons.filled.Send
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.filled.TrendingUp
import androidx.compose.material.icons.filled.Verified
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Divider
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.ScrollableTabRow
import androidx.compose.material3.Surface
import androidx.compose.material3.Tab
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
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.entity.ChallengeEntity
import com.example.data.entity.ProjectEntity
import com.example.data.entity.UserEntity
import com.example.data.model.AppLanguage
import com.example.data.model.ChallengeCategory
import com.example.data.model.PriorityLevel
import com.example.data.model.ProjectStatus
import com.example.data.model.Role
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
fun IndustryAdminScreen(
    repository: AppRepository,
    currentUser: UserEntity?,
    onNavigateToProjectDetail: (String) -> Unit = {},
    onNavigateToChallengeDetail: (String) -> Unit = {},
    onBack: () -> Unit
) {
    val context = LocalContext.current
    val coroutineScope = rememberCoroutineScope()
    val allProjects by repository.allProjects.collectAsState(initial = emptyList())
    val allChallenges by repository.allChallenges.collectAsState(initial = emptyList())
    val currentLang by repository.currentLanguage.collectAsState()

    var selectedTab by remember { mutableStateOf(0) }
    // 0: CSR Grant Allocation & Sponsorship
    // 1: Issue Industry Problem Statement
    // 2: Patent & IP Licensing (TRL 6-8)
    // 3: ESG Telemetry & MCA Reports

    // Dialog states
    var projectToSponsor by remember { mutableStateOf<ProjectEntity?>(null) }
    var showNewProblemDialog by remember { mutableStateOf(false) }
    var selectedTechForLicensing by remember { mutableStateOf<TechPatentItem?>(null) }
    var showMOUViewer by remember { mutableStateOf<ProjectEntity?>(null) }

    // CSR Stats Calculation
    val totalCsrCommitted = allProjects.sumOf { it.budgetAllocated }
    val totalBeneficiaries = allProjects.sumOf { it.directBeneficiaries }
    val activeSponsorships = allProjects.count { it.status == ProjectStatus.IN_PROGRESS || it.status == ProjectStatus.ACTIVE_DEVELOPMENT }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
    ) {
        // Industry Admin Top Banner
        Surface(
            color = PrimaryNavy,
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(modifier = Modifier.padding(horizontal = 16.dp, vertical = 12.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        IconButton(onClick = onBack, modifier = Modifier.size(32.dp).testTag("industry_back_btn")) {
                            Icon(Icons.Default.ArrowBack, contentDescription = "Back", tint = Color.White)
                        }
                        Spacer(modifier = Modifier.width(8.dp))
                        Column {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Text(
                                    text = if (currentLang == AppLanguage.HINDI) "उद्योग एवं CSR पोर्टल" else "Industry & CSR Admin Portal",
                                    style = MaterialTheme.typography.titleMedium,
                                    fontWeight = FontWeight.Bold,
                                    color = Color.White
                                )
                                Spacer(modifier = Modifier.width(6.dp))
                                Surface(shape = RoundedCornerShape(4.dp), color = AccentAmber) {
                                    Text(
                                        text = "CORPORATE ADMIN",
                                        fontSize = 8.sp,
                                        fontWeight = FontWeight.ExtraBold,
                                        color = PrimaryNavy,
                                        modifier = Modifier.padding(horizontal = 4.dp, vertical = 1.dp)
                                    )
                                }
                            }
                            Text(
                                text = "${currentUser?.organizationName ?: "Tata Steel CSR Foundation"} • ${currentUser?.name ?: "Vikram Singhania"}",
                                style = MaterialTheme.typography.bodySmall,
                                color = Color.White.copy(alpha = 0.85f),
                                fontSize = 11.sp
                            )
                        }
                    }

                    // 1-Click Copy CSR-1 Summary
                    IconButton(
                        onClick = {
                            val summary = buildCsrSummaryText(allProjects, totalCsrCommitted, totalBeneficiaries)
                            val clipboard = context.getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
                            clipboard.setPrimaryClip(ClipData.newPlainText("CSR Impact Report", summary))
                            Toast.makeText(context, "CSR Impact Summary copied to clipboard!", Toast.LENGTH_SHORT).show()
                        }
                    ) {
                        Icon(Icons.Default.Download, contentDescription = "Export CSR Summary", tint = AccentAmber)
                    }
                }

                Spacer(modifier = Modifier.height(10.dp))

                // 4 Executive KPI Metric Cards
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    IndustryKpiCard(
                        label = "CSR Capital",
                        value = "₹${"%,.0f".format(totalCsrCommitted)}",
                        icon = Icons.Default.Savings,
                        color = AccentAmber,
                        modifier = Modifier.weight(1f)
                    )
                    IndustryKpiCard(
                        label = "Sponsored Labs",
                        value = "${allProjects.size} Projects",
                        icon = Icons.Default.School,
                        color = Color(0xFF64B5F6),
                        modifier = Modifier.weight(1f)
                    )
                    IndustryKpiCard(
                        label = "Beneficiaries",
                        value = "${"%,d".format(totalBeneficiaries)}+",
                        icon = Icons.Default.People,
                        color = PriorityLowGreen,
                        modifier = Modifier.weight(1f)
                    )
                }
            }
        }

        // Master Navigation Tabs
        ScrollableTabRow(
            selectedTabIndex = selectedTab,
            containerColor = MaterialTheme.colorScheme.surface,
            contentColor = PrimaryTeal,
            edgePadding = 12.dp
        ) {
            val tabs = listOf(
                "💼 CSR Grants & Sponsorship (${allProjects.size})",
                "📢 Issue Industry Challenge",
                "📜 Patent & IP Licensing (TRL 6-8)",
                "📊 ESG Telemetry & MCA CSR-1"
            )
            tabs.forEachIndexed { index, title ->
                Tab(
                    selected = selectedTab == index,
                    onClick = { selectedTab = index },
                    text = {
                        Text(
                            text = title,
                            fontSize = 12.sp,
                            fontWeight = if (selectedTab == index) FontWeight.Bold else FontWeight.Normal
                        )
                    }
                )
            }
        }

        // Tab Content
        when (selectedTab) {
            0 -> CsrGrantSponsorshipTab(
                projects = allProjects,
                onSponsorClicked = { projectToSponsor = it },
                onViewMouClicked = { showMOUViewer = it },
                onNavigateToProjectDetail = onNavigateToProjectDetail
            )
            1 -> IssueIndustryChallengeTab(
                challenges = allChallenges.filter { it.title.contains("Industry", ignoreCase = true) || it.citizenId == "usr-ind-001" },
                onOpenNewChallengeDialog = { showNewProblemDialog = true },
                onNavigateToChallengeDetail = onNavigateToChallengeDetail
            )
            2 -> PatentLicensingTab(
                onLicenseClicked = { selectedTechForLicensing = it }
            )
            3 -> EsgTelemetryAndComplianceTab(
                projects = allProjects,
                totalCsrCommitted = totalCsrCommitted,
                totalBeneficiaries = totalBeneficiaries
            )
        }
    }

    // --- DIALOGS ---

    // 1. Sponsor with CSR Grant Dialog
    projectToSponsor?.let { project ->
        SponsorCsrGrantDialog(
            project = project,
            corporateName = currentUser?.organizationName ?: "Tata Steel CSR Foundation",
            onDismiss = { projectToSponsor = null },
            onConfirmGrant = { amount, notes ->
                coroutineScope.launch {
                    repository.sponsorProjectWithCsrGrant(
                        projectId = project.id,
                        grantAmount = amount,
                        donorName = currentUser?.organizationName ?: "Tata Steel CSR & Sustainability Foundation",
                        notes = notes
                    )
                    Toast.makeText(context, "₹${"%,.0f".format(amount)} CSR Grant Disbursed to ${project.universityName}!", Toast.LENGTH_LONG).show()
                    projectToSponsor = null
                }
            }
        )
    }

    // 2. Issue Industry Challenge Dialog
    if (showNewProblemDialog) {
        IssueIndustryChallengeDialog(
            companyName = currentUser?.organizationName ?: "Tata Steel CSR & Sustainability Foundation",
            onDismiss = { showNewProblemDialog = false },
            onSubmit = { title, desc, category, district, bounty ->
                coroutineScope.launch {
                    val newId = repository.submitIndustryProblem(
                        title = title,
                        description = desc,
                        category = category,
                        district = district,
                        bountyAmount = bounty,
                        companyName = currentUser?.organizationName ?: "Tata Steel CSR & Sustainability Foundation"
                    )
                    Toast.makeText(context, "Industry Challenge Published with ID $newId!", Toast.LENGTH_LONG).show()
                    showNewProblemDialog = false
                }
            }
        )
    }

    // 3. Patent Licensing Inquiry Dialog
    selectedTechForLicensing?.let { tech ->
        PatentLicensingDialog(
            tech = tech,
            companyName = currentUser?.organizationName ?: "Tata Steel Foundation",
            onDismiss = { selectedTechForLicensing = null },
            onSubmitRequest = { proposal ->
                Toast.makeText(context, "Licensing Request submitted to ${tech.university} Tech Transfer Office!", Toast.LENGTH_LONG).show()
                selectedTechForLicensing = null
            }
        )
    }

    // 4. MOU Term Sheet Viewer
    showMOUViewer?.let { project ->
        MouTermSheetDialog(
            project = project,
            corporateName = currentUser?.organizationName ?: "Tata Steel CSR & Sustainability Foundation",
            onDismiss = { showMOUViewer = null }
        )
    }
}

// ---------------------- TAB 1: CSR GRANTS & SPONSORSHIP ----------------------

@Composable
private fun CsrGrantSponsorshipTab(
    projects: List<ProjectEntity>,
    onSponsorClicked: (ProjectEntity) -> Unit,
    onViewMouClicked: (ProjectEntity) -> Unit,
    onNavigateToProjectDetail: (String) -> Unit
) {
    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        item {
            Card(
                shape = RoundedCornerShape(12.dp),
                colors = CardDefaults.cardColors(containerColor = PrimaryTeal.copy(alpha = 0.08f))
            ) {
                Row(
                    modifier = Modifier.padding(14.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(Icons.Default.Savings, contentDescription = null, tint = PrimaryTeal, modifier = Modifier.size(32.dp))
                    Spacer(modifier = Modifier.width(12.dp))
                    Column {
                        Text("University R&D CSR Grant Allocator", fontWeight = FontWeight.Bold, fontSize = 14.sp, color = PrimaryNavy)
                        Text(
                            "Disburse CSR capital directly to faculty-mentored student innovation labs. All grants are milestone-governed with automated audit logs.",
                            fontSize = 11.sp,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }
        }

        item {
            Text(
                text = "Live University Projects Seeking Industry Sponsorship (${projects.size})",
                fontWeight = FontWeight.Bold,
                fontSize = 14.sp,
                color = MaterialTheme.colorScheme.onBackground
            )
        }

        items(projects) { project ->
            Card(
                shape = RoundedCornerShape(14.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(14.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Surface(shape = RoundedCornerShape(6.dp), color = PrimaryTeal.copy(alpha = 0.12f)) {
                            Text(
                                text = project.universityName,
                                color = PrimaryTeal,
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Bold,
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                            )
                        }
                        StatusBadge(project.status.displayName)
                    }

                    Spacer(modifier = Modifier.height(8.dp))
                    Text(text = project.title, fontWeight = FontWeight.Bold, fontSize = 15.sp)
                    Text(
                        text = project.summary,
                        fontSize = 12.sp,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        maxLines = 2
                    )

                    Spacer(modifier = Modifier.height(10.dp))

                    // Funding Progress & Mentors
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .background(MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.4f), RoundedCornerShape(8.dp))
                            .padding(10.dp),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Column {
                            Text("Total Budget Allocated", fontSize = 10.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                            Text("₹${"%,.0f".format(project.budgetAllocated)}", fontWeight = FontWeight.Bold, fontSize = 13.sp, color = PriorityLowGreen)
                        }
                        Column {
                            Text("Progress", fontSize = 10.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                            Text("${project.progressPercentage}% Completed", fontWeight = FontWeight.Bold, fontSize = 13.sp, color = PrimaryTeal)
                        }
                        Column {
                            Text("Funding Source", fontSize = 10.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                            Text(project.fundingSource.take(20), fontWeight = FontWeight.Bold, fontSize = 11.sp, color = PrimaryNavy)
                        }
                    }

                    Spacer(modifier = Modifier.height(12.dp))

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        OutlinedButton(
                            onClick = { onViewMouClicked(project) },
                            modifier = Modifier.weight(1f).height(40.dp),
                            shape = RoundedCornerShape(8.dp)
                        ) {
                            Icon(Icons.Default.Description, contentDescription = null, modifier = Modifier.size(16.dp))
                            Spacer(modifier = Modifier.width(4.dp))
                            Text("View MOU", fontSize = 11.sp, fontWeight = FontWeight.Bold)
                        }

                        Button(
                            onClick = { onSponsorClicked(project) },
                            modifier = Modifier.weight(1.3f).height(40.dp).testTag("sponsor_project_${project.id}"),
                            shape = RoundedCornerShape(8.dp),
                            colors = ButtonDefaults.buttonColors(containerColor = AccentSaffron)
                        ) {
                            Icon(Icons.Default.LocalAtm, contentDescription = null, tint = Color.White, modifier = Modifier.size(16.dp))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text("Sponsor Grant", fontSize = 12.sp, fontWeight = FontWeight.Bold, color = Color.White)
                        }
                    }
                }
            }
        }
    }
}

// ---------------------- TAB 2: ISSUE INDUSTRY CHALLENGE ----------------------

@Composable
private fun IssueIndustryChallengeTab(
    challenges: List<ChallengeEntity>,
    onOpenNewChallengeDialog: () -> Unit,
    onNavigateToChallengeDetail: (String) -> Unit
) {
    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        item {
            Card(
                shape = RoundedCornerShape(12.dp),
                colors = CardDefaults.cardColors(containerColor = Color(0xFF6A1B9A).copy(alpha = 0.08f))
            ) {
                Column(modifier = Modifier.padding(14.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Default.Business, contentDescription = null, tint = Color(0xFF6A1B9A), modifier = Modifier.size(28.dp))
                        Spacer(modifier = Modifier.width(10.dp))
                        Column {
                            Text("Industry Problem Statement Issuer", fontWeight = FontWeight.Bold, fontSize = 14.sp, color = Color(0xFF4A148C))
                            Text("Commission state-level R&D by sponsoring custom industrial challenges with innovation bounties.", fontSize = 11.sp)
                        }
                    }

                    Spacer(modifier = Modifier.height(12.dp))

                    Button(
                        onClick = onOpenNewChallengeDialog,
                        modifier = Modifier.fillMaxWidth().height(44.dp).testTag("issue_new_industry_problem_btn"),
                        shape = RoundedCornerShape(10.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF6A1B9A))
                    ) {
                        Icon(Icons.Default.Add, contentDescription = null, tint = Color.White)
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("Post New Industry R&D Challenge", fontWeight = FontWeight.Bold, color = Color.White, fontSize = 13.sp)
                    }
                }
            }
        }

        item {
            Text(
                text = "Active Industry-Issued Challenges (${challenges.size})",
                fontWeight = FontWeight.Bold,
                fontSize = 14.sp
            )
        }

        if (challenges.isEmpty()) {
            item {
                Card(
                    shape = RoundedCornerShape(12.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f)),
                    modifier = Modifier.fillMaxWidth().padding(vertical = 12.dp)
                ) {
                    Column(
                        modifier = Modifier.padding(24.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Icon(Icons.Default.Lightbulb, contentDescription = null, tint = AccentAmber, modifier = Modifier.size(36.dp))
                        Spacer(modifier = Modifier.height(8.dp))
                        Text("No Industry Challenges Posted Yet", fontWeight = FontWeight.Bold, fontSize = 14.sp)
                        Text(
                            "Tap the button above to post your first industrial problem statement for university solvers.",
                            fontSize = 12.sp,
                            textAlign = TextAlign.Center,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }
        }

        items(challenges) { challenge ->
            Card(
                shape = RoundedCornerShape(12.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable { onNavigateToChallengeDetail(challenge.id) }
            ) {
                Column(modifier = Modifier.padding(14.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Surface(shape = RoundedCornerShape(6.dp), color = AccentAmber.copy(alpha = 0.2f)) {
                            Text(
                                text = "INDUSTRY SPONSORED",
                                fontSize = 10.sp,
                                fontWeight = FontWeight.Bold,
                                color = PrimaryNavy,
                                modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                            )
                        }
                        PriorityBadge(challenge.calculatedPriority)
                    }

                    Spacer(modifier = Modifier.height(6.dp))
                    Text(text = challenge.title, fontWeight = FontWeight.Bold, fontSize = 14.sp)
                    Text(
                        text = challenge.description,
                        fontSize = 12.sp,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        maxLines = 3
                    )

                    Spacer(modifier = Modifier.height(8.dp))

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "📍 ${challenge.district}",
                            fontSize = 11.sp,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        Text(
                            text = "View Problem & Submissions →",
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Bold,
                            color = PrimaryTeal
                        )
                    }
                }
            }
        }
    }
}

// ---------------------- TAB 3: PATENT & IP LICENSING (TRL 6-8) ----------------------

data class TechPatentItem(
    val id: String,
    val title: String,
    val university: String,
    val trlLevel: Int,
    val patentStatus: String,
    val applicationNo: String,
    val commercialApplications: String,
    val estimatedLicensingCostInr: String,
    val description: String
)

@Composable
private fun PatentLicensingTab(
    onLicenseClicked: (TechPatentItem) -> Unit
) {
    val techCatalog = remember {
        listOf(
            TechPatentItem(
                id = "PAT-JH-2026-001",
                title = "Solar Ergonomic Lac Scraping Rotary Machine",
                university = "National Institute of Technology, Jamshedpur",
                trlLevel = 8,
                patentStatus = "Commercial Patent Filed",
                applicationNo = "JH/2026/0892-MET",
                commercialApplications = "Forestry produce processing, tribal SHG mechanization, rural shellac manufacturing",
                estimatedLicensingCostInr = "₹3,50,000 + 4% Royalty",
                description = "Compact, dual-drum rotary cutter boosting lac scraping from 1.5 kg/hr to 12 kg/hr while eliminating blade lacerations."
            ),
            TechPatentItem(
                id = "PAT-JH-2026-002",
                title = "Activated Alumina & Terracotta Fluoride Adsorbent Column",
                university = "Birla Institute of Technology, Mesra",
                trlLevel = 7,
                patentStatus = "Design & Chemical Patent Granted",
                applicationNo = "JH/2026/0411-ENV",
                commercialApplications = "Rural water utilities, industrial effluent treatment, community water kiosks",
                estimatedLicensingCostInr = "₹5,00,000 + 3% Royalty",
                description = "Gravity-fed filtration plant achieving <0.5 ppm fluoride levels with 500 L/hr throughput with IoT telemetry."
            ),
            TechPatentItem(
                id = "PAT-JH-2026-003",
                title = "Offline Mobile Crop Leaf Lesion AI Diagnostic Engine",
                university = "Birsa Agricultural University",
                trlLevel = 7,
                patentStatus = "Software Copyright & Trademark",
                applicationNo = "SW/2026/1029-AGR",
                commercialApplications = "Agritech mobile apps, crop insurance claim verification, pesticide recommendation engines",
                estimatedLicensingCostInr = "₹2,50,000 (Open Commercial License)",
                description = "Lightweight on-device computer vision model achieving 94.2% top-1 accuracy on 12 regional crop diseases without internet."
            ),
            TechPatentItem(
                id = "PAT-JH-2026-004",
                title = "Passive Limestone Mine Drainage Bio-Filtration Channel",
                university = "IIT (ISM) Dhanbad",
                trlLevel = 6,
                patentStatus = "Provisional Patent Filed",
                applicationNo = "JH/2026/0991-MIN",
                commercialApplications = "Coal & iron ore mine runoff treatment, slag neutralization, heavy metal reclamation",
                estimatedLicensingCostInr = "₹7,50,000 + 5% Royalty",
                description = "Constructed wetland and limestone channel neutralizing acid mine drainage to discharge standards safe for agricultural irrigation."
            )
        )
    }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        item {
            Card(
                shape = RoundedCornerShape(12.dp),
                colors = CardDefaults.cardColors(containerColor = PrimaryNavy.copy(alpha = 0.08f))
            ) {
                Row(
                    modifier = Modifier.padding(14.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(Icons.Default.Verified, contentDescription = null, tint = PrimaryNavy, modifier = Modifier.size(32.dp))
                    Spacer(modifier = Modifier.width(12.dp))
                    Column {
                        Text("University IP & Technology Transfer Marketplace", fontWeight = FontWeight.Bold, fontSize = 14.sp, color = PrimaryNavy)
                        Text(
                            "License lab-tested technologies developed by Jharkhand universities. Accelerate industrial adoption through standard Tech Transfer MOUs.",
                            fontSize = 11.sp,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }
        }

        items(techCatalog) { tech ->
            Card(
                shape = RoundedCornerShape(14.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(14.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Surface(
                            shape = RoundedCornerShape(6.dp),
                            color = PrimaryNavy
                        ) {
                            Text(
                                text = "TRL ${tech.trlLevel} / 9",
                                color = AccentAmber,
                                fontSize = 10.sp,
                                fontWeight = FontWeight.ExtraBold,
                                modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                            )
                        }
                        Text(
                            text = tech.patentStatus,
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold,
                            color = PriorityLowGreen
                        )
                    }

                    Spacer(modifier = Modifier.height(8.dp))
                    Text(text = tech.title, fontWeight = FontWeight.Bold, fontSize = 15.sp)
                    Text(text = tech.university, fontSize = 12.sp, color = PrimaryTeal, fontWeight = FontWeight.SemiBold)
                    Text(
                        text = tech.description,
                        fontSize = 12.sp,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.padding(vertical = 4.dp)
                    )

                    Spacer(modifier = Modifier.height(6.dp))

                    Surface(
                        shape = RoundedCornerShape(8.dp),
                        color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.4f),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(modifier = Modifier.padding(10.dp)) {
                            Text("Patent Ref: ${tech.applicationNo}", fontSize = 10.sp, fontWeight = FontWeight.Bold)
                            Text("Commercial Target: ${tech.commercialApplications}", fontSize = 11.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                            Text("Estimated Terms: ${tech.estimatedLicensingCostInr}", fontSize = 11.sp, fontWeight = FontWeight.Bold, color = PrimaryNavy)
                        }
                    }

                    Spacer(modifier = Modifier.height(10.dp))

                    Button(
                        onClick = { onLicenseClicked(tech) },
                        modifier = Modifier.fillMaxWidth().height(42.dp),
                        shape = RoundedCornerShape(8.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = PrimaryNavy)
                    ) {
                        Icon(Icons.Default.Handshake, contentDescription = null, tint = AccentAmber, modifier = Modifier.size(16.dp))
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("Request Commercial Licensing / Trial", fontWeight = FontWeight.Bold, fontSize = 12.sp, color = Color.White)
                    }
                }
            }
        }
    }
}

// ---------------------- TAB 4: ESG TELEMETRY & MCA CSR-1 ----------------------

@Composable
private fun EsgTelemetryAndComplianceTab(
    projects: List<ProjectEntity>,
    totalCsrCommitted: Double,
    totalBeneficiaries: Int
) {
    val context = LocalContext.current

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        item {
            Card(
                shape = RoundedCornerShape(12.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column {
                            Text("MCA Form CSR-1 Compliance Summary", fontWeight = FontWeight.Bold, fontSize = 15.sp, color = PrimaryNavy)
                            Text("Ministry of Corporate Affairs (Section 135, Companies Act 2013)", fontSize = 11.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        }
                        Surface(shape = RoundedCornerShape(4.dp), color = PriorityLowGreen.copy(alpha = 0.15f)) {
                            Text(
                                text = "100% AUDITED",
                                color = PriorityLowGreen,
                                fontSize = 9.sp,
                                fontWeight = FontWeight.Bold,
                                modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(14.dp))

                    EsgMetricRow("Total CSR Allocation Deployed", "₹${"%,.0f".format(totalCsrCommitted)}")
                    EsgMetricRow("Direct Rural Beneficiaries", "${"%,d".format(totalBeneficiaries)} citizens")
                    EsgMetricRow("SDG Alignment", "SDG 2, SDG 3, SDG 6, SDG 8, SDG 9, SDG 12")
                    EsgMetricRow("Districts Covered", "Gumla, Ranchi, Latehar, Khunti, Dhanbad, East Singhbhum")
                    EsgMetricRow("Partner Universities", "BIT Mesra, BAU Ranchi, NIT Jamshedpur, IIT ISM Dhanbad")
                    EsgMetricRow("Carbon Offset Metric (Est.)", "120 Metric Tonnes CO2 Eq / Year")
                    EsgMetricRow("Water Purified to WHO Std", "4.2 Million Liters")

                    Spacer(modifier = Modifier.height(14.dp))

                    Button(
                        onClick = {
                            val report = buildCsrSummaryText(projects, totalCsrCommitted, totalBeneficiaries)
                            val clipboard = context.getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
                            clipboard.setPrimaryClip(ClipData.newPlainText("CSR-1 Compliance Statement", report))
                            Toast.makeText(context, "Official MCA CSR-1 Statement copied to clipboard!", Toast.LENGTH_LONG).show()
                        },
                        modifier = Modifier.fillMaxWidth().height(44.dp),
                        shape = RoundedCornerShape(10.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = PrimaryTeal)
                    ) {
                        Icon(Icons.Default.ContentCopy, contentDescription = null, tint = Color.White, modifier = Modifier.size(16.dp))
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("Copy MCA CSR-1 Statement for Board Filing", fontWeight = FontWeight.Bold, color = Color.White, fontSize = 12.sp)
                    }
                }
            }
        }
    }
}

@Composable
private fun EsgMetricRow(label: String, value: String) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 4.dp),
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Text(label, fontSize = 12.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
        Text(value, fontSize = 12.sp, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.onBackground)
    }
    Divider(color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f), thickness = 0.5.dp)
}

// ---------------------- DIALOG IMPLEMENTATIONS ----------------------

@Composable
private fun SponsorCsrGrantDialog(
    project: ProjectEntity,
    corporateName: String,
    onDismiss: () -> Unit,
    onConfirmGrant: (Double, String) -> Unit
) {
    var amountText by remember { mutableStateOf("250000") }
    var notesText by remember { mutableStateOf("Tranche 1 for field testing in Torpa/Raidih cluster. Milestone 2 release contingent on 90% performance.") }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Column {
                Text("Disburse CSR Grant", fontWeight = FontWeight.Bold, fontSize = 16.sp)
                Text(project.title, fontSize = 12.sp, color = PrimaryTeal, maxLines = 1)
            }
        },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Text(
                    text = "Grant will be transferred under $corporateName CSR Foundation to ${project.universityName}.",
                    fontSize = 11.sp,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )

                // Quick preset pills
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    listOf("100000", "250000", "500000", "1000000").forEach { preset ->
                        Surface(
                            shape = RoundedCornerShape(12.dp),
                            color = if (amountText == preset) AccentAmber else MaterialTheme.colorScheme.surfaceVariant,
                            modifier = Modifier
                                .clickable { amountText = preset }
                                .padding(vertical = 2.dp)
                        ) {
                            Text(
                                text = "₹${preset.take(preset.length - 3)}k",
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Bold,
                                color = if (amountText == preset) PrimaryNavy else MaterialTheme.colorScheme.onSurface,
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                            )
                        }
                    }
                }

                OutlinedTextField(
                    value = amountText,
                    onValueChange = { amountText = it },
                    label = { Text("Grant Amount (INR ₹)") },
                    modifier = Modifier.fillMaxWidth(),
                    singleLine = true
                )

                OutlinedTextField(
                    value = notesText,
                    onValueChange = { notesText = it },
                    label = { Text("CSR Grant Conditions / Notes") },
                    modifier = Modifier.fillMaxWidth(),
                    minLines = 3
                )
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    val amt = amountText.toDoubleOrNull() ?: 250000.0
                    onConfirmGrant(amt, notesText)
                },
                colors = ButtonDefaults.buttonColors(containerColor = AccentSaffron)
            ) {
                Text("Confirm Disbursal", fontWeight = FontWeight.Bold, color = Color.White)
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Cancel")
            }
        }
    )
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun IssueIndustryChallengeDialog(
    companyName: String,
    onDismiss: () -> Unit,
    onSubmit: (String, String, ChallengeCategory, String, Double) -> Unit
) {
    var title by remember { mutableStateOf("") }
    var description by remember { mutableStateOf("") }
    var selectedCategory by remember { mutableStateOf(ChallengeCategory.ENVIRONMENT) }
    var district by remember { mutableStateOf("East Singhbhum") }
    var bountyAmount by remember { mutableStateOf("500000") }
    var showCategoryMenu by remember { mutableStateOf(false) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Text("Issue Industrial Challenge Statement", fontWeight = FontWeight.Bold, fontSize = 16.sp)
        },
        text = {
            Column(
                modifier = Modifier.verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Text(
                    "Issued by $companyName. University teams will be invited to submit technical proposals.",
                    fontSize = 11.sp,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )

                OutlinedTextField(
                    value = title,
                    onValueChange = { title = it },
                    label = { Text("Challenge Title (e.g. Slag Sludge Recycling)") },
                    modifier = Modifier.fillMaxWidth(),
                    singleLine = true
                )

                Box {
                    OutlinedButton(
                        onClick = { showCategoryMenu = true },
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text("Category: ${selectedCategory.displayName}")
                    }
                    DropdownMenu(
                        expanded = showCategoryMenu,
                        onDismissRequest = { showCategoryMenu = false }
                    ) {
                        ChallengeCategory.values().forEach { cat ->
                            DropdownMenuItem(
                                text = { Text(cat.displayName) },
                                onClick = {
                                    selectedCategory = cat
                                    showCategoryMenu = false
                                }
                            )
                        }
                    }
                }

                OutlinedTextField(
                    value = district,
                    onValueChange = { district = it },
                    label = { Text("District / Plant Location") },
                    modifier = Modifier.fillMaxWidth(),
                    singleLine = true
                )

                OutlinedTextField(
                    value = bountyAmount,
                    onValueChange = { bountyAmount = it },
                    label = { Text("Innovation Grant Bounty (INR ₹)") },
                    modifier = Modifier.fillMaxWidth(),
                    singleLine = true
                )

                OutlinedTextField(
                    value = description,
                    onValueChange = { description = it },
                    label = { Text("Technical Problem Statement & Constraints") },
                    modifier = Modifier.fillMaxWidth(),
                    minLines = 3
                )
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    if (title.isNotEmpty() && description.isNotEmpty()) {
                        val bounty = bountyAmount.toDoubleOrNull() ?: 500000.0
                        onSubmit(title, description, selectedCategory, district, bounty)
                    }
                },
                colors = ButtonDefaults.buttonColors(containerColor = PrimaryNavy)
            ) {
                Text("Publish to Universities", fontWeight = FontWeight.Bold, color = Color.White)
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Cancel")
            }
        }
    )
}

@Composable
private fun PatentLicensingDialog(
    tech: TechPatentItem,
    companyName: String,
    onDismiss: () -> Unit,
    onSubmitRequest: (String) -> Unit
) {
    var proposalText by remember {
        mutableStateOf("We at $companyName are interested in piloting 25 units in our Jamshedpur industrial cluster. Please share Tech Transfer Office (TTO) contact for bilateral MOU.")
    }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Column {
                Text("Commercial Licensing Request", fontWeight = FontWeight.Bold, fontSize = 16.sp)
                Text(tech.title, fontSize = 12.sp, color = PrimaryTeal, maxLines = 1)
            }
        },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text(
                    "University: ${tech.university}\nPatent Ref: ${tech.applicationNo}\nStandard Terms: ${tech.estimatedLicensingCostInr}",
                    fontSize = 11.sp,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )

                OutlinedTextField(
                    value = proposalText,
                    onValueChange = { proposalText = it },
                    label = { Text("Commercial Proposal / Intent") },
                    modifier = Modifier.fillMaxWidth(),
                    minLines = 4
                )
            }
        },
        confirmButton = {
            Button(
                onClick = { onSubmitRequest(proposalText) },
                colors = ButtonDefaults.buttonColors(containerColor = PrimaryNavy)
            ) {
                Text("Submit Formal Intent", fontWeight = FontWeight.Bold, color = Color.White)
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Cancel")
            }
        }
    )
}

@Composable
private fun MouTermSheetDialog(
    project: ProjectEntity,
    corporateName: String,
    onDismiss: () -> Unit
) {
    val termSheet = remember(project) {
        """
        MEMORANDUM OF UNDERSTANDING (CSR R&D SPONSORSHIP)
        --------------------------------------------------
        PARTY A: $corporateName
        PARTY B: ${project.universityName} (Faculty Lead: ${project.facultyMentorName})
        PROJECT: ${project.title} (ID: ${project.id})

        1. GRANT AMOUNT: ₹${"%,.0f".format(project.budgetAllocated)}
        2. MILESTONE TRANCHES:
           - Tranche 1 (30%): Baseline Survey & Lab Design
           - Tranche 2 (40%): Working Prototype Fabrication
           - Tranche 3 (30%): Gram Panchayat Pilot Demonstration
        3. IP & LICENSING: Joint IP ownership with Right of First Refusal for commercial manufacturing.
        4. CSR COMPLIANCE: 100% compliant with Schedule VII, Companies Act 2013.
        """.trimIndent()
    }

    val context = LocalContext.current

    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Text("CSR Sponsorship MOU Term Sheet", fontWeight = FontWeight.Bold, fontSize = 16.sp)
        },
        text = {
            Surface(
                shape = RoundedCornerShape(8.dp),
                color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f),
                modifier = Modifier.fillMaxWidth()
            ) {
                Text(
                    text = termSheet,
                    fontSize = 11.sp,
                    fontFamily = androidx.compose.ui.text.font.FontFamily.Monospace,
                    modifier = Modifier.padding(10.dp)
                )
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    val clipboard = context.getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
                    clipboard.setPrimaryClip(ClipData.newPlainText("MOU Term Sheet", termSheet))
                    Toast.makeText(context, "MOU Term Sheet copied to clipboard!", Toast.LENGTH_SHORT).show()
                    onDismiss()
                },
                colors = ButtonDefaults.buttonColors(containerColor = PrimaryTeal)
            ) {
                Text("Copy MOU", fontWeight = FontWeight.Bold, color = Color.White)
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Close")
            }
        }
    )
}

@Composable
private fun IndustryKpiCard(
    label: String,
    value: String,
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    color: Color,
    modifier: Modifier = Modifier
) {
    Surface(
        shape = RoundedCornerShape(10.dp),
        color = Color.White.copy(alpha = 0.12f),
        modifier = modifier
    ) {
        Column(modifier = Modifier.padding(10.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(icon, contentDescription = null, tint = color, modifier = Modifier.size(16.dp))
                Spacer(modifier = Modifier.width(4.dp))
                Text(label, fontSize = 10.sp, color = Color.White.copy(alpha = 0.85f))
            }
            Spacer(modifier = Modifier.height(4.dp))
            Text(value, fontSize = 13.sp, fontWeight = FontWeight.ExtraBold, color = Color.White)
        }
    }
}

private fun buildCsrSummaryText(projects: List<ProjectEntity>, totalCsr: Double, totalBen: Int): String {
    val date = SimpleDateFormat("dd-MMM-yyyy", Locale.ENGLISH).format(Date())
    return """
        STATE OF JHARKHAND - INDUSTRY & CSR IMPACT STATEMENT
        Date: $date
        Corporate Partner: Tata Steel CSR & Sustainability Foundation
        Total CSR Capital Committed: ₹${"%,.0f".format(totalCsr)}
        Active University Research Labs: ${projects.size}
        Direct Rural Beneficiaries Impacted: ${"%,d".format(totalBen)}
        
        Sponsored Projects Summary:
        ${projects.mapIndexed { idx, p -> "${idx + 1}. [${p.id}] ${p.title} (${p.universityName}) - Budget: ₹${"%,.0f".format(p.budgetAllocated)} | Progress: ${p.progressPercentage}%" }.joinToString("\n")}
        
        Verified in compliance with Section 135 of the Companies Act, 2013 and Rule 4 of the Companies (CSR Policy) Rules.
    """.trimIndent()
}
