package com.example.ui.screens

import androidx.compose.animation.*
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.Star
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Warning
import androidx.compose.ui.text.style.TextDecoration
import com.example.model.AbacusMatrix
import com.example.viewmodel.MainViewModel
import com.example.viewmodel.Screen
import com.example.util.AudioSynthManager
import com.example.util.SoundType
import com.example.ui.components.KidFriendlyParticleConfetti

@Composable
fun EarlyNumeracyScreen(viewModel: MainViewModel) {
    var activeTab by remember { mutableStateOf(0) } // 0 = Subitizing Stars, 1 = Learn Abacus Basics
    
    val profile by viewModel.userProfile.collectAsState()
    val starCount = profile?.stars ?: 0

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(
                brush = Brush.verticalGradient(
                    colors = listOf(
                        Color(0xFFE8F5E9), // Pastel Green jungle canopy
                        Color(0xFFC8E6C9)  // Richer grass green
                    )
                )
            )
            .windowInsetsPadding(WindowInsets.safeDrawing)
            .padding(16.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        // Back toolbar
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            IconButton(
                onClick = { viewModel.navigateTo(Screen.Dashboard) },
                modifier = Modifier
                    .background(Color.White, CircleShape)
                    .testTag("back_to_dashboard_button")
            ) {
                Icon(
                    imageVector = Icons.Default.ArrowBack,
                    contentDescription = "Back",
                    tint = Color(0xFF2E7D32)
                )
            }

            Text(
                text = "Numbers Island 🏰",
                fontSize = 22.sp,
                fontWeight = FontWeight.Black,
                color = Color(0xFF1B5E20)
            )

            // Small star total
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

        Spacer(modifier = Modifier.height(16.dp))

        // Toggle Tabs
        val tabsList = listOf(
            "Counting ⭐",
            "Abacus 🧮",
            "Deduction 🍎",
            "Multiply ✖️",
            "Division ➗",
            "Rules 📐"
        )
        LazyRow(
            modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = 4.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            contentPadding = PaddingValues(horizontal = 4.dp)
        ) {
            itemsIndexed(tabsList) { idx, tabTitle ->
                val isSelected = activeTab == idx
                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(20.dp))
                        .background(if (isSelected) Color(0xFF1B5E20) else Color.White.copy(alpha = 0.9f))
                        .clickable { 
                            activeTab = idx 
                            AudioSynthManager.playSound(SoundType.CLICK)
                        }
                        .border(
                            2.dp,
                            if (isSelected) Color(0xFF1B5E20) else Color(0xFFA5D6A7),
                            RoundedCornerShape(20.dp)
                        )
                        .padding(horizontal = 14.dp, vertical = 8.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = tabTitle,
                        fontWeight = FontWeight.Bold,
                        fontSize = 13.sp,
                        color = if (isSelected) Color.White else Color(0xFF2E7D32)
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(12.dp))

        AnimatedContent(
            targetState = activeTab,
            label = "EarlyNumeracyTabTransitions",
            modifier = Modifier.weight(1f)
        ) { targetTab ->
            when (targetTab) {
                0 -> SubitizingStarsView(viewModel)
                1 -> SorobanTutorialView()
                2 -> DeductionSandboxView()
                3 -> MultiplicationSandboxView()
                4 -> DivisionSandboxView()
                else -> MathRulesView()
            }
        }
    }
}

@Composable
fun SubitizingStarsView(viewModel: MainViewModel) {
    val dots by viewModel.subitizingDots.collectAsState()
    val choices by viewModel.subitizingChoices.collectAsState()
    val score by viewModel.subitizingScore.collectAsState()
    val activeBebe by viewModel.subitizingActiveBebe.collectAsState()
    val message by viewModel.subitizingStatusMessage.collectAsState()
    var confettiTrigger by remember { mutableStateOf(0) }

    val starPalette = listOf(
        Color(0xFFFFC107), // Golden Gold
        Color(0xFFFF5722), // Orange Fire
        Color(0xFFE91E63), // Pink Candy
        Color(0xFF00BCD4), // Neon Sky
        Color(0xFF9C27B0)  // Magic Violet
    )

    Box(modifier = Modifier.fillMaxSize()) {
        Column(
            modifier = Modifier.fillMaxSize(),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
        Card(
            modifier = Modifier
                .fillMaxWidth()
                .weight(1.3f)
                .border(3.dp, Color(0xFF2E7D32), RoundedCornerShape(20.dp)),
            shape = RoundedCornerShape(20.dp),
            colors = CardDefaults.cardColors(containerColor = Color(0xFF0D1B2A)) // deep midnight blue
        ) {
            Box(modifier = Modifier.fillMaxSize()) {
                // Render custom stars
                Canvas(modifier = Modifier.fillMaxSize().testTag("subitizing_canvas")) {
                    for (dot in dots) {
                        val color = starPalette.getOrElse(dot.colorIdx) { Color.Yellow }
                        val px = dot.x * size.width
                        val py = dot.y * size.height

                        // Draw a cute star glowing circle
                        drawCircle(color = color.copy(alpha = 0.25f), radius = 22.dp.toPx(), center = Offset(px, py))
                        drawCircle(color = color, radius = 10.dp.toPx(), center = Offset(px, py))
                        
                        // Draw some highlights inside the bead
                        drawCircle(color = Color.White.copy(alpha = 0.6f), radius = 3.dp.toPx(), center = Offset(px - 3.dp.toPx(), py - 3.dp.toPx()))
                    }
                }
                
                Text(
                    text = "Observe in a flash!",
                    color = Color.White.copy(alpha = 0.5f),
                    modifier = Modifier
                        .align(Alignment.BottomCenter)
                        .padding(8.dp),
                    fontSize = 11.sp
                )
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        Text(
            text = "Count the shining star beads! How many do you see?",
            fontSize = 16.sp,
            fontWeight = FontWeight.Bold,
            color = Color(0xFF2E7D32),
            textAlign = TextAlign.Center,
            modifier = Modifier.padding(horizontal = 8.dp)
        )

        Spacer(modifier = Modifier.height(14.dp))

        // Options Row
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            val correctCount by viewModel.subitizingCorrectCount.collectAsState()
            for (choice in choices) {
                val isSelected = activeBebe == choice
                Button(
                    onClick = { 
                        viewModel.submitSubitizingChoice(choice)
                        if (choice == correctCount) {
                            AudioSynthManager.playSound(SoundType.CORRECT)
                            confettiTrigger++
                        } else {
                            AudioSynthManager.playSound(SoundType.WRONG)
                        }
                    },
                    shape = RoundedCornerShape(16.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = if (isSelected) Color(0xFFFF9800) else Color.White
                    ),
                    border = BorderStroke(3.dp, if (isSelected) Color(0xFFE65100) else Color(0xFF81C784)),
                    elevation = ButtonDefaults.buttonElevation(defaultElevation = 4.dp),
                    modifier = Modifier
                        .weight(1f)
                        .height(56.dp)
                        .testTag("subitizing_choice_button_$choice")
                ) {
                    Text(
                        text = "$choice",
                        fontSize = 24.sp,
                        fontWeight = FontWeight.ExtraBold,
                        color = if (isSelected) Color.White else Color(0xFF2E7D32)
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        // Solution and Steps how to solve for learning purpose
        val correctCount by viewModel.subitizingCorrectCount.collectAsState()
        if (activeBebe != null) {
            val isAnswerCorrect = activeBebe == correctCount
            Card(
                colors = CardDefaults.cardColors(
                    containerColor = if (isAnswerCorrect) Color(0xFFE8F5E9) else Color(0xFFFCE4EC)
                ),
                shape = RoundedCornerShape(14.dp),
                border = BorderStroke(1.5.dp, if (isAnswerCorrect) Color(0xFF81C784) else Color(0xFFF48FB1)),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(12.dp)) {
                    Text(
                        text = if (isAnswerCorrect) "🎉 Correct Solution!" else "💡 Learn How to Count This:",
                        fontWeight = FontWeight.Bold,
                        fontSize = 13.sp,
                        color = if (isAnswerCorrect) Color(0xFF1B5E20) else Color(0xFFC2185B)
                    )
                    Spacer(modifier = Modifier.height(6.dp))
                    Text(
                        text = "• **Initial Grouping**: Instead of counting one-by-one, split the stars in your mind into smaller clusters.\n" +
                               "• **Systematic Count**: There are exactly **$correctCount** stars glowing in the midnight sky box above.\n" +
                               "• **Quick Mental Formula**: Try to recognize this spatial shape! Recognizing patterns instantly is the secret core of fast subitizing arithmetic.",
                        fontSize = 12.sp,
                        color = Color(0xFF37474F),
                        lineHeight = 16.sp
                    )
                }
            }
            Spacer(modifier = Modifier.height(10.dp))
        }

        // Score tally and messages
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .background(Color.White.copy(alpha = 0.8f), RoundedCornerShape(16.dp))
                .border(2.dp, Color(0xFF81C784), RoundedCornerShape(16.dp))
                .padding(12.dp)
        ) {
            Column(
                modifier = Modifier.fillMaxWidth(),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Text(
                    text = if (message.isBlank()) "Consecutive Streak: ⭐ $score" else message,
                    fontSize = 15.sp,
                    fontWeight = FontWeight.Bold,
                    color = if (message.contains("correct", ignoreCase = true)) Color(0xFF2E7D32) else Color(0xFF37474F),
                    textAlign = TextAlign.Center
                )
            }
        }

        Spacer(modifier = Modifier.height(10.dp))

        // Collapsible Expert Guide & How-To-Use
        var isGuideExpanded by remember { mutableStateOf(false) }
        Card(
            colors = CardDefaults.cardColors(containerColor = Color.White.copy(alpha = 0.9f)),
            shape = RoundedCornerShape(12.dp),
            border = BorderStroke(1.5.dp, Color(0xFFA5D6A7)),
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(modifier = Modifier.padding(10.dp)) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable { isGuideExpanded = !isGuideExpanded },
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "💡 Subitizing Guide & Best Output",
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Bold,
                        color = Color(0xFF1B5E20)
                    )
                    Text(
                        text = if (isGuideExpanded) "Collapse ▲" else "Expand ▼",
                        fontSize = 10.sp,
                        fontWeight = FontWeight.Bold,
                        color = Color(0xFF2E7D32)
                    )
                }

                if (isGuideExpanded) {
                    Spacer(modifier = Modifier.height(6.dp))
                    Text(
                        text = "To get the absolute best visual subitizing output:\n\n" +
                                "• 👁️ **Do Not Count One-by-One**: Look at the group of stars instantly as a single pattern (like dots on dice or groups of 3 and 2).\n" +
                                "• ⚡ **Speed is Key**: Answer as quickly as possible. This forces your brain's right-hemisphere visual cortex to instantly subitize rather than reverting to slow verbal counting.\n" +
                                "• 🎯 **Build a Streak**: Try to reach a 10+ consecutive streak to earn bonus Stars and lock in your visual spatial estimation reflexes!",
                        fontSize = 11.sp,
                        color = Color(0xFF33691E),
                        lineHeight = 15.sp
                    )
                }
            }
        }
    }
    KidFriendlyParticleConfetti(trigger = confettiTrigger)
}
}

@Composable
fun SorobanTutorialView() {
    // Basic tutorial explaining CPA and how to count from 1 to 9 on a single 1-rod abacus!
    var trainingValue by remember { mutableStateOf(1) }

    val matrix = remember(trainingValue) {
        AbacusMatrix(isSuanpan = false, numRods = 1).apply {
            setRodValue(0, trainingValue)
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Color.White.copy(alpha = 0.75f), RoundedCornerShape(24.dp))
            .border(2.dp, Color(0xFF81C784), RoundedCornerShape(24.dp))
            .padding(16.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text(
            text = "My First Soroban Lesson 🧮",
            fontSize = 18.sp,
            fontWeight = FontWeight.ExtraBold,
            color = Color(0xFF1B5E20)
        )
        Text(
            text = "Let's learn how numbers are built! Use the controller below to select a value:",
            fontSize = 13.sp,
            color = Color(0xFF546E7A),
            textAlign = TextAlign.Center,
            modifier = Modifier.padding(vertical = 4.dp)
        )

        Spacer(modifier = Modifier.height(10.dp))

        // Numerical Selector Selector Row
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            for (i in 0..9) {
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .clip(CircleShape)
                        .background(if (trainingValue == i) Color(0xFF4CAF50) else Color(0xFFE8F5E9))
                        .clickable { trainingValue = i }
                        .padding(vertical = 8.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = "$i",
                        fontSize = 14.sp,
                        fontWeight = FontWeight.Bold,
                        color = if (trainingValue == i) Color.White else Color(0xFF2E7D32)
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(18.dp))

        // Drawing a customized single rod interactive interactive-abacus and Apple representations!
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .weight(1f),
            verticalAlignment = Alignment.CenterVertically
        ) {
            // Visual Apple CPA representation box!
            Column(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxHeight(),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.Center
            ) {
                Text(
                    text = "Pictorial Link (CPA)",
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Bold,
                    color = Color(0xFF78909C)
                )
                Spacer(modifier = Modifier.height(10.dp))

                if (trainingValue == 0) {
                    Text(
                        text = "Zero Apples! 🌌\nEmpty abacus beads",
                        fontSize = 15.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = Color(0xFF90A4AE),
                        textAlign = TextAlign.Center
                    )
                } else {
                    Box(
                        modifier = Modifier
                            .background(Color(0xFFFFF9C4), RoundedCornerShape(16.dp))
                            .padding(12.dp)
                    ) {
                        Text(
                            text = "🍎 ".repeat(trainingValue).trim(),
                            fontSize = 32.sp,
                            lineHeight = 40.sp,
                            textAlign = TextAlign.Center
                        )
                    }
                }

                Spacer(modifier = Modifier.height(10.dp))
                Text(
                    text = "= $trainingValue",
                    fontSize = 26.sp,
                    fontWeight = FontWeight.Black,
                    color = Color(0xFF1B5E20)
                )
            }

            // High Performance 1-rod Abacus paint rendering surface!
            Column(
                modifier = Modifier
                    .weight(1.1f)
                    .fillMaxHeight(),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.Center
            ) {
                Text(
                    text = "Japanese Rod Layout",
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Bold,
                    color = Color(0xFF78909C)
                )
                Spacer(modifier = Modifier.height(8.dp))

                Box(
                    modifier = Modifier
                        .size(100.dp, 200.dp)
                        .background(Color(0xFF8D6E63), RoundedCornerShape(12.dp)) // wooden frame
                        .border(4.dp, Color(0xFF5D4037), RoundedCornerShape(12.dp))
                        .padding(horizontal = 8.dp, vertical = 6.dp)
                ) {
                    Canvas(modifier = Modifier.fillMaxSize()) {
                        val frameW = size.width
                        val frameH = size.height

                        // Draw metal rod (axis line)
                        drawLine(
                            color = Color(0xFFB0BEC5),
                            start = Offset(frameW / 2, 0f),
                            end = Offset(frameW / 2, frameH),
                            strokeWidth = 6.dp.toPx()
                        )

                        // Draw horizontal beam divider
                        val dividerY = frameH * 0.28f
                        drawLine(
                            color = Color(0xFF3E2723),
                            start = Offset(0f, dividerY),
                            end = Offset(frameW, dividerY),
                            strokeWidth = 5.dp.toPx()
                        )

                        // Upper bead (worth 5 points)
                        // If selected value >= 5, bead is active (pushed DOWNward toward beam)
                        val isUpperActive = trainingValue >= 5
                        val beadW = 44.dp.toPx()
                        val beadH = 22.dp.toPx()
                        val upperBeadY = if (isUpperActive) dividerY - beadH - 4.dp.toPx() else 6.dp.toPx()

                        // Paint definitions
                        drawRect(
                            color = Color(0xFFFFB300),
                            topLeft = Offset((frameW - beadW) / 2, upperBeadY),
                            size = androidx.compose.ui.geometry.Size(beadW, beadH),
                        )
                        // light effect
                        drawRect(
                            color = Color.White.copy(alpha = 0.4f),
                            topLeft = Offset((frameW - beadW) / 2 + 3.dp.toPx(), upperBeadY + 2.dp.toPx()),
                            size = androidx.compose.ui.geometry.Size(6.dp.toPx(), beadH - 4.dp.toPx()),
                        )

                        // Lower beads (each worth 1 point, max 4 beads)
                        val activeLowerCount = trainingValue % 5
                        for (j in 1..4) {
                            val isActive = j <= activeLowerCount
                            // If active, pushed UPward toward the beam. If inactive, pushed DOWN to floor.
                            val lowerBeadY = if (isActive) {
                                dividerY + 6.dp.toPx() + (j - 1) * (beadH + 2.dp.toPx())
                            } else {
                                frameH - beadH - (4 - j) * (beadH + 2.dp.toPx()) - 4.dp.toPx()
                            }

                            drawRect(
                                color = Color(0xFFFFD54F),
                                topLeft = Offset((frameW - beadW) / 2, lowerBeadY),
                                size = androidx.compose.ui.geometry.Size(beadW, beadH)
                            )
                            drawRect(
                                color = Color.White.copy(alpha = 0.4f),
                                topLeft = Offset((frameW - beadW) / 2 + 3.dp.toPx(), lowerBeadY + 2.dp.toPx()),
                                size = androidx.compose.ui.geometry.Size(6.dp.toPx(), beadH - 4.dp.toPx())
                            )
                        }
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(10.dp))

        // Collapsible Expert Guide & How-To-Use
        var isTutorialGuideExpanded by remember { mutableStateOf(false) }
        Card(
            colors = CardDefaults.cardColors(containerColor = Color.White.copy(alpha = 0.95f)),
            shape = RoundedCornerShape(12.dp),
            border = BorderStroke(1.5.dp, Color(0xFFA5D6A7)),
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(modifier = Modifier.padding(10.dp)) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable { isTutorialGuideExpanded = !isTutorialGuideExpanded },
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "💡 How to Read the Beads?",
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Bold,
                        color = Color(0xFF1B5E20)
                    )
                    Text(
                        text = if (isTutorialGuideExpanded) "Collapse ▲" else "Expand ▼",
                        fontSize = 10.sp,
                        fontWeight = FontWeight.Bold,
                        color = Color(0xFF2E7D32)
                    )
                }

                if (isTutorialGuideExpanded) {
                    Spacer(modifier = Modifier.height(6.dp))
                    Text(
                        text = "To get the best conceptual output from this CPA block:\n\n" +
                                "• 🍎 **CPA Link**: Observe the Concrete physical apples link directly to the Pictorial symbol and Abstract ($trainingValue) number.\n" +
                                "• 👑 **Upper Bead (5)**: Pushed downward (active) only for values 5, 6, 7, 8, and 9.\n" +
                                "• 🔘 **Lower Beads (1-4)**: Pushed upward (active) based on the remainder of the number. For example, 7 = 1 upper active (5) + 2 lowers active (2).",
                        fontSize = 11.sp,
                        color = Color(0xFF33691E),
                        lineHeight = 15.sp
                    )
                }
            }
        }
    }
}

@Composable
fun DeductionSandboxView() {
    var numA by remember { mutableStateOf(5) }
    var numB by remember { mutableStateOf(2) }
    var selectedChoice by remember { mutableStateOf<Int?>(null) }
    var hasChecked by remember { mutableStateOf(false) }
    var streak by remember { mutableStateOf(0) }
    var message by remember { mutableStateOf("") }
    var confettiTrigger by remember { mutableStateOf(0) }

    val answer = numA - numB
    val choices = remember(numA, numB) {
        val list = mutableSetOf(answer)
        while (list.size < 3) {
            val distractor = ((answer - 2)..(answer + 3)).random().coerceIn(1..10)
            list.add(distractor)
        }
        list.toList().sorted()
    }

    Box(modifier = Modifier.fillMaxSize()) {
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .background(Color.White.copy(alpha = 0.8f), RoundedCornerShape(24.dp))
                .border(2.dp, Color(0xFF81C784), RoundedCornerShape(24.dp))
                .padding(14.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            item {
                Text(
                    text = "Subtracting Apples (Deduction) 🍎",
                    fontSize = 18.sp,
                    fontWeight = FontWeight.ExtraBold,
                    color = Color(0xFF1B5E20)
                )
                Text(
                    text = "Let's take away from our pile of apples! How many are left over?",
                    fontSize = 12.sp,
                    color = Color(0xFF546E7A),
                    textAlign = TextAlign.Center
                )
            }

            // Main Physical Layout Box
            item {
                Card(
                    colors = CardDefaults.cardColors(containerColor = Color(0xFFF1F8E9)),
                    border = BorderStroke(2.dp, Color(0xFFC5E1A5)),
                    shape = RoundedCornerShape(16.dp),
                    modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp)
                ) {
                    Column(
                        modifier = Modifier.padding(14.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Text(
                            text = "We started with $numA active red apples:",
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Bold,
                            color = Color(0xFF558B2F)
                        )
                        Spacer(modifier = Modifier.height(6.dp))
                        Row(
                            horizontalArrangement = Arrangement.spacedBy(4.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            for (i in 0 until (numA - numB)) {
                                Text("🍎", fontSize = 28.sp)
                            }
                            for (i in 0 until numB) {
                                Text("🍏", fontSize = 28.sp, modifier = Modifier.background(Color.LightGray.copy(alpha = 0.2f), RoundedCornerShape(4.dp)))
                            }
                        }
                        Spacer(modifier = Modifier.height(6.dp))
                        Text(
                            text = "Cross out (or take away) exactly $numB apples (shown green 🍏)",
                            fontSize = 11.sp,
                            color = Color(0xFFE53935),
                            fontWeight = FontWeight.Medium
                        )
                    }
                }
            }

            // Equation Prompt
            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.Center,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "$numA  -  $numB  =  ",
                        fontSize = 28.sp,
                        fontWeight = FontWeight.Black,
                        color = Color(0xFF1B5E20)
                    )
                    Box(
                        modifier = Modifier
                            .size(50.dp)
                            .background(Color(0xFFE8F5E9), RoundedCornerShape(8.dp))
                            .border(2.dp, Color(0xFF81C784), RoundedCornerShape(8.dp)),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = if (selectedChoice == null) "?" else "$selectedChoice",
                            fontSize = 24.sp,
                            fontWeight = FontWeight.Black,
                            color = Color(0xFF2E7D32)
                        )
                    }
                }
            }

            // Choice Options Row
            item {
                Row(
                    modifier = Modifier.fillMaxWidth().padding(vertical = 8.dp),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    for (choice in choices) {
                        val isChoiceSelected = selectedChoice == choice
                        Button(
                            onClick = {
                                if (!hasChecked) {
                                    selectedChoice = choice
                                    AudioSynthManager.playSound(SoundType.CLICK)
                                }
                            },
                            colors = ButtonDefaults.buttonColors(
                                containerColor = if (isChoiceSelected) Color(0xFF4CAF50) else Color.White
                            ),
                            border = BorderStroke(2.dp, if (isChoiceSelected) Color(0xFF1B5E20) else Color(0xFFA5D6A7)),
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier.weight(1f).height(48.dp)
                        ) {
                            Text(
                                text = "$choice",
                                fontSize = 18.sp,
                                fontWeight = FontWeight.Bold,
                                color = if (isChoiceSelected) Color.White else Color(0xFF2E7D32)
                            )
                        }
                    }
                }
            }

            // Solution and Steps Card
            if (hasChecked && selectedChoice != null) {
                val isCorrect = selectedChoice == answer
                item {
                    Card(
                        colors = CardDefaults.cardColors(
                            containerColor = if (isCorrect) Color(0xFFE8F5E9) else Color(0xFFFCE4EC)
                        ),
                        shape = RoundedCornerShape(14.dp),
                        border = BorderStroke(1.5.dp, if (isCorrect) Color(0xFF81C784) else Color(0xFFF48FB1)),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(modifier = Modifier.padding(12.dp)) {
                            Text(
                                text = if (isCorrect) "🎉 Correct! Let's review the steps:" else "💡 Let's Learn the Solution Steps:",
                                fontWeight = FontWeight.Bold,
                                fontSize = 13.sp,
                                color = if (isCorrect) Color(0xFF1B5E20) else Color(0xFFC2185B)
                            )
                            Spacer(modifier = Modifier.height(6.dp))
                            Text(
                                text = "1. **Initial Amount**: We started with exactly **$numA** apples.\n" +
                                       "2. **The Deduction (Take Away)**: We ate or took away **$numB** unripe green apples (🍏).\n" +
                                       "3. **Count the Remainder**: Count the delicious red apples remaining: " +
                                       (1..answer).joinToString(", ") + ". There are exactly **$answer** left!\n" +
                                       "4. **Math Sentence**: So: $numA minus $numB is **$answer** ($numA - $numB = $answer)!",
                                fontSize = 12.sp,
                                color = Color(0xFF37474F),
                                lineHeight = 16.sp
                            )
                        }
                    }
                }
            }

            // Action Buttons
            item {
                Column(modifier = Modifier.fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    if (!hasChecked) {
                        Button(
                            onClick = {
                                if (selectedChoice != null) {
                                    hasChecked = true
                                    if (selectedChoice == answer) {
                                        streak++
                                        message = "Fantastic! $numA - $numB = $answer! ⭐ +3 Stars!"
                                        AudioSynthManager.playSound(SoundType.CORRECT)
                                        confettiTrigger++
                                    } else {
                                        streak = 0
                                        message = "Oops! Close, but the answer is $answer!"
                                        AudioSynthManager.playSound(SoundType.WRONG)
                                    }
                                }
                            },
                            enabled = selectedChoice != null,
                            colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF2E7D32)),
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier.fillMaxWidth().height(48.dp)
                        ) {
                            Text("Check Answer 🚀", fontWeight = FontWeight.Bold)
                        }
                    } else {
                        Button(
                            onClick = {
                                numA = (4..10).random()
                                numB = (1 until numA).random()
                                selectedChoice = null
                                hasChecked = false
                                message = ""
                                AudioSynthManager.playSound(SoundType.CLICK)
                            },
                            colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF4CAF50)),
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier.fillMaxWidth().height(48.dp)
                        ) {
                            Text("Next Deduction 🎯", fontWeight = FontWeight.Bold)
                        }
                    }

                    if (message.isNotEmpty()) {
                        Text(
                            text = message,
                            fontSize = 13.sp,
                            fontWeight = FontWeight.Bold,
                            color = if (message.contains("Fantastic")) Color(0xFF2E7D32) else Color(0xFFD81B60),
                            textAlign = TextAlign.Center,
                            modifier = Modifier.fillMaxWidth()
                        )
                    }

                    Text(
                        text = "Deduction Streak: ⭐ $streak",
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Medium,
                        color = Color(0xFF546E7A),
                        textAlign = TextAlign.Center,
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            }
        }
        KidFriendlyParticleConfetti(trigger = confettiTrigger)
    }
}

