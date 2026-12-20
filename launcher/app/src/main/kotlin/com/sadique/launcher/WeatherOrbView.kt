package com.sadique.launcher

import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.graphics.BitmapShader
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.Matrix
import android.graphics.Paint
import android.graphics.PorterDuff
import android.graphics.PorterDuffColorFilter
import android.graphics.RectF
import android.graphics.Shader
import android.view.View

/** Shaded weather artwork beside the reading. */
class WeatherOrbView(context: Context) : View(context) {
    private val paint = Paint(Paint.ANTI_ALIAS_FLAG)
    private val destination = RectF()
    private var moving = false
    private val frame = Runnable { invalidate() }
    private val wetFilter = PorterDuffColorFilter(0xff82909b.toInt(), PorterDuff.Mode.MULTIPLY)
    private val dryFilter = PorterDuffColorFilter(0xffe3e8eb.toInt(), PorterDuff.Mode.MULTIPLY)
    private var code = -1
    private var day = true

    init {
        importantForAccessibility = IMPORTANT_FOR_ACCESSIBILITY_NO
    }

    fun condition(value: Int, daytime: Boolean) {
        if (code != value || day != daytime) {
            code = value
            day = daytime
        }
        invalidate()
    }

    fun active(enabled: Boolean) {
        moving = enabled && android.animation.ValueAnimator.areAnimatorsEnabled()
        removeCallbacks(frame)
        invalidate()
    }

    override fun onDetachedFromWindow() {
        removeCallbacks(frame)
        super.onDetachedFromWindow()
    }

    override fun onWindowVisibilityChanged(visibility: Int) {
        super.onWindowVisibilityChanged(visibility)
        if (visibility == VISIBLE) invalidate() else removeCallbacks(frame)
    }

    override fun onDraw(canvas: Canvas) {
        super.onDraw(canvas)
        val side = minOf(width, height).toFloat()
        if (side <= 0) return
        val save = canvas.save()
        canvas.translate((width - side) / 2f, (height - side) / 2f)
        canvas.scale(side / 64f, side / 64f)
        val seconds = if (moving) (android.os.SystemClock.uptimeMillis() % 60000L) / 1000f else 0f
        drawSky(canvas, kotlin.math.sin(seconds * .62831855f), seconds)
        canvas.restoreToCount(save)
        if (moving && code >= 0 && isShown && windowVisibility == VISIBLE) {
            removeCallbacks(frame)
            postDelayed(frame, 125L)
        }
    }

    private fun drawSky(canvas: Canvas, drift: Float, seconds: Float) {
        val kind = WeatherVisualState.kind(code)
        if (code < 0 || kind == WeatherVisualState.UNKNOWN) return
        paint.alpha = 255
        paint.color = Color.WHITE
        paint.isFilterBitmap = true
        if (kind == WeatherVisualState.CLEAR || kind == WeatherVisualState.PARTLY) {
            val disc = if (day) WeatherImages.sun else moon
            paint.color = if (day) 0x24ffca4a else 0x247cb8ff
            canvas.drawCircle(32f, 30f, 27f + drift, paint)
            paint.color = Color.WHITE
            destination.set(1f, drift - 1f, 63f, 61f + drift)
            if (disc != null) canvas.drawBitmap(disc, null, destination, paint)
        }
        val cloud = WeatherImages.cloud
        if (kind == WeatherVisualState.CLEAR || cloud == null) return
        val rain = kind == WeatherVisualState.STORM || kind == WeatherVisualState.RAIN
        paint.colorFilter = if (rain) wetFilter else dryFilter
        destination.set(3f + drift * 3, if (kind == WeatherVisualState.PARTLY) 24f else 12f, 61f + drift * 3, 62f)
        canvas.drawBitmap(cloud, null, destination, paint)
        paint.colorFilter = null
        when {
            rain -> {
                paint.color = 0xffa9c4d3.toInt()
                paint.strokeWidth = .8f
                repeat(5) {
                    val y = 48f + (seconds * 12 + it * 3) % 10
                    canvas.drawLine(17f + it * 7, y, 15f + it * 7, y + 6, paint)
                }
            }
            kind == WeatherVisualState.SNOW -> {
                paint.color = 0xfff0f5f7.toInt()
                repeat(4) { canvas.drawCircle(19f + it * 8 + drift, 50f + (seconds * 6 + it * 3) % 12, 1.2f, paint) }
            }
            kind == WeatherVisualState.FOG -> {
                paint.color = 0xffb5c1c9.toInt()
                paint.strokeWidth = 1.2f
                repeat(3) { canvas.drawLine(14f, 48f + it * 4, 52f - it * 3, 48f + it * 4, paint) }
            }
        }
    }

    companion object {
        private val frames = intArrayOf(R.drawable.nasa_moon0, R.drawable.nasa_moon1,
            R.drawable.nasa_moon2, R.drawable.nasa_moon3, R.drawable.nasa_moon4,
            R.drawable.nasa_moon5, R.drawable.nasa_moon6, R.drawable.nasa_moon7)
        @Volatile private var moon: Bitmap? = null
        private var phase = -1

        @JvmStatic
        @Synchronized
        fun prepareMoon(context: Context) {
            val next = LunarPhase.index(System.currentTimeMillis())
            if (phase == next && moon != null) return
            val options = BitmapFactory.Options().apply { inSampleSize = 4; inScaled = false }
            val source = BitmapFactory.decodeResource(context.resources, frames[next], options)
                ?: BitmapFactory.decodeResource(context.resources, R.drawable.weather_moon_nasa, options) ?: return
            val bitmap = Bitmap.createBitmap(128, 128, Bitmap.Config.ARGB_8888)
            val photo = Paint(Paint.ANTI_ALIAS_FLAG or Paint.FILTER_BITMAP_FLAG)
            photo.shader = BitmapShader(source, Shader.TileMode.CLAMP, Shader.TileMode.CLAMP).apply {
                setLocalMatrix(Matrix().apply { setScale(128f / source.width, 128f / source.height) })
            }
            Canvas(bitmap).drawCircle(64f, 64f, 55f, photo)
            moon = bitmap
            phase = next
        }
    }
}
