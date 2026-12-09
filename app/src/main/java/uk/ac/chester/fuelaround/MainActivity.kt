package uk.ac.chester.fuelaround

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import org.osmdroid.config.Configuration
import uk.ac.chester.fuelaround.data.SettingsRepository
import uk.ac.chester.fuelaround.ui.screens.FuelAroundApp
import uk.ac.chester.fuelaround.ui.theme.FuelAroundTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        SettingsRepository.initialise(applicationContext)
        enableEdgeToEdge()
        Configuration.getInstance().load(
            applicationContext,
            getSharedPreferences("osmdroid", MODE_PRIVATE)
        )
        setContent {
            FuelAroundTheme {
                FuelAroundApp()
            }
        }
    }
}
