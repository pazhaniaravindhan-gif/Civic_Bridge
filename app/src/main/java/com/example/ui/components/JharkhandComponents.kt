package com.example.ui.components

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.Lightbulb
import androidx.compose.material.icons.filled.Notifications
import androidx.compose.material.icons.filled.OfflinePin
import androidx.compose.material.icons.filled.RadioButtonUnchecked
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.SwapHoriz
import androidx.compose.material.icons.filled.Translate
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material.icons.filled.WifiOff
import androidx.compose.material3.Badge
import androidx.compose.material3.BadgedBox
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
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
import com.example.data.entity.UserEntity
import com.example.data.model.AppLanguage
import com.example.data.model.ChallengeCategory
import com.example.data.model.ChallengeStatus
import com.example.data.model.PriorityLevel
import com.example.data.model.Role
import com.example.ui.theme.AccentAmber
import com.example.ui.theme.AccentSaffron
import com.example.ui.theme.PrimaryNavy
import com.example.ui.theme.PrimaryTeal
import com.example.ui.theme.PriorityCriticalBg
import com.example.ui.theme.PriorityCriticalRed
import com.example.ui.theme.PriorityHighBg
import com.example.ui.theme.PriorityHighOrange
import com.example.ui.theme.PriorityLowBg
import com.example.ui.theme.PriorityLowGreen
import com.example.ui.theme.PriorityMediumBg
import com.example.ui.theme.PriorityMediumYellow
import com.example.ui.theme.SecondaryContainer

