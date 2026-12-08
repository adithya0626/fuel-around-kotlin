package uk.ac.chester.fuelaround.viewmodels

import uk.ac.chester.fuelaround.domain.models.FuelType
import uk.ac.chester.fuelaround.domain.models.PriceBracket
import uk.ac.chester.fuelaround.domain.models.Site
import java.util.Locale

class SiteRowModel(
    site: Site,
    fuelType: FuelType,
    val priceBracket: PriceBracket,
    distance: Double?,
    val favourite: Boolean = false
) {

    val brand: String = site.displayBrand
    val fullAddress: String = "${site.address} ${site.postcode}"
    val formattedPrice: String = site.formattedPrice(fuelType)
    val formattedDistance: String? = formatDistance(distance)

    companion object {
        fun formatDistance(distance: Double?) : String? {
            if (distance != null){
                return if (distance > 229) { //250 yards
                    String.format(Locale.UK, "%.2f miles", distance/1609.34 )
                } else {
                    String.format(Locale.UK, "%.0f yards", distance * 1.094)
                }
            }
            return null
        }
    }
}
