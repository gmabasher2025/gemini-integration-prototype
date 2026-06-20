package com.example.ui.screens

import androidx.compose.animation.*
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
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
import com.example.model.AbacusRod
import com.example.viewmodel.MainViewModel
import com.example.viewmodel.Screen

@Composable
fun AbacusSandboxScreen(viewModel: MainViewModel) {
    val abacusState by viewModel.abacusMatrix.collectAsState()
    
    val profile by viewModel.userProfile.collectAsState()
    val starCount = profile?.stars ?: 0

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(
                brush = Brush.verticalGradient(
                    colors = listOf(
                        Color(0xFFFFF3E0), // Warm melon cream
                        Color(0xFFFFE0B2)  // Warm peach yellow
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
                    .testTag("sandbox_back_button")
            ) {
                Icon(
                    imageVector = Icons.Default.ArrowBack,
                    contentDescription = "Back",
                    tint = Color(0xFFE65100)
                )
            }

            Text(
                text = "Abacus Playground 🧮",
                fontSize = 20.sp,
                fontWeight = FontWeight.Black,
                color = Color(0xFF5D4037)
            )

            IconButton(
                onClick = { viewModel.resetSandboxAbacus() },
                modifier = Modifier
                    .background(Color.White, CircleShape)
                    .testTag("reset_sandbox_beads_button")
            ) {
                Icon(
                    imageVector = Icons.Default.Refresh,
                    contentDescription = "Reset Beads",
                    tint = Color(0xFFD84315)
                )
            }
        }

        Spacer(modifier = Modifier.height(14.dp))

        // Large Chalkboard calculated output display
        Card(
            modifier = Modifier
                .fillMaxWidth()
                .border(2.5.dp, Color(0xFF5D4037), RoundedCornerShape(20.dp)),
            shape = RoundedCornerShape(20.dp),
            colors = CardDefaults.cardColors(containerColor = Color(0xFF2E3D30)) // chalkboard green
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(14.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Text(
                    text = "CHALKBOARD REGISTER",
                    fontSize = 11.sp,
                    color = Color(0xFF81C784),
                    fontWeight = FontWeight.Bold,
                    letterSpacing = 1.sp
                )
                
                Spacer(modifier = Modifier.height(4.dp))
                
                Text(
                    text = "${abacusState.calculatedTotal}",
                    fontSize = 38.sp,
                    fontWeight = FontWeight.Black,
                    color = Color.White,
                    modifier = Modifier.testTag("sandbox_calculated_value")
                )

                // Render rods digit weights underneath
                Row(
                    modifier = Modifier.fillMaxWidth(0.9f),
                    horizontalArrangement = Arrangement.SpaceAround
                ) {
                    val labels = listOf("10K", "1K", "100", "10", "1")
                    labels.forEach { l ->
                        Text(
                            text = l,
                            fontSize = 10.sp,
                            color = Color(0xFFA5D6A7),
                            fontWeight = FontWeight.ExtraBold
                        )
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(10.dp))

        // Collapsible Expert Guide & How-To-Use
        var isGuideExpanded by remember { mutableStateOf(false) }
        Card(
            colors = CardDefaults.cardColors(containerColor = Color.White.copy(alpha = 0.9f)),
            shape = RoundedCornerShape(16.dp),
            border = BorderStroke(1.5.dp, Color(0xFFD7CCC8)),
            modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = 4.dp)
        ) {
            Column(modifier = Modifier.padding(12.dp)) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable { isGuideExpanded = !isGuideExpanded },
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text(
                            text = "💡 Sandbox Guide & How-to-Use",
                            fontSize = 13.sp,
                            fontWeight = FontWeight.Bold,
                            color = Color(0xFF5D4037)
                        )
                    }
                    Text(
                        text = if (isGuideExpanded) "Collapse ▲" else "Expand ▼",
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold,
                        color = Color(0xFFD84315)
                    )
                }

                if (isGuideExpanded) {
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(
                        text = "To get the best output and master abacus arithmetic:\n\n" +
                                "• 🏛️ **Understand the Base**: Columns count left-to-right (Ten-Thousands, Thousands, Hundreds, Tens, and Ones/Units).\n" +
                                "• 🔀 **Soroban vs Suanpan**: Soroban (1 upper bead = 5, 4 lower beads = 1) is ideal for modern base-10 speed drills. Suanpan (2 upper beads = 10, 5 lower beads = 5) is historical and great for complex multi-decimal and base-16 computations.\n" +
                                "• 👆 **Action**: Tap upper and lower rods to slide active beads toward the central horizontal partition bar to calculate.\n" +
                                "• 🔄 **Reset**: Use the top-right refresh button to clear all beads instantly and start a new register run.",
                        fontSize = 12.sp,
                        color = Color(0xFF4E342E),
                        lineHeight = 16.sp
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(10.dp))

        // Toggle layout bar (Soroban vs Suanpan)
        Card(
            colors = CardDefaults.cardColors(containerColor = Color.White.copy(alpha = 0.85f)),
            shape = RoundedCornerShape(16.dp),
            modifier = Modifier.fillMaxWidth(),
            border = BorderStroke(1.5.dp, Color(0xFFFFB74D))
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(8.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text(
                    text = if (abacusState.isSuanpan) "Suanpan Mode (Chinese 2:5)" else "Soroban Mode (Japanese 1:4)",
                    fontSize = 14.sp,
                    fontWeight = FontWeight.Bold,
                    color = Color(0xFFE65100),
                    modifier = Modifier.padding(start = 8.dp)
                )

                Button(
                    onClick = { viewModel.toggleSandboxAbacusType() },
                    colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFFF9800)),
                    shape = RoundedCornerShape(12.dp),
                    contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp)
                ) {
                    Text(
                        text = if (abacusState.isSuanpan) "Switch to Soroban" else "Switch to Suanpan",
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Bold
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(14.dp))

        // Giant 5-Rod Interactive Wooden Abacus Board!
        Card(
            colors = CardDefaults.cardColors(containerColor = Color(0xFF7D563C)), // gorgeous wooden background
            border = BorderStroke(5.dp, Color(0xFF4E342E)),
            shape = RoundedCornerShape(22.dp),
            modifier = Modifier
                .fillMaxWidth()
                .weight(1f)
                .padding(vertical = 4.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxSize(),
                horizontalArrangement = Arrangement.SpaceAround
            ) {
                for (rodIdx in 0 until abacusState.numRods) {
                    val activeRod = abacusState.rods.getOrNull(rodIdx) ?: AbacusRod()
                    Box(
                        modifier = Modifier
                            .fillMaxHeight()
                            .width(62.dp)
                            .border(1.5.dp, Color(0xFF5D4037))
                            .padding(horizontal = 4.dp, vertical = 6.dp)
                    ) {
                        // Rod metal background line drawing
                        Canvas(modifier = Modifier.fillMaxSize()) {
                            // Rod central axis
                            drawLine(
                                color = Color(0xFFCFD8DC),
                                start = Offset(size.width / 2, 0f),
                                end = Offset(size.width / 2, size.height),
                                strokeWidth = 3.dp.toPx()
                            )
                            // Horizontal separator beam line (Suanpan divider is ~32% down)
                            drawLine(
                                color = Color(0xFF3E2723),
                                start = Offset(0f, size.height * 0.32f),
                                end = Offset(size.width, size.height * 0.32f),
                                strokeWidth = 4.dp.toPx()
                            )
                        }

                        // High Performance Clickable overlay layout
                        Column(modifier = Modifier.fillMaxSize()) {
                            // Upper Bead clickable partition
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .weight(1f)
                                    .clickable {
                                        viewModel.triggerBeadAction(rodIdx, isUpper = true)
                                    }
                                    .testTag("sandbox_rod_${rodIdx}_upper"),
                                contentAlignment = Alignment.Center
                            ) {
                                val maxUpper = if (abacusState.isSuanpan) 2 else 1
                                Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                                    for (b in 1..maxUpper) {
                                        val active = b <= activeRod.upperBeadsActive
                                        Box(
                                            modifier = Modifier
                                                .size(48.dp, 16.dp)
                                                .background(
                                                    if (active) Color(0xFFFFB300) else Color(0xFFFFE082).copy(alpha = 0.4f),
                                                    RoundedCornerShape(4.dp)
                                                )
                                                .border(1.5.dp, if (active) Color(0xFFE65100) else Color(0xFF8D6E63), RoundedCornerShape(4.dp))
                                        )
                                    }
                                }
                            }

                            Spacer(modifier = Modifier.height(28.dp)) // separator spacer matching divider bar

                            // Lower Bead clickable partition
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .weight(2.1f)
                                    .clickable {
                                        // Clicking lower section cycles the bead selection dynamically!
                                        val maxLower = if (abacusState.isSuanpan) 5 else 4
                                        val nextCount = (activeRod.lowerBeadsActive + 1) % (maxLower + 1)
                                        viewModel.triggerBeadAction(rodIdx, isUpper = false, beadIndex = nextCount - 1)
                                    }
                                    .testTag("sandbox_rod_${rodIdx}_lower"),
                                contentAlignment = Alignment.Center
                            ) {
                                val maxLower = if (abacusState.isSuanpan) 5 else 4
                                Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                                    for (b in 1..maxLower) {
                                        val active = b <= activeRod.lowerBeadsActive
                                        Box(
                                            modifier = Modifier
                                                .size(48.dp, 14.dp)
                                                .background(
                                                    if (active) Color(0xFFFFD54F) else Color(0xFFFFE082).copy(alpha = 0.4f),
                                                    RoundedCornerShape(4.dp)
                                                )
                                                .border(1.5.dp, if (active) Color(0xFFE65100) else Color(0xFF8D6E63), RoundedCornerShape(4.dp))
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(10.dp))

        Text(
            text = "Tip: Rods represent Millions down to Units from left to right! Tap sections to slide beads.",
            fontSize = 11.sp,
            color = Color(0xFF5D4037),
            textAlign = TextAlign.Center
        )
    }
}
