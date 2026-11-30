package com.petegym.companion.core

import java.time.Instant
import java.util.UUID
import kotlinx.serialization.Serializable
import kotlinx.serialization.json.Json
import kotlinx.serialization.json.JsonArray
import kotlinx.serialization.json.JsonObject
import kotlinx.serialization.json.JsonPrimitive
import kotlinx.serialization.json.floatOrNull
import kotlinx.serialization.json.jsonObject

@Serializable
data class PhotoAsset(
    val id: String,
    val gymId: String,
    val fileName: String,
    val sha256: String,
    val mimeType: String,
    /** Dimensions after applying the original image's EXIF orientation. */
    val width: Int,
    val height: Int,
    val area: String,
    val importedAt: String,
    val sample: Boolean,
)

/** Coordinates in [0,1] relative to the EXIF-oriented original, never a generated scene. */
@Serializable
data class PhotoBox(val x: Float, val y: Float, val width: Float, val height: Float)

@Serializable
enum class CandidateState { PENDING, CONFIRMED, IGNORED }

@Serializable
data class PhotoCandidate(
    val id: String,
    val gymId: String,
    val photoId: String,
    val name: String,
    val exerciseName: String,
    val question: String,
    val box: PhotoBox,
    val state: CandidateState = CandidateState.PENDING,
    val equipmentId: String? = null,
    val additionalExercises: List<PhotoExerciseSuggestion> = emptyList(),
    val possibleMatch: PhotoMatchSuggestion? = null,
)

@Serializable
data class MachinePhotoRegion(val id: String, val photoId: String, val equipmentId: String, val box: PhotoBox)

@Serializable
data class PhotoExerciseSuggestion(val exerciseName: String, val requirements: String = "")

@Serializable
data class CandidateSuggestion(val name: String, val exerciseName: String, val question: String, val box: PhotoBox,
    val additionalExercises: List<PhotoExerciseSuggestion> = emptyList(), val possibleMatch: PhotoMatchSuggestion? = null)

object PhotoDomain {
    val mimeExtensions = mapOf("image/jpeg" to "jpg", "image/png" to "png", "image/webp" to "webp",
        "image/heic" to "heic", "image/heif" to "heif")

    /** Strict response schema. Empty labels remain pending until a person supplies them. */
    val analysisSchema: JsonObject = Json.parseToJsonElement("""
        {"type":"object","additionalProperties":false,"properties":{"candidates":{"type":"array","maxItems":50,
        "items":{"type":"object","additionalProperties":false,"properties":{
        "name":{"type":"string"},"exerciseName":{"type":"string"},"question":{"type":"string"},
        "matchReferenceKey":{"type":"string","maxLength":40},"matchReason":{"type":"string","maxLength":500},
        "additionalExercises":{"type":"array","maxItems":30,"items":{"type":"object","additionalProperties":false,
        "properties":{"exerciseName":{"type":"string","minLength":1,"maxLength":120},"requirements":{"type":"string","maxLength":500}},
        "required":["exerciseName","requirements"]}},
        "box":{"type":"object","additionalProperties":false,"properties":{
        "x":{"type":"number","minimum":0,"maximum":1},"y":{"type":"number","minimum":0,"maximum":1},
        "width":{"type":"number","exclusiveMinimum":0,"maximum":1},"height":{"type":"number","exclusiveMinimum":0,"maximum":1}},
        "required":["x","y","width","height"]}},"required":["name","exerciseName","question","additionalExercises","matchReferenceKey","matchReason","box"]}}},"required":["candidates"]}
    """).jsonObject

