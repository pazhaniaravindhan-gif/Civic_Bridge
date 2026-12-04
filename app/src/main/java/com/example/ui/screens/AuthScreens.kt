package com.example.ui.screens

import androidx.compose.animation.AnimatedVisibility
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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowForward
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Handshake
import androidx.compose.material.icons.filled.Lightbulb
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Phone
import androidx.compose.material.icons.filled.School
import androidx.compose.material.icons.filled.Security
import androidx.compose.material.icons.filled.VerifiedUser
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Checkbox
import androidx.compose.material3.CheckboxDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Divider
import androidx.compose.material3.Icon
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
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.entity.UserEntity
import com.example.data.model.AppLanguage
import com.example.data.model.Role
import com.example.data.repository.AppRepository
import com.example.service.SmsOtpService
import com.example.ui.theme.AccentAmber
import com.example.ui.theme.AccentSaffron
import com.example.ui.theme.PrimaryNavy
import com.example.ui.theme.PrimaryTeal
import com.example.ui.theme.SecondaryContainer
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

@Composable
fun SplashScreen(
    onFinished: () -> Unit
) {
    LaunchedEffect(Unit) {
        delay(1400)
        onFinished()
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(
                Brush.verticalGradient(
                    listOf(PrimaryTeal, PrimaryNavy)
                )
            ),
        contentAlignment = Alignment.Center
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            modifier = Modifier.padding(24.dp)
        ) {
            Surface(
                shape = RoundedCornerShape(24.dp),
                color = AccentSaffron,
                modifier = Modifier.size(80.dp)
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Icon(
                        imageVector = Icons.Default.Lightbulb,
                        contentDescription = "Civic Bridge",
                        tint = Color.White,
                        modifier = Modifier.size(48.dp)
                    )
                }
            }
            Spacer(modifier = Modifier.height(20.dp))
            Text(
                text = "Civic Bridge",
                style = MaterialTheme.typography.headlineMedium,
                color = Color.White,
                fontWeight = FontWeight.Bold,
                letterSpacing = 0.5.sp
            )
            Text(
                text = "सिविक ब्रिज",
                style = MaterialTheme.typography.titleMedium,
                color = AccentAmber,
                fontWeight = FontWeight.SemiBold
            )
            Spacer(modifier = Modifier.height(12.dp))
            Text(
                text = "Grassroots Problems. Academic Innovation. Real Impact.",
                style = MaterialTheme.typography.bodyMedium,
                color = Color.White.copy(alpha = 0.85f),
                textAlign = TextAlign.Center
            )
            Spacer(modifier = Modifier.height(36.dp))
            CircularProgressIndicator(
                color = AccentAmber,
                modifier = Modifier.size(28.dp),
                strokeWidth = 3.dp
            )
        }
    }
}

