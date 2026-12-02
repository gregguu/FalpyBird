package com.example.emptyactivity.screens
// Main Code: Greg
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import com.example.emptyactivity.R
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material3.Card
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.res.imageResource
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.IntSize
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.emptyactivity.LocalCoinsViewModel
import com.example.emptyactivity.LocalNavController
import com.example.emptyactivity.sprites.SpriteFactory
import com.example.emptyactivity.Routes
import com.example.emptyactivity.data.User
import com.example.emptyactivity.factories.AuthViewModelFactory
import com.example.emptyactivity.helpers.Sprites
import com.example.emptyactivity.items.CoinsWithViewModel
import com.example.emptyactivity.sealedClasses.BirdColor
import com.example.emptyactivity.sealedClasses.birdColorNameToBirdColor
import com.example.emptyactivity.sprites.SpriteFactory.renderBackgroundHorizontalFill
import com.example.emptyactivity.viewModels.AuthViewModel

/** Comment Assisted by ChatGPT
 * MainScreen
 * -------------------------
 * The game's title/home screen. Displays the animated "TAP TO START" prompt,
 * the currently selected bird skin, coin balance, settings button, and
 * navigation shortcuts to Leaderboard and Skin Library.
 *
 * Responsibilities:
 *  - Render the animated main menu background using the sprite sheet.
 *  - Display user-specific information:
 *        • Current logged-in user
 *        • Selected bird skin (preview sprite)
 *        • Coin balance (animated counter)
 *  - Provide simple navigation:
 *        • Tap anywhere → start the game
 *        • Settings button → settings screen
 *        • Leaderboard button → leaderboard screen
 *        • Library button → open skin library (only if user is logged in)
 *
 * Visual/Animation Features:
 *  - Uses `rememberInfiniteTransition()` + `animateFloat()` to generate a
 *    continuously looping value from 0°–360°, mapped to HSL hue → rainbow effect.
 *  - The rainbow hue is applied to four offset shadows behind the main title
 *    to create a glowing neon-style animated text.
 *
 * Architecture Notes:
 *  - AuthViewModel is provided using a custom factory, then used to read the
 *    current user and determine which skin to preview.
 *  - Coin balance is provided via CompositionLocal (LocalCoinsViewModel).
 *  - BirdColor and its sprite offsets are selected dynamically based on the
 *    user's saved skin setting.
 *  - SpriteFactory is used to draw background and sprite regions efficiently.
 *
 * User Interaction:
 *  - Full-screen tap navigates directly to the gameplay (Routes.Game).
 *  - Settings and footer navigation buttons are individually clickable, with
 *    disabled states where appropriate (e.g., Library disabled when not logged in).
 *
 * Overall:
 *  This composable is the visual and interactive entry point of the game—
 *  combining user account data, animation, navigation, and sprite rendering
 *  into a centralized “Start Menu” experience.
 */
