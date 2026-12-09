package com.example.globoauto

import android.graphics.Bitmap
import android.graphics.Color

object GameVision {

    fun analyze(bitmap: Bitmap): Int {
        val width = bitmap.width
        val height = bitmap.height

        val y = (height * 0.70f).toInt()

        val positions = listOf(
            (width * 0.20f).toInt(),
            (width * 0.50f).toInt(),
            (width * 0.80f).toInt()
        )

        var bestDirection = 0
        var bestScore = Int.MIN_VALUE

        for (x in positions) {
            var green = 0
            var purple = 0
            var obstacle = 0

            for (offset in -20..20 step 4) {
                val px = (x + offset).coerceIn(0, width - 1)
                val py = y.coerceIn(0, height - 1)

                val color = bitmap.getPixel(px, py)

                val r = Color.red(color)
                val g = Color.green(color)
                val b = Color.blue(color)

                if (g > r * 1.3 && g > b * 1.2) {
                    green++
                } else if (r > g * 1.2 && b > g * 1.2) {
                    purple++
                } else if (
                    r > 100 && g > 100 && b > 100
                ) {
                    obstacle++
                }
            }

            val score = purple * 3 + green - obstacle * 2

            if (score > bestScore) {
                bestScore = score
                bestDirection = when (x) {
                    positions[0] -> -1
                    positions[2] -> 1
                    else -> 0
                }
            }
        }

        return bestDirection
    }
}
