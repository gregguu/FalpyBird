package com.example.emptyactivity.screens
// Main Code: Vlad & Greg
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.IconButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.runtime.withFrameNanos
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.imageResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.IntSize
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.emptyactivity.LocalGameScoreViewModel
import com.example.emptyactivity.LocalNavController
import com.example.emptyactivity.R
import com.example.emptyactivity.Routes
import com.example.emptyactivity.factories.AuthViewModelFactory
import com.example.emptyactivity.factories.SoundViewModelFactory
import com.example.emptyactivity.gameplay.GameViewModel
import com.example.emptyactivity.gameplay.viewmodels.GameScoreViewModel
import com.example.emptyactivity.helpers.Sprites
import com.example.emptyactivity.sealedClasses.BirdColor
import com.example.emptyactivity.sealedClasses.birdColorNameToBirdColor
import com.example.emptyactivity.sprites.Sprite
import com.example.emptyactivity.sprites.SpriteFactory
import com.example.emptyactivity.sprites.SpriteFactory.renderBackgroundHorizontalFill
import com.example.emptyactivity.sprites.SpriteFactory.renderSpriteWithoutState
import com.example.emptyactivity.viewModels.AuthViewModel
import com.example.emptyactivity.viewModels.SoundViewModel
import kotlinx.coroutines.delay
import kotlin.math.roundToInt

/**
 * The heart of this app.
 * Contains the actual game itself.
 *
 * Has a canvas for displaying the bird, pipes and ground, along with capturing the user taps.
 * Also has a 'pause' button, which navigates to the settings screen without the login stuff and pauses the game.
 */
