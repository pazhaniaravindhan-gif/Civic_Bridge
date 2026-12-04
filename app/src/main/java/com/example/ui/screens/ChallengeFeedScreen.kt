package com.example.ui.screens

import androidx.compose.foundation.background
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
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.Clear
import androidx.compose.material.icons.filled.FilterList
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.entity.ChallengeEntity
import com.example.data.entity.UserEntity
import com.example.data.model.ChallengeCategory
import com.example.data.model.ChallengeStatus
import com.example.data.model.Role
import com.example.data.repository.AppRepository
import com.example.ui.theme.AccentSaffron
import com.example.ui.theme.PrimaryTeal
import com.example.ui.theme.SecondaryContainer

@Composable
fun ChallengeFeedScreen(
    repository: AppRepository,
    currentUser: UserEntity? = null,
    onNavigateToDetail: (String) -> Unit,
    onNavigateToReport: () -> Unit,
    onBack: () -> Unit
) {
    val allChallenges by repository.allChallenges.collectAsState(initial = emptyList())
    val isFaculty = currentUser?.role == Role.FACULTY_MENTOR || currentUser?.role == Role.UNIVERSITY_HEI
    val isStudent = currentUser?.role == Role.STUDENT

    var searchQuery by remember { mutableStateOf("") }
    var selectedCategory by remember { mutableStateOf<ChallengeCategory?>(null) }
    var selectedDistrict by remember { mutableStateOf<String?>(null) }
    var districtMenuExpanded by remember { mutableStateOf(false) }

    val filteredChallenges = allChallenges.filter { ch ->
        val matchesQuery = searchQuery.isEmpty() ||
                ch.title.contains(searchQuery, ignoreCase = true) ||
                ch.description.contains(searchQuery, ignoreCase = true) ||
                ch.district.contains(searchQuery, ignoreCase = true)
        val matchesCategory = selectedCategory == null || ch.category == selectedCategory
        val matchesDistrict = selectedDistrict == null || ch.district.equals(selectedDistrict, ignoreCase = true)

        matchesQuery && matchesCategory && matchesDistrict
    }.sortedByDescending { it.priorityScore }

    val scrollState = rememberScrollState()

    Scaffold(
        floatingActionButton = {
            if (!isFaculty && !isStudent) {
                FloatingActionButton(
                    onClick = onNavigateToReport,
                    containerColor = AccentSaffron,
                    contentColor = Color.White,
                    modifier = Modifier.testTag("feed_fab_report")
                ) {
                    Icon(Icons.Default.Add, contentDescription = "Report Problem")
                }
            }
        }
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .background(MaterialTheme.colorScheme.background)
                .padding(padding)
        ) {
            // Search Bar & Filter header
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(MaterialTheme.colorScheme.surface)
                    .padding(horizontal = 16.dp, vertical = 10.dp)
            ) {
                OutlinedTextField(
                    value = searchQuery,
                    onValueChange = { searchQuery = it },
                    placeholder = { Text("Search by problem, district, or keyword...") },
                    leadingIcon = {
                        Icon(Icons.Default.Search, contentDescription = null, tint = PrimaryTeal)
                    },
                    trailingIcon = {
                        if (searchQuery.isNotEmpty()) {
                            IconButton(onClick = { searchQuery = "" }) {
                                Icon(Icons.Default.Clear, contentDescription = "Clear")
                            }
                        }
                    },
                    modifier = Modifier.fillMaxWidth().testTag("feed_search_input"),
                    shape = RoundedCornerShape(12.dp),
                    singleLine = true
                )

                Spacer(modifier = Modifier.height(10.dp))

                // District Dropdown Pill & Category Scrollable row
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    // District Dropdown
                    Box {
                        Surface(
                            shape = RoundedCornerShape(20.dp),
                            color = if (selectedDistrict != null) PrimaryTeal else Color(0xFFE2E8F0),
                            modifier = Modifier
                                .clickable { districtMenuExpanded = true }
                                .padding(end = 8.dp)
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Icon(
                                    imageVector = Icons.Default.FilterList,
                                    contentDescription = null,
                                    tint = if (selectedDistrict != null) Color.White else Color.DarkGray,
                                    modifier = Modifier.size(14.dp)
                                )
                                Spacer(modifier = Modifier.width(4.dp))
                                Text(
                                    text = selectedDistrict ?: "All Districts",
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = if (selectedDistrict != null) Color.White else Color.DarkGray
                                )
                            }
                        }

                        DropdownMenu(
                            expanded = districtMenuExpanded,
                            onDismissRequest = { districtMenuExpanded = false },
                            modifier = Modifier.height(280.dp)
                        ) {
                            DropdownMenuItem(
                                text = { Text("All Districts (Jharkhand)") },
                                onClick = {
                                    selectedDistrict = null
                                    districtMenuExpanded = false
                                }
                            )
                            JHARKHAND_DISTRICTS.forEach { dist ->
                                DropdownMenuItem(
                                    text = { Text(dist) },
                                    onClick = {
                                        selectedDistrict = dist
                                        districtMenuExpanded = false
                                    }
                                )
                            }
                        }
                    }

                    // Category Horizontal Filter Pills
                    Row(
                        modifier = Modifier
                            .weight(1f)
                            .horizontalScroll(scrollState),
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Surface(
                            shape = RoundedCornerShape(20.dp),
                            color = if (selectedCategory == null) PrimaryTeal else Color(0xFFE2E8F0),
                            modifier = Modifier.clickable { selectedCategory = null }
                        ) {
                            Text(
                                text = "All Domains",
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Bold,
                                color = if (selectedCategory == null) Color.White else Color.DarkGray,
                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp)
                            )
                        }

                        ChallengeCategory.values().forEach { cat ->
                            val isSel = selectedCategory == cat
                            Surface(
                                shape = RoundedCornerShape(20.dp),
                                color = if (isSel) PrimaryTeal else Color(0xFFE2E8F0),
                                modifier = Modifier.clickable { selectedCategory = cat }
                            ) {
                                Text(
                                    text = cat.displayName,
                                    fontSize = 11.sp,
                                    fontWeight = if (isSel) FontWeight.Bold else FontWeight.Normal,
                                    color = if (isSel) Color.White else Color.DarkGray,
                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp)
                                )
                            }
                        }
                    }
                }
            }

            // Results List
            LazyColumn(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(horizontal = 16.dp, vertical = 10.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                item {
                    Text(
                        text = "Showing ${filteredChallenges.size} Grassroots Challenges (Sorted by Priority)",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        fontWeight = FontWeight.SemiBold
                    )
                }

                if (filteredChallenges.isEmpty()) {
                    item {
                        Card(
                            shape = RoundedCornerShape(12.dp),
                            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                            modifier = Modifier.fillMaxWidth().padding(top = 20.dp)
                        ) {
                            Column(
                                modifier = Modifier.padding(24.dp),
                                horizontalAlignment = Alignment.CenterHorizontally
                            ) {
                                Text("No challenges found matching your filters.", fontWeight = FontWeight.Bold)
                                Spacer(modifier = Modifier.height(6.dp))
                                Text("Try selecting a different district or category.", fontSize = 12.sp, color = Color.Gray)
                            }
                        }
                    }
                }

                items(filteredChallenges) { challenge ->
                    ChallengeListItem(
                        challenge = challenge,
                        onClick = { onNavigateToDetail(challenge.id) }
                    )
                }

                item {
                    Spacer(modifier = Modifier.height(70.dp))
                }
            }
        }
    }
}
