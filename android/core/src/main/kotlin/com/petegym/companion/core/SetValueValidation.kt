package com.petegym.companion.core

import java.math.BigDecimal

/** Shared by durable set validation and field-local feedback. Empty values are allowed while editing. */
object SetValueValidation {
    fun loadError(value: String, scale: LoadScale, required: Boolean = false): String? {
        if (value.isEmpty()) return if (required) (if (scale == LoadScale.LEVEL) "Enter a level." else "Enter a load.") else null
        val pattern = if (scale == LoadScale.LEVEL) Regex("[0-9]+") else Regex("(?:[0-9]+(?:\\.[0-9]*)?|\\.[0-9]+)")
        if (pattern.matches(value) && value.toBigDecimalOrNull()?.let { it >= BigDecimal.ZERO } == true) return null
        return if (scale == LoadScale.LEVEL) "Whole level, 0 or more." else "Weight must be 0 or more."
    }

    fun repsError(value: String, required: Boolean = false): String? {
        if (value.isEmpty()) return if (required) "Enter reps." else null
        return if (Regex("[0-9]+").matches(value) && value.toBigDecimalOrNull()?.let { it > BigDecimal.ZERO } == true) null
            else "Whole reps, 1 or more."
    }
}
