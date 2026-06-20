package com.example.ui.screens

import androidx.compose.animation.*
import androidx.compose.animation.core.*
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
import com.example.data.entity.CompletedProblem
import com.example.viewmodel.MainViewModel
import com.example.viewmodel.Screen
import java.util.UUID
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlin.random.Random

enum class DojoSubTab {
    LEARN,
    PRACTICE
}

enum class MentalMathTechnique {
    TRACHTENBERG_11,
    VEDIC_BASE_100,
    LEFT_TO_RIGHT_ADD
}

@Composable
fun MentalMathScreen(viewModel: MainViewModel) {
    var activeSubTab by remember { mutableStateOf(DojoSubTab.LEARN) }
    val profile by viewModel.userProfile.collectAsState()
    val starCount = profile?.stars ?: 0
    val activeTechniqueHighScore = profile?.mentalMathHighScore ?: 0

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(
                brush = Brush.verticalGradient(
                    colors = listOf(
                        Color(0xFFE0F7FA), // Light cyan soft background
                        Color(0xFFE8EAF6)  // Pastel indigo hint
                    )
                )
            )
            .statusBarsPadding()
    ) {
        // TOP Header HUD
        Card(
            colors = CardDefaults.cardColors(containerColor = Color.White.copy(alpha = 0.9f)),
            elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
            shape = RoundedCornerShape(bottomStart = 24.dp, bottomEnd = 24.dp),
            modifier = Modifier.fillMaxWidth()
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 12.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                IconButton(
                    onClick = { viewModel.navigateTo(Screen.Dashboard) },
                    modifier = Modifier.testTag("mental_math_back_button")
                ) {
                    Icon(imageVector = Icons.Default.ArrowBack, contentDescription = "Back", tint = Color(0xFF1E88E5))
                }

                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Text(
                        text = "Mental Math Dojo 🥋",
                        fontWeight = FontWeight.Black,
                        fontSize = 18.sp,
                        color = Color(0xFF1565C0)
                    )
                    Text(
                        text = "World-Class Computing Methods",
                        fontSize = 11.sp,
                        color = Color(0xFF546E7A),
                        fontWeight = FontWeight.Bold
                    )
                }

                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier
                        .background(Color(0xFFFFF9C4), RoundedCornerShape(16.dp))
                        .padding(horizontal = 10.dp, vertical = 4.dp)
                ) {
                    Icon(imageVector = Icons.Default.Star, contentDescription = "Stars", tint = Color(0xFFFFB300), modifier = Modifier.size(16.dp))
                    Spacer(modifier = Modifier.width(4.dp))
                    Text(text = "$starCount", fontWeight = FontWeight.Black, fontSize = 12.sp, color = Color(0xFFE65100))
                }
            }
        }

        Spacer(modifier = Modifier.height(10.dp))

        // Kid Segmented Navigator
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp)
                .background(Color.White.copy(alpha = 0.6f), RoundedCornerShape(24.dp))
                .border(2.dp, Color(0xFFECEFF1), RoundedCornerShape(24.dp))
                .padding(4.dp),
            horizontalArrangement = Arrangement.SpaceEvenly
        ) {
            Button(
                onClick = { activeSubTab = DojoSubTab.LEARN },
                colors = ButtonDefaults.buttonColors(
                    containerColor = if (activeSubTab == DojoSubTab.LEARN) Color(0xFF1565C0) else Color.Transparent,
                    contentColor = if (activeSubTab == DojoSubTab.LEARN) Color.White else Color(0xFF546E7A)
                ),
                shape = RoundedCornerShape(20.dp),
                modifier = Modifier.weight(1f).testTag("dojo_learn_btn")
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(imageVector = Icons.Default.Info, contentDescription = null, modifier = Modifier.size(16.dp))
                    Spacer(modifier = Modifier.width(6.dp))
                    Text("Learn Academy", fontWeight = FontWeight.Bold, fontSize = 13.sp)
                }
            }

            Button(
                onClick = { activeSubTab = DojoSubTab.PRACTICE },
                colors = ButtonDefaults.buttonColors(
                    containerColor = if (activeSubTab == DojoSubTab.PRACTICE) Color(0xFF1565C0) else Color.Transparent,
                    contentColor = if (activeSubTab == DojoSubTab.PRACTICE) Color.White else Color(0xFF546E7A)
                ),
                shape = RoundedCornerShape(20.dp),
                modifier = Modifier.weight(1f).testTag("dojo_practice_btn")
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(imageVector = Icons.Default.PlayArrow, contentDescription = null, modifier = Modifier.size(16.dp))
                    Spacer(modifier = Modifier.width(6.dp))
                    Text("Practice Arena", fontWeight = FontWeight.Bold, fontSize = 13.sp)
                }
            }
        }

        Spacer(modifier = Modifier.height(10.dp))

        when (activeSubTab) {
            DojoSubTab.LEARN -> LearnAcademyView()
            DojoSubTab.PRACTICE -> PracticeArenaView(viewModel, activeTechniqueHighScore)
        }
    }
}

// -------------------------------------------------------------------------
// LEARN ACADEMY VIEW
// -------------------------------------------------------------------------
@Composable
fun LearnAcademyView() {
    var activeTechnique by remember { mutableStateOf(MentalMathTechnique.TRACHTENBERG_11) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = 16.dp)
    ) {
        // Collapsible Expert Tip for Academy
        var isAcademyGuideExpanded by remember { mutableStateOf(false) }
        Card(
            colors = CardDefaults.cardColors(containerColor = Color.White),
            shape = RoundedCornerShape(12.dp),
            border = BorderStroke(1.5.dp, Color(0xFF1565C0).copy(alpha = 0.4f)),
            modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = 6.dp)
        ) {
            Column(modifier = Modifier.padding(10.dp)) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable { isAcademyGuideExpanded = !isAcademyGuideExpanded },
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "💡 Academy Guide: How to Learn Best?",
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Bold,
                        color = Color(0xFF1565C0)
                    )
                    Text(
                        text = if (isAcademyGuideExpanded) "Collapse ▲" else "Expand ▼",
                        fontSize = 10.sp,
                        fontWeight = FontWeight.Bold,
                        color = Color(0xFF1E88E5)
                    )
                }

                if (isAcademyGuideExpanded) {
                    Spacer(modifier = Modifier.height(6.dp))
                    Text(
                        text = "To get the best mathematical value from the learning academy:\n\n" +
                                "• 📝 **Follow the Stepper**: Tap on the step navigator arrow buttons to walk through the visual calculations step-by-step.\n" +
                                "• 🕹️ **Use Sandbox Interactive**: Change inputs on the interactive sandbox inputs blocks to watch the formulas compute and render instantly with live step breakdowns.\n" +
                                "• 🧠 **Commit to Memory**: Try executing the steps on a scratch paper using 3 random custom numbers. This forms deep memory encoding loops.",
                        fontSize = 11.sp,
                        color = Color(0xFF1565C0),
                        lineHeight = 15.sp
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(6.dp))

        // Technique Switcher Icons Row
        Row(
            modifier = Modifier.fillMaxWidth().padding(bottom = 12.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            TechniquePill(
                title = "Trachtenberg 11s",
                isActive = activeTechnique == MentalMathTechnique.TRACHTENBERG_11,
                onClick = { activeTechnique = MentalMathTechnique.TRACHTENBERG_11 },
                modifier = Modifier.weight(1f),
                color = Color(0xFF0D47A1)
            )
            TechniquePill(
                title = "Vedic Base 100",
                isActive = activeTechnique == MentalMathTechnique.VEDIC_BASE_100,
                onClick = { activeTechnique = MentalMathTechnique.VEDIC_BASE_100 },
                modifier = Modifier.weight(1f),
                color = Color(0xFF00796B)
            )
            TechniquePill(
                title = "L-to-R Addition",
                isActive = activeTechnique == MentalMathTechnique.LEFT_TO_RIGHT_ADD,
                onClick = { activeTechnique = MentalMathTechnique.LEFT_TO_RIGHT_ADD },
                modifier = Modifier.weight(1f),
                color = Color(0xFFE65100)
            )
        }

        when (activeTechnique) {
            MentalMathTechnique.TRACHTENBERG_11 -> LearnTrachtenbergWidget()
            MentalMathTechnique.VEDIC_BASE_100 -> LearnVedicWidget()
            MentalMathTechnique.LEFT_TO_RIGHT_ADD -> LearnLeftToRightWidget()
        }
    }
}

@Composable
fun TechniquePill(
    title: String,
    isActive: Boolean,
    onClick: () -> Unit,
    color: Color,
    modifier: Modifier = Modifier
) {
    Box(
        modifier = modifier
            .clip(RoundedCornerShape(12.dp))
            .background(if (isActive) color else Color.White)
            .border(1.5.dp, if (isActive) color else Color(0xFFCFD8DC), RoundedCornerShape(12.dp))
            .clickable(onClick = onClick)
            .padding(vertical = 10.dp),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = title,
            fontSize = 11.sp,
            fontWeight = FontWeight.Black,
            color = if (isActive) Color.White else Color(0xFF455A64),
            textAlign = TextAlign.Center
        )
    }
}

