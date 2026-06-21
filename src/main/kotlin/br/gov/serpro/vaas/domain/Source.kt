package br.gov.serpro.vaas.domain

import io.quarkus.hibernate.orm.panache.kotlin.PanacheEntityBase
import jakarta.persistence.*
import java.net.URI

@Entity
@Table(name = "sources")
class Source : PanacheEntityBase {
    @Id lateinit var id: String

    @Column(nullable = false) lateinit var uri: String

    @OneToOne(cascade = [CascadeType.ALL], orphanRemoval = true)
    @JoinColumn(name = "credential_id")
    var credential: Credential? = null

    @Column(name = "is_public", nullable = false) var isPublic: Boolean = true

    @ElementCollection(fetch = FetchType.EAGER)
    @CollectionTable(
            name = "source_allowed_clients",
            joinColumns = [JoinColumn(name = "source_id")]
    )
    @Column(name = "client_id")
    var allowedClientIds: Set<String> = mutableSetOf()

    @Column(name = "created_by", updatable = false)
    var createdBy: String? = null

    @org.hibernate.annotations.CreationTimestamp
    @Column(name = "created_at", updatable = false)
    var createdAt: java.time.LocalDateTime? = null

    @org.hibernate.annotations.UpdateTimestamp
    @Column(name = "last_updated_at")
    var lastUpdatedAt: java.time.LocalDateTime? = null

    constructor()

    constructor(
            id: String,
            uri: String,
            credential: Credential?,
            isPublic: Boolean,
            allowedClientIds: Set<String>,
            createdBy: String? = null
    ) {
        this.id = id
        this.uri = uri
        this.credential = credential
        this.isPublic = isPublic
        this.allowedClientIds = allowedClientIds
        this.createdBy = createdBy
    }

    fun resourceLocation(): URI {
        return URI("#/v1/source/${this.id}")
    }
}
