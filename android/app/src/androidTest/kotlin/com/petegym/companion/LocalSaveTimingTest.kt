package com.petegym.companion

import android.content.Context
import android.os.SystemClock
import android.util.Log
import androidx.test.core.app.ApplicationProvider
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.petegym.companion.core.GymState
import com.petegym.companion.core.LiveTrainingStore
import com.petegym.companion.storage.PrivateTrainingFile
import org.junit.Assert.*
import org.junit.Test
import org.junit.runner.RunWith
import java.io.File

@RunWith(AndroidJUnit4::class)
class LocalSaveTimingTest {
    @Test fun syntheticLocalSaveTimingsIncludeAtomicWriteValidationAndReadback() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        val root = File(context.cacheDir, "save-timing-" + java.util.UUID.randomUUID()).apply { mkdirs() }
        try {
            val file = File(root, "training.json")
            val store = LiveTrainingStore(PrivateTrainingFile(file))
            val durations = mutableListOf<Long>()
            repeat(10) { i ->
                val state = GymState(dailyCondition = "Synthetic fixture only. ".repeat(512) + i)
                val started = SystemClock.elapsedRealtime()
                store.save(state)
                durations += SystemClock.elapsedRealtime() - started
                assertEquals(state, store.load())
            }
            Log.i("GymSaveTest", "synthetic local bytes=" + file.length() + ";verifiedMillis=" + durations.joinToString(","))
        } finally { root.deleteRecursively() }
    }
}
