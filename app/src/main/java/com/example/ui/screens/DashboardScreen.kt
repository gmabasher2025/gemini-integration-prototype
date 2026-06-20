package com.example.ui.screens

import androidx.compose.animation.*
import androidx.compose.animation.core.*
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.Canvas
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.entity.UserProfile
import com.example.data.entity.CompletedProblem
import com.example.viewmodel.MainViewModel
import com.example.viewmodel.Screen
import com.example.util.AudioSynthManager
import com.example.util.SoundType

@Composable
fun DashboardScreen(viewModel: MainViewModel) {
    val profileState by viewModel.userProfile.collectAsState()
    val profile = profileState ?: UserProfile()
    
    val infiniteTransition = rememberInfiniteTransition(label = "StarAnimation")
    val starScale by infiniteTransition.animateFloat(
        initialValue = 0.95f,
        targetValue = 1.1f,
        animationSpec = infiniteRepeatable(
            animation = tween(1200, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ), label = "StarScale"
    )

    var selectedTabIndex by remember { mutableStateOf(0) } // 0 = Math Islands, 1 = Analytics Dash

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(
                brush = Brush.verticalGradient(
                    colors = listOf(
                        Color(0xFFE3F2FD), // Playful sky blue
                        Color(0xFFFFF9C4)  // Pastel yellow sunny floor
                    )
                )
            )
            .windowInsetsPadding(WindowInsets.safeDrawing)
            .padding(16.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        // Welcoming Top Header
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = 8.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Column {
                Text(
                    text = "Welcome Back,",
                    style = MaterialTheme.typography.titleMedium.copy(
                        color = Color(0xFF455A64),
                        fontWeight = FontWeight.Bold
                    )
                )
                Text(
                    text = "${profile.name} 🚀",
                    style = MaterialTheme.typography.headlineMedium.copy(
                        color = Color(0xFF1E88E5),
                        fontWeight = FontWeight.ExtraBold,
                        fontSize = 28.sp
                    ),
                    modifier = Modifier.testTag("user_profile_name")
                )
            }

            // Stars Vault Widget with subtle scale animation
            Card(
                colors = CardDefaults.cardColors(containerColor = Color(0xFFFFF176)),
                border = BorderStroke(3.dp, Color(0xFFFBC02D)),
                shape = RoundedCornerShape(24.dp),
                modifier = Modifier
                    .scale(starScale)
                    .clickable { viewModel.navigateTo(Screen.Profile) }
                    .testTag("stars_vault_button")
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 14.dp, vertical = 8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        imageVector = Icons.Default.Star,
                        contentDescription = "Stars Awarded",
                        tint = Color(0xFFFBC02D),
                        modifier = Modifier.size(24.dp)
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = "${profile.stars}",
                        fontSize = 18.sp,
                        fontWeight = FontWeight.ExtraBold,
                        color = Color(0xFF5D4037)
                    )
                }
            }
        }

        // Custom Kid-Friendly Segmented Pill Switcher
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = 12.dp)
                .background(Color.White.copy(alpha = 0.6f), RoundedCornerShape(24.dp))
                .border(2.dp, Color(0xFFECEFF1), RoundedCornerShape(24.dp))
                .padding(4.dp),
            horizontalArrangement = Arrangement.SpaceEvenly
        ) {
            Button(
                onClick = { selectedTabIndex = 0 },
                colors = ButtonDefaults.buttonColors(
                    containerColor = if (selectedTabIndex == 0) Color(0xFF1E88E5) else Color.Transparent,
                    contentColor = if (selectedTabIndex == 0) Color.White else Color(0xFF455A64)
                ),
                shape = RoundedCornerShape(20.dp),
                modifier = Modifier
                    .weight(1f)
                    .testTag("tab_islands_button")
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(imageVector = Icons.Default.Home, contentDescription = null, modifier = Modifier.size(16.dp))
                    Spacer(modifier = Modifier.width(6.dp))
                    Text("Math Islands", fontWeight = FontWeight.Bold, fontSize = 13.sp)
                }
            }

            Button(
                onClick = { selectedTabIndex = 1 },
                colors = ButtonDefaults.buttonColors(
                    containerColor = if (selectedTabIndex == 1) Color(0xFF1E88E5) else Color.Transparent,
                    contentColor = if (selectedTabIndex == 1) Color.White else Color(0xFF455A64)
                ),
                shape = RoundedCornerShape(20.dp),
                modifier = Modifier
                    .weight(1f)
                    .testTag("tab_analytics_button")
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(imageVector = Icons.Default.Info, contentDescription = null, modifier = Modifier.size(16.dp))
                    Spacer(modifier = Modifier.width(6.dp))
                    Text("Analytics", fontWeight = FontWeight.Bold, fontSize = 13.sp)
                }
            }
        }

        Spacer(modifier = Modifier.height(6.dp))

        if (selectedTabIndex == 0) {
            // Grid of Learning Islands
            LazyColumn(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth(),
                verticalArrangement = Arrangement.spacedBy(16.dp),
                contentPadding = PaddingValues(bottom = 16.dp)
            ) {
                item {
                    RetroAudioCenterPod()
                }

                item {
                    Text(
                        text = "Choose Your Math Island!",
                        style = MaterialTheme.typography.titleLarge.copy(
                            color = Color(0xFF37474F),
                            fontWeight = FontWeight.Black,
                            fontSize = 22.sp
                        ),
                        modifier = Modifier.padding(vertical = 4.dp)
                    )
                }

                // Stage 1 Island (Ages 3-5)
                item {
                    IslandCard(
                        title = "Numbers Island (Ages 3-5)",
                        subtitle = "Early Numeracy, subitizing stars & basic counting",
                        icon = Icons.Default.Face,
                        primaryColor = Color(0xFF4CAF50),
                        secondaryColor = Color(0xFFE8F5E9),
                        badgeText = "SOROBAN BEGINNER",
                        testTag = "numbers_island_card",
                        onClick = { viewModel.navigateTo(Screen.EarlyNumeracy) }
                    )
                }

                // Stage 2 Island (Ages 6-8)
                item {
                    IslandCard(
                        title = "Speed Palace (Ages 6-8)",
                        subtitle = "Flash Anzan, double-hand abacus & Vedic math math-magical tricks",
                        icon = Icons.Default.PlayArrow,
                        primaryColor = Color(0xFFE91E63),
                        secondaryColor = Color(0xFFFCE4EC),
                        badgeText = "ANZAN MATH RUNNER",
                        testTag = "speed_palace_card",
                        onClick = { viewModel.navigateTo(Screen.SpeedPalace) }
                    )
                }

                // Stage 2.5 Island (Ages 7+)
                item {
                    IslandCard(
                        title = "Mental Math Dojo (Ages 7+)",
                        subtitle = "World-class speed shortcuts (Trachtenberg rule, Vedic Nikhilam, Left-To-Right accrual) to multiply your IQ",
                        icon = Icons.Default.Done,
                        primaryColor = Color(0xFF1565C0),
                        secondaryColor = Color(0xFFE3F2FD),
                        badgeText = "WORLD CLASS TRAINING",
                        testTag = "mental_math_dojo_card",
                        onClick = { viewModel.navigateTo(Screen.MentalMath) }
                    )
                }

                // Stage 3 Island (Ages 9-10)
                item {
                    IslandCard(
                        title = "Olympiad Arena (Ages 9-10)",
                        subtitle = "Generative AI maths puzzle pipeline driven by Gemini!",
                        icon = Icons.Default.Star,
                        primaryColor = Color(0xFF00bcd4),
                        secondaryColor = Color(0xFFE0F7FA),
                        badgeText = "AI OLYMPIAD CHALLENGE",
                        testTag = "olympiad_arena_card",
                        onClick = { viewModel.navigateTo(Screen.OlympiadArena) }
                    )
                }

                // Interactive Tool
                item {
                    IslandCard(
                        title = "Abacus Playground",
                        subtitle = "Toggle Soroban or Suanpan interactively!",
                        icon = Icons.Default.Build,
                        primaryColor = Color(0xFFFF9800),
                        secondaryColor = Color(0xFFFFF3E0),
                        badgeText = "TOOLBOX SANDBOX",
                        testTag = "abacus_playground_card",
                        onClick = { viewModel.navigateTo(Screen.AbacusSandbox) }
                    )
                }

                // Achievement Trophy Cabinet
                item {
                    Card(
                        colors = CardDefaults.cardColors(containerColor = Color.White.copy(alpha = 0.85f)),
                        shape = RoundedCornerShape(20.dp),
                        border = BorderStroke(2.dp, Color(0xFFECEFF1)),
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(top = 8.dp)
                    ) {
                        Column(
                            modifier = Modifier.padding(16.dp)
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Icon(
                                    imageVector = Icons.Default.Home, // substituting as Trophy/Cabinet visual
                                    contentDescription = "Achievements",
                                    tint = Color(0xFFFFD54F),
                                    modifier = Modifier
                                        .size(28.dp)
                                        .background(Color(0xFFFFF9C4), CircleShape)
                                        .padding(4.dp)
                                )
                                Spacer(modifier = Modifier.width(8.dp))
                                Text(
                                    text = "My Achievements & Scores",
                                    fontSize = 18.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = Color(0xFF37474F)
                                )
                            }
                            
                            Divider(modifier = Modifier.padding(vertical = 12.dp), color = Color(0xFFECEFF1))
                            
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .horizontalScroll(rememberScrollState()),
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                ScoreItem(title = "Subitizing HS", score = profile.subitizingHighScore, color = Color(0xFF4CAF50))
                                ScoreItem(title = "Anzan HS", score = profile.anzanHighScore, color = Color(0xFFE91E63))
                                ScoreItem(title = "Olympiad Correct", score = profile.olympiadHighScore, color = Color(0xFF00bcd4))
                                ScoreItem(title = "Dojo HS", score = profile.mentalMathHighScore, color = Color(0xFF1565C0))
                            }

                            // Badge row labels
                            Text(
                                text = "My Trophies:",
                                fontSize = 14.sp,
                                fontWeight = FontWeight.Bold,
                                color = Color(0xFF546E7A),
                                modifier = Modifier.padding(top = 16.dp, bottom = 6.dp)
                            )

                            // Wrap row of visual badge badges
                            FlowRowBadges(badgesCsv = profile.unlockedBadgesCsv)
                        }
                    }
                }
            }
        } else {
            // Visual Analytics Dashboard Tab
            val completedHistory by viewModel.completedProblems.collectAsState()
            
            val earlyProblems = remember(completedHistory) { completedHistory.filter { it.module == "Early Numeracy" } }
            val speedProblems = remember(completedHistory) { completedHistory.filter { it.module == "Speed Palace" } }
            val olyProblems = remember(completedHistory) { completedHistory.filter { it.module == "Olympiad Arena" || it.module == "Olympiad" } }
            val dojoProblems = remember(completedHistory) { completedHistory.filter { it.module == "Mental Math Dojo" } }

            val dailyTarget = 10f

            val stats = remember(completedHistory) {
                listOf(
                    ModuleStats(
                        name = "Early Numeracy",
                        attempted = earlyProblems.size,
                        correct = earlyProblems.count { it.isCorrect },
                        accuracy = if (earlyProblems.isNotEmpty()) earlyProblems.count { it.isCorrect }.toFloat() / earlyProblems.size else 0f,
                        completionRate = (earlyProblems.size / dailyTarget).coerceAtMost(1f),
                        color = Color(0xFF4CAF50)
                    ),
                    ModuleStats(
                        name = "Speed Palace",
                        attempted = speedProblems.size,
                        correct = speedProblems.count { it.isCorrect },
                        accuracy = if (speedProblems.isNotEmpty()) speedProblems.count { it.isCorrect }.toFloat() / speedProblems.size else 0f,
                        completionRate = (speedProblems.size / dailyTarget).coerceAtMost(1f),
                        color = Color(0xFFE91E63)
                    ),
                    ModuleStats(
                        name = "Mental Math",
                        attempted = dojoProblems.size,
                        correct = dojoProblems.count { it.isCorrect },
                        accuracy = if (dojoProblems.isNotEmpty()) dojoProblems.count { it.isCorrect }.toFloat() / dojoProblems.size else 0f,
                        completionRate = (dojoProblems.size / dailyTarget).coerceAtMost(1f),
                        color = Color(0xFF1565C0)
                    ),
                    ModuleStats(
                        name = "Olympiad Arena",
                        attempted = olyProblems.size,
                        correct = olyProblems.count { it.isCorrect },
                        accuracy = if (olyProblems.isNotEmpty()) olyProblems.count { it.isCorrect }.toFloat() / olyProblems.size else 0f,
                        completionRate = (olyProblems.size / dailyTarget).coerceAtMost(1f),
                        color = Color(0xFF00BCD4)
                    )
                )
            }

            LazyColumn(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth()
                    .testTag("analytics_lazy_column"),
                verticalArrangement = Arrangement.spacedBy(16.dp),
                contentPadding = PaddingValues(bottom = 16.dp)
            ) {
                // Key metrics row
                item {
                    val totalAttempted = completedHistory.size
                    val totalCorrect = completedHistory.count { it.isCorrect }
                    val avgAccuracy = if (totalAttempted > 0) (totalCorrect.toFloat() / totalAttempted) * 100 else 0f
                    
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        SummaryMiniCard(
                            title = "Solved Total",
                            value = "$totalCorrect",
                            subtext = "out of $totalAttempted",
                            color = Color(0xFF1E88E5),
                            modifier = Modifier.weight(1f)
                        )
                        SummaryMiniCard(
                            title = "Avg Accuracy",
                            value = "${avgAccuracy.toInt()}%",
                            subtext = if (totalAttempted > 0) "Super Mathlete!" else "Start island quests!",
                            color = Color(0xFFFF9800),
                            modifier = Modifier.weight(1f)
                        )
                    }
                }

                // Chart comparison widget Card
                item {
                    Card(
                        colors = CardDefaults.cardColors(containerColor = Color.White),
                        shape = RoundedCornerShape(24.dp),
                        border = BorderStroke(2.dp, Color(0xFFECEFF1)),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(modifier = Modifier.padding(16.dp)) {
                            Text(
                                text = "Weekly Training Progress 📈",
                                fontSize = 16.sp,
                                fontWeight = FontWeight.Bold,
                                color = Color(0xFF37474F)
                            )
                            Spacer(modifier = Modifier.height(4.dp))
                            Text(
                                text = "Compares your daily Completion Goal versus Accuracy rate",
                                fontSize = 12.sp,
                                color = Color(0xFF78909C)
                            )
                            
                            Spacer(modifier = Modifier.height(12.dp))
                            
                            MathProgressChart(stats = stats)
                            
                            Spacer(modifier = Modifier.height(8.dp))
                            
                            // Legend
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.Center,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Box(modifier = Modifier.size(12.dp).background(Color(0xFFE0E0E0), RoundedCornerShape(2.dp)))
                                Spacer(modifier = Modifier.width(4.dp))
                                Text("Completion", fontSize = 11.sp, color = Color(0xFF546E7A))
                                Spacer(modifier = Modifier.width(16.dp))
                                Box(modifier = Modifier.size(12.dp).background(Color(0xFF1E88E5), RoundedCornerShape(2.dp)))
                                Spacer(modifier = Modifier.width(4.dp))
                                Text("Accuracy", fontSize = 11.sp, color = Color(0xFF546E7A))
                            }
                        }
                    }
                }

                item {
                    Text(
                        text = "Detailed Modules Mastery",
                        fontSize = 18.sp,
                        fontWeight = FontWeight.Black,
                        color = Color(0xFF37474F)
                    )
                }

                // Cards listing
                items(stats) { stat ->
                    ModuleMasteryCard(stat = stat)
                }

                // Recent questions completed feed
                item {
                    Row(
                        modifier = Modifier.fillMaxWidth().padding(top = 8.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text(
                            text = "Recent Task Feed",
                            fontSize = 18.sp,
                            fontWeight = FontWeight.Black,
                            color = Color(0xFF37474F)
                        )
                        if (completedHistory.isNotEmpty()) {
                            Text(
                                text = "Reset Stats 🧹",
                                fontSize = 12.sp,
                                fontWeight = FontWeight.Bold,
                                color = Color(0xFFD32F2F),
                                modifier = Modifier.clickable {
                                    viewModel.resetData()
                                }
                            )
                        }
                    }
                }

                if (completedHistory.isEmpty()) {
                    item {
                        Card(
                            colors = CardDefaults.cardColors(containerColor = Color.White.copy(alpha = 0.6f)),
                            shape = RoundedCornerShape(16.dp),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Column(
                                modifier = Modifier.padding(24.dp),
                                horizontalAlignment = Alignment.CenterHorizontally
                            ) {
                                Text(
                                    text = "Your training feed is empty!",
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 15.sp,
                                    color = Color(0xFF78909C)
                                )
                                Spacer(modifier = Modifier.height(4.dp))
                                Text(
                                    text = "Choose any math island from the first tab and solve some problems to see your performance feed live!",
                                    fontSize = 13.sp,
                                    color = Color(0xFF90A4AE),
                                    textAlign = TextAlign.Center
                                )
                            }
                        }
                    }
                } else {
                    items(completedHistory.take(8)) { problem ->
                        HistoryProblemRow(problem = problem)
                    }
                }
            }
        }
    }
}

