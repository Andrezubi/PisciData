package ucb.piscidata.database.data.dto

import kotlinx.serialization.Serializable

@Serializable
data class HealthTreatmentDto(
    val id: Int = 0,
    val productionCycleId: Int = 0,
    val pondCode: String = "",
    val pondName: String = "",
    val speciesName: String = "",
    val eventDate: String = "",
    val problemTitle: String = "",
    val symptoms: String = "",
    val treatmentName: String? = null,
    val medication: String? = null,
    val dosage: String? = null,
    val severity: String = "Media",
    val status: String = "En tratamiento",
    val notes: String? = null
)

@Serializable
data class CreateHealthTreatmentRequestDto(
    val productionCycleId: Int,
    val eventDate: String,
    val problemTitle: String,
    val symptoms: String,
    val treatmentName: String? = null,
    val medication: String? = null,
    val dosage: String? = null,
    val severity: String = "Media",
    val status: String = "En tratamiento",
    val notes: String? = null
)

@Serializable
data class UpdateHealthTreatmentRequestDto(
    val eventDate: String,
    val problemTitle: String,
    val symptoms: String,
    val treatmentName: String? = null,
    val medication: String? = null,
    val dosage: String? = null,
    val severity: String = "Media",
    val status: String = "En tratamiento",
    val notes: String? = null
)

