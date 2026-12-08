package uk.ac.chester.fuelaround.domain.models

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

enum class FuelType(val shortName: String) {
    E10("E10"),
    E5("E5"),
    B7("Diesel"),
    SDV("SDV")
}

@Serializable
data class Prices (
    @SerialName("E10")
    val e10: Double? = null,
    @SerialName("B7")
    val b7: Double? = null,
    @SerialName("E5")
    val e5: Double? = null,
    @SerialName("SDV")
    val sdv: Double? = null
)