@Composable
fun MultiplicationSandboxView() {
    var groups by remember { mutableStateOf(3) }
    var perGroup by remember { mutableStateOf(2) }
    var selectedChoice by remember { mutableStateOf<Int?>(null) }
    var hasChecked by remember { mutableStateOf(false) }
    var streak by remember { mutableStateOf(0) }
    var message by remember { mutableStateOf("") }
    var confettiTrigger by remember { mutableStateOf(0) }

    val answer = groups * perGroup
    val choices = remember(groups, perGroup) {
        val list = mutableSetOf(answer)
        while (list.size < 3) {
            val distractor = ((answer - 3)..(answer + 4)).random().coerceIn(2..16)
            list.add(distractor)
        }
        list.toList().sorted()
    }

    Box(modifier = Modifier.fillMaxSize()) {
        LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .background(Color.White.copy(alpha = 0.8f), RoundedCornerShape(24.dp))
            .border(2.dp, Color(0xFF81C784), RoundedCornerShape(24.dp))
            .padding(14.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        item {
            Text(
                text = "Star Cookies (Multiplication) ✖️",
                fontSize = 18.sp,
                fontWeight = FontWeight.ExtraBold,
                color = Color(0xFF1B5E20)
            )
            Text(
                text = "Multiplication is just adding equal groups together!",
                fontSize = 12.sp,
                color = Color(0xFF546E7A),
                textAlign = TextAlign.Center
            )
        }

        // Groups Box
        item {
            Card(
                colors = CardDefaults.cardColors(containerColor = Color(0xFFE8F5E9)),
                border = BorderStroke(1.5.dp, Color(0xFFA5D6A7)),
                shape = RoundedCornerShape(16.dp),
                modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp)
            ) {
                Column(
                    modifier = Modifier.padding(14.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Text(
                        text = "We have $groups boxes. Each box package contains $perGroup cookies:",
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Bold,
                        color = Color(0xFF2E7D32)
                    )
                    Spacer(modifier = Modifier.height(10.dp))
                    
                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        for (g in 1..groups) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .background(Color.White, RoundedCornerShape(8.dp))
                                    .border(1.dp, Color(0xFFC8E6C9), RoundedCornerShape(8.dp))
                                    .padding(8.dp),
                                horizontalArrangement = Arrangement.Center,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = "Box $g: ",
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = Color(0xFF5D4037)
                                )
                                Spacer(modifier = Modifier.width(6.dp))
                                Text(
                                    text = "🍪 ".repeat(perGroup).trim(),
                                    fontSize = 20.sp
                                )
                            }
                        }
                    }
                }
            }
        }

        // Equation Prompt
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.Center,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "$groups  ×  $perGroup  =  ",
                    fontSize = 28.sp,
                    fontWeight = FontWeight.Black,
                    color = Color(0xFF1B5E20)
                )
                Box(
                    modifier = Modifier
                        .size(50.dp)
                        .background(Color(0xFFE8F5E9), RoundedCornerShape(8.dp))
                        .border(2.dp, Color(0xFF81C784), RoundedCornerShape(8.dp)),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = if (selectedChoice == null) "?" else "$selectedChoice",
                        fontSize = 24.sp,
                        fontWeight = FontWeight.Black,
                        color = Color(0xFF2E7D32)
                    )
                }
            }
        }

        // Choices
        item {
            Row(
                modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                for (choice in choices) {
                    val isChoiceSelected = selectedChoice == choice
                    Button(
                        onClick = {
                            if (!hasChecked) {
                                selectedChoice = choice
                            }
                        },
                        colors = ButtonDefaults.buttonColors(
                            containerColor = if (isChoiceSelected) Color(0xFF4CAF50) else Color.White
                        ),
                        border = BorderStroke(2.dp, if (isChoiceSelected) Color(0xFF1B5E20) else Color(0xFFA5D6A7)),
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier.weight(1f).height(48.dp)
                    ) {
                        Text(
                            text = "$choice",
                            fontSize = 18.sp,
                            fontWeight = FontWeight.Bold,
                            color = if (isChoiceSelected) Color.White else Color(0xFF2E7D32)
                        )
                    }
                }
            }
        }

        // Solution explanation Card
        if (hasChecked && selectedChoice != null) {
            val isCorrect = selectedChoice == answer
            item {
                Card(
                    colors = CardDefaults.cardColors(
                        containerColor = if (isCorrect) Color(0xFFE8F5E9) else Color(0xFFFCE4EC)
                    ),
                    shape = RoundedCornerShape(14.dp),
                    border = BorderStroke(1.5.dp, if (isCorrect) Color(0xFF81C784) else Color(0xFFF48FB1)),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(modifier = Modifier.padding(12.dp)) {
                        Text(
                            text = if (isCorrect) "🎉 Spot-on! Here are the steps how to solve it:" else "💡 Learn the Multiplication Steps:",
                            fontWeight = FontWeight.Bold,
                            fontSize = 13.sp,
                            color = if (isCorrect) Color(0xFF1B5E20) else Color(0xFFC2185B)
                        )
                        Spacer(modifier = Modifier.height(6.dp))
                        Text(
                            text = "1. **Identify the Groups**: We have exactly **$groups** equal boxes 📦.\n" +
                                   "2. **Count the Package**: Each box has **$perGroup** cookies 🍪.\n" +
                                   "3. **Write as Addition**: Instead of scaling up, simply add the boxes together step-by-step:\n" +
                                   "   • " + (1..groups).map { perGroup }.joinToString(" + ") + " = **$answer**!\n" +
                                   "4. **The Formula**: In mathematics, $groups groups of $perGroup is expressed as $groups × $perGroup = **$answer**!",
                            fontSize = 12.sp,
                            color = Color(0xFF37474F),
                            lineHeight = 16.sp
                        )
                    }
                }
            }
        }

        // Actions
        item {
            Column(modifier = Modifier.fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                if (!hasChecked) {
                    Button(
                        onClick = {
                            if (selectedChoice != null) {
                                hasChecked = true
                                if (selectedChoice == answer) {
                                    streak++
                                    message = "Good job! $groups × $perGroup = $answer! ⭐ +3 Stars!"
                                    AudioSynthManager.playSound(SoundType.CORRECT)
                                    confettiTrigger++
                                } else {
                                    streak = 0
                                    message = "Keep going! The answer is $answer!"
                                    AudioSynthManager.playSound(SoundType.WRONG)
                                }
                            }
                        },
                        enabled = selectedChoice != null,
                        colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF2E7D32)),
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier.fillMaxWidth().height(48.dp)
                    ) {
                        Text("Check Answer 🚀", fontWeight = FontWeight.Bold)
                    }
                } else {
                    Button(
                        onClick = {
                            groups = (2..4).random()
                            perGroup = (2..4).random()
                            selectedChoice = null
                            hasChecked = false
                            message = ""
                        },
                        colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF4CAF50)),
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier.fillMaxWidth().height(48.dp)
                    ) {
                        Text("Next Multiplication 🎯", fontWeight = FontWeight.Bold)
                    }
                }

                if (message.isNotEmpty()) {
                    Text(
                        text = message,
                        fontSize = 13.sp,
                        fontWeight = FontWeight.Bold,
                        color = if (message.contains("Good")) Color(0xFF2E7D32) else Color(0xFFD81B60),
                        textAlign = TextAlign.Center,
                        modifier = Modifier.fillMaxWidth()
                    )
                }

                Text(
                    text = "Multiplication Streak: ⭐ $streak",
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Medium,
                    color = Color(0xFF546E7A),
                    textAlign = TextAlign.Center,
                    modifier = Modifier.fillMaxWidth()
                )
            }
        }
    }
    KidFriendlyParticleConfetti(trigger = confettiTrigger)
}
}

