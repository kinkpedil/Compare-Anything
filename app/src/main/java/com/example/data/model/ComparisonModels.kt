package com.example.data.model

import com.squareup.moshi.Json
import com.squareup.moshi.JsonClass

@JsonClass(generateAdapter = true)
data class ItemScore(
    @param:Json(name = "item") val item: String = "",
    @param:Json(name = "score") val score: Double = 0.0,
    @param:Json(name = "reason") val reason: String = ""
)

@JsonClass(generateAdapter = true)
data class CategoryScore(
    @param:Json(name = "name") val name: String = "",
    @param:Json(name = "scores") val scores: List<ItemScore> = emptyList()
)

@JsonClass(generateAdapter = true)
data class ItemPoints(
    @param:Json(name = "item") val item: String = "",
    @param:Json(name = "points") val points: List<String> = emptyList()
)

@JsonClass(generateAdapter = true)
data class BestForItem(
    @param:Json(name = "item") val item: String = "",
    @param:Json(name = "description") val description: String = "",
    @param:Json(name = "reasons") val reasons: List<String> = emptyList()
)

@JsonClass(generateAdapter = true)
data class ComparisonResult(
    @param:Json(name = "title") val title: String = "",
    @param:Json(name = "summary") val summary: String = "",
    @param:Json(name = "winner") val winner: String = "",
    @param:Json(name = "winnerReason") val winnerReason: String = "",
    @param:Json(name = "categories") val categories: List<CategoryScore> = emptyList(),
    @param:Json(name = "whyExplanation") val whyExplanation: String = "",
    @param:Json(name = "strengths") val strengths: List<ItemPoints> = emptyList(),
    @param:Json(name = "weaknesses") val weaknesses: List<ItemPoints> = emptyList(),
    @param:Json(name = "bestFor") val bestFor: List<BestForItem> = emptyList(),
    @param:Json(name = "finalVerdict") val finalVerdict: String = "",
    @param:Json(name = "alternativeScenario") val alternativeScenario: String = "",
    @param:Json(name = "disclaimer") val disclaimer: String? = null
)

@JsonClass(generateAdapter = true)
data class ChatMessage(
    @param:Json(name = "id") val id: String = java.util.UUID.randomUUID().toString(),
    @param:Json(name = "sender") val sender: String = "user", // "user" or "ai"
    @param:Json(name = "text") val text: String = "",
    @param:Json(name = "timestamp") val timestamp: Long = System.currentTimeMillis()
)
