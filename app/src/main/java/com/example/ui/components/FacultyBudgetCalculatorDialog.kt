package com.example.ui.components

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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AccountBalance
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Calculate
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.DirectionsCar
import androidx.compose.material.icons.filled.Group
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.LocalAtm
import androidx.compose.material.icons.filled.Remove
import androidx.compose.material.icons.filled.Savings
import androidx.compose.material.icons.filled.School
import androidx.compose.material.icons.filled.Science
import androidx.compose.material.icons.filled.Security
import androidx.compose.material.icons.filled.Speed
import androidx.compose.material3.AlertDialog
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
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableDoubleStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.example.data.entity.ChallengeEntity
import com.example.ui.theme.AccentAmber
import com.example.ui.theme.AccentSaffron
import com.example.ui.theme.PrimaryNavy
import com.example.ui.theme.PrimaryTeal
import com.example.ui.theme.PriorityLowGreen
import java.text.NumberFormat
import java.util.Locale

@Composable
fun FacultyBudgetCalculatorDialog(
    challenge: ChallengeEntity,
    currentFacultyName: String,
    onDismiss: () -> Unit,
    onSaveBudget: (spendingAmount: Double, breakdownSummary: String, facultyName: String) -> Unit
) {
    val indianCurrencyFormat = remember {
        NumberFormat.getCurrencyInstance(Locale("en", "IN")).apply {
            maximumFractionDigits = 0
        }
    }

    // Preset Budget Tiers
    var selectedPreset by remember { mutableStateOf("PILOT") } // "PROTOTYPE", "PILOT", "SCALE", "CUSTOM"

    // Spending Breakdown Components (in INR)
    var labConsumablesCost by remember { mutableDoubleStateOf(35000.0) }
    var hardwareFabricationCost by remember { mutableDoubleStateOf(45000.0) }
    var studentCount by remember { mutableIntStateOf(3) }
    var stipendPerStudentMonthly by remember { mutableDoubleStateOf(4000.0) }
    var projectDurationMonths by remember { mutableIntStateOf(3) }
    var facultyMentorHonorarium by remember { mutableDoubleStateOf(20000.0) }
    var fieldTravelVisitsCost by remember { mutableDoubleStateOf(25000.0) }
    var contingencyPercent by remember { mutableDoubleStateOf(8.0) } // %
    var facultyNameInput by remember { mutableStateOf(currentFacultyName.ifEmpty { "Prof. Faculty Mentor (Birsa Agri / BIT Mesra)" }) }
    var customNotes by remember { mutableStateOf("") }

    // Calculate total student stipend
    val studentStipendTotal = studentCount * stipendPerStudentMonthly * projectDurationMonths

    // Subtotal before contingency
    val subtotal = labConsumablesCost + hardwareFabricationCost + studentStipendTotal + facultyMentorHonorarium + fieldTravelVisitsCost
    val contingencyAmount = subtotal * (contingencyPercent / 100.0)
    val totalEstimatedSpending = subtotal + contingencyAmount

    val costPerBeneficiary = if (challenge.peopleAffected > 0) {
        totalEstimatedSpending / challenge.peopleAffected
    } else 0.0

    // Preset selection helper
    fun applyPreset(preset: String) {
        selectedPreset = preset
        when (preset) {
            "PROTOTYPE" -> {
                labConsumablesCost = 15000.0
                hardwareFabricationCost = 20000.0
                studentCount = 2
                stipendPerStudentMonthly = 3000.0
                projectDurationMonths = 2
                facultyMentorHonorarium = 10000.0
                fieldTravelVisitsCost = 8000.0
                contingencyPercent = 5.0
            }
            "PILOT" -> {
                labConsumablesCost = 35000.0
                hardwareFabricationCost = 45000.0
                studentCount = 3
                stipendPerStudentMonthly = 4000.0
                projectDurationMonths = 3
                facultyMentorHonorarium = 20000.0
                fieldTravelVisitsCost = 25000.0
                contingencyPercent = 8.0
            }
            "SCALE" -> {
                labConsumablesCost = 90000.0
                hardwareFabricationCost = 120000.0
                studentCount = 4
                stipendPerStudentMonthly = 6000.0
                projectDurationMonths = 6
                facultyMentorHonorarium = 45000.0
                fieldTravelVisitsCost = 65000.0
                contingencyPercent = 10.0
            }
        }
    }

    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false)
    ) {
        Surface(
            modifier = Modifier
                .fillMaxWidth(0.96f)
                .clip(RoundedCornerShape(20.dp)),
            color = MaterialTheme.colorScheme.surface,
            tonalElevation = 8.dp
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState())
                    .padding(20.dp)
            ) {
                // Header
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Surface(
                            shape = CircleShape,
                            color = PrimaryNavy,
                            modifier = Modifier.size(40.dp)
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Icon(Icons.Default.Calculate, contentDescription = null, tint = AccentAmber, modifier = Modifier.size(24.dp))
                            }
                        }
                        Spacer(modifier = Modifier.width(12.dp))
                        Column {
                            Text(
                                text = "Faculty Spending Calculator",
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold,
                                color = PrimaryNavy
                            )
                            Text(
                                text = "University R&D & Field Deployment Budget",
                                style = MaterialTheme.typography.bodySmall,
                                color = PrimaryTeal
                            )
                        }
                    }
                    IconButton(onClick = onDismiss, modifier = Modifier.size(32.dp)) {
                        Icon(Icons.Default.Close, contentDescription = "Close", tint = Color.Gray)
                    }
                }

                Spacer(modifier = Modifier.height(14.dp))

                // Target Challenge Summary
                Card(
                    shape = RoundedCornerShape(12.dp),
                    colors = CardDefaults.cardColors(containerColor = PrimaryNavy.copy(alpha = 0.05f)),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(modifier = Modifier.padding(12.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = "TARGET SOCIETAL PROBLEM",
                                fontSize = 10.sp,
                                fontWeight = FontWeight.Bold,
                                color = PrimaryTeal
                            )
                            Surface(
                                shape = RoundedCornerShape(4.dp),
                                color = PrimaryTeal.copy(alpha = 0.15f)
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
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(challenge.title, fontWeight = FontWeight.Bold, fontSize = 13.sp)
                        Text(
                            text = "📍 ${challenge.blockOrVillage}, ${challenge.district} • 👥 ${challenge.peopleAffected} villagers affected",
                            fontSize = 11.sp,
                            color = Color.DarkGray
                        )
                    }
                }

                Spacer(modifier = Modifier.height(16.dp))

                // Preset Tier Selector
                Text(
                    text = "1. SELECT R&D SCALE TIER PRESET",
                    style = MaterialTheme.typography.labelSmall,
                    fontWeight = FontWeight.Bold,
                    color = PrimaryNavy
                )
                Spacer(modifier = Modifier.height(8.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    BudgetTierChip(
                        title = "Lab Prototype",
                        subtitle = "₹65K (2 mo)",
                        isSelected = selectedPreset == "PROTOTYPE",
                        onClick = { applyPreset("PROTOTYPE") },
                        modifier = Modifier.weight(1f)
                    )
                    BudgetTierChip(
                        title = "Field Pilot",
                        subtitle = "₹2.2L (3 mo)",
                        isSelected = selectedPreset == "PILOT",
                        onClick = { applyPreset("PILOT") },
                        modifier = Modifier.weight(1f)
                    )
                    BudgetTierChip(
                        title = "State Scale",
                        subtitle = "₹5.5L (6 mo)",
                        isSelected = selectedPreset == "SCALE",
                        onClick = { applyPreset("SCALE") },
                        modifier = Modifier.weight(1f)
                    )
                }

                Spacer(modifier = Modifier.height(16.dp))

                // Itemized Cost Breakdown
                Text(
                    text = "2. ITEMIZED EXPENDITURE BREAKDOWN",
                    style = MaterialTheme.typography.labelSmall,
                    fontWeight = FontWeight.Bold,
                    color = PrimaryNavy
                )
                Spacer(modifier = Modifier.height(10.dp))

                // 1. Lab Consumables & Reagents
                BudgetItemRow(
                    icon = Icons.Default.Science,
                    title = "Laboratory Consumables & Reagents",
                    subtitle = "Chemical reagents, petri cultures, sensor components",
                    amount = labConsumablesCost,
                    onAmountChange = {
                        labConsumablesCost = it
                        selectedPreset = "CUSTOM"
                    }
                )

                Spacer(modifier = Modifier.height(10.dp))

                // 2. Hardware Prototyping & Fabrication
                BudgetItemRow(
                    icon = Icons.Default.Speed,
                    title = "Hardware Fabrication & Casings",
                    subtitle = "Custom PCB, 3D printing, structural frames, valves",
                    amount = hardwareFabricationCost,
                    onAmountChange = {
                        hardwareFabricationCost = it
                        selectedPreset = "CUSTOM"
                    }
                )

                Spacer(modifier = Modifier.height(10.dp))

                // 3. Student Research Stipends
                Card(
                    shape = RoundedCornerShape(12.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    modifier = Modifier
                        .fillMaxWidth()
                        .border(1.dp, Color(0xFFE2E8F0), RoundedCornerShape(12.dp))
                ) {
                    Column(modifier = Modifier.padding(12.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(Icons.Default.Group, contentDescription = null, tint = PrimaryTeal, modifier = Modifier.size(20.dp))
                                Spacer(modifier = Modifier.width(8.dp))
                                Column {
                                    Text("Student Innovator Stipends", fontWeight = FontWeight.Bold, fontSize = 12.sp)
                                    Text(
                                        "$studentCount students × ₹${stipendPerStudentMonthly.toInt()}/mo × $projectDurationMonths months",
                                        fontSize = 10.sp,
                                        color = Color.Gray
                                    )
                                }
                            }
                            Text(
                                text = indianCurrencyFormat.format(studentStipendTotal),
                                fontWeight = FontWeight.Bold,
                                fontSize = 13.sp,
                                color = PrimaryNavy
                            )
                        }

                        Spacer(modifier = Modifier.height(8.dp))

                        // Controls for Student count & duration
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Text("Students: ", fontSize = 11.sp, color = Color.DarkGray)
                                StepperButton(value = studentCount, onValueChange = { studentCount = it.coerceIn(1, 8); selectedPreset = "CUSTOM" })
                            }

                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Text("Months: ", fontSize = 11.sp, color = Color.DarkGray)
                                StepperButton(value = projectDurationMonths, onValueChange = { projectDurationMonths = it.coerceIn(1, 12); selectedPreset = "CUSTOM" })
                            }
                        }
                    }
                }

                Spacer(modifier = Modifier.height(10.dp))

                // 4. Faculty Mentorship & Lab Overhead
                BudgetItemRow(
                    icon = Icons.Default.School,
                    title = "Faculty Mentorship & Lab Facilities",
                    subtitle = "University lab test rigs, calibration, mentor honorarium",
                    amount = facultyMentorHonorarium,
                    onAmountChange = {
                        facultyMentorHonorarium = it
                        selectedPreset = "CUSTOM"
                    }
                )

                Spacer(modifier = Modifier.height(10.dp))

                // 5. Rural Field Travel & Community Validation
                BudgetItemRow(
                    icon = Icons.Default.DirectionsCar,
                    title = "Field Travel & Village Validation Visits",
                    subtitle = "Travel from Ranchi/HEI to rural panchayats, farmer trials",
                    amount = fieldTravelVisitsCost,
                    onAmountChange = {
                        fieldTravelVisitsCost = it
                        selectedPreset = "CUSTOM"
                    }
                )

                Spacer(modifier = Modifier.height(10.dp))

                // 6. Contingency & Compliance
                Card(
                    shape = RoundedCornerShape(12.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    modifier = Modifier
                        .fillMaxWidth()
                        .border(1.dp, Color(0xFFE2E8F0), RoundedCornerShape(12.dp))
                ) {
                    Row(
                        modifier = Modifier
                            .padding(12.dp)
                            .fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(Icons.Default.Security, contentDescription = null, tint = AccentSaffron, modifier = Modifier.size(20.dp))
                            Spacer(modifier = Modifier.width(8.dp))
                            Column {
                                Text("Contingency & Gov Compliance (${contingencyPercent.toInt()}%)", fontWeight = FontWeight.Bold, fontSize = 12.sp)
                                Text("Unforeseen prototype modifications & trials", fontSize = 10.sp, color = Color.Gray)
                            }
                        }
                        Text(
                            text = indianCurrencyFormat.format(contingencyAmount),
                            fontWeight = FontWeight.Bold,
                            fontSize = 13.sp,
                            color = AccentSaffron
                        )
                    }
                }

                Spacer(modifier = Modifier.height(16.dp))

                // Faculty Name input
                OutlinedTextField(
                    value = facultyNameInput,
                    onValueChange = { facultyNameInput = it },
                    label = { Text("Faculty Mentor Setting the Budget") },
                    leadingIcon = { Icon(Icons.Default.School, contentDescription = null, tint = PrimaryTeal) },
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("faculty_name_budget_input"),
                    shape = RoundedCornerShape(12.dp),
                    singleLine = true
                )

                Spacer(modifier = Modifier.height(16.dp))

                // Live Summary & Calculation Total Card
                Card(
                    shape = RoundedCornerShape(14.dp),
                    colors = CardDefaults.cardColors(containerColor = PrimaryNavy),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column {
                                Text(
                                    text = "TOTAL CALCULATED SPENDING",
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = AccentAmber
                                )
                                Text(
                                    text = indianCurrencyFormat.format(totalEstimatedSpending),
                                    fontSize = 24.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = Color.White
                                )
                            }

                            Surface(
                                shape = RoundedCornerShape(8.dp),
                                color = PrimaryTeal
                            ) {
                                Column(
                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                                    horizontalAlignment = Alignment.End
                                ) {
                                    Text("Per Beneficiary", fontSize = 9.sp, color = Color.White.copy(alpha = 0.8f))
                                    Text(
                                        text = "₹${"%.1f".format(costPerBeneficiary)} / person",
                                        fontSize = 12.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = Color.White
                                    )
                                }
                            }
                        }

                        Spacer(modifier = Modifier.height(8.dp))
                        Divider(color = Color.White.copy(alpha = 0.2f))
                        Spacer(modifier = Modifier.height(8.dp))

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text("Timeline: $projectDurationMonths Months", fontSize = 11.sp, color = Color.White.copy(alpha = 0.9f))
                            Text("Team: $studentCount Innovators", fontSize = 11.sp, color = Color.White.copy(alpha = 0.9f))
                            Text("Gov / CSR Grant Eligible", fontSize = 11.sp, color = PriorityLowGreen, fontWeight = FontWeight.Bold)
                        }
                    }
                }

                Spacer(modifier = Modifier.height(18.dp))

                // Action Buttons
                Button(
                    onClick = {
                        val breakdownSummary = "Lab: ₹${labConsumablesCost.toInt()} | Hardware: ₹${hardwareFabricationCost.toInt()} | Stipends (${studentCount} students × ${projectDurationMonths}mo): ₹${studentStipendTotal.toInt()} | Faculty/Lab: ₹${facultyMentorHonorarium.toInt()} | Field Travel: ₹${fieldTravelVisitsCost.toInt()} | Contingency (${contingencyPercent.toInt()}%): ₹${contingencyAmount.toInt()}"
                        onSaveBudget(totalEstimatedSpending, breakdownSummary, facultyNameInput)
                    },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(50.dp)
                        .testTag("set_spending_amount_button"),
                    shape = RoundedCornerShape(12.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = AccentSaffron)
                ) {
                    Icon(Icons.Default.Savings, contentDescription = null, tint = Color.White)
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = "Set & Commit Spending on Portal",
                        fontSize = 14.sp,
                        fontWeight = FontWeight.Bold,
                        color = Color.White
                    )
                }

                Spacer(modifier = Modifier.height(8.dp))

                OutlinedButton(
                    onClick = onDismiss,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(44.dp),
                    shape = RoundedCornerShape(12.dp)
                ) {
                    Text("Cancel", color = Color.Gray)
                }
            }
        }
    }
}

