package uk.ac.chester.fuelaround.domain

import uk.ac.chester.fuelaround.domain.models.FuelType
import uk.ac.chester.fuelaround.domain.models.PriceBracket
import uk.ac.chester.fuelaround.domain.models.Site

class PriceClassifier {

    private val fuelPriceRanges = mutableMapOf<FuelType, ClosedFloatingPointRange<Double>>()

    private val lowerThirdPricePoint = mutableMapOf<FuelType, Double>()
    private val upperThirdPricePoint = mutableMapOf<FuelType, Double>()

    private fun getPriceRange(fuelType: FuelType, sites: List<Site>): ClosedFloatingPointRange<Double> {
        fuelPriceRanges[fuelType]?.let {
            return it
        }
        if (sites.isEmpty()) {
            return 1.0..2.0 //safe range for loading
        }
        var min: Double? = null
        var max: Double? = null
        for (site in sites){
            val price = site.priceForFuelType(fuelType) ?: continue
            if (min == null || price < min) { min = price }
            if (max == null || price > max) { max = price }
        }
        val range = (min ?: 1.0)..(max ?: 2.0)
        fuelPriceRanges[fuelType] = range
        return range
    }

    fun getBracket(price: Double?, fuelType: FuelType, sites: List<Site>): PriceBracket {
        price ?: return PriceBracket.MID
        val range = getPriceRange(fuelType, sites)
        val lower = lowerThirdPricePoint.getOrPut(fuelType) {
            ((range.endInclusive - range.start) / 3.0) + range.start
        }
        val upper = upperThirdPricePoint.getOrPut(fuelType) {
            range.endInclusive - ((range.endInclusive - range.start) / 3.0)
        }
        return when {
            price < lower -> PriceBracket.LOW
            price > upper -> PriceBracket.HIGH
            else -> PriceBracket.MID
        }
    }

    fun clear() {
        fuelPriceRanges.clear()
        lowerThirdPricePoint.clear()
        upperThirdPricePoint.clear()
    }
}
