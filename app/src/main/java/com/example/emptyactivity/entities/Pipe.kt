package com.example.emptyactivity.entities

import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.drawscope.DrawScope
import com.example.emptyactivity.helpers.Hitbox
import com.example.emptyactivity.helpers.Location
import com.example.emptyactivity.sprites.SpriteFactory
import com.example.emptyactivity.sprites.SpriteFactory.renderSpriteWithoutState

/**
 * A pipe object. Effectively two pipes, one on top of another, with a gap between them, going from the right to left of the screen at a given speed.
 * Has two hitboxes for checking collisions.
 */
class Pipe {
    private var _location: Location = Location(0f, 0f)
    // How much is the middle point of the gap between the two pipes offset from the vertical middle of the screen.
    private var _yOffset: Int = 0;
    // The gap between the top and bottom pipe (they're part of this object anyways)
    private var _gap: Int = 0
    // Speed at which the pipe goes from the right to the left edge of the screen
    private var _speed: Int = 0
    // The hitbox of the top pipe
    private var _topHitbox: Hitbox = Hitbox(_location, 0f, 0f)
    // The hitbox of the bottom pipe
    private var _bottomHitbox: Hitbox = Hitbox(_location, 0f, 0f)

    // Should the pipe be removed (is it out of bounds?)
    var Remove: Boolean = false
    // Did the bird pass the pipe (should points be awarded, or were they awarded already?)
    var Passed: Boolean = false
    var RightSideBorderX: Float = 0f

    // Scale up the pipes (sprites) by this much
    public var SCALE: Int = 9

    /**
     * Creates a new pipe set with the provided parameters
     *
     * @param speed The speed at which the pipe set will travel from left to right
     * @param screenWidth The width of the screen, changes with orientation
     * @param screenHeight The height of the screen, changes with orientation
     */
    constructor(speed: Int, screenWidth: Int, screenHeight: Int) {
        // Largest and smallest values for the screen dimensions
        val smallestDimension: Int = if (screenWidth > screenHeight) screenHeight else screenWidth;
        val largestDimension: Int = if (screenWidth > screenHeight) screenWidth else screenHeight;

        // Give the pipes a random offset from the vertical middle of the screen
        _yOffset = (-200..200).random();
        // Spawn the pipe at the edge of the landscape width, that way if the pipe is created in portrait mode and the screen is rotated, it won't end up being awkwardly moved.
        // The y is the middle between the pipes, set it to the screen middle with the offset
        _location.setPosition(largestDimension.toFloat(), ((screenHeight / 2) + _yOffset).toFloat());

        // Calculate the vertical gap between the 2 pipes
        _gap = smallestDimension / 2;
        _speed = speed;

        // the y of the top pipe
        val topY = (_location.y - (_gap / 2)) - (SpriteFactory.PIPE_GREEN_TOP.size.height * SCALE)
        val x = _location.x - (SpriteFactory.PIPE_GREEN_TOP.size.width / 2)
        val topLocation = Location(x, topY)
        // the y of the bottom pipe
        val bottomY = _location.y + (_gap / 2)
        val bottomLocation = Location(x, bottomY)
        // the width and height of both pipes
        val width = SpriteFactory.PIPE_GREEN_TOP.size.width * SCALE
        val height = SpriteFactory.PIPE_GREEN_TOP.size.height * SCALE

        // Create the hitboxes for the 2 pipes
        _topHitbox = Hitbox(topLocation, width.toFloat(), height.toFloat())
        _bottomHitbox = Hitbox(bottomLocation, width.toFloat(), height.toFloat())
    }

    /**
     * Updates the pipe set, moving it and it's hitbox
     *
     * @param dt float representing the time passed since the last update. 1.0 = 1 second
     * @param screenWidth The width of the screen, changes with orientation
     * @param screenHeight The height of the screen, changes with orientation
     */
    fun update(dt: Float, screenWidth: Int, screenHeight: Int) {
        // Moves the pipes from right to left
        _location.update(-(_speed.toFloat() * dt), 0f)

        // Updates the y of the pipe using the screen height (in case the screen rotated)
        _location.y = ((screenHeight / 2) + _yOffset).toFloat();

        // Updates the y of the top and bottom pipe, along with dimensions
        val topY = (_location.y - (_gap / 2)) - (SpriteFactory.PIPE_GREEN_TOP.size.height * SCALE)
        val x = _location.x - (SpriteFactory.PIPE_GREEN_TOP.size.width / 2)
        val topLocation = Location(x, topY)
        val bottomY = _location.y + (_gap / 2)
        val bottomLocation = Location(x, bottomY)
        val width = SpriteFactory.PIPE_GREEN_TOP.size.width * SCALE
        val height = SpriteFactory.PIPE_GREEN_TOP.size.height * SCALE

        RightSideBorderX = _location.x + width

        // Updates the hitboxes
        _topHitbox = Hitbox(topLocation, width.toFloat(), height.toFloat())
        _bottomHitbox = Hitbox(bottomLocation, width.toFloat(), height.toFloat())

        val largestDimension: Int = if (screenWidth > screenHeight) screenWidth else screenHeight;

        // Checks if the pipes need to be removed.
        CheckIfOffScreen(largestDimension, screenWidth)
    }

    /**
     * Returns a list of pipe renders (the two pipes and their hitboxes)
     *
     * @param spriteSheet The spritesheet to be used to get the images
     * @param debugMode Should the hitboxes be rendered?
     */
    fun render(spriteSheet: ImageBitmap, debugMode: Boolean = false): List<DrawScope.() -> Unit> {
        val topY = (_location.y - (_gap / 2)) - (SpriteFactory.PIPE_GREEN_TOP.size.height * SCALE)
        val bottomY = _location.y + (_gap / 2)

        val x = _location.x - (SpriteFactory.PIPE_GREEN_TOP.size.width / 2)

        // returns a list of things to draw, being the 2 pipes and (optionally) their hitboxes
        return listOf() {
            renderSpriteWithoutState(spriteSheet, SpriteFactory.PIPE_GREEN_TOP, x.toInt(), topY.toInt(), SCALE)
            renderSpriteWithoutState(spriteSheet, SpriteFactory.PIPE_GREEN_BOTTOM, x.toInt(), bottomY.toInt(), SCALE)
            if (debugMode) {
                with (_topHitbox) {
                    renderDebug()
                }
                with(_bottomHitbox) {
                    renderDebug()
                }
            }
        }
    }

    /**
     * Check if the pipes are out of bounds (on the left side).
     */
    fun CheckIfOffScreen(largestDimension: Int, currentScreenWidth: Int) {

        if (_topHitbox.x + _topHitbox.width < 0 && _bottomHitbox.x + _bottomHitbox.width < 0) {
            Remove = true
        }
    }

    /**
     * Check if something collides with the pipes (like the bird)
     */
    fun CheckIfCollides(hitbox: Hitbox): Boolean {
        return _topHitbox.intersects(hitbox) || _bottomHitbox.intersects((hitbox))
    }
}