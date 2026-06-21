package br.gov.serpro.vaas.validation

import br.gov.serpro.vaas.dto.ValidationResult
import br.gov.serpro.vaas.dto.Format

class RegistrationValidation : Validation {
    override fun execute(context: ValidationContext): ValidationResult {
        val similarity = calculateSimilarity(context.value, context.referenceValue)
        val approved = similarity >= 0.95

        return ValidationResult(
            attribute = context.attribute,
            APPROVED = approved,
            similarity = similarity,
            classification = null
        )
    }

    private fun calculateSimilarity(str1: String, str2: String): Double {
        val maxLength = maxOf(str1.length, str2.length)
        if (maxLength == 0) return 1.0 // Se ambos vazios, a similaridade é de 100%

        val commonChars = str1.commonPrefixWith(str2).length
        return commonChars.toDouble() / maxLength
    }
}
