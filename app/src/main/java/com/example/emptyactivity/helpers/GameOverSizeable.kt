package com.example.emptyactivity.helpers
// Main Code: Greg
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.IntSize
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavHostController
import com.example.emptyactivity.Routes
import com.example.emptyactivity.gameplay.viewmodels.GameScoreViewModel
import com.example.emptyactivity.sprites.Sprite

/** Comment Assisted by ChatrGpt
 * Draws the "GAME OVER" banner using the sprite sheet.
 *
 * The banner is taken from a fixed region inside the sprite sheet (Sprites.GAME_OVER)
 * and scaled to fit a small Canvas whose size depends on orientation:
 *
 *  • Portrait → wider and taller (192×42 dp)
 *  • Landscape → more compact (144×32 dp)
 *
 * Only the specific "GAME OVER" sprite segment is rendered. The function simply
 * crops that region and draws it stretched to fill the entire canvas area.
 *
 * @param spriteSheet The full game sprite sheet containing all UI assets.
 * @param isLandscape Whether the device is currently in landscape orientation.
 */
@Composable
fun GameOverSprite(spriteSheet: ImageBitmap, isLandscape: Boolean){
    // Canvas size changes depending on orientation
    val width = if (isLandscape) 144.dp else 192.dp
    val height = if (isLandscape) 32.dp else 42.dp

    Canvas(modifier = Modifier.size(width = width, height = height)){
        val sprite = Sprites.GAME_OVER
        // Draw only the "GAME OVER" region from the sprite sheet, stretched to fill the whole canvas.
        drawImage(image = spriteSheet, srcOffset = sprite.offset, srcSize = sprite.size, dstOffset = IntOffset(0,0), dstSize = IntSize(size.width.toInt(), size.height.toInt()))
    }
}

/**
 * Renders the "Home" and "Retry" buttons for the game over screen.
 *
 * - Home: navigates back to the main menu.
 * - Retry: resets the score and restarts the game.
 *
 * @param nav Navigation controller used for screen transitions.
 * @param gameScoreViewModel ViewModel holding the current game score.
 * @param isLandscape Whether the screen is in landscape mode.
 */
@Composable
fun GameOverButtons(nav: NavHostController, gameScoreViewModel: GameScoreViewModel, isLandscape: Boolean){
    // Button and icon sizes adapt to orientation
    val buttonSize = if (isLandscape) 48.dp else 64.dp
    val iconSize = if (isLandscape) 24.dp else 32.dp

    Row(horizontalArrangement = Arrangement.spacedBy(24.dp)){
        // HOME button – goes back to Main menu and clears back stack up to Main
        IconButton(onClick = { nav.navigate(Routes.Main) { popUpTo(Routes.Main) { inclusive = true } } }, modifier = Modifier.size(buttonSize).clip(
            RoundedCornerShape(12.dp)).background(Color(0xFF8B4513))){
                Icon(Icons.Default.Home, "Home", tint = Color.White, modifier = Modifier.size(iconSize))
        }
        // RETRY button – reset the score and navigate back to the Game screen
        IconButton( onClick = {
            gameScoreViewModel.resetScore()
            nav.navigate(Routes.Game) { popUpTo(Routes.Game) {inclusive = true} }
        }, modifier = Modifier.size(buttonSize).clip(RoundedCornerShape(12.dp)).background(Color(0xFF8B4513))) {
            Icon(Icons.Default.Refresh, "Retry", tint = Color.White, modifier = Modifier.size(iconSize))
        }
    }
}

/**
 * Score card shown on the Game Over screen.
 *
 * It can show:
 * - A medal sprite (if the player earned one)
 * - Current score
 * - Best (high) score
 * - Coin reward
 *
 * All dimensions and font sizes adapt depending on orientation.
 *
 * @param spriteSheet The sprite sheet used to draw the medal.
 * @param currentScore The score from the recent run.
 * @param highScore The best score achieved so far.
 * @param medalSprite Optional medal sprite earned based on performance.
 * @param coinsReward Coins awarded for this run.
 * @param isLandscape True if the screen is in landscape mode.
 */
@Composable
fun ScoreCard(spriteSheet: ImageBitmap, currentScore: Int, highScore: Int, medalSprite: Sprite?, coinsReward: Int, isLandscape: Boolean){
    // All UI sizing scales based on orientation so it feels balanced in both layouts
    val padding = if (isLandscape) 16.dp else 24.dp
    val scoreFontSize = if (isLandscape) 32.sp else 48.sp
    val bestFontSize = if (isLandscape) 24.sp else 32.sp
    val labelFontSize = if (isLandscape) 10.sp else 14.sp
    val coinFontSize = if (isLandscape) 16.sp else 22.sp
    val dividerWidth = if (isLandscape) 80.dp else 120.dp

    // Outer card: shadow + rounded corners + brown gradient border
    Box(modifier = Modifier.shadow(if (isLandscape) 8.dp else 12.dp,RoundedCornerShape(if (isLandscape) 12.dp else 16.dp))
        .clip(RoundedCornerShape(if (isLandscape) 12.dp else 16.dp)).background(Brush.verticalGradient(listOf(Color(0xFFDEB887), Color(0xFFD2691E))))
        .padding(if (isLandscape) 3.dp else 4.dp)){
        // Inner card: cream-colored panel that actually holds the content
        Column(modifier = Modifier.clip(RoundedCornerShape(if (isLandscape) 10.dp else 12.dp)).background(Color(0xFFFFF8DC))
            .padding(padding), horizontalAlignment = Alignment.CenterHorizontally) {

            // If there is a medal, draw it at the top of the score card
            if (medalSprite != null){
                val medalSize = if (isLandscape) 44.dp else 66.dp
                Canvas(modifier = Modifier.size(medalSize)) {
                    drawImage(image = spriteSheet, srcOffset = medalSprite.offset, srcSize = medalSprite.size, dstOffset = IntOffset(0,0), dstSize =
                        IntSize(size.width.toInt(), size.height.toInt()))
                }
                Spacer(modifier = Modifier.height(if (isLandscape) 4.dp else 8.dp))
            }

            // "SCORE" label
            Text(text = "SCORE", fontSize = labelFontSize, fontWeight = FontWeight.Medium, color = Color(0xFF8B4513))
            // Current score value
            Text(text = "$currentScore", fontSize = scoreFontSize, fontWeight = FontWeight.Bold, color = Color(0xFF8B4513))
            Spacer(modifier = Modifier.height(if (isLandscape) 6.dp else 12.dp))
            // Divider line
            Box(modifier = Modifier.width(dividerWidth).height(2.dp).background(Color(0xFFD2B48C)))
            Spacer(modifier = Modifier.height(if (isLandscape) 6.dp else 12.dp))
            // "BEST" label
            Text(text = "BEST", fontSize = labelFontSize, fontWeight = FontWeight.Medium, color = Color(0xFF8B4513))
            // Best (high score) value
            Text(text = "$highScore",  fontSize = bestFontSize, fontWeight = FontWeight.Bold, color = Color(0xFFDAA520))
            Spacer(modifier = Modifier.height(if (isLandscape) 6.dp else 12.dp))
            // Coin reward text
            Text(text = "+$coinsReward", fontSize = coinFontSize, fontWeight = FontWeight.Bold, color = Color(0xFFFFD700))
        }
    }
}