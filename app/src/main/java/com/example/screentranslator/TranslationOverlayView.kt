package com.example.screentranslator

import android.content.Context
import android.graphics.*
import android.text.Layout
import android.text.StaticLayout
import android.text.TextPaint
import android.view.View

data class TranslatedBlock(
    val rect: Rect,
    val translatedText: String,
    val bgColor: Int,
    val textColor: Int
)

class TranslationOverlayView(context: Context) : View(context) {

    var blocks: List<TranslatedBlock> = emptyList()
        set(value) {
            field = value
            invalidate()
        }

    private val bgPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply { style = Paint.Style.FILL }
    private val textPaint = TextPaint(Paint.ANTI_ALIAS_FLAG).apply {
        typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
    }

    override fun onDraw(canvas: Canvas) {
        super.onDraw(canvas)
        for (block in blocks) {
            val r = block.rect
            bgPaint.color = block.bgColor
            canvas.drawRoundRect(
                RectF(r.left - 4f, r.top - 2f, r.right + 4f, r.bottom + 2f),
                6f, 6f, bgPaint
            )

            textPaint.color = block.textColor
            var fontSize = (r.height() * 0.72f).coerceIn(18f, 52f)
            var staticLayout: StaticLayout

            while (fontSize > 14f) {
                textPaint.textSize = fontSize
                staticLayout = StaticLayout.Builder.obtain(
                    block.translatedText, 0, block.translatedText.length, textPaint, r.width().coerceAtLeast(10)
                ).setAlignment(Layout.Alignment.ALIGN_NORMAL).build()

                if (staticLayout.height <= r.height() + 12) break
                fontSize -= 2f
            }

            textPaint.textSize = fontSize
            staticLayout = StaticLayout.Builder.obtain(
                block.translatedText, 0, block.translatedText.length, textPaint, r.width().coerceAtLeast(10)
            ).setAlignment(Layout.Alignment.ALIGN_NORMAL).build()

            canvas.save()
            canvas.translate(r.left.toFloat(), r.top.toFloat())
            staticLayout.draw(canvas)
            canvas.restore()
        }
    }
}
