package com.example.ui.screens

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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.ArrowForward
import androidx.compose.material.icons.filled.Assignment
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.AutoGraph
import androidx.compose.material.icons.filled.Business
import androidx.compose.material.icons.filled.Calculate
import androidx.compose.material.icons.filled.CloudSync
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material.icons.filled.People
import androidx.compose.material.icons.filled.Psychology
import androidx.compose.material.icons.filled.Savings
import androidx.compose.material.icons.filled.School
import androidx.compose.material.icons.filled.Security
import androidx.compose.material.icons.filled.ThumbUp
import androidx.compose.material.icons.filled.Verified
import androidx.compose.material.icons.filled.WifiOff
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.entity.ChallengeEntity
import com.example.data.entity.ProjectEntity
import com.example.data.entity.UserEntity
import com.example.data.model.AppLanguage
import com.example.data.model.Role
import com.example.data.repository.AppRepository
import com.example.ui.components.FacultyAiAssistantSection
import com.example.ui.components.PriorityBadge
import com.example.ui.components.StatusBadge
import com.example.ui.theme.AccentAmber
import com.example.ui.theme.AccentSaffron
import com.example.ui.theme.PrimaryNavy
import com.example.ui.theme.PrimaryTeal
import com.example.ui.theme.PriorityHighOrange
import com.example.ui.theme.SecondaryContainer

