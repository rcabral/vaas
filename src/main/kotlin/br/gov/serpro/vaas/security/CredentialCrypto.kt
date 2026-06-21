package br.gov.serpro.vaas.security

import jakarta.enterprise.context.ApplicationScoped
import org.eclipse.microprofile.config.inject.ConfigProperty
import java.security.SecureRandom
import java.util.Base64
import javax.crypto.Cipher
import javax.crypto.SecretKey
import javax.crypto.spec.GCMParameterSpec
import javax.crypto.spec.SecretKeySpec

@ApplicationScoped
class CredentialCrypto {

    private val masterKeyString: String
        get() = org.eclipse.microprofile.config.ConfigProvider.getConfig()
            .getOptionalValue("vaas.crypto.master-key", String::class.java)
            .orElse("MTIzNDU2Nzg5MDEyMzQ1Njc4OTAxMjM0NTY3ODkwMTI=")

    private val masterKey: SecretKey by lazy {
        SecretKeySpec(Base64.getDecoder().decode(masterKeyString), "AES")
    }

    fun encrypt(credential: String?): String? {
        if (credential == null) return null

        val cipher = Cipher.getInstance("AES/GCM/NoPadding")
        val iv = ByteArray(12)
        SecureRandom.getInstanceStrong().nextBytes(iv)

        val spec = GCMParameterSpec(128, iv)
        cipher.init(Cipher.ENCRYPT_MODE, masterKey, spec)

        val encrypted = cipher.doFinal(credential.toByteArray())

        val combined = ByteArray(iv.size + encrypted.size)
        System.arraycopy(iv, 0, combined, 0, iv.size)
        System.arraycopy(encrypted, 0, combined, iv.size, encrypted.size)

        return Base64.getEncoder().encodeToString(combined)
    }

    fun decrypt(ciphertext: String?): String? {
        if (ciphertext == null) return null

        val decoded = Base64.getDecoder().decode(ciphertext)

        val iv = decoded.copyOfRange(0, 12)
        val payload = decoded.copyOfRange(12, decoded.size)

        val cipher = Cipher.getInstance("AES/GCM/NoPadding")
        cipher.init(Cipher.DECRYPT_MODE, masterKey, GCMParameterSpec(128, iv))

        return String(cipher.doFinal(payload))
    }
}