    fun parseAnalysis(text: String, references: List<PhotoMatchReference> = emptyList()): List<CandidateSuggestion> {
        require(text.length <= 1_000_000) { "Photo analysis response is too large." }
        require(references.size <= PhotoMatching.MAX_REFERENCES && references.map { it.key }.distinct().size == references.size) { "Invalid reference views." }
        val root = Json.parseToJsonElement(text) as? JsonObject ?: error("Analysis must be a JSON object.")
        require(root.keys == setOf("candidates")) { "Unexpected analysis fields." }
        val candidates = root["candidates"] as? JsonArray ?: error("Analysis candidates must be an array.")
        require(candidates.size <= 50) { "Analysis contains too many candidates." }
        return candidates.map { value ->
            val item = value as? JsonObject ?: error("Each candidate must be an object.")
            val baseKeys = setOf("name", "exerciseName", "question", "box")
            require(item.keys.containsAll(baseKeys) && (item.keys - baseKeys - setOf("additionalExercises", "matchReferenceKey", "matchReason")).isEmpty() &&
                (("matchReferenceKey" in item) == ("matchReason" in item))) { "Unexpected candidate fields." }
            fun label(key: String): String {
                val primitive = item[key] as? JsonPrimitive ?: error("$key must be text.")
                require(primitive.isString) { "$key must be text." }
                return primitive.content.trim()
            }
            val box = item["box"] as? JsonObject ?: error("Candidate box must be an object.")
            require(box.keys == setOf("x", "y", "width", "height")) { "Unexpected box fields." }
            fun coordinate(key: String): Float {
                val primitive = box[key] as? JsonPrimitive ?: error("$key must be a number.")
                require(!primitive.isString) { "$key must be a number." }
                return requireNotNull(primitive.floatOrNull) { "$key must be a finite number." }
            }
            val additional = item["additionalExercises"]?.let { raw ->
                val list = raw as? JsonArray ?: error("Additional exercises must be an array.")
                list.map { value ->
                    val movement = value as? JsonObject ?: error("Exercise suggestion must be an object.")
                    require(movement.keys == setOf("exerciseName", "requirements")) { "Unexpected exercise fields." }
                    fun text(key: String): String {
                        val primitive = movement[key] as? JsonPrimitive ?: error("$key must be text.")
                        require(primitive.isString) { "$key must be text." }
                        return primitive.content.trim()
                    }
                    PhotoExerciseSuggestion(text("exerciseName"), text("requirements"))
                }
            }.orEmpty()
            val match = if ("matchReferenceKey" in item) {
                val key = label("matchReferenceKey"); val reason = label("matchReason")
                if (key.isEmpty()) {
                    require(reason.isEmpty()) { "Match evidence requires a reference view." }; null
                } else {
                    val reference = requireNotNull(references.find { it.key == key }) { "Analysis referenced a view that was not supplied." }
                    reference.suggestion(reason).also(PhotoMatching::validate)
                }
            } else null
            CandidateSuggestion(label("name"), label("exerciseName"), label("question"),
                PhotoBox(coordinate("x"), coordinate("y"), coordinate("width"), coordinate("height")), additional, match).also {
                validateBox(it.box); validateExercises(it.additionalExercises)
            }
        }
    }

    fun mediaRefs(payload: String): List<MediaRef> {
        val state = Json.decodeFromString<GymState>(payload)
        GymDomain.validate(state)
        return state.photos.map { MediaRef(it.fileName, it.sha256) }.distinct()
    }

    fun importPhoto(state: GymState, asset: PhotoAsset): GymState {
        GymDomain.validate(state)
        require(state.schemaVersion >= 2) { "Migrate metadata before importing photos." }
        requireActivePhotoGym(state, asset.gymId)
        return state.copy(photos = state.photos + asset).also(GymDomain::validate)
    }

    fun deletePhoto(state: GymState, photoId: String): GymState {
        GymDomain.validate(state)
        val photo = requireNotNull(state.photos.find { it.id == photoId }) { "Photo does not exist." }
        requireActivePhotoGym(state,photo.gymId)
        return state.copy(photos = state.photos.filterNot { it.id == photoId },
            candidates = state.candidates.filterNot { it.photoId == photoId },
            regions = state.regions.filterNot { it.photoId == photoId }).also(GymDomain::validate)
    }

