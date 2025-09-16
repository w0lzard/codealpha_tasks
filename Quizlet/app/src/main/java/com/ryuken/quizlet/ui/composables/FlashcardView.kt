package com.ryuken.quizlet.ui.composables

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.foundation.background
import androidx.compose.foundation.Canvas
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.layout.positionInParent
import kotlin.math.cos
import kotlin.math.sin
import kotlin.random.Random
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.getValue
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.ryuken.quizlet.data.model.Flashcard

// Confetti particle data class
data class ConfettiParticle(
    var x: Float,
    var y: Float,
    var velocityX: Float,
    var velocityY: Float,
    var color: Color,
    var size: Float,
    var rotation: Float,
    var rotationSpeed: Float
)

@Composable
fun FlashcardView(
    flashcard: Flashcard,
    isAnswerVisible: Boolean,
    userAnswer: String,
    isAnswerCorrect: Boolean?,
    onUserAnswerChange: (String) -> Unit,
    onCheckAnswer: () -> Unit,
    onShowAnswerClick: () -> Unit
) {
    val density = LocalDensity.current
    
    // Confetti animation state
    var showConfetti by remember { mutableStateOf(false) }
    var confettiParticles by remember { mutableStateOf(listOf<ConfettiParticle>()) }
    var checkButtonPosition by remember { mutableStateOf(androidx.compose.ui.geometry.Offset.Zero) }
    
    // Card flip animation state
    val flipRotation by animateFloatAsState(
        targetValue = if (isAnswerVisible) 180f else 0f,
        animationSpec = tween(durationMillis = 600),
        label = "card_flip"
    )
    
    // Trigger confetti when answer is correct
    LaunchedEffect(isAnswerCorrect) {
        if (isAnswerCorrect == true) {
            showConfetti = true
            // Create confetti particles from Check button position
            confettiParticles = (1..50).map {
                ConfettiParticle(
                    x = checkButtonPosition.x + Random.nextFloat() * 100f - 50f,
                    y = checkButtonPosition.y + Random.nextFloat() * 50f - 25f,
                    velocityX = Random.nextFloat() * 400f - 200f,
                    velocityY = Random.nextFloat() * 400f + 200f,
                    color = listOf(
                        Color(0xFF4CAF50), Color(0xFF2196F3), Color(0xFFFF9800),
                        Color(0xFFE91E63), Color(0xFF9C27B0), Color(0xFFFFEB3B)
                    ).random(),
                    size = Random.nextFloat() * 8f + 4f,
                    rotation = 0f,
                    rotationSpeed = Random.nextFloat() * 10f - 5f
                )
            }
            
            // Hide confetti after animation
            kotlinx.coroutines.delay(3000)
            showConfetti = false
        }
    }

    Box(modifier = Modifier.fillMaxSize()) {
        Card(
            modifier = Modifier
                .fillMaxSize()
                .graphicsLayer {
                    rotationY = flipRotation
                    cameraDistance = 12f * density.density
                },
            elevation = CardDefaults.cardElevation(defaultElevation = 0.dp),
            colors = CardDefaults.cardColors(
                containerColor = Color.Transparent
            ),
            shape = RoundedCornerShape(24.dp)
        ) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(
                        brush = androidx.compose.ui.graphics.Brush.verticalGradient(
                            colors = listOf(
                                MaterialTheme.colorScheme.surface,
                                MaterialTheme.colorScheme.surface.copy(alpha = 0.95f)
                            )
                        ),
                        shape = RoundedCornerShape(24.dp)
                    )
        ) {
            // Show front or back of card based on flip rotation
            if (flipRotation <= 90f) {
                // Front of card (Question side)
                Column(
                    modifier = Modifier
                        .padding(24.dp)
                        .fillMaxSize(),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.SpaceBetween
                ) {
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Surface(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(bottom = 16.dp),
                            color = MaterialTheme.colorScheme.primaryContainer,
                            shape = RoundedCornerShape(16.dp)
                        ) {
                            Text(
                                text = "Question",
                                style = MaterialTheme.typography.labelLarge,
                                color = MaterialTheme.colorScheme.onPrimaryContainer,
                                fontWeight = FontWeight.Bold,
                                modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp)
                            )
                        }
                        
                        Text(
                            text = flashcard.question,
                            style = MaterialTheme.typography.headlineSmall,
                            color = MaterialTheme.colorScheme.onSurface,
                            textAlign = TextAlign.Center,
                            fontWeight = FontWeight.Medium,
                            lineHeight = 28.sp,
                            modifier = Modifier.padding(vertical = 16.dp)
                        )
                    }
                    
                    // Answer Input Section
                    Column(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(16.dp)
                    ) {
                        Surface(
                            modifier = Modifier.fillMaxWidth(),
                            color = MaterialTheme.colorScheme.surfaceContainerHighest,
                            shape = RoundedCornerShape(20.dp)
                        ) {
                            Column(
                                modifier = Modifier.padding(16.dp),
                                verticalArrangement = Arrangement.spacedBy(12.dp)
                            ) {
                                Text(
                                    text = "Your Answer:",
                                    style = MaterialTheme.typography.labelLarge,
                                    fontWeight = FontWeight.SemiBold,
                                    color = MaterialTheme.colorScheme.primary
                                )
                                
                                OutlinedTextField(
                                    value = userAnswer,
                                    onValueChange = onUserAnswerChange,
                                    placeholder = { Text("Type your answer here...") },
                                    modifier = Modifier.fillMaxWidth(),
                                    shape = RoundedCornerShape(16.dp),
                                    colors = OutlinedTextFieldDefaults.colors(
                                        focusedBorderColor = MaterialTheme.colorScheme.primary,
                                        unfocusedBorderColor = MaterialTheme.colorScheme.outline.copy(alpha = 0.5f)
                                    ),
                                    singleLine = true
                                )
                            }
                        }
                        
                        // Action Buttons
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            Button(
                                onClick = onShowAnswerClick,
                                modifier = Modifier.weight(1f),
                                shape = RoundedCornerShape(16.dp),
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = MaterialTheme.colorScheme.tertiary,
                                    contentColor = MaterialTheme.colorScheme.onTertiary
                                )
                            ) {
                                Icon(
                                    imageVector = Icons.Default.Refresh,
                                    contentDescription = null,
                                    modifier = Modifier.size(18.dp)
                                )
                                Spacer(modifier = Modifier.width(8.dp))
                                Text(
                                    text = "Show Answer",
                                    fontWeight = FontWeight.SemiBold
                                )
                            }
                            
                            Button(
                                onClick = onCheckAnswer,
                                enabled = userAnswer.isNotBlank(),
                                modifier = Modifier
                                    .weight(1f)
                                    .onGloballyPositioned { coordinates ->
                                        checkButtonPosition = coordinates.positionInParent()
                                    },
                                shape = RoundedCornerShape(16.dp),
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = MaterialTheme.colorScheme.primary,
                                    contentColor = MaterialTheme.colorScheme.onPrimary
                                )
                            ) {
                                Text(
                                    text = "Check",
                                    fontWeight = FontWeight.SemiBold
                                )
                            }
                        }
                        
                        // Show validation result if user checked their answer
                        isAnswerCorrect?.let { correct ->
                            Surface(
                                modifier = Modifier.fillMaxWidth(),
                                color = if (correct) {
                                    Color(0xFF4CAF50).copy(alpha = 0.1f)
                                } else {
                                    Color(0xFFF44336).copy(alpha = 0.1f)
                                },
                                shape = RoundedCornerShape(16.dp)
                            ) {
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(16.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                                ) {
                                    Surface(
                                        modifier = Modifier.size(40.dp),
                                        shape = CircleShape,
                                        color = if (correct) Color(0xFF4CAF50) else Color(0xFFF44336)
                                    ) {
                                        Box(
                                            contentAlignment = Alignment.Center,
                                            modifier = Modifier.fillMaxSize()
                                        ) {
                                            Text(
                                                text = if (correct) "✓" else "✗",
                                                color = Color.White,
                                                style = MaterialTheme.typography.titleMedium,
                                                fontWeight = FontWeight.Bold
                                            )
                                        }
                                    }
                                    
                                    Column {
                                        Text(
                                            text = if (correct) "Correct!" else "Incorrect",
                                            style = MaterialTheme.typography.titleMedium,
                                            fontWeight = FontWeight.Bold,
                                            color = if (correct) Color(0xFF2E7D32) else Color(0xFFD32F2F)
                                        )
                                        if (!correct) {
                                            Text(
                                                text = "Your answer: $userAnswer",
                                                style = MaterialTheme.typography.bodyMedium,
                                                color = MaterialTheme.colorScheme.onSurfaceVariant
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            } else {
                // Back of card (Answer side)
                Column(
                    modifier = Modifier
                        .padding(24.dp)
                        .fillMaxSize()
                        .graphicsLayer {
                            rotationY = 180f // Flip the back content so it's readable
                        },
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.SpaceBetween
                ) {
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Surface(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(bottom = 16.dp),
                            color = MaterialTheme.colorScheme.secondaryContainer,
                            shape = RoundedCornerShape(16.dp)
                        ) {
                            Text(
                                text = "Answer",
                                style = MaterialTheme.typography.labelLarge,
                                color = MaterialTheme.colorScheme.onSecondaryContainer,
                                fontWeight = FontWeight.Bold,
                                modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp)
                            )
                        }
                        
                        Text(
                            text = flashcard.answer,
                            style = MaterialTheme.typography.headlineMedium,
                            color = MaterialTheme.colorScheme.onSurface,
                            textAlign = TextAlign.Center,
                            fontWeight = FontWeight.Bold,
                            lineHeight = 32.sp,
                            modifier = Modifier.padding(horizontal = 16.dp)
                        )
                    }
                    
                    // Show question as reference on back
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Surface(
                            modifier = Modifier.fillMaxWidth(),
                            color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.5f),
                            shape = RoundedCornerShape(16.dp)
                        ) {
                            Column(
                                modifier = Modifier.padding(16.dp),
                                horizontalAlignment = Alignment.CenterHorizontally
                            ) {
                                Text(
                                    text = "Question:",
                                    style = MaterialTheme.typography.labelMedium,
                                    color = MaterialTheme.colorScheme.onPrimaryContainer,
                                    fontWeight = FontWeight.Medium
                                )
                                Spacer(modifier = Modifier.height(4.dp))
                                Text(
                                    text = flashcard.question,
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = MaterialTheme.colorScheme.onPrimaryContainer,
                                    textAlign = TextAlign.Center,
                                    lineHeight = 20.sp
                                )
                            }
                        }
                    }
                    
                    // Flip back button
                    Button(
                        onClick = onShowAnswerClick,
                        modifier = Modifier.fillMaxWidth(0.6f),
                        shape = RoundedCornerShape(16.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = MaterialTheme.colorScheme.tertiary,
                            contentColor = MaterialTheme.colorScheme.onTertiary
                        )
                    ) {
                        Icon(
                            imageVector = Icons.Default.Refresh,
                            contentDescription = null,
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = "Flip Back",
                            fontWeight = FontWeight.SemiBold
                        )
                    }
                }
            }
        }
        }
        
        // Confetti animation overlay
        if (showConfetti) {
            ConfettiAnimation(
                particles = confettiParticles,
                modifier = Modifier.fillMaxSize()
            )
        }
    }
}

@Composable
fun ConfettiAnimation(
    particles: List<ConfettiParticle>,
    modifier: Modifier = Modifier
) {
    var animationTime by remember { mutableStateOf(0f) }
    
    LaunchedEffect(particles) {
        val startTime = System.currentTimeMillis()
        while (animationTime < 3000f) {
            animationTime = (System.currentTimeMillis() - startTime).toFloat()
            kotlinx.coroutines.delay(16) // ~60 FPS
        }
    }
    
    Canvas(modifier = modifier) {
        particles.forEach { particle ->
            val progress = animationTime / 3000f
            val currentX = particle.x + particle.velocityX * progress
            val currentY = particle.y + particle.velocityY * progress + 0.5f * 500f * progress * progress // gravity
            val currentRotation = particle.rotation + particle.rotationSpeed * progress * 360f
            
            if (currentY < size.height + 50f) {
                drawCircle(
                    color = particle.color,
                    radius = particle.size,
                    center = androidx.compose.ui.geometry.Offset(currentX, currentY)
                )
            }
        }
    }
}