@Composable
fun DivisionSandboxView() {
    var totalItems by remember { mutableStateOf(6) }
    var monkeys by remember { mutableStateOf(2) }
    var selectedChoice by remember { mutableStateOf<Int?>(null) }
    var hasChecked by remember { mutableStateOf(false) }
    var streak by remember { mutableStateOf(0) }
    var message by remember { mutableStateOf("") }
    var confettiTrigger by remember { mutableStateOf(0) }

    val answer = totalItems / monkeys
    val choices = remember(totalItems, monkeys) {
        val list = mutableSetOf(answer)
        while (list.size < 3) {
            val distractor = ((answer - 1)..(answer + 2)).random().coerceIn(1..6)
            list.add(distractor)
        }
        list.toList().sorted()
    }

    Box(modifier = Modifier.fillMaxSize()) {
        LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .background(Color.White.copy(alpha = 0.8f), RoundedCornerShape(24.dp))
            .border(2.dp, Color(0xFF81C784), RoundedCornerShape(24.dp))
            .padding(14.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        item {
            Text(
                text = "Sharing Bananas (Division) ➗",
                fontSize = 18.sp,
                fontWeight = FontWeight.ExtraBold,
                color = Color(0xFF1B5E20)
            )
            Text(
                text = "Division means sharing things fairly between friends!",
                fontSize = 12.sp,
                color = Color(0xFF546E7A),
                textAlign = TextAlign.Center
            )
        }

        // Sharing visual box
        item {
            Card(
                colors = CardDefaults.cardColors(containerColor = Color(0xFFFFFDE7)),
                border = BorderStroke(1.5.dp, Color(0xFFFFF59D)),
                shape = RoundedCornerShape(16.dp),
                modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp)
            ) {
                Column(
                    modifier = Modifier.padding(14.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Text(
                        text = "We have $totalItems bananas 🍌. Let's share them between $monkeys happy monkeys:",
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Bold,
                        color = Color(0xFFFBC02D)
                    )
                    Spacer(modifier = Modifier.height(10.dp))
                    
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceAround,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            Text("Bananas Basket 🧺", fontSize = 11.sp, fontWeight = FontWeight.Bold, color = Color(0xFF795548))
                            Spacer(modifier = Modifier.height(4.dp))
                            Text("🍌".repeat(totalItems), fontSize = 24.sp)
                        }
                        
                        Text("➔", fontSize = 24.sp, color = Color.Gray)
                        
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            Text("Monkey Group 🐒", fontSize = 11.sp, fontWeight = FontWeight.Bold, color = Color(0xFF795548))
                            Spacer(modifier = Modifier.height(4.dp))
                            Text("🐒".repeat(monkeys), fontSize = 24.sp)
                        }
                    }
                }
            }
        }

        // Equation Prompt
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.Center,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "$totalItems  ÷  $monkeys  =  ",
                    fontSize = 28.sp,
                    fontWeight = FontWeight.Black,
                    color = Color(0xFF1B5E20)
                )
                Box(
                    modifier = Modifier
                        .size(50.dp)
                        .background(Color(0xFFE8F5E9), RoundedCornerShape(8.dp))
                        .border(2.dp, Color(0xFF81C784), RoundedCornerShape(8.dp)),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = if (selectedChoice == null) "?" else "$selectedChoice",
                        fontSize = 24.sp,
                        fontWeight = FontWeight.Black,
                        color = Color(0xFF2E7D32)
                    )
                }
            }
        }

        // Choices
        item {
            Row(
                modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                for (choice in choices) {
                    val isChoiceSelected = selectedChoice == choice
                    Button(
                        onClick = {
                            if (!hasChecked) {
                                selectedChoice = choice
                            }
                        },
                        colors = ButtonDefaults.buttonColors(
                            containerColor = if (isChoiceSelected) Color(0xFF4CAF50) else Color.White
                        ),
                        border = BorderStroke(2.dp, if (isChoiceSelected) Color(0xFF1B5E20) else Color(0xFFA5D6A7)),
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier.weight(1f).height(48.dp)
                    ) {
                        Text(
                            text = "$choice",
                            fontSize = 18.sp,
                            fontWeight = FontWeight.Bold,
                            color = if (isChoiceSelected) Color.White else Color(0xFF2E7D32)
                        )
                    }
                }
            }
        }

        // Solution explanation Card
        if (hasChecked && selectedChoice != null) {
            val isCorrect = selectedChoice == answer
            item {
                Card(
                    colors = CardDefaults.cardColors(
                        containerColor = if (isCorrect) Color(0xFFE8F5E9) else Color(0xFFFCE4EC)
                    ),
                    shape = RoundedCornerShape(14.dp),
                    border = BorderStroke(1.5.dp, if (isCorrect) Color(0xFF81C784) else Color(0xFFF48FB1)),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(modifier = Modifier.padding(12.dp)) {
                        Text(
                            text = if (isCorrect) "🎉 Correct Share! Here are the steps:" else "💡 Learn the Division Steps:",
                            fontWeight = FontWeight.Bold,
                            fontSize = 13.sp,
                            color = if (isCorrect) Color(0xFF1B5E20) else Color(0xFFC2185B)
                        )
                        Spacer(modifier = Modifier.height(6.dp))
                        Text(
                            text = "1. **Check Resources**: We start with **$totalItems** bananas 🍌.\n" +
                                   "2. **The Share Rule**: We must hand them out fairly so that each of the **$monkeys** monkeys gets the exact same amount.\n" +
                                   "3. **Fair Hand-out**: Give them out step-by-step:\n" +
                                   "   • Each monkey gets exactly: " + "🍌".repeat(answer) + " (**$answer** bananas!)\n" +
                                   "4. **Math Sentence**: So: $totalItems divided by $monkeys is **$answer** ($totalItems ÷ $monkeys = $answer)!",
                            fontSize = 12.sp,
                            color = Color(0xFF37474F),
                            lineHeight = 16.sp
                        )
                    }
                }
            }
        }

        // Actions
        item {
            Column(modifier = Modifier.fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                if (!hasChecked) {
                    Button(
                        onClick = {
                            if (selectedChoice != null) {
                                hasChecked = true
                                if (selectedChoice == answer) {
                                    streak++
                                    message = "Amazing job! Each monkey gets $answer! ⭐ +3 Stars!"
                                    AudioSynthManager.playSound(SoundType.CORRECT)
                                    confettiTrigger++
                                } else {
                                    streak = 0
                                    message = "Excellent try! The answer is $answer bananas!"
                                    AudioSynthManager.playSound(SoundType.WRONG)
                                }
                            }
                        },
                        enabled = selectedChoice != null,
                        colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF2E7D32)),
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier.fillMaxWidth().height(48.dp)
                    ) {
                        Text("Check Answer 🚀", fontWeight = FontWeight.Bold)
                    }
                } else {
                    Button(
                        onClick = {
                            val pairsList = listOf(4 to 2, 6 to 2, 6 to 3, 8 to 2, 9 to 3, 10 to 2, 12 to 3, 12 to 4)
                            val selectedPair = pairsList.random()
                            totalItems = selectedPair.first
                            monkeys = selectedPair.second
                            selectedChoice = null
                            hasChecked = false
                            message = ""
                        },
                        colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF4CAF50)),
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier.fillMaxWidth().height(48.dp)
                    ) {
                        Text("Next Division 🎯", fontWeight = FontWeight.Bold)
                    }
                }

                if (message.isNotEmpty()) {
                    Text(
                        text = message,
                        fontSize = 13.sp,
                        fontWeight = FontWeight.Bold,
                        color = if (message.contains("Amazing")) Color(0xFF2E7D32) else Color(0xFFD81B60),
                        textAlign = TextAlign.Center,
                        modifier = Modifier.fillMaxWidth()
                    )
                }

                Text(
                    text = "Division Streak: ⭐ $streak",
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Medium,
                    color = Color(0xFF546E7A),
                    textAlign = TextAlign.Center,
                    modifier = Modifier.fillMaxWidth()
                )
            }
        }
    }
    KidFriendlyParticleConfetti(trigger = confettiTrigger)
}
}