    /** Adds proposals only. Pending suggestions never enter the confirmed equipment list. */
    fun propose(state: GymState, photoId: String, suggestions: List<CandidateSuggestion>): GymState {
        GymDomain.validate(state)
        val photo = requireNotNull(state.photos.firstOrNull { it.id == photoId }) { "Photo does not exist." }
        requireActivePhotoGym(state, photo.gymId)
        require(suggestions.size <= 50) { "Too many candidates in one analysis." }
        val additions = suggestions.map {
            validateBox(it.box)
            validateExercises(it.additionalExercises)
            it.possibleMatch?.let(PhotoMatching::validate)
            PhotoCandidate(newId(), photo.gymId, photo.id, it.name.trim(), it.exerciseName.trim(), it.question.trim(), it.box,
                additionalExercises = it.additionalExercises,
                possibleMatch = it.possibleMatch?.takeIf { match -> PhotoMatching.resolve(state, photo.gymId, match) != null })
        }
        return state.copy(candidates = state.candidates + additions).also(GymDomain::validate)
    }

    /** Passing an existing ID is the user's explicit same-physical-machine decision. */
    fun confirm(state: GymState, candidateId: String, name: String, exerciseName: String,
        scale: LoadScale, existingEquipmentId: String? = null,
        additionalExercises: List<PhotoExerciseSuggestion> = emptyList()): GymState {
        val candidate = pending(state, candidateId)
        validateExercises(additionalExercises, 31)
        require(additionalExercises.all { it in candidate.additionalExercises || it == PhotoExerciseSuggestion(candidate.exerciseName) }) {
            "Choose exercises from this proposal."
        }
        val photo = state.photos.first { it.id == candidate.photoId }
        var changed: GymState
        val machineId: String
        if (existingEquipmentId != null) {
            val machine = requireNotNull(state.equipment.firstOrNull { it.id == existingEquipmentId }) { "Machine does not exist." }
            require(!machine.archived) { "Restore removed equipment before linking a new photo." }
            require(machine.gymId == candidate.gymId) { "Existing machine belongs to a different gym." }
            // Linking does not correct/rename a machine or change its existing units/history.
            changed = state
            machineId = machine.id
        } else {
            changed = GymDomain.addEquipment(state, name, exerciseName, scale, area = photo.area)
            machineId = changed.equipment.last().id
        }
        // Only explicitly checked movements become confirmed capabilities; setup is keyed by movement.
        additionalExercises.forEach { changed = GymDomain.addEquipmentExercise(changed, machineId, it.exerciseName) }
        val setups = additionalExercises.filter { it.requirements.isNotBlank() }.associate { suggestion ->
            changed.exercises.first { it.name.equals(suggestion.exerciseName.trim(), true) }.id to suggestion.requirements
        }
        changed = changed.copy(equipment = changed.equipment.map {
            if (it.id == machineId) it.copy(exerciseSetups = it.exerciseSetups + setups) else it
        })
        return changed.copy(
            candidates = changed.candidates.map { if (it.id == candidateId) it.copy(
                name = name.trim(), exerciseName = exerciseName.trim(), state = CandidateState.CONFIRMED, equipmentId = machineId) else it },
            regions = if (changed.regions.any { it.photoId == photo.id && it.equipmentId == machineId && it.box == candidate.box }) changed.regions
                else changed.regions + MachinePhotoRegion(newId(), photo.id, machineId, candidate.box),
        ).also(GymDomain::validate)
    }

    /** Resolve again at confirmation time: the model cannot directly select or alter an identity. */
    fun confirmSuggestedMatch(state: GymState, candidateId: String,
        additionalExercises: List<PhotoExerciseSuggestion> = emptyList()): GymState {
        val candidate = pending(state, candidateId)
        val match = candidate.possibleMatch?.let { PhotoMatching.resolve(state, candidate.gymId, it) }
        val machine = requireNotNull(match?.equipment) { "The suggested match is no longer available, or its earlier proposal still needs confirmation. Choose recorded equipment manually." }
        val movement = state.exercises.first { it.id == machine.exerciseId }
        return confirm(state, candidateId, machine.name, movement.name, machine.scale, machine.id, additionalExercises)
    }

    fun ignore(state: GymState, candidateId: String): GymState {
        pending(state, candidateId)
        return state.copy(candidates = state.candidates.map {
            if (it.id == candidateId) it.copy(state = CandidateState.IGNORED) else it
        }).also(GymDomain::validate)
    }

