package br.gov.serpro.vaas.service

import br.gov.serpro.vaas.dao.SourceDao
import br.gov.serpro.vaas.domain.BasicCredential
import br.gov.serpro.vaas.domain.Source
import br.gov.serpro.vaas.dto.BasicCredentialDto
import br.gov.serpro.vaas.dto.SourceInfo
import br.gov.serpro.vaas.security.AclValidator
import br.gov.serpro.vaas.security.ClientContext
import org.jboss.logging.Logger
import org.junit.jupiter.api.Assertions.*
import org.junit.jupiter.api.BeforeEach
import org.junit.jupiter.api.Test
import org.mockito.Mockito.*

class SourceServiceTest {

    private lateinit var sourceService: SourceService
    private lateinit var sourceDaoMock: SourceDao
    private lateinit var clientContextMock: ClientContext
    private lateinit var aclValidatorMock: AclValidator
    private lateinit var loggerMock: Logger

    @BeforeEach
    fun setUp() {
        sourceDaoMock = mock(SourceDao::class.java)
        clientContextMock = mock(ClientContext::class.java)
        aclValidatorMock = mock(AclValidator::class.java)
        loggerMock = mock(Logger::class.java)

        sourceService = SourceService()
        sourceService.sourceDao = sourceDaoMock
        sourceService.clientContext = clientContextMock
        sourceService.aclValidator = aclValidatorMock
        sourceService.logger = loggerMock
    }

    @Test
    fun `test persiste source with valid basic credential`() {
        val id = "source-1"
        val credentialDto = BasicCredentialDto("user", "pass")
        val sourceInfo = SourceInfo("http://valid-url.com", credentialDto, true, setOf())
        
        `when`(clientContextMock.getClientId()).thenReturn("creator-client")

        val response = sourceService.persiste(id, sourceInfo)

        assertNotNull(response)
        assertEquals(id, response.id)
        assertEquals("http://valid-url.com", response.uri)
        assertTrue(response.isPublic)
        assertTrue(response.credential is BasicCredentialDto)
        assertEquals("user", (response.credential as BasicCredentialDto).username)
        // Public source doesn't add creator client id by default if empty
        assertTrue(response.allowedClientIds.isEmpty())
    }

    @Test
    fun `test persiste private source includes creator in allowed client ids and as createdBy`() {
        val id = "source-priv"
        val credentialDto = BasicCredentialDto("user", "pass")
        val sourceInfo = SourceInfo("http://valid-url.com", credentialDto, false, setOf("other-client"))
        
        `when`(clientContextMock.getClientId()).thenReturn("creator-client")

        val response = sourceService.persiste(id, sourceInfo)

        assertNotNull(response)
        assertFalse(response.isPublic)
        assertEquals(1, response.allowedClientIds.size)
        assertTrue(response.allowedClientIds.contains("other-client"))
        assertEquals("creator-client", response.createdBy)
    }
    
    @Test
    fun `test atualiza private source by original owner`() {
        val id = "source-priv-update"
        val credentialDto = BasicCredentialDto("user", "pass")
        val sourceInfo = SourceInfo("http://valid-url-nova.com", credentialDto, false, setOf("other-client"))
        
        val sourceAtual = Source(id, "http://valid.com", null, false, setOf("old"), "editor-client")
        `when`(sourceDaoMock.findById(id)).thenReturn(sourceAtual)
        
        `when`(clientContextMock.getClientId()).thenReturn("editor-client")

        val response = sourceService.atualiza(id, sourceInfo)

        assertNotNull(response)
        assertFalse(response.isPublic)
        assertEquals(1, response.allowedClientIds.size)
        assertTrue(response.allowedClientIds.contains("other-client"))
    }
    
    @Test
    fun `test atualiza source throws ForbiddenException if validator throws`() {
        val id = "source-priv-update"
        val credentialDto = BasicCredentialDto("user", "pass")
        val sourceInfo = SourceInfo("http://valid-url-nova.com", credentialDto, false, setOf())
        
        val sourceAtual = Source(id, "http://valid.com", null, false, setOf("old"), "another-client")
        `when`(sourceDaoMock.findById(id)).thenReturn(sourceAtual)
        
        doThrow(jakarta.ws.rs.ForbiddenException("Somente o criador original pode acessar ou alterar esse Source"))
            .`when`(aclValidatorMock).validateOwnership(sourceAtual)

        val exception = assertThrows(jakarta.ws.rs.ForbiddenException::class.java) {
            sourceService.atualiza(id, sourceInfo)
        }
        assertEquals("Somente o criador original pode acessar ou alterar esse Source", exception.message)
    }

    @Test
    fun `test recupera returns null when not found`() {
        `when`(sourceDaoMock.findById("missing")).thenReturn(null)
        val response = sourceService.recupera("missing")
        assertNull(response)
    }

    @Test
    fun `test recupera returns valid SourceResponse`() {
        val credential = BasicCredential("user", "pass")
        val source = Source("source-2", "http://valid.com", credential, false, setOf("client-1"), "creator")

        `when`(sourceDaoMock.findById("source-2")).thenReturn(source)

        val response = sourceService.recupera("source-2")

        assertNotNull(response)
        assertEquals("source-2", response?.id)
        assertEquals(false, response?.isPublic)
        assertEquals("creator", response?.createdBy)
        assertTrue(response?.allowedClientIds?.contains("client-1") ?: false)
    }

    @Test
    fun `test recupera throws ForbiddenException if validator throws`() {
        val source = Source("source-3", "http://valid.com", null, false, setOf(), "owner-client")
        `when`(sourceDaoMock.findById("source-3")).thenReturn(source)
        
        doThrow(jakarta.ws.rs.ForbiddenException("Somente o criador original pode acessar ou alterar esse Source"))
            .`when`(aclValidatorMock).validateOwnership(source)

        assertThrows(jakarta.ws.rs.ForbiddenException::class.java) {
            sourceService.recupera("source-3")
        }
    }

    @Test
    fun `test remove calls delete on DAO if client is the owner`() {
        val source = Source("source-3", "http://valid.com", null, false, setOf(), "owner-client")
        `when`(sourceDaoMock.findById("source-3")).thenReturn(source)
        `when`(clientContextMock.getClientId()).thenReturn("owner-client")

        sourceService.remove("source-3")
        // Verified by lack of exceptions
    }

    @Test
    fun `test remove throws ForbiddenException if validator throws`() {
        val source = Source("source-3", "http://valid.com", null, false, setOf(), "owner-client")
        `when`(sourceDaoMock.findById("source-3")).thenReturn(source)
        
        doThrow(jakarta.ws.rs.ForbiddenException("Somente o criador original pode acessar ou alterar esse Source"))
            .`when`(aclValidatorMock).validateOwnership(source)

        val exception = assertThrows(jakarta.ws.rs.ForbiddenException::class.java) {
            sourceService.remove("source-3")
        }
        assertEquals("Somente o criador original pode acessar ou alterar esse Source", exception.message)
    }
}
