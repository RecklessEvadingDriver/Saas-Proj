package com.pricehuntai.ui.chart

import android.content.Context
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.Paint
import android.util.AttributeSet
import android.view.View
import com.pricehuntai.data.remote.ProductDto

class PriceChartView @JvmOverloads constructor(context: Context, attrs: AttributeSet? = null) : View(context, attrs) {
    private val barPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = Color.parseColor("#7C4DFF") }
    private val bestPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = Color.parseColor("#00E5A8") }
    private val textPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = Color.WHITE; textSize = 28f }
    private var products: List<ProductDto> = emptyList()

    fun submitProducts(items: List<ProductDto>) {
        products = items.take(4)
        invalidate()
    }

    override fun onDraw(canvas: Canvas) {
        super.onDraw(canvas)
        if (products.isEmpty()) return
        val values = products.map { it.price.filter(Char::isDigit).toFloatOrNull() ?: 0f }.filter { it > 0f }
        if (values.isEmpty()) return
        val max = values.maxOrNull() ?: return
        val barWidth = width / (products.size * 2f)
        products.forEachIndexed { index, product ->
            val value = product.price.filter(Char::isDigit).toFloatOrNull() ?: 0f
            val barHeight = (height - 70f) * (value / max)
            val left = index * barWidth * 2f + barWidth / 2f
            val top = height - barHeight - 40f
            canvas.drawRoundRect(left, top, left + barWidth, height - 40f, 18f, 18f, if (index == 0) bestPaint else barPaint)
            canvas.drawText(product.platform.take(8), left, height - 8f, textPaint)
        }
    }
}
