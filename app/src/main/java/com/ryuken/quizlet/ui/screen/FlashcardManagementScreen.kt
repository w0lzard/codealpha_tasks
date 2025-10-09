package com.ryuken.quizlet.ui.screen

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.runtime.derivedStateOf
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.zIndex
import kotlin.math.abs
import kotlin.math.min
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.getValue
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import kotlinx.coroutines.launch
import com.ryuken.quizlet.ui.composables.AddEditFlashcardDialog
import com.ryuken.quizlet.ui.composables.FlashcardView
import com.ryuken.quizlet.ui.viewmodel.FlashcardViewModel

@Composable
fun FlashcardManagementScreen(
    viewModel: FlashcardViewModel = viewModel()
) {
    var showAddDialog by remember { mutableStateOf(false) }
    val pagerState = rememberPagerState(pageCount = { viewModel.flashcards.size })
    val coroutineScope = rememberCoroutineScope()
    
    // Sync pager state with viewModel
    LaunchedEffect(pagerState.currentPage) {
        viewModel.setCurrentCardIndex(pagerState.currentPage)
    }
    
    Scaffold(
        topBar = {
            Surface(
                modifier = Modifier.fillMaxWidth(),
                color = MaterialTheme.colorScheme.primaryContainer
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(16.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Text(
                        text = "Quizlet Study",
                        style = MaterialTheme.typography.headlineMedium,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onPrimaryContainer
                    )
                    
                    Spacer(modifier = Modifier.height(8.dp))
                    
                    if (viewModel.flashcards.isNotEmpty()) {
                        LinearProgressIndicator(
                            progress = { (pagerState.currentPage + 1).toFloat() / viewModel.flashcards.size },
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(6.dp),
                            color = MaterialTheme.colorScheme.primary,
                            trackColor = MaterialTheme.colorScheme.primary.copy(alpha = 0.3f)
                        )
                        
                        Spacer(modifier = Modifier.height(4.dp))
                        
                        Text(
                            text = "${pagerState.currentPage + 1} of ${viewModel.flashcards.size}",
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onPrimaryContainer.copy(alpha = 0.8f)
                        )
                    }
                }
            }
        },
        floatingActionButton = {
            FloatingActionButton(
                onClick = { showAddDialog = true },
                modifier = Modifier.padding(bottom = 80.dp) // Add padding to avoid overlap with navigation buttons
            ) {
                Icon(Icons.Default.Add, contentDescription = "Add Flashcard")
            }
        }
    ) { paddingValues ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
        ) {
            if (viewModel.flashcards.isEmpty()) {
                // Empty state
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(32.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.Center
                ) {
                    Surface(
                        modifier = Modifier.size(120.dp),
                        shape = RoundedCornerShape(60.dp),
                        color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.3f)
                    ) {
                        Box(
                            contentAlignment = Alignment.Center,
                            modifier = Modifier.fillMaxSize()
                        ) {
                            Text(
                                text = "📚",
                                style = MaterialTheme.typography.displayLarge
                            )
                        }
                    }
                    
                    Spacer(modifier = Modifier.height(24.dp))
                    
                    Text(
                        text = "No flashcards yet",
                        style = MaterialTheme.typography.headlineSmall,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    
                    Spacer(modifier = Modifier.height(8.dp))
                    
                    Text(
                        text = "Add your first flashcard to start studying!",
                        style = MaterialTheme.typography.bodyLarge,
                        textAlign = TextAlign.Center,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    
                    Spacer(modifier = Modifier.height(32.dp))
                    
                    FilledTonalButton(
                        onClick = { showAddDialog = true },
                        modifier = Modifier.fillMaxWidth(0.6f)
                    ) {
                        Icon(
                            imageVector = Icons.Default.Add,
                            contentDescription = null,
                            modifier = Modifier.size(20.dp)
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text("Add Flashcard")
                    }
                }
            } else {
                // Flashcard content with HorizontalPager
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(16.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.SpaceBetween
                ) {
                    // Card Deck Animation with proper swiping
                    HorizontalPager(
                        state = pagerState,
                        modifier = Modifier.weight(1f)
                    ) { page ->
                        Box(
                            modifier = Modifier.fillMaxSize(),
                            contentAlignment = Alignment.Center
                        ) {
                            // Render multiple cards for deck effect
                            for (cardIndex in 0 until minOf(3, viewModel.flashcards.size - page)) {
                                val actualIndex = page + cardIndex
                                if (actualIndex < viewModel.flashcards.size) {
                                    val flashcard = viewModel.flashcards[actualIndex]
                                    
                                    // Calculate page offset for smooth animation
                                    val pageOffset = pagerState.currentPageOffsetFraction
                                    val cardOffset = if (cardIndex == 0) pageOffset else 0f
                                    
                                    // Animation values based on card position and swipe progress
                                    val scale = 1f - cardIndex * 0.05f + cardOffset * 0.02f
                                    val alpha = if (cardIndex == 0) 1f else 0.7f - cardIndex * 0.2f
                                    val yOffset = (cardIndex * 8).dp + (cardOffset * 4).dp
                                    val xOffset = (cardOffset * 300).dp
                                    
                                    Card(
                                        modifier = Modifier
                                            .fillMaxWidth(0.98f)
                                            .height(700.dp)
                                            .offset(x = xOffset, y = yOffset)
                                            .graphicsLayer {
                                                scaleX = scale
                                                scaleY = scale
                                                this.alpha = alpha
                                                rotationZ = cardOffset * 5f // Slight rotation during swipe
                                            }
                                            .zIndex((10 - cardIndex).toFloat()),
                                        elevation = CardDefaults.cardElevation(
                                            defaultElevation = (16 + cardIndex * 4).dp
                                        ),
                                        colors = CardDefaults.cardColors(
                                            containerColor = MaterialTheme.colorScheme.surface
                                        ),
                                        shape = RoundedCornerShape(24.dp)
                                    ) {
                                        if (cardIndex == 0) {
                                            // Active card with full functionality
                                            FlashcardView(
                                                flashcard = flashcard,
                                                isAnswerVisible = viewModel.getCardAnswerVisibility(flashcard.id),
                                                userAnswer = viewModel.getCardUserAnswer(flashcard.id),
                                                isAnswerCorrect = viewModel.getCardAnswerCorrectness(flashcard.id),
                                                onUserAnswerChange = viewModel::updateUserAnswer,
                                                onCheckAnswer = viewModel::checkAnswer,
                                                onShowAnswerClick = {
                                                    if (viewModel.getCardAnswerVisibility(flashcard.id)) {
                                                        viewModel.hideAnswer()
                                                    } else {
                                                        viewModel.showAnswer()
                                                    }
                                                }
                                            )
                                        } else {
                                            // Preview cards showing upcoming questions
                                            Box(
                                                modifier = Modifier
                                                    .fillMaxSize()
                                                    .padding(24.dp),
                                                contentAlignment = Alignment.Center
                                            ) {
                                                Text(
                                                    text = flashcard.question,
                                                    style = MaterialTheme.typography.headlineSmall,
                                                    color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.6f),
                                                    maxLines = 3
                                                )
                                            }
                                        }
                                    }
                                }
                            }
                        }
                    }
                    
                    // Page indicators
                    if (viewModel.flashcards.size > 1) {
                        Row(
                            modifier = Modifier.padding(vertical = 8.dp),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            repeat(viewModel.flashcards.size) { index ->
                                Box(
                                    modifier = Modifier
                                        .size(8.dp)
                                        .clip(CircleShape)
                                        .background(
                                            if (index == pagerState.currentPage) {
                                                MaterialTheme.colorScheme.primary
                                            } else {
                                                MaterialTheme.colorScheme.primary.copy(alpha = 0.3f)
                                            }
                                        )
                                )
                            }
                        }
                    }
                    
                    // Navigation buttons
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 16.dp),
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        OutlinedButton(
                            onClick = {
                                coroutineScope.launch {
                                    if (pagerState.currentPage > 0) {
                                        pagerState.animateScrollToPage(pagerState.currentPage - 1)
                                    }
                                }
                            },
                            enabled = pagerState.currentPage > 0,
                            modifier = Modifier.weight(1f)
                        ) {
                            Text("Previous")
                        }
                        
                        FilledTonalButton(
                            onClick = {
                                viewModel.refreshQuestions()
                                coroutineScope.launch {
                                    pagerState.scrollToPage(0)
                                }
                            },
                            modifier = Modifier.weight(1f)
                        ) {
                            Icon(
                                imageVector = Icons.Default.Refresh,
                                contentDescription = null,
                                modifier = Modifier.size(18.dp)
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Text("Shuffle")
                        }
                        
                        Button(
                            onClick = {
                                coroutineScope.launch {
                                    if (pagerState.currentPage < viewModel.flashcards.size - 1) {
                                        pagerState.animateScrollToPage(pagerState.currentPage + 1)
                                    }
                                }
                            },
                            enabled = pagerState.currentPage < viewModel.flashcards.size - 1,
                            modifier = Modifier.weight(1f)
                        ) {
                            Text("Next")
                        }
                    }
                }
            }
        }
    }
    
    // Show Add/Edit Dialog
    if (showAddDialog) {
        AddEditFlashcardDialog(
            onDismissRequest = { showAddDialog = false },
            onConfirm = { question, answer ->
                viewModel.addFlashcard(question, answer)
                showAddDialog = false
            },
            initialQuestion = "",
            initialAnswer = ""
        )
    }
}