@Composable
fun HomeScreen(
    repository: AppRepository,
    currentUser: UserEntity?,
    onNavigateToReport: () -> Unit,
    onNavigateToChallengeList: () -> Unit,
    onNavigateToChallengeDetail: (String) -> Unit,
    onNavigateToProjectDetail: (String) -> Unit,
    onNavigateToUniversityDashboard: () -> Unit,
    onNavigateToIndustryAdmin: () -> Unit = {},
    onNavigateToAdminDashboard: () -> Unit,
    onNavigateToOfflineQueue: () -> Unit
) {
    val allChallenges by repository.allChallenges.collectAsState(initial = emptyList())
    val allProjects by repository.allProjects.collectAsState(initial = emptyList())
    val offlineDrafts by repository.offlineDrafts.collectAsState(initial = emptyList())
    val totalBeneficiaries by repository.totalBeneficiaries.collectAsState(initial = 5000)
    val solvedCount by repository.solvedChallengesCount.collectAsState(initial = 2)
    val currentLang by repository.currentLanguage.collectAsState()

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .padding(horizontal = 16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        item {
            Spacer(modifier = Modifier.height(6.dp))
            // Hero Welcome Banner with Quick Statistics
            Card(
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(containerColor = PrimaryNavy),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(16.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column {
                            Text(
                                text = if (currentLang == AppLanguage.HINDI) "स्वागत है, ${currentUser?.name ?: "नागरिक"}" else "Welcome, ${currentUser?.name ?: "Innovator"}",
                                style = MaterialTheme.typography.titleLarge,
                                fontWeight = FontWeight.Bold,
                                color = Color.White
                            )
                            Text(
                                text = "${currentUser?.role?.displayName} • ${currentUser?.district ?: "Jharkhand"}",
                                style = MaterialTheme.typography.bodySmall,
                                color = AccentAmber
                            )
                        }

                        Surface(
                            shape = CircleShape,
                            color = AccentSaffron,
                            modifier = Modifier.size(36.dp)
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Icon(
                                    imageVector = Icons.Default.AutoGraph,
                                    contentDescription = null,
                                    tint = Color.White,
                                    modifier = Modifier.size(20.dp)
                                )
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(14.dp))

                    // 3-Metric Stat Grid
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        MetricItem(
                            label = "Grassroots Issues",
                            value = "${allChallenges.size}",
                            color = Color.White
                        )
                        MetricItem(
                            label = "Active Projects",
                            value = "${allProjects.size}",
                            color = AccentAmber
                        )
                        MetricItem(
                            label = "Beneficiaries",
                            value = "${(totalBeneficiaries ?: 4800) / 1000}k+",
                            color = Color(0xFF80CBC4)
                        )
                        MetricItem(
                            label = "Verified",
                            value = "$solvedCount",
                            color = Color(0xFFA5D6A7)
                        )
                    }
                }
            }
        }

        // Offline drafts banner if any exist
        if (offlineDrafts.isNotEmpty()) {
            item {
                Surface(
                    shape = RoundedCornerShape(12.dp),
                    color = AccentAmber.copy(alpha = 0.2f),
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable { onNavigateToOfflineQueue() }
                ) {
                    Row(
                        modifier = Modifier.padding(12.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(
                                imageVector = Icons.Default.CloudSync,
                                contentDescription = null,
                                tint = AccentSaffron,
                                modifier = Modifier.size(20.dp)
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = "${offlineDrafts.size} offline problem drafts ready to sync",
                                fontSize = 12.sp,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                        }
                        Text(
                            text = "Sync Now →",
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Bold,
                            color = AccentSaffron
                        )
                    }
                }
            }
        }

        val isFaculty = currentUser?.role == Role.FACULTY_MENTOR || currentUser?.role == Role.UNIVERSITY_HEI
        val isStudent = currentUser?.role == Role.STUDENT
        val isIndustryAdmin = currentUser?.role == Role.INDUSTRY_ADMIN || currentUser?.role == Role.CSR_DONOR

        // Role-based Action Button: Faculty reviews & calculates spending; Students explore & form teams; Industry funds & issues problems; Citizens report problems
        item {
            if (isIndustryAdmin) {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Button(
                        onClick = onNavigateToIndustryAdmin,
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(52.dp)
                            .testTag("industry_admin_portal_button"),
                        shape = RoundedCornerShape(12.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = PrimaryNavy)
                    ) {
                        Icon(Icons.Default.Business, contentDescription = null, tint = AccentAmber, modifier = Modifier.size(22.dp))
                        Spacer(modifier = Modifier.width(10.dp))
                        Text(
                            text = if (currentLang == AppLanguage.HINDI) "उद्योग एवं CSR पोर्टल (अनुदान व पेटेंट)" else "Industry & CSR Portal (Grants & Patents)",
                            fontSize = 14.sp,
                            fontWeight = FontWeight.Bold,
                            color = Color.White
                        )
                    }

                    OutlinedButton(
                        onClick = onNavigateToIndustryAdmin,
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(44.dp)
                            .testTag("industry_issue_challenge_btn"),
                        shape = RoundedCornerShape(10.dp),
                        colors = ButtonDefaults.outlinedButtonColors(contentColor = Color(0xFF6A1B9A))
                    ) {
                        Icon(Icons.Default.Add, contentDescription = null, tint = Color(0xFF6A1B9A), modifier = Modifier.size(18.dp))
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = if (currentLang == AppLanguage.HINDI) "📢 उद्योग समस्या व इनोवेशन बाउंटी जारी करें" else "📢 Issue Industry Problem & Innovation Grant",
                            fontSize = 13.sp,
                            fontWeight = FontWeight.Bold,
                            color = Color(0xFF6A1B9A)
                        )
                    }
                }
            } else if (isFaculty) {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Button(
                        onClick = onNavigateToUniversityDashboard,
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(52.dp)
                            .testTag("faculty_review_problems_button"),
                        shape = RoundedCornerShape(12.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = PrimaryNavy)
                    ) {
                        Icon(Icons.Default.Calculate, contentDescription = null, tint = AccentAmber, modifier = Modifier.size(22.dp))
                        Spacer(modifier = Modifier.width(10.dp))
                        Text(
                            text = if (currentLang == AppLanguage.HINDI) "समस्याएं देखें और R&D खर्च की गणना करें" else "Review Problems & Calculate Spending",
                            fontSize = 14.sp,
                            fontWeight = FontWeight.Bold,
                            color = Color.White
                        )
                    }

                    OutlinedButton(
                        onClick = onNavigateToUniversityDashboard,
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(44.dp)
                            .testTag("faculty_ai_assistant_shortcut_btn"),
                        shape = RoundedCornerShape(10.dp),
                        colors = ButtonDefaults.outlinedButtonColors(contentColor = PrimaryTeal)
                    ) {
                        Icon(Icons.Default.AutoAwesome, contentDescription = null, tint = PrimaryTeal, modifier = Modifier.size(18.dp))
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = if (currentLang == AppLanguage.HINDI) "✨ फैकल्टी AI सलाहकार (Grants, Capstones, BOM)" else "✨ Faculty AI Assistant (Grants, Capstone, BOM)",
                            fontSize = 13.sp,
                            fontWeight = FontWeight.Bold,
                            color = PrimaryTeal
                        )
                    }
                }
            } else if (isStudent) {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Button(
                        onClick = onNavigateToUniversityDashboard,
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(52.dp)
                            .testTag("student_explore_teams_button"),
                        shape = RoundedCornerShape(12.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = PrimaryTeal)
                    ) {
                        Icon(Icons.Default.People, contentDescription = null, tint = Color.White, modifier = Modifier.size(22.dp))
                        Spacer(modifier = Modifier.width(10.dp))
                        Text(
                            text = if (currentLang == AppLanguage.HINDI) "समस्याएं देखें और इनोवेटर टीम बनाएं" else "Explore Problems & Form Team",
                            fontSize = 14.sp,
                            fontWeight = FontWeight.Bold,
                            color = Color.White
                        )
                    }

                    OutlinedButton(
                        onClick = onNavigateToUniversityDashboard,
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(44.dp)
                            .testTag("student_ai_assistant_shortcut_btn"),
                        shape = RoundedCornerShape(10.dp),
                        colors = ButtonDefaults.outlinedButtonColors(contentColor = Color(0xFF6A1B9A))
                    ) {
                        Icon(Icons.Default.AutoAwesome, contentDescription = null, tint = Color(0xFF6A1B9A), modifier = Modifier.size(18.dp))
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = if (currentLang == AppLanguage.HINDI) "✨ AI प्रोजेक्ट व रिसर्च सलाहकार" else "✨ AI Innovation & Project Advisor",
                            fontSize = 13.sp,
                            fontWeight = FontWeight.Bold,
                            color = Color(0xFF6A1B9A)
                        )
                    }
                }
            } else {
                Button(
                    onClick = onNavigateToReport,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(52.dp)
                        .testTag("home_report_problem_button"),
                    shape = RoundedCornerShape(12.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = AccentSaffron)
                ) {
                    Icon(Icons.Default.Add, contentDescription = null, tint = Color.White)
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = if (currentLang == AppLanguage.HINDI) "समस्या दर्ज करें (Report Grassroots Problem)" else "Report a Grassroots Problem",
                        fontSize = 15.sp,
                        fontWeight = FontWeight.Bold,
                        color = Color.White
                    )
                }
            }
        }

        // Quick Role Navigation Hub
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                QuickActionCard(
                    title = "Challenge Feed",
                    subtitle = "Explore 24 Districts",
                    icon = Icons.Default.Assignment,
                    color = PrimaryTeal,
                    modifier = Modifier.weight(1f),
                    onClick = onNavigateToChallengeList
                )
                if (isIndustryAdmin) {
                    QuickActionCard(
                        title = "CSR & Grants",
                        subtitle = "Sponsor R&D",
                        icon = Icons.Default.Savings,
                        color = PrimaryNavy,
                        modifier = Modifier.weight(1f),
                        onClick = onNavigateToIndustryAdmin
                    )
                } else if (isFaculty || isStudent) {
                    QuickActionCard(
                        title = if (isFaculty) "Faculty Hub" else "Student Hub",
                        subtitle = if (isFaculty) "Problems & Spending" else "Teams & Projects",
                        icon = Icons.Default.School,
                        color = Color(0xFF6A1B9A),
                        modifier = Modifier.weight(1f),
                        onClick = onNavigateToUniversityDashboard
                    )
                } else {
                    QuickActionCard(
                        title = "Report Issue",
                        subtitle = "Submit Grassroots",
                        icon = Icons.Default.Add,
                        color = AccentSaffron,
                        modifier = Modifier.weight(1f),
                        onClick = onNavigateToReport
                    )
                }
                QuickActionCard(
                    title = "Governance",
                    subtitle = "Admin & Audit Log",
                    icon = Icons.Default.Security,
                    color = Color(0xFF00695C),
                    modifier = Modifier.weight(1f),
                    onClick = onNavigateToAdminDashboard
                )
            }
        }

        // Direct In-Home Faculty AI Assistant Copilot
        if (isFaculty) {
            item {
                Spacer(modifier = Modifier.height(4.dp))
                FacultyAiAssistantSection(
                    challenges = allChallenges,
                    currentUser = currentUser,
                    onNavigateToTeamFormation = { _, _ -> onNavigateToUniversityDashboard() }
                )
            }
        }

        // Section: Active Innovation Projects
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "Live University Innovation Projects",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold
                )
                Text(
                    text = "View All",
                    style = MaterialTheme.typography.bodySmall,
                    color = PrimaryTeal,
                    fontWeight = FontWeight.Bold,
                    modifier = Modifier.clickable {
                        if (isFaculty || isStudent) {
                            onNavigateToUniversityDashboard()
                        } else {
                            onNavigateToChallengeList()
                        }
                    }
                )
            }
        }

        item {
            LazyRow(
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                items(allProjects) { project ->
                    ProjectCard(
                        project = project,
                        onClick = { onNavigateToProjectDetail(project.id) }
                    )
                }
            }
        }

        // Section: High-Priority Societal Challenges
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "High-Priority Grassroots Challenges",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold
                )
                Text(
                    text = "See All (${allChallenges.size})",
                    style = MaterialTheme.typography.bodySmall,
                    color = PrimaryTeal,
                    fontWeight = FontWeight.Bold,
                    modifier = Modifier.clickable { onNavigateToChallengeList() }
                )
            }
        }

        items(allChallenges.take(5)) { challenge ->
            ChallengeListItem(
                challenge = challenge,
                onClick = { onNavigateToChallengeDetail(challenge.id) }
            )
        }

        item {
            Spacer(modifier = Modifier.height(20.dp))
        }
    }
}

