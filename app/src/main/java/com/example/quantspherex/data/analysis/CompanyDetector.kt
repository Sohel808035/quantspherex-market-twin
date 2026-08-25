package com.example.quantspherex.data.analysis

/**
 * Represents a company identified within a scanned text stream.
 */
data class DetectedCompany(
    val symbol: String,
    val name: String
)

/**
 * Offline intelligence engine for identifying high-impact Indian companies.
 * Optimized for OCR text which may contain noise, missing spaces, or punctuation.
 */
object CompanyDetector {

    private val companyLibrary = listOf(
        CompanyMetadata("RELIANCE", "Reliance Industries", listOf("RELIANCE", "RIL")),
        CompanyMetadata("TCS", "Tata Consultancy Services", listOf("TCS", "TATA CONSULTANCY")),
        CompanyMetadata("HDFCBANK", "HDFC Bank", listOf("HDFC BANK", "HDFC")),
        CompanyMetadata("INFY", "Infosys", listOf("INFOSYS", "INFY")),
        CompanyMetadata("ICICIBANK", "ICICI Bank", listOf("ICICI BANK", "ICICI")),
        CompanyMetadata("SBIN", "State Bank of India", listOf("SBI", "STATE BANK", "SBIN")),
        CompanyMetadata("MARUTI", "Maruti Suzuki", listOf("MARUTI SUZUKI", "MARUTI")),
        CompanyMetadata("BHARTIARTL", "Bharti Airtel", listOf("BHARTI AIRTEL", "AIRTEL")),
        CompanyMetadata("ITC", "ITC Limited", listOf("ITC")),
        CompanyMetadata("LT", "Larsen & Toubro", listOf("L&T", "LARSEN", "LOUBRO")),
        CompanyMetadata("RBI", "Reserve Bank of India", listOf("RBI", "RESERVE BANK")),
        CompanyMetadata("ADANI", "Adani Enterprises", listOf("ADANI")),
        CompanyMetadata("WIPRO", "Wipro Limited", listOf("WIPRO")),
        CompanyMetadata("JIO", "Reliance Jio", listOf("JIO", "JIOHOME"))
    )

    /**
     * Detects companies within the provided text string.
     * Uses fuzzy containment checks to handle messy OCR data.
     *
     * @param text The raw text extracted via OCR.
     * @return A list of unique [DetectedCompany] objects.
     */
    fun detectCompanies(text: String): List<DetectedCompany> {
        if (text.isBlank()) return emptyList()

        val detected = mutableSetOf<DetectedCompany>()
        // Normalize text: Uppercase and remove excessive noise/punctuation for matching
        val normalizedText = text.uppercase()
            .replace(Regex("[^A-Z0-9& ]"), " ") // Keep only alphanumeric, ampersand and spaces
            .replace(Regex("\\s+"), " ")         // Collapse multiple spaces

        for (company in companyLibrary) {
            for (keyword in company.keywords) {
                val upperKeyword = keyword.uppercase()
                
                // OCR Optimization: 
                // 1. Check for exact word with boundaries (Regex)
                // 2. Fallback to simple contains if keyword is long (> 3 chars) to handle missing spaces
                val wordBoundaryRegex = Regex("\\b${Regex.escape(upperKeyword)}\\b")
                
                if (normalizedText.contains(wordBoundaryRegex) || 
                   (upperKeyword.length > 3 && normalizedText.contains(upperKeyword))) {
                    detected.add(DetectedCompany(company.symbol, company.name))
                    break 
                }
            }
        }

        return detected.toList()
    }

    private data class CompanyMetadata(
        val symbol: String,
        val name: String,
        val keywords: List<String>
    )
}
