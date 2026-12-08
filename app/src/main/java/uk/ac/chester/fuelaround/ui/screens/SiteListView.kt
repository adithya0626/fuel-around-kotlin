package uk.ac.chester.fuelaround.ui.screens

import android.annotation.SuppressLint
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Button
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.pulltorefresh.PullToRefreshBox
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableDoubleStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import uk.ac.chester.fuelaround.domain.models.FuelType
import uk.ac.chester.fuelaround.domain.models.Site
import uk.ac.chester.fuelaround.ui.components.EmptySites
import uk.ac.chester.fuelaround.ui.components.FilterView
import uk.ac.chester.fuelaround.ui.components.FuelPicker
import uk.ac.chester.fuelaround.ui.components.RequestLocationPermission
import uk.ac.chester.fuelaround.ui.components.SiteList
import uk.ac.chester.fuelaround.ui.components.SiteListTopBar
import uk.ac.chester.fuelaround.viewmodels.SiteListViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SiteListView(
    viewModel: SiteListViewModel,
    onSiteSelected: (Site) -> Unit,
    modifier: Modifier = Modifier
) {
    @SuppressLint("MissingPermission")
    RequestLocationPermission {
        viewModel.useDeviceLocation()
    }

    val maxDistanceMiles by viewModel.maxDistanceMiles.collectAsState()
    val sortByPrice by viewModel.sortByPrice.collectAsState()
    val selectedFuel by viewModel.selectedFuel.collectAsState()
    val hasLocation by viewModel.hasLocation.collectAsState()
    val displayedSites by viewModel.displayedSites.collectAsState()
    val searchText by viewModel.searchText.collectAsState()
    val showFavourites by viewModel.showFavourites.collectAsState()

    val isPremiumSelected = selectedFuel == FuelType.E5 ||
            selectedFuel == FuelType.SDV

    var showFilters by remember { mutableStateOf(false) }
    var draftMaxDistanceMiles by remember { mutableDoubleStateOf(maxDistanceMiles) }
    var draftSortByPrice by remember { mutableStateOf(sortByPrice) }

    LaunchedEffect(hasLocation) {
        if (hasLocation && !viewModel.didLoadOnce) {
            viewModel.load()
        }
    }

    Scaffold(topBar = {
        SiteListTopBar(showFavourites,
            onFiltersClicked = {
                draftMaxDistanceMiles = maxDistanceMiles
                draftSortByPrice = sortByPrice
                showFilters = true
            }, onFavouritesClicked = {
                viewModel.toggleShowFavourites()
            })

    }) { padding ->
        Column(modifier = modifier
            .padding(padding)
            .fillMaxSize()
        ) {
            FuelPicker(selectedFuel, { viewModel.updateSelectedFuel(it) })

            OutlinedTextField(
                value = searchText,
                onValueChange = {
                    viewModel.updateSearchText(it) },
                label = {
                    Text("Filter by retailer") },
                singleLine = true,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp)
            )

            PullToRefreshBox(
                isRefreshing = viewModel.isLoading,
                onRefresh = {
                    viewModel.load(true)
                },
                modifier = Modifier.fillMaxSize()
            )
            {
                if (displayedSites.isEmpty()) {
                    EmptySites(isPremiumSelected, Modifier.align(Alignment.Center))
                } else {
                    SiteList(
                        sites = displayedSites,
                        rowModelFor = viewModel::rowModelFor,
                        onSiteSelected = onSiteSelected
                    )
                }
            }

            if (showFilters) {
                ModalBottomSheet(
                    onDismissRequest = {
                        showFilters = false
                    }
                ) {
                    FilterView(draftMaxDistanceMiles,
                        { draftMaxDistanceMiles = it },
                        draftSortByPrice,
                        { draftSortByPrice = it },
                        Modifier.padding(bottom = 16.dp))
                    Button(
                        onClick = {
                            viewModel.updateMaxDistanceMiles(draftMaxDistanceMiles)
                            viewModel.updateSortByPrice(draftSortByPrice)
                            showFilters = false
                        },
                        modifier = Modifier.fillMaxWidth()
                            .padding(16.dp)
                    ) {
                        Text("Apply")
                    }
                }
            }
        }
    }
}
