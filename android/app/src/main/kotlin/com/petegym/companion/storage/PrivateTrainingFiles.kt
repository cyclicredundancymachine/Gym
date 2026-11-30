package com.petegym.companion.storage

import android.util.AtomicFile
import com.petegym.companion.core.AtomicTrainingFile
import com.petegym.companion.core.FolderAccess
import com.petegym.companion.core.PortableStore
import java.io.File

class PrivateTrainingFile(private val file: File) : AtomicTrainingFile {
    private val atomic = AtomicFile(file)
    override fun read(): ByteArray? {
        if (!file.exists() && !File(file.path + ".bak").exists()) return null
        return atomic.openRead().use { it.readBytes() }
    }
    override fun write(bytes: ByteArray) {
        file.parentFile?.mkdirs()
        val stream = atomic.startWrite()
        try { stream.write(bytes); atomic.finishWrite(stream) }
        catch (e: Exception) { atomic.failWrite(stream); throw e }
    }
}

/** Immutable original media belongs to the phone, not the continuously synced report folder. */
class PrivateMediaFolder(private val root: File) : FolderAccess {
    private fun file(name: String): File {
        require(PortableStore.validName(name) && name.startsWith("media-")) { "Invalid media filename" }
        return File(root, name)
    }
    override fun names() = root.list()?.toList() ?: emptyList()
    @Synchronized override fun read(name: String): ByteArray = file(name).readBytes()
    @Synchronized override fun writeNew(name: String, bytes: ByteArray) {
        val target = file(name)
        if (target.exists()) { check(target.readBytes().contentEquals(bytes)) { "Existing original differs; preserved" }; return }
        root.mkdirs()
        PrivateTrainingFile(target).write(bytes)
        check(target.readBytes().contentEquals(bytes)) { "Original media readback failed" }
    }
    @Synchronized fun deleteUnreferenced(name: String, referenced: Set<String>) {
        require(Regex("media-[a-f0-9]{64}\\.(jpg|png|webp|heic|heif)").matches(name)) { "Invalid original filename" }
        if (name in referenced) return
        val target = file(name)
        check(target.canonicalFile.parentFile == root.canonicalFile) { "Original is outside private media" }
        AtomicFile(target).delete()
        check(!target.exists() && !File(target.path+".bak").exists() && !File(target.path+".new").exists()) { "Original cleanup did not finish" }
    }
}
