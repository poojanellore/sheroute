package com.example.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.model.RiskLevel
import com.example.ui.theme.*

@Composable
fun RiskLevelBadge(
    riskLevel: RiskLevel,
    modifier: Modifier = Modifier
) {
    val (bgColor, textColor) = when (riskLevel) {
        RiskLevel.HIGH -> Pair(RiskHighBg, RiskHigh)
        RiskLevel.MODERATE -> Pair(RiskModerateBg, RiskModerate)
        RiskLevel.LOW -> Pair(RiskLowBg, RiskLow)
    }

    Text(
        text = riskLevel.label,
        color = textColor,
        fontSize = 12.sp,
        fontWeight = FontWeight.SemiBold,
        modifier = modifier
            .clip(RoundedCornerShape(12.dp))
            .background(bgColor)
            .padding(horizontal = 10.dp, vertical = 4.dp)
    )
}

@Composable
fun ScoreStatusBadge(
    status: String,
    modifier: Modifier = Modifier
) {
    Text(
        text = status,
        color = Color(0xFF5C6BC0),
        fontSize = 12.sp,
        fontWeight = FontWeight.SemiBold,
        modifier = modifier
            .clip(RoundedCornerShape(8.dp))
            .background(Color(0xFFE8EAF6))
            .padding(horizontal = 8.dp, vertical = 2.dp)
    )
}
