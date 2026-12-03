package com.example.ui.screens

import androidx.compose.animation.*
import androidx.compose.animation.core.*
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.PersonOutline
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.*
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.model.TravelMode
import com.example.ui.components.SheRouteLogo
import com.example.ui.theme.*
import kotlinx.coroutines.delay

@Composable
fun SheRouteFrontScreen(
    userName: String = "Priya",
    onSelectMode: (TravelMode) -> Unit,
    onOpenProfile: () -> Unit,
    modifier: Modifier = Modifier
) {
    // Animation triggers for staggered entrance
    var isVisible by remember { mutableStateOf(false) }
    LaunchedEffect(Unit) {
        delay(50)
        isVisible = true
    }

    // Infinite breathing/floating animations for heart & pin
    val infiniteTransition = rememberInfiniteTransition(label = "front_screen_effects")

    val pinBounceY by infiniteTransition.animateFloat(
        initialValue = 0f,
        targetValue = -10f,
        animationSpec = infiniteRepeatable(
            animation = tween(1200, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "pin_bounce"
    )

    val heartScale by infiniteTransition.animateFloat(
        initialValue = 1f,
        targetValue = 1.25f,
        animationSpec = infiniteRepeatable(
            animation = tween(900, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "heart_pulse"
    )

    val sparkleRotation by infiniteTransition.animateFloat(
        initialValue = 0f,
        targetValue = 360f,
        animationSpec = infiniteRepeatable(
            animation = tween(8000, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "sparkle_rotation"
    )

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(
                brush = Brush.verticalGradient(
                    colors = listOf(
                        Color(0xFFFFFDFE),
                        Color(0xFFFFF5F8),
                        Color(0xFFFDECEF),
                        Color(0xFFFBDDE5)
                    )
                )
            )
    ) {
        // --- Layer 1: Illustrated Artistic Landscape & Botanical Background ---
        FrontScreenIllustrationBackground(
            pinOffsetY = pinBounceY,
            modifier = Modifier.fillMaxSize()
        )

        // --- Layer 2: Main Interactive Content ---
        Column(
            modifier = Modifier
                .fillMaxSize()
                .statusBarsPadding()
                .padding(horizontal = 24.dp, vertical = 12.dp)
        ) {
            // Top Bar: Logo, App Title, Tagline and Profile Button
            AnimatedVisibility(
                visible = isVisible,
                enter = fadeIn(tween(600)) + slideInVertically(
                    initialOffsetY = { -40 },
                    animationSpec = tween(600, easing = FastOutSlowInEasing)
                )
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(top = 4.dp, bottom = 16.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        SheRouteLogo(logoSize = 46.dp)
                        Spacer(modifier = Modifier.width(12.dp))
                        Column {
                            Text(
                                text = "SheRoute",
                                fontSize = 24.sp,
                                fontWeight = FontWeight.Bold,
                                color = SheRoutePrimary
                            )
                            Text(
                                text = "Your Safety. Our Priority.",
                                fontSize = 12.sp,
                                color = TextMuted,
                                fontWeight = FontWeight.Medium
                            )
                        }
                    }

                    Surface(
                        shape = CircleShape,
                        color = Color.White,
                        shadowElevation = 3.dp,
                        modifier = Modifier
                            .size(46.dp)
                            .clip(CircleShape)
                            .clickable { onOpenProfile() }
                            .testTag("front_screen_profile_btn")
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Icon(
                                imageVector = Icons.Default.PersonOutline,
                                contentDescription = "Profile",
                                tint = Color(0xFF2C2C34),
                                modifier = Modifier.size(24.dp)
                            )
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(14.dp))

            // Greeting Section: "Hey Priya, How would you like to travel today?"
            AnimatedVisibility(
                visible = isVisible,
                enter = fadeIn(tween(700, delayMillis = 150)) + slideInVertically(
                    initialOffsetY = { 30 },
                    animationSpec = tween(700, easing = FastOutSlowInEasing)
                )
            ) {
                Column(modifier = Modifier.fillMaxWidth()) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = buildAnnotatedString {
                                append("Hey ")
                                withStyle(
                                    SpanStyle(
                                        color = Color(0xFFD81B60),
                                        fontWeight = FontWeight.ExtraBold
                                    )
                                ) {
                                    append(userName)
                                }
                                append(",")
                            },
                            fontSize = 32.sp,
                            fontWeight = FontWeight.Bold,
                            color = Color(0xFF1E1E24),
                            letterSpacing = (-0.5).sp
                        )

                        Spacer(modifier = Modifier.width(8.dp))

                        // Radiance / Sparkle accents above the name
                        Canvas(modifier = Modifier.size(26.dp)) {
                            val stroke = Stroke(width = 2.dp.toPx(), cap = StrokeCap.Round)
                            val pinkTint = Color(0xFFFF4081).copy(alpha = 0.85f)
                            drawLine(pinkTint, Offset(size.width * 0.2f, size.height * 0.7f), Offset(size.width * 0.1f, size.height * 0.4f), strokeWidth = stroke.width, cap = stroke.cap)
                            drawLine(pinkTint, Offset(size.width * 0.5f, size.height * 0.6f), Offset(size.width * 0.5f, size.height * 0.2f), strokeWidth = stroke.width, cap = stroke.cap)
                            drawLine(pinkTint, Offset(size.width * 0.8f, size.height * 0.7f), Offset(size.width * 0.9f, size.height * 0.4f), strokeWidth = stroke.width, cap = stroke.cap)
                        }
                    }

                    Spacer(modifier = Modifier.height(6.dp))

                    Row(
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "How would you like to\ntravel today?",
                            fontSize = 20.sp,
                            fontWeight = FontWeight.Normal,
                            color = Color(0xFF2C2C34),
                            lineHeight = 26.sp
                        )

                        Spacer(modifier = Modifier.width(10.dp))

                        // Cute swirl & bouncing heart
                        Box(
                            modifier = Modifier
                                .size(36.dp)
                                .offset(y = 8.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.Default.Favorite,
                                contentDescription = null,
                                tint = Color(0xFFFF4081).copy(alpha = 0.85f),
                                modifier = Modifier
                                    .size(20.dp)
                                    .scale(heartScale)
                            )
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(28.dp))

            // 2x2 Transport Mode Selection Grid
            Column(
                modifier = Modifier.fillMaxWidth(),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                // Row 1: Cab & Auto
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(16.dp)
                ) {
                    TransportCard(
                        mode = TravelMode.CAB,
                        label = "Cab",
                        iconType = TransportIconType.CAB,
                        delayMs = 200,
                        isVisible = isVisible,
                        sparkleAngle = sparkleRotation,
                        onClick = { onSelectMode(TravelMode.CAB) },
                        modifier = Modifier.weight(1f)
                    )

                    TransportCard(
                        mode = TravelMode.AUTO,
                        label = "Auto",
                        iconType = TransportIconType.AUTO,
                        delayMs = 300,
                        isVisible = isVisible,
                        sparkleAngle = sparkleRotation + 90f,
                        onClick = { onSelectMode(TravelMode.AUTO) },
                        modifier = Modifier.weight(1f)
                    )
                }

                // Row 2: Public Bus & Bike
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(16.dp)
                ) {
                    TransportCard(
                        mode = TravelMode.PUBLIC_BUS,
                        label = "Public Bus",
                        iconType = TransportIconType.PUBLIC_BUS,
                        delayMs = 400,
                        isVisible = isVisible,
                        sparkleAngle = sparkleRotation + 180f,
                        onClick = { onSelectMode(TravelMode.PUBLIC_BUS) },
                        modifier = Modifier.weight(1f)
                    )

                    TransportCard(
                        mode = TravelMode.BIKE,
                        label = "Bike",
                        iconType = TransportIconType.BIKE,
                        delayMs = 500,
                        isVisible = isVisible,
                        sparkleAngle = sparkleRotation + 270f,
                        onClick = { onSelectMode(TravelMode.BIKE) },
                        modifier = Modifier.weight(1f)
                    )
                }
            }

            Spacer(modifier = Modifier.weight(1f))
        }
    }
}

enum class TransportIconType {
    CAB, AUTO, PUBLIC_BUS, BIKE
}

@Composable
private fun TransportCard(
    mode: TravelMode,
    label: String,
    iconType: TransportIconType,
    delayMs: Int,
    isVisible: Boolean,
    sparkleAngle: Float,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val interactionSource = remember { MutableInteractionSource() }
    val isPressed by interactionSource.collectIsPressedAsState()

    // Smooth spring press scale animation
    val scale by animateFloatAsState(
        targetValue = if (isPressed) 0.93f else 1.0f,
        animationSpec = spring(
            dampingRatio = Spring.DampingRatioMediumBouncy,
            stiffness = Spring.StiffnessMedium
        ),
        label = "card_press_scale"
    )

    AnimatedVisibility(
        visible = isVisible,
        enter = fadeIn(tween(600, delayMillis = delayMs)) + slideInVertically(
            initialOffsetY = { 60 },
            animationSpec = spring(dampingRatio = 0.75f, stiffness = 300f)
        ),
        modifier = modifier
    ) {
        Surface(
            shape = RoundedCornerShape(26.dp),
            color = Color(0xFFFFF0F5),
            border = androidx.compose.foundation.BorderStroke(1.dp, Color(0xFFFFD9E4)),
            shadowElevation = 3.dp,
            modifier = Modifier
                .fillMaxWidth()
                .height(156.dp)
                .scale(scale)
                .clip(RoundedCornerShape(26.dp))
                .clickable(
                    interactionSource = interactionSource,
                    indication = null
                ) { onClick() }
                .testTag("mode_card_${mode.id}")
        ) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(
                        brush = Brush.verticalGradient(
                            colors = listOf(
                                Color(0xFFFFFBFC),
                                Color(0xFFFFF0F5),
                                Color(0xFFFFE5EE)
                            )
                        )
                    )
                    .padding(12.dp),
                contentAlignment = Alignment.Center
            ) {
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.Center
                ) {
                    // Circular Pink Illustrated Badge
                    Box(
                        modifier = Modifier
                            .size(76.dp)
                            .clip(CircleShape)
                            .background(
                                brush = Brush.radialGradient(
                                    colors = listOf(
                                        Color(0xFFFFCCD9),
                                        Color(0xFFFFB6C9),
                                        Color(0xFFFFA2BC)
                                    )
                                )
                            ),
                        contentAlignment = Alignment.Center
                    ) {
                        // Custom vector transport illustrations with cute sparkles
                        Canvas(modifier = Modifier.size(54.dp)) {
                            drawTransportVector(iconType)
                            drawSparkles(sparkleAngle)
                        }
                    }

                    Spacer(modifier = Modifier.height(10.dp))

                    Text(
                        text = label,
                        fontSize = 16.sp,
                        fontWeight = FontWeight.Bold,
                        color = Color(0xFF4A0E2E),
                        letterSpacing = (-0.2).sp
                    )
                }
            }
        }
    }
}

