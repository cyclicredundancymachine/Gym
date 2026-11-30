package com.petegym.companion.ai

import android.content.Context
import android.security.keystore.KeyGenParameterSpec
import android.security.keystore.KeyProperties
import android.util.AtomicFile
import java.io.File
import java.io.RandomAccessFile
import java.security.KeyStore
import java.util.UUID
import javax.crypto.Cipher
import javax.crypto.KeyGenerator
import javax.crypto.SecretKey
import javax.crypto.spec.GCMParameterSpec
import kotlinx.serialization.json.*

internal class TokenSet(val access: String, val refresh: String?, val id: String?,
                        val scopes: Set<String>, val expiresAt: Long, val earliestRefreshAt: Long) {
    override fun toString() = "TokenSet([protected])"
}

internal class Registration(val clientId: String, val subject: String?, val email: String?, val tokens: TokenSet?) {
    override fun toString() = "Registration([protected])"
}

internal class CredentialState(val hostId: String, val registration: Registration?) {
    override fun toString() = "CredentialState([protected])"
}

/** Private, backup-excluded, atomic ciphertext. The encryption key never leaves AndroidKeyStore. */
internal class ProtectedCredentials(context: Context) {
    private val directory = context.applicationContext.noBackupFilesDir
    private val file = AtomicFile(File(directory, "chatgpt-credentials.v1"))
    private val lockFile = File(directory, "chatgpt-credentials.lock")
    private val alias = "${context.packageName}.chatgpt.credentials.v1"
    private val associatedData = "$alias:AES-GCM:v1".toByteArray(Charsets.UTF_8)

    companion object { private val processLock = Any() }

    // Includes the entire refresh/read/replace transaction. Also serializes another app process.
    fun <T> locked(block: () -> T): T = synchronized(processLock) {
        RandomAccessFile(lockFile, "rw").use { stream -> stream.channel.lock().use { block() } }
    }

    fun read(): CredentialState {
        if (!file.baseFile.exists() && !File(file.baseFile.path + ".bak").exists()) {
            val state = CredentialState("urn:uuid:${UUID.randomUUID()}", null)
            write(state)
            return state
        }
        try {
            val encrypted = file.openRead().use { input ->
                val bytes = input.readBytes()
                require(bytes.size in 30..262144)
                bytes
            }
            require(encrypted[0] == 1.toByte())
            val cipher = Cipher.getInstance("AES/GCM/NoPadding")
            cipher.init(Cipher.DECRYPT_MODE, key(false), GCMParameterSpec(128, encrypted.copyOfRange(1, 13)))
            cipher.updateAAD(associatedData)
            val plain = cipher.doFinal(encrypted.copyOfRange(13, encrypted.size))
            try {
                val obj = aiJson.parseToJsonElement(plain.toString(Charsets.UTF_8)).jsonObject
                require(obj.number("version") == 1L)
                val hostId = obj.required("host_id")
                val registration = (obj["registration"] as? JsonObject)?.let { r ->
                    val tokens = (r["tokens"] as? JsonObject)?.let { t ->
                        TokenSet(t.required("access"), t.string("refresh"), t.string("id"),
                            (t["scopes"] as? JsonArray)?.map { it.jsonPrimitive.content }?.toSet().orEmpty(),
                            t.number("expires_at") ?: 0, t.number("earliest_refresh_at") ?: 0)
                    }
                    Registration(r.required("client_id"), r.string("subject"), r.string("email"), tokens)
                }
                return CredentialState(hostId, registration)
            } finally { plain.fill(0) }
        } catch (_: Exception) {
            throw ChatGptException("Protected ChatGPT credentials could not be opened. Existing credentials were preserved.", code = "credential_storage_unavailable")
        }
    }

    fun write(state: CredentialState) {
        val obj = buildJsonObject {
            put("version", 1); put("host_id", state.hostId)
            state.registration?.let { r -> putJsonObject("registration") {
                put("client_id", r.clientId)
                r.subject?.let { put("subject", it) }; r.email?.let { put("email", it) }
                r.tokens?.let { t -> putJsonObject("tokens") {
                    put("access", t.access); t.refresh?.let { put("refresh", it) }; t.id?.let { put("id", it) }
                    putJsonArray("scopes") { t.scopes.forEach { add(it) } }
                    put("expires_at", t.expiresAt); put("earliest_refresh_at", t.earliestRefreshAt)
                } }
            } }
        }
        val plain = obj.toString().toByteArray(Charsets.UTF_8)
        try {
            val cipher = Cipher.getInstance("AES/GCM/NoPadding")
            cipher.init(Cipher.ENCRYPT_MODE, key(true))
            cipher.updateAAD(associatedData)
            check(cipher.iv.size == 12)
            val encrypted = byteArrayOf(1) + cipher.iv + cipher.doFinal(plain)
            val output = file.startWrite()
            try { output.write(encrypted); file.finishWrite(output) }
            catch (error: Exception) { file.failWrite(output); throw error }
            // Reopen and authenticate the committed record before reporting a saved token rotation.
            val reopened = read()
            check(reopened.hostId == state.hostId && reopened.registration?.clientId == state.registration?.clientId &&
                reopened.registration?.tokens?.access == state.registration?.tokens?.access)
        } catch (e: ChatGptException) { throw e }
        catch (_: Exception) { throw ChatGptException("ChatGPT credentials could not be saved securely.", code = "credential_storage_unavailable") }
        finally { plain.fill(0) }
    }

    private fun key(create: Boolean): SecretKey {
        val store = KeyStore.getInstance("AndroidKeyStore").apply { load(null) }
        (store.getKey(alias, null) as? SecretKey)?.let { return it }
        check(create) { "Credential key is unavailable" }
        return KeyGenerator.getInstance(KeyProperties.KEY_ALGORITHM_AES, "AndroidKeyStore").apply {
            init(KeyGenParameterSpec.Builder(alias, KeyProperties.PURPOSE_ENCRYPT or KeyProperties.PURPOSE_DECRYPT)
                .setBlockModes(KeyProperties.BLOCK_MODE_GCM).setEncryptionPaddings(KeyProperties.ENCRYPTION_PADDING_NONE)
                .setKeySize(256).setRandomizedEncryptionRequired(true).build())
        }.generateKey()
    }
}