@Composable
fun LearnTrachtenbergWidget() {
    var inputNumber by remember { mutableStateOf("254") }
    var stepIndex by remember { mutableStateOf(0) }

    // Logic parsing
    // Number: 254 * 11
    // Pad neighbor rules: Trachtenberg formula assumes a leading 0, e.g. "0254"
    val paddedNumber = "0" + inputNumber.filter { it.isDigit() }
    val length = paddedNumber.length

    // Steps list
    val listSteps = remember(paddedNumber) {
        val steps = mutableListOf<String>()
        // Rightmost is right side digit.
        // neighbor of digit at index i is digit at i+1
        // For padded "0254":
        // i = 3 (digit '4'): write down write neighbor (there is no neighbor on right, so write 4).
        // i = 2 (digit '5'): add neighbor '4' -> 5 + 4 = 9.
        // i = 1 (digit '2'): add neighbor '5' -> 2 + 5 = 7.
        // i = 0 (digit '0'): add neighbor '2' -> 0 + 2 = 2.
        // Final: 2794!
        
        // Let's generate them dynamically to show step-by-step logic
        if (paddedNumber.length > 1) {
            val numStr = paddedNumber
            var carry = 0
            
            // Loop right to left
            for (idx in numStr.indices.reversed()) {
                val digit = numStr[idx].toString().toInt()
                val neighbor = if (idx < numStr.lastIndex) numStr[idx + 1].toString().toInt() else 0
                val sum = digit + neighbor + carry
                val writeDigit = sum % 10
                val nextCarry = sum / 10
                
                if (idx == numStr.lastIndex) {
                    steps.add("Step 1 (Rightmost): Write down the last digit directly! Number: ${numStr[idx]}. Neighbor: None.\nResult: write **$writeDigit**.")
                } else if (idx == 0) {
                    steps.add("Step ${numStr.length - idx} (Leading Zero): Add leading zero digit to its right neighbor ${neighbor}" + 
                        (if (carry > 0) " + carry $carry" else "") + ".\nResult: 0 + $neighbor" + (if (carry > 0) "+ $carry" else "") + " = **$writeDigit**. Write **$writeDigit**.")
                } else {
                    steps.add("Step ${numStr.length - idx}: Add digit $digit to its right-side neighbor $neighbor" + 
                        (if (carry > 0) " + carry $carry" else "") + ".\nResult: $digit + $neighbor" + (if (carry > 0) " + $carry" else "") + " = $sum. Write **$writeDigit**" + (if (nextCarry > 0) " (carry 1 to next)" else "") + ".")
                }
                carry = nextCarry
            }
        }
        steps
    }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .background(Color.White, RoundedCornerShape(20.dp))
            .border(2.dp, Color(0xFF1E88E5).copy(alpha = 0.4f), RoundedCornerShape(20.dp))
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        item {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Box(
                    modifier = Modifier.size(36.dp).background(Color(0xFFE3F2FD), CircleShape),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(imageVector = Icons.Default.Star, contentDescription = null, tint = Color(0xFF1565C0))
                }
                Spacer(modifier = Modifier.width(10.dp))
                Column {
                    Text("Trachtenberg 11s System ⚡", fontWeight = FontWeight.Bold, fontSize = 16.sp, color = Color(0xFF1E88E5))
                    Text("Designed to multiply multi-digit numbers by 11 inside your head instantly!", fontSize = 11.sp, color = Color(0xFF78909C))
                }
            }
        }

        item {
            // Explain Rule Box
            Card(
                colors = CardDefaults.cardColors(containerColor = Color(0xFFE3F2FD)),
                shape = RoundedCornerShape(12.dp)
            ) {
                Column(modifier = Modifier.padding(12.dp)) {
                    Text(
                        text = "🧠 The Golden Rule: \"Add Your Neighbor\"",
                        fontWeight = FontWeight.Bold,
                        fontSize = 13.sp,
                        color = Color(0xFF0D47A1)
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = "To multiply any number by 11:\n1. Write down the right-most digit.\n2. Work left, add each digit to its neighbor on the right.\n3. Finally, add the leftmost digit to 0!\nNo multiplication tables required. Only simple additions!",
                        fontSize = 11.sp,
                        color = Color(0xFF37474F),
                        lineHeight = 16.sp
                    )
                }
            }
        }

        item {
            // Interactive Input Sandbox
            Column(modifier = Modifier.fillMaxWidth()) {
                Text(
                    text = "Try Custom Interactive Simulator",
                    fontSize = 13.sp,
                    fontWeight = FontWeight.Bold,
                    color = Color(0xFF546E7A)
                )
                Spacer(modifier = Modifier.height(8.dp))
                Text(
                    text = "Pick or enter a 3-digit number to see the step animation:",
                    fontSize = 11.sp,
                    color = Color(0xFF90A4AE),
                    modifier = Modifier.padding(bottom = 6.dp)
                )

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    listOf("243", "528", "716", "385").forEach { num ->
                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .clip(RoundedCornerShape(10.dp))
                                .background(if (inputNumber == num) Color(0xFF1E88E5) else Color(0xFFECEFF1))
                                .clickable {
                                    inputNumber = num
                                    stepIndex = 0
                                }
                                .padding(vertical = 10.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = num,
                                fontWeight = FontWeight.ExtraBold,
                                color = if (inputNumber == num) Color.White else Color(0xFF455A64),
                                fontSize = 13.sp
                            )
                        }
                    }
                }
            }
        }

        item {
            // Formula slide display
            Card(
                colors = CardDefaults.cardColors(containerColor = Color(0xFFFAFAFA)),
                border = BorderStroke(1.5.dp, Color(0xFFECEFF1)),
                shape = RoundedCornerShape(16.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(14.dp), horizontalAlignment = Alignment.CenterHorizontally) {
                    Text(
                        text = "Calculating: $inputNumber × 11 = ${(inputNumber.toIntOrNull() ?: 1) * 11}",
                        fontSize = 18.sp,
                        fontWeight = FontWeight.Black,
                        color = Color(0xFF0D47A1)
                    )
                    Spacer(modifier = Modifier.height(8.dp))

                    if (listSteps.isNotEmpty()) {
                        val currentStepMsg = listSteps.getOrNull(stepIndex) ?: "Finished"
                        
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .background(Color(0xFFFFFDE7), RoundedCornerShape(10.dp))
                                .border(1.dp, Color(0xFFFFF59D), RoundedCornerShape(10.dp))
                                .padding(12.dp)
                        ) {
                            Text(
                                text = currentStepMsg,
                                fontSize = 12.sp,
                                color = Color(0xFF5D4037),
                                lineHeight = 18.sp
                            )
                        }

                        Spacer(modifier = Modifier.height(12.dp))

                        // Stepper HUD navigator button
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Button(
                                onClick = { if (stepIndex > 0) stepIndex-- },
                                enabled = stepIndex > 0,
                                colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF1E88E5)),
                                shape = RoundedCornerShape(10.dp)
                            ) {
                                Text("Prev Step", fontSize = 11.sp, fontWeight = FontWeight.Bold)
                            }

                            Text(
                                text = "Step ${stepIndex + 1} / ${listSteps.size}",
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Bold,
                                color = Color(0xFF78909C)
                            )

                            Button(
                                onClick = { if (stepIndex < listSteps.size - 1) stepIndex++ },
                                enabled = stepIndex < listSteps.size - 1,
                                colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF1E88E5)),
                                shape = RoundedCornerShape(10.dp)
                            ) {
                                Text("Next Step", fontSize = 11.sp, fontWeight = FontWeight.Bold)
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun LearnVedicWidget() {
    var numA by remember { mutableStateOf("94") }
    var numB by remember { mutableStateOf("97") }

    val intA = numA.toIntOrNull() ?: 90
    val intB = numB.toIntOrNull() ?: 90

    // Differences
    val diffA = 100 - intA
    val diffB = 100 - intB

    // Vedic computations
    val crossSub = intA - diffB // or intB - diffA
    val prodDiff = diffA * diffB
    val finalAnswer = intA * intB

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .background(Color.White, RoundedCornerShape(20.dp))
            .border(2.dp, Color(0xFF00796B).copy(alpha = 0.4f), RoundedCornerShape(20.dp))
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        item {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Box(
                    modifier = Modifier.size(36.dp).background(Color(0xFFE0F2F1), CircleShape),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(imageVector = Icons.Default.CheckCircle, contentDescription = null, tint = Color(0xFF00796B))
                }
                Spacer(modifier = Modifier.width(10.dp))
                Column {
                    Text("Vedic Math: Nikhilam Base Sutra 🕉️", fontWeight = FontWeight.Bold, fontSize = 15.sp, color = Color(0xFF00796B))
                    Text("Compute multiplication of large numbers near bases of 10/100/1000 rapidly!", fontSize = 11.sp, color = Color(0xFF78909C))
                }
            }
        }

        item {
            Card(
                colors = CardDefaults.cardColors(containerColor = Color(0xFFE0F2F1)),
                shape = RoundedCornerShape(12.dp)
            ) {
                Column(modifier = Modifier.padding(12.dp)) {
                    Text(
                        text = "🧠 The Base Nikhilam Principle:",
                        fontWeight = FontWeight.Bold,
                        fontSize = 13.sp,
                        color = Color(0xFF004D40)
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = "When numbers are close to 100:\n1. Find their difference from 100 (diffs are 100 - value).\n2. Subtract either number's difference crossing-over from the other number. This forms the First Half.\n3. Multiply the two differences. This forms the Second Half.\nCombine them to get the final result immediately!",
                        fontSize = 11.sp,
                        color = Color(0xFF37474F),
                        lineHeight = 16.sp
                    )
                }
            }
        }

        item {
            Column(modifier = Modifier.fillMaxWidth()) {
                Text(
                    text = "Pick a Demonstration Calculation:",
                    fontSize = 13.sp,
                    fontWeight = FontWeight.Bold,
                    color = Color(0xFF546E7A)
                )
                Spacer(modifier = Modifier.height(8.dp))

                val pairs = listOf("96" to "97", "95" to "98", "92" to "96", "98" to "99")
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    pairs.forEach { (a, b) ->
                        val isSel = numA == a && numB == b
                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .clip(RoundedCornerShape(10.dp))
                                .background(if (isSel) Color(0xFF00796B) else Color(0xFFECEFF1))
                                .clickable {
                                    numA = a
                                    numB = b
                                }
                                .padding(vertical = 10.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = "$a×$b",
                                fontWeight = FontWeight.Bold,
                                color = if (isSel) Color.White else Color(0xFF455A64),
                                fontSize = 12.sp
                            )
                        }
                    }
                }
            }
        }

        item {
            Card(
                colors = CardDefaults.cardColors(containerColor = Color(0xFFFAFAFA)),
                border = BorderStroke(1.5.dp, Color(0xFFECEFF1)),
                shape = RoundedCornerShape(16.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(14.dp)) {
                    Text(
                        text = "Vedic Visual Formula Process:",
                        fontWeight = FontWeight.Bold,
                        fontSize = 14.sp,
                        color = Color(0xFF37474F),
                        modifier = Modifier.padding(bottom = 8.dp)
                    )

                    // Mathematical table visual illustration
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .background(Color.White, RoundedCornerShape(10.dp))
                            .border(1.dp, Color(0xFFCFD8DC), RoundedCornerShape(10.dp))
                            .padding(12.dp)
                    ) {
                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                            Text("Number", fontWeight = FontWeight.Bold, fontSize = 12.sp, color = Color(0xFF546E7A))
                            Text("Difference from 100", fontWeight = FontWeight.Bold, fontSize = 12.sp, color = Color(0xFF546E7A))
                        }
                        Divider(modifier = Modifier.padding(vertical = 4.dp))
                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                            Text("$intA", fontWeight = FontWeight.Bold, fontSize = 14.sp, color = Color(0xFF263238))
                            Text("-$diffA", fontWeight = FontWeight.Bold, fontSize = 14.sp, color = Color(0xFFD32F2F))
                        }
                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                            Text("$intB", fontWeight = FontWeight.Bold, fontSize = 14.sp, color = Color(0xFF263238))
                            Text("-$diffB", fontWeight = FontWeight.Bold, fontSize = 14.sp, color = Color(0xFFD32F2F))
                        }
                    }

                    Spacer(modifier = Modifier.height(12.dp))

                    Text(
                        text = "Step 1: First Half of Answer (Cross-Sub)",
                        fontWeight = FontWeight.Bold,
                        fontSize = 12.sp,
                        color = Color(0xFF00796B)
                    )
                    Text(
                        text = "$intA - $diffB = **$crossSub** (or $intB - $diffA = $crossSub)",
                        fontSize = 13.sp,
                        color = Color(0xFF37474F)
                    )

                    Spacer(modifier = Modifier.height(8.dp))

                    Text(
                        text = "Step 2: Second Half of Answer (Product of Diffs)",
                        fontWeight = FontWeight.Bold,
                        fontSize = 12.sp,
                        color = Color(0xFF00796B)
                    )
                    Text(
                        text = "(-$diffA) × (-$diffB) = **${prodDiff.toString().padStart(2, '0')}**",
                        fontSize = 13.sp,
                        color = Color(0xFF37474F)
                    )

                    Spacer(modifier = Modifier.height(12.dp))

                    // Final answer board
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .background(Color(0xFFE0F2F1), RoundedCornerShape(12.dp))
                            .border(1.5.dp, Color(0xFF00796B), RoundedCornerShape(12.dp))
                            .padding(12.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = "⚡ Combine: Base Half ($crossSub) + Prod Half (${prodDiff.toString().padStart(2, '0')}) = $finalAnswer!",
                            fontWeight = FontWeight.ExtraBold,
                            fontSize = 15.sp,
                            color = Color(0xFF004D40)
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun LearnLeftToRightWidget() {
    var numA by remember { mutableStateOf("48") }
    var numB by remember { mutableStateOf("37") }

    val intA = numA.toIntOrNull() ?: 40
    val intB = numB.toIntOrNull() ?: 30

    val tensA = (intA / 10) * 10
    val tensB = (intB / 10) * 10
    val unitsA = intA % 10
    val unitsB = intB % 10

    val tensSum = tensA + tensB
    val step1 = tensSum + unitsA
    val finalSum = intA + intB

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .background(Color.White, RoundedCornerShape(20.dp))
            .border(2.dp, Color(0xFFE65100).copy(alpha = 0.4f), RoundedCornerShape(20.dp))
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        item {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Box(
                    modifier = Modifier.size(36.dp).background(Color(0xFFFFE0B2), CircleShape),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(imageVector = Icons.Default.PlayArrow, contentDescription = null, tint = Color(0xFFE65100))
                }
                Spacer(modifier = Modifier.width(10.dp))
                Column {
                    Text("Left-To-Right Rapid Addition Sums 🚀", fontWeight = FontWeight.Bold, fontSize = 15.sp, color = Color(0xFFE65100))
                    Text("Learn how math champions sum up numbers instantly!", fontSize = 11.sp, color = Color(0xFF78909C))
                }
            }
        }

        item {
            Card(
                colors = CardDefaults.cardColors(containerColor = Color(0xFFFFE0B2)),
                shape = RoundedCornerShape(12.dp)
            ) {
                Column(modifier = Modifier.padding(12.dp)) {
                    Text(
                        text = "🧠 Why Left-To-Right Is Better:",
                        fontWeight = FontWeight.Bold,
                        fontSize = 13.sp,
                        color = Color(0xFFE65100)
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = "School addition goes right-to-left. That requires holding invisible numbers in memory while writing down numbers from right. Mental champions calculate addition left-to-right:\n1. Add the tens columns first to form an initial anchor.\n2. Add the first units digit to that anchor.\n3. Add the second units digit. Keep accumulating!\nThis frees up short-term memory entirely!",
                        fontSize = 11.sp,
                        color = Color(0xFF37474F),
                        lineHeight = 16.sp
                    )
                }
            }
        }

        item {
            Column(modifier = Modifier.fillMaxWidth()) {
                Text(
                    text = "Pick a Speed Demo Set:",
                    fontSize = 13.sp,
                    fontWeight = FontWeight.Bold,
                    color = Color(0xFF546E7A)
                )
                Spacer(modifier = Modifier.height(8.dp))

                val combinations = listOf("58" to "27", "64" to "19", "47" to "36", "79" to "45")
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    combinations.forEach { (a, b) ->
                        val isSel = numA == a && numB == b
                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .clip(RoundedCornerShape(10.dp))
                                .background(if (isSel) Color(0xFFE65100) else Color(0xFFECEFF1))
                                .clickable {
                                    numA = a
                                    numB = b
                                }
                                .padding(vertical = 10.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = "$a+$b",
                                fontWeight = FontWeight.Bold,
                                color = if (isSel) Color.White else Color(0xFF455A64),
                                fontSize = 12.sp
                            )
                        }
                    }
                }
            }
        }

        item {
            Card(
                colors = CardDefaults.cardColors(containerColor = Color(0xFFFAFAFA)),
                border = BorderStroke(1.5.dp, Color(0xFFECEFF1)),
                shape = RoundedCornerShape(16.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(14.dp)) {
                    Text(
                        text = "Accrual Accumulation Steps:",
                        fontWeight = FontWeight.Bold,
                        fontSize = 14.sp,
                        color = Color(0xFF37474F),
                        modifier = Modifier.padding(bottom = 8.dp)
                    )

                    // Steps row
                    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Box(modifier = Modifier.size(24.dp).background(Color(0xFFE65100), CircleShape), contentAlignment = Alignment.Center) {
                                Text("1", color = Color.White, fontWeight = FontWeight.Bold, fontSize = 11.sp)
                            }
                            Spacer(modifier = Modifier.width(10.dp))
                            Text(
                                text = "Grab and add the **Tens** group:\n$tensA + $tensB = **$tensSum**",
                                fontSize = 13.sp,
                                color = Color(0xFF37474F)
                            )
                        }

                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Box(modifier = Modifier.size(24.dp).background(Color(0xFFE65100), CircleShape), contentAlignment = Alignment.Center) {
                                Text("2", color = Color.White, fontWeight = FontWeight.Bold, fontSize = 11.sp)
                            }
                            Spacer(modifier = Modifier.width(10.dp))
                            Text(
                                text = "Add the first unit digit ($unitsA):\n$tensSum + $unitsA = **$step1**",
                                fontSize = 13.sp,
                                color = Color(0xFF37474F)
                            )
                        }

                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Box(modifier = Modifier.size(24.dp).background(Color(0xFFE65100), CircleShape), contentAlignment = Alignment.Center) {
                                Text("3", color = Color.White, fontWeight = FontWeight.Bold, fontSize = 11.sp)
                            }
                            Spacer(modifier = Modifier.width(10.dp))
                            Text(
                                text = "Add the remaining unit digit ($unitsB):\n$step1 + $unitsB = **$finalSum**",
                                fontSize = 13.sp,
                                color = Color(0xFF37474F)
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(16.dp))

                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .background(Color(0xFFFFF3E0), RoundedCornerShape(11.dp))
                            .border(1.5.dp, Color(0xFFFF9800), RoundedCornerShape(11.dp))
                            .padding(12.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = "🧠 Total calculated in your mind: $finalSum!",
                            fontWeight = FontWeight.ExtraBold,
                            fontSize = 15.sp,
                            color = Color(0xFF8D6E63)
                        )
                    }
                }
            }
        }
    }
}

