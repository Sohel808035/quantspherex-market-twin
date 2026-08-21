package com.example.quantspherex.data.ocr

import android.content.Context
import android.graphics.Bitmap
import android.net.Uri
import android.util.Log
import com.google.mlkit.vision.common.InputImage
import com.google.mlkit.vision.text.TextRecognition
import com.google.mlkit.vision.text.latin.TextRecognizerOptions
import kotlinx.coroutines.suspendCancellableCoroutine
import javax.inject.Inject
import javax.inject.Singleton
import kotlin.coroutines.resume
import kotlin.coroutines.resumeWithException

@Singleton
class OcrManager @Inject constructor() {

    private val recognizer = TextRecognition.getClient(TextRecognizerOptions.DEFAULT_OPTIONS)

    /**
     * Recognizes text from an image URI using Google ML Kit Text Recognition v2.
     * Uses suspendCancellableCoroutine for robust lifecycle management.
     */
    suspend fun recognizeText(context: Context, imageUri: Uri): String = suspendCancellableCoroutine { continuation ->
        Log.d("OCR", "OCR_START")
        Log.d("OCR", "IMAGE_URI: $imageUri")
        try {
            val image = InputImage.fromFilePath(context, imageUri)
            recognizer.process(image)
                .addOnSuccessListener { visionText ->
                    val text = visionText.text
                    Log.d("OCR", "OCR_TEXT: $text")
                    continuation.resume(text)
                }
                .addOnFailureListener { e ->
                    Log.e("OCR", "OCR_FAILED: ${e.message}", e)
                    continuation.resumeWithException(e)
                }
        } catch (e: Exception) {
            Log.e("OCR", "OCR_ERROR: ${e.message}", e)
            continuation.resumeWithException(e)
        }
    }

    /**
     * Recognizes text from a Bitmap.
     */
    suspend fun recognizeTextFromBitmap(bitmap: Bitmap): String = suspendCancellableCoroutine { continuation ->
        Log.d("OCR", "OCR_START (Bitmap)")
        try {
            val image = InputImage.fromBitmap(bitmap, 0)
            recognizer.process(image)
                .addOnSuccessListener { visionText ->
                    val text = visionText.text
                    Log.d("OCR", "OCR_TEXT (Bitmap): $text")
                    continuation.resume(text)
                }
                .addOnFailureListener { e ->
                    Log.e("OCR", "OCR_FAILED (Bitmap): ${e.message}", e)
                    continuation.resumeWithException(e)
                }
        } catch (e: Exception) {
            Log.e("OCR", "OCR_ERROR (Bitmap): ${e.message}", e)
            continuation.resumeWithException(e)
        }
    }
}