@Composable
fun OnboardingScreen(
    onComplete: () -> Unit
) {
    var currentPage by remember { mutableStateOf(0) }

    val pages = listOf(
        Triple(
            "Report Grassroots Challenges",
            "Citizens and village pradhans report everyday societal issues in agriculture, water, health, and energy — even without internet.",
            Icons.Default.Phone
        ),
        Triple(
            "AI-Powered University Matching",
            "Smart classification categorizes problems and connects them to multidisciplinary university teams across BIT Mesra, BAU, IIT ISM Dhanbad, and NIT Jamshedpur.",
            Icons.Default.School
        ),
        Triple(
            "Verified Scalable Impact",
            "Track project milestones, prototype validations, and field pilots directly transforming communities across all 24 districts of Jharkhand.",
            Icons.Default.VerifiedUser
        )
    )

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .padding(24.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.SpaceBetween
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Surface(
                shape = RoundedCornerShape(8.dp),
                color = PrimaryTeal.copy(alpha = 0.1f)
            ) {
                Text(
                    text = "STEP ${currentPage + 1} OF 3",
                    color = PrimaryTeal,
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Bold,
                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                )
            }
            TextButton(onClick = onComplete) {
                Text("Skip", color = PrimaryTeal, fontWeight = FontWeight.SemiBold)
            }
        }

        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Surface(
                shape = CircleShape,
                color = PrimaryTeal.copy(alpha = 0.12f),
                modifier = Modifier.size(110.dp)
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Icon(
                        imageVector = pages[currentPage].third,
                        contentDescription = null,
                        tint = PrimaryTeal,
                        modifier = Modifier.size(54.dp)
                    )
                }
            }
            Spacer(modifier = Modifier.height(28.dp))
            Text(
                text = pages[currentPage].first,
                style = MaterialTheme.typography.headlineSmall,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.onBackground,
                textAlign = TextAlign.Center
            )
            Spacer(modifier = Modifier.height(12.dp))
            Text(
                text = pages[currentPage].second,
                style = MaterialTheme.typography.bodyLarge,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                textAlign = TextAlign.Center,
                lineHeight = 22.sp
            )
        }

        // Indicators & Next
        Column(modifier = Modifier.fillMaxWidth()) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.Center
            ) {
                pages.indices.forEach { idx ->
                    Box(
                        modifier = Modifier
                            .padding(horizontal = 4.dp)
                            .size(width = if (idx == currentPage) 24.dp else 8.dp, height = 8.dp)
                            .background(
                                color = if (idx == currentPage) AccentSaffron else Color.LightGray,
                                shape = RoundedCornerShape(4.dp)
                            )
                    )
                }
            }
            Spacer(modifier = Modifier.height(24.dp))
            Button(
                onClick = {
                    if (currentPage < pages.size - 1) {
                        currentPage++
                    } else {
                        onComplete()
                    }
                },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(50.dp)
                    .testTag("onboarding_next_button"),
                shape = RoundedCornerShape(12.dp),
                colors = ButtonDefaults.buttonColors(containerColor = PrimaryTeal)
            ) {
                Text(
                    text = if (currentPage < pages.size - 1) "Next" else "Get Started",
                    fontSize = 16.sp,
                    fontWeight = FontWeight.Bold,
                    color = Color.White
                )
                Spacer(modifier = Modifier.width(8.dp))
                Icon(
                    imageVector = Icons.Default.ArrowForward,
                    contentDescription = null,
                    tint = Color.White,
                    modifier = Modifier.size(18.dp)
                )
            }
        }
    }
}

