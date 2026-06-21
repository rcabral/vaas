package br.gov.serpro.vaas.validation

import br.gov.serpro.vaas.dto.ValidationResult
import br.gov.serpro.vaas.dto.Format

class QRCodeValidation : Validation {
    override fun execute(context: ValidationContext): ValidationResult {
        // TODO: Implementar chamada ao componente externo (VIODECODER)
        val similarity = 1.0
        val approved = true

        return ValidationResult(
            attribute = context.attribute,
            APPROVED = approved,
            similarity = similarity,
            classification = null
        )
    }
}
