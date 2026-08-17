package com.example.data.repository

import com.example.data.local.ComparisonDao
import com.example.data.local.ComparisonEntity
import com.example.data.model.ChatMessage
import com.example.data.model.ComparisonResult
import com.example.data.remote.GeminiApiClient
import kotlinx.coroutines.flow.Flow

class ComparisonRepository(private val comparisonDao: ComparisonDao) {

    val allHistory: Flow<List<ComparisonEntity>> = comparisonDao.getAllHistory()
    val favorites: Flow<List<ComparisonEntity>> = comparisonDao.getFavorites()

    suspend fun compare(
        items: List<String>,
        userContext: String?,
        language: String
    ): Result<Pair<ComparisonResult, Long>> {
        return try {
            val result = GeminiApiClient.compareItems(items, userContext, language)
            val jsonAdapter = GeminiApiClient.moshi.adapter(ComparisonResult::class.java)
            val resultJson = jsonAdapter.toJson(result)

            val entity = ComparisonEntity(
                title = result.title.ifBlank { items.joinToString(" vs ") },
                itemsSummary = items.joinToString(" vs "),
                userContext = userContext,
                winner = result.winner,
                winnerReason = result.winnerReason,
                resultJson = resultJson,
                isFavorite = false,
                createdAt = System.currentTimeMillis()
            )
            val insertedId = comparisonDao.insert(entity)
            Result.success(Pair(result, insertedId))
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun askAi(
        comparison: ComparisonResult,
        userQuestion: String,
        history: List<ChatMessage>,
        language: String
    ): Result<String> {
        return try {
            val answer = GeminiApiClient.askAiAboutComparison(comparison, userQuestion, history, language)
            Result.success(answer)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun parseEntityToResult(entity: ComparisonEntity): ComparisonResult? {
        return try {
            val jsonAdapter = GeminiApiClient.moshi.adapter(ComparisonResult::class.java)
            jsonAdapter.fromJson(entity.resultJson)
        } catch (e: Exception) {
            null
        }
    }

    suspend fun toggleFavorite(id: Long, isFavorite: Boolean) {
        comparisonDao.updateFavorite(id, isFavorite)
    }

    suspend fun deleteComparison(id: Long) {
        comparisonDao.deleteById(id)
    }

    suspend fun clearAllHistory() {
        comparisonDao.clearAll()
    }
}
