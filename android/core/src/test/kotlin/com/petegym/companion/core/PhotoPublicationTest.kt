package com.petegym.companion.core

import kotlinx.serialization.encodeToString
import kotlinx.serialization.json.Json
import org.junit.Assert.*
import org.junit.Test

class PhotoPublicationTest {
    private class Memory : FolderAccess {
        val files = linkedMapOf<String, ByteArray>()
        override fun names() = files.keys.toList()
        override fun read(name: String) = files[name] ?: error("Missing record: $name")
        override fun writeNew(name: String, bytes: ByteArray) {
            require(PortableStore.validName(name))
            require(files[name] == null || files.getValue(name).contentEquals(bytes)) { "Existing file differs; preserved." }
            files[name] = bytes.copyOf()
        }
    }
    private val codec = Json { encodeDefaults = true }
    private val originalBytes = byteArrayOf(1, 23, 45, 67, 89)
    private fun store(folder: FolderAccess) = PortableStore(folder, mediaRefs = PhotoDomain::mediaRefs) {
        GymDomain.validate(codec.decodeFromString<GymState>(it))
    }
    private fun initial() = GymDomain.addGym(GymState(), "Gym", "Address").let {
        it.copy(gyms = it.gyms.map { gym -> gym.copy(sample = true) })
    }
    private fun withPhoto(state: GymState): GymState {
        val hash = PortableStore.hash(originalBytes)
        return PhotoDomain.importPhoto(state, PhotoAsset("photo-id", state.selectedGymId!!, "media-$hash.jpg", hash,
            "image/jpeg", 3000, 4000, "Rear", "2026-11-23T03:00:00Z", true))
    }

    @Test fun DAT06_missingOrPartialMediaCannotPublishSnapshotOrMarker() {
        val folder = Memory(); val store = store(folder); val old = initial()
        val ancestor = store.save(codec.encodeToString(old), null)
        val next = withPhoto(old); val photo = next.photos.single()
        val before = folder.files.keys.toSet()
        assertThrows(Exception::class.java) { store.save(codec.encodeToString(next), ancestor.head) }
        assertEquals(before, folder.files.keys)
        folder.files[photo.fileName] = originalBytes.copyOfRange(0, 2)
        assertThrows(IllegalArgumentException::class.java) { store.save(codec.encodeToString(next), ancestor.head) }
        assertEquals(before, folder.files.keys.filterNot { it.startsWith("media-") }.toSet())
        assertEquals(ancestor.head, store.load().head)
        assertArrayEquals(originalBytes.copyOfRange(0, 2), folder.files[photo.fileName])
    }

    @Test fun DAT01_verifiedOriginalBytesAreReopenedBeforeCommitAcknowledgement() {
        val folder = Memory(); val state = withPhoto(initial()); val photo = state.photos.single()
        folder.writeNew(photo.fileName, originalBytes)
        val saved = store(folder).save(codec.encodeToString(state), null)
        assertTrue(saved.warnings.isEmpty())
        assertEquals(state, codec.decodeFromString<GymState>(store(folder).load().payload!!))
        assertArrayEquals(originalBytes, folder.read(photo.fileName))
        assertThrows(IllegalArgumentException::class.java) { folder.writeNew(photo.fileName, byteArrayOf(0)) }
        assertArrayEquals(originalBytes, folder.read(photo.fileName))
    }

    @Test fun DAT06_reorderedMediaArrivalKeepsCompleteAncestorReadOnlyUntilMediaArrives() {
        val source = Memory(); val old = initial(); val first = store(source).save(codec.encodeToString(old), null)
        val next = withPhoto(old); val photo = next.photos.single()
        source.writeNew(photo.fileName, originalBytes)
        val latest = store(source).save(codec.encodeToString(next), first.head)
        val target = Memory()
        target.files.putAll(source.files.filterKeys { !it.startsWith("media-") })
        val delayed = store(target).load()
        assertEquals(first.head, delayed.head)
        assertEquals(old, codec.decodeFromString<GymState>(delayed.payload!!))
        assertTrue(delayed.warnings.any { it.contains(photo.fileName) })
        assertThrows(IllegalArgumentException::class.java) { store(target).save(codec.encodeToString(old), first.head) }
        target.files[photo.fileName] = originalBytes.copyOf()
        assertEquals(latest.head, store(target).load().head)
        assertTrue(store(target).load().warnings.isEmpty())
    }

    @Test fun DAT06_corruptOrMissingReferencedMediaRetainsAncestorAndBlocksFurtherWrites() {
        for (missing in listOf(false, true)) {
            val folder = Memory(); val old = initial(); val store = store(folder)
            val first = store.save(codec.encodeToString(old), null)
            val next = withPhoto(old); val photo = next.photos.single()
            folder.writeNew(photo.fileName, originalBytes)
            store.save(codec.encodeToString(next), first.head)
            if (missing) folder.files.remove(photo.fileName) else folder.files[photo.fileName] = byteArrayOf(0)
            assertEquals(first.head, store.load().head)
            assertTrue(store.load().warnings.isNotEmpty())
            assertThrows(IllegalArgumentException::class.java) { store.save(codec.encodeToString(old), first.head) }
        }
    }

    @Test fun DAT03_orphanMediaIsRetainedAndPathsCannotEscapeTheFlatFolder() {
        val folder = Memory()
        val orphan = "media-${"a".repeat(64)}.jpg"
        folder.files[orphan] = byteArrayOf(0)
        val saved = store(folder).save(codec.encodeToString(initial()), null)
        assertTrue(saved.warnings.isEmpty())
        assertArrayEquals(byteArrayOf(0), folder.files[orphan])
        for (name in listOf("../$orphan", "folder/$orphan", "media-${"a".repeat(64)}.exe", "media-ABC.jpg")) {
            assertFalse(PortableStore.validName(name))
        }
        for (extension in listOf("jpg", "png", "webp", "heic", "heif")) {
            assertTrue(PortableStore.validName("media-${"a".repeat(64)}.$extension"))
        }
    }
}
