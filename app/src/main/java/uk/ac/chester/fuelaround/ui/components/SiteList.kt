package uk.ac.chester.fuelaround.ui.components

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import uk.ac.chester.fuelaround.domain.models.FuelType
import uk.ac.chester.fuelaround.domain.models.PriceBracket
import uk.ac.chester.fuelaround.domain.models.Site
import uk.ac.chester.fuelaround.viewmodels.SiteRowModel

@Composable
fun SiteList(
    sites: List<Site>,
    rowModelFor: (Site) -> SiteRowModel,
    onSiteSelected: (Site) -> Unit
){
    LazyColumn {
        items(sites) { site ->
            Site(model = rowModelFor(site),
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable{
                        onSiteSelected(site)
                    }
            )
        }
    }
}

@Preview(showBackground = true)
@Composable
fun PreviewSiteList(){
    SiteList(listOf(Site.preview,
        Site.preview),
        rowModelFor =  { site ->
            SiteRowModel(site = site, FuelType.E10,  PriceBracket.LOW, 234.45, false)
        }, {})
}
