package com.example.share

import android.content.Context
import android.content.Intent
import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.DashPathEffect
import android.graphics.Paint
import android.graphics.Path
import android.graphics.RectF
import android.graphics.Typeface
import androidx.core.content.FileProvider
import androidx.core.content.res.ResourcesCompat
import com.example.R
import com.example.data.curriculum.DailyChallengeSnapshot
import com.example.data.curriculum.InkBadge
import com.example.data.curriculum.InkBadgeAccent
import java.io.File
import java.io.FileOutputStream
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin

enum class PosterThemeStyle(val displayName: String) {
    XUAN_PAPER("宣纸素雅"),
    INKSTONE_GOLD("墨夜鎏金")
}

object InkPosterGenerator {

    private const val WIDTH = 1080
    private const val HEIGHT = 1620

    fun renderPosterBitmap(
        context: Context,
        snapshot: DailyChallengeSnapshot,
        featuredBadge: InkBadge?,
        radarScores: List<Pair<String, Int>>,
        style: PosterThemeStyle,
        equippedTitle: String? = null,
        equippedSealChars: String? = null
    ): Bitmap {
        val bitmap = Bitmap.createBitmap(WIDTH, HEIGHT, Bitmap.Config.ARGB_8888)
        val canvas = Canvas(bitmap)

        val serifTypeface = ResourcesCompat.getFont(context, R.font.noto_serif_sc) ?: Typeface.SERIF
        val sansTypeface = ResourcesCompat.getFont(context, R.font.plus_jakarta_sans) ?: Typeface.SANS_SERIF

        val isDark = style == PosterThemeStyle.INKSTONE_GOLD
        val bgColor = if (isDark) Color.parseColor("#181512") else Color.parseColor("#F8F4EC")
        val cardColor = if (isDark) Color.parseColor("#24201C") else Color.parseColor("#FCF9F4")
        val primaryColor = if (isDark) Color.parseColor("#E07A5F") else Color.parseColor("#B83B2A")
        val secondaryColor = if (isDark) Color.parseColor("#96B8CB") else Color.parseColor("#2F4858")
        val tertiaryColor = if (isDark) Color.parseColor("#7BC7B2") else Color.parseColor("#2E6F5E")
        val goldAccent = if (isDark) Color.parseColor("#D8A657") else Color.parseColor("#C27D2C")
        val textPrimary = if (isDark) Color.parseColor("#F2EBE0") else Color.parseColor("#1E1B18")
        val textMuted = if (isDark) Color.parseColor("#B8ADA0") else Color.parseColor("#5E564E")
        val borderColor = if (isDark) Color.parseColor("#473F37") else Color.parseColor("#D6CBB8")

        // 1. Background fill
        canvas.drawColor(bgColor)

        // 2. Subtle misty mountain ink silhouette at bottom
        val hillPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            this.style = Paint.Style.FILL
            color = if (isDark) Color.parseColor("#242A30") else Color.parseColor("#E8E1D4")
        }
        val hillPath = Path().apply {
            moveTo(0f, HEIGHT.toFloat())
            lineTo(0f, 1340f)
            quadTo(220f, 1210f, 470f, 1320f)
            quadTo(760f, 1140f, WIDTH.toFloat(), 1290f)
            lineTo(WIDTH.toFloat(), HEIGHT.toFloat())
            close()
        }
        canvas.drawPath(hillPath, hillPaint)

