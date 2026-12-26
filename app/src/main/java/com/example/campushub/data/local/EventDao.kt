package com.example.campushub.data.local

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import kotlinx.coroutines.flow.Flow

@Dao
interface EventDao {
    @Query("SELECT * FROM events")
    fun getEvents(): Flow<List<EventEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertEvents(events: List<EventEntity>)

    @Query("DELETE FROM events")
    suspend fun clearAllEvents(): Int

    @Query("SELECT * FROM events WHERE id = :id")
    fun getEventById(id:String): Flow<EventEntity?>

    @Query("SELECT * FROM events WHERE title LIKE '%' || :query || '%'")
    fun searchEvents(query: String) : Flow<List<EventEntity>>
}