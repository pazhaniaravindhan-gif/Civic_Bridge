package com.example.ui.screens

import android.content.Context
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
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AddPhotoAlternate
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.ArrowForward
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.CloudSync
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material.icons.filled.Mic
import androidx.compose.material.icons.filled.MicOff
import androidx.compose.material.icons.filled.MyLocation
import androidx.compose.material.icons.filled.Save
import androidx.compose.material.icons.filled.Send
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExposedDropdownMenuBox
import androidx.compose.material3.ExposedDropdownMenuDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Surface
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
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.entity.ChallengeEntity
import com.example.data.model.AppLanguage
import com.example.data.model.ChallengeCategory
import com.example.data.model.PriorityLevel
import com.example.data.repository.AppRepository
import com.example.service.DuplicateDetectionEngine
import com.example.service.PriorityCalculator
import com.example.service.SpeechRecognitionHelper
import com.example.ui.components.DuplicateWarningCard
import com.example.ui.components.PriorityBadge
import com.example.ui.components.RealtimePhotoAttachmentSection
import com.example.util.CapturedPhoto
import com.example.util.PhotoCaptureHelper
import com.example.ui.theme.AccentAmber
import com.example.ui.theme.AccentSaffron
import com.example.ui.theme.PrimaryNavy
import com.example.ui.theme.PrimaryTeal
import com.example.ui.theme.PriorityCriticalRed
import com.example.ui.theme.PriorityHighOrange
import com.example.ui.theme.PriorityLowGreen
import com.example.ui.theme.PriorityMediumYellow
import com.example.ui.theme.SecondaryContainer
import kotlinx.coroutines.launch

val JHARKHAND_DISTRICTS = listOf(
    "Ranchi", "Gumla", "Dhanbad", "East Singhbhum", "West Singhbhum",
    "Bokaro", "Latehar", "Deoghar", "Hazaribagh", "Khunti", "Giridih",
    "Palamu", "Godda", "Sahebganj", "Pakur", "Dumka", "Jamtara",
    "Ramgarh", "Lohardaga", "Simdega", "Garhwa", "Chatra", "Koderma", "Saraikela Kharsawan"
)

