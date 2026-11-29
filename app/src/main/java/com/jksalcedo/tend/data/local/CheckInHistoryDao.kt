package com.jksalcedo.tend.data.local

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Transaction
import com.jksalcedo.tend.domain.model.InteractionType
import com.jksalcedo.tend.data.local.entity.CheckInHistoryEntity
import kotlinx.coroutines.flow.Flow

@Dao
abstract class CheckInHistoryDao {
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    abstract suspend fun insertCheckIn(history: CheckInHistoryEntity)

    @Query("SELECT * FROM check_in_history WHERE personId = :personId AND timestamp >= :start AND timestamp < :end ORDER BY timestamp, id")
    abstract suspend fun getLogsForDay(personId: Long, start: Long, end: Long): List<CheckInHistoryEntity>

    // Serialize the read/merge/write so two saves cannot create separate daily logs.
    @Transaction
    open suspend fun mergeDailyLog(history: CheckInHistoryEntity, start: Long, end: Long) {
        val existing = getLogsForDay(history.personId, start, end)
        val all = existing + history
        val methods = all.flatMap { InteractionType.decode(it.interactionType) }.toSet()
        val notes = all.mapNotNull { it.note?.trim()?.takeIf(String::isNotEmpty) }.distinct()
        insertCheckIn(history.copy(
            id = existing.firstOrNull()?.id ?: 0L,
            timestamp = all.maxOf { it.timestamp },
            interactionType = InteractionType.encode(methods),
            note = notes.joinToString("\n").ifEmpty { null }
        ))
        existing.drop(1).forEach { deleteCheckIn(it.id) }
    }

    // Gets the count of unique people checked in with since the given timestamp
    @Query("SELECT COUNT(DISTINCT personId) FROM check_in_history WHERE timestamp >= :sinceTimestamp")
    abstract fun getUniquePeopleCheckedInCountSince(sinceTimestamp: Long): Flow<Int>

    @Query("SELECT * FROM check_in_history WHERE personId = :personId ORDER BY timestamp DESC")
    abstract fun getHistoryForPerson(personId: Long): Flow<List<CheckInHistoryEntity>>

    @Query("DELETE FROM check_in_history WHERE id = :id")
    abstract suspend fun deleteCheckIn(id: Long)
}