@Composable
private fun BudgetTierChip(
    title: String,
    subtitle: String,
    isSelected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Surface(
        shape = RoundedCornerShape(10.dp),
        color = if (isSelected) PrimaryTeal else MaterialTheme.colorScheme.surface,
        modifier = modifier
            .clip(RoundedCornerShape(10.dp))
            .border(
                1.5.dp,
                if (isSelected) PrimaryTeal else Color(0xFFE2E8F0),
                RoundedCornerShape(10.dp)
            )
            .clickable { onClick() }
    ) {
        Column(
            modifier = Modifier.padding(horizontal = 8.dp, vertical = 8.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(
                text = title,
                fontSize = 11.sp,
                fontWeight = FontWeight.Bold,
                color = if (isSelected) Color.White else MaterialTheme.colorScheme.onSurface
            )
            Text(
                text = subtitle,
                fontSize = 9.sp,
                color = if (isSelected) Color.White.copy(alpha = 0.85f) else Color.Gray
            )
        }
    }
}

@Composable
private fun BudgetItemRow(
    icon: ImageVector,
    title: String,
    subtitle: String,
    amount: Double,
    onAmountChange: (Double) -> Unit
) {
    val indianCurrencyFormat = remember {
        NumberFormat.getCurrencyInstance(Locale("en", "IN")).apply {
            maximumFractionDigits = 0
        }
    }

    Card(
        shape = RoundedCornerShape(12.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        modifier = Modifier
            .fillMaxWidth()
            .border(1.dp, Color(0xFFE2E8F0), RoundedCornerShape(12.dp))
    ) {
        Column(modifier = Modifier.padding(12.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    modifier = Modifier.weight(1f),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(icon, contentDescription = null, tint = PrimaryTeal, modifier = Modifier.size(20.dp))
                    Spacer(modifier = Modifier.width(8.dp))
                    Column {
                        Text(title, fontWeight = FontWeight.Bold, fontSize = 12.sp)
                        Text(subtitle, fontSize = 10.sp, color = Color.Gray)
                    }
                }
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = indianCurrencyFormat.format(amount),
                    fontWeight = FontWeight.Bold,
                    fontSize = 13.sp,
                    color = PrimaryNavy
                )
            }

            Spacer(modifier = Modifier.height(6.dp))

            // Quick increment / decrement buttons
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.End,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text("Adjust: ", fontSize = 10.sp, color = Color.Gray)
                Spacer(modifier = Modifier.width(4.dp))
                AmountAdjustmentChip(label = "-₹5K", onClick = { onAmountChange((amount - 5000.0).coerceAtLeast(0.0)) })
                Spacer(modifier = Modifier.width(4.dp))
                AmountAdjustmentChip(label = "+₹5K", onClick = { onAmountChange(amount + 5000.0) })
                Spacer(modifier = Modifier.width(4.dp))
                AmountAdjustmentChip(label = "+₹15K", onClick = { onAmountChange(amount + 15000.0) })
            }
        }
    }
}