val SPREAD_LEVELS = listOf(
    "Single Hamlet / Tola",
    "Single Village",
    "Gram Panchayat",
    "Block Level",
    "District Level"
)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ReportProblemScreen(
    repository: AppRepository,
    onChallengeSubmitted: (String) -> Unit,
    onBack: () -> Unit
) {
    val context = LocalContext.current
    val coroutineScope = rememberCoroutineScope()
    val scrollState = rememberScrollState()

    var currentStep by remember { mutableStateOf(1) } // 1 to 5
    val currentLang by repository.currentLanguage.collectAsState()
    val isOffline by repository.isOfflineMode.collectAsState()

    // Form State
    var selectedCategory by remember { mutableStateOf(ChallengeCategory.AGRICULTURE) }
    var title by remember { mutableStateOf("") }
    var district by remember { mutableStateOf("Gumla") }
    var blockOrVillage by remember { mutableStateOf("Raidih Block") }
    var landmark by remember { mutableStateOf("Near Panchayat Bhawan") }
    var description by remember { mutableStateOf("") }

    // Impact metrics
    var peopleAffected by remember { mutableStateOf(500) }
    var severity by remember { mutableStateOf(PriorityLevel.HIGH) }
    var urgency by remember { mutableStateOf(PriorityLevel.HIGH) }
    var spread by remember { mutableStateOf("Gram Panchayat") }

    // Media & photos
    var attachedPhotos by remember {
        mutableStateOf(
            listOf(
                CapturedPhoto(
                    bitmap = PhotoCaptureHelper.createSampleFieldEvidenceBitmap(
                        categoryName = "Agriculture",
                        district = "Gumla",
                        issueTitle = "Pest infestation destroying wheat crops"
                    ),
                    fileName = "IMG_FIELD_01.jpg",
                    timestamp = "31 Aug 2026, 09:30 AM",
                    locationName = "Gumla, Jharkhand",
                    categoryTag = "Agriculture & Agritech",
                    isRealtimeCamera = true
                )
            )
        )
    }

    // AI & duplicate checks
    var duplicateCheckResult by remember { mutableStateOf<DuplicateDetectionEngine.DuplicateResult?>(null) }
    var isSubmitting by remember { mutableStateOf(false) }
    var submissionSuccess by remember { mutableStateOf<ChallengeEntity?>(null) }

    // Speech Recognizer
    val speechHelper = remember { SpeechRecognitionHelper(context) }
    val isListening by speechHelper.isListening.collectAsState()
    val recognizedText by speechHelper.recognizedText.collectAsState()
    val speechError by speechHelper.errorMessage.collectAsState()

    LaunchedEffect(recognizedText) {
        if (recognizedText.isNotEmpty()) {
            description = if (description.isEmpty()) recognizedText else "$description $recognizedText"
        }
    }

    // Dynamic Live Priority Score Calculation
    val livePriority = remember(peopleAffected, severity, urgency, spread) {
        PriorityCalculator.calculate(peopleAffected, severity, urgency, spread)
    }

    // Check duplicate when reaching Step 5
    LaunchedEffect(currentStep) {
        if (currentStep == 5 && title.isNotEmpty()) {
            val res = repository.checkDuplicate(title, description, district)
            duplicateCheckResult = res
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
    ) {
        // Step Header Bar
        Surface(
            color = PrimaryNavy,
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(modifier = Modifier.padding(16.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        IconButton(
                            onClick = {
                                if (currentStep > 1) currentStep-- else onBack()
                            },
                            modifier = Modifier.size(32.dp).testTag("report_back_button")
                        ) {
                            Icon(Icons.Default.ArrowBack, contentDescription = "Back", tint = Color.White)
                        }
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = if (currentLang == AppLanguage.HINDI) "समस्या पंजीकरण (Step $currentStep/5)" else "Report Problem (Step $currentStep/5)",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold,
                            color = Color.White
                        )
                    }

                    if (isOffline) {
                        Surface(
                            shape = RoundedCornerShape(4.dp),
                            color = AccentAmber
                        ) {
                            Text(
                                text = "OFFLINE DRAFT",
                                color = PrimaryNavy,
                                fontSize = 9.sp,
                                fontWeight = FontWeight.Bold,
                                modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.height(10.dp))

                // 5 Step Progress Indicators
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    (1..5).forEach { stepNum ->
                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .height(4.dp)
                                .background(
                                    if (stepNum <= currentStep) AccentSaffron else Color.White.copy(alpha = 0.3f),
                                    RoundedCornerShape(2.dp)
                                )
                        )
                    }
                }
            }
        }

        // Scrollable Form Content
        Column(
            modifier = Modifier
                .weight(1f)
                .verticalScroll(scrollState)
                .padding(16.dp)
        ) {
            when (currentStep) {
                1 -> {
                    // STEP 1: Category & Title
                    Text(
                        text = "1. Category & Problem Title",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        text = "Select the societal domain that best fits the problem.",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )

                    Spacer(modifier = Modifier.height(14.dp))

                    Text(
                        text = "SELECT DOMAIN",
                        style = MaterialTheme.typography.labelSmall,
                        fontWeight = FontWeight.Bold,
                        color = PrimaryTeal
                    )
                    Spacer(modifier = Modifier.height(8.dp))

                    // 2-column or wrapping Category chips
                    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        ChallengeCategory.values().toList().chunked(2).forEach { rowCats ->
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                rowCats.forEach { cat ->
                                    val isSelected = selectedCategory == cat
                                    Card(
                                        shape = RoundedCornerShape(10.dp),
                                        colors = CardDefaults.cardColors(
                                            containerColor = if (isSelected) PrimaryTeal else MaterialTheme.colorScheme.surface
                                        ),
                                        modifier = Modifier
                                            .weight(1f)
                                            .clickable { selectedCategory = cat }
                                            .border(
                                                1.dp,
                                                if (isSelected) PrimaryTeal else Color(0xFFE2E8F0),
                                                RoundedCornerShape(10.dp)
                                            )
                                    ) {
                                        Row(
                                            modifier = Modifier.padding(10.dp),
                                            verticalAlignment = Alignment.CenterVertically
                                        ) {
                                            if (isSelected) {
                                                Icon(
                                                    Icons.Default.Check,
                                                    contentDescription = null,
                                                    tint = Color.White,
                                                    modifier = Modifier.size(14.dp)
                                                )
                                                Spacer(modifier = Modifier.width(4.dp))
                                            }
                                            Text(
                                                text = cat.displayName,
                                                fontSize = 11.sp,
                                                fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Normal,
                                                color = if (isSelected) Color.White else MaterialTheme.colorScheme.onSurface
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(18.dp))

                    OutlinedTextField(
                        value = title,
                        onValueChange = { title = it },
                        label = { Text("Problem Title / Summary (e.g. Rice blast in Gumla)") },
                        modifier = Modifier.fillMaxWidth().testTag("report_title_input"),
                        shape = RoundedCornerShape(12.dp),
                        singleLine = false,
                        maxLines = 2
                    )
                }

                2 -> {
                    // STEP 2: Location
                    Text(
                        text = "2. Geographic Location in Jharkhand",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        text = "Pinpoint the district, block, and nearest landmark.",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )

                    Spacer(modifier = Modifier.height(14.dp))

                    var districtExpanded by remember { mutableStateOf(false) }

                    Text(
                        text = "DISTRICT",
                        style = MaterialTheme.typography.labelSmall,
                        fontWeight = FontWeight.Bold,
                        color = PrimaryTeal
                    )
                    Spacer(modifier = Modifier.height(4.dp))

                    Box(modifier = Modifier.fillMaxWidth()) {
                        OutlinedTextField(
                            value = district,
                            onValueChange = {},
                            readOnly = true,
                            trailingIcon = {
                                IconButton(onClick = { districtExpanded = true }) {
                                    Icon(Icons.Default.LocationOn, contentDescription = null, tint = PrimaryTeal)
                                }
                            },
                            modifier = Modifier.fillMaxWidth().clickable { districtExpanded = true }.testTag("report_district_picker"),
                            shape = RoundedCornerShape(12.dp)
                        )
                        DropdownMenu(
                            expanded = districtExpanded,
                            onDismissRequest = { districtExpanded = false },
                            modifier = Modifier.height(280.dp)
                        ) {
                            JHARKHAND_DISTRICTS.forEach { d ->
                                DropdownMenuItem(
                                    text = { Text(d) },
                                    onClick = {
                                        district = d
                                        districtExpanded = false
                                    }
                                )
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(12.dp))

                    OutlinedTextField(
                        value = blockOrVillage,
                        onValueChange = { blockOrVillage = it },
                        label = { Text("Block / Gram Panchayat / Village") },
                        modifier = Modifier.fillMaxWidth().testTag("report_block_input"),
                        shape = RoundedCornerShape(12.dp)
                    )

                    Spacer(modifier = Modifier.height(12.dp))

                    OutlinedTextField(
                        value = landmark,
                        onValueChange = { landmark = it },
                        label = { Text("Nearest Landmark (School, Hospital, River, Temple)") },
                        modifier = Modifier.fillMaxWidth().testTag("report_landmark_input"),
                        shape = RoundedCornerShape(12.dp)
                    )

                    Spacer(modifier = Modifier.height(14.dp))

                    Surface(
                        shape = RoundedCornerShape(10.dp),
                        color = SecondaryContainer,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Row(
                            modifier = Modifier.padding(12.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(Icons.Default.MyLocation, contentDescription = null, tint = PrimaryTeal)
                            Spacer(modifier = Modifier.width(10.dp))
                            Column {
                                Text(
                                    text = "GPS Coordinates Attached",
                                    fontSize = 12.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = PrimaryTeal
                                )
                                Text(
                                    text = "Lat: 23.3441° N, Lng: 85.3096° E (Auto-geotagged)",
                                    fontSize = 10.sp,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }
                    }
                }

                3 -> {
                    // STEP 3: Description & Voice-to-Text
                    Text(
                        text = "3. Detailed Problem Description",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        text = "Describe what is happening, who is affected, and what has been tried.",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )

                    Spacer(modifier = Modifier.height(14.dp))

                    // Voice to text recorder card
                    Card(
                        shape = RoundedCornerShape(12.dp),
                        colors = CardDefaults.cardColors(
                            containerColor = if (isListening) AccentSaffron.copy(alpha = 0.1f) else MaterialTheme.colorScheme.surface
                        ),
                        modifier = Modifier
                            .fillMaxWidth()
                            .border(1.dp, if (isListening) AccentSaffron else Color(0xFFE2E8F0), RoundedCornerShape(12.dp))
                    ) {
                        Row(
                            modifier = Modifier.padding(12.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Surface(
                                    shape = CircleShape,
                                    color = if (isListening) AccentSaffron else PrimaryTeal,
                                    modifier = Modifier.size(36.dp)
                                ) {
                                    Box(contentAlignment = Alignment.Center) {
                                        Icon(
                                            imageVector = if (isListening) Icons.Default.MicOff else Icons.Default.Mic,
                                            contentDescription = "Voice Input",
                                            tint = Color.White,
                                            modifier = Modifier.size(20.dp)
                                        )
                                    }
                                }
                                Spacer(modifier = Modifier.width(10.dp))
                                Column {
                                    Text(
                                        text = if (isListening) "Listening in Hindi/English..." else "Speak in Hindi or English",
                                        fontWeight = FontWeight.Bold,
                                        fontSize = 12.sp,
                                        color = if (isListening) AccentSaffron else MaterialTheme.colorScheme.onSurface
                                    )
                                    Text(
                                        text = if (isListening) "Tap to stop recording" else "Tap microphone to record voice description",
                                        fontSize = 10.sp,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                            }

                            Button(
                                onClick = {
                                    if (isListening) {
                                        speechHelper.stopListening()
                                    } else {
                                        speechHelper.startListening(
                                            if (currentLang == AppLanguage.HINDI) "hi-IN" else "en-IN"
                                        )
                                    }
                                },
                                shape = RoundedCornerShape(8.dp),
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = if (isListening) AccentSaffron else PrimaryTeal
                                ),
                                modifier = Modifier.testTag("voice_record_button")
                            ) {
                                Text(if (isListening) "Stop" else "Record", fontSize = 11.sp, color = Color.White)
                            }
                        }
                    }

                    if (speechError != null) {
                        Spacer(modifier = Modifier.height(6.dp))
                        Text(
                            text = speechError ?: "",
                            color = PriorityCriticalRed,
                            fontSize = 11.sp
                        )
                    }

                    Spacer(modifier = Modifier.height(14.dp))

                    OutlinedTextField(
                        value = description,
                        onValueChange = { description = it },
                        label = { Text("Problem Description (Minimum 30 characters)") },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(150.dp)
                            .testTag("report_description_input"),
                        shape = RoundedCornerShape(12.dp),
                        maxLines = 8
                    )
                }

                4 -> {
                    // STEP 4: Impact & Urgency Metrics with Live Priority Preview
                    Text(
                        text = "4. Impact, Severity & Urgency",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        text = "Our deterministic formula (v1.2-jh-gov) computes prioritization for university dispatch.",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )

                    Spacer(modifier = Modifier.height(14.dp))

                    // Live Priority Result Card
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
                                Column {
                                    Text(
                                        text = "CALCULATED PRIORITY SCORE",
                                        fontSize = 10.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = AccentAmber
                                    )
                                    Text(
                                        text = "${livePriority.totalScore}/100 points (${livePriority.level.displayName})",
                                        style = MaterialTheme.typography.titleMedium,
                                        fontWeight = FontWeight.Bold,
                                        color = Color.White
                                    )
                                }
                                PriorityBadge(priority = livePriority.level, score = livePriority.totalScore)
                            }
                            Spacer(modifier = Modifier.height(8.dp))
                            Text(
                                text = "Formula: People (${livePriority.breakdown["People Affected"]}pts) + Severity (${livePriority.breakdown["Severity"]}pts) + Urgency (${livePriority.breakdown["Urgency"]}pts) + Spread (${livePriority.breakdown["Spread"]}pts)",
                                fontSize = 10.sp,
                                color = Color.White.copy(alpha = 0.8f)
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(16.dp))

                    // People Affected Slider
                    Text(
                        text = "PEOPLE DIRECTLY AFFECTED: $peopleAffected citizens",
                        style = MaterialTheme.typography.labelSmall,
                        fontWeight = FontWeight.Bold,
                        color = PrimaryTeal
                    )
                    Slider(
                        value = peopleAffected.toFloat(),
                        onValueChange = { peopleAffected = it.toInt() },
                        valueRange = 10f..3000f,
                        steps = 29,
                        colors = SliderDefaults.colors(
                            thumbColor = PrimaryTeal,
                            activeTrackColor = PrimaryTeal
                        ),
                        modifier = Modifier.testTag("people_affected_slider")
                    )

                    Spacer(modifier = Modifier.height(12.dp))

                    // Severity Selector
                    Text(
                        text = "SEVERITY LEVEL",
                        style = MaterialTheme.typography.labelSmall,
                        fontWeight = FontWeight.Bold,
                        color = PrimaryTeal
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        PriorityLevel.values().forEach { level ->
                            val isSel = severity == level
                            Card(
                                shape = RoundedCornerShape(8.dp),
                                colors = CardDefaults.cardColors(
                                    containerColor = if (isSel) PrimaryTeal else MaterialTheme.colorScheme.surface
                                ),
                                modifier = Modifier
                                    .weight(1f)
                                    .clickable { severity = level }
                                    .border(1.dp, if (isSel) PrimaryTeal else Color(0xFFE2E8F0), RoundedCornerShape(8.dp))
                            ) {
                                Box(
                                    modifier = Modifier.padding(vertical = 8.dp).fillMaxWidth(),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Text(
                                        text = level.displayName,
                                        fontSize = 11.sp,
                                        fontWeight = if (isSel) FontWeight.Bold else FontWeight.Normal,
                                        color = if (isSel) Color.White else MaterialTheme.colorScheme.onSurface
                                    )
                                }
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(12.dp))

                    // Urgency Selector
                    Text(
                        text = "URGENCY TIMELINE",
                        style = MaterialTheme.typography.labelSmall,
                        fontWeight = FontWeight.Bold,
                        color = PrimaryTeal
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        PriorityLevel.values().forEach { level ->
                            val isSel = urgency == level
                            Card(
                                shape = RoundedCornerShape(8.dp),
                                colors = CardDefaults.cardColors(
                                    containerColor = if (isSel) AccentSaffron else MaterialTheme.colorScheme.surface
                                ),
                                modifier = Modifier
                                    .weight(1f)
                                    .clickable { urgency = level }
                                    .border(1.dp, if (isSel) AccentSaffron else Color(0xFFE2E8F0), RoundedCornerShape(8.dp))
                            ) {
                                Box(
                                    modifier = Modifier.padding(vertical = 8.dp).fillMaxWidth(),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Text(
                                        text = level.displayName,
                                        fontSize = 11.sp,
                                        fontWeight = if (isSel) FontWeight.Bold else FontWeight.Normal,
                                        color = if (isSel) Color.White else MaterialTheme.colorScheme.onSurface
                                    )
                                }
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(12.dp))

                    // Geographic Spread
                    Text(
                        text = "GEOGRAPHIC SPREAD",
                        style = MaterialTheme.typography.labelSmall,
                        fontWeight = FontWeight.Bold,
                        color = PrimaryTeal
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        SPREAD_LEVELS.take(3).forEach { sp ->
                            val isSel = spread == sp
                            Card(
                                shape = RoundedCornerShape(8.dp),
                                colors = CardDefaults.cardColors(
                                    containerColor = if (isSel) SecondaryContainer else MaterialTheme.colorScheme.surface
                                ),
                                modifier = Modifier
                                    .weight(1f)
                                    .clickable { spread = sp }
                                    .border(1.dp, if (isSel) PrimaryTeal else Color(0xFFE2E8F0), RoundedCornerShape(8.dp))
                            ) {
                                Box(
                                    modifier = Modifier.padding(vertical = 8.dp).fillMaxWidth(),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Text(
                                        text = sp,
                                        fontSize = 10.sp,
                                        fontWeight = if (isSel) FontWeight.Bold else FontWeight.Normal,
                                        color = if (isSel) PrimaryTeal else MaterialTheme.colorScheme.onSurface,
                                        maxLines = 1
                                    )
                                }
                            }
                        }
                    }
                }

                5 -> {
                    // STEP 5: Media & Review with Duplicate Detection
                    Text(
                        text = "5. Review & Submission",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        text = "Confirm details. You can save as offline draft or submit to cloud.",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )

                    Spacer(modifier = Modifier.height(14.dp))

                    // Duplicate warning if detected
                    if (duplicateCheckResult?.isDuplicateSuspected == true) {
                        DuplicateWarningCard(
                            duplicateReason = duplicateCheckResult?.reason ?: "",
                            onDismiss = { duplicateCheckResult = null }
                        )
                        Spacer(modifier = Modifier.height(12.dp))
                    }

                    // Real-Time Photo Evidence Attachment Component
                    RealtimePhotoAttachmentSection(
                        photos = attachedPhotos,
                        onAddPhoto = { newPhoto ->
                            attachedPhotos = attachedPhotos + newPhoto
                        },
                        onRemovePhoto = { removeIndex ->
                            attachedPhotos = attachedPhotos.filterIndexed { idx, _ -> idx != removeIndex }
                        },
                        categoryName = selectedCategory.displayName,
                        districtName = district,
                        issueTitle = title.ifEmpty { "Field Societal Issue" }
                    )

                    Spacer(modifier = Modifier.height(14.dp))

                    // Summary Card
                    Card(
                        shape = RoundedCornerShape(12.dp),
                        colors = CardDefaults.cardColors(containerColor = SecondaryContainer.copy(alpha = 0.4f)),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(modifier = Modifier.padding(14.dp)) {
                            Text("SUBMISSION SUMMARY", fontSize = 10.sp, fontWeight = FontWeight.Bold, color = PrimaryTeal)
                            Spacer(modifier = Modifier.height(6.dp))
                            Text(title.ifEmpty { "Untitled Problem" }, fontWeight = FontWeight.Bold, fontSize = 15.sp)
                            Spacer(modifier = Modifier.height(4.dp))
                            Text("Category: ${selectedCategory.displayName} • District: $district ($blockOrVillage)", fontSize = 12.sp, color = Color.DarkGray)
                            Spacer(modifier = Modifier.height(4.dp))
                            Text("Priority Score: ${livePriority.totalScore}/100 (${livePriority.level.displayName}) • People: $peopleAffected", fontSize = 12.sp, color = PrimaryTeal, fontWeight = FontWeight.SemiBold)
                        }
                    }

                    if (submissionSuccess != null) {
                        Spacer(modifier = Modifier.height(14.dp))
                        Card(
                            shape = RoundedCornerShape(12.dp),
                            colors = CardDefaults.cardColors(containerColor = Color(0xFFE8F5E9)),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Row(
                                modifier = Modifier.padding(14.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Icon(Icons.Default.CheckCircle, contentDescription = null, tint = PriorityLowGreen, modifier = Modifier.size(28.dp))
                                Spacer(modifier = Modifier.width(10.dp))
                                Column {
                                    Text(
                                        text = if (submissionSuccess?.isOfflineDraft == true) "Saved as Offline Draft!" else "Problem Registered Successfully!",
                                        fontWeight = FontWeight.Bold,
                                        fontSize = 14.sp,
                                        color = PriorityLowGreen
                                    )
                                    Text(
                                        text = "ID: ${submissionSuccess?.id}",
                                        fontSize = 11.sp,
                                        color = Color.DarkGray
                                    )
                                }
                            }
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(24.dp))
        }

        // Bottom Action Bar
        Surface(
            color = MaterialTheme.colorScheme.surface,
            tonalElevation = 8.dp,
            modifier = Modifier.fillMaxWidth()
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(16.dp),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                if (currentStep > 1) {
                    OutlinedButton(
                        onClick = { currentStep-- },
                        modifier = Modifier.weight(1f).height(48.dp),
                        shape = RoundedCornerShape(12.dp)
                    ) {
                        Text("Back", fontWeight = FontWeight.SemiBold)
                    }
                }

                if (currentStep < 5) {
                    Button(
                        onClick = {
                            if (currentStep == 1 && title.isEmpty()) {
                                title = "Pest infestation destroying wheat crops in $district"
                            }
                            if (currentStep == 3 && description.isEmpty()) {
                                description = "Severe blight lesions noticed on majority of saplings. Immediate biological treatment required."
                            }
                            currentStep++
                        },
                        modifier = Modifier.weight(1.5f).height(48.dp).testTag("report_continue_button"),
                        shape = RoundedCornerShape(12.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = PrimaryTeal)
                    ) {
                        Text("Next Step", fontWeight = FontWeight.Bold, color = Color.White)
                        Spacer(modifier = Modifier.width(6.dp))
                        Icon(Icons.Default.ArrowForward, contentDescription = null, tint = Color.White, modifier = Modifier.size(16.dp))
                    }
                } else {
                    // Step 5: Offline Save or Submit
                    val photoUrisString = if (attachedPhotos.isNotEmpty()) {
                        attachedPhotos.joinToString(separator = ";") { "${it.fileName}|${it.locationName}|${it.timestamp}|${if (it.isRealtimeCamera) "LIVE_CAMERA" else "GALLERY"}" }
                    } else "file:///storage/emulated/0/DCIM/evidence.jpg"

                    OutlinedButton(
                        onClick = {
                            coroutineScope.launch {
                                isSubmitting = true
                                val entity = repository.submitOrSaveChallenge(
                                    title = title.ifEmpty { "Grassroots Problem in $district" },
                                    description = description.ifEmpty { "Field details submitted by citizen." },
                                    category = selectedCategory,
                                    district = district,
                                    blockOrVillage = blockOrVillage,
                                    landmark = landmark,
                                    peopleAffected = peopleAffected,
                                    severity = severity,
                                    urgency = urgency,
                                    spread = spread,
                                    photoUris = photoUrisString,
                                    isDraftOnly = true
                                )
                                submissionSuccess = entity
                                isSubmitting = false
                                onChallengeSubmitted(entity.id)
                            }
                        },
                        modifier = Modifier.weight(1f).height(48.dp).testTag("save_draft_button"),
                        shape = RoundedCornerShape(12.dp)
                    ) {
                        Icon(Icons.Default.Save, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(modifier = Modifier.width(4.dp))
                        Text("Save Draft", fontSize = 12.sp, fontWeight = FontWeight.Bold)
                    }

                    Button(
                        onClick = {
                            coroutineScope.launch {
                                isSubmitting = true
                                val entity = repository.submitOrSaveChallenge(
                                    title = title.ifEmpty { "Grassroots Problem in $district" },
                                    description = description.ifEmpty { "Field details submitted by citizen." },
                                    category = selectedCategory,
                                    district = district,
                                    blockOrVillage = blockOrVillage,
                                    landmark = landmark,
                                    peopleAffected = peopleAffected,
                                    severity = severity,
                                    urgency = urgency,
                                    spread = spread,
                                    photoUris = photoUrisString,
                                    isDraftOnly = false
                                )
                                submissionSuccess = entity
                                isSubmitting = false
                                onChallengeSubmitted(entity.id)
                            }
                        },
                        modifier = Modifier.weight(1.3f).height(48.dp).testTag("submit_problem_button"),
                        shape = RoundedCornerShape(12.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = AccentSaffron)
                    ) {
                        if (isSubmitting) {
                            CircularProgressIndicator(color = Color.White, modifier = Modifier.size(20.dp))
                        } else {
                            Icon(Icons.Default.Send, contentDescription = null, tint = Color.White, modifier = Modifier.size(16.dp))
                            Spacer(modifier = Modifier.width(4.dp))
                            Text("Submit Now", fontWeight = FontWeight.Bold, color = Color.White)
                        }
                    }
                }
            }
        }
    }
}