@Composable
fun IslandCard(
    title: String,
    subtitle: String,
    icon: ImageVector,
    primaryColor: Color,
    secondaryColor: Color,
    badgeText: String,
    testTag: String,
    onClick: () -> Unit
) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .clickable { onClick() }
            .testTag(testTag),
        shape = RoundedCornerShape(24.dp),
        border = BorderStroke(4.dp, primaryColor),
        colors = CardDefaults.cardColors(containerColor = secondaryColor)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(18.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(56.dp)
                    .background(primaryColor, CircleShape)
                    .clip(CircleShape),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = icon,
                    contentDescription = null,
                    tint = Color.White,
                    modifier = Modifier.size(32.dp)
                )
            }
            Spacer(modifier = Modifier.width(16.dp))

            Column(modifier = Modifier.weight(1f)) {
                Box(
                    modifier = Modifier
                        .background(primaryColor, RoundedCornerShape(12.dp))
                        .padding(horizontal = 8.dp, vertical = 2.dp)
                ) {
                    Text(
                        text = badgeText,
                        color = Color.White,
                        fontSize = 10.sp,
                        fontWeight = FontWeight.Black
                    )
                }
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = title,
                    fontSize = 19.sp,
                    fontWeight = FontWeight.ExtraBold,
                    color = Color(0xFF263238)
                )
                Spacer(modifier = Modifier.height(2.dp))
                Text(
                    text = subtitle,
                    fontSize = 13.sp,
                    color = Color(0xFF546E7A),
                    lineHeight = 16.sp
                )
            }

            Icon(
                imageVector = Icons.Default.PlayArrow,
                contentDescription = "Go",
                tint = primaryColor,
                modifier = Modifier.size(28.dp)
            )
        }
    }
}

