package uk.ac.chester.fuelaround.data

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringSetPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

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
}
