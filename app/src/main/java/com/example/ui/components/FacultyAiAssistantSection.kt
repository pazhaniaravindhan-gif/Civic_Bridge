package com.example.ui.components

import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.widget.Toast
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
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
import androidx.compose.material.icons.filled.ContentCopy
import androidx.compose.material.icons.filled.Description
import androidx.compose.material.icons.filled.Group
import androidx.compose.material.icons.filled.Psychology
import androidx.compose.material.icons.filled.School
import androidx.compose.material.icons.filled.Send
import androidx.compose.material.icons.filled.Verified
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Divider
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExposedDropdownMenuBox
import androidx.compose.material3.ExposedDropdownMenuDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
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
import com.example.data.entity.ChallengeEntity
import com.example.data.entity.UserEntity
import com.example.service.GeminiAiService
import com.example.ui.theme.AccentAmber
import com.example.ui.theme.AccentSaffron
import com.example.ui.theme.PrimaryNavy
import com.example.ui.theme.PrimaryTeal
import com.example.ui.theme.PriorityLowGreen
import kotlinx.coroutines.launch

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun FacultyAiAssistantSection(
    challenges: List<ChallengeEntity>,
    currentUser: UserEntity?,
    initialSelectedChallengeId: String? = null,
    onNavigateToTeamFormation: (String, String) -> Unit = { _, _ -> }
) {
    val context = LocalContext.current
    val coroutineScope = rememberCoroutineScope()

    var selectedChallenge by remember {
        mutableStateOf(
            if (initialSelectedChallengeId != null) {
                challenges.find { it.id == initialSelectedChallengeId } ?: challenges.firstOrNull()
            } else {
                challenges.firstOrNull()
            }
        )
    }

    var dropdownExpanded by remember { mutableStateOf(false) }
    var facultyQuery by remember { mutableStateOf("") }
    var isGenerating by remember { mutableStateOf(false) }
    var aiResponseText by remember { mutableStateOf<String?>(null) }
    var currentAiActionTitle by remember { mutableStateOf("Faculty Research & Innovation Assistant") }

    val facultyName = currentUser?.name?.ifBlank { "Dr. Alok Verma (Faculty Mentor)" } ?: "Dr. Alok Verma (Faculty Mentor)"
    val universityName = currentUser?.organizationName?.ifBlank { "Birsa Agricultural University" } ?: "Jharkhand Technical University"
    val department = currentUser?.designation?.ifBlank { "Dept. of Innovation & R&D" } ?: "Dept. of Innovation & R&D"

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(bottom = 24.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        // Hero Header Card
        Card(
            shape = RoundedCornerShape(16.dp),
            colors = CardDefaults.cardColors(containerColor = PrimaryNavy),
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(modifier = Modifier.padding(18.dp)) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Surface(
                            shape = CircleShape,
                            color = AccentAmber.copy(alpha = 0.2f),
                            modifier = Modifier.size(40.dp)
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Icon(
                                    Icons.Default.AutoAwesome,
                                    contentDescription = "AI Assistant",
                                    tint = AccentAmber,
                                    modifier = Modifier.size(22.dp)
                                )
                            }
                        }
                        Column {
                            Text(
                                text = "Faculty AI Innovation Co-Pilot",
                                fontSize = 16.sp,
                                fontWeight = FontWeight.Bold,
                                color = Color.White
                            )
                            Text(
                                text = "Powered by Gemini 3.5 Flash • For University Mentors",
                                fontSize = 11.sp,
                                color = AccentAmber
                            )
                        }
                    }

                    Surface(
                        shape = RoundedCornerShape(8.dp),
                        color = PrimaryTeal.copy(alpha = 0.3f)
                    ) {
                        Text(
                            text = "ACTIVE",
                            fontSize = 10.sp,
                            fontWeight = FontWeight.Bold,
                            color = Color.White,
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                        )
                    }
                }

                Spacer(modifier = Modifier.height(12.dp))
                Text(
                    text = "Accelerate grassroots research, automate DST/State grant proposals, generate semester student capstone roadmaps, and calculate hardware BOM budgets tailored to Jharkhand rural challenges.",
                    fontSize = 12.sp,
                    color = Color.White.copy(alpha = 0.85f),
                    lineHeight = 17.sp
                )
            }
        }

        // Context Challenge Selector
        Card(
            shape = RoundedCornerShape(12.dp),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
            elevation = CardDefaults.cardElevation(defaultElevation = 1.dp),
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(modifier = Modifier.padding(14.dp)) {
                Text(
                    text = "Select Grassroots Problem Context",
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Bold,
                    color = PrimaryNavy
                )
                Spacer(modifier = Modifier.height(8.dp))

                ExposedDropdownMenuBox(
                    expanded = dropdownExpanded,
                    onExpandedChange = { dropdownExpanded = !dropdownExpanded },
                    modifier = Modifier.fillMaxWidth()
                ) {
                    OutlinedTextField(
                        value = selectedChallenge?.let { "${it.title} (${it.category.displayName})" } ?: "General University R&D Query",
                        onValueChange = {},
                        readOnly = true,
                        trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = dropdownExpanded) },
                        modifier = Modifier
                            .menuAnchor()
                            .fillMaxWidth()
                            .testTag("faculty_challenge_selector"),
                        textStyle = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.Medium),
                        shape = RoundedCornerShape(10.dp),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = PrimaryTeal,
                            unfocusedBorderColor = Color(0xFFE2E8F0)
                        )
                    )

                    ExposedDropdownMenu(
                        expanded = dropdownExpanded,
                        onDismissRequest = { dropdownExpanded = false }
                    ) {
                        challenges.forEach { ch ->
                            DropdownMenuItem(
                                text = {
                                    Column {
                                        Text(ch.title, fontWeight = FontWeight.Bold, fontSize = 13.sp)
                                        Text("${ch.category.displayName} • ${ch.district}", fontSize = 11.sp, color = Color.Gray)
                                    }
                                },
                                onClick = {
                                    selectedChallenge = ch
                                    dropdownExpanded = false
                                }
                            )
                        }
                    }
                }
            }
        }

        // Quick AI Action Shortcuts
        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Text(
                text = "⚡ Instant AI Faculty Accelerators",
                fontSize = 13.sp,
                fontWeight = FontWeight.Bold,
                color = PrimaryNavy
            )

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                // Grant Proposal Chip
                FacultyActionChip(
                    icon = Icons.Default.Description,
                    title = "Draft Grant Proposal",
                    subtitle = "DST / State Fund",
                    accentColor = Color(0xFF1E88E5),
                    modifier = Modifier.weight(1f),
                    enabled = !isGenerating,
                    onClick = {
                        val ch = selectedChallenge ?: challenges.firstOrNull()
                        if (ch == null) {
                            Toast.makeText(context, "No challenge available", Toast.LENGTH_SHORT).show()
                            return@FacultyActionChip
                        }
                        isGenerating = true
                        currentAiActionTitle = "Grant Proposal: ${ch.title}"
                        coroutineScope.launch {
                            val res = GeminiAiService.generateGrantProposal(
                                challenge = ch,
                                universityName = universityName,
                                facultyName = facultyName,
                                department = department
                            )
                            aiResponseText = res
                            isGenerating = false
                        }
                    }
                )

                // 4-Month Capstone Chip
                FacultyActionChip(
                    icon = Icons.Default.School,
                    title = "Capstone Roadmap",
                    subtitle = "4-Month Sprints",
                    accentColor = Color(0xFF43A047),
                    modifier = Modifier.weight(1f),
                    enabled = !isGenerating,
                    onClick = {
                        val ch = selectedChallenge ?: challenges.firstOrNull()
                        if (ch == null) {
                            Toast.makeText(context, "No challenge available", Toast.LENGTH_SHORT).show()
                            return@FacultyActionChip
                        }
                        isGenerating = true
                        currentAiActionTitle = "Student Capstone Roadmap: ${ch.title}"
                        coroutineScope.launch {
                            val res = GeminiAiService.generateCapstonePlan(
                                challenge = ch,
                                universityName = universityName
                            )
                            aiResponseText = res
                            isGenerating = false
                        }
                    }
                )
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                // Lab BOM Chip
                FacultyActionChip(
                    icon = Icons.Default.Calculate,
                    title = "Itemized Lab BOM",
                    subtitle = "Sensors & Hardware",
                    accentColor = Color(0xFFFB8C00),
                    modifier = Modifier.weight(1f),
                    enabled = !isGenerating,
                    onClick = {
                        val ch = selectedChallenge ?: challenges.firstOrNull()
                        if (ch == null) {
                            Toast.makeText(context, "No challenge available", Toast.LENGTH_SHORT).show()
                            return@FacultyActionChip
                        }
                        isGenerating = true
                        currentAiActionTitle = "Itemized BOM & Hardware Cost: ${ch.title}"
                        coroutineScope.launch {
                            val res = GeminiAiService.generateLabBOM(challenge = ch)
                            aiResponseText = res
                            isGenerating = false
                        }
                    }
                )

                // Team Advice Chip
                FacultyActionChip(
                    icon = Icons.Default.Group,
                    title = "Team Structuring",
                    subtitle = "Multi-Disciplinary",
                    accentColor = Color(0xFF8E24AA),
                    modifier = Modifier.weight(1f),
                    enabled = !isGenerating,
                    onClick = {
                        val ch = selectedChallenge ?: challenges.firstOrNull()
                        if (ch == null) {
                            Toast.makeText(context, "No challenge available", Toast.LENGTH_SHORT).show()
                            return@FacultyActionChip
                        }
                        isGenerating = true
                        currentAiActionTitle = "Interdisciplinary Team Composition: ${ch.title}"
                        coroutineScope.launch {
                            val query = "Recommend optimal student team roles, departmental mix (e.g. CS, Mechanical, Agriculture, Electronics), faculty mentor responsibilities, and skill requirements to build and deploy a prototype for this challenge."
                            val res = GeminiAiService.askFacultyAssistant(
                                query = query,
                                challenge = ch,
                                universityName = universityName,
                                facultyName = facultyName
                            )
                            aiResponseText = res
                            isGenerating = false
                        }
                    }
                )
            }
        }

        // Custom Prompt Text Field
        Card(
            shape = RoundedCornerShape(12.dp),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(modifier = Modifier.padding(14.dp)) {
                Text(
                    text = "Ask Custom AI Advisory Question",
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Bold,
                    color = PrimaryNavy
                )
                Spacer(modifier = Modifier.height(8.dp))

                OutlinedTextField(
                    value = facultyQuery,
                    onValueChange = { facultyQuery = it },
                    placeholder = { Text("e.g. How can we test soil salinity sensors in dusty rural conditions without lab power?", fontSize = 12.sp) },
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("faculty_ai_custom_query_input"),
                    shape = RoundedCornerShape(10.dp),
                    maxLines = 4,
                    minLines = 2,
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = PrimaryTeal,
                        unfocusedBorderColor = Color(0xFFE2E8F0)
                    )
                )

                Spacer(modifier = Modifier.height(10.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.End
                ) {
                    Button(
                        onClick = {
                            if (facultyQuery.isNotBlank()) {
                                isGenerating = true
                                currentAiActionTitle = "Custom Research Advisory"
                                coroutineScope.launch {
                                    val res = GeminiAiService.askFacultyAssistant(
                                        query = facultyQuery,
                                        challenge = selectedChallenge,
                                        universityName = universityName,
                                        facultyName = facultyName
                                    )
                                    aiResponseText = res
                                    isGenerating = false
                                }
                            }
                        },
                        enabled = facultyQuery.isNotBlank() && !isGenerating,
                        shape = RoundedCornerShape(10.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = PrimaryTeal),
                        modifier = Modifier.testTag("submit_faculty_ai_query_btn")
                    ) {
                        if (isGenerating) {
                            CircularProgressIndicator(modifier = Modifier.size(16.dp), color = Color.White, strokeWidth = 2.dp)
                            Spacer(modifier = Modifier.width(6.dp))
                            Text("Consulting Gemini AI...", fontSize = 12.sp)
                        } else {
                            Icon(Icons.Default.Send, contentDescription = null, modifier = Modifier.size(16.dp))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text("Ask Faculty AI", fontSize = 12.sp, fontWeight = FontWeight.Bold)
                        }
                    }
                }
            }
        }

        // Response Card
        if (isGenerating) {
            Card(
                shape = RoundedCornerShape(12.dp),
                colors = CardDefaults.cardColors(containerColor = Color(0xFFF0FDF4)),
                border = androidx.compose.foundation.BorderStroke(1.dp, PriorityLowGreen.copy(alpha = 0.4f)),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(20.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    CircularProgressIndicator(color = PrimaryTeal, modifier = Modifier.size(32.dp))
                    Spacer(modifier = Modifier.height(12.dp))
                    Text(
                        text = "Gemini AI is analyzing research literature, grant frameworks, and project rubrics...",
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Medium,
                        color = PrimaryNavy
                    )
                }
            }
        }

        if (aiResponseText != null) {
            Card(
                shape = RoundedCornerShape(14.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
                border = androidx.compose.foundation.BorderStroke(1.dp, PrimaryTeal.copy(alpha = 0.3f)),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Surface(
                                shape = CircleShape,
                                color = PrimaryTeal.copy(alpha = 0.15f),
                                modifier = Modifier.size(28.dp)
                            ) {
                                Box(contentAlignment = Alignment.Center) {
                                    Icon(
                                        Icons.Default.Verified,
                                        contentDescription = null,
                                        tint = PrimaryTeal,
                                        modifier = Modifier.size(16.dp)
                                    )
                                }
                            }
                            Text(
                                text = currentAiActionTitle,
                                fontSize = 13.sp,
                                fontWeight = FontWeight.Bold,
                                color = PrimaryNavy,
                                maxLines = 1
                            )
                        }

                        IconButton(
                            onClick = {
                                val clipboard = context.getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
                                val clip = ClipData.newPlainText("Faculty AI Advice", aiResponseText)
                                clipboard.setPrimaryClip(clip)
                                Toast.makeText(context, "Copied to clipboard!", Toast.LENGTH_SHORT).show()
                            },
                            modifier = Modifier.size(32.dp).testTag("copy_faculty_ai_advice_btn")
                        ) {
                            Icon(Icons.Default.ContentCopy, contentDescription = "Copy", tint = PrimaryTeal, modifier = Modifier.size(18.dp))
                        }
                    }

                    Spacer(modifier = Modifier.height(10.dp))
                    Divider(color = Color(0xFFE2E8F0))
                    Spacer(modifier = Modifier.height(12.dp))

                    Surface(
                        shape = RoundedCornerShape(8.dp),
                        color = Color(0xFFF8FAFC),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text(
                            text = aiResponseText ?: "",
                            fontSize = 12.sp,
                            color = Color(0xFF1E293B),
                            lineHeight = 18.sp,
                            modifier = Modifier.padding(12.dp)
                        )
                    }

                    if (selectedChallenge != null) {
                        Spacer(modifier = Modifier.height(12.dp))
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Button(
                                onClick = {
                                    selectedChallenge?.let { ch ->
                                        onNavigateToTeamFormation(ch.id, currentUser?.organizationName ?: "uni-bau-002")
                                    }
                                },
                                shape = RoundedCornerShape(8.dp),
                                colors = ButtonDefaults.buttonColors(containerColor = PrimaryTeal),
                                modifier = Modifier.weight(1f)
                            ) {
                                Icon(Icons.Default.Group, contentDescription = null, modifier = Modifier.size(16.dp))
                                Spacer(modifier = Modifier.width(6.dp))
                                Text("Form Student Team", fontSize = 11.sp, fontWeight = FontWeight.Bold)
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun FacultyActionChip(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    title: String,
    subtitle: String,
    accentColor: Color,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    onClick: () -> Unit
) {
    Surface(
        shape = RoundedCornerShape(12.dp),
        color = MaterialTheme.colorScheme.surface,
        border = androidx.compose.foundation.BorderStroke(1.dp, accentColor.copy(alpha = 0.25f)),
        shadowElevation = 1.dp,
        modifier = modifier
            .clip(RoundedCornerShape(12.dp))
            .clickable(enabled = enabled) { onClick() }
    ) {
        Row(
            modifier = Modifier.padding(12.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Surface(
                shape = CircleShape,
                color = accentColor.copy(alpha = 0.12f),
                modifier = Modifier.size(36.dp)
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Icon(icon, contentDescription = null, tint = accentColor, modifier = Modifier.size(20.dp))
                }
            }
            Column {
                Text(title, fontSize = 12.sp, fontWeight = FontWeight.Bold, color = PrimaryNavy, maxLines = 1)
                Text(subtitle, fontSize = 10.sp, color = Color.Gray, maxLines = 1)
            }
        }
    }
}
