package uk.ac.chester.fuelaround.ui.components

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.padding
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableDoubleStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp

@Composable
fun FilterView(
    maxDistanceMiles: Double,
    onMaxDistanceChanged: (Double) -> Unit,
    sortByPrice: Boolean,
    onSortByPriceChanged: (Boolean) -> Unit,
    modifier: Modifier = Modifier
) {
    Column(modifier = modifier) {
        DistanceFilter(
            maxDistanceMiles,
            onMaxDistanceChanged,
            Modifier.padding(horizontal = 16.dp)
        )
        SortOrderPicker(sortByPrice, onSortByPriceChanged)
    }
}

@Preview(showBackground = true)
@Composable
fun FilterViewPreview(){
    var maxDistanceMiles by remember {
        mutableDoubleStateOf(5.0)
    }
    var sortByPrice by remember {
        mutableStateOf(false)
    }
    FilterView(
        maxDistanceMiles,
        { maxDistanceMiles = it },
        sortByPrice,
        { sortByPrice = it }
    )
}
