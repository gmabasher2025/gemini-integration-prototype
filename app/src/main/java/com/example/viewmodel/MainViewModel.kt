package com.example.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.api.OlympiadProblem
import com.example.api.RetrofitClient
import com.example.data.entity.CompletedProblem
import com.example.data.entity.UserProfile
import com.example.data.repository.MathRepository
import com.example.model.AbacusMatrix
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.util.UUID

enum class Screen {
    Dashboard,
    EarlyNumeracy,   // Age 3-5
    SpeedPalace,     // Age 6-8
    OlympiadArena,   // Age 9-10
    AbacusSandbox,   // Tool
    MentalMath,      // Technique Academy & Practice (Ages 7+)
    Profile          // Personal stats
}

enum class AnzanPhase {
    SETUP,
    FLASHING,
    INPUT,
    RESULT
}

data class Point2D(val x: Float, val y: Float, val colorIdx: Int)

class MainViewModel(private val repository: MathRepository) : ViewModel() {

    // Navigation
    private val _currentScreen = MutableStateFlow(Screen.Dashboard)
    val currentScreen: StateFlow<Screen> = _currentScreen.asStateFlow()

    fun navigateTo(screen: Screen) {
        _currentScreen.value = screen
        if (screen == Screen.EarlyNumeracy) {
            startNextSubitizingRound()
        } else if (screen == Screen.OlympiadArena) {
            loadNextOlympiadProblem()
        }
    }

