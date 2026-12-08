package uk.ac.chester.fuelaround.ui.components

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.size
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.LocalGasStation
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp

@Composable
fun EmptySites(premiumSelected: Boolean,
               modifier: Modifier = Modifier){
    Column(
        modifier = modifier,
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Icon(
            Icons.Default.LocalGasStation,
            contentDescription = null,
            modifier = Modifier.size(64.dp)
        )
        Text("No petrol stations found")
        Text(
            "Try increasing the distance" +
                    if (premiumSelected)
                        " or switching to regular fuel"
                    else
                        ""
        )
    }
}

@Preview(showBackground = true)
@Composable
fun EmptySitesPreview(){
    EmptySites(premiumSelected = false)
}

@Preview(showBackground = true)
@Composable
fun EmptySitesPremiumPreview(){
    EmptySites(premiumSelected = true)
}
