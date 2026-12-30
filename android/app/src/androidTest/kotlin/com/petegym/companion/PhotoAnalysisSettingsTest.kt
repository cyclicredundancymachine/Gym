package com.petegym.companion

import android.app.Application
import android.graphics.Bitmap
import android.net.Uri
import androidx.compose.foundation.layout.Column
import androidx.compose.ui.test.*
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.test.core.app.ApplicationProvider
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.petegym.companion.core.*
import com.petegym.companion.storage.PrivateTrainingFile
import com.petegym.companion.ui.CompanionTheme
import com.petegym.companion.ui.PhotoAnalysisSettings
import kotlinx.serialization.json.Json
import org.junit.Assert.*
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import java.io.File
import java.util.UUID

@RunWith(AndroidJUnit4::class)
class PhotoAnalysisSettingsTest {
    @get:Rule val compose = createComposeRule()

    @Test fun largerGalleryBatchSavesEverySelectionAndPreservesEarlierImportsOnLaterFailure() {
        val base = ApplicationProvider.getApplicationContext<Application>()
        val id = UUID.randomUUID().toString()
        val folder = File(base.cacheDir, "large-gallery-$id").apply { mkdirs() }
        val app = object : Application() {
            init { attachBaseContext(base) }
            override fun getFilesDir() = folder
            override fun getSharedPreferences(name: String, mode: Int) = base.getSharedPreferences("large-gallery-$id-$name", mode)
        }
        val before = GymDomain.addEquipment(GymDomain.addGym(GymState(), "Batch fixture", "Synthetic address"),
            "Keep equipment", "Keep movement", LoadScale.KG)
        val store = LiveTrainingStore(PrivateTrainingFile(File(folder, "training-live.json")))
        store.save(before)
        val originals = (1..14).map { number ->
            File(folder, "source-$number.png").also { file ->
                val bitmap = Bitmap.createBitmap(20, 20, Bitmap.Config.ARGB_8888)
                try {
                    bitmap.eraseColor(android.graphics.Color.rgb(number * 10, 30, 80))
                    file.outputStream().use { check(bitmap.compress(Bitmap.CompressFormat.PNG, 100, it)) }
                } finally { bitmap.recycle() }
            }
        }
        val expectedBytes = originals.associate { PortableStore.hash(it.readBytes()) to it.readBytes() }
        lateinit var controller: GymController
        compose.runOnIdle { controller = GymController(app, false); controller.open(null) }
        compose.waitUntil(10_000) { controller.writable && !controller.loading }
        compose.runOnIdle {
            controller.chooseAutomaticPhotoAnalysis(true)
            controller.importGallery(originals.take(12).map(Uri::fromFile), "Main room", false)
        }
        compose.waitUntil(20_000) { !controller.importing && controller.state.photos.size == 12 && controller.photoAnalysisJobs.size == 12 }
        val firstBatch = store.load()!!
        assertEquals(before.equipment, firstBatch.equipment)
        assertEquals(12, firstBatch.photos.size)
        assertEquals(expectedBytes.keys.take(12).toSet(), firstBatch.photos.map { it.sha256 }.toSet())
        val invalid = File(folder, "invalid.png").apply { writeText("Invalid image fixture") }
        compose.runOnIdle { controller.importGallery(listOf(Uri.fromFile(originals[12]), Uri.fromFile(invalid), Uri.fromFile(originals[13])), "Main room", false) }
        compose.waitUntil(20_000) { !controller.importing && controller.error != null }
        val saved = store.load()!!
        assertEquals(14, saved.photos.size)
        assertEquals(firstBatch.photos, saved.photos.take(12))
        assertEquals(before.equipment, saved.equipment)
        assertEquals(before.routines, saved.routines)
        assertEquals(before.sessions, saved.sessions)
        assertTrue(controller.error!!.contains("Imported 2 photo(s)"))
        assertTrue(controller.error!!.contains("Photo 2:"))
        assertTrue(controller.error!!.contains("Skipped 1"))
        saved.photos.forEach { photo ->
            assertArrayEquals(expectedBytes.getValue(photo.sha256), File(folder, "training-media/${photo.fileName}").readBytes())
        }
        compose.waitUntil(10_000) {
            runCatching { Json.decodeFromString<List<PhotoAnalysisJob>>(File(folder, "photo-analysis-queue.json").readText()).size == 14 }.getOrDefault(false)
        }
        compose.runOnIdle { controller.open(null) }
        compose.waitUntil(10_000) { !controller.loading && controller.photoAnalysisJobs.size == 14 }
        compose.runOnIdle {
            assertEquals(saved.photos, controller.state.photos)
            assertTrue(controller.photoAnalysisJobs.all { it.phase == AnalysisPhase.QUEUED })
            assertFalse(controller.aiBusy)
        }
    }

    @Test fun automaticOptInPersistsAndQueuesImportedOriginalWithoutBlockingEdits() {
        val base = ApplicationProvider.getApplicationContext<Application>()
        val id = UUID.randomUUID().toString()
        val folder = File(base.cacheDir, "analysis-$id").apply { mkdirs() }
        val app = object : Application() {
            init { attachBaseContext(base) }
            override fun getFilesDir() = folder
            override fun getSharedPreferences(name: String, mode: Int) = base.getSharedPreferences("analysis-$id-$name", mode)
        }
        LiveTrainingStore(PrivateTrainingFile(File(folder, "training-live.json"))).save(GymDomain.addGym(GymState(), "Queue fixture", "Synthetic address"))
        val original = File(folder, "source.png")
        val bitmap = Bitmap.createBitmap(20, 20, Bitmap.Config.ARGB_8888)
        original.outputStream().use { bitmap.compress(Bitmap.CompressFormat.PNG, 100, it) }; bitmap.recycle()
        lateinit var controller: GymController
        compose.runOnIdle { controller = GymController(app, false); controller.open(null) }
        compose.waitUntil(10_000) { controller.writable && !controller.loading }
        compose.setContent { CompanionTheme { Column { PhotoAnalysisSettings(controller) } } }
        compose.onNodeWithTag("analysis_manual").assertIsSelected()
        compose.onNodeWithTag("analysis_automatic").performClick().assertIsSelected()
        compose.runOnIdle { controller.importGallery(listOf(Uri.fromFile(original)), "", false) }
        compose.waitUntil(10_000) { !controller.importing && controller.photoAnalysisJobs.size == 1 }
        compose.waitUntil(10_000) {
            runCatching { Json.decodeFromString<List<PhotoAnalysisJob>>(File(folder, "photo-analysis-queue.json").readText()).size == 1 }.getOrDefault(false)
        }
        compose.runOnIdle {
            assertTrue(GymController(app, false).automaticPhotoAnalysis)
            assertEquals(AnalysisPhase.QUEUED, controller.photoAnalysisJobs.single().phase)
            assertFalse(controller.aiBusy)
            assertTrue(controller.change { GymDomain.addGym(it, "Input still works", "Synthetic address") })
        }
        compose.waitUntil(10_000) { controller.pending == 0 }
        assertEquals(2, LiveTrainingStore(PrivateTrainingFile(File(folder, "training-live.json"))).load()!!.gyms.size)
    }
}
