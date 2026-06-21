package br.gov.serpro.vaas.service

import br.gov.serpro.vaas.client.SourceApiClient
import br.gov.serpro.vaas.domain.Source
import br.gov.serpro.vaas.dto.ValidationItem
import br.gov.serpro.vaas.dto.ValidationRequest
import br.gov.serpro.vaas.dto.ValidationType
import br.gov.serpro.vaas.security.AclValidator
import jakarta.ws.rs.ForbiddenException
import org.jboss.logging.Logger
import org.junit.jupiter.api.Assertions.*
import org.junit.jupiter.api.BeforeEach
import org.junit.jupiter.api.Test
import org.mockito.Mockito.*

class ValidationServiceTest {

    private lateinit var validationService: ValidationService
    private lateinit var sourceServiceMock: SourceService
    private lateinit var aclValidatorMock: AclValidator
    private lateinit var sourceApiClientMock: SourceApiClient
    private lateinit var loggerMock: Logger

    @BeforeEach
    fun setUp() {
        sourceServiceMock = mock(SourceService::class.java)
        aclValidatorMock = mock(AclValidator::class.java)
        sourceApiClientMock = mock(SourceApiClient::class.java)
        loggerMock = mock(Logger::class.java)

        validationService = ValidationService()
        validationService.sourceService = sourceServiceMock
        validationService.aclValidator = aclValidatorMock
        validationService.sourceApiClient = sourceApiClientMock
        validationService.logger = loggerMock
    }

    @Test
    fun `test validate retrieves source and processes correctly`() {
        val request =
                ValidationRequest(
                        "source-doc",
                        "cpf",
                        "123",
                        listOf(ValidationItem(attribute = "nome", value = "Joao", path = "nome", type = ValidationType.REGISTRATION))
                )

        val source = mock(Source::class.java)
        `when`(sourceServiceMock.recuperaEntidade("source-doc")).thenReturn(source)

        val jsonResponse = """[{"nome": "Joao"}]"""
        `when`(sourceApiClientMock.getApiResponse(source, request)).thenReturn(jsonResponse)

        val response = validationService.validate(request)

        assertNotNull(response)
        assertEquals("source-doc", response?.sourceId)
        val result = response?.validation_results?.first()
        assertEquals(true, result?.APPROVED)
        
        // Verifica se a checagem de ACL foi chamada
        verify(aclValidatorMock).validateAccessForValidation(source)
    }

    @Test
    fun `test validate throws exception if private source and client invalid`() {
        val request = ValidationRequest("source-priv", "cpf", "111", listOf())

        val source = mock(Source::class.java)
        `when`(sourceServiceMock.recuperaEntidade("source-priv")).thenReturn(source)
        
        // Simula a exceção sendo lançada pelo validador mockado
        doThrow(ForbiddenException("Acesso negado")).`when`(aclValidatorMock).validateAccessForValidation(source)

        assertThrows(ForbiddenException::class.java) { validationService.validate(request) }
    }

    @Test
    fun `test validate throws 422 exception if source not found`() {
        val request = ValidationRequest("invalid-source", "cpf", "111", listOf())

        `when`(sourceServiceMock.recuperaEntidade("invalid-source")).thenReturn(null)

        val exception =
                assertThrows(jakarta.ws.rs.WebApplicationException::class.java) {
                    validationService.validate(request)
                }
        assertEquals(422, exception.response.status)

        val entity = exception.response.entity as Map<*, *>
        assertEquals("A fonte de dados informada não foi encontrada", entity["message"])
    }
}
