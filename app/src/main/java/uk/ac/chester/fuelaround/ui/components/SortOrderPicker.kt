package uk.ac.chester.fuelaround.ui.components

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.SegmentedButton
import androidx.compose.material3.SegmentedButtonDefaults
import androidx.compose.material3.SingleChoiceSegmentedButtonRow
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SortOrderPicker(
    sortByPrice: Boolean,
    onSortByPriceChanged: (Boolean) -> Unit,
    modifier: Modifier = Modifier
) {
    Column(modifier = modifier) {
        Text(
            text = "Sort by",
            modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp)
        )

        val options = listOf("Price", "Distance")
        SingleChoiceSegmentedButtonRow(
            modifier = Modifier.padding(horizontal = 16.dp).fillMaxWidth()
        ) {
            options.forEachIndexed { index, label ->
                val isPriceOption = index == 0
                SegmentedButton(
                    selected = isPriceOption == sortByPrice,
                    onClick = { onSortByPriceChanged(isPriceOption) },
                    shape = SegmentedButtonDefaults.itemShape(
                        index = index,
                        count = options.size
                    )
                ) {
                    Text(label)
                }
            }
        }
    }
}

@Preview(showBackground = true)
@Composable
fun SortOrderPickerPreview(){
    var sortByPrice by remember {
        mutableStateOf(false)
    }
    SortOrderPicker(sortByPrice, { sortByPrice = it })
}
