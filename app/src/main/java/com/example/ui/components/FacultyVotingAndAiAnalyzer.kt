package com.example.ui.components

import android.widget.Toast
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.Calculate
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.FactCheck
import androidx.compose.material.icons.filled.Gavel
import androidx.compose.material.icons.filled.Groups
import androidx.compose.material.icons.filled.HourglassTop
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.LocalAtm
import androidx.compose.material.icons.filled.PauseCircle
import androidx.compose.material.icons.filled.PlayCircle
import androidx.compose.material.icons.filled.Psychology
import androidx.compose.material.icons.filled.School
import androidx.compose.material.icons.filled.Science
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.filled.StarBorder
import androidx.compose.material.icons.filled.ThumbsUpDown
import androidx.compose.material.icons.filled.Timeline
import androidx.compose.material.icons.filled.TrendingUp
import androidx.compose.material.icons.filled.Verified
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Divider
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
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
import com.example.data.entity.ChallengeEntity
import com.example.data.entity.UserEntity
import com.example.data.model.FacultyAiAnalysisResult
import com.example.data.model.FacultyVoteDecision
import com.example.data.model.FacultyVoteRecord
import com.example.data.model.VotingSiteStatus
import com.example.data.repository.AppRepository
import com.example.ui.theme.AccentAmber
import com.example.ui.theme.AccentSaffron
import com.example.ui.theme.PrimaryNavy
import com.example.ui.theme.PrimaryTeal
import com.example.ui.theme.PriorityCriticalRed
import com.example.ui.theme.PriorityLowGreen
import kotlinx.coroutines.launch

/**
 * Top-level Voting Site Configuration Controller Banner for Faculty Portal.
 */
