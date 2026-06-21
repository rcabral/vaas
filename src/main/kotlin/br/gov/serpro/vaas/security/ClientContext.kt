package br.gov.serpro.vaas.security

import jakarta.enterprise.context.RequestScoped
import jakarta.ws.rs.core.Context
import jakarta.ws.rs.core.HttpHeaders
import org.eclipse.microprofile.config.inject.ConfigProperty

@RequestScoped
class ClientContext {

    @Context
    lateinit var headers: HttpHeaders

    @ConfigProperty(name = "vaas.security.mock.enabled", defaultValue = "false")
    var mockEnabled: Boolean = false

    @ConfigProperty(name = "vaas.security.mock.client-id", defaultValue = "")
    var mockClientId: String = ""

    fun getClientId(): String? {
        if (mockEnabled && mockClientId.isNotBlank()) {
            return mockClientId
        }

        // Tenta extrair do header "X-Client-Id" como sugerido, 
        // ou poderia ser mapeado do Token JWT real injetando autowired JsonWebToken
        return headers.getHeaderString("X-Client-Id")
    }
}