@Composable
fun ScoreItem(title: String, score: Int, color: Color) {
    Card(
        colors = CardDefaults.cardColors(containerColor = color.copy(alpha = 0.1f)),
        shape = RoundedCornerShape(14.dp),
        modifier = Modifier.width(96.dp)
    ) {
        Column(
            modifier = Modifier.padding(10.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(
                text = title,
                fontSize = 10.sp,
                fontWeight = FontWeight.Bold,
                color = Color(0xFF506874),
                textAlign = TextAlign.Center
            )
            Text(
                text = "$score",
                fontSize = 20.sp,
                fontWeight = FontWeight.ExtraBold,
                color = color
            )
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun FlowRowBadges(badgesCsv: String) {
    val badgeList = remember(badgesCsv) {
        badgesCsv.split(",").filter { it.isNotBlank() }
    }
    
    FlowRow(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        for (badge in badgeList) {
            Box(
                modifier = Modifier
                    .background(Color(0xFFECEFF1), RoundedCornerShape(16.dp))
                    .border(1.5.dp, Color(0xFFCFD8DC), RoundedCornerShape(16.dp))
                    .padding(horizontal = 12.dp, vertical = 6.dp)
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        imageVector = Icons.Default.CheckCircle,
                        contentDescription = null,
                        tint = Color(0xFFFFB300),
                        modifier = Modifier.size(14.dp)
                    )
                    Spacer(modifier = Modifier.width(4.dp))
                    Text(
                        text = badge,
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold,
                        color = Color(0xFF37474F)
                    )
                }
            }
        }
    }
}

data class ModuleStats(
    val name: String,
    val attempted: Int,
    val correct: Int,
    val accuracy: Float,      // 0.0 to 1.0
    val completionRate: Float, // 0.0 to 1.0 (based on a daily target of e.g. 10 problems)
    val color: Color
)

@Composable
fun SummaryMiniCard(
    title: String,
    value: String,
    subtext: String,
    color: Color,
    modifier: Modifier = Modifier
) {
    Card(
        colors = CardDefaults.cardColors(containerColor = Color.White),
        shape = RoundedCornerShape(20.dp),
        border = BorderStroke(2.dp, color.copy(alpha = 0.3f)),
        modifier = modifier
    ) {
        Column(
            modifier = Modifier.padding(14.dp)
        ) {
            Text(
                text = title,
                fontSize = 12.sp,
                color = Color(0xFF78909C),
                fontWeight = FontWeight.Bold
            )
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = value,
                fontSize = 24.sp,
                fontWeight = FontWeight.Black,
                color = color
            )
            Spacer(modifier = Modifier.height(2.dp))
            Text(
                text = subtext,
                fontSize = 11.sp,
                color = Color(0xFF90A4AE)
            )
        }
    }
}

@Composable
fun MathProgressChart(stats: List<ModuleStats>) {
    Canvas(
        modifier = Modifier
            .fillMaxWidth()
            .height(180.dp)
            .padding(horizontal = 8.dp)
    ) {
        val width = size.width
        val height = size.height
        val margin = 32.dp.toPx()
        val graphWidth = width - (margin * 2f)
        val graphHeight = height - (margin * 2f)
        
        // Draw baseline
        drawLine(
            color = Color(0xFFB0BEC5),
            start = Offset(margin, height - margin),
            end = Offset(width - margin, height - margin),
            strokeWidth = 2.dp.toPx()
        )
        
        // Horizontal grid lines at 25%, 50%, 75%, 100%
        val dashPathEffect = androidx.compose.ui.graphics.PathEffect.dashPathEffect(floatArrayOf(10f, 10f), 0f)
        for (i in 1..4) {
            val ratio = i.toFloat() / 4f
            val h = height - margin - (graphHeight * ratio)
            drawLine(
                color = Color(0xFFECEFF1),
                start = Offset(margin, h),
                end = Offset(width - margin, h),
                strokeWidth = 1.dp.toPx(),
                pathEffect = dashPathEffect
            )
        }
        
        val sizeCount = stats.size.toFloat()
        val barGroupSpacing = if (sizeCount > 0f) graphWidth / sizeCount else graphWidth
        val barWidth = 16.dp.toPx()
        
        stats.forEachIndexed { index, stat ->
            val idxFloat = index.toFloat()
            val centerX = margin + (barGroupSpacing * idxFloat) + (barGroupSpacing / 2f)
            
            // 1. Completion Bar (Left/Semi-transparent)
            val computedCompHeight = graphHeight * stat.completionRate
            val completionHeight = if (computedCompHeight < 6.dp.toPx()) 6.dp.toPx() else computedCompHeight
            val compLeft = centerX - barWidth - 3.dp.toPx()
            val compTop = height - margin - completionHeight
            drawRoundRect(
                color = stat.color.copy(alpha = 0.35f),
                topLeft = Offset(compLeft, compTop),
                size = androidx.compose.ui.geometry.Size(barWidth, completionHeight),
                cornerRadius = androidx.compose.ui.geometry.CornerRadius(4.dp.toPx())
            )
            
            // 2. Accuracy Bar (Right/Solid)
            val computedAccHeight = graphHeight * stat.accuracy
            val accuracyHeight = if (computedAccHeight < 6.dp.toPx()) 6.dp.toPx() else computedAccHeight
            val accLeft = centerX + 3.dp.toPx()
            val accTop = height - margin - accuracyHeight
            drawRoundRect(
                color = stat.color,
                topLeft = Offset(accLeft, accTop),
                size = androidx.compose.ui.geometry.Size(barWidth, accuracyHeight),
                cornerRadius = androidx.compose.ui.geometry.CornerRadius(4.dp.toPx())
            )
        }
    }
    
    // Simple text labels below canvas in Compose
    Row(
        modifier = Modifier.fillMaxWidth().padding(horizontal = 24.dp),
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        stats.forEach { stat ->
            Text(
                text = stat.name.split(" ")[0], // Shows "Early", "Speed", "Olympiad"
                fontSize = 11.sp,
                fontWeight = FontWeight.Bold,
                color = Color(0xFF546E7A),
                textAlign = TextAlign.Center,
                modifier = Modifier.weight(1f)
            )
        }
    }
}

@Composable
fun ModuleMasteryCard(stat: ModuleStats) {
    val accuracyPct = (stat.accuracy * 100).toInt()
    val completionPct = (stat.completionRate * 100).toInt()
    
    val levelBadge = when {
        stat.attempted == 0 -> "Incomplete 🌟"
        accuracyPct >= 85 -> "Math Wizard 🧙‍♂️✨"
        accuracyPct >= 65 -> "Soroban Explorer 🗺️"
        else -> "Abacus Apprentice 🌱"
    }

    Card(
        colors = CardDefaults.cardColors(containerColor = Color.White),
        shape = RoundedCornerShape(20.dp),
        border = BorderStroke(2.dp, stat.color.copy(alpha = 0.3f)),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(
            modifier = Modifier.padding(16.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Box(
                        modifier = Modifier
                            .size(10.dp)
                            .background(stat.color, CircleShape)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = stat.name,
                        fontSize = 16.sp,
                        fontWeight = FontWeight.ExtraBold,
                        color = Color(0xFF263238)
                    )
                }
                
                Box(
                    modifier = Modifier
                        .background(stat.color.copy(alpha = 0.1f), RoundedCornerShape(8.dp))
                        .padding(horizontal = 8.dp, vertical = 4.dp)
                ) {
                    Text(
                        text = levelBadge,
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold,
                        color = stat.color
                    )
                }
            }
            
            Spacer(modifier = Modifier.height(12.dp))
            
            Column(modifier = Modifier.fillMaxWidth()) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text("Completion Rate (Goal: 10)", fontSize = 12.sp, color = Color(0xFF78909C))
                    Text("${stat.attempted}/10 ($completionPct%)", fontSize = 12.sp, fontWeight = FontWeight.Bold, color = Color(0xFF263238))
                }
                Spacer(modifier = Modifier.height(4.dp))
                LinearProgressIndicator(
                    progress = stat.completionRate,
                    color = stat.color.copy(alpha = 0.6f),
                    trackColor = stat.color.copy(alpha = 0.1f),
                    modifier = Modifier.fillMaxWidth().height(8.dp).clip(RoundedCornerShape(4.dp))
                )
            }
            
            Spacer(modifier = Modifier.height(10.dp))

            Column(modifier = Modifier.fillMaxWidth()) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text("Accuracy Rate", fontSize = 12.sp, color = Color(0xFF78909C))
                    Text("$accuracyPct%", fontSize = 12.sp, fontWeight = FontWeight.Bold, color = Color(0xFF263238))
                }
                Spacer(modifier = Modifier.height(4.dp))
                LinearProgressIndicator(
                    progress = stat.accuracy,
                    color = stat.color,
                    trackColor = stat.color.copy(alpha = 0.1f),
                    modifier = Modifier.fillMaxWidth().height(8.dp).clip(RoundedCornerShape(4.dp))
                )
            }
        }
    }
}

