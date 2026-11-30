package com.petegym.companion.core

import kotlinx.serialization.encodeToString
import kotlinx.serialization.json.Json

interface AtomicTrainingFile {
    fun read(): ByteArray?
    fun write(bytes: ByteArray)
}

/** Phone authority: one atomically replaced current file, with independent readback. */
class LiveTrainingStore(private val file: AtomicTrainingFile) {
    private val codec = Json { encodeDefaults = true }
    fun load(): GymState? = file.read()?.let { GymDomain.migrate(codec.decodeFromString<GymState>(it.toString(Charsets.UTF_8))) }
    fun save(state: GymState) {
        GymDomain.validate(state)
        val bytes = codec.encodeToString(state).toByteArray(Charsets.UTF_8)
        file.write(bytes)
        check(file.read()?.contentEquals(bytes) == true) { "Local training save readback failed" }
    }
}
