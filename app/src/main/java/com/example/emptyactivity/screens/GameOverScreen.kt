package com.example.emptyactivity.screens
// Main Code: Greg
import android.content.res.Configuration
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Card
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.res.imageResource
import androidx.compose.ui.unit.dp
import com.example.emptyactivity.LocalCoinsViewModel
import com.example.emptyactivity.LocalGameScoreViewModel
import com.example.emptyactivity.LocalNavController
import com.example.emptyactivity.R
import com.example.emptyactivity.helpers.GameOverButtons
import com.example.emptyactivity.helpers.GameOverSprite
import com.example.emptyactivity.helpers.ScoreCard
import com.example.emptyactivity.helpers.Sprites
import com.example.emptyactivity.items.CoinsWithViewModel
import com.example.emptyactivity.sprites.SpriteFactory.renderBackgroundHorizontalFill
import kotlinx.coroutines.delay

/** Comment Assisted By ChatGPT
 * GameOverScreen
 * -------------------------
 * A full-screen composable that displays the Game Over UI, handles rewards,
 * updates score-related view models, and provides navigation back into the game.
 *
 * Responsibilities:
 *  - Render the animated Game Over interface with background, dim overlay,
 *    score card, medal display, coin count, and action buttons.
 *  - Apply a smooth "pop-in" scale animation when the screen appears.
 *  - Update the player's final score inside GameScoreViewModel.
 *  - Calculate and grant coin rewards based on performance (only once).
 *  - Adapt its layout depending on device orientation (portrait vs landscape).
 *
 * Key Behaviors:
 *  - Uses LaunchedEffect(Unit) to run entry animations, update score,
 *    and asynchronously award coins after slight delays.
 *  - Uses animateFloatAsState() to animate UI scale from 0.8 → 1.0.
 *  - Conditionally displays different medal sprites depending on score tier.
 *  - Renders a responsive layout:
 *        • Landscape → side-by-side (sprite/buttons left, score card right)
 *        • Portrait  → vertically stacked arrangement
 *
 * ViewModels Used:
 *  - LocalGameScoreViewModel → stores current & high scores.
 *  - LocalCoinsViewModel → manages coin balance and reward increments.
 *
 * Parameters:
 *  @param score An optional final score passed in from the game scene.
 *               If non-zero, it overrides the GameScoreViewModel’s stored score.
 *
 * Related Helpers:
 *  - GameOverSprite      → displays “Game Over” banner.
 *  - GameOverButtons     → shows retry, home, etc.
 *  - ScoreCard           → displays score, high score, medal, and coin reward.
 *  - CoinsWithViewModel  → animated coin counter UI.
 *
 * Overall:
 *  This composable acts as the transition point between gameplay and UI interaction
 *  after a run ends, providing feedback, rewards, and navigation options.
 */

