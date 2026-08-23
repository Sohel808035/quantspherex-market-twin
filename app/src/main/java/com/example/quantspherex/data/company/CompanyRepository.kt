package com.example.quantspherex.data.company

import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class CompanyRepository @Inject constructor() {
    fun detectCompanies(text: String): List<DetectedCompany> {
        return CompanyDetector.detectCompanies(text)
    }
}
