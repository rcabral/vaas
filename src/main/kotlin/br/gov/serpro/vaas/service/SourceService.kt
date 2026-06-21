package br.gov.serpro.vaas.service

import br.gov.serpro.vaas.dao.SourceDao
import br.gov.serpro.vaas.domain.*
import br.gov.serpro.vaas.dto.*
import br.gov.serpro.vaas.security.AclValidator
import br.gov.serpro.vaas.security.ClientContext
import jakarta.enterprise.context.ApplicationScoped
import jakarta.inject.Inject
import jakarta.transaction.Transactional
import jakarta.ws.rs.BadRequestException
import jakarta.ws.rs.NotFoundException
import jakarta.ws.rs.ForbiddenException
import java.net.URI
import org.jboss.logging.Logger

@ApplicationScoped
class SourceService {

    @Inject lateinit var sourceDao: SourceDao
    
    @Inject lateinit var clientContext: ClientContext

    @Inject lateinit var aclValidator: AclValidator

    @Inject lateinit var logger: Logger
    

    @Transactional
    fun persiste(id: String, sourceInfo: SourceInfo): SourceResponse {
        logger.info("Tentando persistir Source com id $id e URI ${sourceInfo.uri}")
        try {
            URI(sourceInfo.uri).toURL()
        } catch (e: Exception) {
            throw BadRequestException("Invalid URI")
        }

        val credential =
                sourceInfo.credential?.let {
                    when (it) {
                        is BasicCredentialDto -> BasicCredential(it.username, it.password)
                        is OAuth2CredentialDto ->
                                OAuth2Credential(it.tokenUrl, it.clientId, it.clientSecret)
                        else -> throw IllegalArgumentException("Unsupported credential type")
                    }
                }

        val creatorClientId = clientContext.getClientId()

        val source =
                Source(
                        id,
                        sourceInfo.uri,
                        credential,
                        sourceInfo.isPublic,
                        sourceInfo.allowedClientIds,
                        creatorClientId
                )
        sourceDao.persist(source)
        logger.info("Source com id $id persistido com sucesso")

        return toResponse(source)
    }

    fun recupera(id: String): SourceResponse? {
        logger.debug("Recuperando Source com id $id")
        val source = sourceDao.findById(id) ?: return null
        aclValidator.validateOwnership(source)
        return toResponse(source)
    }

    fun recuperaEntidade(id: String): Source? {
        return sourceDao.findById(id)
    }

    fun listaTodosId(): List<String> {
        logger.debug("Listando todos os IDs de Sources")
        return sourceDao.findAll().stream().map { it.id }.toList()
    }

    @Transactional
    fun atualiza(id: String, sourceInfo: SourceInfo): SourceResponse {
        logger.info("Atualizando Source com id $id")
        val source = sourceDao.findById(id) ?: throw NotFoundException("Source not found")
        
        aclValidator.validateOwnership(source)
        
        source.uri = sourceInfo.uri
        source.isPublic = sourceInfo.isPublic
        
        source.allowedClientIds = sourceInfo.allowedClientIds

        source.credential =
                sourceInfo.credential?.let {
                    when (it) {
                        is BasicCredentialDto -> BasicCredential(it.username, it.password)
                        is OAuth2CredentialDto ->
                                OAuth2Credential(it.tokenUrl, it.clientId, it.clientSecret)
                        else -> throw IllegalArgumentException("Unsupported credential type")
                    }
                }

        sourceDao.persist(source)
        return toResponse(source)
    }

    @Transactional
    fun remove(id: String) {
        logger.info("Removendo Source com id $id")
        val source = sourceDao.findById(id) ?: throw NotFoundException("Source not found")
        
        aclValidator.validateOwnership(source)
        
        sourceDao.deleteById(id)
    }

    private fun toResponse(source: Source): SourceResponse {
        val credentialDto =
                source.credential?.let {
                    when (it) {
                        is BasicCredential -> BasicCredentialDto(it.username, "********")
                        is OAuth2Credential ->
                                OAuth2CredentialDto(it.tokenUrl, it.clientId, "********")
                        else -> null
                    }
                }

        val acoes = createListaAcoes(source.id)

        return SourceResponse(
                source.id,
                source.uri,
                credentialDto,
                source.isPublic,
                source.allowedClientIds,
                source.createdBy,
                source.createdAt,
                source.lastUpdatedAt,
                acoes
        )
    }

    private fun createListaAcoes(clientId: String): Collection<Acao> {
        val uri = URI("#/v1/source/$clientId").toString()
        return listOf(
                Acao("atualiza", uri, Method.PUT),
                Acao("remove", uri, Method.DELETE),
                Acao("recupera", uri, Method.GET)
        )
    }
}