@Composable
fun GameScreen(
    gameViewModel: GameViewModel = viewModel(),
    gameScoreViewModel: GameScoreViewModel = viewModel(),
    soundViewModel: SoundViewModel = viewModel(factory = SoundViewModelFactory(LocalContext.current)),
    authViewModel: AuthViewModel = viewModel(factory = AuthViewModelFactory())
) {
    // Current navcontroller, for navigation
    val nav = LocalNavController.current
    // The spritesheet to use
    val spriteSheet = ImageBitmap.imageResource(R.drawable.flappybird)
    // The mutable state list for the drawables. Used to automatically make the screen recompose when updated.
    var thingsToDraw by remember { mutableStateOf(gameViewModel.GetCurrentFrame(spriteSheet)) }
    // The score display
    var scoreText by remember { mutableStateOf("") }

    // Capture high score at game start
    var hasShownHighScorePopup by rememberSaveable { mutableStateOf(false) }
    var showHighScorePopup by rememberSaveable { mutableStateOf(false) }

    // Is the game ready? (Used when a game is started, the small pause with the instructions)
    var isReady by rememberSaveable { mutableStateOf(false) }
    // The pause timer display
    var pauseTimer by remember { mutableIntStateOf(0) }
    // The current configuration, for screen orientation
    val gameScoreViewModel = LocalGameScoreViewModel.current

    // The current high score for the user at the start of this game
    val initialHighScore = remember { gameScoreViewModel.highScore }

    // The thing that lets you get the screen width and height
    val displayMetrics = LocalContext.current.resources.displayMetrics

    // Screen dimensions
    val width = displayMetrics.widthPixels
    val height = displayMetrics.heightPixels

    // If it gets to the game screen, the user is definitely not null, since it is set in
    // the login screen no matter which option they pick
    val currentUser = authViewModel.currentUser().collectAsState().value!!

    val currentBirdColor: BirdColor = birdColorNameToBirdColor( currentUser.currentSkin )

    // When the screen is launched, reset the game, reinitialize the bird and make the game navigate to the gameover screen when it's over
    LaunchedEffect(Unit) {
        gameViewModel.resetGame()
        gameViewModel.initializeBird(width, height, currentBirdColor)
        gameViewModel.onGameOver = { score ->
            nav.navigate(Routes.GameOver)
        }
    }

    // If the IsReady value modified
    LaunchedEffect(isReady) {
        // Return if not ready
        if (!isReady) return@LaunchedEffect

        // The time passed since the last update
        var lastTime = 0L

        while (true) {
            // Called when a new frame is rendered (recomposition) and returns the time since the last recomposition
            withFrameNanos { time ->
                if (lastTime != 0L) {
                    // Converts the time to seconds
                    val deltaTime = (time - lastTime) / 1_000_000_000f
                    // Updates the viewmodel
                    gameViewModel.update(deltaTime, width, height)
                    // Updates the score
                    gameScoreViewModel.setCurrentScore(gameViewModel.Score)
                    // Updates the score text
                    scoreText = "${gameScoreViewModel.currentScore}"
                    // Updates the pause timed display
                    pauseTimer = gameViewModel.PauseTimer.roundToInt()

                    // Determines if the user has a new highscore
                    if (!hasShownHighScorePopup && gameScoreViewModel.currentScore > initialHighScore && initialHighScore >= 0){
                        hasShownHighScorePopup = true
                        showHighScorePopup = true
                    }

                    // Updates the things to be drawn on the canvas, forcing recomposition
                    thingsToDraw = gameViewModel.GetCurrentFrame(spriteSheet)
                }
                // Update the time from the previous frame
                lastTime = time
            }
        }
    }

    // If the showHighScorePopup value modified
    LaunchedEffect(showHighScorePopup) {
        // Remove the highscore popup after 2 seconds
        if (showHighScorePopup){
            delay(2000)
            showHighScorePopup = false
        }
    }

    // Once the screen is opened
    LaunchedEffect(Unit) {
        // Mark the game as ready after 2 seconds
        delay(2000)
        isReady = true
    }

    // If the IsReady value modified
    LaunchedEffect(isReady) {
        // If the game is not ready, update the display until it's ready
        if (!isReady) {
            while (!isReady){
                thingsToDraw = gameViewModel.GetCurrentFrame(spriteSheet)
                delay(16)
            }
        }
    }

    Box(modifier = Modifier.fillMaxSize()){
        // Canvas that renders the game
        Canvas(Modifier.fillMaxSize().pointerInput(Unit){
            detectTapGestures {
                if (isReady) {
                    gameViewModel.HandleScreenTap()
                    soundViewModel.playJumpSound()
                }
            }
        }) {
            // Render every provided thing to draw
            thingsToDraw.forEach { thing ->
                thing(this)
            }
        }

        Box(modifier = Modifier.align(Alignment.TopCenter).padding(top = 48.dp)) {
            // a black type-ish outline/shadow layer
            Text(text = scoreText, fontSize = 72.sp, fontWeight = FontWeight.Bold, color = Color.Black, modifier = Modifier.offset(x = 3.dp, y = 3.dp))
            Text(text = scoreText, fontSize = 72.sp, fontWeight = FontWeight.Bold, color = Color.Black, modifier = Modifier.offset(x = (-3).dp, y = 3.dp))
            Text(text = scoreText, fontSize = 72.sp, fontWeight = FontWeight.Bold, color = Color.Black, modifier = Modifier.offset(x = 3.dp, y = (-3).dp))
            Text(text = scoreText, fontSize = 72.sp, fontWeight = FontWeight.Bold, color = Color.Black, modifier = Modifier.offset(x = (-3).dp, y = (-3).dp))
            Text(text = scoreText, fontSize = 72.sp, fontWeight = FontWeight.Bold, color = Color.White)
        }

        // If the game is not ready, display the instruction and 'Get Ready' text
        if (!isReady){
            Column(modifier = Modifier.align(Alignment.Center), horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(24.dp)) {
                Canvas(modifier = Modifier.size(width = 184.dp, height = 42.dp)){
                    val sprite = Sprites.GET_READY
                    drawImage(image = spriteSheet, srcOffset = sprite.offset, srcSize = sprite.size, dstOffset = IntOffset(0,0), dstSize = IntSize(size.width.toInt(), size.height.toInt()))
                }
                Canvas(modifier = Modifier.size(width = 114.dp, height = 98.dp)) {
                    val sprite = Sprites.TAPTOPLAY
                    drawImage(image = spriteSheet, srcOffset = sprite.offset, srcSize = sprite.size, dstOffset = IntOffset(0,0), dstSize = IntSize(size.width.toInt(), size.height.toInt()))
                }
            }
        }

        // Highscore pop up (only should pop up once)
        AnimatedVisibility(visible = showHighScorePopup, enter = fadeIn(), exit = fadeOut(), modifier = Modifier.align(Alignment.TopCenter).padding(bottom = 100.dp)) {
           Card(shape = RoundedCornerShape(16.dp), colors = CardDefaults.cardColors(
               containerColor = Color(0xFFFFD700)
           ), elevation = CardDefaults.cardElevation(defaultElevation = 8.dp)){
                Row(modifier = Modifier.padding(horizontal = 24.dp, vertical = 16.dp), verticalAlignment = Alignment.CenterVertically){
                    Text(text = "", fontSize = 28.sp)
                    Text(text = " New High Score!", fontSize = 24.sp, fontWeight = FontWeight.Bold, color = Color(0xFF8B4513))
                }
           }
        }
    }

    Box(Modifier.fillMaxSize()) {
        IconButton (
            onClick = {
                // Navigate to settings
                gameViewModel.pause()
                nav.navigate(Routes.Pause)
            },
            modifier = Modifier.align(Alignment.TopEnd).padding(16.dp)
        ) {
            // Draws the pause button
            Canvas(modifier = Modifier.size(20.dp)) {
                drawImage(image = spriteSheet, srcOffset = Sprites.PAUSE.offset, srcSize = Sprites.PAUSE.size, dstOffset = IntOffset(0,0), dstSize =
                    IntSize(size.width.toInt(), size.height.toInt()))
            }
        }

        // If paused, show a countdown
        if (pauseTimer > 0) {
            Text(
                text = "${pauseTimer}",
                fontSize = 40.sp,
                fontWeight = FontWeight.Bold,
                color = Color.White,
                textAlign = TextAlign.Center,
                modifier = Modifier.align(Alignment.Center)
            )
        }
    }
}