// -------------------------------------------------------------------------
// PRACTICE SPEED ARENA
// -------------------------------------------------------------------------
data class DojoProblem(
    val id: String = UUID.randomUUID().toString(),
    val question: String,
    val optionsList: List<String>,
    val correctAnswer: String,
    val explanation: String,
    val type: MentalMathTechnique
)

enum class ComplexityLevel(val levelNumber: Int, val title: String, val description: String, val badgeColor: Color, val contentColor: Color) {
    LEVEL_1(1, "Bronze (Beginner)", "Fundamental concepts with single transfers.", Color(0xFFCD7F32), Color.White),
    LEVEL_2(2, "Silver (Novice)", "Added complexity with minor carries.", Color(0xFF78909C), Color.White),
    LEVEL_3(3, "Gold (Intermediate)", "Standard real-world arithmetic challenges.", Color(0xFFFFB300), Color(0xFF3E2723)),
    LEVEL_4(4, "Platinum (Advanced)", "Intense multi-step mental carry chains.", Color(0xFF0288D1), Color.White),
    LEVEL_5(5, "Diamond (Grandmaster)", "Elite mental speed computation limits.", Color(0xFF00E5FF), Color(0xFF263238))
}

fun generateCustomProblem(category: MentalMathTechnique, level: ComplexityLevel, seed: Int): DojoProblem {
    val randomVal = Random(seed + System.currentTimeMillis().toInt()).nextInt(100)
    
    return when (category) {
        MentalMathTechnique.TRACHTENBERG_11 -> {
            when (level) {
                ComplexityLevel.LEVEL_1 -> {
                    val tens = (1..6).random()
                    val units = (0..(9 - tens)).random()
                    val num = tens * 10 + units
                    val ans = num * 11
                    DojoProblem(
                        question = "$num × 11",
                        optionsList = listOf("$ans", "${ans - 11}", "${ans + 11}", "${ans + 22}"),
                        correctAnswer = "$ans",
                        explanation = "⚡ Trachtenberg 11s (Beginner):\n" +
                                "Multiplying $num by 11:\n" +
                                "1. Rightmost digit is $units, write down **$units**.\n" +
                                "2. Add neighbors: $tens + $units = **${tens + units}**.\n" +
                                "3. Leftmost digit is $tens. Write **$tens**.\n" +
                                "Combine them left-to-right to get **$ans** instantly!",
                        type = MentalMathTechnique.TRACHTENBERG_11
                    )
                }
                ComplexityLevel.LEVEL_2 -> {
                    var tens = (3..9).random()
                    var units = (10 - tens..9).random()
                    val num = tens * 10 + units
                    val ans = num * 11
                    val sum = tens + units
                    val middleDigit = sum % 10
                    val leading = tens + 1
                    DojoProblem(
                        question = "$num × 11",
                        optionsList = listOf("$ans", "${ans - 11}", "${ans + 11}", "${ans + 20}"),
                        correctAnswer = "$ans",
                        explanation = "⚡ Trachtenberg 11s (Novice with Carry):\n" +
                                "Multiplying $num by 11:\n" +
                                "1. Rightmost digit is $units, write **$units**.\n" +
                                "2. Add neighbors: $tens + $units = **$sum**. Write **$middleDigit** and carry **1**.\n" +
                                "3. Leftmost digit is $tens. Add carry: $tens + 1 = **$leading**.\n" +
                                "Combine them left-to-right to get **$ans**!",
                        type = MentalMathTechnique.TRACHTENBERG_11
                    )
                }
                ComplexityLevel.LEVEL_3 -> {
                    val hundreds = (1..3).random()
                    val tens = (1..4).random()
                    val units = (1..4).random()
                    val num = hundreds * 100 + tens * 10 + units
                    val ans = num * 11
                    
                    val step1 = units
                    val step2 = tens + units
                    val step3 = hundreds + tens
                    val step4 = hundreds
                    
                    DojoProblem(
                        question = "$num × 11",
                        optionsList = listOf("$ans", "${ans - 11}", "${ans + 11}", "${ans + 110}"),
                        correctAnswer = "$ans",
                        explanation = "⚡ Trachtenberg 11s (Intermediate 3-Digit):\n" +
                                "Multiplying $num by 11:\n" +
                                "1. Rightmost digit is **$step1**.\n" +
                                "2. Next unit: $tens + $units = **$step2**.\n" +
                                "3. Next unit: $hundreds + $tens = **$step3**.\n" +
                                "4. Leftmost digit is **$step4**.\n" +
                                "Putting it all together yields **$ans**!",
                        type = MentalMathTechnique.TRACHTENBERG_11
                    )
                }
                ComplexityLevel.LEVEL_4 -> {
                    val hundreds = (5..9).random()
                    val tens = (5..9).random()
                    val units = (5..9).random()
                    val num = hundreds * 100 + tens * 10 + units
                    val ans = num * 11
                    
                    val sum1 = tens + units
                    val carry1 = if (sum1 >= 10) 1 else 0
                    val sum2 = hundreds + tens + carry1
                    val carry2 = if (sum2 >= 10) 1 else 0
                    val leading = hundreds + carry2
                    
                    DojoProblem(
                        question = "$num × 11",
                        optionsList = listOf("$ans", "${ans - 11}", "${ans + 11}", "${ans + 110}"),
                        correctAnswer = "$ans",
                        explanation = "⚡ Trachtenberg 11s (Advanced 3-Digit Multi-Carries):\n" +
                                "Multiplying $num by 11:\n" +
                                "1. Rightmost digit: **$units**.\n" +
                                "2. Add: $tens + $units = **$sum1** (Write **${sum1 % 10}**, carry **$carry1**).\n" +
                                "3. Add: $hundreds + $tens + carry($carry1) = **$sum2** (Write **${sum2 % 10}**, carry **$carry2**).\n" +
                                "4. Leftmost digit: $hundreds + carry($carry2) = **$leading**.\n" +
                                "Putting it together results in **$ans**!",
                        type = MentalMathTechnique.TRACHTENBERG_11
                    )
                }
                ComplexityLevel.LEVEL_5 -> {
                    val th = (4..9).random()
                    val hundreds = (5..9).random()
                    val tens = (5..9).random()
                    val units = (5..9).random()
                    val num = th * 1000 + hundreds * 100 + tens * 10 + units
                    val ans = num * 11
                    
                    DojoProblem(
                        question = "$num × 11",
                        optionsList = listOf("$ans", "${ans - 111}", "${ans + 111}", "${ans - 222}"),
                        correctAnswer = "$ans",
                        explanation = "⚡ Trachtenberg 11s (Grandmaster 4-Digit):\n" +
                                "Multiplying $num by 11:\n" +
                                "Using Trachtenberg neighbors: Add each digit to its right neighbor. Carries accrue dynamically:\n" +
                                "1. Rightmost: **$units**\n" +
                                "2. $tens + $units = **${tens+units}**\n" +
                                "3. $hundreds + $tens = **${hundreds+tens}**\n" +
                                "4. $th + $hundreds = **${th+hundreds}**\n" +
                                "5. Leading is $th plus final carry-over.\n" +
                                "Total: **$ans**!",
                        type = MentalMathTechnique.TRACHTENBERG_11
                    )
                }
            }
        }
        MentalMathTechnique.VEDIC_BASE_100 -> {
            when (level) {
                ComplexityLevel.LEVEL_1 -> {
                    val a = (97..99).random()
                    val b = (97..99).random()
                    val ans = a * b
                    val diffA = 100 - a
                    val diffB = 100 - b
                    val cross = a - diffB
                    val p = diffA * diffB
                    val pStr = p.toString().padStart(2, '0')
                    DojoProblem(
                        question = "$a × $b",
                        optionsList = listOf("$ans", "${ans - 10}", "${ans + 10}", "${ans + 100}"),
                        correctAnswer = "$ans",
                        explanation = "⚡ Vedic Base 100 (Beginner Subtraction):\n" +
                                "Multiply $a × $b close to 100:\n" +
                                "1. Deviations from 100: $a is **-$diffA** & $b is **-$diffB**.\n" +
                                "2. Cross-subtract: $a - $diffB = **$cross** (First half).\n" +
                                "3. Multiply deviations: -$diffA × -$diffB = **$pStr** (Second half).\n" +
                                "Combined Nikhilam product: **$ans**!",
                        type = MentalMathTechnique.VEDIC_BASE_100
                    )
                }
                ComplexityLevel.LEVEL_2 -> {
                    val a = (91..96).random()
                    val b = (91..96).random()
                    val ans = a * b
                    val diffA = 100 - a
                    val diffB = 100 - b
                    val cross = a - diffB
                    val p = diffA * diffB
                    val pStr = p.toString().padStart(2, '0')
                    DojoProblem(
                        question = "$a × $b",
                        optionsList = listOf("$ans", "${ans - 100}", "${ans + 100}", "${ans + 200}"),
                        correctAnswer = "$ans",
                        explanation = "⚡ Vedic Base 100 (Novice Wider Diffs):\n" +
                                "Multiply $a × $b:\n" +
                                "1. Deviations are **-$diffA** & **-$diffB**.\n" +
                                "2. Cross-subtract: $a - $diffB = **$cross**.\n" +
                                "3. Multiply devs: $diffA × $diffB = **$pStr**.\n" +
                                "Sutra combines First Half ($cross) + Second Half ($pStr) = **$ans**!",
                        type = MentalMathTechnique.VEDIC_BASE_100
                    )
                }
                ComplexityLevel.LEVEL_3 -> {
                    val a = (101..106).random()
                    val b = (101..106).random()
                    val ans = a * b
                    val diffA = a - 100
                    val diffB = b - 100
                    val cross = a + diffB
                    val p = diffA * diffB
                    val pStr = p.toString().padStart(2, '0')
                    DojoProblem(
                        question = "$a × $b",
                        optionsList = listOf("$ans", "${ans - 100}", "${ans + 100}", "${ans - 10}"),
                        correctAnswer = "$ans",
                        explanation = "⚡ Vedic Base 100 (Intermediate Addition Above 100):\n" +
                                "Multiply $a × $b:\n" +
                                "1. Deviations from base 100: **+$diffA** & **+$diffB**.\n" +
                                "2. Cross-ADD: $a + $diffB = **$cross**.\n" +
                                "3. Multiply deviations: $diffA × $diffB = **$pStr**.\n" +
                                "Merged Nikhilam parts: **$ans**!",
                        type = MentalMathTechnique.VEDIC_BASE_100
                    )
                }
                ComplexityLevel.LEVEL_4 -> {
                    val a = (95..98).random()
                    val b = (102..105).random()
                    val ans = a * b
                    val diffA = 100 - a
                    val diffB = b - 100
                    val cross = a + diffB
                    val p = -diffA * diffB
                    val baseValue = cross * 100
                    DojoProblem(
                        question = "$a × $b",
                        optionsList = listOf("$ans", "${ans + 50}", "${ans - 50}", "${ans + 100}"),
                        correctAnswer = "$ans",
                        explanation = "⚡ Vedic Base 100 (Advanced Surplus/Deficit):\n" +
                                "Multiply $a (Deficit) × $b (Surplus):\n" +
                                "1. Deviations: $a has deviation **-$diffA**, $b has deviation **+$diffB**.\n" +
                                "2. Cross-adjust: $a + $diffB = **$cross** (This represents $cross × 100 = **$baseValue**).\n" +
                                "3. Multiplied deviations: -$diffA × +$diffB = **$p**.\n" +
                                "4. Combine: Subtract deviation product size: $baseValue - ${(diffA * diffB)} = **$ans**!",
                        type = MentalMathTechnique.VEDIC_BASE_100
                    )
                }
                ComplexityLevel.LEVEL_5 -> {
                    val a = (82..88).random()
                    val b = (91..94).random()
                    val ans = a * b
                    val diffA = 100 - a
                    val diffB = 100 - b
                    val cross = a - diffB
                    val p = diffA * diffB
                    val carry = p / 100
                    val remainder = p % 100
                    val finalLeft = cross + carry
                    val remStr = remainder.toString().padStart(2, '0')
                    DojoProblem(
                        question = "$a × $b",
                        optionsList = listOf("$ans", "${ans - 200}", "${ans + 200}", "${ans - 100}"),
                        correctAnswer = "$ans",
                        explanation = "⚡ Vedic Base 100 (Grandmaster Deviation Carry):\n" +
                                "Multiply $a × $b (farther from 100):\n" +
                                "1. Deviations: **-$diffA** & **-$diffB**.\n" +
                                "2. Cross-subtract: $a - $diffB = **$cross**.\n" +
                                "3. Multiply deviations: -$diffA × -$diffB = **$p**.\n" +
                                "4. Carry-Over Rule: Since base 100 has 2 zeros, carry the hundreds digit ($carry) of $p over to $cross.\n" +
                                "   Left half: $cross + $carry = **$finalLeft**.\n" +
                                "   Right half is **$remStr**.\n" +
                                "Combined: **$ans**!",
                        type = MentalMathTechnique.VEDIC_BASE_100
                    )
                }
            }
        }
        MentalMathTechnique.LEFT_TO_RIGHT_ADD -> {
            when (level) {
                ComplexityLevel.LEVEL_1 -> {
                    val t = (2..8).random()
                    val u = (1..6).random()
                    val b = (1..(9 - u)).random()
                    val a = t * 10 + u
                    val ans = a + b
                    DojoProblem(
                        question = "$a + $b",
                        optionsList = listOf("$ans", "${ans - 1}", "${ans + 1}", "${ans + 10}"),
                        correctAnswer = "$ans",
                        explanation = "⚡ Left-To-Right (Beginner Addition):\n" +
                                "Adding $a + $b:\n" +
                                "1. Tens column is $t (value **${t*10}**).\n" +
                                "2. Sum units: $u + $b = **${u+b}**.\n" +
                                "Combine left-to-right: **$ans**!",
                        type = MentalMathTechnique.LEFT_TO_RIGHT_ADD
                    )
                }
                ComplexityLevel.LEVEL_2 -> {
                    val t1 = (2..5).random()
                    val u1 = (1..5).random()
                    val t2 = (1..4).random()
                    val u2 = (0..(9 - u1)).random()
                    val a = t1 * 10 + u1
                    val b = t2 * 10 + u2
                    val ans = a + b
                    DojoProblem(
                        question = "$a + $b",
                        optionsList = listOf("$ans", "${ans - 10}", "${ans + 10}", "${ans + 2}"),
                        correctAnswer = "$ans",
                        explanation = "⚡ Left-To-Right (Novice No Carries):\n" +
                                "Add $a + $b:\n" +
                                "1. Add tens: ${t1*10} + ${t2*10} = **${(t1+t2)*10}**.\n" +
                                "2. Accumulate units: ${(t1+t2)*10} + $u1 = **${(t1+t2)*10 + u1}**.\n" +
                                "3. Add last unit: + $u2 = **$ans**!",
                        type = MentalMathTechnique.LEFT_TO_RIGHT_ADD
                    )
                }
                ComplexityLevel.LEVEL_3 -> {
                    val t1 = (2..7).random()
                    val u1 = (5..9).random()
                    val t2 = (1..5).random()
                    val u2 = (10 - u1..9).random()
                    val a = t1 * 10 + u1
                    val b = t2 * 10 + u2
                    val ans = a + b
                    val sumTens = (t1 + t2) * 10
                    DojoProblem(
                        question = "$a + $b",
                        optionsList = listOf("$ans", "${ans - 1}", "${ans + 10}", "${ans - 10}"),
                        correctAnswer = "$ans",
                        explanation = "⚡ Left-To-Right (Intermediate with Carry):\n" +
                                "Add $a + $b:\n" +
                                "1. Add tens first: $sumTens.\n" +
                                "2. Add units: $sumTens + $u1 = **${sumTens + u1}**.\n" +
                                "3. Bridge over remaining $u2: ${sumTens + u1} + $u2 = **$ans**.\n" +
                                "Locks the leading numerals in your mind dynamically!",
                        type = MentalMathTechnique.LEFT_TO_RIGHT_ADD
                    )
                }
                ComplexityLevel.LEVEL_4 -> {
                    val a = (125..450).random()
                    val b = (35..95).random()
                    val ans = a + b
                    val aHundreds = (a / 100) * 100
                    val aRest = a % 100
                    DojoProblem(
                        question = "$a + $b",
                        optionsList = listOf("$ans", "${ans - 10}", "${ans + 10}", "${ans - 100}"),
                        correctAnswer = "$ans",
                        explanation = "⚡ Left-To-Right (Advanced 3-digit + 2-digit):\n" +
                                "Add $a + $b:\n" +
                                "1. Isolate the base hundreds: **$aHundreds**.\n" +
                                "2. Add the remainder left-to-right: $aRest + $b = **${aRest + b}**.\n" +
                                "3. Superimpose parts: $aHundreds + ${aRest+b} = **$ans**!",
                        type = MentalMathTechnique.LEFT_TO_RIGHT_ADD
                    )
                }
                ComplexityLevel.LEVEL_5 -> {
                    val a = (255..799).random()
                    val b = (255..799).random()
                    val ans = a + b
                    val hSum = ((a / 100) + (b / 100)) * 100
                    val tSum = (((a / 10) % 10) + ((b / 10) % 10)) * 10
                    val uSum = (a % 10) + (b % 10)
                    DojoProblem(
                        question = "$a + $b",
                        optionsList = listOf("$ans", "${ans - 11}", "${ans + 11}", "${ans - 100}"),
                        correctAnswer = "$ans",
                        explanation = "⚡ Left-To-Right (Grandmaster Addition Overloading):\n" +
                                "Combine $a + $b left to right:\n" +
                                "1. Hundreds: ${a/100*100} + ${b/100*100} = **$hSum**.\n" +
                                "2. Move to Tens: $hSum + $tSum = **${hSum + tSum}**.\n" +
                                "3. Final Units: ${hSum + tSum} + $uSum = **$ans** with immediate, intuitive carries!",
                        type = MentalMathTechnique.LEFT_TO_RIGHT_ADD
                    )
                }
            }
        }
    }
}

