package com.example.quantspherex.data.analysis

import com.example.quantspherex.data.orchestrator.AiResult
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import javax.inject.Inject
import javax.inject.Singleton

/**
 * Singleton repository to bridge OCR data between the camera lens and the analysis engine.
 * Ensures 100% reliability for large text blobs.
 */
@Singleton
class ScannerRepository @Inject constructor() {

    private val _latestScan = MutableStateFlow("")
    val latestScan: StateFlow<String> = _latestScan.asStateFlow()

    private val _primarySymbol = MutableStateFlow<String?>(null)
    val primarySymbol: StateFlow<String?> = _primarySymbol.asStateFlow()

    private val _latestAiResult = MutableStateFlow<AiResult?>(null)
    val latestAiResult: StateFlow<AiResult?> = _latestAiResult.asStateFlow()

    fun updateScan(text: String) {
        _latestScan.value = text
    }

    fun updatePrimarySymbol(symbol: String?) {
        _primarySymbol.value = symbol
    }

    fun updateAiResult(result: AiResult?) {
        _latestAiResult.value = result
        _primarySymbol.value = result?.symbol
    }

    fun clear() {
        _latestScan.value = ""
        _primarySymbol.value = null
        _latestAiResult.value = null
    }
}
