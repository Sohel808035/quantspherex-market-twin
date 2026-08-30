package com.example.quantspherex.data.remote

import com.google.gson.annotations.SerializedName

data class GroqChatRequest(
    @SerializedName("model") val model: String = "llama-3.3-70b-versatile",
    @SerializedName("temperature") val temperature: Double = 0.2,
    @SerializedName("messages") val messages: List<GroqMessage>,
    @SerializedName("response_format") val responseFormat: GroqResponseFormat? = GroqResponseFormat("json_object")
)

data class GroqMessage(
    @SerializedName("role") val role: String,
    @SerializedName("content") val content: String
)

data class GroqResponseFormat(
    @SerializedName("type") val type: String = "json_object"
)

data class GroqChatResponse(
    @SerializedName("id") val id: String?,
    @SerializedName("choices") val choices: List<GroqChoice>?
)

data class GroqChoice(
    @SerializedName("index") val index: Int?,
    @SerializedName("message") val message: GroqMessage?,
    @SerializedName("finish_reason") val finishReason: String?
)