@Composable
private fun AmountAdjustmentChip(
    label: String,
    onClick: () -> Unit
) {
    Surface(
        shape = RoundedCornerShape(6.dp),
        color = Color(0xFFF1F5F9),
        modifier = Modifier
            .clip(RoundedCornerShape(6.dp))
            .clickable { onClick() }
    ) {
        Text(
            text = label,
            fontSize = 10.sp,
            fontWeight = FontWeight.Bold,
            color = PrimaryNavy,
            modifier = Modifier.padding(horizontal = 6.dp, vertical = 3.dp)
        )
    }
}

@Composable
private fun StepperButton(
    value: Int,
    onValueChange: (Int) -> Unit
) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        modifier = Modifier
            .background(Color(0xFFF1F5F9), RoundedCornerShape(6.dp))
            .padding(horizontal = 4.dp, vertical = 2.dp)
    ) {
        IconButton(
            onClick = { onValueChange(value - 1) },
            modifier = Modifier.size(22.dp)
        ) {
            Icon(Icons.Default.Remove, contentDescription = "Decrease", modifier = Modifier.size(12.dp), tint = PrimaryNavy)
        }
        Text(
            text = "$value",
            fontSize = 11.sp,
            fontWeight = FontWeight.Bold,
            color = PrimaryNavy,
            modifier = Modifier.padding(horizontal = 4.dp)
        )
        IconButton(
            onClick = { onValueChange(value + 1) },
            modifier = Modifier.size(22.dp)
        ) {
            Icon(Icons.Default.Add, contentDescription = "Increase", modifier = Modifier.size(12.dp), tint = PrimaryNavy)
        }
    }
}