@Composable
fun GameOverScreen(score: Int = 0){
    val nav = LocalNavController.current
    val coinsViewModel = LocalCoinsViewModel.current
    val gameScoreViewModel = LocalGameScoreViewModel.current

    // Main sprite sheet for background, icons, etc.
    val spriteSheet = ImageBitmap.imageResource(R.drawable.flappybird)

    // Controls when the content should "pop in" with a scale animation
    var showContent by remember { mutableStateOf(false) }

    // Ensures coins are rewarded only once
    var coinsRewarded by remember { mutableStateOf(false) }

    // Coin reward is calculated based on the current score at the time of composition
    val coinsReward = remember(gameScoreViewModel.currentScore){
        calculateCoinReward(gameScoreViewModel.currentScore)
    }

    // Decide which medal sprite (if any) to show depending on score
    val medalSprite = when {
        gameScoreViewModel.currentScore >= 100 -> Sprites.PLATINUM_COIN
        gameScoreViewModel.currentScore >= 40 -> Sprites.GOLD_COIN
        gameScoreViewModel.currentScore >= 20 -> Sprites.SILVER_COIN
        gameScoreViewModel.currentScore >= 10 -> Sprites.BRONZE_COIN
        else -> null
    }

    // Check orientation for responsive layout
    val configuration = LocalConfiguration.current
    val isLandscape = configuration.orientation == Configuration.ORIENTATION_LANDSCAPE

    /**
     * Side-effects that run once when we enter the Game Over screen:
     * - Slight delay before showing content (for a smoother feel).
     * - Set the final score inside the GameScoreViewModel.
     * - Reward coins once, after another short delay.
     */
    LaunchedEffect(Unit) {
        // Small pause then scale-in content
        delay(100)
        showContent = true

        // Update the score in the view model if provided
        if (score > 0){
            gameScoreViewModel.setCurrentScore(score)
        }

        // After another delay, reward coins once
        delay(100)
        if (!coinsRewarded && coinsReward > 0){
            coinsViewModel.addCoins(coinsReward)
            coinsRewarded = true
        }
    }

    // Scale animation used for a subtle "pop-in" of the Game Over UI
    val scale by animateFloatAsState(
        targetValue = if (showContent) 1f else 0.8f,
        animationSpec = tween(300),
        label = "scale"
    )

    Box(modifier = Modifier.fillMaxSize()){
        // Background
        Canvas(Modifier.fillMaxSize()){
            renderBackgroundHorizontalFill(spriteSheet = spriteSheet, sprite = Sprites.BG_NIGHT)
        }

        // Dark overlay to focus attention on the Game Over UI
        Box(modifier = Modifier.fillMaxSize().background(Color.Black.copy(alpha = 0.25f)))

        // Display coins in the top corner with animation!
        Card(modifier = Modifier.align(Alignment.TopStart).padding(16.dp)){
            CoinsWithViewModel(coinsViewModel = coinsViewModel, animate = true, animationDuration = 800)
        }

        // Layout depends on orientation: row in landscape, column in portrait
        if (isLandscape){
            Row(modifier = Modifier.fillMaxSize().padding(horizontal = 32.dp, vertical = 8.dp).scale(scale), horizontalArrangement = Arrangement.Center, verticalAlignment = Alignment.CenterVertically){
                // Left side: Game Over banner + buttons
                Column(horizontalAlignment = Alignment.CenterHorizontally, modifier = Modifier.weight(1f)){
                    GameOverSprite(spriteSheet, isLandscape)
                    Spacer(modifier = Modifier.height(16.dp))
                    GameOverButtons(nav, gameScoreViewModel, isLandscape)
                }
                // Right side: score card with medal and coin reward
                ScoreCard(spriteSheet, gameScoreViewModel.currentScore, gameScoreViewModel.highScore, medalSprite, coinsReward, isLandscape)
            }
        } else {
            // Portrait layout: stacked vertically
            Column(modifier = Modifier.fillMaxSize().padding(vertical = 32.dp).scale(scale), horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.SpaceBetween) {
                GameOverSprite(spriteSheet, isLandscape)
                ScoreCard(spriteSheet,gameScoreViewModel.currentScore, gameScoreViewModel.highScore, medalSprite, coinsReward, isLandscape)
                GameOverButtons(nav, gameScoreViewModel, isLandscape)
          }
        }
    }
}

/**
 * Calculates how many coins to reward based on the player's score.
 *
 * Reward tiers:
 * - 100+  →  score * 3
 * - 35–99 →  score * 2
 * - 14–34 →  score * 1.25 (rounded to int)
 * - 5–14 →  score
 * - < 5  →  0 coins
 *
 * Result is clamped to be at least 0.
 */
private fun calculateCoinReward(score: Int): Int {
    return when {
        score >= 100 -> score * 3
        score >= 35 -> score * 2
        score >= 14 -> (score * 1.5).toInt()
        score >= 5 -> score
        else -> 0
    }.coerceAtLeast(0)
}