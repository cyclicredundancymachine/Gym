package com.petegym.companion.core

import java.time.Instant

/** A late finish/recovery action is not new training or a new visit. */
fun lastCompletedAt(sessions: List<FinishedSession>): String? = sessions
    .flatMap { it.completed }.maxByOrNull { Instant.parse(it.completedAt) }?.completedAt
