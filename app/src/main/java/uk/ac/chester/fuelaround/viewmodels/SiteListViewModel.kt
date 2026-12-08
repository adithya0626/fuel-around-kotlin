package uk.ac.chester.fuelaround.viewmodels

import android.Manifest
import android.app.Application
import android.location.Location
import androidx.annotation.RequiresPermission
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import uk.ac.chester.fuelaround.data.SettingsRepository
import uk.ac.chester.fuelaround.data.SiteService
import uk.ac.chester.fuelaround.data.UserLocationManager
import uk.ac.chester.fuelaround.domain.PriceClassifier
import uk.ac.chester.fuelaround.domain.models.FuelType
import uk.ac.chester.fuelaround.domain.models.Site
import uk.ac.chester.fuelaround.domain.models.SiteFilter
import uk.ac.chester.fuelaround.domain.models.filterBy
import java.time.Duration
import java.time.Instant

class SiteListViewModel(application: Application) : AndroidViewModel(application) {

    private val _sites = MutableStateFlow(emptyList<Site>())
    private val _searchText = MutableStateFlow("")
    private val _showFavourites = MutableStateFlow(false)

    val sites: StateFlow<List<Site>> = _sites
    val searchText: StateFlow<String> = _searchText
    val showFavourites: StateFlow<Boolean> = _showFavourites

    var isLoading by mutableStateOf( false)
        private set
    var didLoadOnce by mutableStateOf( false)
        private set

    private var lastLoad : Instant? = null
    private val service = SiteService()
    private val locationManager = UserLocationManager()

    fun updateSearchText(text: String) {
        _searchText.value = text
    }
    fun toggleShowFavourites() {
        _showFavourites.value = !_showFavourites.value
    }

    private val priceClassifier = PriceClassifier()

    val maxDistanceMiles: StateFlow<Double> = SettingsRepository.maxDistanceMiles
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), 5.0)
    fun updateMaxDistanceMiles(miles: Double) {
        viewModelScope.launch {
            SettingsRepository.saveMaxDistanceMiles(miles)
        }
    }

    val sortByPrice: StateFlow<Boolean> = SettingsRepository.sortByPrice
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), false)
    fun updateSortByPrice(sortByPrice: Boolean){
        viewModelScope.launch {
            SettingsRepository.saveSortByPrice(sortByPrice)
        }
    }

    val selectedFuel: StateFlow<FuelType> = SettingsRepository.selectedFuelType
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), FuelType.E10)
    fun updateSelectedFuel(type: FuelType){
        viewModelScope.launch {
            SettingsRepository.saveSelectedFuelType(type)
        }
    }

    //not using MutableSet because it complicates saving
    private val favourites: StateFlow<Set<String>> = SettingsRepository.favourites
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptySet())
    fun toggleFavourite(siteId: String){
        val updatedSet = if (siteId in favourites.value){
            favourites.value - siteId
        } else {
            favourites.value + siteId
        }
        viewModelScope.launch {
            SettingsRepository.saveFavourites(updatedSet)
        }
    }

    val deviceLocation: StateFlow<Location?> = locationManager.location
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), null)

    val hasLocation: StateFlow<Boolean> = combine(deviceLocation) { args -> args[0] != null }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), false)

    @RequiresPermission(anyOf = [Manifest.permission.ACCESS_FINE_LOCATION, Manifest.permission.ACCESS_COARSE_LOCATION])
    fun useDeviceLocation() {
        locationManager.start(getApplication())
    }

    private fun calculateDistanceTo(site: Site): Double? {
        val loc = deviceLocation.value ?: return null
        val siteLoc = Location("").apply {
            latitude = site.location.latitude
            longitude = site.location.longitude
        }
        return loc.distanceTo(siteLoc).toDouble()
    }

    fun isFavourite(siteId: String) : Boolean {
        return favourites.value.contains(siteId)
    }

    val displayedSites: StateFlow<List<Site>> = combine(
        _sites,
        _searchText,
        _showFavourites,
        maxDistanceMiles,
        sortByPrice,
        selectedFuel,
        deviceLocation,
        favourites //although not used, if not observed favourites will not work
    ) { args ->
        val allSites = args[0] as List<Site>
        val search = args[1] as String
        val showFavs = args[2] as Boolean
        val distance = args[3] as Double
        val sort = args[4] as Boolean
        val fuel = args[5] as FuelType
        val loc = args[6] as Location?
        // If we don't have a location or sites yet, show nothing.
        if (loc == null || allSites.isEmpty()) return@combine emptyList<Site>()
        val filter = SiteFilter(fuel, search, distance, showFavs, sort)

        allSites.filterBy(
            filter = filter,
            isFavourite = { id -> favourites.value.contains(id) },
            distanceTo = { site -> calculateDistanceTo(site) ?: 0.0 }
        )
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    fun rowModelFor(site: Site): SiteRowModel {
        return SiteRowModel(
            site,
            selectedFuel.value,
            priceClassifier.getBracket(site.priceForFuelType(selectedFuel.value), selectedFuel.value, displayedSites.value),
            calculateDistanceTo(site),
            isFavourite(site.id)
        )
    }

    fun load(force: Boolean = false) {
        viewModelScope.launch {
            if (isLoading) return@launch
            val refreshInterval = Duration.ofMinutes(30) //import java.time.Duration for this, not the Kotlin version
            if (!force && lastLoad != null && Duration.between(lastLoad, Instant.now()) < refreshInterval) return@launch
            isLoading = true
            try {
                val newSites = service.fetchAllSites()
                priceClassifier.clear() // Clear cache so brackets are recalculated for new data
                _sites.value = newSites
                didLoadOnce = true
                lastLoad = Instant.now()
            } finally {
                isLoading = false
            }
        }
    }

    override fun onCleared() {
        locationManager.stop()
    }
}
