package com.example.emptyactivity.viewModels
// Main Code: Vlad
import android.content.Context
import android.media.AudioAttributes
import android.media.MediaPlayer
import android.media.SoundPool
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.emptyactivity.R
import com.example.emptyactivity.interfaces.AuthRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.launch

/**
 * The viewmodel for playing sounds and music.
 * Has a looping MediaPlayer for playing music, and a SoundPool for playing the jump sounds
 * Has functions to change the volume of music and sounds, along with playing the jump sound.
 * When the volume is modified, it stores the new volume in the Firebase Realtime Database, not only locally.
 */
class SoundViewModel(private  val authRepository: AuthRepository, context: Context) : ViewModel() {
    // Actual sound and music volumes from database/user state
    private val _soundsVolume = mutableFloatStateOf(0f)
    val SoundsVolume: Float
        get() = _soundsVolume.floatValue

    private val _musicVolume = mutableFloatStateOf(0f)
    val MusicVolume: Float
        get() = _musicVolume.floatValue

    // Sound ids used by the sound player
    private var _jumpSoundId = mutableIntStateOf(0)

    // Actual sound player
    val attrs = AudioAttributes.Builder()
        .setUsage(AudioAttributes.USAGE_GAME)
        .setContentType(AudioAttributes.CONTENT_TYPE_SONIFICATION)
        .build()

    val soundPool = SoundPool.Builder()
        .setMaxStreams(10)
        .setAudioAttributes(attrs)
        .build()
    //val SoundPool = SoundPool(10, AudioManager., 1)
    val MusicPlayer = MediaPlayer.create(context, R.raw.background_music)

    // Track if user is logged in
    private val _isLoggedIn = MutableStateFlow(false)
    val isLoggedIn: StateFlow<Boolean> = _isLoggedIn

    init{
        // Observe current user and update volume
        viewModelScope.launch {
            authRepository.currentUser().collectLatest { user ->
                if (user != null && user.email.isNotEmpty()){
                    // User is logged in and update their stuff according to database
                    _isLoggedIn.value = true
                    _soundsVolume.floatValue = user.soundVolume
                    _musicVolume.floatValue = user.musicVolume
                } else{
                    // user is not logged in, volume not saved
                    _isLoggedIn.value = false
                    _soundsVolume.floatValue = 1f
                    _musicVolume.floatValue = 1f
                }
            }
        }

        // Load the jump sound
        _jumpSoundId.intValue = soundPool.load(context, R.raw.flap, 1)

        // Make the music loop and start it
        MusicPlayer.isLooping = true
        MusicPlayer.start()
    }

    /**
     * Sets the sound volume for the sound effects (jump sound)
     *
     * @param volume The new volume. Must be between 0.0 and 1.0
     */
    fun setSoundVolume(volume: Float){
        var temp = volume

        if (volume > 1f) {
            temp = 1f
        } else if (volume < 0f) {
            temp = 0f
        }

        // set the volume in database and sound pool
        _soundsVolume.floatValue = temp
        //SoundPool.setVolume(_jumpSoundId.intValue, temp, temp)

        // Update in database if user is logged in
        if(isLoggedIn.value) authRepository.updateSoundVolume(temp)
    }

    /**
     * Sets the volume for the music
     *
     * @param volume The new volume. Must be between 0.0 and 1.0
     */
    fun setMusicVolume(volume: Float){
        var temp = volume

        if (volume > 1f) {
            temp = 1f
        } else if (volume < 0f) {
            temp = 0f
        }

        // set the volume in database and music player
        _musicVolume.floatValue = temp
        MusicPlayer.setVolume(temp, temp)

        // Update in database if user is logged in
        if(isLoggedIn.value) authRepository.updateMusicVolume(temp)
    }

    /**
     * Plays the jump sound effect.
     */
    fun playJumpSound() {
        soundPool.play(_jumpSoundId.intValue, SoundsVolume, SoundsVolume, 1, 0, 1.0f)
    }

    /**
     * When the viewmodel is de-referenced, stop the music and release the player.
     */
    override fun onCleared() {
        MusicPlayer.stop()
        MusicPlayer.release()
    }
}