@Composable
fun HistoryProblemRow(problem: CompletedProblem) {
    val tintColor = if (problem.isCorrect) Color(0xFF4CAF50) else Color(0xFFE91E63)
    val cardBg = if (problem.isCorrect) Color(0xFFE8F5E9) else Color(0xFFFCE4EC)

    Card(
        colors = CardDefaults.cardColors(containerColor = Color.White),
        shape = RoundedCornerShape(14.dp),
        border = BorderStroke(1.dp, Color(0xFFECEFF1)),
        modifier = Modifier.fillMaxWidth()
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(36.dp)
                    .background(cardBg, CircleShape),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = if (problem.isCorrect) Icons.Default.Check else Icons.Default.Close,
                    contentDescription = null,
                    tint = tintColor,
                    modifier = Modifier.size(18.dp)
                )
            }
            
            Spacer(modifier = Modifier.width(12.dp))
            
            Column(modifier = Modifier.weight(1f)) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(
                        text = problem.module,
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold,
                        color = Color(0xFF78909C)
                    )
                    
                    Text(
                        text = "Your: ${problem.userAnswer}",
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold,
                        color = if (problem.isCorrect) Color(0xFF2E7D32) else Color(0xFFC2185B)
                    )
                }
                Spacer(modifier = Modifier.height(2.dp))
                Text(
                    text = problem.question,
                    fontSize = 13.sp,
                    fontWeight = FontWeight.SemiBold,
                    color = Color(0xFF37474F),
                    maxLines = 1
                )
            }
        }
    }
}

