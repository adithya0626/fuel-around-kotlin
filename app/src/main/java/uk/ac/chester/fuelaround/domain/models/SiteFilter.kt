package uk.ac.chester.fuelaround.domain.models

data class SiteFilter (
    val fuel: FuelType,
    val searchText: String,
    val maxDistanceMiles: Double,
    val showFavourites: Boolean,
    val sortByPrice: Boolean
)

fun List<Site>.filterBy(
    filter: SiteFilter,
    isFavourite: (String) -> Boolean,
    distanceTo: (Site) -> Double?
): List<Site> {

    val maxDistance = filter.maxDistanceMiles * 1609.34
    val filteredSites = mutableListOf<Site>()

    for (site in this) {
        //does the site have the selected fuel
        if (!site.hasFuelOfType(filter.fuel)) {
            continue
        }

        //has the user searched for a brand and does it match
        if (filter.searchText.isNotEmpty() && !site.displayBrand.contains(
                filter.searchText,
                ignoreCase = true
            )
        ) {
            continue
        }

        //is the user choosing to show favourites and is the site a favourite
        if (filter.showFavourites && !isFavourite(site.id)) {
            continue
        }

        //can the distance be calculated
        val distance = distanceTo(site) ?: continue

        //is it close enough, or a favourite
        if (distance > maxDistance && !filter.showFavourites) {
            continue
        }

        filteredSites.add(site)
    }
    return if (filter.sortByPrice) {
        filteredSites.sortedBy { it.priceForFuelType(filter.fuel)!! }
    } else {
        filteredSites.sortedBy { distanceTo(it)!! }
    }
}
