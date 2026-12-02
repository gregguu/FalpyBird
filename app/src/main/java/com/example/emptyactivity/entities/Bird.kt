package com.example.emptyactivity.entities
// Main Code: Greg

import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.rotate
import com.example.emptyactivity.helpers.Hitbox
import com.example.emptyactivity.helpers.Location
import com.example.emptyactivity.helpers.Sprites
import com.example.emptyactivity.sealedClasses.BirdColor
import com.example.emptyactivity.sprites.SpriteFactory
import com.example.emptyactivity.sprites.SpriteFactory.renderSpriteWithState

data class Bird(
    val location: Location,
    var velocity: Float = 0f,
    val scale: Float = 8.0f,
    var gravity: Float = 0.0015f,
    val jumpVelocity: Float = -0.85f,
    var isDead: Boolean = false,
    val birdColor: BirdColor = BirdColor.Red,
    val animationState: SpriteFactory.AnimationState = SpriteFactory.AnimationState(
        frames = listOf(
            birdColor.sprite1,
            birdColor.sprite2,
            birdColor.sprite3
        ),
        frameDuration = 100
    ),
    val isGambleBird: Boolean = false
) {

    // Base sprite dimensions as drawn on screen (after scaling)
    private val spriteWidth: Float get() = Sprites.FLAPPYBIRD.size.width * scale - 35
    private val spriteHeight: Float get() = Sprites.FLAPPYBIRD.size.height * scale


    // Hitbox padding used to shrink the collision box for fairness
    private val hitboxPaddingX: Float = 20f
    private val hitboxPaddingY: Float = -6.25f

    // Calculate hitbox dimensions
    private val hitboxWidth: Float get() = spriteWidth - (hitboxPaddingX * 2)
    private val hitboxHeight: Float get() = spriteHeight - (hitboxPaddingY * 2)

    // Create hitbox centered on the sprite using offsets
    val hitbox: Hitbox = Hitbox(
        location = location,
        width = hitboxWidth,
        height = hitboxHeight,
        offsetX = hitboxPaddingX,
        offsetY = hitboxPaddingY
    )

    /**
     * Computes the bird's rotation in degrees based on velocity.
     *
     * - Gamble Bird → no rotation (moves sideways)
     * - Dead → instantly points downward (90°)
     * - Alive → tilt up/down based on vertical speed
     *
     * The rotation is clamped between -25° (going up fast) and +25° (falling).
     */
    val rotation: Float get() {
        if (isGambleBird) {
            return 0f
        }

        if (isDead){
            return 90f // Straight down when dead
        }
        val maxRotation = 25f
        val velocityRange = 1.5f
        // Map velocity to rotation angle
        return (velocity / velocityRange * maxRotation).coerceIn(-maxRotation, maxRotation)
    }

    /**
     * Updates physics and animation.
     *
     * @param deltaTime Time factor used for frame-independent movement.
     *
     * Handles:
     * - Gravity
     * - Clamped velocity (different rules for gamble bird)
     * - Movement (vertical normally, horizontal for gamble bird)
     * - Frame animation update
     */
    fun update(deltaTime: Float) {
        velocity += gravity * deltaTime

        // Limit maximum speed (Coercein -> range of float)
        velocity = velocity.coerceIn(
            if (isGambleBird) 0f else -900f,
            950f
        )

        // Calculate how far the bird moves this frame
        val amountToAdd: Float = velocity * deltaTime

        location.update(
            addX = if (isGambleBird) amountToAdd else 0f,
            addY = if (!isGambleBird) amountToAdd else 0f
        )

        // Advance animation frames
        animationState.updateFrame(currentTime = System.currentTimeMillis())
    }

    /**
     * Applies an instant upward velocity, making the bird jump.
     */
    fun jump(){
        velocity = jumpVelocity
    }

    /**
     * Prepares a list of drawing operations used by Compose's DrawScope.
     *
     * Rendering happens in 2 steps:
     * 1. Apply rotation around the bird’s center
     * 2. Draw the correct animation frame based on current state
     *
     * If debugMode is enabled, an outline of the hitbox is drawn as well.
     *
     * @return List of drawing commands to be executed in the rendering pipeline.
     */
    fun render(spriteSheet: ImageBitmap, debugMode: Boolean = false): List<DrawScope.() -> Unit> {
        val spriteWidth = Sprites.FLAPPYBIRD.size.width * scale
        val spriteHeight = Sprites.FLAPPYBIRD.size.height * scale

        // Main rotated sprite rendering
        val output: MutableList<DrawScope.() -> Unit> = mutableListOf()

        output.add {
            rotate(
                degrees = rotation,
                pivot = Offset(
                    x = location.x + spriteWidth / 2,
                    y = location.y + spriteHeight / 2
                )
            ) {
                renderSpriteWithState(
                    spriteSheet = spriteSheet,
                    animationState = animationState,
                    x = location.x,
                    y = location.y,
                    scale = scale
                )
            }
        }

        // Optional hitbox debug drawing
        if (debugMode){
            output.add {
                with(hitbox) {
                    renderDebug()
                }
            }
        }

        return output
    }
}