@Composable
fun VotingSiteControlBar(
    siteStatus: VotingSiteStatus,
    onStatusChange: (VotingSiteStatus) -> Unit,
    totalChallenges: Int,
    totalVoted: Int,
    onRunBatchAi: () -> Unit,
    isBatchAnalyzing: Boolean
) {
    Card(
        shape = RoundedCornerShape(12.dp),
        colors = CardDefaults.cardColors(containerColor = PrimaryNavy),
        modifier = Modifier
            .fillMaxWidth()
            .testTag("voting_site_control_bar")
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
                        color = AccentAmber.copy(alpha = 0.2f),
                        modifier = Modifier.size(36.dp)
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Icon(
                                imageVector = Icons.Default.Gavel,
                                contentDescription = null,
                                tint = AccentAmber,
                                modifier = Modifier.size(20.dp)
                            )
                        }
                    }
                    Spacer(modifier = Modifier.width(10.dp))
                    Column {
                        Text(
                            text = "FACULTY VOTING SITE",
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Bold,
                            color = AccentAmber
                        )
                        Text(
                            text = "Academic Evaluation & Grant Prioritization",
                            fontSize = 11.sp,
                            color = Color.White.copy(alpha = 0.85f)
                        )
                    }
                }

                // Current Voting Status Badge
                Surface(
                    shape = RoundedCornerShape(20.dp),
                    color = when (siteStatus) {
                        VotingSiteStatus.ACTIVE_VOTING -> PriorityLowGreen
                        VotingSiteStatus.PAUSED -> AccentSaffron
                        VotingSiteStatus.QUORUM_REACHED -> AccentAmber
                        VotingSiteStatus.VOTING_CONCLUDED -> Color(0xFF42A5F5)
                        VotingSiteStatus.FINALIZED_SHORTLIST -> PrimaryTeal
                        VotingSiteStatus.GRANT_ALLOCATION_LOCKED -> PriorityCriticalRed
                    }
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            imageVector = when (siteStatus) {
                                VotingSiteStatus.ACTIVE_VOTING -> Icons.Default.PlayCircle
                                VotingSiteStatus.PAUSED -> Icons.Default.PauseCircle
                                VotingSiteStatus.QUORUM_REACHED -> Icons.Default.CheckCircle
                                VotingSiteStatus.VOTING_CONCLUDED -> Icons.Default.FactCheck
                                VotingSiteStatus.FINALIZED_SHORTLIST -> Icons.Default.Verified
                                VotingSiteStatus.GRANT_ALLOCATION_LOCKED -> Icons.Default.Verified
                            },
                            contentDescription = null,
                            tint = Color.White,
                            modifier = Modifier.size(13.dp)
                        )
                        Spacer(modifier = Modifier.width(4.dp))
                        Text(
                            text = siteStatus.displayName,
                            color = Color.White,
                            fontSize = 10.sp,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(12.dp))
            Divider(color = Color.White.copy(alpha = 0.15f))
            Spacer(modifier = Modifier.height(10.dp))

            // Voting Site Settings Controls
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column {
                    Text(
                        text = "Evaluation Progress: $totalVoted / $totalChallenges Reviewed",
                        fontSize = 11.sp,
                        color = Color.White,
                        fontWeight = FontWeight.Medium
                    )
                    Spacer(modifier = Modifier.height(2.dp))
                    Text(
                        text = "Quorum Target: ≥2 Faculty Votes per Challenge",
                        fontSize = 10.sp,
                        color = Color.White.copy(alpha = 0.7f)
                    )
                }

                // Quick Status Toggle Dropdown / Action
                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    Surface(
                        shape = RoundedCornerShape(8.dp),
                        color = if (siteStatus == VotingSiteStatus.ACTIVE_VOTING) AccentSaffron.copy(alpha = 0.3f) else Color.White.copy(alpha = 0.12f),
                        modifier = Modifier
                            .clip(RoundedCornerShape(8.dp))
                            .clickable {
                                val next = if (siteStatus == VotingSiteStatus.ACTIVE_VOTING) VotingSiteStatus.PAUSED else VotingSiteStatus.ACTIVE_VOTING
                                onStatusChange(next)
                            }
                    ) {
                        Text(
                            text = if (siteStatus == VotingSiteStatus.ACTIVE_VOTING) "Pause Voting" else "Resume Voting",
                            color = Color.White,
                            fontSize = 10.sp,
                            fontWeight = FontWeight.Bold,
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 6.dp)
                        )
                    }

                    Surface(
                        shape = RoundedCornerShape(8.dp),
                        color = if (siteStatus == VotingSiteStatus.FINALIZED_SHORTLIST) PriorityLowGreen else Color.White.copy(alpha = 0.12f),
                        modifier = Modifier
                            .clip(RoundedCornerShape(8.dp))
                            .clickable {
                                onStatusChange(VotingSiteStatus.FINALIZED_SHORTLIST)
                            }
                    ) {
                        Text(
                            text = "Finalize",
                            color = Color.White,
                            fontSize = 10.sp,
                            fontWeight = FontWeight.Bold,
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 6.dp)
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(10.dp))

            // Batch AI Analyzer Trigger Button
            Button(
                onClick = onRunBatchAi,
                enabled = !isBatchAnalyzing,
                colors = ButtonDefaults.buttonColors(containerColor = PrimaryTeal),
                shape = RoundedCornerShape(8.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("run_batch_ai_analyzer_button")
            ) {
                if (isBatchAnalyzing) {
                    CircularProgressIndicator(
                        color = Color.White,
                        modifier = Modifier.size(16.dp),
                        strokeWidth = 2.dp
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text("AI Analyzer Processing All Challenges...", fontSize = 11.sp, fontWeight = FontWeight.Bold)
                } else {
                    Icon(Icons.Default.AutoAwesome, contentDescription = null, tint = Color.White, modifier = Modifier.size(16.dp))
                    Spacer(modifier = Modifier.width(6.dp))
                    Text("⚡ Run Gemini AI Feasibility Analyzer (Batch)", fontSize = 11.sp, fontWeight = FontWeight.Bold)
                }
            }
        }
    }
}

/**
 * Detailed Dialog for Faculty AI Feasibility Analyzer.
 */