/**
 * Renders cute stylized vector line art for Cab, Auto-rickshaw, Bus, and Bike.
 */
private fun DrawScope.drawTransportVector(type: TransportIconType) {
    val magentaLine = Color(0xFFC2185B)
    val strokeWidth = 2.4.dp.toPx()
    val fillPink = Color(0xFFFFF0F5)

    when (type) {
        TransportIconType.CAB -> {
            // Car Front View
            val w = size.width
            val h = size.height

            // Windshield / Cabin Path
            val roofPath = Path().apply {
                moveTo(w * 0.28f, h * 0.46f)
                lineTo(w * 0.35f, h * 0.22f)
                lineTo(w * 0.65f, h * 0.22f)
                lineTo(w * 0.72f, h * 0.46f)
                close()
            }
            drawPath(roofPath, color = fillPink)
            drawPath(roofPath, color = magentaLine, style = Stroke(width = strokeWidth, join = StrokeJoin.Round))

            // Body
            val bodyPath = Path().apply {
                moveTo(w * 0.16f, h * 0.46f)
                lineTo(w * 0.84f, h * 0.46f)
                quadraticTo(w * 0.88f, h * 0.64f, w * 0.82f, h * 0.72f)
                lineTo(w * 0.18f, h * 0.72f)
                quadraticTo(w * 0.12f, h * 0.64f, w * 0.16f, h * 0.46f)
                close()
            }
            drawPath(bodyPath, color = fillPink)
            drawPath(bodyPath, color = magentaLine, style = Stroke(width = strokeWidth, join = StrokeJoin.Round))

            // Headlights
            drawCircle(magentaLine, radius = 2.5.dp.toPx(), center = Offset(w * 0.25f, h * 0.58f))
            drawCircle(magentaLine, radius = 2.5.dp.toPx(), center = Offset(w * 0.75f, h * 0.58f))

            // Grill / License Plate
            drawLine(
                color = magentaLine,
                start = Offset(w * 0.40f, h * 0.62f),
                end = Offset(w * 0.60f, h * 0.62f),
                strokeWidth = strokeWidth,
                cap = StrokeCap.Round
            )

            // Wheels
            drawRoundRect(
                color = magentaLine,
                topLeft = Offset(w * 0.20f, h * 0.72f),
                size = Size(w * 0.12f, h * 0.09f),
                cornerRadius = androidx.compose.ui.geometry.CornerRadius(4f, 4f)
            )
            drawRoundRect(
                color = magentaLine,
                topLeft = Offset(w * 0.68f, h * 0.72f),
                size = Size(w * 0.12f, h * 0.09f),
                cornerRadius = androidx.compose.ui.geometry.CornerRadius(4f, 4f)
            )
        }

        TransportIconType.AUTO -> {
            // Auto Rickshaw / Tuk Tuk Side View
            val w = size.width
            val h = size.height

            // Cabin canopy
            val autoPath = Path().apply {
                moveTo(w * 0.20f, h * 0.64f)
                lineTo(w * 0.20f, h * 0.36f)
                quadraticTo(w * 0.25f, h * 0.20f, w * 0.48f, h * 0.20f)
                lineTo(w * 0.72f, h * 0.24f)
                quadraticTo(w * 0.82f, h * 0.30f, w * 0.80f, h * 0.62f)
                lineTo(w * 0.74f, h * 0.64f)
                lineTo(w * 0.68f, h * 0.64f)
                lineTo(w * 0.20f, h * 0.64f)
                close()
            }
            drawPath(autoPath, color = fillPink)
            drawPath(autoPath, color = magentaLine, style = Stroke(width = strokeWidth, join = StrokeJoin.Round))

            // Front Windshield Cutout
            val windowPath = Path().apply {
                moveTo(w * 0.28f, h * 0.34f)
                lineTo(w * 0.48f, h * 0.34f)
                lineTo(w * 0.48f, h * 0.52f)
                lineTo(w * 0.28f, h * 0.52f)
                close()
            }
            drawPath(windowPath, color = Color.White.copy(alpha = 0.5f))
            drawPath(windowPath, color = magentaLine, style = Stroke(width = strokeWidth * 0.8f))

            // Wheels
            drawCircle(magentaLine, radius = 5.5.dp.toPx(), center = Offset(w * 0.32f, h * 0.72f), style = Stroke(width = strokeWidth))
            drawCircle(magentaLine, radius = 2.dp.toPx(), center = Offset(w * 0.32f, h * 0.72f))

            drawCircle(magentaLine, radius = 5.5.dp.toPx(), center = Offset(w * 0.70f, h * 0.72f), style = Stroke(width = strokeWidth))
            drawCircle(magentaLine, radius = 2.dp.toPx(), center = Offset(w * 0.70f, h * 0.72f))
        }

        TransportIconType.PUBLIC_BUS -> {
            // Bus Front View
            val w = size.width
            val h = size.height

            val busPath = Path().apply {
                moveTo(w * 0.22f, h * 0.20f)
                lineTo(w * 0.78f, h * 0.20f)
                quadraticTo(w * 0.82f, h * 0.20f, w * 0.82f, h * 0.25f)
                lineTo(w * 0.82f, h * 0.70f)
                quadraticTo(w * 0.82f, h * 0.75f, w * 0.78f, h * 0.75f)
                lineTo(w * 0.22f, h * 0.75f)
                quadraticTo(w * 0.18f, h * 0.75f, w * 0.18f, h * 0.70f)
                lineTo(w * 0.18f, h * 0.25f)
                quadraticTo(w * 0.18f, h * 0.20f, w * 0.22f, h * 0.20f)
                close()
            }
            drawPath(busPath, color = fillPink)
            drawPath(busPath, color = magentaLine, style = Stroke(width = strokeWidth))

            // Large Windshield
            val windshield = Path().apply {
                moveTo(w * 0.24f, h * 0.28f)
                lineTo(w * 0.76f, h * 0.28f)
                lineTo(w * 0.76f, h * 0.48f)
                lineTo(w * 0.24f, h * 0.48f)
                close()
            }
            drawPath(windshield, color = Color.White.copy(alpha = 0.6f))
            drawPath(windshield, color = magentaLine, style = Stroke(width = strokeWidth * 0.85f))

            // Headlights & Bumper
            drawCircle(magentaLine, radius = 2.5.dp.toPx(), center = Offset(w * 0.28f, h * 0.62f))
            drawCircle(magentaLine, radius = 2.5.dp.toPx(), center = Offset(w * 0.72f, h * 0.62f))

            drawLine(
                color = magentaLine,
                start = Offset(w * 0.42f, h * 0.62f),
                end = Offset(w * 0.58f, h * 0.62f),
                strokeWidth = strokeWidth,
                cap = StrokeCap.Round
            )

            // Bus Wheels
            drawRoundRect(
                color = magentaLine,
                topLeft = Offset(w * 0.23f, h * 0.75f),
                size = Size(w * 0.10f, h * 0.08f),
                cornerRadius = androidx.compose.ui.geometry.CornerRadius(4f, 4f)
            )
            drawRoundRect(
                color = magentaLine,
                topLeft = Offset(w * 0.67f, h * 0.75f),
                size = Size(w * 0.10f, h * 0.08f),
                cornerRadius = androidx.compose.ui.geometry.CornerRadius(4f, 4f)
            )
        }

        TransportIconType.BIKE -> {
            // Cute Scooter / Bike Side View
            val w = size.width
            val h = size.height

            // Scooter Frame & Handlebar
            val body = Path().apply {
                moveTo(w * 0.25f, h * 0.64f)
                quadraticTo(w * 0.35f, h * 0.48f, w * 0.52f, h * 0.52f)
                lineTo(w * 0.64f, h * 0.32f)
                lineTo(w * 0.72f, h * 0.32f)
            }
            drawPath(body, color = magentaLine, style = Stroke(width = strokeWidth, cap = StrokeCap.Round, join = StrokeJoin.Round))

            // Seat & Deck
            val seat = Path().apply {
                moveTo(w * 0.32f, h * 0.44f)
                lineTo(w * 0.46f, h * 0.44f)
            }
            drawPath(seat, color = magentaLine, style = Stroke(width = strokeWidth * 1.5f, cap = StrokeCap.Round))

            // Front shield
            val frontShield = Path().apply {
                moveTo(w * 0.64f, h * 0.32f)
                lineTo(w * 0.68f, h * 0.56f)
                lineTo(w * 0.54f, h * 0.64f)
            }
            drawPath(frontShield, color = magentaLine, style = Stroke(width = strokeWidth, cap = StrokeCap.Round))

            // Wheels
            drawCircle(magentaLine, radius = 6.dp.toPx(), center = Offset(w * 0.28f, h * 0.68f), style = Stroke(width = strokeWidth))
            drawCircle(magentaLine, radius = 2.dp.toPx(), center = Offset(w * 0.28f, h * 0.68f))

            drawCircle(magentaLine, radius = 6.dp.toPx(), center = Offset(w * 0.72f, h * 0.68f), style = Stroke(width = strokeWidth))
            drawCircle(magentaLine, radius = 2.dp.toPx(), center = Offset(w * 0.72f, h * 0.68f))
        }
    }
}

