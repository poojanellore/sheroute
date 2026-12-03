package com.example.ui.components

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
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
import com.example.model.JourneyStatus
import com.example.model.LiveJourneyState
import com.example.ui.theme.*

@Composable
fun LiveJourneySimulationSheet(
    journeyState: LiveJourneyState,
    onSimulateDeviation: () -> Unit,
    onCancelDeviation: () -> Unit,
    onTriggerSos: () -> Unit,
    onTriggerFakeCall: () -> Unit,
    onEndJourney: () -> Unit,
    modifier: Modifier = Modifier
) {
    Surface(
        color = Color.White,
        shadowElevation = 12.dp,
        shape = RoundedCornerShape(topStart = 24.dp, topEnd = 24.dp),
        modifier = modifier.fillMaxWidth()
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(20.dp)
        ) {
            // Drag handle
            Box(
                modifier = Modifier
                    .width(40.dp)
                    .height(4.dp)
                    .clip(RoundedCornerShape(2.dp))
                    .background(Color(0xFFE0E0E0))
                    .align(Alignment.CenterHorizontally)
            )

            Spacer(modifier = Modifier.height(14.dp))

            // Deviation Alert Banner if active
            AnimatedVisibility(
                visible = journeyState.status == JourneyStatus.DEVIATION_DETECTED,
                enter = fadeIn(),
                exit = fadeOut()
            ) {
                Surface(
                    color = Color(0xFFFFEBEE),
                    border = androidx.compose.foundation.BorderStroke(1.5.dp, Color(0xFFE53935)),
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(bottom = 12.dp)
                ) {
                    Column(modifier = Modifier.padding(12.dp)) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(
                                imageVector = Icons.Default.Warning,
                                contentDescription = null,
                                tint = Color(0xFFE53935),
                                modifier = Modifier.size(24.dp)
                            )
                            Spacer(modifier = Modifier.width(10.dp))
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = "Path Deviation Detected (+${journeyState.deviationDistanceMeters}m)",
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 14.sp,
                                    color = Color(0xFFC62828)
                                )
                                Text(
                                    text = "Auto-alerting Emergency Circle in ${journeyState.countdownSecondsRemaining}s",
                                    fontSize = 12.sp,
                                    color = Color(0xFFC62828)
                                )
                            }
                        }
                        Spacer(modifier = Modifier.height(8.dp))
                        Row(
                            horizontalArrangement = Arrangement.End,
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            OutlinedButton(
                                onClick = onCancelDeviation,
                                colors = ButtonDefaults.outlinedButtonColors(contentColor = Color(0xFFC62828)),
                                shape = RoundedCornerShape(8.dp),
                                modifier = Modifier.height(36.dp)
                            ) {
                                Text("I am Safe (Cancel)", fontSize = 12.sp, fontWeight = FontWeight.Bold)
                            }
                        }
                    }
                }
            }

            // Top Status Row
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Box(
                        modifier = Modifier
                            .size(10.dp)
                            .clip(CircleShape)
                            .background(if (journeyState.status == JourneyStatus.DEVIATION_DETECTED) Color(0xFFE53935) else Color(0xFF43A047))
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = if (journeyState.status == JourneyStatus.COMPLETED) "Trip Completed" else "Live Journey Protection Active",
                        fontSize = 14.sp,
                        fontWeight = FontWeight.Bold,
                        color = TextDark
                    )
                }
                Text(
                    text = "${journeyState.etaMinutesRemaining} min left",
                    fontSize = 14.sp,
                    fontWeight = FontWeight.Bold,
                    color = SheRoutePrimary
                )
            }

            Spacer(modifier = Modifier.height(10.dp))

            // Current Street & Progress
            Text(
                text = "Currently on: ${journeyState.currentStreet.ifBlank { "Safe Corridor" }}",
                fontSize = 13.sp,
                color = TextMuted
            )
            Spacer(modifier = Modifier.height(8.dp))
            LinearProgressIndicator(
                progress = { journeyState.progressPercent },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(6.dp)
                    .clip(RoundedCornerShape(3.dp)),
                color = SheRoutePrimary,
                trackColor = SheRouteCardPink
            )

            Spacer(modifier = Modifier.height(16.dp))

            // Quick Safety Tools Row
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                // Test Deviation
                OutlinedButton(
                    onClick = onSimulateDeviation,
                    shape = RoundedCornerShape(10.dp),
                    colors = ButtonDefaults.outlinedButtonColors(contentColor = TextDark),
                    modifier = Modifier
                        .weight(1f)
                        .height(44.dp)
                ) {
                    Icon(
                        imageVector = Icons.Default.AltRoute,
                        contentDescription = null,
                        modifier = Modifier.size(16.dp),
                        tint = SheRouteSecondary
                    )
                    Spacer(modifier = Modifier.width(4.dp))
                    Text("Test Deviation", fontSize = 11.5.sp, fontWeight = FontWeight.SemiBold)
                }

                // Fake Call Button
                OutlinedButton(
                    onClick = onTriggerFakeCall,
                    shape = RoundedCornerShape(10.dp),
                    colors = ButtonDefaults.outlinedButtonColors(contentColor = TextDark),
                    modifier = Modifier
                        .weight(1f)
                        .height(44.dp)
                ) {
                    Icon(
                        imageVector = Icons.Default.PhoneCallback,
                        contentDescription = null,
                        modifier = Modifier.size(16.dp),
                        tint = Color(0xFF00897B)
                    )
                    Spacer(modifier = Modifier.width(4.dp))
                    Text("Fake Call", fontSize = 11.5.sp, fontWeight = FontWeight.SemiBold)
                }

                // SOS Trigger
                Button(
                    onClick = onTriggerSos,
                    shape = RoundedCornerShape(10.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFE53935)),
                    modifier = Modifier
                        .weight(0.9f)
                        .height(44.dp)
                ) {
                    Icon(
                        imageVector = Icons.Default.Sos,
                        contentDescription = null,
                        tint = Color.White,
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(modifier = Modifier.width(4.dp))
                    Text("SOS", fontSize = 12.sp, fontWeight = FontWeight.Bold)
                }
            }

            Spacer(modifier = Modifier.height(12.dp))

            TextButton(
                onClick = onEndJourney,
                modifier = Modifier.align(Alignment.CenterHorizontally)
            ) {
                Text("End Journey Tracking", color = TextMuted, fontSize = 12.sp)
            }
        }
    }
}
