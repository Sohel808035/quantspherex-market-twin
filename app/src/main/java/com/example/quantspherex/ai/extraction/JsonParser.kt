package com.example.quantspherex.ai.extraction

import android.util.Log
import com.google.gson.Gson
import com.google.gson.JsonSyntaxException
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class JsonParser @Inject constructor() {
    private val gson = Gson()

    fun <T> parse(json: String, classOfT: Class<T>): Result<T> {
        return try {
            val cleanedJson = json
                .removeSurrounding("```json", "```")
                .removeSurrounding("```")
                .trim()
            
            val result = gson.fromJson(cleanedJson, classOfT)
            if (result != null) {
                Result.success(result)
            } else {
                Result.failure(Exception("Parsed object is null"))
            }
        } catch (e: JsonSyntaxException) {
            Log.e("JsonParser", "JSON Syntax Error: ${e.message}")
            Result.failure(e)
        } catch (e: Exception) {
            Log.e("JsonParser", "Parsing failed: ${e.message}")
            Result.failure(e)
        }
    }
}