    fun resolveLater(state: GymState, candidateId: String): GymState {
        pending(state, candidateId)
        return state
    }

    fun validateBox(box: PhotoBox) {
        require(listOf(box.x, box.y, box.width, box.height).all { it.isFinite() } &&
            box.x >= 0f && box.y >= 0f && box.width > 0f && box.height > 0f &&
            box.x.toDouble() + box.width.toDouble() <= 1.0000001 &&
            box.y.toDouble() + box.height.toDouble() <= 1.0000001) { "Photo region must fit inside the oriented photo." }
    }

    internal fun validateRecords(state: GymState) {
        fun ids(values: List<String>) { require(values.all { it.isNotBlank() } && values.distinct().size == values.size) { "Invalid or duplicate photo record IDs." } }
        ids(state.photos.map { it.id }); ids(state.candidates.map { it.id }); ids(state.regions.map { it.id })
        val gyms = state.gyms.associateBy { it.id }
        val photos = state.photos.associateBy { it.id }
        val machines = state.equipment.associateBy { it.id }
        state.photos.forEach {
            require(it.gymId in gyms) { "Photo refers to a missing gym." }
            require(!it.sample || gyms[it.gymId]?.sample == true) { "Sample photos require a separate sample gym." }
            require(Regex("[a-f0-9]{64}").matches(it.sha256) &&
                it.fileName == "media-${it.sha256}.${mimeExtensions[it.mimeType] ?: error("Unsupported photo MIME type.")}") { "Invalid photo filename/checksum." }
            require(it.width in 1..100_000 && it.height in 1..100_000 && it.width.toLong() * it.height <= 250_000_000L) { "Invalid photo dimensions." }
            Instant.parse(it.importedAt)
        }
        state.candidates.forEach {
            val photo = requireNotNull(photos[it.photoId]) { "Candidate refers to a missing photo." }
            require(it.gymId == photo.gymId) { "Candidate belongs to a different gym." }
            validateBox(it.box)
            validateExercises(it.additionalExercises)
            it.possibleMatch?.let { match ->
                PhotoMatching.validate(match)
                require(match.candidateId != it.id) { "A proposal cannot match itself." }
            }
            if (it.state == CandidateState.CONFIRMED) {
                require(machines[it.equipmentId]?.gymId == it.gymId) { "Confirmed candidate requires a machine at this gym." }
                require(state.regions.any { region -> region.photoId == it.photoId && region.equipmentId == it.equipmentId && region.box == it.box }) {
                    "Confirmed candidate requires its source photo region."
                }
            } else require(it.equipmentId == null) { "Pending or ignored candidates cannot be confirmed machines." }
        }
        state.regions.forEach {
            val photo = requireNotNull(photos[it.photoId]) { "Region refers to a missing photo." }
            require(machines[it.equipmentId]?.gymId == photo.gymId) { "Region machine belongs to a different gym." }
            validateBox(it.box)
        }
    }

    private fun validateExercises(exercises: List<PhotoExerciseSuggestion>, maximum: Int = 30) {
        require(exercises.size <= maximum && exercises.all { it.exerciseName.trim().length in 1..120 && it.requirements.length <= 500 } &&
            exercises.map { it.exerciseName.trim().lowercase() }.distinct().size == exercises.size) { "Invalid or duplicate supported exercises." }
    }

    private fun pending(state: GymState, candidateId: String): PhotoCandidate {
        GymDomain.validate(state)
        val candidate = requireNotNull(state.candidates.firstOrNull { it.id == candidateId }) { "Candidate does not exist." }
        requireActivePhotoGym(state, candidate.gymId)
        require(candidate.state == CandidateState.PENDING) { "This candidate has already been reviewed." }
        return candidate
    }
    private fun requireActivePhotoGym(state: GymState, gymId: String) {
        require(state.selectedGymId == gymId && state.gyms.any { it.id == gymId && !it.archived }) { "Select the photo's active gym first." }
    }
    private fun newId() = UUID.randomUUID().toString()
}
