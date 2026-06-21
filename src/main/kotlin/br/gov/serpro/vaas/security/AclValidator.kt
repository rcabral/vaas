package br.gov.serpro.vaas.security

import br.gov.serpro.vaas.domain.Source
import jakarta.enterprise.context.ApplicationScoped
import jakarta.inject.Inject
import jakarta.ws.rs.ForbiddenException
import org.jboss.logging.Logger

@ApplicationScoped
class AclValidator {

    @Inject lateinit var clientContext: ClientContext
    @Inject lateinit var logger: Logger

    fun validateAccessForValidation(source: Source) {
        if (!source.isPublic) {
            val clientId = clientContext.getClientId()
            if (clientId == null || (!source.allowedClientIds.contains(clientId) && source.createdBy != clientId)) {
                logger.warn(
                    "Acesso negado ao clientId $clientId para validar com a fonte de dados privada: ${source.id}"
                )
                throw ForbiddenException("O cliente $clientId não tem permissão para realizar validações com a fonte de dados privada: ${source.id}")
            }
        }
    }

    fun validateOwnership(source: Source) {
        val currentClientId = clientContext.getClientId()
        // Se a fonte nao tiver um criador configurado, por ser legado ou outro motivo, permitimos
        if (source.createdBy != null && source.createdBy != currentClientId) {
            logger.warn(
                "Acao bloqueada. Cliente $currentClientId tentou acessar ou alterar Source criado por ${source.createdBy}"
            )
            throw ForbiddenException("Somente o criador original pode acessar ou alterar esse Source")
        }
    }
}
