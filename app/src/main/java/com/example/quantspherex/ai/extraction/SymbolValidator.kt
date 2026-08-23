package com.example.quantspherex.ai.extraction

import android.util.Log
import com.example.quantspherex.data.remote.MarketRepository
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class SymbolValidator @Inject constructor(
    private val marketRepository: MarketRepository
) {

    /**
     * Validates a symbol against Yahoo Finance.
     * If invalid, tries exchange variations (e.g., adding .NS for NSE).
     */
    suspend fun validateSymbol(symbol: String): ValidationResult {
        Log.d("QuantSphereX", "VALIDATE_SYMBOL_START | Input: $symbol")
        if (symbol.isBlank()) {
            Log.w("QuantSphereX", "VALIDATE_SYMBOL | Input is blank")
            return ValidationResult.Invalid
        }

        // 1. Direct Validation
        var currentSymbol = symbol.uppercase()
        if (checkSymbol(currentSymbol)) {
            Log.d("QuantSphereX", "SYMBOL_VALIDATED | $currentSymbol")
            return ValidationResult.Valid(currentSymbol)
        }

        // 2. Try variations (common for Indian markets in this project)
        val variations = listOf("$currentSymbol.NS", "$currentSymbol.BO")
        for (variation in variations) {
            if (checkSymbol(variation)) {
                Log.d("QuantSphereX", "SYMBOL_VALIDATED_VARIATION | $variation")
                return ValidationResult.Valid(variation)
            }
        }

        Log.e("QuantSphereX", "SYMBOL_INVALID | Could not validate $symbol")
        return ValidationResult.Invalid
    }

    private suspend fun checkSymbol(symbol: String): Boolean {
        return marketRepository.getQuote(symbol).isSuccess
    }

    sealed class ValidationResult {
        data class Valid(val symbol: String) : ValidationResult()
        object Invalid : ValidationResult()
    }
}
