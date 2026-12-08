package uk.ac.chester.fuelaround.domain.models

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable
import kotlinx.serialization.json.JsonPrimitive
import java.util.Locale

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

@Serializable
class Site (
    @SerialName("site_id")
    val id: String,
    private val brand: String,
    val address: String,
    val postcode: String,
    val location: Coordinates,
    private val prices: Prices) {

    fun priceForFuelType(type: FuelType) : Double? {
        return when (type) {
            FuelType.E10 -> prices.e10
            FuelType.E5 -> prices.e5
            FuelType.B7 -> prices.b7
            FuelType.SDV -> prices.sdv
        }
    }

    fun hasFuelOfType(type: FuelType) : Boolean {
        return priceForFuelType(type) != null
    }

    val displayBrand: String
        get() {
            if (brand == "SHELL") return "Shell"
            if (brand == "TESCO") return "Tesco"
            return brand
        }

    fun formattedPrice(type: FuelType) : String {
        val price = priceForFuelType(type)
        return price?.let { String.format(Locale.UK,"%.1fp", it) } ?: "N/A"
    }

    companion object {
        val preview = Site(
            id = "gcqfn1wd5k4j",
            brand = "Asda",
            address = "Abbey Park - North London Road, Coventry",
            postcode = "CV3 4AR",
            location = Coordinates(
                latitudeJson = JsonPrimitive(52.3914),
                longitudeJson = JsonPrimitive(-1.4868)
            ),
            prices = Prices(
                e10 = 128.7,
                b7 = 136.7,
                null,
                null
            )
        )
    }
}

@Serializable
data class SitesResponse(val stations: List<Site>)
