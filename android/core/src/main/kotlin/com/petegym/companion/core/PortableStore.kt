package com.petegym.companion.core

import java.security.MessageDigest
import java.util.UUID
import kotlinx.serialization.Serializable
import kotlinx.serialization.encodeToString
import kotlinx.serialization.json.Json

/** Implementations must close streams and never replace an existing differently-valued file. */
interface FolderAccess {
    fun names(): List<String>
    fun exists(name: String): Boolean = name in names()
    fun read(name: String): ByteArray
    fun writeNew(name: String, bytes: ByteArray)
    fun openRead(name: String): java.io.InputStream = java.io.ByteArrayInputStream(read(name))
    fun writeNewStream(name: String, source: () -> java.io.InputStream) = source().use { writeNew(name, it.readBytes()) }
}

@Serializable
data class FolderCommit(val schemaVersion: Int = 1, val parent: String?, val sequence: Long,
    val writerId: String, val stateHash: String, val stateFile: String? = null)

data class FolderRead(val payload: String?, val head: String?, val sequence: Long = 0,
    val writerId: String? = null, val ancestors: Set<String> = emptySet(), val warnings: List<String> = emptyList())

data class MediaRef(val fileName: String, val sha256: String)

/** Immutable, hash-addressed snapshots. Completion markers are published last. Single writer only. */
class PortableStore(private val folder: FolderAccess,
    private val mediaRefs: (String) -> List<MediaRef> = { emptyList() },
    private val validate: (String) -> Unit) {
    private val codec = Json { encodeDefaults = true }
    companion object {
        fun hash(bytes: ByteArray): String = MessageDigest.getInstance("SHA-256").digest(bytes)
            .joinToString("") { "%02x".format(it.toInt() and 255) }
        fun validName(name: String): Boolean = Regex("(state-[a-f0-9]{64}(-[a-f0-9]{32})?|commit-[a-f0-9]{64})\\.json").matches(name) ||
            Regex("media-[a-f0-9]{64}\\.(jpg|png|webp|heic|heif)").matches(name)
    }
    private data class Candidate(val id: String, val commit: FolderCommit, val payload: String)
    @Synchronized fun load(): FolderRead {
        val names = folder.names()
        require(names.size == names.toSet().size) { "Folder contains duplicate document names" }
        val warnings = mutableListOf<String>()
        val candidates = mutableListOf<Candidate>()
        // Many immutable snapshots reference the same original. Verify its bytes once per
        // scan, never across scans: later corruption and final publication readback stay visible.
        val verifiedMedia = mutableSetOf<MediaRef>()
        names.filter { it.startsWith("commit-") || it.contains("sync-conflict", true) }.forEach { name ->
            try {
                require(validName(name) && name.startsWith("commit-")) { "Unrecognized commit/conflict file" }
                val bytes = folder.read(name)
                val id = name.removePrefix("commit-").removeSuffix(".json")
                require(hash(bytes) == id) { "Commit checksum mismatch" }
                val c = Json.decodeFromString<FolderCommit>(bytes.toString(Charsets.UTF_8))
                require(c.schemaVersion == 1 && c.sequence > 0 && c.writerId.isNotBlank() &&
                    Regex("[a-f0-9]{64}").matches(c.stateHash) &&
                    (c.parent == null || Regex("[a-f0-9]{64}").matches(c.parent))) { "Unsupported or invalid commit" }
                val stateName = c.stateFile ?: "state-${c.stateHash}.json"
                require(validName(stateName) && stateName.startsWith("state-${c.stateHash}")) { "Invalid snapshot path" }
                val state = folder.read(stateName)
                require(hash(state) == c.stateHash) { "Snapshot checksum mismatch" }
                val payload = state.toString(Charsets.UTF_8)
                validate(payload)
                verifyMedia(payload, verifiedMedia)
                candidates += Candidate(id, c, payload)
            } catch (e: Exception) { warnings += "$name: ${e.message ?: e.javaClass.simpleName}" }
        }
        val complete = linkedMapOf<String, Candidate>()
        candidates.sortedBy { it.commit.sequence }.forEach { item ->
            val c = item.commit
            val parent = complete[c.parent]
            if ((c.parent == null && c.sequence == 1L) ||
                (parent != null && parent.commit.sequence + 1 == c.sequence && parent.commit.writerId == c.writerId)) {
                complete[item.id] = item
            } else warnings += "${item.id}: missing or invalid ancestor"
        }
        val parents = complete.values.mapNotNull { it.commit.parent }.toSet()
        val heads = complete.values.filter { it.id !in parents }
        require(heads.size <= 1) { "Conflicting histories. Folder is read-only until the conflict is resolved." }
        val head = heads.singleOrNull() ?: return FolderRead(null, null, warnings = warnings)
        return FolderRead(head.payload, head.id, head.commit.sequence, head.commit.writerId, complete.keys, warnings)
    }
    @Synchronized fun save(payload: String, expectedHead: String?): FolderRead {
        validate(payload)
        val current = load()
        require(current.warnings.isEmpty()) { "Incomplete or unsupported folder data; new writes are blocked." }
        require(current.head == expectedHead) { "Folder changed since it was read. Reload before saving." }
        // Media must already be durably present before publishing a snapshot or completion marker.
        verifyMedia(payload)
        val bytes = payload.toByteArray(Charsets.UTF_8)
        val hash = hash(bytes)
        var stateName = "state-$hash.json"
        if (folder.exists(stateName) && !folder.read(stateName).contentEquals(bytes)) {
            // Preserve an interrupted, uncommitted blob; publish a fresh immutable copy.
            stateName = "state-$hash-${UUID.randomUUID().toString().replace("-", "")}.json"
        }
        folder.writeNew(stateName, bytes)
        require(folder.read(stateName).contentEquals(bytes)) { "Snapshot readback failed" }
        val marker = FolderCommit(parent = current.head, sequence = current.sequence + 1,
            writerId = current.writerId ?: UUID.randomUUID().toString(), stateHash = hash, stateFile = stateName)
        val markerBytes = codec.encodeToString(marker).toByteArray(Charsets.UTF_8)
        val markerHash = hash(markerBytes)
        folder.writeNew("commit-$markerHash.json", markerBytes)
        val result = load()
        require(result.head == markerHash && result.warnings.isEmpty()) { "Commit readback failed" }
        return result
    }

    private fun verifyMedia(payload: String, verified: MutableSet<MediaRef> = mutableSetOf()) {
        val refs = mediaRefs(payload)
        require(refs.groupBy { it.fileName }.values.all { group -> group.map { it.sha256 }.distinct().size == 1 }) {
            "Conflicting media checksums."
        }
        refs.distinct().forEach {
            require(validName(it.fileName) && it.fileName.startsWith("media-${it.sha256}.") &&
                Regex("[a-f0-9]{64}").matches(it.sha256)) { "Invalid media reference." }
            if (it !in verified) {
                require(folder.openRead(it.fileName).use(MediaStreams::hash) == it.sha256) { "Media checksum mismatch: ${it.fileName}" }
                verified += it
            }
        }
    }
}
