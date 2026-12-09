package uk.ac.chester.fuelaround.ui.screens

import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import uk.ac.chester.fuelaround.viewmodels.SiteListViewModel

@Composable
fun FuelAroundApp() {
    val navController = rememberNavController()
    val viewModel: SiteListViewModel = viewModel()
    val sites by viewModel.sites.collectAsState()

    NavHost(
        navController = navController,
        startDestination = "sites"
    ) {
        composable("sites")
        {
            SiteListView(
                viewModel = viewModel,
                //pass implementation of onSiteSelected to SiteListView, e.g.
                onSiteSelected = { site ->
                    navController.navigate("map/${site.id}")
                }
            )
        }
        composable(
            route = "map/{siteId}"
        )
        {
            entry ->
            val siteId = entry.arguments?.getString("siteId")!!
            val site = sites.first{it.id == siteId}
            SiteMapView(site.displayBrand,siteId,
                site.location,
                viewModel.isFavourite(siteId),
                onToggleFavourite = viewModel::toggleFavourite)
        }
    }
}
