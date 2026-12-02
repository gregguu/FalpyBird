package com.example.emptyactivity.viewModels

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.emptyactivity.data.User
import com.example.emptyactivity.interfaces.AuthRepository
import com.example.emptyactivity.sealedClasses.BirdColor
import com.example.emptyactivity.sealedClasses.ResultAuth
import com.google.firebase.auth.FirebaseAuthException
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch
// Main Coder: Tristan

/** Comment assisted by AI
 * ViewModel responsible for coordinating all authentication-related actions and
 * exposing their results as reactive state to the UI.
 *
 * Core Concepts:
 *  - Wraps an AuthRepository and exposes the current user via currentUser() as
 *    a StateFlow<User?>.
 *  - Tracks four separate operations with ResultAuth state flows:
 *      • signUpResult        → email/password registration
 *      • signInResult        → email/password login
 *      • signOutResult       → logout of the current user
 *      • deleteAccountResult → account deletion
 *  - Applies basic client-side validation for sign up (empty fields, minimum
 *    password length, matching confirmation) before delegating to the repository.
 *
 * Main Behaviors:
 *  - Runs sign-up, sign-in, and delete operations on Dispatchers.IO using
 *    viewModelScope, and updates the corresponding ResultAuth flow to drive
 *    Snackbars or navigation in the UI.
 *  - Ensures that when one operation finishes, the other auth result flows are
 *    reset back to ResultAuth.Inactive to avoid stale UI states.
 *  - Provides convenience methods that forward profile/game-related updates to
 *    the repository:
 *      • setUsername, setUserAnonymous
 *      • updateHighScore, updateUnlockedSkins, updateCurrentSkin
 *
 * Intended Use:
 *  - Attach to login, registration, settings, and gameplay screens to observe
 *    auth status and trigger navigation or messages based on ResultAuth.
 */
class AuthViewModel(private val authRepository: AuthRepository): ViewModel() {
    val minPasswordLength = 6

    private val _signUpResult = MutableStateFlow<ResultAuth<Boolean>?>(ResultAuth.Inactive)
    val signUpResult: StateFlow<ResultAuth<Boolean>?> = _signUpResult

    private val _signInResult = MutableStateFlow<ResultAuth<Boolean>?>(ResultAuth.Inactive)
    val signInResult: StateFlow<ResultAuth<Boolean>?> = _signInResult

    private val _signOutResult = MutableStateFlow<ResultAuth<Boolean>?>(ResultAuth.Inactive)
    val signOutResult: StateFlow<ResultAuth<Boolean>?> = _signOutResult

    private val _deleteAccountResult = MutableStateFlow<ResultAuth<Boolean>?>(ResultAuth.Inactive)
    val deleteAccountResult: StateFlow<ResultAuth<Boolean>?> = _deleteAccountResult

    fun currentUser(): StateFlow<User?> {
        return authRepository.currentUser()
    }

    fun signUp(email: String, password: String, confirmPassword: String, username: String) {
        _signUpResult.value = ResultAuth.InProgress

        viewModelScope.launch(Dispatchers.IO) {
            try {
                // Make sure all fields are filled
                if (email.isEmpty() || password.isEmpty() || confirmPassword.isEmpty()) {
                    throw FirebaseAuthException(
                        "CUSTOM_ERROR_EMPTY_FIELDS",
                        "All fields must have a value."
                    )
                }

                // Make sure the password is least 6 characters long
                if (password.length < minPasswordLength) {
                    throw FirebaseAuthException(
                         "CUSTOM_ERROR_PASSWORD_LENGTH",
                         "Password must be at least $minPasswordLength characters long."
                    )
                }

                // Make sure the repeat password is the same as the password
                if (password != confirmPassword) {
                    throw FirebaseAuthException(
                        "CUSTOM_ERROR_NOT_SAME_PASSWORD",
                        "Repeat password must be the same as the password."
                    )
                }


                val success = authRepository.signUp(email, password, confirmPassword, username)

                _signUpResult.value = ResultAuth.Success(success)

            } catch (e: FirebaseAuthException) {
                _signUpResult.value = ResultAuth.Failure(e)

            } finally {
                _signInResult.value = ResultAuth.Inactive
                _signOutResult.value = ResultAuth.Inactive
                _deleteAccountResult.value = ResultAuth.Inactive
            }
        }
    }

    fun signIn(email: String, password: String) {
        _signInResult.value = ResultAuth.InProgress

        viewModelScope.launch(Dispatchers.IO) {
            try {
                val success = authRepository.signIn(email, password)

                _signInResult.value = ResultAuth.Success(success)

            } catch(e: FirebaseAuthException) {
                _signInResult.value = ResultAuth.Failure(e)

            } finally {
                _signUpResult.value = ResultAuth.Inactive
                _signOutResult.value = ResultAuth.Inactive
                _deleteAccountResult.value = ResultAuth.Inactive
            }
        }
    }

    fun signOut() {
        _signOutResult.value = ResultAuth.InProgress

        try {
            authRepository.signOut()

            _signOutResult.value = ResultAuth.Success(true)

        } catch(e: FirebaseAuthException) {
            _signOutResult.value = ResultAuth.Failure(e)

        } finally {
            _signUpResult.value = ResultAuth.Inactive
            _signInResult.value = ResultAuth.Inactive
            _deleteAccountResult.value = ResultAuth.Inactive
        }
    }

    fun delete() {
        _deleteAccountResult.value = ResultAuth.InProgress

        viewModelScope.launch(Dispatchers.IO) {
            try {
                authRepository.delete()

                _deleteAccountResult.value = ResultAuth.Success(true)

            } catch(e: FirebaseAuthException) {
                _deleteAccountResult.value = ResultAuth.Failure(e)

            } finally {
                _signUpResult.value = ResultAuth.Inactive
                _signInResult.value = ResultAuth.Inactive
                _signOutResult.value = ResultAuth.Inactive
            }
        }
    }

    fun setUsername(username: String) {
        // Do not set the username if it is an empty field
        if (username.isEmpty()) {
            return
        }

        authRepository.setUsername(username)
    }

    fun setUserAnonymous() {
        authRepository.setUserAnonymous()
    }

    fun updateHighScore(highScore: Int) {
        authRepository.updateHighScore(highScore)
    }

    fun updateUnlockedSkins(newSkin: BirdColor) {
        authRepository.updateUnlockedSkins(newSkin)
    }

    fun updateCurrentSkin(newCurrentSkin: BirdColor) {
        authRepository.updateCurrentSkin(newCurrentSkin)
    }
}