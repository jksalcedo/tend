package com.jksalcedo.tend.domain.usecase

import com.jksalcedo.tend.domain.model.CheckInRecord
import com.jksalcedo.tend.domain.model.InteractionType
import com.jksalcedo.tend.domain.model.Person
import com.jksalcedo.tend.domain.repository.CheckInHistoryRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import java.time.Clock
import java.time.Instant
import java.time.LocalDate
import java.time.ZoneId

class CheckInUseCaseTest {
    private val zone = ZoneId.of("Europe/Rome")
    private val clock = Clock.fixed(Instant.parse("2026-03-30T12:00:00Z"), zone)
    private val today = LocalDate.now(clock)
    private fun start(date: LocalDate) = date.atStartOfDay(zone).toInstant().toEpochMilli()
    private fun person() = Person(
        name = "Test", photoUri = null, frequencyDays = 7,
        lastContactedAt = clock.millis(), nextReminderAt = start(today.plusDays(7))
    )

    @Test
    fun `first backdated log stores local date and methods and recalculates reminder across DST`() = runBlocking {
        val people = FakePersonRepository()
        val p = people.seed(person())
        val history = RecordingHistory()
        val date = today.minusDays(2)
        val types = setOf(InteractionType.CALL, InteractionType.MESSAGE, InteractionType.MEETUP)
        CheckInUseCase(people, history, clock)(p.id, date, types, "Coffee")
        val record = history.records.value.single()
        assertEquals(start(date), record.timestamp)
        assertEquals(types, record.interactionTypes)
        assertEquals("Coffee", record.note)
        assertEquals(start(date), people.getPersonById(p.id)?.lastContactedAt)
        assertEquals(start(date.plusDays(7)), people.getPersonById(p.id)?.nextReminderAt)
    }

    @Test
    fun `older and same day logs do not reset a newer reminder`() = runBlocking {
        val people = FakePersonRepository()
        val p = people.seed(person())
        val history = RecordingHistory()
        val useCase = CheckInUseCase(people, history, clock)
        useCase(p.id, today, setOf(InteractionType.CALL))
        val afterToday = people.getPersonById(p.id)
        useCase(p.id, today.minusDays(4), setOf(InteractionType.MEETUP))
        useCase(p.id, today, setOf(InteractionType.MESSAGE))
        assertEquals(afterToday, people.getPersonById(p.id))
        assertEquals(3, history.records.value.size)
        assertEquals(clock.millis(), afterToday?.lastContactedAt)
    }

    @Test
    fun `newer logged date updates reminder`() = runBlocking {
        val people = FakePersonRepository()
        val p = people.seed(person())
        val history = RecordingHistory()
        val useCase = CheckInUseCase(people, history, clock)
        useCase(p.id, today.minusDays(4))
        useCase(p.id, today.minusDays(1))
        assertEquals(start(today.minusDays(1)), people.getPersonById(p.id)?.lastContactedAt)
        assertEquals(start(today.plusDays(6)), people.getPersonById(p.id)?.nextReminderAt)
    }

    @Test
    fun `future dates are rejected before writes`() = runBlocking {
        val people = FakePersonRepository()
        val p = people.seed(person())
        val history = RecordingHistory()
        val failure = runCatching { CheckInUseCase(people, history, clock)(p.id, today.plusDays(1)) }
        assertTrue(failure.exceptionOrNull() is IllegalArgumentException)
        assertTrue(history.records.value.isEmpty())
        assertEquals(p, people.getPersonById(p.id))
    }

    @Test
    fun `method encoding reads legacy single values and round trips multiple values`() {
        val types = setOf(InteractionType.CALL, InteractionType.MESSAGE, InteractionType.MEETUP)
        assertEquals(types, InteractionType.decode(InteractionType.encode(types)))
        assertEquals(setOf(InteractionType.CALL), InteractionType.decode("CALL"))
        assertTrue(InteractionType.decode(null).isEmpty())
        assertEquals(null, InteractionType.encode(emptySet()))
    }

    private class RecordingHistory : CheckInHistoryRepository {
        val records = MutableStateFlow<List<CheckInRecord>>(emptyList())
        override suspend fun recordCheckIn(personId: Long, timestamp: Long, interactionTypes: Set<InteractionType>, note: String?) {
            records.value = records.value + CheckInRecord(
                id = records.value.size.toLong() + 1, personId = personId,
                timestamp = timestamp, interactionTypes = interactionTypes, note = note
            )
        }
        override fun getHistoryForPerson(personId: Long): Flow<List<CheckInRecord>> =
            records.map { list -> list.filter { it.personId == personId } }
        override fun getUniquePeopleCheckedInCountSince(sinceTimestamp: Long): Flow<Int> =
            records.map { list -> list.filter { it.timestamp >= sinceTimestamp }.map { it.personId }.distinct().size }
        override suspend fun deleteCheckIn(id: Long) {
            records.value = records.value.filterNot { it.id == id }
        }
    }
}
