package com.example.emptyactivity.helpers
// Main Code: Greg
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke

/** Comments Assisted by ChatGPT and revised
 * Represents a rectangular hitbox used for collision detection.
 *
 * @param location The base position of the object this hitbox is attached to.
 * @param width The width of the hitbox.
 * @param height The height of the hitbox.
 * @param offsetX Extra offset applied horizontally (useful when the hitbox
 *                doesn't match the sprite's exact bounds).
 * @param offsetY Extra offset applied vertically.
 */
data class Hitbox(val location: Location, var width: Float, var height: Float, val offsetX: Float = 0f, val offsetY: Float = 0f) {
    /** The actual rendered X position of the hitbox (location + offset). */
    val x: Float get() = location.x + offsetX

    /** The actual rendered Y position of the hitbox (location + offset). */
    val y: Float get() = location.y + offsetY

    /**
     * Checks if this hitbox intersects with another hitbox.
     * This uses standard AABB (Axis-Aligned Bounding Box) collision logic.
     *
     * @param other The hitbox to check against.
     * @return true if the rectangles overlap; false otherwise.
     */
    fun intersects(other:  Hitbox): Boolean {
        return x < other.x + other.width && x + width > other.x && y < other.y + other.height && y + height > other.y
    }

    /**
     * Renders a red rectangle for debugging hitbox positions.
     *
     * Call this inside a Canvas drawScope if you want to visually
     * inspect hitbox alignment during development.
     */
    fun DrawScope.renderDebug(){
        drawRect(color = Color.Red, topLeft = Offset(x,y), size = Size(width, height),  style = Stroke(width = 2f)) // Thin outlined rectangle
    }
}