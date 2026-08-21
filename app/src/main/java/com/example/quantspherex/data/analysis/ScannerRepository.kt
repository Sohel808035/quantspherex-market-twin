package com.example.quantspherex.data.analysis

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

    fun updateScan(text: String) {
        _latestScan.value = text
    }

    fun clear() {
        _latestScan.value = ""
    }
}
