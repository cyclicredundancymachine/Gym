package com.petegym.companion

import androidx.test.platform.app.InstrumentationRegistry
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.petegym.companion.core.*
import org.junit.Assert.*
import org.junit.Test
import org.junit.runner.RunWith
import java.io.File
import kotlinx.serialization.json.Json

/** Destructive training-only maintenance. Run only with Pete's explicit dataset-reset authorization. */
@RunWith(AndroidJUnit4::class)
class ValidationGymResetTest {
    @Test fun replaceTrainingWithAuthorizedSyntheticGym() {
        val instrumentation = InstrumentationRegistry.getInstrumentation()
        org.junit.Assume.assumeTrue(InstrumentationRegistry.getArguments().getString("authorizeTrainingReset") == "Pete approved training-only reset")
        lateinit var c: GymController
        instrumentation.runOnMainSync { c = (instrumentation.targetContext.applicationContext as GymApplication).controller }
        fun waitReady() {
            val end = System.currentTimeMillis() + 20_000
            while (System.currentTimeMillis() < end) {
                var ready = false
                instrumentation.runOnMainSync { ready = c.writable && !c.loading && c.pending == 0 && !c.importing && !c.aiBusy }
                if (ready) return
                Thread.sleep(100)
            }
            error("Phone-local controller did not become ready")
        }
        waitReady()
        var state = GymDomain.addGym(GymState(), "Validation Strength 23Nov", "Synthetic test location", "Disposable validation data")
        state = state.copy(gyms = state.gyms.map { it.copy(sample = true) })
        state = GymDomain.addEquipment(state, "Validation Press", "Chest Press", LoadScale.LB)
        state = GymDomain.addEquipment(state, "Validation Row", "Seated Row", LoadScale.LEVEL)
        val expected = state
        instrumentation.runOnMainSync { assertTrue(c.change { expected }) }
        waitReady()
        val files = instrumentation.targetContext.filesDir
        val saved = Json.decodeFromString<GymState>(File(files, "training-live.json").readText())
        assertEquals(expected, saved)
        // Only unreferenced training originals; never account files, preferences or arbitrary paths.
        File(files, "training-media").listFiles()?.forEach { file ->
            require(file.isFile && file.name.matches(Regex("media-[a-f0-9]{64}\\.(jpg|png|webp|heic|heif)")))
            check(file.delete()) { "Could not remove obsolete training media" }
        }
        assertEquals(1, saved.gyms.size); assertEquals(2, saved.equipment.size)
        assertTrue(saved.photos.isEmpty()); assertTrue(saved.sessions.isEmpty())
    }
}
