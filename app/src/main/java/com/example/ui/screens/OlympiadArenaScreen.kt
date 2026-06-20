package com.example.ui.screens

import androidx.compose.animation.*
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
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
import com.example.viewmodel.MainViewModel
import com.example.viewmodel.Screen

@Composable
fun OlympiadArenaScreen(viewModel: MainViewModel) {
    val loading by viewModel.olympiadLoading.collectAsState()
    val problem by viewModel.olympiadProblem.collectAsState()
    val selectedIndex by viewModel.olympiadSelectedIdx.collectAsState()
    val submitted by viewModel.olympiadSubmitted.collectAsState()
    val isCorrect by viewModel.olympiadIsCorrect.collectAsState()
    val currentStreak by viewModel.olympiadScore.collectAsState()
    val explanationExpanded by viewModel.olympiadExplanationExpanded.collectAsState()

    val profile by viewModel.userProfile.collectAsState()
    val starCount = profile?.stars ?: 0

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(
                brush = Brush.verticalGradient(
                    colors = listOf(
                        Color(0xFFE0F7FA), // Soft Neon teal
                        Color(0xFFE1F5FE)  // Soft air force blue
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
                    .testTag("olympiad_back_button")
            ) {
                Icon(
                    imageVector = Icons.Default.ArrowBack,
                    contentDescription = "Back",
                    tint = Color(0xFF00838F)
                )
            }

            Text(
                text = "Olympiad Arena 🏆",
                fontSize = 21.sp,
                fontWeight = FontWeight.Black,
                color = Color(0xFF006064)
            )

            Box(
                modifier = Modifier
                    .background(Color(0xFFFFF9C4), RoundedCornerShape(12.dp))
                    .border(1.5.dp, Color(0xFFFBC02D), RoundedCornerShape(12.dp))
                    .padding(horizontal = 10.dp, vertical = 6.dp)
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        imageVector = Icons.Default.Star,
                        contentDescription = "Stars",
                        tint = Color(0xFFFBC02D),
                        modifier = Modifier.size(16.dp)
                    )
                    Spacer(modifier = Modifier.width(4.dp))
                    Text(
                        text = "$starCount",
                        fontWeight = FontWeight.ExtraBold,
                        color = Color(0xFF5D4037),
                        fontSize = 13.sp
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(14.dp))

        if (loading) {
            // Space wizard loading status
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .weight(1f),
                verticalArrangement = Arrangement.Center,
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                CircularProgressIndicator(
                    color = Color(0xFF00ACC1),
                    strokeWidth = 5.dp,
                    modifier = Modifier.size(64.dp)
                )
                Spacer(modifier = Modifier.height(24.dp))
                Text(
                    text = "Connecting to Gemini Math Sorcerers... ✨",
                    fontSize = 17.sp,
                    fontWeight = FontWeight.Bold,
                    color = Color(0xFF006064),
                    textAlign = TextAlign.Center
                )
                Text(
                    text = "Designing a unique math-logical riddle just for you!",
                    fontSize = 13.sp,
                    color = Color(0xFF546E7A),
                    textAlign = TextAlign.Center,
                    modifier = Modifier.padding(top = 8.dp, start = 12.dp, end = 12.dp)
                )
            }
        } else if (problem != null) {
            val prob = problem!!
            LazyColumn(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth(),
                verticalArrangement = Arrangement.spacedBy(14.dp),
                contentPadding = PaddingValues(bottom = 16.dp)
            ) {
                // Streak Card Header
                item {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .background(Color(0xFF006064), RoundedCornerShape(16.dp))
                            .padding(12.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(
                                imageVector = Icons.Default.Star,
                                contentDescription = null,
                                tint = Color(0xFFFFF176),
                                modifier = Modifier.size(20.dp)
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                text = "Current Streak",
                                color = Color.White,
                                fontSize = 13.sp,
                                fontWeight = FontWeight.Bold
                            )
                        }
                        Text(
                            text = "$currentStreak Wins",
                            color = Color(0xFF80DEEA),
                            fontSize = 16.sp,
                            fontWeight = FontWeight.Black
                        )
                    }
                }

                // Collapsible Olympiad Master Instructions & Tips
                item {
                    var isOlympiadGuideExpanded by remember { mutableStateOf(false) }
                    Card(
                        colors = CardDefaults.cardColors(containerColor = Color.White),
                        shape = RoundedCornerShape(14.dp),
                        border = BorderStroke(1.5.dp, Color(0xFF00ACC1).copy(alpha = 0.5f)),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(modifier = Modifier.padding(12.dp)) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clickable { isOlympiadGuideExpanded = !isOlympiadGuideExpanded },
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = "💡 Olympiad Guide: Master the Riddles",
                                    fontSize = 13.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = Color(0xFF00838F)
                                )
                                Text(
                                    text = if (isOlympiadGuideExpanded) "Collapse ▲" else "Expand ▼",
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = Color(0xFF00ACC1)
                                )
                            }

                            if (isOlympiadGuideExpanded) {
                                Spacer(modifier = Modifier.height(8.dp))
                                Text(
                                    text = "To get the best cognitive & mathematical performance:\n\n" +
                                            "• 🧐 **Read Broadly**: Olympiad problems designed by Gemini are lateral-thinking word riddles. Do not just look at numbers; look at the relationship between objects, shares, and symmetries.\n" +
                                            "• 📋 **Formulate First**: Try solving the puzzle on paper first before clicking any options. Rushing answers breaks your winning streak!\n" +
                                            "• 🧾 **Study the Magic Steps**: Once you submit an answer, always scroll to peek at the **Math Sorceror's Secrets** scroll. Reading the explanation trains your mathematical intuition for similar complex exams.",
                                    fontSize = 11.sp,
                                    color = Color(0xFF00838F),
                                    lineHeight = 16.sp
                                )
                            }
                        }
                    }
                }

                // Generative Math Problem Text Card
                item {
                    Card(
                        modifier = Modifier
                            .fillMaxWidth()
                            .border(3.dp, Color(0xFF00ACC1), RoundedCornerShape(22.dp)),
                        shape = RoundedCornerShape(22.dp),
                        colors = CardDefaults.cardColors(containerColor = Color.White)
                    ) {
                        Column(modifier = Modifier.padding(20.dp)) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Box(
                                    modifier = Modifier
                                        .size(32.dp)
                                        .background(Color(0xFFE0F7FA), CircleShape),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Icon(
                                        imageVector = Icons.Default.Info,
                                        contentDescription = null,
                                        tint = Color(0xFF00ACC1),
                                        modifier = Modifier.size(18.dp)
                                    )
                                }
                                Spacer(modifier = Modifier.width(10.dp))
                                Text(
                                    text = "Challenge Riddle",
                                    fontSize = 14.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = Color(0xFF00838F)
                                )
                            }
                            
                            Divider(modifier = Modifier.padding(vertical = 12.dp), color = Color(0xFFECEFF1))
                            
                            Text(
                                text = prob.question,
                                fontSize = 17.sp,
                                fontWeight = FontWeight.SemiBold,
                                color = Color(0xFF263238),
                                lineHeight = 24.sp,
                                modifier = Modifier.testTag("olympiad_question_text")
                            )
                        }
                    }
                }

                // Option Row Selections (4 total)
                item {
                    Column(
                        modifier = Modifier.fillMaxWidth(),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        prob.options.forEachIndexed { index, option ->
                            val isChosen = selectedIndex == index
                            val isCorrectAnswer = option == prob.correctAnswer

                            // Build color mapping depending on submission state
                            val containerCol = when {
                                submitted && isCorrectAnswer -> Color(0xFFE8F5E9)      // Right answer green
                                submitted && isChosen && !isCorrect -> Color(0xFFFFEBEE) // Wrong selection pink
                                isChosen -> Color(0xFFE0F7FA)                             // Chosen before submit
                                else -> Color.White
                            }

                            val borderCol = when {
                                submitted && isCorrectAnswer -> Color(0xFF4CAF50)
                                submitted && isChosen && !isCorrect -> Color(0xFFE51C23)
                                isChosen -> Color(0xFF00ACC1)
                                else -> Color(0xFFECEFF1)
                            }

                            val textCol = when {
                                submitted && isCorrectAnswer -> Color(0xFF1B5E20)
                                submitted && isChosen && !isCorrect -> Color(0xFFC2185B)
                                else -> Color(0xFF37474F)
                            }

                            Card(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clickable(enabled = !submitted) {
                                        viewModel.selectOlympiadChoice(index)
                                    }
                                    .testTag("olympiad_option_$index"),
                                shape = RoundedCornerShape(16.dp),
                                border = BorderStroke(2.5.dp, borderCol),
                                colors = CardDefaults.cardColors(containerColor = containerCol)
                            ) {
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(horizontal = 16.dp, vertical = 14.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.SpaceBetween
                                ) {
                                    Text(
                                        text = option,
                                        fontSize = 16.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = textCol,
                                        modifier = Modifier.weight(1f)
                                    )

                                    if (submitted) {
                                        if (isCorrectAnswer) {
                                            Icon(
                                                imageVector = Icons.Default.CheckCircle,
                                                contentDescription = "Correct Answer",
                                                tint = Color(0xFF43A047)
                                            )
                                        } else if (isChosen) {
                                            Icon(
                                                imageVector = Icons.Default.Warning,
                                                contentDescription = "Wrong Answer",
                                                tint = Color(0xFFD81B60)
                                            )
                                        }
                                    } else {
                                        RadioButton(
                                            selected = isChosen,
                                            onClick = { viewModel.selectOlympiadChoice(index) },
                                            colors = RadioButtonDefaults.colors(selectedColor = Color(0xFF00ACC1))
                                        )
                                    }
                                }
                            }
                        }
                    }
                }

                // Submission & Continues Row Button
                item {
                    Column(modifier = Modifier.fillMaxWidth()) {
                        if (!submitted) {
                            Button(
                                onClick = { viewModel.submitOlympiadAnswer() },
                                enabled = selectedIndex != null,
                                colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF0097A7)),
                                shape = RoundedCornerShape(16.dp),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(52.dp)
                                    .testTag("submit_olympiad_button")
                            ) {
                                Text(
                                    text = if (selectedIndex == null) "Choose One Answer" else "Submit Answer 🚀",
                                    fontSize = 16.sp,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                        } else {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                // Dynamic Magic scroll toggle button
                                Button(
                                    onClick = { viewModel.toggleOlympiadExplanation() },
                                    colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF00838F)),
                                    shape = RoundedCornerShape(16.dp),
                                    modifier = Modifier
                                        .weight(1f)
                                        .height(52.dp)
                                        .testTag("toggle_explanation_button")
                                ) {
                                    Row(verticalAlignment = Alignment.CenterVertically) {
                                        Icon(
                                            imageVector = if (explanationExpanded) Icons.Default.CheckCircle else Icons.Default.Info,
                                            contentDescription = null,
                                            modifier = Modifier.size(16.dp)
                                        )
                                        Spacer(modifier = Modifier.width(6.dp))
                                        Text(
                                            text = if (explanationExpanded) "Hide Steps" else "Scroll Magic Steps 🧾",
                                            fontSize = 12.sp,
                                            fontWeight = FontWeight.Bold
                                        )
                                    }
                                }

                                Button(
                                    onClick = { viewModel.loadNextOlympiadProblem() },
                                    colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF4CAF50)),
                                    shape = RoundedCornerShape(16.dp),
                                    modifier = Modifier
                                        .weight(1f)
                                        .height(52.dp)
                                        .testTag("next_olympiad_button")
                                ) {
                                    Text("Next Challenge 🏆", fontSize = 13.sp, fontWeight = FontWeight.Black)
                                }
                            }
                        }
                    }
                }

                // Expandable Sorcerer's Magic Scroll Explanation Box
                if (submitted && explanationExpanded) {
                    item {
                        Card(
                            colors = CardDefaults.cardColors(containerColor = Color(0xFFFFF9C4)), // scroll yellow
                            border = BorderStroke(2.dp, Color(0xFFFBC02D)),
                            shape = RoundedCornerShape(20.dp),
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("explanation_scroll_box")
                        ) {
                            Column(modifier = Modifier.padding(16.dp)) {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Icon(
                                        imageVector = Icons.Default.Star,
                                        contentDescription = null,
                                        tint = Color(0xFFF6C000),
                                        modifier = Modifier.size(24.dp)
                                    )
                                    Spacer(modifier = Modifier.width(8.dp))
                                    Text(
                                        text = "Math Sorceror's Secrets!",
                                        fontSize = 15.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = Color(0xFF5D4037)
                                    )
                                }
                                
                                Divider(modifier = Modifier.padding(vertical = 10.dp), color = Color(0xFFFBC02D).copy(alpha = 0.5f))
                                
                                Text(
                                    text = prob.visualExplanation,
                                    fontSize = 14.sp,
                                    lineHeight = 21.sp,
                                    color = Color(0xFF5D4037)
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}
