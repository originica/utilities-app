package com.example.utilitiesapp

import android.content.Context
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.Matrix
import android.graphics.Paint
import android.util.AttributeSet
import android.util.Log
import android.view.View
import android.widget.ImageView
import com.google.mlkit.vision.text.Text

class OverlayView(context: Context, attrs: AttributeSet?) : View(context, attrs) {
    private val paint = Paint().apply {
        color = Color.RED
        textSize = 48f
        style = Paint.Style.FILL
    }

    private var textBlocks: List<Text.TextBlock> = emptyList()
    private var imageView: ImageView? = null
    private var imageWidth: Int = 0
    private var imageHeight: Int = 0

    fun setTextBlocks(blocks: List<Text.TextBlock>, imgView: ImageView, imgW: Int, imgH: Int) {
        textBlocks = blocks
        imageView = imgView
        imageWidth = imgW
        imageHeight = imgH

        invalidate()
    }

    override fun onDraw(canvas: Canvas) {

        super.onDraw(canvas)
        Log.d("OVERLAY", "onDraw: ")


        canvas.drawText("DEBUG DRAW", 100f, 100f, paint)

        if (textBlocks.isEmpty() || imageView == null) return

        val matrixValues = FloatArray(9)
        imageView!!.imageMatrix.getValues(matrixValues)

        val scaleX = matrixValues[Matrix.MSCALE_X]
        val scaleY = matrixValues[Matrix.MSCALE_Y]
        val transX = matrixValues[Matrix.MTRANS_X]
        val transY = matrixValues[Matrix.MTRANS_Y]

        for (block in textBlocks) {
            for (line in block.lines) {
                val rect = line.boundingBox ?: continue

                val left = rect.left * scaleX + transX
                val bottom = rect.bottom * scaleY + transY
                Log.d("DRAWING", "text: ${line.text}")
                canvas.drawText(line.text, left, bottom, paint)
            }
        }
    }
}
