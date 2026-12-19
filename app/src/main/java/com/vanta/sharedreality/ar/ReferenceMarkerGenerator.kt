package com.vanta.sharedreality.ar

import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.Paint
import android.graphics.RectF
import com.google.ar.core.AugmentedImageDatabase
import com.google.ar.core.Session
import kotlin.random.Random

object ReferenceMarkerGenerator {
    const val IMAGE_NAME = "vanta-reference-v1"
    const val PHYSICAL_WIDTH_METERS = 0.180f
    const val BITMAP_SIZE = 1024

    /** Deterministic, asymmetric, high-contrast artwork shared by both devices. Not a QR code. */
    fun createBitmap(): Bitmap {
        val bitmap = Bitmap.createBitmap(BITMAP_SIZE, BITMAP_SIZE, Bitmap.Config.ARGB_8888)
        val canvas = Canvas(bitmap)
        canvas.drawColor(android.graphics.Color.WHITE)
        val paint = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = android.graphics.Color.BLACK }
        val inset = 34f

        paint.style = Paint.Style.STROKE
        paint.strokeWidth = 18f
        canvas.drawRect(inset, inset, BITMAP_SIZE - inset, BITMAP_SIZE - inset, paint)
        paint.strokeWidth = 7f
        canvas.drawRect(66f, 66f, BITMAP_SIZE - 66f, BITMAP_SIZE - 66f, paint)
        paint.style = Paint.Style.FILL

        // Three deliberately different registration motifs establish orientation without QR semantics.
        canvas.drawCircle(170f, 170f, 62f, paint)
        paint.color = android.graphics.Color.WHITE
        canvas.drawCircle(170f, 170f, 25f, paint)
        paint.color = android.graphics.Color.BLACK
        canvas.drawRect(790f, 112f, 914f, 174f, paint)
        canvas.drawRect(852f, 174f, 914f, 298f, paint)
        canvas.drawCircle(170f, 850f, 58f, paint)
        canvas.drawRect(132f, 812f, 208f, 888f, paint)

        // Deterministic feature field. The asymmetrical motifs and irregular cells aid image tracking.
        val random = Random(0x56414E54)
        val cell = 34f
        val start = 190f
        for (row in 0 until 19) {
            for (column in 0 until 19) {
                val x = start + column * cell
                val y = start + row * cell
                if (random.nextFloat() > 0.43f) {
                    when (random.nextInt(4)) {
                        0 -> canvas.drawRect(x, y, x + 22f, y + 22f, paint)
                        1 -> canvas.drawCircle(x + 11f, y + 11f, random.nextInt(5, 12).toFloat(), paint)
                        2 -> {
                            paint.strokeWidth = random.nextInt(3, 8).toFloat()
                            canvas.drawLine(x, y + 4f, x + 23f, y + 18f, paint)
                        }
                        else -> {
                            val radius = random.nextInt(6, 12).toFloat()
                            canvas.drawRoundRect(RectF(x + 3f, y + 3f, x + 22f, y + 22f), radius, radius, paint)
                        }
                    }
                }
            }
        }

        // A large, off-centre geometric signature prevents rotational symmetry.
        paint.style = Paint.Style.STROKE
        paint.strokeWidth = 20f
        canvas.drawCircle(690f, 690f, 112f, paint)
        paint.style = Paint.Style.FILL
        canvas.drawRect(650f, 650f, 730f, 730f, paint)
        canvas.drawRect(610f, 690f, 770f, 710f, paint)
        paint.style = Paint.Style.STROKE
        paint.strokeWidth = 10f
        canvas.drawLine(260f, 760f, 520f, 890f, paint)
        canvas.drawLine(260f, 760f, 390f, 520f, paint)
        paint.style = Paint.Style.FILL
        return bitmap
    }

    fun createDatabase(session: Session, bitmap: Bitmap = createBitmap()): AugmentedImageDatabase =
        AugmentedImageDatabase(session).apply {
            addImage(IMAGE_NAME, bitmap, PHYSICAL_WIDTH_METERS)
        }
}
