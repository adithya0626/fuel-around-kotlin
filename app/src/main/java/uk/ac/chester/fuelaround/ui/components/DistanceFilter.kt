package uk.ac.chester.fuelaround.ui.components

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.material3.Slider
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableDoubleStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview

@Composable
fun DistanceFilter(
    maxDistanceMiles: Double,
    onMaxDistanceChanged: (Double) -> Unit,
    modifier: Modifier = Modifier
) {
    Column(modifier = modifier) {

        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text("Max Distance:")

            Spacer (
                modifier = Modifier.weight(1f)
            )

            Text("${maxDistanceMiles.toInt()} miles")
        }

        Slider(
            value = maxDistanceMiles.toFloat(),
            onValueChange = {
                newValue -> onMaxDistanceChanged(newValue.toDouble())
            },
            valueRange = 1f..25f,
            steps = 23
        )

        Text(
            text="Distance limit does not apply when viewing favourites",
            modifier = Modifier.fillMaxWidth()
        )

    }
}

@Preview(showBackground = true)
@Composable
fun DistanceFilterPreview(){
    var maxDistanceMiles by remember {
        mutableDoubleStateOf(5.0)
    }
    DistanceFilter(maxDistanceMiles, { maxDistanceMiles = it })
}
