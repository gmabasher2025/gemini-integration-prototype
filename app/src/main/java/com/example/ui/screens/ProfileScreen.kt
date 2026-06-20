package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.Face
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Star
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.entity.UserProfile
import com.example.viewmodel.MainViewModel
import com.example.viewmodel.Screen

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ProfileScreen(viewModel: MainViewModel) {
    val profileState by viewModel.userProfile.collectAsState()
    val profile = profileState ?: UserProfile()
    
    val completedHistory by viewModel.completedProblems.collectAsState()

    var editingName by remember(profile.name) { mutableStateOf(profile.name) }
    var expandedAgeDropdown by remember { mutableStateOf(false) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(
                brush = Brush.verticalGradient(
                    colors = listOf(
                        Color(0xFFEDE7F6), // Warm lavender highlight
                        Color(0xFFD1C4E9)  // Lavender floor
                    )
                )
            )
            .windowInsetsPadding(WindowInsets.safeDrawing)
            .padding(16.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        // Toolbar
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            IconButton(
                onClick = { viewModel.navigateTo(Screen.Dashboard) },
                modifier = Modifier
                    .background(Color.White, CircleShape)
                    .testTag("profile_back_button")
            ) {
                Icon(
                    imageVector = Icons.Default.ArrowBack,
                    contentDescription = "Back",
                    tint = Color(0xFF5E35B1)
                )
            }

            Text(
                text = "My Star Profile 🌟",
                fontSize = 20.sp,
                fontWeight = FontWeight.Black,
                color = Color(0xFF4A148C)
            )

            Box(modifier = Modifier.size(40.dp)) // visual placeholder to center header
        }

        Spacer(modifier = Modifier.height(14.dp))

        LazyColumn(
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth(),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            // Personal Customization Card
            item {
                Card(
                    colors = CardDefaults.cardColors(containerColor = Color.White),
                    border = BorderStroke(2.dp, Color(0xFFB39DDB)),
                    shape = RoundedCornerShape(22.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(modifier = Modifier.padding(18.dp)) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Box(
                                modifier = Modifier
                                    .size(52.dp)
                                    .background(Color(0xFFFFD54F), CircleShape),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    imageVector = Icons.Default.Face,
                                    contentDescription = null,
                                    tint = Color(0xFF5D4037),
                                    modifier = Modifier.size(32.dp)
                                )
                            }
                            Spacer(modifier = Modifier.width(16.dp))
                            Column {
                                Text("MATH SAGE IN TRAINING", fontSize = 10.sp, fontWeight = FontWeight.Black, color = Color(0xFF7E57C2))
                                Text("Customize Character", fontSize = 17.sp, fontWeight = FontWeight.Bold, color = Color(0xFF311B92))
                            }
                        }

                        Divider(modifier = Modifier.padding(vertical = 14.dp), color = Color(0xFFEDE7F6))

                        // Character nickname text input
                        Text("Math Explorer Name:", fontSize = 12.sp, fontWeight = FontWeight.Bold, color = Color(0xFF5E35B1))
                        Spacer(modifier = Modifier.height(6.dp))
                        OutlinedTextField(
                            value = editingName,
                            onValueChange = {
                                editingName = it
                                viewModel.updateProfile(it, profile.ageGroup)
                            },
                            colors = OutlinedTextFieldDefaults.colors(
                                focusedBorderColor = Color(0xFF7E57C2),
                                unfocusedBorderColor = Color(0xFFD1C4E9)
                            ),
                            placeholder = { Text("Enter magical name...") },
                            singleLine = true,
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("edit_profile_name_input")
                        )

                        Spacer(modifier = Modifier.height(14.dp))

                        // Stage Select Button
                        Text("Active Learning Age Group:", fontSize = 12.sp, fontWeight = FontWeight.Bold, color = Color(0xFF5E35B1))
                        Spacer(modifier = Modifier.height(6.dp))

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            val stages = listOf("3-5 Yrs", "6-8 Yrs", "9-10 Yrs")
                            stages.forEachIndexed { idx, stageLabel ->
                                val active = profile.ageGroup == (idx + 1)
                                Box(
                                    modifier = Modifier
                                        .weight(1f)
                                        .clip(RoundedCornerShape(12.dp))
                                        .background(if (active) Color(0xFF7E57C2) else Color(0xFFEDE7F6))
                                        .clickable { viewModel.updateProfile(profile.name, idx + 1) }
                                        .padding(vertical = 10.dp),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Text(
                                        text = stageLabel,
                                        fontSize = 13.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = if (active) Color.White else Color(0xFF5E35B1)
                                    )
                                }
                            }
                        }
                    }
                }
            }

            // High Scores Tally Card
            item {
                Card(
                    colors = CardDefaults.cardColors(containerColor = Color.White),
                    border = BorderStroke(2.dp, Color(0xFFB39DDB)),
                    shape = RoundedCornerShape(22.dp)
                ) {
                    Column(modifier = Modifier.padding(18.dp)) {
                        Text(
                            text = "Scoreboard Analysis",
                            fontSize = 16.sp,
                            fontWeight = FontWeight.Bold,
                            color = Color(0xFF311B92)
                        )
                        Spacer(modifier = Modifier.height(10.dp))

                        ScoreRow(title = "Subitizing Score streak", score = profile.subitizingHighScore, limit = "10 to Unlock Badge")
                        ScoreRow(title = "Anzan Flashing speedruns", score = profile.anzanHighScore, limit = "10 to Unlock Badge")
                        ScoreRow(title = "Suanpan rod config runs", score = profile.suanpanHighScore, limit = "10 to Unlock Badge")
                        ScoreRow(title = "Olympiad Correct Answers", score = profile.olympiadHighScore, limit = "5 to Unlock Badge")
                    }
                }
            }

            // Historically Solved Questions History List
            item {
                Text(
                    text = "Olympiad Challenge Log (${completedHistory.size})",
                    fontSize = 15.sp,
                    fontWeight = FontWeight.Bold,
                    color = Color(0xFF4A148C),
                    modifier = Modifier.padding(top = 4.dp, bottom = 2.dp)
                )
            }

            if (completedHistory.isEmpty()) {
                item {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .background(Color.White.copy(alpha = 0.5f), RoundedCornerShape(16.dp))
                            .padding(24.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = "No problems solved yet! Solve Gemini riddles in the Olympiad Arena to expand your log! 🌠",
                            fontSize = 12.sp,
                            color = Color(0xFF7E57C2),
                            textAlign = TextAlign.Center
                        )
                    }
                }
            } else {
                items(completedHistory) { puzzle ->
                    Card(
                        colors = CardDefaults.cardColors(containerColor = Color.White),
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier.fillMaxWidth(),
                        border = BorderStroke(1.dp, Color(0xFFD1C4E9))
                    ) {
                        Column(modifier = Modifier.padding(12.dp)) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Box(
                                    modifier = Modifier
                                        .background(if (puzzle.isCorrect) Color(0xFFE8F5E9) else Color(0xFFFFEBEE), CircleShape)
                                        .padding(horizontal = 8.dp, vertical = 2.dp)
                                ) {
                                    Text(
                                        text = if (puzzle.isCorrect) "CORRECT" else "INCORRECT",
                                        fontSize = 9.sp,
                                        fontWeight = FontWeight.Black,
                                        color = if (puzzle.isCorrect) Color(0xFF2E7D32) else Color(0xFFC2185B)
                                    )
                                }
                                
                                Text(
                                    text = "Your Answer: ${puzzle.userAnswer}",
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = Color(0xFF5E35B1)
                                )
                            }
                            Spacer(modifier = Modifier.height(6.dp))
                            Text(
                                text = puzzle.question,
                                fontSize = 13.sp,
                                color = Color(0xFF37474F)
                            )
                        }
                    }
                }
            }

            // Reset Data Row
            item {
                Button(
                    onClick = { viewModel.resetData() },
                    colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFD32F2F)),
                    shape = RoundedCornerShape(16.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(50.dp)
                        .testTag("reset_all_data_button")
                ) {
                    Icon(imageVector = Icons.Default.Refresh, contentDescription = null)
                    Spacer(modifier = Modifier.width(8.dp))
                    Text("Reset All Progress Trophies", fontWeight = FontWeight.Bold)
                }
            }
        }
    }
}

@Composable
fun ScoreRow(title: String, score: Int, limit: String) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 8.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Column {
            Text(title, fontSize = 13.sp, fontWeight = FontWeight.Bold, color = Color(0xFF37474F))
            Text(limit, fontSize = 10.sp, color = Color(0xFF7E57C2))
        }

        Box(
            modifier = Modifier
                .background(Color(0xFFEDE7F6), CircleShape)
                .padding(horizontal = 12.dp, vertical = 6.dp)
        ) {
            Text(
                text = "$score",
                fontSize = 15.sp,
                fontWeight = FontWeight.Black,
                color = Color(0xFF5E35B1)
            )
        }
    }
}
