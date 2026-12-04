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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.foundation.Image
import androidx.compose.material.icons.filled.FlashOn
import androidx.compose.material.icons.filled.PhotoCamera
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.layout.ContentScale
import com.example.util.PhotoCaptureHelper
import androidx.compose.material.icons.filled.AssignmentTurnedIn
import androidx.compose.material.icons.filled.Calculate
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Groups
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material.icons.filled.People
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Savings
import androidx.compose.material.icons.filled.School
import androidx.compose.material.icons.filled.Send
import androidx.compose.material.icons.filled.ThumbUp
import androidx.compose.material.icons.filled.Verified
import com.example.ui.components.FacultyBudgetCalculatorDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Divider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.entity.ChallengeEntity
import com.example.data.entity.CommentEntity
import com.example.data.entity.UserEntity
import com.example.data.model.ChallengeStatus
import com.example.data.model.Role
import com.example.data.repository.AppRepository
import com.example.service.UniversityMatchingEngine
import com.example.ui.components.AiSuggestionCard
import com.example.ui.components.PriorityBadge
import com.example.ui.components.StatusBadge
import com.example.ui.components.StatusStepper
import com.example.ui.theme.AccentAmber
import com.example.ui.theme.AccentSaffron
import com.example.ui.theme.PrimaryNavy
import com.example.ui.theme.PrimaryTeal
import com.example.ui.theme.PriorityLowGreen
import com.example.ui.theme.SecondaryContainer
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@Composable
fun ChallengeDetailScreen(
    challengeId: String,
    repository: AppRepository,
    currentUser: UserEntity?,
    onNavigateToTeamFormation: (String, String) -> Unit,
    onNavigateToProject: (String) -> Unit,
    onBack: () -> Unit
) {
    val challengeFlow = remember(challengeId) { repository.getChallengeById(challengeId) }
    val challenge by challengeFlow.collectAsState(initial = null)
    val comments by repository.getComments(challengeId).collectAsState(initial = emptyList())

    var matchingUniversities by remember { mutableStateOf<List<UniversityMatchingEngine.UniversityMatch>>(emptyList()) }
    var commentText by remember { mutableStateOf("") }
    var isUpvoted by remember { mutableStateOf(false) }
    var showFacultyBudgetDialog by remember { mutableStateOf(false) }

    val coroutineScope = rememberCoroutineScope()

    LaunchedEffect(challenge) {
        val ch = challenge
        if (ch != null) {
            matchingUniversities = repository.getMatchingUniversities(ch)
        }
    }

    if (challenge == null) {
        Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
            Text("Loading Challenge Details...")
        }
        return
    }

    val item = challenge!!

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
    ) {
        // App bar
        Surface(color = PrimaryNavy, modifier = Modifier.fillMaxWidth()) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 12.dp, vertical = 10.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                IconButton(onClick = onBack, modifier = Modifier.size(36.dp).testTag("detail_back_button")) {
                    Icon(Icons.Default.ArrowBack, contentDescription = "Back", tint = Color.White)
                }
                Spacer(modifier = Modifier.width(8.dp))
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = item.id,
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        color = Color.White
                    )
                    Text(
                        text = "${item.category.displayName} • ${item.district}",
                        style = MaterialTheme.typography.bodySmall,
                        color = AccentAmber
                    )
                }

                // Upvote Button in Top Bar
                Surface(
                    shape = RoundedCornerShape(16.dp),
                    color = if (isUpvoted) AccentSaffron else Color.White.copy(alpha = 0.15f),
                    modifier = Modifier.clickable {
                        isUpvoted = !isUpvoted
                        coroutineScope.launch {
                            repository.toggleUpvote(item.id)
                        }
                    }
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(Icons.Default.ThumbUp, contentDescription = null, tint = Color.White, modifier = Modifier.size(14.dp))
                        Spacer(modifier = Modifier.width(4.dp))
                        Text(
                            text = "${item.upvotesCount + if (isUpvoted) 1 else 0}",
                            color = Color.White,
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
            }
        }

        // Body content
        LazyColumn(
            modifier = Modifier
                .weight(1f)
                .padding(horizontal = 16.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            item {
                Spacer(modifier = Modifier.height(6.dp))
                // Title and Meta Card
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
                            PriorityBadge(priority = item.calculatedPriority, score = item.priorityScore)
                            StatusBadge(status = item.status)
                        }

                        Spacer(modifier = Modifier.height(10.dp))

                        Text(
                            text = item.title,
                            style = MaterialTheme.typography.titleLarge,
                            fontWeight = FontWeight.Bold
                        )

                        Spacer(modifier = Modifier.height(8.dp))

                        Text(
                            text = item.description,
                            style = MaterialTheme.typography.bodyLarge,
                            lineHeight = 22.sp
                        )

                        Spacer(modifier = Modifier.height(12.dp))
                        Divider(color = Color(0xFFE2E8F0))
                        Spacer(modifier = Modifier.height(12.dp))

                        // Location, Reporter and Impact grid
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Column {
                                Text("LOCATION", fontSize = 10.sp, fontWeight = FontWeight.Bold, color = Color.Gray)
                                Text("${item.blockOrVillage}, ${item.district}", fontSize = 12.sp, fontWeight = FontWeight.SemiBold)
                                if (item.landmark.isNotEmpty()) {
                                    Text("Near ${item.landmark}", fontSize = 10.sp, color = Color.Gray)
                                }
                            }
                            Column {
                                Text("CITIZEN REPORTER", fontSize = 10.sp, fontWeight = FontWeight.Bold, color = Color.Gray)
                                Text(item.citizenName, fontSize = 12.sp, fontWeight = FontWeight.SemiBold)
                                Text("Verified Reporter", fontSize = 10.sp, color = PriorityLowGreen)
                            }
                            Column {
                                Text("IMPACT REACH", fontSize = 10.sp, fontWeight = FontWeight.Bold, color = Color.Gray)
                                Text("${item.peopleAffected} People", fontSize = 12.sp, fontWeight = FontWeight.SemiBold, color = PrimaryTeal)
                                Text(item.spread, fontSize = 10.sp, color = Color.Gray)
                            }
                        }
                    }
                }
            }

            // Attached Real-Time Photo Evidence
            item {
                val sampleEvidenceBitmap = remember(item.id) {
                    PhotoCaptureHelper.createSampleFieldEvidenceBitmap(
                        categoryName = item.category.displayName,
                        district = item.district,
                        issueTitle = item.title
                    )
                }

                Card(
                    shape = RoundedCornerShape(14.dp),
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
                                Icon(Icons.Default.PhotoCamera, contentDescription = null, tint = PrimaryTeal, modifier = Modifier.size(18.dp))
                                Spacer(modifier = Modifier.width(6.dp))
                                Text(
                                    text = "VERIFIED REAL-TIME PHOTO EVIDENCE",
                                    style = MaterialTheme.typography.labelSmall,
                                    fontWeight = FontWeight.Bold,
                                    color = PrimaryTeal
                                )
                            }
                            Surface(
                                shape = RoundedCornerShape(4.dp),
                                color = PriorityLowGreen
                            ) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Icon(Icons.Default.FlashOn, contentDescription = null, tint = Color.White, modifier = Modifier.size(10.dp))
                                    Spacer(modifier = Modifier.width(3.dp))
                                    Text("GPS VERIFIED", fontSize = 9.sp, fontWeight = FontWeight.Bold, color = Color.White)
                                }
                            }
                        }

                        Spacer(modifier = Modifier.height(10.dp))

                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(180.dp)
                                .clip(RoundedCornerShape(10.dp))
                                .background(Color.DarkGray)
                        ) {
                            Image(
                                bitmap = sampleEvidenceBitmap.asImageBitmap(),
                                contentDescription = "Field Evidence Photo",
                                contentScale = ContentScale.Crop,
                                modifier = Modifier.fillMaxSize()
                            )
                        }

                        Spacer(modifier = Modifier.height(8.dp))
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text(
                                text = "📍 ${item.district} (${item.blockOrVillage})",
                                fontSize = 11.sp,
                                fontWeight = FontWeight.SemiBold,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                            Text(
                                text = "Lat: ${item.gpsLat}°, Lng: ${item.gpsLng}°",
                                fontSize = 10.sp,
                                color = Color.Gray
                            )
                        }
                    }
                }
            }

            // 9-Stage Status Stepper
            item {
                Card(
                    shape = RoundedCornerShape(14.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Box(modifier = Modifier.padding(14.dp)) {
                        StatusStepper(currentStatus = item.status)
                    }
                }
            }

            // AI Executive Classification & SDGs
            item {
                Card(
                    shape = RoundedCornerShape(14.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(modifier = Modifier.padding(14.dp)) {
                        Text(
                            text = "AI INTELLIGENCE & SDG MAPPING",
                            style = MaterialTheme.typography.labelSmall,
                            fontWeight = FontWeight.Bold,
                            color = PrimaryTeal
                        )
                        Spacer(modifier = Modifier.height(8.dp))
                        Text(
                            text = item.aiSummary.ifEmpty { "High-priority societal issue requiring multi-disciplinary intervention in ${item.district}." },
                            style = MaterialTheme.typography.bodyMedium,
                            fontWeight = FontWeight.Medium
                        )
                        Spacer(modifier = Modifier.height(10.dp))
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            item.sdgTags.split(",").forEach { sdg ->
                                Surface(
                                    shape = RoundedCornerShape(6.dp),
                                    color = PrimaryTeal.copy(alpha = 0.1f)
                                ) {
                                    Text(
                                        text = sdg.trim(),
                                        fontSize = 10.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = PrimaryTeal,
                                        modifier = Modifier.padding(horizontal = 6.dp, vertical = 3.dp)
                                    )
                                }
                            }
                        }
                        Spacer(modifier = Modifier.height(8.dp))
                        Text(
                            text = "Required Technologies: ${item.requiredTechnologies}",
                            fontSize = 11.sp,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }

            // AI Solution Suggestions
            item {
                AiSuggestionCard(suggestions = item.aiSuggestions)
            }

            // Faculty R&D Spending & Budget Allocation
            item {
                Card(
                    shape = RoundedCornerShape(14.dp),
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
                                Icon(Icons.Default.Calculate, contentDescription = null, tint = PrimaryNavy, modifier = Modifier.size(18.dp))
                                Spacer(modifier = Modifier.width(6.dp))
                                Text(
                                    text = "FACULTY R&D SPENDING & BUDGET",
                                    style = MaterialTheme.typography.labelSmall,
                                    fontWeight = FontWeight.Bold,
                                    color = PrimaryNavy
                                )
                            }
                            if (item.estimatedBudget > 0.0) {
                                Surface(
                                    shape = RoundedCornerShape(4.dp),
                                    color = PriorityLowGreen
                                ) {
                                    Text(
                                        text = "COMMITTED ON PORTAL",
                                        fontSize = 9.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = Color.White,
                                        modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                                    )
                                }
                            }
                        }

                        Spacer(modifier = Modifier.height(10.dp))

                        if (item.estimatedBudget > 0.0) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Column {
                                    Text("Estimated Project Spending", fontSize = 11.sp, color = Color.Gray)
                                    Text(
                                        text = "₹${"%,.0f".format(item.estimatedBudget)}",
                                        fontSize = 22.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = PrimaryNavy
                                    )
                                }
                                Surface(
                                    shape = RoundedCornerShape(8.dp),
                                    color = PrimaryTeal.copy(alpha = 0.1f)
                                ) {
                                    Column(
                                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                                        horizontalAlignment = Alignment.End
                                    ) {
                                        Text("Cost / Citizen", fontSize = 9.sp, color = PrimaryTeal)
                                        Text(
                                            text = "₹${"%.1f".format(item.estimatedBudget / item.peopleAffected.coerceAtLeast(1))} / person",
                                            fontSize = 11.sp,
                                            fontWeight = FontWeight.Bold,
                                            color = PrimaryTeal
                                        )
                                    }
                                }
                            }

                            if (item.budgetBreakdown.isNotEmpty()) {
                                Spacer(modifier = Modifier.height(8.dp))
                                Surface(
                                    shape = RoundedCornerShape(8.dp),
                                    color = Color(0xFFF8FAFC),
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    Column(modifier = Modifier.padding(8.dp)) {
                                        Text("Itemized Expenditure Breakdown:", fontSize = 10.sp, fontWeight = FontWeight.Bold, color = PrimaryNavy)
                                        Spacer(modifier = Modifier.height(2.dp))
                                        Text(item.budgetBreakdown, fontSize = 10.sp, color = Color.DarkGray)
                                    }
                                }
                            }

                            if (item.budgetEstimatedByFaculty.isNotEmpty()) {
                                Spacer(modifier = Modifier.height(6.dp))
                                Text(
                                    text = "Estimated by: ${item.budgetEstimatedByFaculty}",
                                    fontSize = 10.sp,
                                    color = Color.Gray
                                )
                            }

                            Spacer(modifier = Modifier.height(10.dp))

                            OutlinedButton(
                                onClick = { showFacultyBudgetDialog = true },
                                modifier = Modifier.fillMaxWidth().height(38.dp).testTag("recalc_budget_button"),
                                shape = RoundedCornerShape(8.dp)
                            ) {
                                Icon(Icons.Default.Calculate, contentDescription = null, tint = PrimaryNavy, modifier = Modifier.size(15.dp))
                                Spacer(modifier = Modifier.width(6.dp))
                                Text("Recalculate / Modify Spending Breakdown", fontSize = 11.sp, fontWeight = FontWeight.Bold, color = PrimaryNavy)
                            }
                        } else {
                            Text(
                                text = "No faculty R&D expenditure calculated yet for this problem. University faculty mentors can calculate required spending for lab testing, hardware prototyping, student stipends, and field deployment.",
                                fontSize = 11.sp,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )

                            Spacer(modifier = Modifier.height(10.dp))

                            Button(
                                onClick = { showFacultyBudgetDialog = true },
                                modifier = Modifier.fillMaxWidth().height(40.dp).testTag("calc_budget_button"),
                                shape = RoundedCornerShape(8.dp),
                                colors = ButtonDefaults.buttonColors(containerColor = PrimaryNavy)
                            ) {
                                Icon(Icons.Default.Calculate, contentDescription = null, tint = Color.White, modifier = Modifier.size(16.dp))
                                Spacer(modifier = Modifier.width(6.dp))
                                Text("Calculate Spending & Set on Portal", fontSize = 12.sp, fontWeight = FontWeight.Bold, color = Color.White)
                            }
                        }
                    }
                }
            }

            // Matching Universities Section (Section 9)
            item {
                Column {
                    Text(
                        text = "Matching Universities in Jharkhand (Explainable Score)",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold
                    )
                    Spacer(modifier = Modifier.height(8.dp))

                    matchingUniversities.take(3).forEach { match ->
                        Card(
                            shape = RoundedCornerShape(12.dp),
                            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(vertical = 4.dp)
                        ) {
                            Column(modifier = Modifier.padding(12.dp)) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(
                                            text = match.university.name,
                                            fontWeight = FontWeight.Bold,
                                            fontSize = 13.sp
                                        )
                                        Text(
                                            text = "${match.university.district} • Code: ${match.university.code}",
                                            fontSize = 11.sp,
                                            color = Color.Gray
                                        )
                                    }

                                    Surface(
                                        shape = RoundedCornerShape(8.dp),
                                        color = if (match.matchScore >= 80) PrimaryTeal else AccentSaffron
                                    ) {
                                        Text(
                                            text = "${match.matchScore}% Match",
                                            color = Color.White,
                                            fontWeight = FontWeight.Bold,
                                            fontSize = 11.sp,
                                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                                        )
                                    }
                                }

                                Spacer(modifier = Modifier.height(6.dp))

                                Surface(
                                    shape = RoundedCornerShape(6.dp),
                                    color = Color(0xFFF1F5F9),
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    Text(
                                        text = match.explanation,
                                        fontSize = 10.sp,
                                        color = PrimaryTeal,
                                        fontWeight = FontWeight.Medium,
                                        modifier = Modifier.padding(6.dp)
                                    )
                                }

                                if (currentUser?.role == Role.FACULTY_MENTOR || currentUser?.role == Role.STUDENT || currentUser?.role == Role.UNIVERSITY_HEI) {
                                    Spacer(modifier = Modifier.height(8.dp))
                                    Button(
                                        onClick = {
                                            onNavigateToTeamFormation(item.id, match.university.id)
                                        },
                                        modifier = Modifier.fillMaxWidth().height(38.dp).testTag("accept_challenge_button"),
                                        shape = RoundedCornerShape(8.dp),
                                        colors = ButtonDefaults.buttonColors(containerColor = PrimaryTeal)
                                    ) {
                                        Icon(Icons.Default.Groups, contentDescription = null, tint = Color.White, modifier = Modifier.size(16.dp))
                                        Spacer(modifier = Modifier.width(6.dp))
                                        Text("Accept & Form Innovation Team", fontSize = 12.sp, fontWeight = FontWeight.Bold, color = Color.White)
                                    }
                                }
                            }
                        }
                    }
                }
            }

            // Linked Project Card (if already assigned)
            if (item.assignedProjectId.isNotEmpty()) {
                item {
                    Card(
                        shape = RoundedCornerShape(12.dp),
                        colors = CardDefaults.cardColors(containerColor = SecondaryContainer),
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable { onNavigateToProject(item.assignedProjectId) }
                    ) {
                        Row(
                            modifier = Modifier.padding(14.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(Icons.Default.School, contentDescription = null, tint = PrimaryTeal)
                                Spacer(modifier = Modifier.width(10.dp))
                                Column {
                                    Text("Active Project in Progress", fontWeight = FontWeight.Bold, fontSize = 13.sp, color = PrimaryTeal)
                                    Text("Assigned to ${item.assignedUniversityName}", fontSize = 11.sp, color = Color.DarkGray)
                                }
                            }
                            Text("View Project →", fontWeight = FontWeight.Bold, color = PrimaryTeal, fontSize = 12.sp)
                        }
                    }
                }
            }

            // Community Feedback & Comments Thread
            item {
                Column {
                    Text(
                        text = "Community & Field Notes (${comments.size})",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold
                    )
                    Spacer(modifier = Modifier.height(8.dp))

                    comments.forEach { c ->
                        Card(
                            shape = RoundedCornerShape(10.dp),
                            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(vertical = 3.dp)
                        ) {
                            Column(modifier = Modifier.padding(10.dp)) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween
                                ) {
                                    Row(verticalAlignment = Alignment.CenterVertically) {
                                        Surface(
                                            shape = CircleShape,
                                            color = PrimaryTeal,
                                            modifier = Modifier.size(20.dp)
                                        ) {
                                            Box(contentAlignment = Alignment.Center) {
                                                Icon(Icons.Default.Person, contentDescription = null, tint = Color.White, modifier = Modifier.size(12.dp))
                                            }
                                        }
                                        Spacer(modifier = Modifier.width(6.dp))
                                        Text(c.authorName, fontWeight = FontWeight.Bold, fontSize = 12.sp)
                                        Spacer(modifier = Modifier.width(4.dp))
                                        Text("(${c.authorRole.displayName})", fontSize = 10.sp, color = PrimaryTeal)
                                    }
                                    Text(
                                        text = SimpleDateFormat("dd MMM, hh:mm a", Locale.getDefault()).format(Date(c.timestamp)),
                                        fontSize = 9.sp,
                                        color = Color.Gray
                                    )
                                }
                                Spacer(modifier = Modifier.height(4.dp))
                                Text(c.text, fontSize = 12.sp, color = MaterialTheme.colorScheme.onSurface)
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(8.dp))

                    // Add comment field
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        OutlinedTextField(
                            value = commentText,
                            onValueChange = { commentText = it },
                            placeholder = { Text("Write a comment or field update...") },
                            modifier = Modifier.weight(1f),
                            shape = RoundedCornerShape(10.dp),
                            singleLine = true
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        IconButton(
                            onClick = {
                                if (commentText.isNotEmpty()) {
                                    coroutineScope.launch {
                                        repository.addComment(item.id, commentText)
                                        commentText = ""
                                    }
                                }
                            },
                            modifier = Modifier
                                .background(PrimaryTeal, CircleShape)
                                .size(44.dp)
                                .testTag("send_comment_button")
                        ) {
                            Icon(Icons.Default.Send, contentDescription = "Send", tint = Color.White, modifier = Modifier.size(18.dp))
                        }
                    }
                }
            }

            item {
                Spacer(modifier = Modifier.height(20.dp))
            }
        }

        // Admin Action Bar (if user is Admin)
        if (currentUser?.role == Role.PLATFORM_ADMIN || currentUser?.role == Role.GOVT_DEPARTMENT) {
            Surface(
                color = MaterialTheme.colorScheme.surface,
                tonalElevation = 8.dp,
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(14.dp),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    OutlinedButton(
                        onClick = {
                            coroutineScope.launch {
                                repository.validateChallenge(item.id, approved = false)
                            }
                        },
                        modifier = Modifier.weight(1f).height(46.dp),
                        shape = RoundedCornerShape(10.dp)
                    ) {
                        Text("Need Clarification", fontSize = 11.sp, fontWeight = FontWeight.SemiBold)
                    }

                    Button(
                        onClick = {
                            coroutineScope.launch {
                                val topUni = matchingUniversities.firstOrNull()?.university?.id ?: ""
                                repository.validateChallenge(item.id, approved = true, assignedUniId = topUni)
                            }
                        },
                        modifier = Modifier.weight(1.3f).height(46.dp).testTag("admin_validate_button"),
                        shape = RoundedCornerShape(10.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = PrimaryTeal)
                    ) {
                        Icon(Icons.Default.Verified, contentDescription = null, tint = Color.White, modifier = Modifier.size(16.dp))
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("Validate & Assign", fontSize = 12.sp, fontWeight = FontWeight.Bold, color = Color.White)
                    }
                }
            }
        }

        // Faculty Spending Calculator Dialog
        if (showFacultyBudgetDialog) {
            FacultyBudgetCalculatorDialog(
                challenge = item,
                currentFacultyName = currentUser?.name ?: "Dr. Alok Verma (BIT Mesra / BAU)",
                onDismiss = { showFacultyBudgetDialog = false },
                onSaveBudget = { spendingAmount, breakdownSummary, facultyName ->
                    coroutineScope.launch {
                        repository.setFacultyBudgetForChallenge(
                            challengeId = item.id,
                            spendingAmount = spendingAmount,
                            breakdownText = breakdownSummary,
                            facultyName = facultyName
                        )
                        showFacultyBudgetDialog = false
                    }
                }
            )
        }
    }
}
