package br.gov.serpro.vaas.validation

import br.gov.serpro.vaas.dto.Classification
import br.gov.serpro.vaas.dto.ValidationResult
import br.gov.serpro.vaas.dto.Format

class FacialWithLivenessValidation : Validation {
    override fun execute(context: ValidationContext): ValidationResult {
        // TODO: Implementar chamada ao componente externo (AIBIO)
        val similarity = 0.98
        val approved = true

        return ValidationResult(
            attribute = context.attribute,
            APPROVED = approved,
            similarity = similarity,
            classification = Classification.VERY_HIGH_PROBABILITY
        )
    }
}