@Composable
fun PracticeArenaView(viewModel: MainViewModel, highScore: Int) {
    var activeTypeFilter by remember { mutableStateOf(MentalMathTechnique.TRACHTENBERG_11) }
    
    // Game States
    var isPlaying by remember { mutableStateOf(false) }
    var currentProblemIndex by remember { mutableStateOf(0) }
    var score by remember { mutableStateOf(0) }
    var timeLeftSec by remember { mutableStateOf(20) }
    var isGameOver by remember { mutableStateOf(false) }

    // Adaptive Engine Core States
    var currentLevel by remember { mutableStateOf(ComplexityLevel.LEVEL_1) }
    var activeProblem by remember { mutableStateOf<DojoProblem?>(null) }
    var lastTimeTakenSec by remember { mutableStateOf<Float?>(null) }
    var lastLevelAdjustedBy by remember { mutableStateOf("Challenge started at base level 1.") }
    
    var inputAnswer by remember { mutableStateOf("") }
    var hasAnswered by remember { mutableStateOf(false) }
    var isAnswerCorrect by remember { mutableStateOf(false) }

    // Solution explanation details
    var showExplanationCard by remember { mutableStateOf(false) }

    // Timer coroutine
    LaunchedEffect(isPlaying, currentProblemIndex) {
        if (isPlaying && !hasAnswered) {
            timeLeftSec = 20
            while (timeLeftSec > 0 && !hasAnswered) {
                delay(1000)
                timeLeftSec--
            }
            if (timeLeftSec == 0 && !hasAnswered) {
                hasAnswered = true
                isAnswerCorrect = false
                showExplanationCard = true
                
                // Adaptive adjustment because of timeout response!
                lastTimeTakenSec = 20.0f
                val oldLevel = currentLevel
                if (currentLevel.levelNumber > 1) {
                    currentLevel = ComplexityLevel.values().first { it.levelNumber == oldLevel.levelNumber - 1 }
                }
                lastLevelAdjustedBy = "Timeout response (20s) - Easing complexity to ${currentLevel.title} to rebuild speed"

                // Save CompletedProblem to DB
                activeProblem?.let { prob ->
                    viewModel.saveCompletedProblemDirect(
                        CompletedProblem(
                            question = prob.question,
                            optionsCsv = prob.optionsList.joinToString(","),
                            correctAnswer = prob.correctAnswer,
                            explanation = prob.explanation,
                            userAnswer = "Timeout",
                            isCorrect = false,
                            module = "Mental Math Dojo"
                        )
                    )
                }
            }
        }
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = 16.dp)
            .testTag("practice_arena_box")
    ) {
        if (!isPlaying) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(Color.White, RoundedCornerShape(20.dp))
                    .border(2.dp, Color(0xFF1E88E5).copy(alpha = 0.4f), RoundedCornerShape(20.dp))
                    .padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Box(modifier = Modifier.size(36.dp).background(Color(0xFFE3F2FD), CircleShape), contentAlignment = Alignment.Center) {
                        Icon(imageVector = Icons.Default.PlayArrow, contentDescription = null, tint = Color(0xFF1E88E5))
                    }
                    Spacer(modifier = Modifier.width(10.dp))
                    Column {
                        Text("Adaptive Practice Dojo ⏱️", fontWeight = FontWeight.Bold, fontSize = 16.sp, color = Color(0xFF1565C0))
                        Text("AI engine adapts math complexity to your speed!", fontSize = 11.sp, color = Color(0xFF546E7A))
                    }
                }

                Divider(color = Color(0xFFECEFF1))

                // Collapsible Expert Guide & How-To-Use
                var isDojoGuideExpanded by remember { mutableStateOf(false) }
                Card(
                    colors = CardDefaults.cardColors(containerColor = Color.White),
                    shape = RoundedCornerShape(14.dp),
                    border = BorderStroke(1.5.dp, Color(0xFF1E88E5).copy(alpha = 0.5f)),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(modifier = Modifier.padding(12.dp)) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable { isDojoGuideExpanded = !isDojoGuideExpanded },
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Text(
                                    text = "💡 Dojo Guide: Master the Adaptive Engine",
                                    fontSize = 13.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = Color(0xFF1565C0)
                                )
                            }
                            Text(
                                text = if (isDojoGuideExpanded) "Collapse ▲" else "Expand ▼",
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Bold,
                                color = Color(0xFF1E88E5)
                            )
                        }

                        if (isDojoGuideExpanded) {
                            Spacer(modifier = Modifier.height(8.dp))
                            Text(
                                text = "To get the best speed and mental calibration output:\n\n" +
                                        "• 🤖 **How Adaptive Calibrates**: Standard speed is 20s. Solve questions correctly in **under 9 seconds** to automatically increase complexity (+1 Level). Mistakes or timeouts gently step down parameters (-1 Level) to maintain optimal flow.\n" +
                                        "• ⚔️ **Choose Your Sprint**: Select Trachtenberg 11s, Vedic Base 100, or Left-to-Right Addition based on the speed trick you want to exercise.\n" +
                                        "• 🎖️ **Diamond Rank Goal**: Levels scale from Bronze up to Diamond! Try to maintain rapid correct streaks to achieve Diamond status and record a high score on your dashboard profile.",
                                fontSize = 11.sp,
                                color = Color(0xFF1565C0),
                                lineHeight = 16.sp
                            )
                        }
                    }
                }

                Text(
                    text = "1. Choose Your Mental Math Technique:",
                    fontSize = 13.sp,
                    fontWeight = FontWeight.Bold,
                    color = Color(0xFF37474F)
                )

                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    TechniqueChoiceCard(
                        title = "Trachtenberg 11s Sprint",
                        descr = "Rapidly multiply dynamic digits by 11 with neighbor additions.",
                        isSel = activeTypeFilter == MentalMathTechnique.TRACHTENBERG_11,
                        color = Color(0xFF0D47A1),
                        onClick = { activeTypeFilter = MentalMathTechnique.TRACHTENBERG_11 },
                        testTag = "filter_trachtenberg"
                    )

                    TechniqueChoiceCard(
                        title = "Vedic Base 100 Speedrun",
                        descr = "Instantly multiply close double digits with Nikhilam Base.",
                        isSel = activeTypeFilter == MentalMathTechnique.VEDIC_BASE_100,
                        color = Color(0xFF00796B),
                        onClick = { activeTypeFilter = MentalMathTechnique.VEDIC_BASE_100 },
                        testTag = "filter_vedic"
                    )

                    TechniqueChoiceCard(
                        title = "Left-To-Right Rapid Sum Addition",
                        descr = "Practice accumulating double/triple digit sums left-to-right.",
                        isSel = activeTypeFilter == MentalMathTechnique.LEFT_TO_RIGHT_ADD,
                        color = Color(0xFFE65100),
                        onClick = { activeTypeFilter = MentalMathTechnique.LEFT_TO_RIGHT_ADD },
                        testTag = "filter_lr"
                    )
                }

                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(Color(0xFFFFFDE7), RoundedCornerShape(12.dp))
                        .padding(12.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column {
                        Text("Personal High Score", fontSize = 11.sp, fontWeight = FontWeight.Bold, color = Color(0xFF5D4037))
                        Text("$highScore Correct Answers", fontSize = 14.sp, fontWeight = FontWeight.ExtraBold, color = Color(0xFFF57F17))
                    }

                    Icon(imageVector = Icons.Default.Star, contentDescription = null, tint = Color(0xFFFFB300), modifier = Modifier.size(28.dp))
                }

                Button(
                    onClick = {
                        score = 0
                        currentProblemIndex = 0
                        isPlaying = true
                        isGameOver = false
                        inputAnswer = ""
                        hasAnswered = false
                        showExplanationCard = false
                        currentLevel = ComplexityLevel.LEVEL_1
                        activeProblem = generateCustomProblem(category = activeTypeFilter, level = currentLevel, seed = Random.nextInt(1, 10000))
                        lastTimeTakenSec = null
                        lastLevelAdjustedBy = "Challenge started at Bronze Level 1."
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF1E88E5)),
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(50.dp)
                        .testTag("start_dojo_practice_btn")
                ) {
                    Text("START ADAPTIVE SPRINT ⚡", fontWeight = FontWeight.Black, fontSize = 14.sp)
                }
            }
        } else if (isGameOver) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(Color.White, RoundedCornerShape(24.dp))
                    .border(2.dp, Color(0xFF4CAF50).copy(alpha = 0.4f), RoundedCornerShape(24.dp))
                    .padding(24.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                Box(
                    modifier = Modifier
                        .size(64.dp)
                        .background(Color(0xFFE8F5E9), CircleShape),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(imageVector = Icons.Default.Star, contentDescription = null, tint = Color(0xFF2E7D32), modifier = Modifier.size(36.dp))
                }

                Text(
                    text = "Adaptive Sprint Finished! 🎉",
                    fontSize = 20.sp,
                    fontWeight = FontWeight.Black,
                    color = Color(0xFF2E7D32)
                )

                Text(
                    text = "Adaptive Summary: You successfully solved **$score** of 5 variable complexity problems, finishing at **${currentLevel.title}**!",
                    fontSize = 13.sp,
                    color = Color(0xFF455A64),
                    textAlign = TextAlign.Center
                )

                val isNewHS = score > highScore
                if (isNewHS) {
                    Box(
                        modifier = Modifier
                            .background(Color(0xFFFFF9C4), RoundedCornerShape(12.dp))
                            .border(1.5.dp, Color(0xFFFFD54F), RoundedCornerShape(12.dp))
                            .padding(horizontal = 16.dp, vertical = 8.dp)
                    ) {
                        Text(
                            text = "👑 NEW ADAPTIVE RECORD! 👑",
                            fontWeight = FontWeight.Black,
                            fontSize = 12.sp,
                            color = Color(0xFFF57C00)
                        )
                    }
                    LaunchedEffect(Unit) {
                        viewModel.updateMentalMathHighScore(score)
                    }
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Button(
                        onClick = {
                            isPlaying = false
                            isGameOver = false
                        },
                        colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF90A4AE)),
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier.weight(1f)
                    ) {
                        Text("Exit Dojo", fontWeight = FontWeight.Bold, fontSize = 13.sp)
                    }

                    Button(
                        onClick = {
                            score = 0
                            currentProblemIndex = 0
                            isPlaying = true
                            isGameOver = false
                            inputAnswer = ""
                            hasAnswered = false
                            showExplanationCard = false
                            currentLevel = ComplexityLevel.LEVEL_1
                            activeProblem = generateCustomProblem(category = activeTypeFilter, level = currentLevel, seed = Random.nextInt(1, 10000))
                            lastTimeTakenSec = null
                            lastLevelAdjustedBy = "Challenge restarted at Bronze Level 1."
                        },
                        colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF1E88E5)),
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier.weight(1.5f)
                    ) {
                        Text("Sprint Again 🔄", fontWeight = FontWeight.Bold, fontSize = 13.sp)
                    }
                }
            }
        } else {
            // Running Game Screen with Telemetry / Adaptive Engine state HUD
            activeProblem?.let { prob ->
                LazyColumn(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(Color.White, RoundedCornerShape(20.dp))
                        .border(1.5.dp, Color(0xFFECEFF1), RoundedCornerShape(20.dp))
                        .padding(16.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    // HUD with Progress and Score
                    item {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = "Problem ${currentProblemIndex + 1} / 5",
                                fontWeight = FontWeight.Bold,
                                fontSize = 12.sp,
                                color = Color(0xFF78909C)
                            )

                            Text(
                                text = "Correct: $score",
                                fontWeight = FontWeight.Black,
                                fontSize = 13.sp,
                                color = Color(0xFF2E7D32)
                            )
                        }
                    }

                    // ProgressBar Timer representation
                    item {
                        val timerProgress = timeLeftSec.toFloat() / 20f
                        Column(modifier = Modifier.fillMaxWidth()) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(bottom = 2.dp),
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Text("Remaining Time:", fontSize = 10.sp, color = Color(0xFF90A4AE))
                                Text("${timeLeftSec}s", fontSize = 11.sp, fontWeight = FontWeight.Bold, color = if (timeLeftSec <= 5) Color.Red else Color(0xFF546E7A))
                            }
                            LinearProgressIndicator(
                                progress = timerProgress,
                                color = if (timeLeftSec <= 5) Color(0xFFE91E63) else Color(0xFF1E88E5),
                                trackColor = Color(0xFFECEFF1),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(6.dp)
                                    .clip(RoundedCornerShape(3.dp))
                            )
                        }
                    }

                    // ADAPTIVE TELEMETRY CARD (The Cognitive Engine brainwaves monitor!)
                    item {
                        Card(
                            colors = CardDefaults.cardColors(containerColor = Color(0xFFFAFBFD)),
                            border = BorderStroke(1.dp, Color(0xFFECEFF1)),
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Column(modifier = Modifier.padding(10.dp)) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text(
                                        text = "🧠 COGNITIVE ENGINE FOCUS",
                                        fontWeight = FontWeight.Bold,
                                        fontSize = 11.sp,
                                        color = Color(0xFF1266F1)
                                    )
                                    
                                    Box(
                                        modifier = Modifier
                                            .background(currentLevel.badgeColor, RoundedCornerShape(6.dp))
                                            .padding(horizontal = 6.dp, vertical = 2.dp)
                                    ) {
                                        Text(
                                            text = currentLevel.title,
                                            fontWeight = FontWeight.ExtraBold,
                                            fontSize = 9.sp,
                                            color = currentLevel.contentColor
                                        )
                                    }
                                }
                                
                                Spacer(modifier = Modifier.height(6.dp))
                                
                                Text(
                                    text = currentLevel.description,
                                    fontSize = 10.sp,
                                    color = Color(0xFF546E7A)
                                )
                                
                                Divider(modifier = Modifier.padding(vertical = 6.dp), color = Color(0xFFECEFF1))
                                
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Text(
                                        text = "Status: ",
                                        fontWeight = FontWeight.Bold,
                                        fontSize = 9.sp,
                                        color = Color(0xFF455A64)
                                    )
                                    Text(
                                        text = lastLevelAdjustedBy,
                                        fontSize = 9.sp,
                                        fontWeight = FontWeight.Medium,
                                        color = Color(0xFF00796B)
                                    )
                                }
                            }
                        }
                    }

                    // Problem Display Billboard
                    item {
                        Card(
                            colors = CardDefaults.cardColors(containerColor = Color(0xFFFAFAFA)),
                            border = BorderStroke(1.5.dp, Color(0xFFECEFF1)),
                            shape = RoundedCornerShape(16.dp),
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(95.dp)
                        ) {
                            Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                    Text(
                                        text = prob.question,
                                        fontSize = 28.sp,
                                        fontWeight = FontWeight.Black,
                                        color = Color(0xFF1A237E)
                                    )
                                    Text(
                                        text = when (prob.type) {
                                            MentalMathTechnique.TRACHTENBERG_11 -> "Shortcut of 11s System"
                                            MentalMathTechnique.VEDIC_BASE_100 -> "Nikhilam Base 100 Speed"
                                            MentalMathTechnique.LEFT_TO_RIGHT_ADD -> "Left-To-Right Accrual"
                                        },
                                        fontSize = 11.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = Color(0xFF78909C)
                                    )
                                }
                            }
                        }
                    }

                    // Input Text Display Box
                    item {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .background(Color(0xFFEEEEEE), RoundedCornerShape(12.dp))
                                .border(2.dp, if (hasAnswered) (if (isAnswerCorrect) Color(0xFF2E7D32) else Color(0xFFC2185B)) else Color(0xFF1E88E5), RoundedCornerShape(12.dp))
                                .padding(10.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = if (inputAnswer.isEmpty()) "Type your answer..." else inputAnswer,
                                fontSize = 20.sp,
                                fontWeight = FontWeight.Bold,
                                color = if (inputAnswer.isEmpty()) Color(0xFF90A4AE) else Color(0xFF263238)
                            )
                        }
                    }

                    if (!hasAnswered) {
                        item {
                            Column(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(vertical = 2.dp),
                                verticalArrangement = Arrangement.spacedBy(4.dp)
                            ) {
                                for (row in 0..2) {
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                                    ) {
                                        for (col in 1..3) {
                                            val digit = row * 3 + col
                                            KeyButton(
                                                character = "$digit",
                                                onClick = { if (inputAnswer.length < 5) inputAnswer += digit },
                                                modifier = Modifier.weight(1f)
                                            )
                                        }
                                    }
                                }
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                                ) {
                                    KeyButton(
                                        character = "⌫",
                                        onClick = { if (inputAnswer.isNotEmpty()) inputAnswer = inputAnswer.dropLast(1) },
                                        modifier = Modifier.weight(1f),
                                        color = Color(0xFFECEFF1),
                                        tintColor = Color(0xFF546E7A)
                                    )
                                    KeyButton(
                                        character = "0",
                                        onClick = { if (inputAnswer.length < 5) inputAnswer += "0" },
                                        modifier = Modifier.weight(1f)
                                    )
                                    KeyButton(
                                        character = "OK Check",
                                        onClick = {
                                            if (inputAnswer.isNotEmpty()) {
                                                hasAnswered = true
                                                isAnswerCorrect = inputAnswer == prob.correctAnswer
                                                showExplanationCard = true
                                                
                                                val timeTaken = (20 - timeLeftSec).toFloat()
                                                lastTimeTakenSec = timeTaken
                                                val oldLevel = currentLevel
                                                
                                                if (isAnswerCorrect) {
                                                    score++
                                                    viewModel.adjustStars(3)
                                                    
                                                    if (timeTaken <= 5f) {
                                                        if (oldLevel.levelNumber < 5) {
                                                            currentLevel = ComplexityLevel.values().first { it.levelNumber == oldLevel.levelNumber + 1 }
                                                            lastLevelAdjustedBy = "Lightning speed (${String.format("%.1fs", timeTaken)})! Upgraded to ${currentLevel.title}"
                                                        } else {
                                                            lastLevelAdjustedBy = "Lightning speed (${String.format("%.1fs", timeTaken)})! Retaining max Diamond status"
                                                        }
                                                    } else if (timeTaken <= 9f) {
                                                        if (oldLevel.levelNumber < 5) {
                                                            currentLevel = ComplexityLevel.values().first { it.levelNumber == oldLevel.levelNumber + 1 }
                                                            lastLevelAdjustedBy = "Swift correct response (${String.format("%.1fs", timeTaken)})! Upgraded to ${currentLevel.title}"
                                                        } else {
                                                            lastLevelAdjustedBy = "Swift correct response (${String.format("%.1fs", timeTaken)})! Retaining Diamond status"
                                                        }
                                                    } else {
                                                        lastLevelAdjustedBy = "Correct in ${String.format("%.1fs", timeTaken)} - Retaining ${currentLevel.title} for fluency focus"
                                                    }
                                                } else {
                                                    if (oldLevel.levelNumber > 1) {
                                                        currentLevel = ComplexityLevel.values().first { it.levelNumber == oldLevel.levelNumber - 1 }
                                                        lastLevelAdjustedBy = "Incorrect answer - Easing complexity to ${currentLevel.title}"
                                                    } else {
                                                        lastLevelAdjustedBy = "Incorrect answer - Retaining ${currentLevel.title} to master concepts"
                                                    }
                                                }

                                                // Save CompletedProblem to DB
                                                viewModel.saveCompletedProblemDirect(
                                                    CompletedProblem(
                                                        question = prob.question,
                                                        optionsCsv = prob.optionsList.joinToString(","),
                                                        correctAnswer = prob.correctAnswer,
                                                        explanation = prob.explanation,
                                                        userAnswer = inputAnswer,
                                                        isCorrect = isAnswerCorrect,
                                                        module = "Mental Math Dojo"
                                                    )
                                                )
                                            }
                                        },
                                        modifier = Modifier.weight(1f),
                                        color = Color(0xFF1E88E5),
                                        tintColor = Color.White
                                    )
                                }
                            }
                        }
                    } else {
                        // Feedback & Tutorial card
                        item {
                            Card(
                                colors = CardDefaults.cardColors(
                                    containerColor = if (isAnswerCorrect) Color(0xFFE8F5E9) else Color(0xFFFCE4EC)
                                ),
                                border = BorderStroke(1.5.dp, if (isAnswerCorrect) Color(0xFF81C784) else Color(0xFFF48FB1)),
                                shape = RoundedCornerShape(16.dp),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .testTag("explanation_card")
                            ) {
                                Column(modifier = Modifier.padding(14.dp)) {
                                    Text(
                                        text = if (isAnswerCorrect) "Correct! +3 Stars 🌟" else "Oops! Correct value: ${prob.correctAnswer}",
                                        fontWeight = FontWeight.Black,
                                        fontSize = 15.sp,
                                        color = if (isAnswerCorrect) Color(0xFF2E7D32) else Color(0xFFC2185B)
                                    )
                                    
                                    Spacer(modifier = Modifier.height(4.dp))
                                    
                                    Text(
                                        text = prob.explanation,
                                        fontSize = 12.sp,
                                        color = Color(0xFF37474F),
                                        lineHeight = 17.sp
                                    )

                                    Spacer(modifier = Modifier.height(12.dp))

                                    Button(
                                        onClick = {
                                            if (currentProblemIndex < 5 - 1) {
                                                currentProblemIndex++
                                                inputAnswer = ""
                                                hasAnswered = false
                                                showExplanationCard = false
                                                activeProblem = generateCustomProblem(category = activeTypeFilter, level = currentLevel, seed = Random.nextInt(1, 10000))
                                            } else {
                                                isGameOver = true
                                            }
                                        },
                                        colors = ButtonDefaults.buttonColors(
                                            containerColor = if (isAnswerCorrect) Color(0xFF2E7D32) else Color(0xFFC2185B)
                                        ),
                                        shape = RoundedCornerShape(10.dp),
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .testTag("next_issue_btn")
                                    ) {
                                        Text(
                                            text = if (currentProblemIndex < 5 - 1) "Next Question 🎯" else "Finish Sprint 🏁",
                                            fontWeight = FontWeight.Bold,
                                            fontSize = 12.sp
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun TechniqueChoiceCard(
    title: String,
    descr: String,
    isSel: Boolean,
    color: Color,
    onClick: () -> Unit,
    testTag: String
) {
    Card(
        colors = CardDefaults.cardColors(
            containerColor = if (isSel) color.copy(alpha = 0.08f) else Color.White
        ),
        shape = RoundedCornerShape(12.dp),
        border = BorderStroke(2.dp, if (isSel) color else Color(0xFFECEFF1)),
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
            .testTag(testTag)
    ) {
        Row(
            modifier = Modifier.padding(12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(10.dp)
                    .background(if (isSel) color else Color(0xFFB0BEC5), CircleShape)
            )
            Spacer(modifier = Modifier.width(10.dp))
            Column {
                Text(
                    text = title,
                    fontWeight = FontWeight.Bold,
                    fontSize = 13.sp,
                    color = if (isSel) color else Color(0xFF263238)
                )
                Text(
                    text = descr,
                    fontSize = 10.sp,
                    color = Color(0xFF78909C)
                )
            }
        }
    }
}

@Composable
fun KeyButton(
    character: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    color: Color = Color(0xFFFAFAFA),
    tintColor: Color = Color(0xFF263238)
) {
    Box(
        modifier = modifier
            .clip(RoundedCornerShape(12.dp))
            .background(color)
            .border(1.5.dp, Color(0xFFECEFF1), RoundedCornerShape(12.dp))
            .clickable(onClick = onClick)
            .padding(vertical = 12.dp),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = character,
            fontSize = 16.sp,
            fontWeight = FontWeight.Black,
            color = tintColor
        )
    }
}

// -------------------------------------------------------------------------
// DETAILED GENERATIVE MATHEMATICS SIMULATORS (SEED DYNAMIC TRIGGERS)
// -------------------------------------------------------------------------
fun generateDojoProblems(category: MentalMathTechnique, seedMultiplier: Int): List<DojoProblem> {
    val list = mutableListOf<DojoProblem>()
    
    when (category) {
        MentalMathTechnique.TRACHTENBERG_11 -> {
            val baseSet = listOf(143, 252, 381, 417, 508)
            baseSet.forEachIndexed { idx, num ->
                val calculatedNum = (num + seedMultiplier) % 800 + 101 // ensure clean 3 digit
                val answerVal = calculatedNum * 11
                
                // Solve step breakdown explanation
                val numStr = "0$calculatedNum"
                val d2 = calculatedNum % 10 // Last digit
                val tens = (calculatedNum / 10) % 10
                val hundreds = (calculatedNum / 100) % 10
                
                val expl = "⚡ Trachtenberg 11s Rule:\n" +
                        "1. Last digit is $d2, write down **$d2**.\n" +
                        "2. Add neighbor: $tens + $d2 = ${tens + d2}.\n" +
                        "3. Add neighbor: $hundreds + $tens = ${hundreds + tens}.\n" +
                        "4. Leftmost leading: 0 + $hundreds = $hundreds.\n" +
                        "Accruing carries systematically gives you **$answerVal** instantly!"

                list.add(
                    DojoProblem(
                        question = "$calculatedNum × 11",
                        optionsList = listOf("$answerVal", "${answerVal - 22}", "${answerVal + 22}", "${answerVal + 11}"),
                        correctAnswer = "$answerVal",
                        explanation = expl,
                        type = MentalMathTechnique.TRACHTENBERG_11
                    )
                )
            }
        }
        MentalMathTechnique.VEDIC_BASE_100 -> {
            // Numbers close to 100 like 94, 96, 97, 98, 93
            val rangeA = listOf(94, 96, 95, 98, 93)
            val rangeB = listOf(97, 98, 96, 99, 94)
            for (i in 0..4) {
                val a = rangeA[i]
                val b = rangeB[i]
                val answerVal = a * b
                val diffA = 100 - a
                val diffB = 100 - b
                val crossHalf = a - diffB
                val prodHalf = diffA * diffB
                
                val expl = "⚡ Nikhilam Base 100 Sutra:\n" +
                        "1. Diffs from 100 are (-$diffA) and (-$diffB).\n" +
                        "2. Cross-subtract: $a - $diffB = **$crossHalf** (First Half).\n" +
                        "3. Multiply diffs: -$diffA × -$diffB = **${prodHalf.toString().padStart(2, '0')}** (Second Half).\n" +
                        "Combining them gives **$answerVal**!"

                list.add(
                    DojoProblem(
                        question = "$a × $b",
                        optionsList = listOf("$answerVal", "${answerVal - 10}", "${answerVal + 100}", "${answerVal - 200}"),
                        correctAnswer = "$answerVal",
                        explanation = expl,
                        type = MentalMathTechnique.VEDIC_BASE_100
                    )
                )
            }
        }
        MentalMathTechnique.LEFT_TO_RIGHT_ADD -> {
            val setA = listOf(48, 57, 63, 79, 36)
            val setB = listOf(27, 36, 18, 45, 49)
            for (i in 0..4) {
                val a = setA[i]
                val b = setB[i]
                val answerVal = a + b
                val tensA = (a / 10) * 10
                val tensB = (b / 10) * 10
                val unitsA = a % 10
                val unitsB = b % 10
                
                val expl = "⚡ Left-To-Right Accrual:\n" +
                        "1. Sum tens first: $tensA + $tensB = ${tensA + tensB}.\n" +
                        "2. Add first unit: ${tensA + tensB} + $unitsA = ${tensA + tensB + unitsA}.\n" +
                        "3. Add final unit to get **$answerVal**.\n" +
                        "Allows rapid mental additions without right-to-left carry overload!"

                list.add(
                    DojoProblem(
                        question = "$a + $b",
                        optionsList = listOf("$answerVal", "${answerVal - 1}", "${answerVal + 10}", "${answerVal - 10}"),
                        correctAnswer = "$answerVal",
                        explanation = expl,
                        type = MentalMathTechnique.LEFT_TO_RIGHT_ADD
                    )
                )
            }
        }
    }
    return list
}