/**
 * Draws little star sparkles in the badge background
 */
private fun DrawScope.drawSparkles(angleDeg: Float) {
    val sparkleColor = Color.White.copy(alpha = 0.85f)
    val p1 = Offset(size.width * 0.82f, size.height * 0.22f)
    val p2 = Offset(size.width * 0.16f, size.height * 0.75f)

    drawSparkleStar(p1, 4.dp.toPx(), sparkleColor)
    drawSparkleStar(p2, 3.dp.toPx(), sparkleColor)
}

private fun DrawScope.drawSparkleStar(center: Offset, radius: Float, color: Color) {
    val path = Path().apply {
        moveTo(center.x, center.y - radius)
        quadraticTo(center.x, center.y, center.x + radius, center.y)
        quadraticTo(center.x, center.y, center.x, center.y + radius)
        quadraticTo(center.x, center.y, center.x - radius, center.y)
        quadraticTo(center.x, center.y, center.x - radius, center.y)
        close()
    }
    drawPath(path, color = color)
}

/**
 * Layer 1: Illustrated Artistic Landscape Canvas with Botanical Foliage, Winding Road, and Pin.
 */
@Composable
private fun FrontScreenIllustrationBackground(
    pinOffsetY: Float,
    modifier: Modifier = Modifier
) {
    Canvas(modifier = modifier) {
        val w = size.width
        val h = size.height

        // 1. Top Right Botanical Branch
        drawFoliageBranch(
            start = Offset(w * 1.05f, h * 0.12f),
            control = Offset(w * 0.80f, h * 0.20f),
            end = Offset(w * 0.72f, h * 0.28f),
            color = Color(0xFFF48FB1).copy(alpha = 0.35f)
        )

        // 2. City Skyline Silhouette & Hills at Horizon
        val skylineY = h * 0.82f
        val hillPath = Path().apply {
            moveTo(0f, skylineY + 30f)
            quadraticTo(w * 0.3f, skylineY - 30f, w * 0.5f, skylineY - 10f)
            quadraticTo(w * 0.75f, skylineY + 20f, w, skylineY - 20f)
            lineTo(w, h)
            lineTo(0f, h)
            close()
        }
        drawPath(
            hillPath,
            brush = Brush.verticalGradient(
                colors = listOf(
                    Color(0xFFFFC1D6).copy(alpha = 0.5f),
                    Color(0xFFFF94B4).copy(alpha = 0.35f)
                ),
                startY = skylineY - 40f,
                endY = h
            )
        )

        // Delicate building skyline shapes
        drawRect(
            color = Color(0xFFF8BBD0).copy(alpha = 0.45f),
            topLeft = Offset(w * 0.12f, skylineY - 45f),
            size = Size(w * 0.10f, 60f)
        )
        drawRect(
            color = Color(0xFFF8BBD0).copy(alpha = 0.4f),
            topLeft = Offset(w * 0.78f, skylineY - 40f),
            size = Size(w * 0.12f, 50f)
        )

        // Streetlamps on the horizon
        val lampColor = Color(0xFFE91E63).copy(alpha = 0.35f)
        drawLine(lampColor, Offset(w * 0.16f, skylineY - 35f), Offset(w * 0.16f, skylineY + 10f), strokeWidth = 1.5f)
        drawCircle(Color(0xFFFFD54F).copy(alpha = 0.6f), radius = 3.dp.toPx(), center = Offset(w * 0.16f, skylineY - 35f))

        drawLine(lampColor, Offset(w * 0.88f, skylineY - 30f), Offset(w * 0.88f, skylineY + 15f), strokeWidth = 1.5f)
        drawCircle(Color(0xFFFFD54F).copy(alpha = 0.6f), radius = 3.dp.toPx(), center = Offset(w * 0.88f, skylineY - 30f))

        // 3. Winding Pink Road
        val roadHorizonY = skylineY + 10f
        val roadPath = Path().apply {
            moveTo(w * 0.32f, h)
            quadraticTo(w * 0.45f, h * 0.94f, w * 0.46f, h * 0.90f)
            quadraticTo(w * 0.48f, h * 0.86f, w * 0.50f, roadHorizonY)
            lineTo(w * 0.52f, roadHorizonY)
            quadraticTo(w * 0.54f, h * 0.86f, w * 0.58f, h * 0.90f)
            quadraticTo(w * 0.62f, h * 0.94f, w * 0.68f, h)
            close()
        }

        drawPath(
            roadPath,
            brush = Brush.verticalGradient(
                colors = listOf(
                    Color(0xFFFF8DA8),
                    Color(0xFFFF6584)
                ),
                startY = roadHorizonY,
                endY = h
            )
        )

        // Dashed White Center Line along the Winding Road
        val centerLine = Path().apply {
            moveTo(w * 0.50f, h)
            quadraticTo(w * 0.52f, h * 0.94f, w * 0.51f, roadHorizonY)
        }
        drawPath(
            centerLine,
            color = Color.White.copy(alpha = 0.85f),
            style = Stroke(
                width = 2.5.dp.toPx(),
                pathEffect = PathEffect.dashPathEffect(floatArrayOf(16f, 14f), 0f),
                cap = StrokeCap.Round
            )
        )

        // 4. Destination Pin at Road Horizon
        val pinCenter = Offset(w * 0.51f, roadHorizonY + pinOffsetY - 18.dp.toPx())

        // Shadow beneath bouncing pin
        drawOval(
            color = Color(0xFFC2185B).copy(alpha = 0.25f),
            topLeft = Offset(w * 0.49f, roadHorizonY - 2.dp.toPx()),
            size = Size(16.dp.toPx(), 6.dp.toPx())
        )

        // Pin Body
        val pinPath = Path().apply {
            moveTo(pinCenter.x, pinCenter.y + 14.dp.toPx())
            lineTo(pinCenter.x - 9.dp.toPx(), pinCenter.y - 4.dp.toPx())
            arcTo(
                rect = androidx.compose.ui.geometry.Rect(
                    center = Offset(pinCenter.x, pinCenter.y - 4.dp.toPx()),
                    radius = 9.dp.toPx()
                ),
                startAngleDegrees = 180f,
                sweepAngleDegrees = 180f,
                forceMoveTo = false
            )
            lineTo(pinCenter.x, pinCenter.y + 14.dp.toPx())
            close()
        }
        drawPath(pinPath, color = Color(0xFFE91E63))
        drawCircle(Color.White, radius = 3.5.dp.toPx(), center = Offset(pinCenter.x, pinCenter.y - 4.dp.toPx()))

        // 5. Botanical Foliage framing Bottom Left and Bottom Right
        drawFoliageBranch(
            start = Offset(-w * 0.05f, h * 0.98f),
            control = Offset(w * 0.12f, h * 0.88f),
            end = Offset(w * 0.08f, h * 0.78f),
            color = Color(0xFFF06292).copy(alpha = 0.45f)
        )
        drawFoliageBranch(
            start = Offset(w * 1.05f, h * 0.98f),
            control = Offset(w * 0.88f, h * 0.86f),
            end = Offset(w * 0.92f, h * 0.76f),
            color = Color(0xFFF06292).copy(alpha = 0.45f)
        )
    }
}

/**
 * Draws organic botanical leaf sprigs along a curved stem.
 */
private fun DrawScope.drawFoliageBranch(start: Offset, control: Offset, end: Offset, color: Color) {
    val stem = Path().apply {
        moveTo(start.x, start.y)
        quadraticTo(control.x, control.y, end.x, end.y)
    }
    drawPath(stem, color = color, style = Stroke(width = 2.dp.toPx(), cap = StrokeCap.Round))

    // Draw pairs of delicate leaves
    for (i in 1..4) {
        val t = i / 5.0f
        val x = (1 - t) * (1 - t) * start.x + 2 * (1 - t) * t * control.x + t * t * end.x
        val y = (1 - t) * (1 - t) * start.y + 2 * (1 - t) * t * control.y + t * t * end.y

        // Left and Right oval leaves
        drawOval(
            color = color,
            topLeft = Offset(x - 14.dp.toPx(), y - 8.dp.toPx()),
            size = Size(14.dp.toPx(), 8.dp.toPx())
        )
        drawOval(
            color = color,
            topLeft = Offset(x + 2.dp.toPx(), y - 6.dp.toPx()),
            size = Size(14.dp.toPx(), 8.dp.toPx())
        )
    }
}