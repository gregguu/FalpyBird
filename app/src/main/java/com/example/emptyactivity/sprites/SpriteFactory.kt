package com.example.emptyactivity.sprites
// Main Code: Greg
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.painter.BitmapPainter
import androidx.compose.ui.graphics.painter.Painter
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.IntSize
import com.example.emptyactivity.helpers.Sprites
import kotlin.math.roundToInt

data class Sprite(val offset: IntOffset, val size: IntSize)

data class RenderInfo(val sourceOffset: IntOffset, val sourceSize: IntSize, val drawOffset: IntOffset, val drawSize: IntSize)

object SpriteFactory {
//    val BG_DAY = Sprite(IntOffset(0, 0), IntSize(165, 250))
//    val BG_NIGHT = Sprite(IntOffset(145,0), IntSize(165,250))
    private const val BG_W = 144
    private const val BG_H = 256
    private const val DAY_X = 0
    private const val NIGHT_X = 146

    val BG_DAY = Sprite(IntOffset(DAY_X + 1, 1), IntSize(BG_W - 2, BG_H - 2))
    val BG_NIGHT = Sprite(IntOffset(NIGHT_X + 1,1), IntSize(BG_W - 2,BG_H - 2))

    val FLAPPYBIRD = Sprite(IntOffset(110,380), IntSize(25, 13))
    val FLAPPYBIRD2 = Sprite(IntOffset(110,405), IntSize(25, 13))
    val FLAPPYBIRD3 = Sprite(IntOffset(110,425), IntSize(25, 13))

    val PIPE_GREEN_TOP = Sprite(IntOffset(56, 323), IntSize(26, 160))
    val PIPE_GREEN_BOTTOM = Sprite(IntOffset(84, 323), IntSize(26, 160))

    fun getBackgroundFillRender(sprite: Sprite, canvasWidth: Float, canvasHeight: Float): RenderInfo{
        val spriteWidthToHeight = sprite.size.width.toFloat() / sprite.size.height
        val screenWidthToHeight = canvasWidth / canvasHeight
        
        val scale: Float
        val drawWidth: Int
        val drawHeight: Int
        val drawX: Int
        val drawY: Int

        if (screenWidthToHeight > spriteWidthToHeight){
            // Canvas wider than the sprite
            scale =  canvasWidth / sprite.size.width
            drawWidth = canvasWidth.roundToInt()
            drawHeight = (sprite.size.height * scale).roundToInt()
            drawX = 0
            drawY = ((canvasHeight - drawHeight) / 2).roundToInt()
        } else {
            // Canvas taller
            scale =  canvasHeight / sprite.size.height
            drawWidth = (sprite.size.width * scale).roundToInt()
            drawHeight = canvasHeight.roundToInt()
            drawX = ((canvasWidth - drawWidth) / 2).roundToInt()
            drawY = 0
        }
        return RenderInfo(sourceOffset = sprite.offset, sourceSize = sprite.size, drawOffset = IntOffset(drawX, drawY), drawSize = IntSize(drawWidth, drawHeight))
    }

    fun getPainterForSprite(spriteSheet: ImageBitmap, sprite: Sprite): Painter {
        return BitmapPainter(image = spriteSheet,
            srcOffset = sprite.offset,
            srcSize = sprite.size)
    }

    fun DrawScope.renderBackgroundFill(spriteSheet: ImageBitmap, sprite: Sprite){
        val renderInfo = getBackgroundFillRender(sprite = sprite, canvasWidth = size.width, canvasHeight = size.height)

        drawImage(image = spriteSheet, srcOffset = renderInfo.sourceOffset, srcSize = renderInfo.sourceSize, dstOffset = renderInfo.drawOffset,  dstSize = renderInfo.drawSize)
    }

