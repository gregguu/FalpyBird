package com.example.emptyactivity.gameplay
// Main Code: Greg & Vlad
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.lifecycle.ViewModel
import com.example.emptyactivity.entities.Bird
import com.example.emptyactivity.entities.Pipe
import com.example.emptyactivity.helpers.Location
import com.example.emptyactivity.helpers.Sprites
import com.example.emptyactivity.sealedClasses.BirdColor
import com.example.emptyactivity.sealedClasses.birdColorNameToBirdColor
import com.example.emptyactivity.sprites.SpriteFactory
import com.example.emptyactivity.sprites.SpriteFactory.renderBackgroundHorizontalFill
import com.example.emptyactivity.sprites.SpriteFactory.renderGroundFill
import kotlin.collections.plusAssign

/**
 * The viewmodel with most of the logic for the gameplay.
 * Stores and processes all the pipes and the bird, along with collisions, things going out of bounds and the screen rotating.
 * Can be paused using the appropriate function, and also reset, restarting the game.
 */
class GameViewModel: ViewModel() {
    // The list of pipes that are currently existing
    private var _pipes: MutableList<Pipe> = mutableListOf()
    // The player bird
    private var _bird: Bird = Bird(Location(0f, 0f))

    // The time delay between the creation of new pipe sets
    var CurrentPipeSpawnDelay: Float = 2f
    // The speed at which the pipes go from right to left
    var CurrentPipeSpeed: Int = 350
    // The current time left before the next pipe needs to be created
    private var _pipeSpawnDelay: Float = 0f

    // Is the game over? (Bird hit pipe, etc.)
    private var _isGameOver: Boolean = false

    // The score for the current game (number of pipes successfully passed/avoided)
    private var _score: Int = 0
    val Score: Int
        get() = _score


    // Horizontal scroll offset for the ground sprite.
    // This gets more and more negative over time so the ground appears
    // to move to the left, matching the pipe movement speed.
    private var _groundOffset: Float = 0f
    // Is the bird falling down?
    private var _isFalling: Boolean = false

    // How much time is left before the game should resume (it's for the countdown after returning back to the game after pausing)
    private var _pauseTimer: Float = 0f
    val PauseTimer: Float
        get() = _pauseTimer
    // The function to call when the game is over
    var onGameOver: ((score: Int) -> Unit)? = null

    /**
     * Update the logic of the game.
     *
     * @param dt float representing the time passed since the last update. 1.0 = 1 second
     * @param screenX Width of the screen, changes with orientation
     * @param screenY Height of the screen, changes with orientation
     */
    fun update(dt: Float, screenX: Int, screenY: Int) {
        // If the game is not paused
        if (_pauseTimer <= 0f) {
            // If the bird is falling, push it down
            if (_isFalling) {
                _bird.velocity += 3000f * dt
                _bird.update(dt)
            } else if (!_isGameOver) {
                _bird.update(dt)

            }

            // If the bird is not falling
            if (!_isFalling) {
                // Move each pipe, and if the bird passed it, add to the score and mark it as passed
                _pipes.forEach { pipe ->
                    pipe.SCALE = (screenY / 300).toInt()
                    pipe.update(dt, screenWidth = screenX, screenHeight = screenY)

                    if (pipe.RightSideBorderX < _bird.location.x && !pipe.Passed) {
                        _score += 1
                        pipe.Passed = true
                    }
                }

                // Remove all the pipes that went off the left side of the screen
                _pipes = _pipes.filter { pipe ->
                    !pipe.Remove
                }.toMutableList()

                // If the timer to spawn the new pipe reaches zero, spawn a pipe and reset the timer
                if (_pipeSpawnDelay <= 0f) {
                    _pipes.add(
                        Pipe(
                            speed = CurrentPipeSpeed,
                            screenWidth = screenX,
                            screenHeight = screenY
                        )
                    )
                    _pipeSpawnDelay = CurrentPipeSpawnDelay
                }

                // Decrement the pipe creation timer
                _pipeSpawnDelay -= dt
                // Move the ground to the left at the same speed as the pipes
                _groundOffset -= CurrentPipeSpeed * dt
            }

            CheckBirdCollision()
            CheckIfBirdOutOfBounds(screenY)
            CheckIfBirdHitsTheGround(screenX, screenY)
        } else {
            // Decrement pause timer if paused
            _pauseTimer -= dt
        }
    }

