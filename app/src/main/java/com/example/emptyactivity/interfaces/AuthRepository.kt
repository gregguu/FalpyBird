package com.example.emptyactivity.interfaces

import com.example.emptyactivity.data.User
import com.example.emptyactivity.sealedClasses.BirdColor
import kotlinx.coroutines.flow.StateFlow

interface AuthRepository {
    fun currentUser(): StateFlow<User?>

    suspend fun signUp(email: String, password: String, confirmPassword: String, username: String): Boolean

    suspend fun signIn(email: String, password: String): Boolean

    fun signOut()

    suspend fun delete()

    fun setUsername(username: String)

    fun setUserAnonymous()

    fun updateHighScore(highScore: Int)

    fun updateCoins(amount: Int)

    fun updateSoundVolume(volume: Float)
    fun updateMusicVolume(volume: Float)

    fun updateUnlockedSkins(newSkin: BirdColor)

    fun updateCurrentSkin(newCurrentSkin: BirdColor)
}