@Composable
fun JharkhandAppHeader(
    currentUser: UserEntity?,
    currentLanguage: AppLanguage,
    isOffline: Boolean,
    unreadCount: Int,
    onToggleLanguage: () -> Unit,
    onRoleSwitched: (Role) -> Unit,
    onNotificationsClicked: () -> Unit,
    onOfflineBannerClicked: () -> Unit,
    modifier: Modifier = Modifier
) {
    var showRoleMenu by remember { mutableStateOf(false) }

    Column(
        modifier = modifier
            .fillMaxWidth()
            .background(PrimaryTeal)
            .padding(horizontal = 16.dp, vertical = 10.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            // App Branding & State of Jharkhand Badge
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.weight(1f)
            ) {
                Surface(
                    shape = RoundedCornerShape(10.dp),
                    color = AccentSaffron,
                    modifier = Modifier.size(38.dp)
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Icon(
                            imageVector = Icons.Default.Lightbulb,
                            contentDescription = "Civic Bridge",
                            tint = Color.White,
                            modifier = Modifier.size(24.dp)
                        )
                    }
                }
                Spacer(modifier = Modifier.width(10.dp))
                Column {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text(
                            text = if (currentLanguage == AppLanguage.HINDI) "सिविक ब्रिज" else "Civic Bridge",
                            style = MaterialTheme.typography.titleMedium,
                            color = Color.White,
                            fontWeight = FontWeight.Bold
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Surface(
                            shape = RoundedCornerShape(4.dp),
                            color = AccentAmber.copy(alpha = 0.25f),
                            modifier = Modifier.padding(1.dp)
                        ) {
                            Text(
                                text = "GOV.JH",
                                color = AccentAmber,
                                fontSize = 9.sp,
                                fontWeight = FontWeight.ExtraBold,
                                modifier = Modifier.padding(horizontal = 4.dp, vertical = 1.dp)
                            )
                        }
                    }
                    Text(
                        text = if (currentLanguage == AppLanguage.HINDI) "सामाजिक नवाचार एवं समस्या समाधान मंच" else "Societal Problem-Solving Platform",
                        style = MaterialTheme.typography.bodySmall,
                        color = Color.White.copy(alpha = 0.85f),
                        fontSize = 11.sp
                    )
                }
            }

            // Action controls: Language toggle, Notifications, Role Switcher
            Row(verticalAlignment = Alignment.CenterVertically) {
                // Language toggle button
                Surface(
                    shape = RoundedCornerShape(16.dp),
                    color = Color.White.copy(alpha = 0.15f),
                    modifier = Modifier
                        .clickable { onToggleLanguage() }
                        .padding(end = 6.dp)
                        .testTag("lang_toggle")
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            imageVector = Icons.Default.Translate,
                            contentDescription = "Change Language",
                            tint = Color.White,
                            modifier = Modifier.size(14.dp)
                        )
                        Spacer(modifier = Modifier.width(4.dp))
                        Text(
                            text = if (currentLanguage == AppLanguage.ENGLISH) "हिन्दी" else "ENG",
                            color = Color.White,
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }

                // Notification icon with badge
                IconButton(
                    onClick = onNotificationsClicked,
                    modifier = Modifier.size(36.dp).testTag("notif_button")
                ) {
                    BadgedBox(
                        badge = {
                            if (unreadCount > 0) {
                                Badge(
                                    containerColor = AccentSaffron,
                                    contentColor = Color.White
                                ) {
                                    Text(unreadCount.toString(), fontSize = 9.sp)
                                }
                            }
                        }
                    ) {
                        Icon(
                            imageVector = Icons.Default.Notifications,
                            contentDescription = "Notifications",
                            tint = Color.White,
                            modifier = Modifier.size(22.dp)
                        )
                    }
                }

                // Quick Role Switcher Pill
                Box {
                    Surface(
                        shape = RoundedCornerShape(16.dp),
                        color = AccentAmber,
                        modifier = Modifier
                            .clickable { showRoleMenu = true }
                            .padding(start = 4.dp)
                            .testTag("role_switcher_button")
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(
                                imageVector = Icons.Default.SwapHoriz,
                                contentDescription = "Switch Role",
                                tint = PrimaryNavy,
                                modifier = Modifier.size(14.dp)
                            )
                            Spacer(modifier = Modifier.width(4.dp))
                            Text(
                                text = currentUser?.role?.displayName?.take(10) ?: "Citizen",
                                color = PrimaryNavy,
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }

                    DropdownMenu(
                        expanded = showRoleMenu,
                        onDismissRequest = { showRoleMenu = false }
                    ) {
                        Text(
                            text = "SWITCH DEMO ROLE",
                            fontSize = 10.sp,
                            fontWeight = FontWeight.Bold,
                            color = Color.Gray,
                            modifier = Modifier.padding(horizontal = 16.dp, vertical = 6.dp)
                        )
                        DropdownMenuItem(
                            text = { Text("Citizen (Sunita Devi)") },
                            onClick = {
                                onRoleSwitched(Role.CITIZEN)
                                showRoleMenu = false
                            }
                        )
                        DropdownMenuItem(
                            text = { Text("University Faculty (Dr. Alok Verma)") },
                            onClick = {
                                onRoleSwitched(Role.FACULTY_MENTOR)
                                showRoleMenu = false
                            }
                        )
                        DropdownMenuItem(
                            text = { Text("Student Innovator (Anjali Kumari)") },
                            onClick = {
                                onRoleSwitched(Role.STUDENT)
                                showRoleMenu = false
                            }
                        )
                        DropdownMenuItem(
                            text = { Text("Industry & CSR Admin (Vikram Singhania - Tata Steel)") },
                            onClick = {
                                onRoleSwitched(Role.INDUSTRY_ADMIN)
                                showRoleMenu = false
                            }
                        )
                        DropdownMenuItem(
                            text = { Text("Platform Admin / Gov (Rameshwar Prasad, IAS)") },
                            onClick = {
                                onRoleSwitched(Role.PLATFORM_ADMIN)
                                showRoleMenu = false
                            }
                        )
                    }
                }
            }
        }

        // Offline / Draft Sync Status Banner
        AnimatedVisibility(visible = isOffline) {
            Surface(
                shape = RoundedCornerShape(8.dp),
                color = AccentAmber.copy(alpha = 0.95f),
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = 8.dp)
                    .clickable { onOfflineBannerClicked() }
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            imageVector = Icons.Default.WifiOff,
                            contentDescription = "Offline Mode",
                            tint = PrimaryNavy,
                            modifier = Modifier.size(16.dp)
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = "Offline Mode Active • Drafts will sync on reconnect",
                            color = PrimaryNavy,
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Medium
                        )
                    }
                    Text(
                        text = "View Queue",
                        color = PrimaryNavy,
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold
                    )
                }
            }
        }
    }
}