@OptIn(ExperimentalLayoutApi::class)
@Composable
fun FacultyAiAnalysisDialog(
    challenge: ChallengeEntity,
    analysisResult: FacultyAiAnalysisResult?,
    isLoading: Boolean,
    onDismiss: () -> Unit,
    onApplyBudgetToCalculator: (Double) -> Unit,
    onOpenVoteDialog: () -> Unit
) {
    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Surface(
                    shape = CircleShape,
                    color = PrimaryTeal.copy(alpha = 0.15f),
                    modifier = Modifier.size(36.dp)
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Icon(
                            imageVector = Icons.Default.Psychology,
                            contentDescription = null,
                            tint = PrimaryTeal,
                            modifier = Modifier.size(22.dp)
                        )
                    }
                }
                Spacer(modifier = Modifier.width(10.dp))
                Column {
                    Text(
                        text = "AI Academic Feasibility Analyzer",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        color = PrimaryNavy
                    )
                    Text(
                        text = "Gemini 3.5 Flash Model • ${challenge.id}",
                        fontSize = 10.sp,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
        },
        text = {
            if (isLoading) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(24.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.Center
                ) {
                    CircularProgressIndicator(color = PrimaryTeal, modifier = Modifier.size(42.dp))
                    Spacer(modifier = Modifier.height(14.dp))
                    Text(
                        text = "Analyzing technical feasibility, lab requirements & voting criteria...",
                        fontSize = 12.sp,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        fontWeight = FontWeight.Medium
                    )
                }
            } else if (analysisResult != null) {
                Column(
                    modifier = Modifier.fillMaxWidth(),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    // Overall AI Readiness Badge & Recommendation
                    Card(
                        shape = RoundedCornerShape(10.dp),
                        colors = CardDefaults.cardColors(containerColor = PrimaryNavy.copy(alpha = 0.06f)),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Row(
                            modifier = Modifier.padding(10.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = "AI VOTING RECOMMENDATION",
                                    fontSize = 9.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = PrimaryTeal
                                )
                                Text(
                                    text = analysisResult.recommendation,
                                    fontSize = 13.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = PrimaryNavy
                                )
                            }
                            Surface(
                                shape = CircleShape,
                                color = if (analysisResult.compositeReadinessScore >= 80) PriorityLowGreen else AccentSaffron,
                                modifier = Modifier.size(48.dp)
                            ) {
                                Box(contentAlignment = Alignment.Center) {
                                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                        Text(
                                            text = "${analysisResult.compositeReadinessScore}%",
                                            color = Color.White,
                                            fontWeight = FontWeight.Bold,
                                            fontSize = 12.sp
                                        )
                                        Text(
                                            text = "Readiness",
                                            color = Color.White,
                                            fontSize = 7.sp
                                        )
                                    }
                                }
                            }
                        }
                    }

                    // 4 Core Feasibility Dimension Meters
                    Card(
                        shape = RoundedCornerShape(10.dp),
                        colors = CardDefaults.cardColors(containerColor = Color(0xFFF8FAFC)),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(modifier = Modifier.padding(10.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                            Text("Evaluation Rubric Breakdown", fontSize = 11.sp, fontWeight = FontWeight.Bold, color = PrimaryNavy)
                            
                            DimensionProgressBar("Technical Feasibility", analysisResult.technicalFeasibilityScore, 10, PrimaryTeal)
                            DimensionProgressBar("Community Impact", analysisResult.communityImpactScore, 10, PriorityLowGreen)
                            DimensionProgressBar("Student / Capstone Fit", analysisResult.studentSuitabilityScore, 10, AccentSaffron)
                            DimensionProgressBar("Pilot & Field Viability", analysisResult.commercialViabilityScore, 10, PrimaryNavy)
                        }
                    }

                    // Recommended Grant & Duration
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Card(
                            shape = RoundedCornerShape(8.dp),
                            colors = CardDefaults.cardColors(containerColor = Color(0xFFEFF6FF)),
                            modifier = Modifier.weight(1f)
                        ) {
                            Column(modifier = Modifier.padding(8.dp)) {
                                Text("Suggested Grant", fontSize = 9.sp, color = Color.Gray)
                                Text(analysisResult.recommendedGrantRange, fontSize = 11.sp, fontWeight = FontWeight.Bold, color = PrimaryNavy)
                            }
                        }
                        Card(
                            shape = RoundedCornerShape(8.dp),
                            colors = CardDefaults.cardColors(containerColor = Color(0xFFF0FDF4)),
                            modifier = Modifier.weight(1f)
                        ) {
                            Column(modifier = Modifier.padding(8.dp)) {
                                Text("Estimated Timeline", fontSize = 9.sp, color = Color.Gray)
                                Text("${analysisResult.estimatedDurationMonths} Months Pilot", fontSize = 11.sp, fontWeight = FontWeight.Bold, color = PriorityLowGreen)
                            }
                        }
                    }

                    // Required Labs and Equipment Chips
                    Text("Required Labs & Equipment", fontSize = 11.sp, fontWeight = FontWeight.Bold, color = PrimaryNavy)
                    FlowRow(
                        horizontalArrangement = Arrangement.spacedBy(4.dp),
                        verticalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        analysisResult.requiredEquipmentAndLabs.forEach { lab ->
                            Surface(
                                shape = RoundedCornerShape(6.dp),
                                color = PrimaryTeal.copy(alpha = 0.12f)
                            ) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 6.dp, vertical = 3.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Icon(Icons.Default.Science, contentDescription = null, tint = PrimaryTeal, modifier = Modifier.size(11.dp))
                                    Spacer(modifier = Modifier.width(4.dp))
                                    Text(lab, fontSize = 10.sp, fontWeight = FontWeight.Medium, color = PrimaryNavy)
                                }
                            }
                        }
                    }

                    // Key Risks
                    Text("⚠️ Risk Factors: ${analysisResult.keyRiskFactors}", fontSize = 10.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
            } else {
                Text("No AI analysis data available. Please click analyze.", fontSize = 12.sp)
            }
        },
        confirmButton = {
            Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                if (analysisResult != null) {
                    OutlinedButton(
                        onClick = {
                            onApplyBudgetToCalculator(analysisResult.recommendedBudgetAmount)
                            onDismiss()
                        },
                        shape = RoundedCornerShape(8.dp)
                    ) {
                        Icon(Icons.Default.Calculate, contentDescription = null, modifier = Modifier.size(14.dp))
                        Spacer(modifier = Modifier.width(4.dp))
                        Text("Apply Budget", fontSize = 11.sp)
                    }

                    Button(
                        onClick = {
                            onDismiss()
                            onOpenVoteDialog()
                        },
                        colors = ButtonDefaults.buttonColors(containerColor = PrimaryNavy),
                        shape = RoundedCornerShape(8.dp)
                    ) {
                        Icon(Icons.Default.Gavel, contentDescription = null, modifier = Modifier.size(14.dp))
                        Spacer(modifier = Modifier.width(4.dp))
                        Text("Cast Vote", fontSize = 11.sp, fontWeight = FontWeight.Bold)
                    }
                } else {
                    Button(
                        onClick = onDismiss,
                        colors = ButtonDefaults.buttonColors(containerColor = PrimaryTeal),
                        shape = RoundedCornerShape(8.dp)
                    ) {
                        Text("Close", fontSize = 11.sp)
                    }
                }
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Cancel", fontSize = 11.sp)
            }
        }
    )
}

