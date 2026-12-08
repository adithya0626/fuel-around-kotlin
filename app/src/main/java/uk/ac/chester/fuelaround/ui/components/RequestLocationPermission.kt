package uk.ac.chester.fuelaround.ui.components

import android.Manifest
import android.content.pm.PackageManager
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.ui.platform.LocalContext
import androidx.core.content.ContextCompat

@Composable
fun RequestLocationPermission(
    onPermissionGranted: () -> Unit
) {
    //configure the launcher
    val launcher = rememberLauncherForActivityResult(
        // the line below tells Android to prompt the user to allow, allow once, or deny location permission
        ActivityResultContracts.RequestMultiplePermissions()
    ) { permissions ->
        //check the permissions returned as a result of the user's decision
        val fineGranted =
            permissions[Manifest.permission.ACCESS_FINE_LOCATION] == true
        val coarseGranted =
            permissions[Manifest.permission.ACCESS_COARSE_LOCATION] == true
        //make the callback if permission to either fine (GPS) or coarse (Wi-Fi)
        if (fineGranted || coarseGranted) {
            onPermissionGranted()
        }
    }
    val context = LocalContext.current
    LaunchedEffect(Unit) {
        //do we already have GPS location permission?
        val fineGranted =
            ContextCompat.checkSelfPermission(
                context,
                Manifest.permission.ACCESS_FINE_LOCATION
            ) == PackageManager.PERMISSION_GRANTED
        //or Wi-Fi locaation permissions
        val coarseGranted =
            ContextCompat.checkSelfPermission(
                context,
                Manifest.permission.ACCESS_COARSE_LOCATION
            ) == PackageManager.PERMISSION_GRANTED
        if (fineGranted || coarseGranted) {
            //we already have permission, no need to request
            onPermissionGranted()
        } else {
            //use the launcher to request permission
            launcher.launch(
                arrayOf(
                    Manifest.permission.ACCESS_FINE_LOCATION,
                    Manifest.permission.ACCESS_COARSE_LOCATION
                )
            )
        }
    }
}
