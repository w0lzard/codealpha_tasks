package com.ryuken.quizlet.ui.viewmodel

import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateMapOf
import androidx.compose.runtime.mutableStateOf
import androidx.lifecycle.ViewModel
import com.ryuken.quizlet.data.model.Flashcard

class FlashcardViewModel : ViewModel() {

    // Holds all the flashcards
    private val _flashcards = mutableStateListOf<Flashcard>()
    val flashcards: List<Flashcard> = _flashcards

    // Index of the currently displayed flashcard
    private val _currentCardIndex = mutableStateOf(0)
    val currentCardIndex: Int get() = _currentCardIndex.value

    // Per-card answer visibility tracking
    private val _cardAnswerVisibility = mutableStateMapOf<String, Boolean>()
    
    // Per-card user answers
    private val _cardUserAnswers = mutableStateMapOf<String, String>()
    
    // Per-card answer correctness
    private val _cardAnswerCorrectness = mutableStateMapOf<String, Boolean?>()

    // Whether the answer is currently visible for the current card
    val isAnswerVisible: Boolean 
        get() = currentFlashcard?.let { _cardAnswerVisibility[it.id] } ?: false

    // User's typed answer for the current card
    val userAnswer: String 
        get() = currentFlashcard?.let { _cardUserAnswers[it.id] } ?: ""

    // Answer validation state for the current card
    val isAnswerCorrect: Boolean? 
        get() = currentFlashcard?.let { _cardAnswerCorrectness[it.id] }

    // The currently displayed flashcard (if any)
    val currentFlashcard: Flashcard?
        get() = flashcards.getOrNull(currentCardIndex)

    // Complete question pool
    private val questionPool = listOf(
        Flashcard(question = "What is the capital of France?", answer = "Paris"),
        Flashcard(question = "What is 2 + 2?", answer = "4"),
        Flashcard(question = "What is the main component of air?", answer = "Nitrogen"),
        Flashcard(question = "Who painted the Mona Lisa?", answer = "Leonardo da Vinci"),
        Flashcard(question = "What is the largest planet in our solar system?", answer = "Jupiter"),
        Flashcard(question = "What year did World War II end?", answer = "1945"),
        Flashcard(question = "What is the chemical symbol for gold?", answer = "Au"),
        Flashcard(question = "How many continents are there?", answer = "7"),
        Flashcard(question = "What is the speed of light?", answer = "299,792,458 m/s"),
        Flashcard(question = "Who wrote Romeo and Juliet?", answer = "William Shakespeare"),
        Flashcard(question = "What is the smallest prime number?", answer = "2"),
        Flashcard(question = "What is the capital of Japan?", answer = "Tokyo"),
        Flashcard(question = "How many sides does a hexagon have?", answer = "6"),
        Flashcard(question = "What is the longest river in the world?", answer = "Nile River"),
        Flashcard(question = "What gas do plants absorb from the atmosphere?", answer = "Carbon dioxide"),
        Flashcard(question = "What is the hardest natural substance?", answer = "Diamond"),
        Flashcard(question = "How many bones are in the human body?", answer = "206"),
        Flashcard(question = "What is the currency of the United Kingdom?", answer = "Pound Sterling"),
        Flashcard(question = "What is the largest ocean on Earth?", answer = "Pacific Ocean"),
        Flashcard(question = "Who developed the theory of relativity?", answer = "Albert Einstein"),
        Flashcard(question = "What is the boiling point of water in Celsius?", answer = "100"),
        Flashcard(question = "How many chambers does a human heart have?", answer = "4"),
        Flashcard(question = "What is the capital of Australia?", answer = "Canberra"),
        Flashcard(question = "What element has the atomic number 1?", answer = "Hydrogen")
    )

    init {
        // Initialize with randomized questions
        loadRandomQuestions()
    }

    private fun loadRandomQuestions() {
        _flashcards.clear()
        _flashcards.addAll(questionPool.shuffled().take(12))
        _currentCardIndex.value = 0
        clearAllCardData()
    }

    fun showAnswer() {
        currentFlashcard?.let { card ->
            _cardAnswerVisibility[card.id] = true
        }
    }

    fun hideAnswer() {
        currentFlashcard?.let { card ->
            _cardAnswerVisibility[card.id] = false
            resetCurrentCard()
        }
    }

    fun updateUserAnswer(answer: String) {
        currentFlashcard?.let { card ->
            _cardUserAnswers[card.id] = answer
            _cardAnswerCorrectness[card.id] = null // Reset validation when user types
        }
    }

    fun checkAnswer() {
        currentFlashcard?.let { card ->
            val correctAnswer = card.answer.lowercase().trim()
            val userAnswerText = (_cardUserAnswers[card.id] ?: "").lowercase().trim()
            _cardAnswerCorrectness[card.id] = correctAnswer == userAnswerText
            // Don't automatically show the answer - just indicate correct/incorrect
        }
    }

    private fun resetCurrentCard() {
        currentFlashcard?.let { card ->
            _cardUserAnswers[card.id] = ""
            _cardAnswerCorrectness[card.id] = null
        }
    }

    private fun clearAllCardData() {
        _cardAnswerVisibility.clear()
        _cardUserAnswers.clear()
        _cardAnswerCorrectness.clear()
    }

    // Getter methods for per-card data
    fun getCardAnswerVisibility(cardId: String): Boolean {
        return _cardAnswerVisibility[cardId] ?: false
    }

    fun getCardUserAnswer(cardId: String): String {
        return _cardUserAnswers[cardId] ?: ""
    }

    fun getCardAnswerCorrectness(cardId: String): Boolean? {
        return _cardAnswerCorrectness[cardId]
    }

    fun refreshQuestions() {
        loadRandomQuestions()
    }

    fun nextCard() {
        if (currentCardIndex < flashcards.size - 1) {
            _currentCardIndex.value++
            // Don't reset card data when navigating - preserve per-card state
        }
    }

    fun previousCard() {
        if (currentCardIndex > 0) {
            _currentCardIndex.value--
            // Don't reset card data when navigating - preserve per-card state
        }
    }

    fun setCurrentCardIndex(index: Int) {
        if (index in 0 until flashcards.size) {
            _currentCardIndex.value = index
            // Don't reset card data when navigating - preserve per-card state
        }
    }

    fun addFlashcard(question: String, answer: String) {
        _flashcards.add(Flashcard(question = question, answer = answer))
        // Optionally, navigate to the newly added card
        if (flashcards.isNotEmpty()) {
            _currentCardIndex.value = flashcards.size - 1
            hideAnswer()
        }
    }

    fun editFlashcard(cardId: String, newQuestion: String, newAnswer: String) {
        val index = _flashcards.indexOfFirst { it.id == cardId }
        if (index != -1) {
            _flashcards[index] = _flashcards[index].copy(question = newQuestion, answer = newAnswer)
        }
    }

    fun deleteFlashcard(cardId: String) {
        _flashcards.removeAll { it.id == cardId }
        // Adjust currentCardIndex if the deleted card was the last one or affects the current view
        if (currentCardIndex >= _flashcards.size && _flashcards.isNotEmpty()) {
            _currentCardIndex.value = _flashcards.size - 1
        } else if (_flashcards.isEmpty()) {
            _currentCardIndex.value = 0 // Or handle empty state appropriately
        }
        hideAnswer()
    }
}
