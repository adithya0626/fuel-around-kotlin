package uk.ac.chester.fuelaround.data

import android.Manifest
import android.content.Context
import android.content.pm.PackageManager
import android.location.Location
import android.location.LocationListener
import android.location.LocationManager
import androidx.annotation.RequiresPermission
import androidx.core.content.ContextCompat
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

class UserLocationManager {

    private val _location = MutableStateFlow<Location?>(null)
    val location: StateFlow<Location?> = _location.asStateFlow()

    private lateinit var manager: LocationManager

    private val listener = LocationListener { location -> _location.value = location }

    private fun hasFineLocationPermission(context: Context): Boolean =
        ContextCompat.checkSelfPermission(
            context,
            Manifest.permission.ACCESS_FINE_LOCATION
        ) == PackageManager.PERMISSION_GRANTED

    private fun canUseProvider(provider: String, context: Context): Boolean {
        return !(provider == LocationManager.GPS_PROVIDER &&
                !hasFineLocationPermission(context))
    }

    private fun isRecent(location: Location): Boolean {
        return System.currentTimeMillis() - location.time < 5 * 60 * 1000
    }

    @RequiresPermission(anyOf = [Manifest.permission.ACCESS_FINE_LOCATION, Manifest.permission.ACCESS_COARSE_LOCATION])
    fun start(context: Context) {
        //get the location manager
        manager = context.getSystemService(Context.LOCATION_SERVICE) as LocationManager
        //get the providers, e.g. GPS, WiFi
        val providers = manager.getProviders(true)
        providers.forEach { provider ->
            //ignore providers we can't use
            if (!canUseProvider(provider, context)
            ) {
                return@forEach //like 'continue', but for a lambda
            }
            manager.requestLocationUpdates(
                provider,
                10_000L, // minimum time between updates (ms)
                10f, // minimum distance between updates (metres)
                listener
            )
        }
        var bestLocation: Location? = null
        for (provider in providers) {
            if (!canUseProvider(provider, context)
            ) {
                continue //skip to next provider
            }
            val providerLocation = manager.getLastKnownLocation(provider)


            if (providerLocation != null) {
                //is the new location better (than previous, or nothing)
                if (isRecent(providerLocation)) {
                    if (bestLocation == null ||
                        providerLocation.accuracy < bestLocation.accuracy
                    ) { //found a more accurate location
                        bestLocation = providerLocation
                    }
                }
            }
        }
        _location.value = bestLocation
    }

    fun stop() {
        manager.removeUpdates(listener)
    }
}
