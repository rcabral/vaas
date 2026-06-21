package br.gov.serpro.vaas.security

import br.gov.serpro.vaas.domain.Source
import jakarta.ws.rs.ForbiddenException
import org.jboss.logging.Logger
import org.junit.jupiter.api.Assertions.assertThrows
import org.junit.jupiter.api.BeforeEach
import org.junit.jupiter.api.Test
import org.mockito.Mockito.mock
import org.mockito.Mockito.`when`

class AclValidatorTest {

    private lateinit var aclValidator: AclValidator
    private lateinit var clientContextMock: ClientContext
    private lateinit var loggerMock: Logger

    @BeforeEach
    fun setUp() {
        clientContextMock = mock(ClientContext::class.java)
        loggerMock = mock(Logger::class.java)

        aclValidator = AclValidator()
        aclValidator.clientContext = clientContextMock
        aclValidator.logger = loggerMock
    }

    @Test
    fun `test access granted for public source`() {
        val source = mock(Source::class.java)
        `when`(source.isPublic).thenReturn(true)
        
        // Deve executar sem lançar exception independente do client context
        aclValidator.validateAccessForValidation(source)
    }

    @Test
    fun `test access granted for private source when client is in allowed list`() {
        val source = mock(Source::class.java)
        `when`(source.isPublic).thenReturn(false)
        `when`(source.allowedClientIds).thenReturn(setOf("valid-client-id"))
        
        `when`(clientContextMock.getClientId()).thenReturn("valid-client-id")

        // Deve executar sem lançar exception para um client valido
        aclValidator.validateAccessForValidation(source)
    }

    @Test
    fun `test access denied for private source when client is not in allowed list`() {
        val source = mock(Source::class.java)
        `when`(source.id).thenReturn("private-source")
        `when`(source.isPublic).thenReturn(false)
        `when`(source.allowedClientIds).thenReturn(setOf("valid-client-id"))
        
        `when`(clientContextMock.getClientId()).thenReturn("invalid-client")

        assertThrows(ForbiddenException::class.java) {
            aclValidator.validateAccessForValidation(source)
        }
    }

    @Test
    fun `test access granted for private source when client is the creator`() {
        val source = mock(Source::class.java)
        `when`(source.isPublic).thenReturn(false)
        `when`(source.allowedClientIds).thenReturn(setOf("outro-cliente"))
        `when`(source.createdBy).thenReturn("creator-id")
        
        `when`(clientContextMock.getClientId()).thenReturn("creator-id")

        // Deve executar sem lançar exception, pois o client, mesmo nao estando em allowedList, eh o dono.
        aclValidator.validateAccessForValidation(source)
    }

    @Test
    fun `test access denied for private source when client is null`() {
        val source = mock(Source::class.java)
        `when`(source.id).thenReturn("private-source")
        `when`(source.isPublic).thenReturn(false)
        `when`(source.allowedClientIds).thenReturn(setOf("valid-client-id"))
        
        `when`(clientContextMock.getClientId()).thenReturn(null)

        assertThrows(ForbiddenException::class.java) {
            aclValidator.validateAccessForValidation(source)
        }
    }

    @Test
    fun `test ownership granted for creator`() {
        val source = mock(Source::class.java)
        `when`(source.createdBy).thenReturn("creator-id")
        `when`(clientContextMock.getClientId()).thenReturn("creator-id")
        
        aclValidator.validateOwnership(source)
    }

    @Test
    fun `test ownership granted for null creator (legacy)`() {
        val source = mock(Source::class.java)
        `when`(source.createdBy).thenReturn(null)
        `when`(clientContextMock.getClientId()).thenReturn("any-id")
        
        aclValidator.validateOwnership(source)
    }

    @Test
    fun `test ownership denied for different client`() {
        val source = mock(Source::class.java)
        `when`(source.createdBy).thenReturn("creator-id")
        `when`(clientContextMock.getClientId()).thenReturn("other-id")
        
        assertThrows(ForbiddenException::class.java) {
            aclValidator.validateOwnership(source)
        }
    }
}
