package com.example.quantspherex.ui.screens

import android.content.Context
import android.graphics.Bitmap
import android.net.Uri
import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.quantspherex.data.analysis.ScannerRepository
import com.example.quantspherex.data.ocr.OcrManager
import com.example.quantspherex.data.orchestrator.MarketOrchestrator
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import javax.inject.Inject

data class MarketLensUiState(
    val capturedImageUri: Uri? = null,
    val extractedText: String = "",
    val isLoading: Boolean = false,
    val isAnalysisComplete: Boolean = false,
    val error: String? = null
)

@HiltViewModel
class MarketLensViewModel @Inject constructor(
    private val ocrManager: OcrManager,
    private val scannerRepository: ScannerRepository,
    private val orchestrator: MarketOrchestrator
) : ViewModel() {

    private val _uiState = MutableStateFlow(MarketLensUiState())
    val uiState: StateFlow<MarketLensUiState> = _uiState.asStateFlow()

    fun processImage(uri: Uri, context: Context) {
        Log.d("QuantSphereX", "PROCESS_IMAGE_START | Uri: $uri")
        viewModelScope.launch {
            _uiState.value = _uiState.value.copy(
                capturedImageUri = uri,
                isLoading = true,
                error = null,
                isAnalysisComplete = false,
                extractedText = ""
            )
            try {
                // 1. ML Kit OCR
                Log.d("QuantSphereX", "OCR_START")
                val text = ocrManager.recognizeText(context, uri)
                Log.d("QuantSphereX", "OCR_SUCCESS | Text length: ${text.length}")
                
                // 2. AI Orchestration (Immediate)
                Log.d("QuantSphereX", "ORCHESTRATION_START")
                val result = orchestrator.analyzeNews(text)
                
                if (result != null) {
                    Log.d("QuantSphereX", "ORCHESTRATION_SUCCESS | Result Company: ${result.company}")
                    scannerRepository.updateAiResult(result)
                    _uiState.value = _uiState.value.copy(
                        isLoading = false,
                        extractedText = text,
                        isAnalysisComplete = true
                    )
                } else {
                    Log.e("QuantSphereX", "ORCHESTRATION_FAILED | Result is null")
                    _uiState.value = _uiState.value.copy(
                        isLoading = false,
                        error = "Market intelligence could not be deciphered. Please ensure text is clear."
                    )
                }
            } catch (e: Exception) {
                Log.e("QuantSphereX", "PIPELINE_FAILED: ${e.message}")
                _uiState.value = _uiState.value.copy(
                    isLoading = false,
                    error = "Process failed: ${e.message}"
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