@Composable
private fun DimensionProgressBar(label: String, score: Int, maxScore: Int, color: Color) {
    Column {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Text(label, fontSize = 10.sp, color = Color.DarkGray)
            Text("$score / $maxScore", fontSize = 10.sp, fontWeight = FontWeight.Bold, color = color)
        }
        Spacer(modifier = Modifier.height(2.dp))
        LinearProgressIndicator(
            progress = { score.toFloat() / maxScore.toFloat() },
            modifier = Modifier
                .fillMaxWidth()
                .height(5.dp)
                .clip(RoundedCornerShape(3.dp)),
            color = color,
            trackColor = color.copy(alpha = 0.15f)
        )
    }
}

/**
 * Dialog for Faculty members to Cast their Feasibility Vote on a challenge.
 */
@Composable
fun FacultyVoteDialog(
    challenge: ChallengeEntity,
    currentUser: UserEntity?,
    onDismiss: () -> Unit,
    onSubmitVote: (rating: Int, decision: FacultyVoteDecision, comment: String) -> Unit
) {
    var rating by remember { mutableIntStateOf(5) }
    var selectedDecision by remember { mutableStateOf(FacultyVoteDecision.APPROVE_FOR_GRANT) }
    var commentText by remember { mutableStateOf("") }

    val facultyName = currentUser?.name ?: "Dr. Alok Verma"
    val universityName = currentUser?.organizationName ?: "Birsa Agricultural University"
    val department = currentUser?.designation ?: "Department of Applied Science"

    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Surface(
                    shape = CircleShape,
                    color = PrimaryNavy.copy(alpha = 0.1f),
                    modifier = Modifier.size(36.dp)
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Icon(
                            imageVector = Icons.Default.Gavel,
                            contentDescription = null,
                            tint = PrimaryNavy,
                            modifier = Modifier.size(20.dp)
                        )
                    }
                }
                Spacer(modifier = Modifier.width(10.dp))
                Column {
                    Text(
                        text = "Cast Faculty Academic Vote",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        color = PrimaryNavy
                    )
                    Text(
                        text = "${challenge.id} • ${challenge.category.displayName}",
                        fontSize = 10.sp,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
        },
        text = {
            Column(
                modifier = Modifier.fillMaxWidth(),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                // Faculty Identity Header
                Card(
                    shape = RoundedCornerShape(8.dp),
                    colors = CardDefaults.cardColors(containerColor = Color(0xFFF1F5F9)),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier.padding(8.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(Icons.Default.School, contentDescription = null, tint = PrimaryTeal, modifier = Modifier.size(16.dp))
                        Spacer(modifier = Modifier.width(6.dp))
                        Column {
                            Text(facultyName, fontSize = 11.sp, fontWeight = FontWeight.Bold)
                            Text("$universityName • $department", fontSize = 9.sp, color = Color.Gray)
                        }
                    }
                }

                // 5-Star Feasibility Rating
                Text("1. Academic Feasibility Rating", fontSize = 11.sp, fontWeight = FontWeight.Bold, color = PrimaryNavy)
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.Center,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    for (i in 1..5) {
                        IconButton(onClick = { rating = i }) {
                            Icon(
                                imageVector = if (i <= rating) Icons.Default.Star else Icons.Default.StarBorder,
                                contentDescription = "Star $i",
                                tint = if (i <= rating) AccentAmber else Color.Gray,
                                modifier = Modifier.size(30.dp)
                            )
                        }
                    }
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = when (rating) {
                            5 -> "5/5 (High Feasibility)"
                            4 -> "4/5 (Good)"
                            3 -> "3/5 (Moderate)"
                            2 -> "2/5 (Low)"
                            else -> "1/5 (Not Feasible)"
                        },
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold,
                        color = PrimaryNavy
                    )
                }

                // Decision Options
                Text("2. Faculty Committee Recommendation", fontSize = 11.sp, fontWeight = FontWeight.Bold, color = PrimaryNavy)
                Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    FacultyVoteDecision.values().forEach { dec ->
                        Surface(
                            shape = RoundedCornerShape(8.dp),
                            color = if (selectedDecision == dec) PrimaryTeal.copy(alpha = 0.12f) else Color.Transparent,
                            border = androidx.compose.foundation.BorderStroke(
                                1.dp,
                                if (selectedDecision == dec) PrimaryTeal else Color(0xFFE2E8F0)
                            ),
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(8.dp))
                                .clickable { selectedDecision = dec }
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 8.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Icon(
                                    imageVector = if (selectedDecision == dec) Icons.Default.CheckCircle else Icons.Default.HourglassTop,
                                    contentDescription = null,
                                    tint = if (selectedDecision == dec) PrimaryTeal else Color.Gray,
                                    modifier = Modifier.size(16.dp)
                                )
                                Spacer(modifier = Modifier.width(8.dp))
                                Column {
                                    Text(dec.displayName, fontSize = 11.sp, fontWeight = FontWeight.Bold)
                                    Text(
                                        text = when (dec) {
                                            FacultyVoteDecision.APPROVE_FOR_GRANT -> "Recommend for direct Government/CSR R&D grant"
                                            FacultyVoteDecision.APPROVE_FOR_STUDENT_LAB -> "Assign as student capstone / multidisciplinary hackathon team"
                                            FacultyVoteDecision.REQUEST_FIELD_DATA -> "Ask Citizen / Panchayat for additional technical parameters"
                                            FacultyVoteDecision.DEFER_OR_REJECT -> "Does not meet university technology readiness criteria"
                                        },
                                        fontSize = 9.sp,
                                        color = Color.Gray
                                    )
                                }
                            }
                        }
                    }
                }

                // Faculty Review Notes
                Text("3. Faculty Review Comments / Lab Resource Notes", fontSize = 11.sp, fontWeight = FontWeight.Bold, color = PrimaryNavy)
                OutlinedTextField(
                    value = commentText,
                    onValueChange = { commentText = it },
                    placeholder = { Text("e.g. Our biotechnology lab has testing reagents ready for this district...", fontSize = 11.sp) },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(80.dp)
                        .testTag("faculty_vote_comment_input"),
                    shape = RoundedCornerShape(8.dp)
                )
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    val finalComment = commentText.ifBlank { "Evaluated by $facultyName ($universityName)" }
                    onSubmitVote(rating, selectedDecision, finalComment)
                    onDismiss()
                },
                colors = ButtonDefaults.buttonColors(containerColor = PrimaryTeal),
                shape = RoundedCornerShape(8.dp),
                modifier = Modifier.testTag("submit_faculty_vote_button")
            ) {
                Icon(Icons.Default.CheckCircle, contentDescription = null, modifier = Modifier.size(16.dp))
                Spacer(modifier = Modifier.width(6.dp))
                Text("Submit Faculty Vote", fontSize = 11.sp, fontWeight = FontWeight.Bold)
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Cancel", fontSize = 11.sp)
            }
        }
    )
}

