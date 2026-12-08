package uk.ac.chester.fuelaround.data

import android.util.Log
import io.ktor.client.HttpClient
import io.ktor.client.call.body
import io.ktor.client.engine.android.Android
import io.ktor.client.plugins.contentnegotiation.ContentNegotiation
import io.ktor.client.request.get
import io.ktor.client.request.headers
import io.ktor.serialization.kotlinx.json.json
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.async
import kotlinx.coroutines.awaitAll
import kotlinx.coroutines.coroutineScope
import kotlinx.serialization.json.Json
import uk.ac.chester.fuelaround.domain.models.Site
import uk.ac.chester.fuelaround.domain.models.SitesResponse

class SiteService {

    private val endpoints = arrayOf(
        "https://fuelprices.asconagroup.co.uk/newfuel.json", //Ascona
        "https://storelocator.asda.com/fuel_prices_data.json", //ASDA
        "https://fuelprices.esso.co.uk/latestdata.json", //Esso & Tesco
        "https://jetlocal.co.uk/fuel_prices_data.json", //Jet
        "https://www.morrisons.com/fuel-prices/fuel.json", //Morrisons
        "https://moto-way.com/fuel-price/fuel_prices.json", //Moto
        "https://fuel.motorfuelgroup.com/fuel_prices_data.json", //Motor Fuel Group
        "https://www.rontec-servicestations.co.uk/fuel-prices/data/fuel_prices_data.json", //Rontec
        "https://api.sainsburys.co.uk/v1/exports/latest/fuel_prices_data.json", //Sainsburys
        "https://www.sgnretail.uk/files/data/SGN_daily_fuel_prices.json", //SGN
        "https://www.shell.co.uk/fuel-prices-data.html", //Shell
        "https://www.tesco.com/fuel_prices/fuel_prices_data.json" //Tesco
    )

    private val bpEndpoint = "https://www.bp.com/en_gb/united-kingdom/home/fuelprices/fuel_prices_data.json"

    private val client = HttpClient(Android) {
        install(ContentNegotiation) {
            json(
                Json {
                    ignoreUnknownKeys = true
                }
            )
        }
    }

    private suspend fun fetchSites(url: String): List<Site> {
        return try {
            val response = client.get(url)
            val rootResponse: SitesResponse = response.body()
            Log.d("NETWORKING","${rootResponse.stations.size} sites returned OK from $url")
            rootResponse.stations
        } catch (e: CancellationException){
            Log.d("NETWORKING","Request cancelled for $url: ${e.message}")
            emptyList()
        } catch (e: Exception) {
            Log.d("NETWORKING","Deserialisation error for $url: ${e.message}")
            emptyList()
        }
    }

    private suspend fun fetchBpSites(): List<Site> {
        return try {
            val rootResponse: SitesResponse = client.get(bpEndpoint){
                headers {
                    append (
                        "User-Agent",
                        "Mozilla/5.0 (Macintosh; Intel Mac OS X 10.15)"
                    )
                }
            }.body()
            rootResponse.stations
        } catch (e: Exception){
            Log.d("NETWORKING","Error fetching BP sites: ${e.message}")
            emptyList()
        }
    }

    suspend fun fetchAllSites(): List<Site> = coroutineScope {
        val tasks = endpoints.map { url ->
            async {
                fetchSites(url)
            }
        } + async {
            fetchBpSites()
        }
        tasks.awaitAll().flatten()
    }
}
