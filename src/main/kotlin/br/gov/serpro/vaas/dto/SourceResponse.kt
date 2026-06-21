package br.gov.serpro.vaas.dto

import com.fasterxml.jackson.annotation.JsonInclude
import java.net.URI
import java.time.LocalDateTime

@JsonInclude(JsonInclude.Include.NON_NULL)
data class SourceResponse(
    val id: String,
    val uri: String,
    val credential: CredentialDto?,
    val isPublic: Boolean,
    val allowedClientIds: Set<String>,
    val createdBy: String?,
    val createdAt: LocalDateTime?,
    val lastUpdatedAt: LocalDateTime?,
    val acoes: Collection<Acao>
) {
    fun resourceLocation(): URI {
        return URI("#/v1/source/$id")
    }
}