/**
 * Interactive Challenge Card Component optimized for Faculty Voting & AI Analyzer.
 */
@Composable
fun FacultyVotingChallengeCard(
    challenge: ChallengeEntity,
    votes: List<FacultyVoteRecord>,
    aiAnalysis: FacultyAiAnalysisResult?,
    onRunAiAnalysis: () -> Unit,
    onOpenVoteDialog: () -> Unit,
    onCalculateBudget: () -> Unit,
    onFormTeam: () -> Unit,
    onNavigateDetail: () -> Unit,
    onOpenAiAssistant: (() -> Unit)? = null
) {
    val context = LocalContext.current
    var isExpandedVotes by remember { mutableStateOf(false) }

    val totalVotes = votes.size
    val averageRating = if (votes.isNotEmpty()) votes.map { it.feasibilityRating }.average() else 0.0
    val approvedCount = votes.count { it.decision == FacultyVoteDecision.APPROVE_FOR_GRANT || it.decision == FacultyVoteDecision.APPROVE_FOR_STUDENT_LAB }

    Card(
        shape = RoundedCornerShape(12.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        modifier = Modifier
            .fillMaxWidth()
            .clickable { onNavigateDetail() }
            .testTag("faculty_voting_card_${challenge.id}")
    ) {
        Column(modifier = Modifier.padding(14.dp)) {
            // Header Row: Category, ID & AI Readiness
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Surface(
                        shape = RoundedCornerShape(6.dp),
                        color = PrimaryNavy.copy(alpha = 0.1f)
                    ) {
                        Text(
                            text = challenge.id,
                            fontSize = 10.sp,
                            fontWeight = FontWeight.Bold,
                            color = PrimaryNavy,
                            modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                        )
                    }
                    Spacer(modifier = Modifier.width(6.dp))
                    Surface(
                        shape = RoundedCornerShape(6.dp),
                        color = PrimaryTeal.copy(alpha = 0.12f)
                    ) {
                        Text(
                            text = challenge.category.displayName,
                            fontSize = 10.sp,
                            fontWeight = FontWeight.Bold,
                            color = PrimaryTeal,
                            modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                        )
                    }
                }

                // AI Readiness Index Pill if analyzed
                if (aiAnalysis != null) {
                    Surface(
                        shape = RoundedCornerShape(12.dp),
                        color = if (aiAnalysis.compositeReadinessScore >= 80) PriorityLowGreen else AccentSaffron
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(Icons.Default.AutoAwesome, contentDescription = null, tint = Color.White, modifier = Modifier.size(11.dp))
                            Spacer(modifier = Modifier.width(4.dp))
                            Text(
                                text = "AI: ${aiAnalysis.compositeReadinessScore}%",
                                fontSize = 10.sp,
                                fontWeight = FontWeight.Bold,
                                color = Color.White
                            )
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(8.dp))
            Text(challenge.title, fontWeight = FontWeight.Bold, fontSize = 15.sp)
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                challenge.description,
                fontSize = 12.sp,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                maxLines = 2
            )

            Spacer(modifier = Modifier.height(8.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text("📍 ${challenge.blockOrVillage}, ${challenge.district}", fontSize = 11.sp, color = PrimaryTeal, fontWeight = FontWeight.Medium)
                Text("👥 ${challenge.peopleAffected} Citizens Affected", fontSize = 11.sp, color = Color.Gray)
            }

            // AI Quick Recommendation Preview if available
            if (aiAnalysis != null) {
                Spacer(modifier = Modifier.height(8.dp))
                Surface(
                    shape = RoundedCornerShape(8.dp),
                    color = Color(0xFFF0FDF4),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 6.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(Icons.Default.AutoAwesome, contentDescription = null, tint = PriorityLowGreen, modifier = Modifier.size(14.dp))
                        Spacer(modifier = Modifier.width(6.dp))
                        Column {
                            Text(
                                text = "AI Suggestion: ${aiAnalysis.recommendation}",
                                fontSize = 10.sp,
                                fontWeight = FontWeight.Bold,
                                color = PriorityLowGreen
                            )
                            Text(
                                text = "Est. Grant: ${aiAnalysis.recommendedGrantRange} • Timeline: ${aiAnalysis.estimatedDurationMonths} mos",
                                fontSize = 9.sp,
                                color = Color.DarkGray
                            )
                        }
                    }
                }
            }

            // Faculty Voting Consensus Banner
            Spacer(modifier = Modifier.height(8.dp))
            Surface(
                shape = RoundedCornerShape(8.dp),
                color = if (totalVotes > 0) PrimaryNavy.copy(alpha = 0.05f) else Color(0xFFFFFBEB),
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(8.dp))
                    .clickable { if (totalVotes > 0) isExpandedVotes = !isExpandedVotes }
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            imageVector = if (totalVotes > 0) Icons.Default.FactCheck else Icons.Default.HourglassTop,
                            contentDescription = null,
                            tint = if (totalVotes > 0) PrimaryNavy else AccentAmber,
                            modifier = Modifier.size(15.dp)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        if (totalVotes > 0) {
                            Text(
                                text = "$totalVotes Faculty Votes • ${"%.1f".format(averageRating)} ★ ($approvedCount Approved)",
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Bold,
                                color = PrimaryNavy
                            )
                        } else {
                            Text(
                                text = "Pending Faculty Voting (0 votes cast)",
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Bold,
                                color = AccentAmber
                            )
                        }
                    }
                    if (totalVotes > 0) {
                        Text(
                            text = if (isExpandedVotes) "Hide" else "View Details",
                            fontSize = 10.sp,
                            fontWeight = FontWeight.Bold,
                            color = PrimaryTeal
                        )
                    }
                }
            }

            // Expandable list of prior faculty endorsements
            AnimatedVisibility(visible = isExpandedVotes && totalVotes > 0) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(top = 8.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    votes.forEach { v ->
                        Card(
                            shape = RoundedCornerShape(6.dp),
                            colors = CardDefaults.cardColors(containerColor = Color(0xFFF8FAFC)),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Column(modifier = Modifier.padding(8.dp)) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween
                                ) {
                                    Text(
                                        text = "${v.facultyName} (${v.universityName})",
                                        fontSize = 10.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = PrimaryNavy
                                    )
                                    Row {
                                        for (s in 1..v.feasibilityRating) {
                                            Icon(Icons.Default.Star, contentDescription = null, tint = AccentAmber, modifier = Modifier.size(11.dp))
                                        }
                                    }
                                }
                                Spacer(modifier = Modifier.height(2.dp))
                                Text(
                                    text = "Verdict: ${v.decision.displayName}",
                                    fontSize = 9.sp,
                                    fontWeight = FontWeight.SemiBold,
                                    color = PrimaryTeal
                                )
                                if (v.comment.isNotBlank()) {
                                    Spacer(modifier = Modifier.height(2.dp))
                                    Text(
                                        text = "\"${v.comment}\"",
                                        fontSize = 9.sp,
                                        color = Color.DarkGray
                                    )
                                }
                            }
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(10.dp))

            // Action Buttons: AI Analyze, Vote & Budget
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                // 1. AI Analyzer Button
                OutlinedButton(
                    onClick = onRunAiAnalysis,
                    modifier = Modifier
                        .weight(1f)
                        .height(36.dp)
                        .testTag("ai_analyzer_btn_${challenge.id}"),
                    shape = RoundedCornerShape(8.dp)
                ) {
                    Icon(Icons.Default.AutoAwesome, contentDescription = null, tint = PrimaryTeal, modifier = Modifier.size(14.dp))
                    Spacer(modifier = Modifier.width(4.dp))
                    Text(
                        text = if (aiAnalysis != null) "AI Report" else "AI Analyze",
                        fontSize = 10.sp,
                        fontWeight = FontWeight.Bold,
                        color = PrimaryTeal
                    )
                }

                // 2. AI Assistant Shortcut Button (if provided)
                if (onOpenAiAssistant != null) {
                    OutlinedButton(
                        onClick = onOpenAiAssistant,
                        modifier = Modifier
                            .weight(1f)
                            .height(36.dp)
                            .testTag("ai_assistant_btn_${challenge.id}"),
                        shape = RoundedCornerShape(8.dp),
                        colors = ButtonDefaults.outlinedButtonColors(contentColor = Color(0xFF1E88E5))
                    ) {
                        Icon(Icons.Default.Psychology, contentDescription = null, tint = Color(0xFF1E88E5), modifier = Modifier.size(14.dp))
                        Spacer(modifier = Modifier.width(4.dp))
                        Text("AI Advisor", fontSize = 10.sp, fontWeight = FontWeight.Bold, color = Color(0xFF1E88E5))
                    }
                }

                // 3. Cast Faculty Vote Button
                Button(
                    onClick = onOpenVoteDialog,
                    modifier = Modifier
                        .weight(1f)
                        .height(36.dp)
                        .testTag("cast_vote_btn_${challenge.id}"),
                    shape = RoundedCornerShape(8.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = PrimaryNavy)
                ) {
                    Icon(Icons.Default.Gavel, contentDescription = null, tint = Color.White, modifier = Modifier.size(14.dp))
                    Spacer(modifier = Modifier.width(4.dp))
                    Text("Vote", fontSize = 10.sp, fontWeight = FontWeight.Bold, color = Color.White)
                }

                // 4. Form Project Team
                Button(
                    onClick = onFormTeam,
                    modifier = Modifier
                        .weight(1f)
                        .height(36.dp)
                        .testTag("form_team_btn_${challenge.id}"),
                    shape = RoundedCornerShape(8.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = PrimaryTeal)
                ) {
                    Icon(Icons.Default.Groups, contentDescription = null, tint = Color.White, modifier = Modifier.size(14.dp))
                    Spacer(modifier = Modifier.width(4.dp))
                    Text("Team", fontSize = 10.sp, fontWeight = FontWeight.Bold, color = Color.White)
                }
            }
        }
    }
}
