package uk.ac.chester.fuelaround.domain.models

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable
import kotlinx.serialization.json.JsonPrimitive
import kotlinx.serialization.json.doubleOrNull

@Serializable
data class Coordinates(
    @SerialName("latitude")
    private val latitudeJson: JsonPrimitive,

    @SerialName("longitude")
    private val longitudeJson: JsonPrimitive
) {
    val latitude: Double
        get() = latitudeJson.doubleOrNull ?: latitudeJson.content.toDouble()

    val longitude: Double
        get() = longitudeJson.doubleOrNull ?: longitudeJson.content.toDouble()
}