    fun DrawScope.renderBackgroundHorizontalFill(spriteSheet: ImageBitmap, sprite: Sprite, UseGround: Boolean = true){
        val spriteRatio = sprite.size.width.toFloat() / sprite.size.height
        val tileHeight = size.height.roundToInt()
        val tileWidth = (size.height * spriteRatio).roundToInt()

        var x = 0
        while (x < size.width){
            drawImage(image = spriteSheet, srcOffset = sprite.offset, srcSize = sprite.size, dstOffset = IntOffset(x,0),  dstSize = IntSize(tileWidth, tileHeight))
            x+= tileWidth
        }

        if (UseGround){
            renderGroundFill(spriteSheet = spriteSheet, sprite = Sprites.FLOOR)
        }
    }

    fun DrawScope.renderSpriteWithoutState(spriteSheet: ImageBitmap, sprite: Sprite, x: Int, y: Int, scale: Int = 1) {
        drawImage(
            image = spriteSheet,
            srcOffset = sprite.offset,
            srcSize = sprite.size,
            dstOffset = IntOffset(x, y),
            dstSize = IntSize(sprite.size.width * scale, sprite.size.height * scale)
        )
    }
        fun DrawScope.renderSprite(
            spriteSheet: ImageBitmap,
            sprite: Sprite,
            x: Float,
            y: Float,
            width: Float? = null,
            height: Float? = null
        ) {
            val drawWidth = width?.roundToInt() ?: sprite.size.width
            val drawHeight = height?.roundToInt() ?: sprite.size.height

            drawImage(
                image = spriteSheet,
                srcOffset = sprite.offset,
                srcSize = sprite.size,
                dstOffset = IntOffset(x.roundToInt(), y.roundToInt()),
                dstSize = IntSize(drawWidth, drawHeight)
            )
        }

        fun DrawScope.renderAnimatedSprite(
            spriteSheet: ImageBitmap,
            frames: List<Sprite>,
            frameIndex: Int,
            x: Float,
            y: Float,
            scale: Float = 1.0f
        ) {
            val currentFrame = frames[frameIndex % frames.size]
            val scaleWidth = (currentFrame.size.width * scale)
            val scaleHeight = (currentFrame.size.height * scale)

            renderSprite(
                spriteSheet = spriteSheet,
                sprite = currentFrame,
                x = x,
                y = y,
                width = scaleWidth,
                height = scaleHeight
            )
        }

        data class AnimationState(
            val frames: List<Sprite>,
            var currentFrame: Int = 0,
            val frameDuration: Long = 100,
            var lastFrameTime: Long = 0
        ) {
            fun updateFrame(currentTime: Long) {
                if (currentTime - lastFrameTime >= frameDuration) {
                    currentFrame = (currentFrame + 1) % frames.size
                    lastFrameTime = currentTime
                }
            }
        }

        fun DrawScope.renderSpriteWithState(
            spriteSheet: ImageBitmap,
            animationState: AnimationState,
            x: Float,
            y: Float,
            scale: Float = 1.0f
        ) {
            renderAnimatedSprite(
                spriteSheet = spriteSheet,
                frames = animationState.frames,
                frameIndex = animationState.currentFrame,
                x = x,
                y = y,
                scale = scale
            )
        }

    fun DrawScope.renderGroundFill(spriteSheet: ImageBitmap, sprite: Sprite, offset: Float = 0f){
        val isLandscape = size.width > size.height
        val groundHeight = if (isLandscape){
            size.height * 0.12f
        } else {
            size.height * 0.2f
        }
        val spriteRatio = sprite.size.width.toFloat() / sprite.size.height
        val tileHeight = groundHeight.toInt()
        val tileWidth = (groundHeight * spriteRatio).toInt()

        val yPosition = size.height.toInt() - tileHeight

        // Calculate wrapped offset so it loops
        val wrappedOffset = offset % tileWidth
        var x = wrappedOffset.toInt()

        if (x > 0) x -= tileWidth
        while(x < size.width){
            drawImage(image = spriteSheet, srcOffset = sprite.offset, srcSize = sprite.size, dstOffset = IntOffset(x, yPosition), dstSize = IntSize(tileWidth, tileHeight))
            x+=tileWidth
        }
    }
}