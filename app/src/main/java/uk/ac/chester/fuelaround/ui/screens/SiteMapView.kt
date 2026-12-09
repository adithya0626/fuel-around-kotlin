package uk.ac.chester.fuelaround.ui.screens

import android.content.Intent
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Directions
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.filled.StarBorder
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.viewinterop.AndroidView
import androidx.core.net.toUri
import org.osmdroid.util.GeoPoint
import org.osmdroid.views.MapView
import org.osmdroid.views.overlay.Marker
import uk.ac.chester.fuelaround.domain.models.Coordinates

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SiteMapView(
    title: String,
    id: String,
    coordinate: Coordinates,
    favourite: Boolean,
    onToggleFavourite: (String) -> Unit
) {
    val context = LocalContext.current
    var isFavourite by remember(favourite) {
        mutableStateOf(favourite)
    }

    fun launchDirections() {
        val uri =
            "geo:${coordinate.latitude},${coordinate.longitude}?q=${coordinate.latitude},${coordinate.longitude}($title)".toUri()
        val intent = Intent(
            Intent.ACTION_VIEW,
            uri
        )
        if (intent.resolveActivity(context.packageManager) != null) {
            context.startActivity(intent) //only attempt if an installed app cam handle URI
        }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = {Text(title)},
                navigationIcon = {
                    IconButton(
                        onClick = {
                            onToggleFavourite(id)
                            isFavourite = !isFavourite
                        }
                    ) {
                        Icon(
                            imageVector = if (isFavourite) {
                                Icons.Default.Star
                            } else {
                                Icons.Default.StarBorder
                            },
                            contentDescription = "Favourite"
                        )
                    }
                },

                actions = {
                    IconButton(
                        onClick = {
                            launchDirections()
                        }
                    ) {
                        Icon(
                            imageVector = Icons.Default.Directions,
                            contentDescription = "Directions"
                        )
                    }

                }
            )
        }
    )
    { padding ->
        AndroidView(
            modifier = Modifier.fillMaxSize().padding(padding),
            factory = { context ->
                MapView(context).apply {
                    setMultiTouchControls(true)
                    controller.setZoom(20.0)
                    controller.setCenter(
                        GeoPoint(
                            coordinate.latitude,
                            coordinate.longitude
                        )
                    )
                    overlays.add(
                        Marker(this).apply {
                            position = GeoPoint(
                                coordinate.latitude,
                                coordinate.longitude
                            )
                        }
                    )
                }
            }
        )
    }
}
