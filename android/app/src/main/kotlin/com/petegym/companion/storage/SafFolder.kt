package com.petegym.companion.storage

import android.content.ContentResolver
import android.net.Uri
import android.provider.DocumentsContract
import com.petegym.companion.core.FolderAccess
import com.petegym.companion.core.PortableStore

class SafFolder(private val resolver: ContentResolver, private val tree: Uri,
    private val directoryId: String = DocumentsContract.getTreeDocumentId(tree)) : FolderAccess {
    private var index: Map<String, Uri>? = null
    data class Counters(val queries: Long, val reads: Long, val bytes: Long)
    private var queryCount = 0L
    private var readCount = 0L
    private var readBytes = 0L
    fun counters() = Counters(queryCount, readCount, readBytes)
    private fun documents(): Map<String, Uri> {
        val result = linkedMapOf<String, Uri>()
        val children = DocumentsContract.buildChildDocumentsUriUsingTree(tree, directoryId)
        val columns = arrayOf(DocumentsContract.Document.COLUMN_DISPLAY_NAME, DocumentsContract.Document.COLUMN_DOCUMENT_ID)
        queryCount++
        val cursor = resolver.query(children, columns, null, null, null) ?: error("Working folder is unavailable")
        cursor.use {
            while (it.moveToNext()) {
                val name = it.getString(0)
                require(name !in result) { "Folder contains duplicate document names" }
                result[name] = DocumentsContract.buildDocumentUriUsingTree(tree, it.getString(1))
            }
        }
        return result
    }
    override fun names(): List<String> { val fresh = documents(); index = fresh; return fresh.keys.toList() }
    override fun exists(name: String): Boolean {
        require(PortableStore.validName(name)) { "Invalid record filename" }
        return name in (index ?: documents().also { index = it })
    }
    override fun read(name: String): ByteArray {
        require(PortableStore.validName(name)) { "Invalid record filename" }
        val uri = (index ?: documents().also { index = it })[name] ?: error("Missing record: $name")
        readCount++
        return (resolver.openInputStream(uri)?.use { it.readBytes() } ?: error("Cannot read record: $name"))
            .also { readBytes += it.size }
    }
    override fun writeNew(name: String, bytes: ByteArray) {
        require(PortableStore.validName(name)) { "Invalid record filename" }
        names()
        if (name in checkNotNull(index)) {
            require(read(name).contentEquals(bytes)) { "Existing record differs; preserved: $name" }
            return
        }
        val parent = DocumentsContract.buildDocumentUriUsingTree(tree, directoryId)
        val mime = when (name.substringAfterLast('.')) {
            "jpg" -> "image/jpeg"
            "png" -> "image/png"
            "webp" -> "image/webp"
            "heic" -> "image/heic"
            "heif" -> "image/heif"
            else -> "application/json"
        }
        val uri = DocumentsContract.createDocument(resolver, parent, mime, name)
            ?: error("Folder does not permit creating records")
        resolver.openOutputStream(uri, "w")?.use { it.write(bytes) } ?: error("Cannot write record")
        // Returned URI identifies the created document directly; avoid rescanning every file.
        queryCount++
        val actualName = resolver.query(uri, arrayOf(DocumentsContract.Document.COLUMN_DISPLAY_NAME), null, null, null)?.use {
            if (it.moveToFirst()) it.getString(0) else null
        }
        require(actualName == name) { "Provider changed the requested record name; file preserved." }
        index = checkNotNull(index) + (name to uri)
        require(read(name).contentEquals(bytes)) { "Record readback failed" }
    }
}
