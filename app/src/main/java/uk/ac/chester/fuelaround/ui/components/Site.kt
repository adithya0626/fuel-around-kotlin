package uk.ac.chester.fuelaround.ui.components

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.filled.StarBorder
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import uk.ac.chester.fuelaround.domain.models.FuelType
import uk.ac.chester.fuelaround.domain.models.PriceBracket
import uk.ac.chester.fuelaround.domain.models.Site
import uk.ac.chester.fuelaround.ui.theme.FuelAroundTheme
import uk.ac.chester.fuelaround.viewmodels.SiteRowModel

@Composable
fun Site(model: SiteRowModel, modifier: Modifier = Modifier)
{
    Row(
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 8.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Icon(
            imageVector = if (model.favourite) Icons.Default.Star else Icons.Default.StarBorder,
            contentDescription = if (model.favourite) "Favourite" else null,
            tint = if (model.favourite) Color.Yellow else MaterialTheme.colorScheme.onSurface
        )

        Spacer(Modifier.width(12.dp))

        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = model.brand,
                style = MaterialTheme.typography.titleMedium
            )
            Text(text = model.fullAddress,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis)
        }

        Column(horizontalAlignment = Alignment.End) {
            Text(
                text = model.formattedPrice,
                style = MaterialTheme.typography.bodyMedium,
                color = model.priceBracket.colour(MaterialTheme.colorScheme.primary)
            )
            model.formattedDistance?.let {
                Text(
                    text = it,
                    style = MaterialTheme.typography.bodySmall
                )
            }
        }

    }

}

@Preview(showBackground = true)
@Composable
fun SitePreviewLowPriceLight() {
    FuelAroundTheme {
        Site(
            model = SiteRowModel(Site.preview, FuelType.E10,
                PriceBracket.LOW,13546.0,true)
            )
    }
}
@Preview(showBackground = true)
@Composable
fun SitePreview() {
    FuelAroundTheme (darkTheme = true) {
        Surface { //Surface required to ensure dark background is shown in preview
            Site(
                model = SiteRowModel(Site.preview, FuelType.E10,
                    PriceBracket.HIGH,130.0)
            )
        }
    }
}
