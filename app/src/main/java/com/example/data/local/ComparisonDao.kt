package com.example.data.local

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import kotlinx.coroutines.flow.Flow

@Dao
interface ComparisonDao {

    @Query("SELECT * FROM comparisons ORDER BY createdAt DESC")
    fun getAllHistory(): Flow<List<ComparisonEntity>>

    @Query("SELECT * FROM comparisons WHERE isFavorite = 1 ORDER BY createdAt DESC")
    fun getFavorites(): Flow<List<ComparisonEntity>>

    @Query("SELECT * FROM comparisons WHERE id = :id LIMIT 1")
    suspend fun getById(id: Long): ComparisonEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(entity: ComparisonEntity): Long

    @Query("UPDATE comparisons SET isFavorite = :isFavorite WHERE id = :id")
    suspend fun updateFavorite(id: Long, isFavorite: Boolean)

    @Query("DELETE FROM comparisons WHERE id = :id")
    suspend fun deleteById(id: Long)

    @Query("DELETE FROM comparisons")
    suspend fun clearAll()
}
