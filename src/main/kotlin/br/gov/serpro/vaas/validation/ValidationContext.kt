package br.gov.serpro.vaas.validation

import br.gov.serpro.vaas.dto.Format

data class ValidationContext(
    val attribute: String,
    val value: String,
    val referenceValue: String,
    val format: Format = Format.STRING
)
