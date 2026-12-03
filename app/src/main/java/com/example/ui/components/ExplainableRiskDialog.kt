package com.example.ui.components

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.model.SafetyFactorScore
import com.example.ui.theme.*

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ExplainableRiskDialog(
    score: Int,
    factors: List<SafetyFactorScore>,
    onDismiss: () -> Unit
) {
    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true),
        containerColor = Color.White,
        dragHandle = { BottomSheetDefaults.DragHandle() }
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 24.dp, vertical = 12.dp)
                .verticalScroll(rememberScrollState())
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.fillMaxWidth()
            ) {
                SafetyScoreDial(score = score, size = 56.dp)
                Spacer(modifier = Modifier.width(16.dp))
                Column {
                    Text(
                        text = "Explainable Safety Score",
                        fontSize = 20.sp,
                        fontWeight = FontWeight.Bold,
                        color = TextDark
                    )
                    Text(
                        text = "AI transparency breakdown for this route",
                        fontSize = 13.sp,
                        color = TextMuted
                    )
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            Surface(
                color = SheRouteCardPink,
                shape = RoundedCornerShape(14.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier.padding(14.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        imageVector = Icons.Default.Info,
                        contentDescription = null,
                        tint = SheRoutePrimary,
                        modifier = Modifier.size(22.dp)
                    )
                    Spacer(modifier = Modifier.width(12.dp))
                    Text(
                        text = "SheRoute combines real-time IoT municipal lighting, mobile foot-traffic density, historical incident logs, and CCTV police grid data.",
                        fontSize = 12.5.sp,
                        color = TextDark,
                        lineHeight = 17.sp
                    )
                }
            }

            Spacer(modifier = Modifier.height(20.dp))
            Text(
                text = "Key Contributing Factors",
                fontSize = 16.sp,
                fontWeight = FontWeight.SemiBold,
                color = TextDark
            )
            Spacer(modifier = Modifier.height(12.dp))

            factors.forEach { factor ->
                FactorScoreCard(factor = factor)
                Spacer(modifier = Modifier.height(12.dp))
            }

            Spacer(modifier = Modifier.height(24.dp))
            Button(
                onClick = onDismiss,
                colors = ButtonDefaults.buttonColors(containerColor = SheRoutePrimary),
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(48.dp)
            ) {
                Text("Got It, Thanks!", fontWeight = FontWeight.SemiBold)
            }
            Spacer(modifier = Modifier.height(24.dp))
        }
    }
}

@Composable
private fun FactorScoreCard(factor: SafetyFactorScore) {
    val animatedProgress by animateFloatAsState(targetValue = factor.score / 100f, label = "progress")

    Card(
        colors = CardDefaults.cardColors(containerColor = SheRouteBackground),
        shape = RoundedCornerShape(12.dp),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(modifier = Modifier.padding(14.dp)) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.fillMaxWidth()
            ) {
                Box(
                    modifier = Modifier
                        .size(34.dp)
                        .clip(CircleShape)
                        .background(if (factor.score >= 80) Color(0xFFE8F5E9) else Color(0xFFFFF3E0)),
                    contentAlignment = Alignment.Center
                ) {
                    val icon = when {
                        factor.factorName.contains("Lighting", ignoreCase = true) -> Icons.Default.Lightbulb
                        factor.factorName.contains("Traffic", ignoreCase = true) -> Icons.Default.Groups
                        factor.factorName.contains("CCTV", ignoreCase = true) || factor.factorName.contains("Police", ignoreCase = true) -> Icons.Default.LocalPolice
                        else -> Icons.Default.Security
                    }
                    Icon(
                        imageVector = icon,
                        contentDescription = null,
                        tint = if (factor.score >= 80) Color(0xFF2E7D32) else Color(0xFFE65100),
                        modifier = Modifier.size(18.dp)
                    )
                }
                Spacer(modifier = Modifier.width(12.dp))
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = factor.factorName,
                        fontWeight = FontWeight.SemiBold,
                        fontSize = 14.sp,
                        color = TextDark
                    )
                    Text(
                        text = "Weight: ${(factor.weight * 100).toInt()}% of overall rating",
                        fontSize = 11.sp,
                        color = TextMuted
                    )
                }
                Text(
                    text = "${factor.score}/100",
                    fontWeight = FontWeight.Bold,
                    fontSize = 15.sp,
                    color = if (factor.score >= 80) Color(0xFF2E7D32) else Color(0xFFE65100)
                )
            }

            Spacer(modifier = Modifier.height(10.dp))
            LinearProgressIndicator(
                progress = { animatedProgress },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(6.dp)
                    .clip(RoundedCornerShape(3.dp)),
                color = if (factor.score >= 80) Color(0xFF43A047) else Color(0xFFFB8C00),
                trackColor = Color(0xFFE0E0E0)
            )
            Spacer(modifier = Modifier.height(8.dp))
            Text(
                text = factor.description,
                fontSize = 12.sp,
                color = TextDark.copy(alpha = 0.85f),
                lineHeight = 16.sp
            )
        }
    }
}