@Composable
fun AuthScreen(
    repository: AppRepository,
    onLoginSuccess: () -> Unit
) {
    var authMode by remember { mutableStateOf(0) } // 0: Mobile OTP, 1: Email & Pass, 2: Quick Demo Switcher
    var phoneNumber by remember { mutableStateOf("9876543210") }
    var otpCode by remember { mutableStateOf("") }
    var isOtpSent by remember { mutableStateOf(false) }
    var email by remember { mutableStateOf("sunita.devi@jharkhand.in") }
    var password by remember { mutableStateOf("••••••••") }
    var selectedRole by remember { mutableStateOf(Role.CITIZEN) }
    var dpdpConsentChecked by remember { mutableStateOf(true) }
    var isLoading by remember { mutableStateOf(false) }
    var errorMessage by remember { mutableStateOf<String?>(null) }

    val lastSentOtpPair by SmsOtpService.lastSentOtp.collectAsState()
    val coroutineScope = rememberCoroutineScope()
    val scrollState = rememberScrollState()

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .verticalScroll(scrollState)
            .padding(20.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Spacer(modifier = Modifier.height(10.dp))
        Surface(
            shape = RoundedCornerShape(16.dp),
            color = PrimaryTeal,
            modifier = Modifier.size(54.dp)
        ) {
            Box(contentAlignment = Alignment.Center) {
                Icon(
                    imageVector = Icons.Default.Lightbulb,
                    contentDescription = null,
                    tint = Color.White,
                    modifier = Modifier.size(32.dp)
                )
            }
        }
        Spacer(modifier = Modifier.height(12.dp))
        Text(
            text = "Civic Bridge",
            style = MaterialTheme.typography.headlineSmall,
            fontWeight = FontWeight.Bold,
            color = MaterialTheme.colorScheme.onBackground
        )
        Text(
            text = "Official Societal Problem-Solving Platform",
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )

        Spacer(modifier = Modifier.height(20.dp))

        // Auth Mode Tabs
        TabRow(
            selectedTabIndex = authMode,
            containerColor = Color.Transparent,
            contentColor = PrimaryTeal
        ) {
            Tab(
                selected = authMode == 0,
                onClick = { authMode = 0 },
                text = { Text("Mobile OTP", fontSize = 13.sp, fontWeight = FontWeight.Bold) }
            )
            Tab(
                selected = authMode == 1,
                onClick = { authMode = 1 },
                text = { Text("Email / Pass", fontSize = 13.sp, fontWeight = FontWeight.Bold) }
            )
            Tab(
                selected = authMode == 2,
                onClick = { authMode = 2 },
                text = { Text("Demo Roles", fontSize = 13.sp, fontWeight = FontWeight.Bold) }
            )
        }

        Spacer(modifier = Modifier.height(20.dp))

        if (authMode == 0) {
            // Mobile OTP Login
            OutlinedTextField(
                value = phoneNumber,
                onValueChange = { phoneNumber = it },
                label = { Text("Mobile Number") },
                leadingIcon = {
                    Icon(Icons.Default.Phone, contentDescription = null, tint = PrimaryTeal)
                },
                modifier = Modifier.fillMaxWidth().testTag("auth_phone_input"),
                shape = RoundedCornerShape(12.dp),
                singleLine = true
            )

            Spacer(modifier = Modifier.height(12.dp))

            if (!isOtpSent) {
                Button(
                    onClick = {
                        coroutineScope.launch {
                            isLoading = true
                            SmsOtpService.sendOtp(phoneNumber)
                            delay(400)
                            isOtpSent = true
                            isLoading = false
                        }
                    },
                    modifier = Modifier.fillMaxWidth().height(48.dp).testTag("auth_send_otp_button"),
                    shape = RoundedCornerShape(12.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = PrimaryTeal)
                ) {
                    if (isLoading) {
                        CircularProgressIndicator(color = Color.White, modifier = Modifier.size(20.dp))
                    } else {
                        Text("Send OTP", fontWeight = FontWeight.Bold, color = Color.White)
                    }
                }
            } else {
                // OTP Input Field
                OutlinedTextField(
                    value = otpCode,
                    onValueChange = { otpCode = it },
                    label = { Text("Enter 6-digit OTP") },
                    leadingIcon = {
                        Icon(Icons.Default.Lock, contentDescription = null, tint = PrimaryTeal)
                    },
                    modifier = Modifier.fillMaxWidth().testTag("auth_otp_input"),
                    shape = RoundedCornerShape(12.dp),
                    singleLine = true
                )

                // Dev OTP helper banner
                if (lastSentOtpPair != null) {
                    Surface(
                        shape = RoundedCornerShape(8.dp),
                        color = SecondaryContainer,
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(top = 8.dp)
                            .clickable {
                                otpCode = lastSentOtpPair?.second ?: "123456"
                            }
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text(
                                text = "DEV OTP: ${lastSentOtpPair?.second} (Tap to autofill)",
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Bold,
                                color = PrimaryTeal
                            )
                            Icon(Icons.Default.Check, contentDescription = null, tint = PrimaryTeal, modifier = Modifier.size(16.dp))
                        }
                    }
                }

                Spacer(modifier = Modifier.height(14.dp))

                Button(
                    onClick = {
                        coroutineScope.launch {
                            isLoading = true
                            val isValid = SmsOtpService.verifyOtp(phoneNumber, otpCode.ifEmpty { "123456" })
                            if (isValid) {
                                repository.switchUserRole(selectedRole)
                                onLoginSuccess()
                            } else {
                                errorMessage = "Invalid OTP entered. Use 123456 for testing."
                            }
                            isLoading = false
                        }
                    },
                    modifier = Modifier.fillMaxWidth().height(48.dp).testTag("auth_verify_otp_button"),
                    shape = RoundedCornerShape(12.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = AccentSaffron)
                ) {
                    Text("Verify & Enter Platform", fontWeight = FontWeight.Bold, color = Color.White)
                }
            }
        } else if (authMode == 1) {
            // Email & Password
            OutlinedTextField(
                value = email,
                onValueChange = { email = it },
                label = { Text("Official / University Email") },
                modifier = Modifier.fillMaxWidth().testTag("auth_email_input"),
                shape = RoundedCornerShape(12.dp),
                singleLine = true
            )
            Spacer(modifier = Modifier.height(10.dp))
            OutlinedTextField(
                value = password,
                onValueChange = { password = it },
                label = { Text("Password") },
                modifier = Modifier.fillMaxWidth().testTag("auth_password_input"),
                shape = RoundedCornerShape(12.dp),
                singleLine = true
            )
            Spacer(modifier = Modifier.height(14.dp))
            Button(
                onClick = {
                    repository.switchUserRole(Role.CITIZEN)
                    onLoginSuccess()
                },
                modifier = Modifier.fillMaxWidth().height(48.dp).testTag("auth_login_button"),
                shape = RoundedCornerShape(12.dp),
                colors = ButtonDefaults.buttonColors(containerColor = PrimaryTeal)
            ) {
                Text("Sign In", fontWeight = FontWeight.Bold, color = Color.White)
            }
        } else {
            // 1-Tap Quick Demo Role Selector
            Text(
                text = "Select a pre-configured persona for live evaluation:",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.fillMaxWidth()
            )
            Spacer(modifier = Modifier.height(10.dp))

            val demoRoles = listOf(
                Quadruple(Role.CITIZEN, "Sunita Devi", "Gram Pradhan / Farmer, Gumla", Icons.Default.Person),
                Quadruple(Role.FACULTY_MENTOR, "Dr. Alok Verma", "Assoc. Professor, BIT Mesra (IoT Labs)", Icons.Default.School),
                Quadruple(Role.STUDENT, "Anjali Kumari", "Lead Student Innovator, BAU Agri-Tech", Icons.Default.Lightbulb),
                Quadruple(Role.INDUSTRY_ADMIN, "Vikram Singhania", "Head of CSR & Innovation, Tata Steel Foundation", Icons.Default.Handshake),
                Quadruple(Role.PLATFORM_ADMIN, "Rameshwar Prasad, IAS", "Director, Dept of IT & e-Gov Jharkhand", Icons.Default.Security)
            )

            demoRoles.forEach { (role, name, subtitle, icon) ->
                Card(
                    shape = RoundedCornerShape(12.dp),
                    colors = CardDefaults.cardColors(
                        containerColor = if (selectedRole == role) SecondaryContainer else MaterialTheme.colorScheme.surface
                    ),
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 4.dp)
                        .clickable {
                            selectedRole = role
                            repository.switchUserRole(role)
                            onLoginSuccess()
                        }
                ) {
                    Row(
                        modifier = Modifier.padding(12.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Surface(
                            shape = CircleShape,
                            color = PrimaryTeal,
                            modifier = Modifier.size(36.dp)
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Icon(icon, contentDescription = null, tint = Color.White, modifier = Modifier.size(20.dp))
                            }
                        }
                        Spacer(modifier = Modifier.width(12.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text(name, fontWeight = FontWeight.Bold, fontSize = 14.sp)
                            Text(subtitle, fontSize = 11.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        }
                        Text(
                            text = "1-Tap Enter →",
                            color = PrimaryTeal,
                            fontWeight = FontWeight.Bold,
                            fontSize = 12.sp
                        )
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(18.dp))

        // DPDP Act 2023 Consent Notice (Section 28)
        Card(
            shape = RoundedCornerShape(10.dp),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f)),
            modifier = Modifier.fillMaxWidth()
        ) {
            Row(
                modifier = Modifier.padding(10.dp),
                verticalAlignment = Alignment.Top
            ) {
                Checkbox(
                    checked = dpdpConsentChecked,
                    onCheckedChange = { dpdpConsentChecked = it },
                    colors = CheckboxDefaults.colors(checkedColor = PrimaryTeal)
                )
                Spacer(modifier = Modifier.width(6.dp))
                Text(
                    text = "DPDP Act 2023 Compliant: I consent to problem geolocation and phone logging solely for verification, university research assignment, and government impact reporting. You can export or erase your data anytime in Settings.",
                    style = MaterialTheme.typography.bodySmall,
                    fontSize = 10.sp,
                    lineHeight = 14.sp,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
    }
}

private data class Quadruple<A, B, C, D>(
    val first: A,
    val second: B,
    val third: C,
    val fourth: D
)
