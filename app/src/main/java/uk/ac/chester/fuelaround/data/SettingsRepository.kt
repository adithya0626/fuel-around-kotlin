package uk.ac.chester.fuelaround.data

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.doublePreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.core.stringSetPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import uk.ac.chester.fuelaround.domain.models.FuelType

val Context.dataStore : DataStore<androidx.datastore.preferences.core.Preferences> by preferencesDataStore(name = "Settings")

object SettingsRepository {

    private lateinit var dataStore : DataStore<Preferences>

    fun initialise(context: Context) {
        dataStore = context.applicationContext.dataStore
    }

    private val favouritesKey = stringSetPreferencesKey("favourites")

    val favourites: Flow<Set<String>> by lazy {
        dataStore.data.map { prefs -> prefs[favouritesKey] ?: emptySet() }
    }

    suspend fun saveFavourites(favourites: Set<String>) {
        dataStore.edit {
            it[favouritesKey] = favourites
        }
    }

    private val maxDistanceMilesKey = doublePreferencesKey("maxDistanceMiles")

    val maxDistanceMiles: Flow<Double> by lazy {
        dataStore.data.map { prefs -> prefs[maxDistanceMilesKey] ?: 5.0 }
    }

    suspend fun saveMaxDistanceMiles(maxDistanceMiles: Double) {
        dataStore.edit {
            it[maxDistanceMilesKey] = maxDistanceMiles
        }
    }

    private val sortByPriceKey = booleanPreferencesKey("sortByPrice")

    val sortByPrice: Flow<Boolean> by lazy {
        dataStore.data.map { prefs -> prefs[sortByPriceKey] ?: false }
    }

    suspend fun saveSortByPrice(sortByPrice: Boolean) {
        dataStore.edit {
            it[sortByPriceKey] = sortByPrice
        }
    }

    private val fuelKey = stringPreferencesKey("fuelType")
    val selectedFuelType: Flow<FuelType> by lazy {
        dataStore.data.map { prefs ->
            prefs[fuelKey]?.let {
                runCatching { FuelType.valueOf(it) }
                    .getOrDefault(FuelType.E10)
            } ?: FuelType.E10
        }
    }
    suspend fun saveSelectedFuelType(fuelType: FuelType) {
        dataStore.edit {
            it[fuelKey] = fuelType.name
        }
    }
}
