package com.example.emptyactivity.gameplay.viewmodels

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.emptyactivity.interfaces.AuthRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.launch
// Main Coder: Vlad & Tristan

/** Comment assisted by AI
 * ViewModel responsible for managing the player's current and highest scores during gameplay.
 *
 * This ViewModel handles both transient gameplay state (through the current score) and persistent
 * user data (through high score) via AuthRepository
 *
 * Core responsibilities:
 *  - Maintain the current in-session score (`currentScore`)
 *  - Track and update the highest recorded score (`highScore`)
 *  - Reactively monitor login status through `isLoggedIn`
 *  - Persist new high scores to the authenticated user’s record
 *
 * Behavior overview:
 *  - When a user logs in → Fetch and display their stored high score.
 *  - When a user logs out → Reset high score and mark the session as guest.
 *  - During gameplay → Continuously update `currentScore`, promoting it to `highScore`
 *    when a new record is achieved.
 *
 * Data flow summary:
 *  - Observes `AuthRepository.currentUser()` via `collectLatest` to sync user state.
 *  - Updates are dispatched on `viewModelScope` to ensure lifecycle-safe execution.
 *
 */
class GameScoreViewModel(private  val authRepository: AuthRepository): ViewModel() {
    var currentScore: Int = 0
        private  set

    var highScore: Int = 0
        private set

    // Track if user is logged in
    private val _isLoggedIn = MutableStateFlow(false)
    val isLoggedIn: StateFlow<Boolean> = _isLoggedIn

    init{
        // Observe current user and update high score
        viewModelScope.launch {
            authRepository.currentUser().collectLatest { user ->
                if (user != null && user.email.isNotEmpty()){
                    // User is logged in and update their stuff according to database
                    _isLoggedIn.value = true
                    highScore = user.highScore
                } else{
                    // user is not logged in, progress not saved
                    _isLoggedIn.value = false
                    highScore = 0
                }
            }
        }
    }

    fun setCurrentScore(score: Int){
        currentScore = score

        if (score > highScore){
            updateHighScore(score)
        }
    }

    fun resetScore() {
        currentScore = 0
    }

    fun updateHighScore(newHighScore: Int) {
        highScore = newHighScore

        if (isLoggedIn.value) {
            authRepository.updateHighScore(highScore)
        }
    }
}