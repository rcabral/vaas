package br.gov.serpro.vaas.dto

import jakarta.validation.constraints.NotBlank

data class ValidationRequest(
        @field:NotBlank val sourceId: String,
        @field:NotBlank val key_attribute: String,
        @field:NotBlank val key_value: String,
        val validations: List<ValidationItem>
)

data class ValidationItem(
        @field:NotBlank val attribute: String,
        val format: Format = Format.STRING,
        @field:NotBlank val value: String,
        @field:NotBlank val path: String,
        val type: ValidationType
) {
    init {
        val validFormats =
                when (type) {
                    ValidationType.REGISTRATION -> listOf(Format.STRING)
                    ValidationType.FACIAL, ValidationType.FACIAL_WITH_LIVENESS ->
                            listOf(Format.JPG, Format.PDF, Format.PNG)
                    ValidationType.DIGITAL -> listOf(Format.ISO, Format.JPG, Format.PNG, Format.WSQ)
                    ValidationType.QR_CODE -> listOf(Format.JPG, Format.PDF, Format.PNG, Format.RAW)
                }
        require(format in validFormats) {
            "Formato inválido. Tipos aceitos para $type: $validFormats"
        }
    }
}

enum class ValidationType {
    REGISTRATION,
    FACIAL,
    FACIAL_WITH_LIVENESS,
    DIGITAL,
    QR_CODE
}

enum class Format {
    JPG,
    PDF,
    PNG,
    ISO,
    WSQ,
    RAW,
    STRING
}