@Composable
fun RetroAudioCenterPod() {
    var isMusicPlaying by remember { mutableStateOf(AudioSynthManager.isMusicOn) }
    var isSoundFxEnabled by remember { mutableStateOf(AudioSynthManager.isSoundFxOn) }

    val infiniteTransition = rememberInfiniteTransition(label = "audio_bars_infinite")
    
    // Create three animating heights for the music wave visualizer
    val barHeight1 by infiniteTransition.animateFloat(
        initialValue = 6f,
        targetValue = 24f,
        animationSpec = infiniteRepeatable(
            animation = tween(450, easing = LinearOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ), label = "bar1"
    )

    val barHeight2 by infiniteTransition.animateFloat(
        initialValue = 24f,
        targetValue = 8f,
        animationSpec = infiniteRepeatable(
            animation = tween(350, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ), label = "bar2"
    )

    val barHeight3 by infiniteTransition.animateFloat(
        initialValue = 10f,
        targetValue = 28f,
        animationSpec = infiniteRepeatable(
            animation = tween(550, easing = LinearEasing),
            repeatMode = RepeatMode.Reverse
        ), label = "bar3"
    )

    Card(
        colors = CardDefaults.cardColors(containerColor = Color.White.copy(alpha = 0.92f)),
        border = BorderStroke(2.dp, Color(0xFF00ACC1)),
        shape = RoundedCornerShape(20.dp),
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 4.dp)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(12.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp),
                modifier = Modifier.weight(1f)
            ) {
                // Retro speaker / Jukebox icon with subtle bounce
                Box(
                    modifier = Modifier
                        .size(44.dp)
                        .background(Color(0xFFE0F7FA), CircleShape)
                        .border(1.5.dp, Color(0xFF004D40), CircleShape),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = if (isMusicPlaying) "📻" else "🔇",
                        fontSize = 22.sp
                    )
                }

                Column {
                    Text(
                        text = "8-Bit Retro Audio Pod 🎵",
                        fontSize = 13.sp,
                        fontWeight = FontWeight.Bold,
                        color = Color(0xFF006064)
                    )
                    Text(
                        text = if (isMusicPlaying) "Playing: Math Nursery Loop" else "Press play for study music!",
                        fontSize = 11.sp,
                        color = Color(0xFF546E7A)
                    )
                }
            }

            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                // Animated soundwaves when music is playing
                if (isMusicPlaying) {
                    Row(
                        modifier = Modifier
                            .height(30.dp)
                            .padding(horizontal = 4.dp),
                        verticalAlignment = Alignment.Bottom,
                        horizontalArrangement = Arrangement.spacedBy(3.dp)
                    ) {
                        Box(modifier = Modifier.width(4.dp).height(barHeight1.dp).background(Color(0xFFE91E63), RoundedCornerShape(2.dp)))
                        Box(modifier = Modifier.width(4.dp).height(barHeight2.dp).background(Color(0xFF00ACC1), RoundedCornerShape(2.dp)))
                        Box(modifier = Modifier.width(4.dp).height(barHeight3.dp).background(Color(0xFFFFB300), RoundedCornerShape(2.dp)))
                    }
                }

                // Music toggle button
                IconButton(
                    onClick = {
                        if (isMusicPlaying) {
                            AudioSynthManager.stopBackgroundMusic()
                        } else {
                            AudioSynthManager.startBackgroundMusic()
                        }
                        isMusicPlaying = !isMusicPlaying
                        AudioSynthManager.playSound(SoundType.POWER_UP)
                    },
                    modifier = Modifier
                        .size(36.dp)
                        .background(if (isMusicPlaying) Color(0xFF00ACC1) else Color(0xFFECEFF1), CircleShape)
                ) {
                    Icon(
                        imageVector = if (isMusicPlaying) Icons.Default.PlayArrow else Icons.Default.Close,
                        contentDescription = "Toggle Music",
                        tint = if (isMusicPlaying) Color.White else Color(0xFF78909C),
                        modifier = Modifier.size(20.dp)
                    )
                }

                // Sound effects toggle button
                IconButton(
                    onClick = {
                        AudioSynthManager.isSoundFxOn = !AudioSynthManager.isSoundFxOn
                        isSoundFxEnabled = AudioSynthManager.isSoundFxOn
                        if (isSoundFxEnabled) {
                            AudioSynthManager.playSound(SoundType.CLICK)
                        }
                    },
                    modifier = Modifier
                        .size(36.dp)
                        .background(if (isSoundFxEnabled) Color(0xFFFFB300) else Color(0xFFECEFF1), CircleShape)
                ) {
                    Icon(
                        imageVector = Icons.Default.Notifications,
                        contentDescription = "Toggle Sound Effects",
                        tint = if (isSoundFxEnabled) Color.White else Color(0xFF78909C),
                        modifier = Modifier.size(18.dp)
                    )
                }
            }
        }
    }
}
