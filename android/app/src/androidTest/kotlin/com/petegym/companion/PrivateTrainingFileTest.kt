package com.petegym.companion

import androidx.test.core.app.ApplicationProvider
import androidx.test.ext.junit.runners.AndroidJUnit4
import android.content.Context
import com.petegym.companion.storage.PrivateTrainingFile
import com.petegym.companion.core.LiveTrainingStore
import com.petegym.companion.core.GymState
import org.junit.Assert.*
import org.junit.Test
import org.junit.runner.RunWith
import java.io.File

@RunWith(AndroidJUnit4::class)
class PrivateTrainingFileTest {
    @Test fun androidAtomicFileRoundTripUsesOnlyIsolatedCacheFixture() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        val root = File(context.cacheDir, "local-save-fixture-" + java.util.UUID.randomUUID()).apply { mkdirs() }
        try {
            val file = File(root, "training.json"); val store = LiveTrainingStore(PrivateTrainingFile(file))
            store.save(GymState(dailyCondition = "Synthetic only"))
            assertEquals("Synthetic only", store.load()!!.dailyCondition)
            // Android AtomicFile restores its backup after an interrupted replacement.
            file.renameTo(File(root, "training.json.bak"))
            file.writeText("interrupted")
            assertEquals("Synthetic only", store.load()!!.dailyCondition)
        } finally { root.deleteRecursively() }
    }
}
