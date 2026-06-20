package com.example.ui.screens

import androidx.compose.animation.*
import androidx.compose.animation.core.tween
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Star
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.model.AbacusMatrix
import com.example.viewmodel.AnzanPhase
import com.example.viewmodel.MainViewModel
import com.example.viewmodel.Screen
import com.example.util.AudioSynthManager
import com.example.util.SoundType
import com.example.ui.components.KidFriendlyParticleConfetti

@Composable
fun SpeedPalaceScreen(viewModel: MainViewModel) {
    var activeSubTab by remember { mutableStateOf(0) } // 0 = Flash Anzan, 1 = Suanpan Challenge, 2 = Vedic Magic
    val profile by viewModel.userProfile.collectAsState()
    val starCount = profile?.stars ?: 0
    var confettiTrigger by remember { mutableStateOf(0) }

    Box(modifier = Modifier.fillMaxSize()) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .background(
                    brush = Brush.verticalGradient(
                        colors = listOf(
                            Color(0xFFFCE4EC), // Pastel pink sweet
                            Color(0xFFF8BBD0)  // Cotton candy pink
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
                    .testTag("anzan_back_button")
            ) {
                Icon(
                    imageVector = Icons.Default.ArrowBack,
                    contentDescription = "Back",
                    tint = Color(0xFFC2185B)
                )
            }

            Text(
                text = "Speed Palace ⚡",
                fontSize = 22.sp,
                fontWeight = FontWeight.Black,
                color = Color(0xFF880E4F)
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

        // Toggle Tabs
        TabRow(
            selectedTabIndex = activeSubTab,
            containerColor = Color.White.copy(alpha = 0.8f),
            modifier = Modifier
                .clip(RoundedCornerShape(16.dp))
                .border(2.dp, Color(0xFFF48FB1), RoundedCornerShape(16.dp)),
            indicator = { }
        ) {
            Tab(
                selected = activeSubTab == 0,
                onClick = { activeSubTab = 0 },
                text = { Text("Anzan ⚡", fontWeight = FontWeight.Bold, fontSize = 12.sp) },
                selectedContentColor = Color(0xFF880E4F),
                unselectedContentColor = Color(0xFF757575)
            )
            Tab(
                selected = activeSubTab == 1,
                onClick = { activeSubTab = 1 },
                text = { Text("Suanpan 🎯", fontWeight = FontWeight.Bold, fontSize = 12.sp) },
                selectedContentColor = Color(0xFF880E4F),
                unselectedContentColor = Color(0xFF757575)
            )
            Tab(
                selected = activeSubTab == 2,
                onClick = { activeSubTab = 2 },
                text = { Text("Vedic 🪄", fontWeight = FontWeight.Bold, fontSize = 12.sp) },
                selectedContentColor = Color(0xFF880E4F),
                unselectedContentColor = Color(0xFF757575)
            )
        }

        Spacer(modifier = Modifier.height(14.dp))

        AnimatedContent(
            targetState = activeSubTab,
            label = "SpeedPalaceTabTransitions",
            modifier = Modifier.weight(1f)
        ) { subTab ->
            when (subTab) {
                0 -> FlashAnzanView(viewModel, onTriggerConfetti = { confettiTrigger++ })
                1 -> SuanpanChallengeView(viewModel, onTriggerConfetti = { confettiTrigger++ })
                else -> VedicMagicView()
            }
        }
        }
        KidFriendlyParticleConfetti(trigger = confettiTrigger)
    }
}

@Composable
fun FlashAnzanView(viewModel: MainViewModel, onTriggerConfetti: () -> Unit) {
    val phase by viewModel.anzanPhase.collectAsState()
    val numFlashing by viewModel.anzanCurrentNum.collectAsState()
    val score by viewModel.anzanScore.collectAsState()
    val feedback by viewModel.anzanFeedback.collectAsState()

    LaunchedEffect(phase) {
        if (phase == AnzanPhase.RESULT) {
            if (feedback.contains("Correct", ignoreCase = true)) {
                AudioSynthManager.playSound(SoundType.CORRECT)
                onTriggerConfetti()
            } else if (feedback.contains("Incorrect", ignoreCase = true) || feedback.contains("Oops", ignoreCase = true)) {
                AudioSynthManager.playSound(SoundType.WRONG)
            }
        } else if (phase == AnzanPhase.FLASHING) {
            AudioSynthManager.playSound(SoundType.CLICK)
        }
    }

    var inputAnswerText by remember { mutableStateOf("") }

    Column(
        modifier = Modifier.fillMaxSize(),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        when (phase) {
            AnzanPhase.SETUP -> {
                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .weight(1f),
                    shape = RoundedCornerShape(24.dp),
                    colors = CardDefaults.cardColors(containerColor = Color.White.copy(alpha = 0.9f))
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(20.dp),
                        verticalArrangement = Arrangement.Center,
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Text(
                            text = "Flash Anzan Sprint ⚡",
                            fontSize = 22.sp,
                            fontWeight = FontWeight.Black,
                            color = Color(0xFF880E4F)
                        )
                        Spacer(modifier = Modifier.height(10.dp))
                        Text(
                            text = "Numbers will flash on a dark screen! Add them together in your mind as quickly as possible, and enter the sum. Speed calculations build superb operational brains!",
                            fontSize = 14.sp,
                            color = Color(0xFF546E7A),
                            textAlign = TextAlign.Center
                        )
                        Spacer(modifier = Modifier.height(20.dp))

                        // Config Selectable
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceAround
                        ) {
                            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                Text("Sequence Items", fontSize = 12.sp, fontWeight = FontWeight.Bold, color = Color(0xFFC2185B))
                                Row {
                                    listOf(3, 4, 5).forEach { len ->
                                        Button(
                                            onClick = { viewModel.anzanLength = len; viewModel.resetAnzanSetup() },
                                            modifier = Modifier.padding(2.dp).size(42.dp),
                                            contentPadding = PaddingValues(0.dp),
                                            shape = CircleShape,
                                            colors = ButtonDefaults.buttonColors(
                                                containerColor = if (viewModel.anzanLength == len) Color(0xFFC2185B) else Color(0xFFF8BBD0)
                                            )
                                        ) {
                                            Text("$len", color = Color.White, fontWeight = FontWeight.Bold)
                                        }
                                    }
                                }
                            }

                            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                Text("Flash Time", fontSize = 12.sp, fontWeight = FontWeight.Bold, color = Color(0xFFC2185B))
                                Row {
                                    listOf(800L, 1200L, 1500L).forEach { speed ->
                                        val label = if (speed == 800L) "Fast" else if (speed == 1200L) "Mid" else "Slow"
                                        Button(
                                            onClick = { viewModel.anzanSpeedMs = speed; viewModel.resetAnzanSetup() },
                                            modifier = Modifier.padding(2.dp).width(50.dp).height(42.dp),
                                            contentPadding = PaddingValues(0.dp),
                                            shape = RoundedCornerShape(8.dp),
                                            colors = ButtonDefaults.buttonColors(
                                                containerColor = if (viewModel.anzanSpeedMs == speed) Color(0xFFC2185B) else Color(0xFFF8BBD0)
                                            )
                                        ) {
                                            Text(label, color = Color.White, fontWeight = FontWeight.Bold, fontSize = 11.sp)
                                        }
                                    }
                                }
                            }
                        }

                        Spacer(modifier = Modifier.height(14.dp))

                        // Collapsible Expert Guide & How-To-Use
                        var isAnzanGuideExpanded by remember { mutableStateOf(false) }
                        Card(
                            colors = CardDefaults.cardColors(containerColor = Color.White),
                            shape = RoundedCornerShape(12.dp),
                            border = BorderStroke(1.5.dp, Color(0xFFF48FB1)),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Column(modifier = Modifier.padding(10.dp)) {
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .clickable { isAnzanGuideExpanded = !isAnzanGuideExpanded },
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text(
                                        text = "💡 How to train like an Anzan Champion?",
                                        fontSize = 12.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = Color(0xFF880E4F)
                                    )
                                    Text(
                                        text = if (isAnzanGuideExpanded) "Collapse ▲" else "Expand ▼",
                                        fontSize = 10.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = Color(0xFFC2185B)
                                    )
                                }

                                if (isAnzanGuideExpanded) {
                                    Spacer(modifier = Modifier.height(6.dp))
                                    Text(
                                        text = "To get the best cognitive mental math output:\n\n" +
                                                "• 🧠 **Create a mental image**: Visualize a physical Soroban abacus inside your mind's eye.\n" +
                                                "• ⚡ **Slide beads virtually**: As numbers flash, do not do normal addition arithmetic. Move the imaginary beads up and down in your head corresponding to each flashed number.\n" +
                                                "• 🤫 **No vocalizing**: Avoid counting out loud or whispering the digits. Keep your focus purely spatial and visual to build ultra-fast math reflexes!",
                                        fontSize = 11.sp,
                                        color = Color(0xFF880E4F),
                                        lineHeight = 15.sp
                                    )
                                }
                            }
                        }

                        Spacer(modifier = Modifier.height(14.dp))

                        Button(
                            onClick = { viewModel.startFlashAnzanSession() },
                            colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFC2185B)),
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(56.dp)
                                .testTag("start_anzan_button"),
                            shape = RoundedCornerShape(16.dp)
                        ) {
                            Text("Ready... Let's Flash! ⚡", fontSize = 18.sp, fontWeight = FontWeight.Bold)
                        }
                    }
                }
            }

            AnzanPhase.FLASHING -> {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .weight(1f)
                        .clip(RoundedCornerShape(24.dp))
                        .background(Color(0xFF100018)) // Cosmic dark screen
                        .border(4.dp, Color(0xFFD81B60), RoundedCornerShape(24.dp)),
                    contentAlignment = Alignment.Center
                ) {
                    AnimatedContent(
                        targetState = numFlashing,
                        transitionSpec = {
                            scaleIn(animationSpec = tween(150, easing = FastOutSlowInEasing)) + fadeIn() togetherWith
                            fadeOut(animationSpec = tween(100))
                        },
                        label = "FlashingNumberAnimation"
                    ) { activeNum ->
                        if (activeNum != null) {
                            Text(
                                text = "$activeNum",
                                fontSize = 100.sp,
                                fontWeight = FontWeight.Black,
                                color = Color(0xFFFF4081),
                                modifier = Modifier.testTag("anzan_flash_number")
                            )
                        } else {
                            Text(
                                text = " ",
                                fontSize = 100.sp
                            )
                        }
                    }
                }
            }

            AnzanPhase.INPUT -> {
                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .weight(1.2f),
                    shape = RoundedCornerShape(24.dp),
                    colors = CardDefaults.cardColors(containerColor = Color.White)
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(14.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text(
                            text = "Add them up! 🧠",
                            fontSize = 18.sp,
                            fontWeight = FontWeight.Bold,
                            color = Color(0xFF880E4F)
                        )

                        // Answer Box
                        Box(
                            modifier = Modifier
                                .fillMaxWidth(0.7f)
                                .background(Color(0xFFFCE4EC), RoundedCornerShape(16.dp))
                                .border(2.dp, Color(0xFFF48FB1), RoundedCornerShape(16.dp))
                                .padding(12.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = if (inputAnswerText.isBlank()) "?" else inputAnswerText,
                                fontSize = 36.sp,
                                fontWeight = FontWeight.Black,
                                color = Color(0xFFC2185B),
                                modifier = Modifier.testTag("anzan_input_display")
                            )
                        }

                        // Playful Embedded Numpad Layout (prevents system keyboard overlay!)
                        Column(
                            modifier = Modifier.fillMaxWidth(),
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            val rows = listOf(
                                listOf("1", "2", "3"),
                                listOf("4", "5", "6"),
                                listOf("7", "8", "9"),
                                listOf("Backspace", "0", "OK")
                            )

                            for (row in rows) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    for (key in row) {
                                        Button(
                                            onClick = {
                                                when (key) {
                                                    "Backspace" -> {
                                                        if (inputAnswerText.isNotEmpty()) {
                                                            inputAnswerText = inputAnswerText.dropLast(1)
                                                        }
                                                    }
                                                    "OK" -> {
                                                        val finalVal = inputAnswerText.toIntOrNull() ?: 0
                                                        viewModel.submitAnzanAnswer(finalVal)
                                                        inputAnswerText = ""
                                                    }
                                                    else -> {
                                                        if (inputAnswerText.length < 5) {
                                                            inputAnswerText += key
                                                        }
                                                    }
                                                }
                                            },
                                            shape = RoundedCornerShape(12.dp),
                                            colors = ButtonDefaults.buttonColors(
                                                containerColor = if (key == "OK") Color(0xFFC2185B) else if (key == "Backspace") Color(0xFF90A4AE) else Color(0xFFF3E5F5)
                                            ),
                                            elevation = ButtonDefaults.buttonElevation(defaultElevation = 2.dp),
                                            modifier = Modifier
                                                .weight(1f)
                                                .height(44.dp)
                                                .testTag("numpad_key_$key")
                                        ) {
                                            Text(
                                                text = if (key == "Backspace") "⌫" else key,
                                                fontSize = if (key == "Backspace" || key == "OK") 14.sp else 18.sp,
                                                fontWeight = FontWeight.ExtraBold,
                                                color = if (key == "OK" || key == "Backspace") Color.White else Color(0xFF4A148C)
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }

            AnzanPhase.RESULT -> {
                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .weight(1f),
                    shape = RoundedCornerShape(24.dp),
                    colors = CardDefaults.cardColors(containerColor = Color.White)
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(24.dp),
                        verticalArrangement = Arrangement.Center,
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Icon(
                            imageVector = if (feedback.contains("Correct", ignoreCase = true)) Icons.Default.Star else Icons.Default.Refresh,
                            contentDescription = "Result",
                            tint = if (feedback.contains("Correct", ignoreCase = true)) Color(0xFFFFD54F) else Color(0xFF90A4AE),
                            modifier = Modifier.size(72.dp)
                        )
                        Spacer(modifier = Modifier.height(16.dp))
                        Text(
                            text = feedback,
                            fontSize = 18.sp,
                            fontWeight = FontWeight.Bold,
                            color = Color(0xFF37474F),
                            textAlign = TextAlign.Center
                        )
                        Spacer(modifier = Modifier.height(10.dp))
                        Text(
                            text = "Consecutive High Score Tally: $score",
                            fontSize = 14.sp,
                            fontWeight = FontWeight.Medium,
                            color = Color(0xFF78909C)
                        )
                        
                        // Step-By-Step Solution Steps for learning purpose
                        val sequenceList = viewModel.activeAnzanSequence
                        if (sequenceList.isNotEmpty()) {
                            Spacer(modifier = Modifier.height(14.dp))
                            Card(
                                colors = CardDefaults.cardColors(containerColor = Color(0xFFFCE4EC)),
                                border = BorderStroke(1.5.dp, Color(0xFFF48FB1).copy(alpha = 0.6f)),
                                shape = RoundedCornerShape(16.dp),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Column(modifier = Modifier.padding(14.dp)) {
                                    Text(
                                        text = "⚡ Flash Anzan Solution Steps:",
                                        fontWeight = FontWeight.Bold,
                                        fontSize = 13.sp,
                                        color = Color(0xFF880E4F)
                                    )
                                    Spacer(modifier = Modifier.height(8.dp))
                                    Text(
                                        text = "The numbers that flashed in the screen are:\n" +
                                                sequenceList.joinToString(" ➔ ") + "\n\n" +
                                                "Add them sequentially in your head:\n" +
                                                sequenceList.runningFold(0) { acc, num -> acc + num }
                                                    .drop(1)
                                                    .mapIndexed { i, sum -> "• Step ${i+1}: Start with ${if (i==0) "0" else (sum - sequenceList[i]).toString()} + ${sequenceList[i]} ➔ Sum is $sum" }
                                                    .joinToString("\n") + "\n\n" +
                                                "Final mental sum: $feedback",
                                        fontSize = 12.sp,
                                        color = Color(0xFF37474F),
                                        lineHeight = 16.sp
                                    )
                                }
                            }
                        }

                        Spacer(modifier = Modifier.height(20.dp))

                        Button(
                            onClick = { viewModel.resetAnzanSetup() },
                            colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFC2185B)),
                            shape = RoundedCornerShape(16.dp),
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(52.dp)
                        ) {
                            Text("Try Another Sprint! 🌪️", fontWeight = FontWeight.Bold, fontSize = 16.sp)
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun SuanpanChallengeView(viewModel: MainViewModel, onTriggerConfetti: () -> Unit) {
    // Highly gamified interactive 3-rod Suanpan math matcher
    // Target number is generated. Child moves beads to match!
    var targetNumber by remember { mutableStateOf((6..48).random()) }
    var userMatchingPassed by remember { mutableStateOf(false) }

    val challengeAbacusMatrix by viewModel.abacusMatrix.collectAsState()
    val isCorrectMatch = challengeAbacusMatrix.calculatedTotal == targetNumber.toLong()

    LaunchedEffect(challengeAbacusMatrix) {
        if (isCorrectMatch && !userMatchingPassed) {
            userMatchingPassed = true
            viewModel.adjustStars(4)
            viewModel.updateSuanpanHighScore(10) // bump count
            viewModel.logSuanpanChallenge(targetNumber)
            AudioSynthManager.playSound(SoundType.CORRECT)
            onTriggerConfetti()
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Color.White.copy(alpha = 0.8f), RoundedCornerShape(24.dp))
            .border(2.dp, Color(0xFFE91E63), RoundedCornerShape(24.dp))
            .padding(14.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.SpaceBetween
    ) {
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Text(
                text = "Suanpan Speedrun 🎯",
                fontSize = 18.sp,
                fontWeight = FontWeight.ExtraBold,
                color = Color(0xFF880E4F)
            )
            Text(
                text = "Configure the 3-rod Suanpan (2:5 double abacus) to exactly sum the challenge target number!",
                fontSize = 12.sp,
                color = Color(0xFF546E7A),
                textAlign = TextAlign.Center,
                modifier = Modifier.padding(bottom = 6.dp)
            )
        }

        // Target Board Display
        Box(
            modifier = Modifier
                .background(Color(0xFF880E4F), RoundedCornerShape(16.dp))
                .padding(horizontal = 24.dp, vertical = 12.dp)
        ) {
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Text("TARGET NUMBER", fontSize = 10.sp, color = Color(0xFFF8BBD0), fontWeight = FontWeight.Bold)
                Text("$targetNumber", fontSize = 42.sp, color = Color.White, fontWeight = FontWeight.Black)
            }
        }

        Spacer(modifier = Modifier.height(10.dp))

        // High Performance 3-rod Suanpan Canvas widget!
        Card(
            colors = CardDefaults.cardColors(containerColor = Color(0xFF7D563C)), // wooden brown abacus
            border = BorderStroke(4.dp, Color(0xFF5D4037)),
            shape = RoundedCornerShape(16.dp),
            modifier = Modifier
                .fillMaxWidth()
                .height(180.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxSize(),
                horizontalArrangement = Arrangement.Center
            ) {
                // We show 3 rods representing Hundreds, Tens, and Units!
                for (rodIdx in 0 until 3) {
                    val activeRod = challengeAbacusMatrix.rods.getOrNull(rodIdx) ?: com.example.model.AbacusRod()
                    Box(
                        modifier = Modifier
                            .fillMaxHeight()
                            .width(80.dp)
                            .border(1.dp, Color(0xFF5D4037))
                            .padding(8.dp)
                    ) {
                        // Background lines
                        Canvas(modifier = Modifier.fillMaxSize()) {
                            // Rod line
                            drawLine(
                                color = Color(0xFFCFD8DC),
                                start = Offset(size.width / 2, 0f),
                                end = Offset(size.width / 2, size.height),
                                strokeWidth = 3.dp.toPx()
                            )
                            // Divider bar (Suanpan divider is roughly 1/3 down, separating 2 upper beads & 5 lower beads)
                            drawLine(
                                color = Color(0xFF3E2723),
                                start = Offset(0f, size.height * 0.35f),
                                end = Offset(size.width, size.height * 0.35f),
                                strokeWidth = 4.dp.toPx()
                            )
                        }

                        // Overlay active touch toggling blocks so kids can interact easily!
                        Column(modifier = Modifier.fillMaxSize()) {
                            // Upper Bead Area (2 upper beads, each worth 5)
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .weight(1f)
                                    .clickable { 
                                        viewModel.triggerBeadAction(rodIdx, isUpper = true) 
                                        AudioSynthManager.playSound(SoundType.CLICK)
                                    },
                                contentAlignment = Alignment.Center
                            ) {
                                Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                                    for (b in 1..2) {
                                        val active = b <= activeRod.upperBeadsActive
                                        Box(
                                            modifier = Modifier
                                                .size(42.dp, 12.dp)
                                                .background(
                                                    if (active) Color(0xFFEC407A) else Color(0xFFF8BBD0).copy(alpha = 0.4f),
                                                    RoundedCornerShape(3.dp)
                                                )
                                                .border(1.dp, Color(0xFFAD1457), RoundedCornerShape(3.dp))
                                        )
                                    }
                                }
                            }

                            Spacer(modifier = Modifier.height(24.dp)) // bridge divider space

                            // Lower Bead Area (5 lower beads, each worth 1)
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .weight(1.8f)
                                    .clickable {
                                        // clicking here toggles lower count cycle
                                        val nextCount = (activeRod.lowerBeadsActive + 1) % 6
                                        activeRod.lowerBeadsActive = nextCount
                                        viewModel.triggerBeadAction(rodIdx, isUpper = false, beadIndex = nextCount)
                                        AudioSynthManager.playSound(SoundType.CLICK)
                                    },
                                contentAlignment = Alignment.Center
                            ) {
                                Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                                    for (b in 1..5) {
                                        val active = b <= activeRod.lowerBeadsActive
                                        Box(
                                            modifier = Modifier
                                                .size(42.dp, 10.dp)
                                                .background(
                                                    if (active) Color(0xFFF06292) else Color(0xFFF8BBD0).copy(alpha = 0.4f),
                                                    RoundedCornerShape(3.dp)
                                                )
                                                .border(1.dp, Color(0xFFAD1457), RoundedCornerShape(3.dp))
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }

        // Active Value Calculated Sum
        Box(
            modifier = Modifier
                .padding(vertical = 4.dp)
                .background(Color(0xFFE2F3E3), RoundedCornerShape(12.dp))
                .border(2.dp, Color(0xFF4CAF50), RoundedCornerShape(12.dp))
                .padding(horizontal = 16.dp, vertical = 6.dp)
        ) {
            Text(
                text = "ABACUS TOTAL: ${challengeAbacusMatrix.calculatedTotal}",
                fontSize = 16.sp,
                fontWeight = FontWeight.Bold,
                color = Color(0xFF2E7D32)
            )
        }

        // Action Status Banner
        Box(modifier = Modifier.fillMaxWidth().height(44.dp), contentAlignment = Alignment.Center) {
            if (isCorrectMatch) {
                Text(
                    text = "🌟 BEAUTIFUL MATCH! Complete! +4 Stars! 🌟",
                    color = Color(0xFF2E7D32),
                    fontSize = 16.sp,
                    fontWeight = FontWeight.Black
                )
            } else {
                Text(
                    text = "Slide beads up and down to equal $targetNumber",
                    color = Color(0xFF880E4F),
                    fontSize = 13.sp,
                    fontWeight = FontWeight.Bold
                )
            }
        }

        Spacer(modifier = Modifier.height(10.dp))

        // Collapsible Expert Guide & How-To-Use
        var isSuanpanGuideExpanded by remember { mutableStateOf(false) }
        Card(
            colors = CardDefaults.cardColors(containerColor = Color.White),
            shape = RoundedCornerShape(12.dp),
            border = BorderStroke(1.5.dp, Color(0xFFF48FB1)),
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(modifier = Modifier.padding(10.dp)) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable { isSuanpanGuideExpanded = !isSuanpanGuideExpanded },
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "💡 Expert Guide & How-to-Use",
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Bold,
                        color = Color(0xFF880E4F)
                    )
                    Text(
                        text = if (isSuanpanGuideExpanded) "Collapse ▲" else "Expand ▼",
                        fontSize = 10.sp,
                        fontWeight = FontWeight.Bold,
                        color = Color(0xFFC2185B)
                    )
                }

                if (isSuanpanGuideExpanded) {
                    Spacer(modifier = Modifier.height(6.dp))
                    val hnds = targetNumber / 100
                    val tns = (targetNumber / 10) % 10
                    val ons = targetNumber % 10
                    Text(
                        text = "To configure and solve for exactly **$targetNumber** on the 3-rod Suanpan:\n\n" +
                                "1. 🏛️ **Decompose**: We break down **$targetNumber** into:\n" +
                                "   • **$hnds** Hundreds (Left rod)\n" +
                                "   • **$tns** Tens (Middle rod)\n" +
                                "   • **$ons** Ones (Right rod)\n\n" +
                                "2. 👈 **Left Rod (Hundreds)**: represent $hnds\n" +
                                "   • Activate **${hnds / 5}** Upper beads (pull down to divider bar).\n" +
                                "   • Activate **${hnds % 5}** Lower beads (push up to divider bar).\n\n" +
                                "3. 👆 **Middle Rod (Tens)**: represent $tns\n" +
                                "   • Activate **${tns / 5}** Upper beads (pull down to divider bar).\n" +
                                "   • Activate **${tns % 5}** Lower beads (push up to divider bar).\n\n" +
                                "4. 👉 **Right Rod (Ones)**: represent $ons\n" +
                                "   • Activate **${ons / 5}** Upper beads (pull down to divider bar).\n" +
                                "   • Activate **${ons % 5}** Lower beads (push up to divider bar).\n\n" +
                                "💡 Follow this recipe step-by-step and watch the abacus match the target instantly!",
                        fontSize = 11.sp,
                        color = Color(0xFF880E4F),
                        lineHeight = 15.sp
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(10.dp))

        // Buttons
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Button(
                onClick = {
                    val current = challengeAbacusMatrix
                    current.reset()
                    viewModel.resetSandboxAbacus()
                },
                modifier = Modifier.weight(1f),
                colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF90A4AE))
            ) {
                Text("Clear Beads")
            }

            Button(
                onClick = {
                    targetNumber = (6..48).random()
                    viewModel.resetSandboxAbacus()
                    userMatchingPassed = false
                },
                modifier = Modifier.weight(1.3f),
                colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFE91E63))
            ) {
                Text("Next Challenge 🎯")
            }
        }
    }
}

@Composable
fun VedicMagicView() {
    // Elegant interactive card demonstrating Vedic speed math shortcuts
    var firstDigitSquareText by remember { mutableStateOf("4") }

    val activeIntDigit = firstDigitSquareText.toIntOrNull() ?: 1
    val step1Math = "$activeIntDigit × ($activeIntDigit + 1)"
    val step1Result = activeIntDigit * (activeIntDigit + 1)
    val finalSquareResult = (activeIntDigit * 10 + 5) * (activeIntDigit * 10 + 5)

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .background(Color.White.copy(alpha = 0.85f), RoundedCornerShape(24.dp))
            .border(2.dp, Color(0xFFF48FB1), RoundedCornerShape(24.dp))
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            Text(
                text = "Vedic Math Magic 🪄",
                fontSize = 18.sp,
                fontWeight = FontWeight.ExtraBold,
                color = Color(0xFF880E4F),
                textAlign = TextAlign.Center,
                modifier = Modifier.fillMaxWidth()
            )
            Text(
                text = "In Ancient India, mathematical wizards designed shortcuts to solve problems in seconds. Let's learn a famous one!",
                fontSize = 12.sp,
                color = Color(0xFF546E7A),
                textAlign = TextAlign.Center,
                modifier = Modifier.padding(bottom = 8.dp)
            )
        }

        item {
            Card(
                colors = CardDefaults.cardColors(containerColor = Color(0xFFFCE4EC)),
                border = BorderStroke(1.5.dp, Color(0xFFF48FB1)),
                shape = RoundedCornerShape(16.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(14.dp)) {
                    Text(
                        text = "Trick 1: Squaring Numbers Ending with 5",
                        fontSize = 15.sp,
                        fontWeight = FontWeight.Bold,
                        color = Color(0xFFC2185B)
                    )
                    Spacer(modifier = Modifier.height(6.dp))
                    Text(
                        text = "Any double-digit number ending in 5 (like 35, 45, 75) can be squared instantly without generic long multiplications!",
                        fontSize = 12.sp,
                        color = Color(0xFF37474F)
                    )
                }
            }
        }

        item {
            Card(
                colors = CardDefaults.cardColors(containerColor = Color.White),
                border = BorderStroke(2.dp, Color(0xFFECEFF1)),
                shape = RoundedCornerShape(16.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier.padding(14.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Text(
                        text = "Select a First Digit:",
                        fontSize = 13.sp,
                        fontWeight = FontWeight.Bold,
                        color = Color(0xFF5D4037)
                    )
                    Spacer(modifier = Modifier.height(8.dp))

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        for (digit in 1..9) {
                            Box(
                                modifier = Modifier
                                    .weight(1f)
                                    .clip(CircleShape)
                                    .background(if (firstDigitSquareText == "$digit") Color(0xFFE91E63) else Color(0xFFFCE4EC))
                                    .clickable { firstDigitSquareText = "$digit" }
                                    .padding(vertical = 6.dp),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(
                                    text = "$digit",
                                    fontSize = 14.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = if (firstDigitSquareText == "$digit") Color.White else Color(0xFF880E4F)
                                )
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(16.dp))

                    Text(
                        text = "Let's Solve: ${activeIntDigit}5 × ${activeIntDigit}5",
                        fontSize = 20.sp,
                        fontWeight = FontWeight.ExtraBold,
                        color = Color(0xFF4A148C)
                    )

                    Divider(modifier = Modifier.padding(vertical = 12.dp), color = Color(0xFFECEFF1))

                    // Step 1 Box
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Box(
                            modifier = Modifier
                                .size(28.dp)
                                .background(Color(0xFF880E4F), CircleShape),
                            contentAlignment = Alignment.Center
                        ) {
                            Text("1", color = Color.White, fontWeight = FontWeight.Bold, fontSize = 12.sp)
                        }
                        Spacer(modifier = Modifier.width(10.dp))
                        Text(
                            text = "Multiply $activeIntDigit by next number ($activeIntDigit + 1):\n$step1Math = $step1Result",
                            fontSize = 13.sp,
                            fontWeight = FontWeight.Medium,
                            color = Color(0xFF37474F)
                        )
                    }

                    Spacer(modifier = Modifier.height(12.dp))

                    // Step 2 Box
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Box(
                            modifier = Modifier
                                .size(28.dp)
                                .background(Color(0xFF880E4F), CircleShape),
                            contentAlignment = Alignment.Center
                        ) {
                            Text("2", color = Color.White, fontWeight = FontWeight.Bold, fontSize = 12.sp)
                        }
                        Spacer(modifier = Modifier.width(10.dp))
                        Text(
                            text = "Simply write '25' right next to it!:\nWriting '25' after '$step1Result'",
                            fontSize = 13.sp,
                            fontWeight = FontWeight.Medium,
                            color = Color(0xFF37474F)
                        )
                    }

                    Spacer(modifier = Modifier.height(16.dp))

                    // Final Magic Result Board
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .background(Color(0xFFE2F3E3), RoundedCornerShape(12.dp))
                            .border(2.dp, Color(0xFF4CAF50), RoundedCornerShape(12.dp))
                            .padding(12.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = "💫 Magic Answers: $finalSquareResult! 💫",
                            fontSize = 18.sp,
                            fontWeight = FontWeight.Black,
                            color = Color(0xFF2E7D32)
                        )
                    }
                }
            }
        }

        item {
            // Collapsible Expert Guide & How-To-Use
            var isVedicGuideExpanded by remember { mutableStateOf(false) }
            Card(
                colors = CardDefaults.cardColors(containerColor = Color.White),
                shape = RoundedCornerShape(12.dp),
                border = BorderStroke(1.5.dp, Color(0xFFF48FB1)),
                modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp)
            ) {
                Column(modifier = Modifier.padding(10.dp)) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable { isVedicGuideExpanded = !isVedicGuideExpanded },
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "💡 Vedic Guide & Best Output",
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Bold,
                            color = Color(0xFF880E4F)
                        )
                        Text(
                            text = if (isVedicGuideExpanded) "Collapse ▲" else "Expand ▼",
                            fontSize = 10.sp,
                            fontWeight = FontWeight.Bold,
                            color = Color(0xFFC2185B)
                        )
                    }

                    if (isVedicGuideExpanded) {
                        Spacer(modifier = Modifier.height(6.dp))
                        Text(
                            text = "To get the best mathematical results from Vedic tricks:\n\n" +
                                    "• 💫 **Practice the Pattern**: The trick works because when we multiply double digits ending in 5, the last parts are always 5 × 5 = 25, and the first parts are always x × (x + 1).\n" +
                                    "• 🚀 **Mentally Accelerate**: Try speaking/reciting the squares of 15, 25, 35, 45, 55, 65, 75, 85, and 95 in under 10 seconds! This builds high-speed computational mental muscle.\n" +
                                    "• 🧠 **Apply Everywhere**: Look for similar patterns, like numbers with the same tens digit and ones digits that sum to 10 (43 × 47, where 3 + 7 = 10 uses the exact same formula: 4 × 5 = 20 and 3 × 7 = 21 -> 2021!).",
                            fontSize = 11.sp,
                            color = Color(0xFF880E4F),
                            lineHeight = 15.sp
                        )
                    }
                }
            }
        }
    }
}