@Composable
fun PriorityBadge(
    priority: PriorityLevel,
    score: Int? = null,
    modifier: Modifier = Modifier
) {
    val (bg, text, label) = when (priority) {
        PriorityLevel.CRITICAL -> Triple(PriorityCriticalBg, PriorityCriticalRed, "CRITICAL")
        PriorityLevel.HIGH -> Triple(PriorityHighBg, PriorityHighOrange, "HIGH")
        PriorityLevel.MEDIUM -> Triple(PriorityMediumBg, PriorityMediumYellow, "MEDIUM")
        PriorityLevel.LOW -> Triple(PriorityLowBg, PriorityLowGreen, "LOW")
    }

    Surface(
        shape = RoundedCornerShape(6.dp),
        color = bg,
        modifier = modifier
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(6.dp)
                    .clip(CircleShape)
                    .background(text)
            )
            Spacer(modifier = Modifier.width(5.dp))
            Text(
                text = if (score != null) "$label ($score/100)" else label,
                color = text,
                fontSize = 11.sp,
                fontWeight = FontWeight.Bold
            )
        }
    }
}

@Composable
fun StatusBadge(
    status: ChallengeStatus,
    modifier: Modifier = Modifier
) {
    val (color, label) = when (status) {
        ChallengeStatus.REPORTED -> Color(0xFF546E7A) to "Reported"
        ChallengeStatus.UNDER_REVIEW -> Color(0xFFF57C00) to "Under Review"
        ChallengeStatus.VALIDATED -> Color(0xFF0288D1) to "Validated"
        ChallengeStatus.UNIVERSITY_ASSIGNED -> Color(0xFF7B1FA2) to "University Assigned"
        ChallengeStatus.SOLUTION_DEVELOPMENT -> Color(0xFFE65100) to "Solution Development"
        ChallengeStatus.PROTOTYPE -> Color(0xFF00897B) to "Prototype Ready"
        ChallengeStatus.PILOT -> Color(0xFF43A047) to "Field Pilot"
        ChallengeStatus.IMPLEMENTED -> Color(0xFF2E7D32) to "Implemented"
        ChallengeStatus.IMPACT_VERIFIED -> Color(0xFF004D40) to "Impact Verified"
        else -> Color(0xFF546E7A) to status.displayName
    }

    Surface(
        shape = RoundedCornerShape(6.dp),
        color = color.copy(alpha = 0.12f),
        modifier = modifier
    ) {
        Text(
            text = label,
            color = color,
            fontSize = 11.sp,
            fontWeight = FontWeight.SemiBold,
            modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
        )
    }
}

@Composable
fun StatusBadge(
    statusText: String,
    modifier: Modifier = Modifier
) {
    Surface(
        shape = RoundedCornerShape(6.dp),
        color = PrimaryTeal.copy(alpha = 0.12f),
        modifier = modifier
    ) {
        Text(
            text = statusText,
            color = PrimaryTeal,
            fontSize = 11.sp,
            fontWeight = FontWeight.SemiBold,
            modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
        )
    }
}

