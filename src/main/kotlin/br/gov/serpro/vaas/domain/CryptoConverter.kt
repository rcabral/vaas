package br.gov.serpro.vaas.domain

import br.gov.serpro.vaas.security.CredentialCrypto
import io.quarkus.arc.Arc
import jakarta.persistence.AttributeConverter
import jakarta.persistence.Converter
import jakarta.enterprise.inject.spi.CDI

@Converter
class CryptoConverter : AttributeConverter<String?, String?> {

    private val crypto: CredentialCrypto by lazy {
        try {
            Arc.container()?.instance(CredentialCrypto::class.java)?.get() 
                ?: CredentialCrypto() // Fallback to manual instantiation in case Arc fails in dev mode
        } catch (e: Exception) {
            CredentialCrypto()
        }
    }

    override fun convertToDatabaseColumn(attribute: String?): String? {
        return crypto.encrypt(attribute)
    }

    override fun convertToEntityAttribute(dbData: String?): String? {
        return crypto.decrypt(dbData)
    }
}
