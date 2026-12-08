package uk.ac.chester.fuelaround.ui.components

import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.SegmentedButton
import androidx.compose.material3.SegmentedButtonDefaults
import androidx.compose.material3.SingleChoiceSegmentedButtonRow
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import uk.ac.chester.fuelaround.domain.models.FuelType

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun FuelPicker(
    selectedFuel: FuelType,
    onSelected: (FuelType) -> Unit,
    modifier: Modifier = Modifier
) {
    Row (
        modifier = Modifier.padding(horizontal = 16.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text("Fuel:", modifier = Modifier.padding(end = 8.dp))

        SingleChoiceSegmentedButtonRow(
            modifier = modifier
        ) {
            FuelType.entries.forEachIndexed { index, fuel ->
                SegmentedButton(
                    selected = selectedFuel == fuel,
                    onClick = { onSelected(fuel) },
                    shape = SegmentedButtonDefaults.itemShape(
                        index = index,
                        count = FuelType.entries.size
                    )
                ) {
                    Text(fuel.shortName)
                }
            }
        }
    }
}

@Preview(showBackground = true)
@Composable
fun FuelPickerPreview(){
    FuelPicker(FuelType.E5,{})
}
