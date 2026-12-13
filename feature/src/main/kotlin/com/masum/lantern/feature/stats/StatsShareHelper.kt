package com.masum.lantern.feature.stats

import android.content.Context
import android.content.Intent
import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.Paint
import android.graphics.RectF
import android.graphics.Typeface
import androidx.core.content.FileProvider
import androidx.core.graphics.drawable.toBitmap
import java.io.File
import java.io.FileOutputStream

object StatsShareHelper {

    fun shareStatsImage(
        context: Context,
        totalQueries: Int,
        blockedQueries: Int,
        trackerPercentage: Int,
        topApps: List<Pair<String, Int>>,
        bgColor: Int,
        cardColor: Int,
        rowColor: Int,
        primaryColor: Int,
        primaryContainerColor: Int,
        onPrimaryContainerColor: Int,
        onSurfaceColor: Int,
        onSurfaceVariantColor: Int,
        errorColor: Int
    ) {
        val width = 1080
        val height = 1280
        val bitmap = Bitmap.createBitmap(width, height, Bitmap.Config.ARGB_8888)
        val canvas = Canvas(bitmap)

        canvas.drawColor(bgColor)

        val cardPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = cardColor
        }
        canvas.drawRoundRect(RectF(56f, 64f, width - 56f, height - 64f), 56f, 56f, cardPaint)

        val appIcon = runCatching {
            context.packageManager.getApplicationIcon(context.packageName).toBitmap(96, 96)
        }.getOrNull()
        if (appIcon != null) {
            canvas.drawBitmap(appIcon, 112f, 128f, null)
        }

        val titlePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = onSurfaceColor
            textSize = 62f
            typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
        }
        canvas.drawText("Lantern", if (appIcon != null) 232f else 112f, 174f, titlePaint)

        val subtitlePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = onSurfaceVariantColor
            textSize = 32f
        }
        canvas.drawText("Privacy Summary", if (appIcon != null) 232f else 112f, 218f, subtitlePaint)

        val statLabelPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = onSurfaceVariantColor
            textSize = 34f
        }
        val statValuePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = primaryColor
            textSize = 140f
            typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
        }
        canvas.drawText("Trackers Blocked", 112f, 356f, statLabelPaint)
        canvas.drawText(blockedQueries.toString(), 112f, 496f, statValuePaint)

        val pillPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = primaryContainerColor
        }
        val pillTextPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = onPrimaryContainerColor
            textSize = 34f
            typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
        }
        val pillText = "$trackerPercentage% filtered"
        val pillWidth = pillTextPaint.measureText(pillText) + 56f
        canvas.drawRoundRect(RectF(112f, 536f, 112f + pillWidth, 604f), 34f, 34f, pillPaint)
        canvas.drawText(pillText, 140f, 582f, pillTextPaint)

        val barBgPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = rowColor
        }
        val barFillPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = primaryColor
        }
        val barLeft = 112f
        val barRight = width - 112f
        val barTop = 648f
        val barBottom = 674f
        canvas.drawRoundRect(RectF(barLeft, barTop, barRight, barBottom), 13f, 13f, barBgPaint)
        val fillRatio = (trackerPercentage / 100f).coerceIn(0.04f, 1f)
        if (totalQueries > 0) {
            canvas.drawRoundRect(
                RectF(barLeft, barTop, barLeft + (barRight - barLeft) * fillRatio, barBottom),
                13f, 13f, barFillPaint
            )
        }

        val totalValuePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = onSurfaceColor
            textSize = 64f
            typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
        }
        canvas.drawText("Total Requests", 112f, 760f, statLabelPaint)
        canvas.drawText(totalQueries.toString(), 112f, 832f, totalValuePaint)

        if (topApps.isNotEmpty()) {
            canvas.drawText("Top Tracked Apps", 112f, 926f, statLabelPaint)
            val rowPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                color = rowColor
            }
            val appPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                color = onSurfaceColor
                textSize = 36f
                typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
            }
            val countPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                color = errorColor
                textSize = 36f
                typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
                textAlign = Paint.Align.RIGHT
            }
            topApps.take(3).forEachIndexed { index, (appName, count) ->
                val top = 956f + index * 86f
                canvas.drawRoundRect(RectF(112f, top, width - 112f, top + 70f), 22f, 22f, rowPaint)
                val display = if (appName.length > 22) appName.take(22) + "…" else appName
                canvas.drawText(display, 144f, top + 47f, appPaint)
                canvas.drawText(count.toString(), width - 144f, top + 47f, countPaint)
            }
        }

        val exportDir = File(context.cacheDir, "exports").apply { mkdirs() }
        val file = File(exportDir, "lantern_stats.png")
        FileOutputStream(file).use { out ->
            bitmap.compress(Bitmap.CompressFormat.PNG, 100, out)
        }
        bitmap.recycle()

        val uri = FileProvider.getUriForFile(context, "${context.packageName}.fileprovider", file)
        val intent = Intent(Intent.ACTION_SEND).apply {
            type = "image/png"
            putExtra(Intent.EXTRA_STREAM, uri)
            addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
        }
        context.startActivity(Intent.createChooser(intent, "Share Lantern Summary"))
    }
}