        // 3. Classical double frame border
        val outerBorderPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            this.style = Paint.Style.STROKE
            strokeWidth = 3f
            color = borderColor
        }
        val innerBorderPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            this.style = Paint.Style.STROKE
            strokeWidth = 1.5f
            color = if (isDark) goldAccent else primaryColor
            alpha = 115
        }
        canvas.drawRoundRect(RectF(44f, 44f, WIDTH - 44f, HEIGHT - 44f), 28f, 28f, outerBorderPaint)
        canvas.drawRoundRect(RectF(60f, 60f, WIDTH - 60f, HEIGHT - 60f), 20f, 20f, innerBorderPaint)

        // 4. Header: Brand + Date + Seal
        val brandPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            typeface = serifTypeface
            textSize = 68f
            color = textPrimary
            isFakeBoldText = true
        }
        canvas.drawText("墨韵正音", 104f, 174f, brandPaint)

        val subtitlePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            typeface = sansTypeface
            textSize = 28f
            color = primaryColor
        }
        val subtitleLine = if (!equippedTitle.isNullOrBlank()) {
            "$equippedTitle · 每日拼音与绕口令闯关打卡"
        } else {
            "每日拼音与绕口令闯关打卡"
        }
        canvas.drawText(subtitleLine, 106f, 224f, subtitlePaint)

        val datePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            typeface = sansTypeface
            textSize = 26f
            color = textMuted
        }
        canvas.drawText(snapshot.displayDate, 106f, 268f, datePaint)

        // Top-right small status seal (uses equipped custom seal when provided)
        val topSealText = equippedSealChars?.takeIf { it.isNotBlank() }
            ?: if (snapshot.isAllCleared) "三关圆满" else "勤学正音"
        drawSealStamp(
            canvas = canvas,
            cx = WIDTH - 170f,
            cy = 186f,
            size = 112f,
            sealText = topSealText,
            sealColor = primaryColor,
            serifTypeface = serifTypeface
        )

        // Divider rule
        val dividerPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = borderColor
            strokeWidth = 2f
        }
        canvas.drawLine(104f, 308f, WIDTH - 104f, 308f, dividerPaint)

        // 5. KPI Highlight Row (Streak / Today Avg / Total Cleared)
        val kpiRect = RectF(104f, 344f, WIDTH - 104f, 514f)
        val cardFillPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            this.style = Paint.Style.FILL
            color = cardColor
        }
        canvas.drawRoundRect(kpiRect, 24f, 24f, cardFillPaint)
        canvas.drawRoundRect(kpiRect, 24f, 24f, outerBorderPaint)

        val colW = kpiRect.width() / 3f
        val kpiItems = listOf(
            Triple("${snapshot.challengeStreakDays}", "天", "连续闯关打卡"),
            Triple(if (snapshot.todayAverageScore > 0) "${snapshot.todayAverageScore}" else "--", "分", "今日闯关均分"),
            Triple("${snapshot.clearedCount}/3", "关", "今日通关进度")
        )
        val bigNumPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            typeface = serifTypeface
            textSize = 58f
            color = primaryColor
            textAlign = Paint.Align.CENTER
            isFakeBoldText = true
        }
        val kpiLabelPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            typeface = sansTypeface
            textSize = 24f
            color = textMuted
            textAlign = Paint.Align.CENTER
        }
        kpiItems.forEachIndexed { idx, (value, unit, label) ->
            val cx = kpiRect.left + colW * idx + colW / 2f
            canvas.drawText("$value$unit", cx, kpiRect.top + 88f, bigNumPaint)
            canvas.drawText(label, cx, kpiRect.top + 134f, kpiLabelPaint)
            if (idx < 2) {
                val lx = kpiRect.left + colW * (idx + 1)
                canvas.drawLine(lx, kpiRect.top + 36f, lx, kpiRect.bottom - 36f, dividerPaint)
            }
        }

        // 6. Today's 3-Stage Gauntlet Summary
        val sectionTitlePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            typeface = serifTypeface
            textSize = 36f
            color = textPrimary
            isFakeBoldText = true
        }
        canvas.drawText("今日三关挑战实录", 104f, 586f, sectionTitlePaint)

        val stageTitlePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            typeface = sansTypeface
            textSize = 24f
            color = secondaryColor
            isFakeBoldText = true
        }
        val stageTextPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            typeface = serifTypeface
            textSize = 33f
            color = textPrimary
        }
        val scoreBadgePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            typeface = sansTypeface
            textSize = 28f
            textAlign = Paint.Align.RIGHT
            isFakeBoldText = true
        }

        var currentY = 616f
        snapshot.stages.forEach { stage ->
            val box = RectF(104f, currentY, WIDTH - 104f, currentY + 114f)
            canvas.drawRoundRect(box, 18f, 18f, cardFillPaint)
            canvas.drawRoundRect(box, 18f, 18f, outerBorderPaint)

            canvas.drawText("${stage.stageTitle} · ${stage.item.focusPhoneme}", box.left + 26f, box.top + 42f, stageTitlePaint)
            val truncatedText = if (stage.item.text.length > 15) stage.item.text.take(15) + "…" else stage.item.text
            canvas.drawText(truncatedText, box.left + 26f, box.top + 88f, stageTextPaint)

            scoreBadgePaint.color = if (stage.isCleared) tertiaryColor else textMuted
            val rightText = if (stage.isCleared) "${stage.score} 分" else "待挑战"
            canvas.drawText(rightText, box.right - 26f, box.top + 68f, scoreBadgePaint)

            currentY += 132f
        }

        // 7. Bottom Row: Mini 5-Axis Radar (left) + Featured Ink Badge (right)
        val bottomCardTop = currentY + 24f
        val bottomCardBottom = bottomCardTop + 340f

        // Left: Mini Ability Radar
        val radarCard = RectF(104f, bottomCardTop, 558f, bottomCardBottom)
        canvas.drawRoundRect(radarCard, 22f, 22f, cardFillPaint)
        canvas.drawRoundRect(radarCard, 22f, 22f, outerBorderPaint)

        val smallCardTitlePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            typeface = serifTypeface
            textSize = 28f
            color = textPrimary
            isFakeBoldText = true
        }
        canvas.drawText("五维发音能力图谱", radarCard.left + 26f, radarCard.top + 46f, smallCardTitlePaint)

        drawMiniRadar(
            canvas = canvas,
            cx = radarCard.centerX(),
            cy = radarCard.top + 202f,
            radius = 96f,
            scores = radarScores,
            gridColor = borderColor,
            fillColor = primaryColor,
            labelColor = textMuted,
            sansTypeface = sansTypeface
        )

        // Right: Featured Ink Badge Showcase
        val badgeCard = RectF(582f, bottomCardTop, WIDTH - 104f, bottomCardBottom)
        canvas.drawRoundRect(badgeCard, 22f, 22f, cardFillPaint)
        canvas.drawRoundRect(badgeCard, 22f, 22f, outerBorderPaint)
        canvas.drawText("墨韵印记徽章", badgeCard.left + 26f, badgeCard.top + 46f, smallCardTitlePaint)

        val badgeColor = when (featuredBadge?.accent) {
            InkBadgeAccent.INDIGO -> secondaryColor
            InkBadgeAccent.JADE -> tertiaryColor
            InkBadgeAccent.OCHRE, InkBadgeAccent.CRIMSON_GOLD -> goldAccent
            else -> primaryColor
        }
        drawSealStamp(
            canvas = canvas,
            cx = badgeCard.centerX(),
            cy = badgeCard.top + 162f,
            size = 136f,
            sealText = featuredBadge?.sealChars ?: "墨韵正音",
            sealColor = badgeColor,
            serifTypeface = serifTypeface
        )

        val badgeCaptionPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            typeface = sansTypeface
            textSize = 24f
            color = textPrimary
            textAlign = Paint.Align.CENTER
            isFakeBoldText = true
        }
        val badgeSubPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            typeface = sansTypeface
            textSize = 20f
            color = textMuted
            textAlign = Paint.Align.CENTER
        }
        canvas.drawText(
            featuredBadge?.title ?: "初入墨韵",
            badgeCard.centerX(),
            badgeCard.bottom - 58f,
            badgeCaptionPaint
        )
        canvas.drawText(
            featuredBadge?.unlockRequirement ?: "坚持每日练声",
            badgeCard.centerX(),
            badgeCard.bottom - 26f,
            badgeSubPaint
        )

        // 8. Footer poetic motto
        val mottoPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            typeface = serifTypeface
            textSize = 30f
            color = textMuted
            textAlign = Paint.Align.CENTER
        }
        canvas.drawText("「吐字如珠落玉盘，归音似墨染宣纸」", WIDTH / 2f, HEIGHT - 122f, mottoPaint)

        val footerPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            typeface = sansTypeface
            textSize = 22f
            color = textMuted
            alpha = 180
            textAlign = Paint.Align.CENTER
        }
        canvas.drawText("墨韵正音 · 中文普通话发音纠偏训练", WIDTH / 2f, HEIGHT - 82f, footerPaint)

        return bitmap
    }

    private fun drawSealStamp(
        canvas: Canvas,
        cx: Float,
        cy: Float,
        size: Float,
        sealText: String,
        sealColor: Int,
        serifTypeface: Typeface
    ) {
        val half = size / 2f
        val rect = RectF(cx - half, cy - half, cx + half, cy + half)
        val bgPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            style = Paint.Style.FILL
            color = sealColor
            alpha = 24
        }
        val outerPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            style = Paint.Style.STROKE
            strokeWidth = 5f
            color = sealColor
        }
        val innerPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            style = Paint.Style.STROKE
            strokeWidth = 2f
            color = sealColor
            alpha = 180
        }
        canvas.drawRoundRect(rect, 14f, 14f, bgPaint)
        canvas.drawRoundRect(rect, 14f, 14f, outerPaint)
        canvas.drawRoundRect(
            RectF(rect.left + 8f, rect.top + 8f, rect.right - 8f, rect.bottom - 8f),
            8f,
            8f,
            innerPaint
        )

        val textPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            typeface = serifTypeface
            textSize = size * 0.30f
            color = sealColor
            textAlign = Paint.Align.CENTER
            isFakeBoldText = true
        }
        val topLine = sealText.take(2)
        val bottomLine = sealText.drop(2).take(2)
        canvas.drawText(topLine, cx, cy - size * 0.06f, textPaint)
        if (bottomLine.isNotEmpty()) {
            canvas.drawText(bottomLine, cx, cy + size * 0.30f, textPaint)
        }
    }

    private fun drawMiniRadar(
        canvas: Canvas,
        cx: Float,
        cy: Float,
        radius: Float,
        scores: List<Pair<String, Int>>,
        gridColor: Int,
        fillColor: Int,
        labelColor: Int,
        sansTypeface: Typeface
    ) {
        val items = if (scores.size == 5) {
            scores
        } else {
            listOf("声母" to 82, "韵母" to 84, "声调" to 80, "流利度" to 83, "辨析力" to 79)
        }
        val count = items.size
        val angleStep = (2.0 * PI / count).toFloat()
        val startAngle = (-PI / 2.0).toFloat()

        fun point(i: Int, r: Float): Pair<Float, Float> {
            val a = startAngle + i * angleStep
            return Pair(cx + r * cos(a), cy + r * sin(a))
        }

        val gridPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            style = Paint.Style.STROKE
            strokeWidth = 1.6f
            color = gridColor
        }
        listOf(0.33f, 0.66f, 1.0f).forEach { factor ->
            val p = Path()
            for (i in 0 until count) {
                val (x, y) = point(i, radius * factor)
                if (i == 0) p.moveTo(x, y) else p.lineTo(x, y)
            }
            p.close()
            canvas.drawPath(p, gridPaint)
        }

        // Dashed 85% ring
        val benchPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            style = Paint.Style.STROKE
            strokeWidth = 1.5f
            color = Color.parseColor("#2E6F5E")
            alpha = 140
            pathEffect = DashPathEffect(floatArrayOf(8f, 6f), 0f)
        }
        val benchPath = Path()
        for (i in 0 until count) {
            val (x, y) = point(i, radius * 0.85f)
            if (i == 0) benchPath.moveTo(x, y) else benchPath.lineTo(x, y)
        }
        benchPath.close()
        canvas.drawPath(benchPath, benchPaint)

        // User data polygon
        val dataPath = Path()
        for (i in 0 until count) {
            val v = (items[i].second.coerceIn(15, 100) / 100f)
            val (x, y) = point(i, radius * v)
            if (i == 0) dataPath.moveTo(x, y) else dataPath.lineTo(x, y)
        }
        dataPath.close()

        val polyFill = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            style = Paint.Style.FILL
            color = fillColor
            alpha = 60
        }
        val polyStroke = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            style = Paint.Style.STROKE
            strokeWidth = 3.5f
            color = fillColor
        }
        canvas.drawPath(dataPath, polyFill)
        canvas.drawPath(dataPath, polyStroke)

        val lblPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            typeface = sansTypeface
            textSize = 21f
            color = labelColor
            textAlign = Paint.Align.CENTER
        }
        for (i in 0 until count) {
            val (lx, ly) = point(i, radius + 24f)
            canvas.drawText(items[i].first, lx, ly + 7f, lblPaint)
        }
    }

    private const val MAX_CACHED_POSTERS = 5

    /**
     * Compresses and writes [bitmap] to private cache (`shared_posters/`), pruning older posters.
     * Call from a background I/O dispatcher.
     */
    fun savePosterToCache(context: Context, bitmap: Bitmap): Result<File> {
        return try {
            val dir = File(context.cacheDir, "shared_posters").apply { mkdirs() }
            cleanupOldPosters(dir, keepCount = MAX_CACHED_POSTERS - 1)
            val file = File(dir, "moyun_checkin_${System.currentTimeMillis()}.png")
            FileOutputStream(file).use { out ->
                bitmap.compress(Bitmap.CompressFormat.PNG, 100, out)
            }
            Result.success(file)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    /**
     * Launches the Android share sheet for a previously cached poster [file].
     * Call from the main thread.
     */
    fun launchShareChooser(context: Context, file: File): Result<Unit> {
        return try {
            val uri = FileProvider.getUriForFile(
                context,
                "${context.packageName}.fileprovider",
                file
            )
            val shareIntent = Intent(Intent.ACTION_SEND).apply {
                type = "image/png"
                putExtra(Intent.EXTRA_STREAM, uri)
                putExtra(Intent.EXTRA_TEXT, "我在「墨韵正音」完成了今日普通话闯关打卡！")
                addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
            }
            val chooser = Intent.createChooser(shareIntent, "分享墨韵打卡海报").apply {
                addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            }
            context.startActivity(chooser)
            Result.success(Unit)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    fun sharePoster(context: Context, bitmap: Bitmap): Result<File> {
        val file = savePosterToCache(context, bitmap).getOrElse { return Result.failure(it) }
        launchShareChooser(context, file).getOrElse { return Result.failure(it) }
        return Result.success(file)
    }

    private fun cleanupOldPosters(dir: File, keepCount: Int) {
        val files = dir.listFiles { _, name ->
            name.startsWith("moyun_checkin_") && name.endsWith(".png")
        } ?: return
        if (files.size <= keepCount) return
        files.sortedByDescending { it.lastModified() }
            .drop(keepCount)
            .forEach { it.delete() }
    }
}
