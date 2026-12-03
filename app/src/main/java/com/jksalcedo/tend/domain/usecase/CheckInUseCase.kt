package com.jksalcedo.tend.domain.usecase

import com.jksalcedo.tend.domain.model.InteractionType
import com.jksalcedo.tend.domain.repository.CheckInHistoryRepository
import com.jksalcedo.tend.domain.repository.PersonRepository
import kotlinx.coroutines.flow.first
import java.time.Clock
import java.time.Instant
import java.time.LocalDate
import kotlin.random.Random

class CheckInUseCase(
    private val repository: PersonRepository,
    private val historyRepository: CheckInHistoryRepository,
    private val clock: Clock = Clock.systemDefaultZone()
) {
    suspend operator fun invoke(
        personId: Long,
        date: LocalDate = LocalDate.now(clock),
        interactionTypes: Set<InteractionType> = emptySet(),
        note: String? = null
    ) {
        val now = clock.instant()
        val today = now.atZone(clock.zone).toLocalDate()
        require(!date.isAfter(today)) { "Interaction date cannot be in the future" }
        val person = repository.getPersonById(personId) ?: return
        val timestamp = if (date == today) now.toEpochMilli()
            else date.atStartOfDay(clock.zone).toInstant().toEpochMilli()
        val previousLogs = historyRepository.getHistoryForPerson(personId).first()

        historyRepository.recordCheckIn(personId, timestamp, interactionTypes, note)

        // New/imported connections have an initial lastContactedAt even before any log.
        // The first actual log replaces that baseline. Subsequent logs only move the
        // reminder forward when the selected day is more recent.
        val lastDay = Instant.ofEpochMilli(person.lastContactedAt).atZone(clock.zone).toLocalDate()
        if (previousLogs.isNotEmpty() && !date.isAfter(lastDay)) return

        val floatDays = person.reminderWindowDays
        val finalDays = if (floatDays > 0) {
            val minDays = maxOf(1, person.frequencyDays - floatDays)
            val maxDays = person.frequencyDays + floatDays
            Random.nextInt(minDays, maxDays + 1)
        } else {
            person.frequencyDays
        }
        val next = Instant.ofEpochMilli(timestamp).atZone(clock.zone)
            .plusDays(finalDays.toLong()).toInstant().toEpochMilli()
        repository.updatePerson(person.copy(lastContactedAt = timestamp, nextReminderAt = next))
    }
}
