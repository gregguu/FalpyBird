package com.example.emptyactivity.viewModels
// Main Code: Greg
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.emptyactivity.interfaces.AuthRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.launch

/** Comment assisted by AI (ChatGPT)
 * ViewModel responsible for tracking, updating, and animating a user's coin balance.
 *
 * This ViewModel has two separate coin values:
 *  - `_coins`        → The currently *displayed* coin count (used for animation frames)
 *  - `_targetCoins`  → The *real* logical coin value that is updated immediately
 *
 * The UI animates from `_coins` → `_targetCoins`, and once the animation finishes,
 * `onAnimationComplete()` syncs `_coins` to the target value.
 *
 * The ViewModel listens to the AuthRepository's currentUser() Flow:
 *  - When the user logs in → Loads stored coin balance and marks them as logged in.
 *  - When the user logs out → Resets coins to 0 and disables persistence.
 *
 * All coin modifications automatically persist to the database **only** if the user is logged in.
 *
 * Responsibilities:
 *  - Maintain reactive coin state for UI (`coins`, `targetCoins`)
 *  - Animate coin changes smoothly
 *  - Persist coin updates to the repository
 *  - Prevent negative coin totals
 *
 * Designed for global access via CompositionLocal.
 */
class CoinsViewModel(private  val authRepository: AuthRepository) : ViewModel() {
    // Actual coin balance from database/user state
    private val _coins = MutableStateFlow(0)
    val coins: StateFlow<Int> = _coins

    // Coins to animate
    private val _targetCoins = MutableStateFlow(0)
    val targetCoins: StateFlow<Int> = _targetCoins

    // Track if usre is logged in
    private val _isLoggedIn = MutableStateFlow(false)
    val isLoggedIn: StateFlow<Boolean> = _isLoggedIn

    init{
        // Observe current user and update coins
        viewModelScope.launch {
            authRepository.currentUser().collectLatest { user ->
                if (user != null && user.email.isNotEmpty()){
                    // User is logged in and update their stuff according to database
                    _isLoggedIn.value = true
                    _coins.value = user.coins
                    _targetCoins.value = user.coins
                } else{
                    // user is not logged in, progress not saved
                    _isLoggedIn.value = false
                    _coins.value = 0
                    _targetCoins.value = 0
                }
            }
        }
    }

    fun addCoins(amount: Int){
        val newBalance = (_targetCoins.value + amount).coerceAtLeast(0) // Ensures min value is 0
        _targetCoins.value = newBalance

        // Update users coins if user is logged in within the database
        if (_isLoggedIn.value){
            authRepository.updateCoins(newBalance)
        }
    }

    fun substractCoins(amount: Int): Boolean{
        if (_targetCoins.value < amount) return false

        addCoins(-amount)
        return true
    }

    fun setCoins(amount: Int){
        val newBalance = amount.coerceAtLeast(0)
        _targetCoins.value = newBalance

        // Update in database if user is logged in
        if(isLoggedIn.value) authRepository.updateCoins(newBalance)
    }

    fun onAnimationComplete(){
        _coins.value = _targetCoins.value
    }

    fun getCurrentBalance(): Int = _targetCoins.value
}