package com.campusstay.newcampusstay.ui.nearme

import android.content.Context
import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.Paint
import android.graphics.RectF
import android.graphics.Typeface
import android.graphics.drawable.BitmapDrawable
import android.graphics.drawable.Drawable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.toArgb
import com.campusstay.newcampusstay.data.LatLng
import org.osmdroid.util.GeoPoint

fun LatLng.geo() = GeoPoint(lat, lon)

private fun Context.px(dp: Float) = dp * resources.displayMetrics.density

/** Rounded price pill used as a map pin. */
fun pricePin(ctx: Context, text: String, bg: Color, fg: Color): Drawable {
    val paint = Paint(Paint.ANTI_ALIAS_FLAG).apply { textSize = ctx.px(12f); typeface = Typeface.DEFAULT_BOLD; color = fg.toArgb() }
    val padX = ctx.px(9f); val padY = ctx.px(5f); val stroke = ctx.px(2f)
    val w = paint.measureText(text) + padX * 2 + stroke * 2
    val h = paint.textSize + padY * 2 + stroke * 2
    val bmp = Bitmap.createBitmap(w.toInt() + 1, h.toInt() + 1, Bitmap.Config.ARGB_8888)
    val c = Canvas(bmp)
    val r = RectF(stroke / 2, stroke / 2, w - stroke / 2, h - stroke / 2)
    c.drawRoundRect(r, h / 2, h / 2, Paint(Paint.ANTI_ALIAS_FLAG).apply { color = bg.toArgb() })
    c.drawRoundRect(r, h / 2, h / 2, Paint(Paint.ANTI_ALIAS_FLAG).apply { style = Paint.Style.STROKE; strokeWidth = stroke; color = 0xFF0B0C10.toInt() })
    c.drawText(text, stroke + padX, stroke + padY - paint.ascent() * 0.92f, paint)
    return BitmapDrawable(ctx.resources, bmp)
}

/** Filled circle with a white ring (user dot, essentials). */
fun dot(ctx: Context, fill: Color, sizeDp: Float, ringDp: Float = 3f, halo: Boolean = false): Drawable {
    val size = ctx.px(if (halo) sizeDp * 2.2f else sizeDp)
    val bmp = Bitmap.createBitmap(size.toInt() + 2, size.toInt() + 2, Bitmap.Config.ARGB_8888)
    val c = Canvas(bmp); val cx = bmp.width / 2f
    if (halo) c.drawCircle(cx, cx, size / 2, Paint(Paint.ANTI_ALIAS_FLAG).apply { color = fill.copy(alpha = 0.25f).toArgb() })
    val r = ctx.px(sizeDp) / 2
    c.drawCircle(cx, cx, r, Paint(Paint.ANTI_ALIAS_FLAG).apply { color = android.graphics.Color.WHITE })
    c.drawCircle(cx, cx, r - ctx.px(ringDp), Paint(Paint.ANTI_ALIAS_FLAG).apply { color = fill.toArgb() })
    return BitmapDrawable(ctx.resources, bmp)
}
