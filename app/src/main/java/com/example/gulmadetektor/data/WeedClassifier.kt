package com.example.gulmadetektor.data

import android.content.Context
import android.graphics.Bitmap
import android.graphics.Color
import org.tensorflow.lite.support.image.ImageProcessor
import org.tensorflow.lite.support.image.TensorImage
import org.tensorflow.lite.support.image.ops.ResizeOp
import org.tensorflow.lite.task.vision.segmenter.ImageSegmenter
import org.tensorflow.lite.task.vision.segmenter.OutputType
import org.tensorflow.lite.task.vision.segmenter.Segmentation
import java.nio.ByteBuffer

class WeedClassifier(
    private val context: Context
) {
    private var imageSegmenter: ImageSegmenter? = null

    init {
        setupSegmenter()
    }

    private fun setupSegmenter() {
        val options = ImageSegmenter.ImageSegmenterOptions.builder()
            .setOutputType(OutputType.CATEGORY_MASK)
            .build()

        try {
            imageSegmenter = ImageSegmenter.createFromFileAndOptions(
                context,
                "gulma.tflite",
                options
            )
        } catch (e: IllegalStateException) {
            e.printStackTrace()
        } catch (e: Exception) {
            e.printStackTrace()
            throw RuntimeException("Failed to initialize segmenter: ${e.message}", e)
        }
    }

    fun segment(bitmap: Bitmap): List<Segmentation>? {
        if (imageSegmenter == null) {
            setupSegmenter()
        }

        val imageProcessor = ImageProcessor.Builder()
            .add(ResizeOp(256, 256, ResizeOp.ResizeMethod.BILINEAR)) // Assuming 256x256 or similar for segmentation
            .build()

        val image = TensorImage.fromBitmap(bitmap)
        val processedImage = imageProcessor.process(image)
        
        return imageSegmenter?.segment(processedImage)
    }
    
    // Helper to create the overlay bitmap
    fun createOverlay(original: Bitmap, segmentation: Segmentation): Pair<Bitmap, String> {
        val mask = segmentation.masks[0]
        val width = mask.width
        val height = mask.height
        val buffer = mask.buffer
        buffer.rewind()

        val overlay = Bitmap.createBitmap(width, height, Bitmap.Config.ARGB_8888)
        
        // Count pixels per label to find the dominant one (excluding background 0)
        val labelCounts = mutableMapOf<Int, Int>()
        val labels = segmentation.coloredLabels
        
        val pixels = IntArray(width * height)
        for (i in 0 until width * height) {
            val classIndex = buffer.get().toInt() and 0xFF
            
            if (classIndex > 0 && classIndex < labels.size) {
                // Use color from metadata if available, otherwise fallback
                val metadataColor = labels[classIndex].argb
                
                // If metadata has no color (e.g. 0), fallback to Green for index 1, Red for index 2
                val finalColor = if (metadataColor != 0) {
                     metadataColor
                } else {
                     when (classIndex) {
                         1 -> Color.GREEN
                         2 -> Color.RED
                         else -> Color.YELLOW
                     }
                }
                
                // Apply 50% opacity
                pixels[i] = Color.argb(128, Color.red(finalColor), Color.green(finalColor), Color.blue(finalColor))
                
                labelCounts[classIndex] = (labelCounts[classIndex] ?: 0) + 1
            } else {
                pixels[i] = Color.TRANSPARENT
            }
        }
        
        overlay.setPixels(pixels, 0, width, 0, 0, width, height)
        
        // Identify dominant label
        val dominantIndex = labelCounts.maxByOrNull { it.value }?.key ?: 0
        val labelName = if (dominantIndex < labels.size) labels[dominantIndex].displayName else "Gulma"

        // Resize overlay to match original if needed, or better:
        // The segmenter output might be different size than input bitmap.
        // For simplicity, we scale overlay to original.
        
        val scaledOverlay = Bitmap.createScaledBitmap(overlay, original.width, original.height, true)
        
        // Composite
        val result = Bitmap.createBitmap(original.width, original.height, Bitmap.Config.ARGB_8888)
        val canvas = android.graphics.Canvas(result)
        canvas.drawBitmap(original, 0f, 0f, null)
        canvas.drawBitmap(scaledOverlay, 0f, 0f, null)
        
        return Pair(result, labelName)
    }

    fun close() {
        imageSegmenter?.close()
    }
}