    // Database Streams
    val userProfile: StateFlow<UserProfile?> = repository.userProfile
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = null
        )

    val completedProblems: StateFlow<List<CompletedProblem>> = repository.allCompletedProblems
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = emptyList()
        )

    init {
        viewModelScope.launch {
            repository.ensureProfileExists()
        }
    }

    fun updateProfile(name: String, ageGroup: Int) {
        viewModelScope.launch {
            repository.updateProfileName(name)
            repository.updateAgeGroup(ageGroup)
        }
    }

    fun adjustStars(delta: Int) {
        viewModelScope.launch {
            repository.adjustStars(delta)
        }
    }

    fun updateSuanpanHighScore(score: Int) {
        viewModelScope.launch {
            repository.updateSuanpanHighScore(score)
        }
    }

    fun updateMentalMathHighScore(score: Int) {
        viewModelScope.launch {
            repository.updateMentalMathHighScore(score)
        }
    }

    fun saveCompletedProblemDirect(problem: CompletedProblem) {
        viewModelScope.launch {
            repository.saveCompletedProblem(problem)
        }
    }

    fun resetData() {
        viewModelScope.launch {
            repository.resetAllData()
            _currentScreen.value = Screen.Dashboard
        }
    }

    // -------------------------------------------------------------------------
    // 1. EARLY NUMERACY (Ages 3-5) - Subitizing Stars Game
    // -------------------------------------------------------------------------
    private val _subitizingDots = MutableStateFlow<List<Point2D>>(emptyList())
    val subitizingDots = _subitizingDots.asStateFlow()

    private val _subitizingChoices = MutableStateFlow<List<Int>>(emptyList())
    val subitizingChoices = _subitizingChoices.asStateFlow()

    private val _subitizingCorrectCount = MutableStateFlow(0)
    val subitizingCorrectCount = _subitizingCorrectCount.asStateFlow()

    private val _subitizingScore = MutableStateFlow(0)
    val subitizingScore = _subitizingScore.asStateFlow()

    private val _subitizingStatusMessage = MutableStateFlow("")
    val subitizingStatusMessage = _subitizingStatusMessage.asStateFlow()

    private val _subitizingActiveBebe = MutableStateFlow<Int?>(null)
    val subitizingActiveBebe = _subitizingActiveBebe.asStateFlow()

    fun startNextSubitizingRound() {
        val count = (3..9).random()
        _subitizingCorrectCount.value = count
        _subitizingStatusMessage.value = ""
        _subitizingActiveBebe.value = null

        // Generate coordinates for scattering stars
        val points = mutableListOf<Point2D>()
        val minDist = 0.15f
        var attempts = 0
        while (points.size < count && attempts < 100) {
            val rx = 0.12f + Math.random().toFloat() * 0.76f
            val ry = 0.12f + Math.random().toFloat() * 0.76f
            val overlaps = points.any { Math.hypot((it.x - rx).toDouble(), (it.y - ry).toDouble()) < minDist }
            if (!overlaps) {
                points.add(Point2D(rx, ry, (0..4).random()))
            }
            attempts++
        }
        // Force fallback if overlap prevention loops too long
        while (points.size < count) {
            points.add(Point2D(0.2f + (points.size * 0.08f), 0.3f + (points.size * 0.05f) % 0.5f, (0..4).random()))
        }
        _subitizingDots.value = points

        // Setup choices
        val choices = mutableSetOf(count)
        while (choices.size < 3) {
            val distractor = (count - 3..count + 3).random().coerceIn(1..12)
            choices.add(distractor)
        }
        _subitizingChoices.value = choices.toList().sorted()
    }

    fun submitSubitizingChoice(selected: Int) {
        val corr = _subitizingCorrectCount.value
        _subitizingActiveBebe.value = selected
        val isCorrect = (selected == corr)
        viewModelScope.launch {
            repository.saveCompletedProblem(
                CompletedProblem(
                    question = "Count the glowing star beads",
                    optionsCsv = _subitizingChoices.value.joinToString(";"),
                    correctAnswer = "$corr",
                    explanation = "There are exactly $corr glowing stars in the night sky.",
                    userAnswer = "$selected",
                    isCorrect = isCorrect,
                    module = "Early Numeracy"
                )
            )
            if (isCorrect) {
                _subitizingScore.value += 1
                _subitizingStatusMessage.value = "Hooray! That is correct! 🌈✨ +1 Score!"
                repository.adjustStars(2)
                repository.updateSubitizingHighScore(_subitizingScore.value)
                delay(1800)
                startNextSubitizingRound()
            } else {
                _subitizingStatusMessage.value = "Oops! Try to count again. You counted $selected but there are $corr!"
                _subitizingScore.value = 0
            }
        }
    }

    // -------------------------------------------------------------------------
    // 2. SPEED PALACE (Ages 6-8) - Flash Anzan State Machine
    // -------------------------------------------------------------------------
    private val _anzanPhase = MutableStateFlow(AnzanPhase.SETUP)
    val anzanPhase = _anzanPhase.asStateFlow()

    private val _anzanCurrentNum = MutableStateFlow<Int?>(null)
    val anzanCurrentNum = _anzanCurrentNum.asStateFlow()

    private val _anzanScore = MutableStateFlow(0)
    val anzanScore = _anzanScore.asStateFlow()

    private val _anzanFeedback = MutableStateFlow("")
    val anzanFeedback = _anzanFeedback.asStateFlow()

    var anzanLength = 4 // number of numbers
    var anzanSpeedMs = 1000L // flashing time

    private var targetAnswer = 0
    private var indexFlashing = 0
    private val sequences = mutableListOf<Int>()
    val activeAnzanSequence: List<Int> get() = sequences

    fun startFlashAnzanSession() {
        sequences.clear()
        targetAnswer = 0
        indexFlashing = 0
        _anzanFeedback.value = ""
        _anzanCurrentNum.value = null
        
        // Generate random sequence
        for (i in 0 until anzanLength) {
            val num = (1..9).random()
            sequences.add(num)
            targetAnswer += num
        }

        _anzanPhase.value = AnzanPhase.FLASHING

        viewModelScope.launch {
            delay(500) // ready.. set..
            for (num in sequences) {
                _anzanCurrentNum.value = num
                delay(anzanSpeedMs)
                _anzanCurrentNum.value = null // brief off gap to catch identical consecutive digits
                delay(200)
            }
            _anzanPhase.value = AnzanPhase.INPUT
        }
    }

    fun submitAnzanAnswer(sumInput: Int) {
        viewModelScope.launch {
            _anzanPhase.value = AnzanPhase.RESULT
            val isCorrect = (sumInput == targetAnswer)
            repository.saveCompletedProblem(
                CompletedProblem(
                    question = "Flash Anzan Sprint: " + sequences.joinToString(" + "),
                    optionsCsv = "",
                    correctAnswer = "$targetAnswer",
                    explanation = "The numbers shown were: " + sequences.joinToString(", "),
                    userAnswer = "$sumInput",
                    isCorrect = isCorrect,
                    module = "Speed Palace"
                )
            )
            if (isCorrect) {
                _anzanScore.value += 1
                _anzanFeedback.value = "Correct! Total is $targetAnswer! ⚡ Incredible brain speed!"
                repository.adjustStars(3)
                repository.updateAnzanHighScore(_anzanScore.value)
            } else {
                _anzanScore.value = 0
                _anzanFeedback.value = "Not quite! The correct total was $targetAnswer. Put on your thinking cap!"
            }
        }
    }

    fun resetAnzanSetup() {
        _anzanPhase.value = AnzanPhase.SETUP
        _anzanFeedback.value = ""
        _anzanCurrentNum.value = null
    }

    // -------------------------------------------------------------------------
    // 3. OLYMPIAD ARENA (Ages 9-10) - Generative Gemini Math Pipeline
    // -------------------------------------------------------------------------
    private val _olympiadLoading = MutableStateFlow(false)
    val olympiadLoading = _olympiadLoading.asStateFlow()

    private val _olympiadProblem = MutableStateFlow<OlympiadProblem?>(null)
    val olympiadProblem = _olympiadProblem.asStateFlow()

    private val _olympiadSelectedIdx = MutableStateFlow<Int?>(null)
    val olympiadSelectedIdx = _olympiadSelectedIdx.asStateFlow()

    private val _olympiadSubmitted = MutableStateFlow(false)
    val olympiadSubmitted = _olympiadSubmitted.asStateFlow()

    private val _olympiadIsCorrect = MutableStateFlow(false)
    val olympiadIsCorrect = _olympiadIsCorrect.asStateFlow()

    private val _olympiadScore = MutableStateFlow(0)
    val olympiadScore = _olympiadScore.asStateFlow()

    private val _olympiadExplanationExpanded = MutableStateFlow(false)
    val olympiadExplanationExpanded = _olympiadExplanationExpanded.asStateFlow()

    fun loadNextOlympiadProblem() {
        _olympiadLoading.value = true
        _olympiadSubmitted.value = false
        _olympiadIsCorrect.value = false
        _olympiadSelectedIdx.value = null
        _olympiadExplanationExpanded.value = false

        viewModelScope.launch {
            val difficulty = _olympiadScore.value
            val prob = RetrofitClient.generateOlympiadProblem(difficulty)
            _olympiadProblem.value = prob
            _olympiadLoading.value = false
        }
    }

    fun selectOlympiadChoice(index: Int) {
        if (_olympiadSubmitted.value) return
        _olympiadSelectedIdx.value = index
    }

    fun submitOlympiadAnswer() {
        val prob = _olympiadProblem.value ?: return
        val idx = _olympiadSelectedIdx.value ?: return
        
        _olympiadSubmitted.value = true
        val isCorrect = prob.options[idx] == prob.correctAnswer
        _olympiadIsCorrect.value = isCorrect

        viewModelScope.launch {
            if (isCorrect) {
                _olympiadScore.value += 1
                repository.updateOlympiadHighScore(_olympiadScore.value)
            } else {
                _olympiadScore.value = 0
            }

            // Save completed problem to local database history
            repository.saveCompletedProblem(
                CompletedProblem(
                    question = prob.question,
                    optionsCsv = prob.options.joinToString(";"),
                    correctAnswer = prob.correctAnswer,
                    explanation = prob.visualExplanation,
                    userAnswer = prob.options[idx],
                    isCorrect = isCorrect,
                    module = "Olympiad Arena"
                )
            )
        }
    }

    fun toggleOlympiadExplanation() {
        _olympiadExplanationExpanded.value = !_olympiadExplanationExpanded.value
    }

    fun logSuanpanChallenge(target: Int) {
        viewModelScope.launch {
            repository.saveCompletedProblem(
                CompletedProblem(
                    question = "Suanpan target match",
                    optionsCsv = "",
                    correctAnswer = "$target",
                    explanation = "Successfully configuration beads to $target",
                    userAnswer = "$target",
                    isCorrect = true,
                    module = "Speed Palace"
                )
            )
        }
    }


    // -------------------------------------------------------------------------
    // 4. INTERACTIVE ABACUS SANDBOX
    // -------------------------------------------------------------------------
    private val _abacusMatrix = MutableStateFlow(AbacusMatrix(isSuanpan = false, numRods = 5))
    val abacusMatrix = _abacusMatrix.asStateFlow()

    fun toggleSandboxAbacusType() {
        val current = _abacusMatrix.value
        val nextType = !current.isSuanpan
        val nextMatrix = AbacusMatrix(isSuanpan = nextType, numRods = current.numRods)
        _abacusMatrix.value = nextMatrix
    }

    fun triggerBeadAction(rodIndex: Int, isUpper: Boolean, beadIndex: Int = 0) {
        val matrix = _abacusMatrix.value
        if (rodIndex !in matrix.rods.indices) return
        val rod = matrix.rods[rodIndex]

        if (isUpper) {
            // Toggle upper beads
            if (matrix.isSuanpan) {
                // Chinese Suanpan - Has up to 2 upper beads active
                rod.upperBeadsActive = (rod.upperBeadsActive + 1) % 3
            } else {
                // Japanese Soroban - Toggle 0 or 1
                rod.upperBeadsActive = if (rod.upperBeadsActive == 1) 0 else 1
            }
        } else {
            // Lower beads
            val maxLower = if (matrix.isSuanpan) 5 else 4
            // Toggle based on the layout behavior. Clicking bead 'j' activates exactly 'j' lower beads, of course 1-indexed.
            val targetLowerBeadCount = beadIndex + 1
            if (rod.lowerBeadsActive == targetLowerBeadCount) {
                // Toggle clicked back down one level
                rod.lowerBeadsActive = targetLowerBeadCount - 1
            } else {
                rod.lowerBeadsActive = targetLowerBeadCount
            }
        }
        
        // Push state update
        _abacusMatrix.value = AbacusMatrix(matrix.isSuanpan, matrix.numRods).apply {
            for (i in rods.indices) {
                this.rods[i].upperBeadsActive = matrix.rods[i].upperBeadsActive
                this.rods[i].lowerBeadsActive = matrix.rods[i].lowerBeadsActive
            }
        }
    }

    fun resetSandboxAbacus() {
        val current = _abacusMatrix.value
        val cleaned = AbacusMatrix(current.isSuanpan, current.numRods)
        _abacusMatrix.value = cleaned
    }
}

class MainViewModelFactory(private val repository: MathRepository) : ViewModelProvider.Factory {
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        if (modelClass.isAssignableFrom(MainViewModel::class.java)) {
            @Suppress("UNCHECKED_CAST")
            return MainViewModel(repository) as T
        }
        throw IllegalArgumentException("Unknown ViewModel class")
    }
}
