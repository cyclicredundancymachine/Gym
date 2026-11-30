package com.petegym.companion.ai

import com.nimbusds.jose.JWSAlgorithm
import com.nimbusds.jose.crypto.RSASSAVerifier
import com.nimbusds.jose.jwk.JWKSet
import com.nimbusds.jose.jwk.KeyOperation
import com.nimbusds.jose.jwk.KeyUse
import com.nimbusds.jose.jwk.RSAKey
import com.nimbusds.jwt.SignedJWT
import java.net.URI
import java.security.MessageDigest
import java.util.Base64

internal const val OPENAI_ISSUER = "https://auth.openai.com"
internal const val OPENAI_AUTHORIZE = "$OPENAI_ISSUER/api/accounts/authorize"
internal const val OPENAI_TOKEN = "$OPENAI_ISSUER/api/accounts/oauth/token"
internal const val OPENAI_RESOURCE = "https://api.openai.com/v1"
internal const val PLAN_SCOPE = "chatgpt.tokens.use.direct"
internal const val REQUESTED_SCOPES = "openid profile email offline_access resource.invoke chatgpt.tokens.use.direct"

internal class VerifiedIdentity(val subject: String, val email: String?)
internal data class OpenAiMetadata(val jwksUri: String, val revocationEndpoint: String)

internal class OpenAiIdentity(private val transport: OpenAiTransport) {
    @Volatile private var discovery: OpenAiMetadata? = null
    private var keys: JWKSet? = null
    private var keysFetchedAt = 0L

    fun metadata(cancellation: RequestCancellation): OpenAiMetadata {
        discovery?.let { return it }
        val document = transport.json("$OPENAI_ISSUER/.well-known/openid-configuration", cancellation)
        if (document.string("issuer") != OPENAI_ISSUER || document.string("authorization_endpoint") != OPENAI_AUTHORIZE ||
            document.string("token_endpoint") != OPENAI_TOKEN) throw ChatGptException("OpenAI identity configuration did not match the supported service.")
        fun endpoint(name: String): String {
            val value = document.required(name)
            val uri = URI(value)
            if (uri.scheme != "https" || uri.host != "auth.openai.com" || uri.port !in setOf(-1, 443) ||
                uri.userInfo != null || uri.fragment != null || uri.query != null || uri.path.isNullOrBlank()) {
                throw ChatGptException("OpenAI identity configuration contained an unsupported endpoint.")
            }
            return value
        }
        return OpenAiMetadata(endpoint("jwks_uri"), endpoint("revocation_endpoint")).also { discovery = it }
    }

    @Synchronized
    fun verify(raw: String, clientId: String, expectedNonce: String?, accessToken: String,
               cancellation: RequestCancellation): VerifiedIdentity {
        try {
            val metadata = metadata(cancellation)
            val now = System.currentTimeMillis() / 1000
            if (keys == null || now - keysFetchedAt > 3600) fetchKeys(metadata, cancellation, now)
            val kid = SignedJWT.parse(raw).header.keyID
            if (kid == null || keys?.getKeyByKeyId(kid) == null) fetchKeys(metadata, cancellation, now)
            return verifyIdToken(raw, clientId, expectedNonce, accessToken, checkNotNull(keys), now)
        } catch (e: ChatGptException) { throw e }
        catch (_: Exception) { throw ChatGptException("The ChatGPT identity token could not be verified. Existing account credentials were preserved.", code = "identity_validation_failed") }
    }

    private fun fetchKeys(metadata: OpenAiMetadata, cancellation: RequestCancellation, now: Long) {
        keys = JWKSet.parse(transport.json(metadata.jwksUri, cancellation).toString())
        keysFetchedAt = now
    }
}

/** Nimbus parses and verifies JWS; only OpenAI's discovered RS256 signing keys are accepted. */
internal fun verifyIdToken(raw: String, clientId: String, expectedNonce: String?, accessToken: String,
                           jwks: JWKSet, nowSeconds: Long): VerifiedIdentity {
    try {
        require(raw.length in 32..65536)
        val jwt = SignedJWT.parse(raw)
        require(jwt.header.algorithm == JWSAlgorithm.RS256 && jwt.header.criticalParams.isNullOrEmpty())
        val kid = jwt.header.keyID?.takeIf { it.isNotBlank() } ?: error("Missing key ID")
        val matching = jwks.keys.filter { it.keyID == kid }
        require(matching.size == 1)
        val key = matching.single() as? RSAKey ?: error("Not an RSA signing key")
        require(key.keyUse == null || key.keyUse == KeyUse.SIGNATURE)
        require(key.keyOperations.isNullOrEmpty() || KeyOperation.VERIFY in key.keyOperations)
        require(key.algorithm == null || key.algorithm == JWSAlgorithm.RS256)
        require(key.toRSAPublicKey().modulus.bitLength() >= 2048)
        require(jwt.verify(RSASSAVerifier(key)))
        val claims = jwt.jwtClaimsSet
        require(claims.issuer == OPENAI_ISSUER && clientId in claims.audience)
        val authorizedParty = claims.getStringClaim("azp")
        require((claims.audience.size == 1 || authorizedParty == clientId) && (authorizedParty == null || authorizedParty == clientId))
        val expiry = claims.expirationTime?.time?.div(1000) ?: error("Missing expiry")
        val issued = claims.issueTime?.time?.div(1000) ?: error("Missing issue time")
        require(expiry > nowSeconds - 5 && issued <= nowSeconds + 5 && expiry > issued)
        require(claims.notBeforeTime?.time?.div(1000)?.let { it <= nowSeconds + 5 } != false)
        if (expectedNonce != null) require(secureEquals(claims.getStringClaim("nonce"), expectedNonce))
        val subject = claims.subject?.takeIf { it.isNotBlank() && it.length <= 1024 } ?: error("Missing subject")
        claims.getStringClaim("at_hash")?.let { hash ->
            val expected = Base64.getUrlEncoder().withoutPadding().encodeToString(
                MessageDigest.getInstance("SHA-256").digest(accessToken.toByteArray(Charsets.US_ASCII)).copyOfRange(0, 16))
            require(secureEquals(hash, expected))
        }
        val email = if (claims.getBooleanClaim("email_verified") == true) claims.getStringClaim("email")?.take(254) else null
        return VerifiedIdentity(subject, email)
    } catch (_: Exception) {
        throw ChatGptException("The ChatGPT identity token could not be verified. Existing account credentials were preserved.", code = "identity_validation_failed")
    }
}