@Composable
fun MainScreen(
    authViewModel: AuthViewModel = viewModel(factory= AuthViewModelFactory())
) {
    val nav = LocalNavController.current
    val spriteSheet = ImageBitmap.imageResource(R.drawable.flappybird) // to change into sprites class

    // Global coin viewmodel from CompositionLocal
    val coinsViewModel = LocalCoinsViewModel.current

    val currentUser: User = authViewModel.currentUser().collectAsState().value!!

    val currentBirdColor: BirdColor = birdColorNameToBirdColor(
        currentUser.currentSkin
    )

    Box(modifier = Modifier
        .fillMaxSize()
        // Clicking anywhere starts the game
        .clickable{ nav.navigate(Routes.Game)}
    ){
        Canvas(Modifier.fillMaxSize()){
            renderBackgroundHorizontalFill(spriteSheet = spriteSheet, sprite = SpriteFactory.BG_NIGHT)
        }

        // SETTINGS BUTTON (top-right)
        IconButton(onClick = {
            // Navigate to settings
            nav.navigate(Routes.Settings)
        },
            modifier = Modifier.align(Alignment.TopEnd).padding(16.dp)) {
            Icon(Icons.Default.Settings, contentDescription = "Settings")
        }

        Card(modifier = Modifier.align(Alignment.TopStart).padding(16.dp)){
            CoinsWithViewModel(coinsViewModel = coinsViewModel, animate = true, animationDuration = 800)
        }

        // BIRD SPRITE PREVIEW
        Box(modifier = Modifier
            .align(Alignment.CenterStart)
            .padding(start = 10.dp)
            .width(80.dp)
            .height(40.dp)){

            Canvas(Modifier.fillMaxSize()){
                val flappyBird = currentBirdColor.sprite1
                // dynamically selected skin
                drawImage(image = spriteSheet, srcOffset = flappyBird.offset, srcSize = flappyBird.size, dstOffset = IntOffset(0,0), dstSize = IntSize(size.width.toInt(), size.height.toInt()))
            }
        }

        // Infinite animation that cycles a float from 0f → 360f.
        // Used to animate the hue of the rainbow text.
        //
        // - rememberInfiniteTransition() creates an endless animation loop.
        // - animateFloat() produces a smoothly changing float value.
        // - initialValue to targetValue (0→360) maps perfectly to hue degrees on the HSL color wheel.
        // - tween() controls animation speed (1250ms) and smoothing (LinearEasing).
        //
        // The result is a rainbow color effect that continuously cycles.
        //
        // `label = "colorShift"` is only for debugging/inspection in Android Studio.
        // It makes the animation show up with a readable name in tools; it does not affect behavior.
        val infiniteTransition = rememberInfiniteTransition(label = "colorShift")
        val colorShift by infiniteTransition.animateFloat(
            initialValue = 0f,
            targetValue = 360f,
            animationSpec = infiniteRepeatable(animation = tween(durationMillis = 1250, easing = LinearEasing)),
            label = "colorShift"
        )
        
        val rainbowColor = Color.hsl(colorShift, 1f, 0.37f)
        // Center animated title ("TAP TO START")
        Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
            // 4 rainbow shadow offsets to create a glowing effect
            Text(
                text = "TAP TO START",
                style = TextStyle(
                    fontSize = 28.sp,
                    fontWeight = FontWeight.ExtraBold,
                    color = rainbowColor,
                    letterSpacing = 4.sp
                ), modifier = Modifier.offset(x = (-3).dp, y = (-3).dp)
            )
            Text(
                text = "TAP TO START",
                style = TextStyle(
                    fontSize = 28.sp,
                    fontWeight = FontWeight.ExtraBold,
                    color = rainbowColor,
                    letterSpacing = 4.sp
                ), modifier = Modifier.offset(x = 3.dp, y = (-3).dp)
            )
            Text(
                text = "TAP TO START",
                style = TextStyle(
                    fontSize = 28.sp,
                    fontWeight = FontWeight.ExtraBold,
                    color = rainbowColor,
                    letterSpacing = 4.sp
                ), modifier = Modifier.offset(x = (-3).dp, y = 3.dp)
            )
            Text(
                text = "TAP TO START",
                style = TextStyle(
                    fontSize = 28.sp,
                    fontWeight = FontWeight.ExtraBold,
                    color = rainbowColor,
                    letterSpacing = 4.sp
                ), modifier = Modifier.offset(x = 3.dp, y = 3.dp)
            )

            // Main centered white text on top
            Text(
                text = "TAP TO START",
                style = TextStyle(
                    fontSize = 28.sp,
                    fontWeight = FontWeight.ExtraBold,
                    color = Color.White,
                    letterSpacing = 4.sp
                )
            )
        }

        Row (horizontalArrangement = Arrangement.spacedBy(48.dp), modifier = Modifier.align(Alignment.BottomCenter).padding(bottom = 32.dp)) {
            Box(
                modifier = Modifier.size(80.dp, 45.dp).clickable(indication = null, interactionSource = remember { MutableInteractionSource() }
                ) { nav.navigate(Routes.Leaderboard) }) {
                Canvas(modifier = Modifier.fillMaxSize()){
                    val sprite = Sprites.LEADERBOARD
                    drawImage(image = spriteSheet, srcOffset = sprite.offset, srcSize = sprite.size, dstOffset = IntOffset(0,0), dstSize = IntSize(size.width.toInt(), size.height.toInt()))
                }
            }

            // If the user is not logged in, do not allow them to change their skin
            if (currentUser.email != "") {
                Box(
                    modifier = Modifier.size(64.dp).clickable(
                        indication = null,
                        interactionSource = remember { MutableInteractionSource() }
                    ) { nav.navigate(Routes.Library) }) {
                    Text(
                        text = "\uD83D\uDCD6",
                        fontSize = 48.sp,
                        modifier = Modifier.align(Alignment.Center)
                    )
                }
            }
        }
    }
}