@Composable
fun StatusStepper(
    currentStatus: ChallengeStatus,
    modifier: Modifier = Modifier
) {
    val allSteps = ChallengeStatus.values()
    val scrollState = rememberScrollState()

    Column(modifier = modifier.fillMaxWidth()) {
        Text(
            text = "LIFECYCLE PROGRESS (${currentStatus.stepOrder}/9)",
            style = MaterialTheme.typography.labelSmall,
            fontWeight = FontWeight.Bold,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
        Spacer(modifier = Modifier.height(8.dp))
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .horizontalScroll(scrollState)
                .padding(vertical = 4.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            allSteps.forEachIndexed { index, step ->
                val isCompleted = step.stepOrder < currentStatus.stepOrder
                val isCurrent = step == currentStatus
                val isUpcoming = step.stepOrder > currentStatus.stepOrder

                val stepColor = when {
                    isCompleted -> PrimaryTeal
                    isCurrent -> AccentSaffron
                    else -> Color.LightGray
                }

                Row(verticalAlignment = Alignment.CenterVertically) {
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        modifier = Modifier.width(84.dp)
                    ) {
                        Surface(
                            shape = CircleShape,
                            color = if (isCurrent) AccentSaffron else if (isCompleted) PrimaryTeal else Color(0xFFE2E8F0),
                            modifier = Modifier.size(26.dp)
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                if (isCompleted) {
                                    Icon(
                                        imageVector = Icons.Default.CheckCircle,
                                        contentDescription = "Completed",
                                        tint = Color.White,
                                        modifier = Modifier.size(16.dp)
                                    )
                                } else {
                                    Text(
                                        text = "${step.stepOrder}",
                                        color = if (isCurrent) Color.White else Color.DarkGray,
                                        fontSize = 11.sp,
                                        fontWeight = FontWeight.Bold
                                    )
                                }
                            }
                        }
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = step.displayName,
                            fontSize = 9.sp,
                            fontWeight = if (isCurrent) FontWeight.Bold else FontWeight.Normal,
                            color = if (isCurrent) AccentSaffron else if (isCompleted) PrimaryTeal else Color.Gray,
                            maxLines = 2,
                            lineHeight = 11.sp,
                            textAlign = androidx.compose.ui.text.style.TextAlign.Center
                        )
                    }

                    if (index < allSteps.size - 1) {
                        Box(
                            modifier = Modifier
                                .width(20.dp)
                                .height(2.dp)
                                .background(if (step.stepOrder < currentStatus.stepOrder) PrimaryTeal else Color(0xFFE2E8F0))
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun AiSuggestionCard(
    suggestions: String,
    modifier: Modifier = Modifier
) {
    Card(
        shape = RoundedCornerShape(12.dp),
        colors = CardDefaults.cardColors(containerColor = SecondaryContainer.copy(alpha = 0.5f)),
        modifier = modifier
            .fillMaxWidth()
            .border(1.dp, PrimaryTeal.copy(alpha = 0.2f), RoundedCornerShape(12.dp))
    ) {
        Column(modifier = Modifier.padding(14.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Surface(
                    shape = RoundedCornerShape(6.dp),
                    color = PrimaryTeal,
                    modifier = Modifier.size(24.dp)
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Icon(
                            imageVector = Icons.Default.Lightbulb,
                            contentDescription = null,
                            tint = Color.White,
                            modifier = Modifier.size(16.dp)
                        )
                    }
                }
                Spacer(modifier = Modifier.width(8.dp))
                Column {
                    Text(
                        text = "AI-Generated Solution Suggestions",
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.Bold,
                        color = PrimaryTeal
                    )
                    Text(
                        text = "AI-generated suggestions — expert validation required.",
                        style = MaterialTheme.typography.labelSmall,
                        color = AccentSaffron,
                        fontWeight = FontWeight.SemiBold
                    )
                }
            }
            Spacer(modifier = Modifier.height(10.dp))
            Text(
                text = suggestions.ifEmpty { "• Formulate localized engineering prototype with university partner.\n• Test in Panchayat with community focus groups." },
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurface,
                lineHeight = 19.sp
            )
        }
    }
}

@Composable
fun DuplicateWarningCard(
    duplicateReason: String,
    onDismiss: () -> Unit,
    modifier: Modifier = Modifier
) {
    Card(
        shape = RoundedCornerShape(12.dp),
        colors = CardDefaults.cardColors(containerColor = PriorityHighBg),
        modifier = modifier
            .fillMaxWidth()
            .border(1.dp, PriorityHighOrange.copy(alpha = 0.3f), RoundedCornerShape(12.dp))
    ) {
        Row(
            modifier = Modifier.padding(12.dp),
            verticalAlignment = Alignment.Top
        ) {
            Icon(
                imageVector = Icons.Default.Warning,
                contentDescription = "Duplicate Warning",
                tint = PriorityHighOrange,
                modifier = Modifier.size(22.dp)
            )
            Spacer(modifier = Modifier.width(10.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = "Similar Grassroots Problem Detected",
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.Bold,
                    color = PriorityHighOrange
                )
                Spacer(modifier = Modifier.height(3.dp))
                Text(
                    text = duplicateReason,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurface
                )
            }
            IconButton(onClick = onDismiss, modifier = Modifier.size(24.dp)) {
                Icon(
                    imageVector = Icons.Default.Info,
                    contentDescription = "Dismiss",
                    tint = Color.Gray,
                    modifier = Modifier.size(16.dp)
                )
            }
        }
    }
}
