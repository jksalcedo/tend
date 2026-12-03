package com.jksalcedo.tend.data.local

import androidx.room.Room
import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.platform.app.InstrumentationRegistry
import com.jksalcedo.tend.data.local.entity.CheckInHistoryEntity
import com.jksalcedo.tend.data.local.entity.PersonEntity
import com.jksalcedo.tend.data.repository.CheckInHistoryRepositoryImpl
import com.jksalcedo.tend.domain.model.InteractionType
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Test
import org.junit.runner.RunWith
import java.time.LocalDate
import java.time.ZoneId

@RunWith(AndroidJUnit4::class)
class DailyInteractionTest {
    @Test
    fun mergesMethodsAndLegacyRowsForOnePersonAndDay() = runBlocking {
        val db = Room.inMemoryDatabaseBuilder(
            InstrumentationRegistry.getInstrumentation().targetContext,
            AppDatabase::class.java
        ).build()
        try {
            for (id in 1L..2L) {
                db.checkInDao().insertPerson(PersonEntity(
                    id = id, name = "Person $id", photoUri = null,
                    frequencyDays = 7, lastContactedAt = 0, nextReminderAt = 0
                ))
            }
            val dao = db.checkInHistoryDao()
            val history = CheckInHistoryRepositoryImpl(dao)
            val zone = ZoneId.systemDefault()
            val date = LocalDate.of(2026, 3, 29)
            val day = date.atStartOfDay(zone).toInstant().toEpochMilli()
            val tomorrow = date.plusDays(1).atStartOfDay(zone).toInstant().toEpochMilli()
            dao.insertCheckIn(CheckInHistoryEntity(personId = 1, timestamp = day + 1000, interactionType = "CALL", note = "First"))
            dao.insertCheckIn(CheckInHistoryEntity(personId = 1, timestamp = day + 2000, interactionType = "MESSAGE", note = "Second"))
            history.recordCheckIn(1, day, setOf(InteractionType.MEETUP, InteractionType.CALL), "Third")
            history.recordCheckIn(1, day, setOf(InteractionType.CALL), null)
            history.recordCheckIn(1, tomorrow, setOf(InteractionType.VIDEO_CALL), null)
            history.recordCheckIn(2, day, setOf(InteractionType.OTHER), null)
            val records = history.getHistoryForPerson(1).first()
            assertEquals(2, records.size)
            assertEquals(setOf(InteractionType.VIDEO_CALL), records[0].interactionTypes)
            assertEquals(setOf(InteractionType.CALL, InteractionType.MESSAGE, InteractionType.MEETUP), records[1].interactionTypes)
            assertEquals("First\nSecond\nThird", records[1].note)
            assertEquals(day + 2000, records[1].timestamp)
            assertEquals(1, history.getHistoryForPerson(2).first().size)
            history.deleteCheckIn(records[1].id)
            assertEquals(1, history.getHistoryForPerson(1).first().size)
        } finally {
            db.close()
        }
    }
}