@Composable
fun MathRulesView() {
    val rulesList = listOf(
        Triple(
            "Flip-Flop Rule (Commutative Property) 🔄",
            "In addition, order doesn't matter! Flipping the numbers gives the exact same total.",
            "• **Formula**: A + B = B + A\n• **Example**: 2 + 3 is 5, and 3 + 2 is also 5!\n• **Picture**: 🍎🍎 + 🍎🍎🍎 = 5"
        ),
        Triple(
            "Zero Hero Rule (Identity Property) 🦸",
            "Adding 0 to any number has no effect! The number stays exactly the same.",
            "• **Formula**: A + 0 = A\n• **Example**: 7 + 0 is still 7!\n• **Picture**: 🍪🍪🍪🍪🍪🍪🍪 + 👻 (nothing) = 7"
        ),
        Triple(
            "The Black Hole Rule (Multiply by 0) 🕳️",
            "Multiplying any number by 0 makes the whole problem slide down to 0!",
            "• **Formula**: A × 0 = 0\n• **Example**: 6 × 0 is 0!\n• **Picture**: If you have 6 baskets but they all contain exactly 0 biscuits, you have 0 cookies!"
        ),
        Triple(
            "The Mirror Rule (Multiply by 1) 🪞",
            "Multiplying by 1 is like looking in a mirror. The number stays exactly the same!",
            "• **Formula**: A × 1 = A\n• **Example**: 8 × 1 is 8!\n• **Picture**: 1 group of 8 shining stars ⭐ is exactly 8 stars."
        ),
        Triple(
            "The Double-Up Rule (Twin Twos) 👥",
            "Adding any number to itself is called doubling it!",
            "• **Formula**: A + A = 2 × A\n• **Example**: 4 + 4 is 8 (double 4 is 8!)\n• **Picture**: 🍩🍩🍩🍩 + 🍩🍩🍩🍩 = 8 donuts!"
        )
    )

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .background(Color.White.copy(alpha = 0.82f), RoundedCornerShape(24.dp))
            .border(2.dp, Color(0xFF81C784), RoundedCornerShape(24.dp))
            .padding(14.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        item {
            Text(
                text = "My Island Math Rules 📐",
                fontSize = 18.sp,
                fontWeight = FontWeight.ExtraBold,
                color = Color(0xFF1B5E20)
            )
            Text(
                text = "Tap on any rule card to learn how numbers play together!",
                fontSize = 12.sp,
                color = Color(0xFF546E7A),
                textAlign = TextAlign.Center
            )
        }

        itemsIndexed(rulesList) { _, p ->
            var isRuleExpanded by remember { mutableStateOf(false) }
            Card(
                colors = CardDefaults.cardColors(containerColor = Color.White),
                border = BorderStroke(1.5.dp, Color(0xFF81C784).copy(alpha = 0.6f)),
                shape = RoundedCornerShape(14.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable { isRuleExpanded = !isRuleExpanded }
            ) {
                Column(modifier = Modifier.padding(12.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = p.first,
                            fontWeight = FontWeight.Bold,
                            fontSize = 13.sp,
                            color = Color(0xFF1B5E20),
                            modifier = Modifier.weight(1f)
                        )
                        Text(
                            text = if (isRuleExpanded) "Collapse ▲" else "Expand ▼",
                            fontSize = 10.sp,
                            fontWeight = FontWeight.Bold,
                            color = Color(0xFF2E7D32)
                        )
                    }

                    if (isRuleExpanded) {
                        Spacer(modifier = Modifier.height(6.dp))
                        Text(
                            text = p.second,
                            fontSize = 11.sp,
                            color = Color(0xFF37474F)
                        )
                        Spacer(modifier = Modifier.height(6.dp))
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .background(Color(0xFFF1F8E9), RoundedCornerShape(8.dp))
                                .border(1.dp, Color(0xFFC5E1A5), RoundedCornerShape(8.dp))
                                .padding(8.dp)
                        ) {
                            Text(
                                text = p.third,
                                fontSize = 11.sp,
                                fontWeight = FontWeight.SemiBold,
                                color = Color(0xFF2E7D32),
                                lineHeight = 16.sp
                            )
                        }
                    }
                }
            }
        }
    }
}