@Composable
private fun MetricItem(label: String, value: String, color: Color) {
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Text(
            text = value,
            fontSize = 18.sp,
            fontWeight = FontWeight.Bold,
            color = color
        )
        Text(
            text = label,
            fontSize = 10.sp,
            color = Color.White.copy(alpha = 0.75f)
        )
    }
}

@Composable
private fun QuickActionCard(
    title: String,
    subtitle: String,
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    color: Color,
    modifier: Modifier = Modifier,
    onClick: () -> Unit
) {
    Card(
        shape = RoundedCornerShape(12.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        modifier = modifier
            .clickable { onClick() }
    ) {
        Column(
            modifier = Modifier.padding(10.dp),
            horizontalAlignment = Alignment.Start
        ) {
            Surface(
                shape = CircleShape,
                color = color.copy(alpha = 0.12f),
                modifier = Modifier.size(30.dp)
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Icon(icon, contentDescription = null, tint = color, modifier = Modifier.size(16.dp))
                }
            }
            Spacer(modifier = Modifier.height(6.dp))
            Text(title, fontWeight = FontWeight.Bold, fontSize = 12.sp, maxLines = 1)
            Text(subtitle, fontSize = 9.sp, color = MaterialTheme.colorScheme.onSurfaceVariant, maxLines = 1)
        }
    }
}

