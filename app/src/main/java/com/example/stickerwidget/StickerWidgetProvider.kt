package com.example.stickerwidget

import android.app.PendingIntent
import android.appwidget.AppWidgetManager
import android.appwidget.AppWidgetProvider
import android.content.Context
import android.content.Intent
import android.graphics.*
import android.widget.RemoteViews
import kotlin.math.cos
import kotlin.math.sin

class StickerWidgetProvider : AppWidgetProvider() {

    companion object {
        const val PREFS_NAME = "StickerWidgetPrefs"

        fun updateAppWidget(context: Context, appWidgetManager: AppWidgetManager, appWidgetId: Int) {
            val prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
            val shape = prefs.getString("shape_$appWidgetId", "STAR") ?: "STAR"
            val color = prefs.getInt("color_$appWidgetId", Color.parseColor("#FF595E"))
            val rotation = prefs.getFloat("rotation_$appWidgetId", 0f)

            val bitmap = drawStickerBitmap(shape, color, rotation)

            val views = RemoteViews(context.packageName, R.layout.widget_sticker)
            views.setImageViewBitmap(R.id.sticker_image, bitmap)

            // Tippen auf den Sticker öffnet den Konfigurationsbildschirm zum Anpassen
            val configIntent = Intent(context, StickerConfigActivity::class.java).apply {
                action = AppWidgetManager.ACTION_APPWIDGET_CONFIGURE
                putExtra(AppWidgetManager.EXTRA_APPWIDGET_ID, appWidgetId)
            }
            val pendingIntent = PendingIntent.getActivity(
                context,
                appWidgetId,
                configIntent,
                PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
            )
            views.setOnClickPendingIntent(R.id.widget_root, pendingIntent)

            appWidgetManager.updateAppWidget(appWidgetId, views)
        }

        fun drawStickerBitmap(shape: String, fillColor: Int, rotationDegrees: Float): Bitmap {
            val size = 512
            val bitmap = Bitmap.createBitmap(size, size, Bitmap.Config.ARGB_8888)
            val canvas = Canvas(bitmap)

            // Drehung um die Mitte anwenden
            canvas.save()
            canvas.rotate(rotationDegrees, size / 2f, size / 2f)

            val path = createShapePath(shape, size.toFloat())

            val borderPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                color = Color.WHITE
                style = Paint.Style.STROKE
                strokeWidth = 36f
                strokeJoin = Paint.Join.ROUND
                strokeCap = Paint.Cap.ROUND
                setShadowLayer(16f, 0f, 8f, Color.argb(70, 0, 0, 0))
            }

            val fillPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                color = fillColor
                style = Paint.Style.FILL
            }

            canvas.drawPath(path, borderPaint)
            canvas.drawPath(path, fillPaint)
            canvas.restore()

            return bitmap
        }

        private fun createShapePath(shape: String, size: Float): Path {
            val path = Path()
            val pad = 75f
            val cx = size / 2f
            val cy = size / 2f
            val r = (size / 2f) - pad

            when (shape) {
                "CIRCLE" -> path.addCircle(cx, cy, r, Path.Direction.CW)
                "SQUARE" -> {
                    val rect = RectF(pad, pad, size - pad, size - pad)
                    path.addRoundRect(rect, 65f, 65f, Path.Direction.CW)
                }
                "TRIANGLE" -> {
                    path.moveTo(cx, pad)
                    path.lineTo(size - pad, size - pad)
                    path.lineTo(pad, size - pad)
                    path.close()
                }
                "HEART" -> {
                    val w = size - pad * 2
                    val h = size - pad * 2
                    path.moveTo(cx, pad + h * 0.92f)
                    path.cubicTo(pad - w * 0.1f, pad + h * 0.55f, pad + w * 0.05f, pad, cx, pad + h * 0.28f)
                    path.cubicTo(size - pad - w * 0.05f, pad, size - pad + w * 0.1f, pad + h * 0.55f, cx, pad + h * 0.92f)
                    path.close()
                }
                "STAR" -> {
                    val points = 5
                    val innerR = r * 0.45f
                    var angle = -Math.PI / 2.0
                    val step = Math.PI / points
                    for (i in 0 until points * 2) {
                        val currR = if (i % 2 == 0) r else innerR
                        val x = (cx + cos(angle) * currR).toFloat()
                        val y = (cy + sin(angle) * currR).toFloat()
                        if (i == 0) path.moveTo(x, y) else path.lineTo(x, y)
                        angle += step
                    }
                    path.close()
                }
            }
            return path
        }
    }

    override fun onUpdate(context: Context, appWidgetManager: AppWidgetManager, appWidgetIds: IntArray) {
        for (appWidgetId in appWidgetIds) {
            updateAppWidget(context, appWidgetManager, appWidgetId)
        }
    }

    override fun onDeleted(context: Context, appWidgetIds: IntArray) {
        val prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE).edit()
        for (id in appWidgetIds) {
            prefs.remove("shape_$id").remove("color_$id").remove("rotation_$id")
        }
        prefs.apply()
    }
}