    /**
     * If the bird is not initialized (incorrect x value, which doesn't change), initialize it
     *
     * @param screenX Width of the screen, changes with orientation
     * @param screenY Height of the screen, changes with orientation
     * @param birdColor The color of the bird
     */
    fun initializeBird(screenX: Int, screenY: Int, birdColor: BirdColor){
        if (_bird.location.x != 200f){
            _bird = Bird(Location(
                200f,
                (screenY / 2).toFloat()),
                gravity = 1200f,
                jumpVelocity = -10650f,
                birdColor = birdColor
            )
        }
    }

    /**
     * Get the current things to be rendered by the canvas. Returns a list
     *
     * @param spriteSheet The spritesheet (image) to be used to get what to draw
     */
    fun GetCurrentFrame(spriteSheet: ImageBitmap): List<DrawScope.() -> Unit> {
        // Create a new list of functions that draw stuff
        val output = mutableListOf<DrawScope.() -> Unit>()

        // Add the background
        output.add { renderBackgroundHorizontalFill(spriteSheet = spriteSheet, sprite = SpriteFactory.BG_NIGHT, UseGround = false) }
        // Add the bird.
        _bird.render(spriteSheet).forEach { thing ->
            output += thing
        }
        // Add the pipes
        _pipes.forEach { pipe ->
            output += pipe.render(spriteSheet)
        }
        // Add the ground
        output.add { renderGroundFill(spriteSheet = spriteSheet, sprite = Sprites.FLOOR, offset = _groundOffset) }

        return output
    }

    /**
     * Function called when the screen is tapped. Makes the bird jump, if possible
     */
    fun HandleScreenTap() {
        if (!_isGameOver &&  !_isFalling) {
            _bird.jump()
        }
    }

    /**
     * Check if the bird collides with any of the pipes.
     */
    fun CheckBirdCollision() {
        if (_isGameOver || _isFalling) return
        _pipes.forEach { pipe ->
            if (pipe.CheckIfCollides(_bird.hitbox)) {
                _isFalling = true
                _bird.isDead = true
                _bird.velocity = 0f
            }
        }
    }

    /**
     * Check if the bird is off-screen
     */
    fun CheckIfBirdOutOfBounds(screenHeight: Int) {
        if (_isGameOver) return
        if (_bird.hitbox.y < 0) {
            _isGameOver = true
            onGameOver?.invoke(_score)
        }
    }

    /**
     * Check if the bird is colliding with the ground
     */
    fun CheckIfBirdHitsTheGround(screenWidth: Int, screenHeight: Int){
        if  (_isGameOver && !_isFalling) return

        val isLandscape = screenWidth > screenHeight
        val groundHeight = if (isLandscape) {
            screenHeight * 0.12f
        } else {
            screenHeight * 0.2f
        }

        val groundY =  screenHeight - groundHeight
        if (_bird.hitbox.y + _bird.hitbox.height >= groundY){
            _bird.location.y = groundY - _bird.hitbox.height - _bird.hitbox.offsetY
            _bird.velocity = 0f
            _bird.isDead = true
            _isFalling = false
            _isGameOver = true
            onGameOver?.invoke(_score)
        }
    }

    /**
     * Reset the game variables to start a new game, if it's over
     */
    fun resetGame(){
        if (_isGameOver) {
            _bird = Bird(Location(0f, 0f))
            _bird.isDead = false
            _pipes.clear()
            _pipeSpawnDelay = 2f
            _groundOffset = 0f
            _isGameOver = false
            _isFalling = false
            _score = 0
            _pauseTimer = 0f
        }
    }

    /**
     * Pause the game by setting the pause timer to ~3 seconds
     */
    fun pause() {
        _pauseTimer = 3f
    }
        
}