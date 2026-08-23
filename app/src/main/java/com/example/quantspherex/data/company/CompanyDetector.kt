package com.example.quantspherex.data.company

import android.util.Log

data class DetectedCompany(
    val company: Company,
    val confidence: Int,
    val matchedText: String
)

object CompanyDetector {

    fun detectCompanies(text: String): List<DetectedCompany> {
        Log.d("QuantSphereX", "COMPANY_DETECTION_START")
        if (text.isBlank()) return emptyList()

        val normalizedText = text.lowercase()
            .replace(Regex("[^a-z0-9 ]"), " ")
            .replace(Regex("\\s+"), " ")

        val detected = mutableListOf<DetectedCompany>()

        for (company in CompanyDatabase.companies) {
            var bestMatch: String? = null
            var bestConfidence = 0

            // 1. Exact Name Matching (High confidence)
            if (normalizedText.contains(company.name.lowercase())) {
                bestMatch = company.name
                bestConfidence = 98
            }

            // 2. Alias Matching
            for (alias in company.aliases) {
                val lowerAlias = alias.lowercase()
                if (normalizedText.contains(lowerAlias)) {
                    val confidence = if (lowerAlias.length > 3) 90 else 80
                    if (confidence > bestConfidence) {
                        bestMatch = alias
                        bestConfidence = confidence
                    }
                }
            }

            if (bestMatch != null) {
                Log.d("QuantSphereX", "COMPANY_MATCH_FOUND | Symbol: ${company.symbol} | Match: $bestMatch")
                detected.add(DetectedCompany(company, bestConfidence, bestMatch))
            }
        }

        val result = detected.sortedByDescending { it.confidence }
        Log.d("QuantSphereX", "COMPANY_DETECTION_COMPLETE | Found: ${result.size}")
        return result
    }
}
