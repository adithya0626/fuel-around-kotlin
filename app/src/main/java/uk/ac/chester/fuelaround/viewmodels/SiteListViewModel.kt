package uk.ac.chester.fuelaround.viewmodels

import android.app.Application
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.AndroidViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import uk.ac.chester.fuelaround.data.SiteService
import uk.ac.chester.fuelaround.data.UserLocationManager
import uk.ac.chester.fuelaround.domain.models.Site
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
}
