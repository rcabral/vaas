package br.gov.serpro.vaas.service

import br.gov.serpro.vaas.client.SourceApiClient
import br.gov.serpro.vaas.dto.ValidationItem
import br.gov.serpro.vaas.dto.ValidationRequest
import br.gov.serpro.vaas.dto.ValidationResponse
import br.gov.serpro.vaas.dto.ValidationResult
import br.gov.serpro.vaas.security.AclValidator
import br.gov.serpro.vaas.validation.Validation
import br.gov.serpro.vaas.validation.ValidationContext
import com.fasterxml.jackson.module.kotlin.jacksonObjectMapper
import jakarta.enterprise.context.ApplicationScoped
import jakarta.inject.Inject
import org.jboss.logging.Logger

@ApplicationScoped
class ValidationService {

    @Inject lateinit var sourceService: SourceService

    @Inject lateinit var aclValidator: AclValidator

    @Inject lateinit var logger: Logger

    @Inject lateinit var sourceApiClient: SourceApiClient

    private val objectMapper = jacksonObjectMapper()

    fun validate(request: ValidationRequest): ValidationResponse? {
        logger.info("Iniciando validação para o sourceId: ${request.sourceId}")
        val source =
                sourceService.recuperaEntidade(request.sourceId)
                        ?: throw jakarta.ws.rs.WebApplicationException(
                                jakarta.ws.rs.core.Response.status(422)
                                        .entity(
                                                mapOf(
                                                        "message" to
                                                                "A fonte de dados informada não foi encontrada"
                                                )
                                        )
                                        .build()
                        )

        // Checagem de ACL (RF-06) via componente dedicado
        aclValidator.validateAccessForValidation(source)

        val responseJson = sourceApiClient.getApiResponse(source, request) ?: return null

        try {
            val responseDataList: List<Map<String, Any>> =
                    objectMapper.readValue(responseJson, List::class.java) as List<Map<String, Any>>
            val responseData = responseDataList.firstOrNull() ?: return null

            val validationResults = execute(request.validations, responseData)

            logger.info("Validação concluída com sucesso para o sourceId: ${request.sourceId}")
            return ValidationResponse(
                    request.sourceId,
                    request.key_attribute,
                    request.key_value,
                    validationResults
            )
        } catch (e: Exception) {
            e.printStackTrace()
            return null
        }
    }

    private fun execute(
            validations: List<ValidationItem>,
            responseData: Map<String, Any>
    ): List<ValidationResult> {
        return validations.map { validationItem ->
            val expectedValue = responseData[validationItem.path]?.toString() ?: ""
            val validation = Validation.create(validationItem.type)
            val context = ValidationContext(
                attribute = validationItem.attribute,
                value = validationItem.value,
                referenceValue = expectedValue,
                format = validationItem.format
            )
            validation.execute(context)
        }
    }
}