@Composable
fun ChallengeListItem(
    challenge: ChallengeEntity,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Card(
        shape = RoundedCornerShape(12.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        modifier = modifier
            .fillMaxWidth()
            .clickable { onClick() }
            .testTag("challenge_item_${challenge.id}")
    ) {
        Column(modifier = Modifier.padding(14.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                PriorityBadge(priority = challenge.calculatedPriority, score = challenge.priorityScore)
                StatusBadge(status = challenge.status)
            }

            Spacer(modifier = Modifier.height(8.dp))

            Text(
                text = challenge.title,
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.onSurface
            )

            Spacer(modifier = Modifier.height(4.dp))

            Text(
                text = challenge.description,
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                maxLines = 2
            )

            Spacer(modifier = Modifier.height(8.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        imageVector = Icons.Default.LocationOn,
                        contentDescription = null,
                        tint = PrimaryTeal,
                        modifier = Modifier.size(14.dp)
                    )
                    Spacer(modifier = Modifier.width(3.dp))
                    Text(
                        text = "${challenge.blockOrVillage}, ${challenge.district}",
                        fontSize = 11.sp,
                        color = PrimaryTeal,
                        fontWeight = FontWeight.Medium
                    )
                }

                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        imageVector = Icons.Default.People,
                        contentDescription = null,
                        tint = Color.Gray,
                        modifier = Modifier.size(14.dp)
                    )
                    Spacer(modifier = Modifier.width(3.dp))
                    Text(
                        text = "${challenge.peopleAffected} affected",
                        fontSize = 11.sp,
                        color = Color.Gray
                    )
                }
            }

            if (challenge.assignedUniversityName.isNotEmpty()) {
                Spacer(modifier = Modifier.height(6.dp))
                Surface(
                    shape = RoundedCornerShape(6.dp),
                    color = SecondaryContainer
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            imageVector = Icons.Default.School,
                            contentDescription = null,
                            tint = PrimaryTeal,
                            modifier = Modifier.size(12.dp)
                        )
                        Spacer(modifier = Modifier.width(4.dp))
                        Text(
                            text = "Assigned to: ${challenge.assignedUniversityName}",
                            fontSize = 10.sp,
                            fontWeight = FontWeight.Bold,
                            color = PrimaryTeal
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun ProjectCard(
    project: ProjectEntity,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Card(
        shape = RoundedCornerShape(14.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        modifier = modifier
            .width(260.dp)
            .clickable { onClick() }
    ) {
        Column(modifier = Modifier.padding(12.dp)) {
            Surface(
                shape = RoundedCornerShape(6.dp),
                color = PrimaryTeal.copy(alpha = 0.1f)
            ) {
                Text(
                    text = project.universityName.take(28),
                    fontSize = 10.sp,
                    fontWeight = FontWeight.Bold,
                    color = PrimaryTeal,
                    modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                )
            }
            Spacer(modifier = Modifier.height(6.dp))
            Text(
                text = project.title,
                style = MaterialTheme.typography.titleSmall,
                fontWeight = FontWeight.Bold,
                maxLines = 2
            )
            Spacer(modifier = Modifier.height(8.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text("Progress", fontSize = 10.sp, color = Color.Gray)
                Text("${project.progressPercentage}%", fontSize = 10.sp, fontWeight = FontWeight.Bold, color = PrimaryTeal)
            }
            Spacer(modifier = Modifier.height(3.dp))
            LinearProgressIndicator(
                progress = { project.progressPercentage / 100f },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(6.dp)
                    .clip(RoundedCornerShape(3.dp)),
                color = PrimaryTeal,
                trackColor = Color(0xFFE2E8F0)
            )
            Spacer(modifier = Modifier.height(8.dp))
            Text(
                text = "Lead: ${project.studentLeadName.ifEmpty { "Innovation Team" }}",
                fontSize = 10.sp,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}
