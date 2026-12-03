package com.jksalcedo.tend.domain.model

enum class InteractionType(val displayName: String) {
    CALL("Call"),
    MESSAGE("Message"),
    MEETUP("In Person"),
    VIDEO_CALL("Video Call"),
    OTHER("Other");

    companion object {
        // Existing databases contain a single enum name or null. A comma-separated
        // set uses the same TEXT column without requiring a destructive migration.
        fun decode(types: String?): Set<InteractionType> = types.orEmpty()
            .split(',')
            .filter { it.isNotBlank() }
            .mapNotNull { fromString(it.trim()) }
            .toSet()

        fun encode(types: Set<InteractionType>): String? = entries
            .filter { it in types }
            .joinToString(",") { it.name }
            .ifEmpty { null }

        fun fromString(type: String?): InteractionType? {
            if (type == null) return null
            return try {
                valueOf(type)
            } catch (e: Exception) {
                OTHER
            }
        }
    }
}
