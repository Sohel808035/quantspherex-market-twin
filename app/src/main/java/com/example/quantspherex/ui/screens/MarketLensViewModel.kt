package com.example.quantspherex.ui.screens

import android.content.Context
import android.graphics.Bitmap
import android.net.Uri
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.google.mlkit.vision.common.InputImage
import com.google.mlkit.vision.text.TextRecognition
import com.google.mlkit.vision.text.latin.TextRecognizerOptions
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import javax.inject.Inject

data class MarketLensUiState(
    val isProcessing: Boolean = false,
    val detectedText: String? = null,
    val error: String? = null
)

@HiltViewModel
class MarketLensViewModel @Inject constructor() : ViewModel() {

    private val _uiState = MutableStateFlow(MarketLensUiState())
    val uiState: StateFlow<MarketLensUiState> = _uiState.asStateFlow()

    private val recognizer = TextRecognition.getClient(TextRecognizerOptions.DEFAULT_OPTIONS)

    fun processImage(uri: Uri, context: Context) {
        viewModelScope.launch {
            _uiState.value = _uiState.value.copy(isProcessing = true, error = null)
            try {
                val image = InputImage.fromFilePath(context, uri)
                recognizer.process(image)
                    .addOnSuccessListener { visionText ->
                        _uiState.value = _uiState.value.copy(
                            isProcessing = false,
                            detectedText = visionText.text
                        )
                    }
                    .addOnFailureListener { e ->
                        _uiState.value = _uiState.value.copy(
                            isProcessing = false,
                            error = e.message ?: "Failed to process image"
                        )
                    }
            } catch (e: Exception) {
                _uiState.value = _uiState.value.copy(
                    isProcessing = false,
                    error = e.message ?: "Unknown error"
                )
            }
        }
    }

    fun processBitmap(bitmap: Bitmap) {
        viewModelScope.launch {
            _uiState.value = _uiState.value.copy(isProcessing = true, error = null)
            val image = InputImage.fromBitmap(bitmap, 0)
            recognizer.process(image)
                .addOnSuccessListener { visionText ->
                    _uiState.value = _uiState.value.copy(
                        isProcessing = false,
                        detectedText = visionText.text
                    )
                }
                .addOnFailureListener { e ->
                    _uiState.value = _uiState.value.copy(
                        isProcessing = false,
                        error = e.message ?: "Failed to process image"
                    )
                }
        }
    }

    fun clearState() {
        _uiState.value = MarketLensUiState()
    }
}
