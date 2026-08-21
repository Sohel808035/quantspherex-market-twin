package com.example.quantspherex.ui.screens

import android.content.Context
import android.graphics.Bitmap
import android.net.Uri
import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.quantspherex.data.analysis.ScannerRepository
import com.example.quantspherex.data.ocr.OcrManager
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import javax.inject.Inject

data class MarketLensUiState(
    val capturedImageUri: Uri? = null,
    val extractedText: String = "",
    val isLoading: Boolean = false,
    val error: String? = null
)

@HiltViewModel
class MarketLensViewModel @Inject constructor(
    private val ocrManager: OcrManager,
    private val scannerRepository: ScannerRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow(MarketLensUiState())
    val uiState: StateFlow<MarketLensUiState> = _uiState.asStateFlow()

    fun processImage(uri: Uri, context: Context) {
        viewModelScope.launch {
            _uiState.value = _uiState.value.copy(
                capturedImageUri = uri,
                isLoading = true,
                error = null,
                extractedText = ""
            )
            try {
                val text = ocrManager.recognizeText(context, uri)
                Log.d("AI_LOADING", "OCR_TEXT_RECEIVED | Size: ${text.length}")
                
                // Update Repository (The data bridge)
                scannerRepository.updateScan(text)
                
                _uiState.value = _uiState.value.copy(
                    isLoading = false,
                    extractedText = text
                )
            } catch (e: Exception) {
                Log.e("AI_LOADING", "OCR_FAILED: ${e.message}")
                _uiState.value = _uiState.value.copy(
                    isLoading = false,
                    error = e.message ?: "Failed to process image"
                )
            }
        }
    }

    fun processBitmap(bitmap: Bitmap) {
        viewModelScope.launch {
            _uiState.value = _uiState.value.copy(
                isLoading = true,
                error = null,
                extractedText = ""
            )
            try {
                val text = ocrManager.recognizeTextFromBitmap(bitmap)
                Log.d("AI_LOADING", "OCR_TEXT_RECEIVED (Bitmap) | Size: ${text.length}")
                
                // Update Repository
                scannerRepository.updateScan(text)

                _uiState.value = _uiState.value.copy(
                    isLoading = false,
                    extractedText = text
                )
            } catch (e: Exception) {
                Log.e("AI_LOADING", "OCR_FAILED (Bitmap): ${e.message}")
                _uiState.value = _uiState.value.copy(
                    isLoading = false,
                    error = e.message ?: "Failed to process image"
                )
            }
        }
    }

    fun clearState() {
        _uiState.value = MarketLensUiState()
    }
}
