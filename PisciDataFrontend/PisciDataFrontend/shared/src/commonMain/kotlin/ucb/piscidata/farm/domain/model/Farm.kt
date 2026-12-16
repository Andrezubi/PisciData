package ucb.piscidata.farm.domain.model

data class Farm(
    val id: Int,
    val name: String,
    val description: String? = null,
    val address: String? = null,
    val latitude: Double? = null,
    val longitude: Double? = null
)
