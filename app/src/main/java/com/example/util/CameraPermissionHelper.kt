package com.example.util

import android.Manifest
import android.app.Activity
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.net.Uri
import android.provider.Settings
import androidx.activity.compose.ManagedActivityResultLauncher
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CameraAlt
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.Shield
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.Stable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.app.ActivityCompat
import androidx.core.content.ContextCompat
import com.example.ui.theme.AccentAmber
import com.example.ui.theme.AccentSaffron
import com.example.ui.theme.PrimaryNavy
import com.example.ui.theme.PrimaryTeal

/**
 * Utility object for checking and handling Camera permissions.
 */
object CameraPermissionHelper {

    const val CAMERA_PERMISSION = Manifest.permission.CAMERA

    /**
     * Synchronously checks if the Camera permission is currently granted.
     */
    fun hasCameraPermission(context: Context): Boolean {
        return ContextCompat.checkSelfPermission(
            context,
            CAMERA_PERMISSION
        ) == PackageManager.PERMISSION_GRANTED
    }

    /**
     * Checks if the system recommends showing a rationale explanation before requesting.
     */
    fun shouldShowRationale(activity: Activity?): Boolean {
        return activity?.let {
            ActivityCompat.shouldShowRequestPermissionRationale(it, CAMERA_PERMISSION)
        } ?: false
    }

    /**
     * Opens the application's system settings page so the user can grant permission manually
     * if it was permanently declined.
     */
    fun openAppSettings(context: Context) {
        val intent = Intent(Settings.ACTION_APPLICATION_DETAILS_SETTINGS).apply {
            data = Uri.fromParts("package", context.packageName, null)
            flags = Intent.FLAG_ACTIVITY_NEW_TASK
        }
        context.startActivity(intent)
    }
}

/**
 * State holder for managing Camera permission requests in Jetpack Compose UI.
 */
@Stable
class CameraPermissionState(
    val context: Context,
    val permissionLauncher: ManagedActivityResultLauncher<String, Boolean>,
    val onGrantedCallback: () -> Unit,
    val onDeniedCallback: () -> Unit
) {
    var hasPermission by mutableStateOf(CameraPermissionHelper.hasCameraPermission(context))
        internal set

    var showRationaleDialog by mutableStateOf(false)
        internal set

    var isPermanentlyDenied by mutableStateOf(false)
        internal set

    private var pendingActionOnGranted: (() -> Unit)? = null

    /**
     * Safely executes [action] if Camera permission is already granted.
     * If not granted, prompts the user with the system permission dialog or rationale dialog first.
     */
    fun launchWithPermission(action: () -> Unit) {
        if (CameraPermissionHelper.hasCameraPermission(context)) {
            hasPermission = true
            action()
        } else {
            pendingActionOnGranted = action
            val activity = context as? Activity
            if (CameraPermissionHelper.shouldShowRationale(activity)) {
                showRationaleDialog = true
            } else {
                permissionLauncher.launch(CameraPermissionHelper.CAMERA_PERMISSION)
            }
        }
    }

    /**
     * Manually triggers the system permission dialog.
     */
    fun requestPermission() {
        permissionLauncher.launch(CameraPermissionHelper.CAMERA_PERMISSION)
    }

    /**
     * Handles the callback when the user responds to the permission request.
     */
    internal fun onPermissionResult(isGranted: Boolean) {
        hasPermission = isGranted
        if (isGranted) {
            showRationaleDialog = false
            isPermanentlyDenied = false
            onGrantedCallback()
            val action = pendingActionOnGranted
            pendingActionOnGranted = null
            action?.invoke()
        } else {
            val activity = context as? Activity
            val canShowRationale = CameraPermissionHelper.shouldShowRationale(activity)
            isPermanentlyDenied = !canShowRationale
            onDeniedCallback()
        }
    }

    fun dismissRationale() {
        showRationaleDialog = false
        pendingActionOnGranted = null
    }
}

/**
 * Compose helper function to safely manage and request Camera permission before photo capture.
 *
 * @param onPermissionGranted Optional callback invoked when permission is successfully granted.
 * @param onPermissionDenied Optional callback invoked when permission is denied.
 * @return A [CameraPermissionState] instance to query status and trigger permission requests.
 */
@Composable
fun rememberCameraPermissionState(
    onPermissionGranted: () -> Unit = {},
    onPermissionDenied: () -> Unit = {}
): CameraPermissionState {
    val context = LocalContext.current

    var stateRef by remember { mutableStateOf<CameraPermissionState?>(null) }

    val permissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { isGranted ->
        stateRef?.onPermissionResult(isGranted)
    }

    val state = remember(context, permissionLauncher) {
        CameraPermissionState(
            context = context,
            permissionLauncher = permissionLauncher,
            onGrantedCallback = onPermissionGranted,
            onDeniedCallback = onPermissionDenied
        ).also { stateRef = it }
    }

    // Always keep stateRef up to date
    stateRef = state

    return state
}

/**
 * Material 3 Dialog explaining why Camera permission is required for the Jharkhand Grassroots Innovation Portal.
 */
@Composable
fun CameraPermissionRationaleDialog(
    permissionState: CameraPermissionState,
    onDismiss: () -> Unit = { permissionState.dismissRationale() }
) {
    AlertDialog(
        onDismissRequest = onDismiss,
        icon = {
            Surface(
                shape = CircleShape,
                color = PrimaryTeal.copy(alpha = 0.15f),
                modifier = Modifier.size(52.dp)
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Icon(
                        imageVector = Icons.Default.CameraAlt,
                        contentDescription = "Camera Permission",
                        tint = PrimaryTeal,
                        modifier = Modifier.size(28.dp)
                    )
                }
            }
        },
        title = {
            Text(
                text = "Camera Access Required",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold,
                color = PrimaryNavy
            )
        },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Text(
                    text = "The Jharkhand Grassroots Innovation Portal needs camera access to capture real-time photo evidence directly in the field.",
                    fontSize = 13.sp,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )

                Card(
                    shape = RoundedCornerShape(10.dp),
                    colors = CardDefaults.cardColors(containerColor = Color(0xFFF1F5F9)),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(modifier = Modifier.padding(10.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(Icons.Default.CheckCircle, contentDescription = null, tint = PrimaryTeal, modifier = Modifier.size(16.dp))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text("Automatic GPS Geotagging & District Verification", fontSize = 11.sp, fontWeight = FontWeight.SemiBold)
                        }
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(Icons.Default.Shield, contentDescription = null, tint = PrimaryNavy, modifier = Modifier.size(16.dp))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text("Tamper-Evident Watermarking for Government R&D", fontSize = 11.sp, fontWeight = FontWeight.SemiBold)
                        }
                    }
                }

                if (permissionState.isPermanentlyDenied) {
                    Text(
                        text = "Camera access is currently disabled in your device settings. Please enable it in Settings to take photos.",
                        fontSize = 11.sp,
                        color = AccentSaffron,
                        fontWeight = FontWeight.Medium
                    )
                }
            }
        },
        confirmButton = {
            if (permissionState.isPermanentlyDenied) {
                Button(
                    onClick = {
                        CameraPermissionHelper.openAppSettings(permissionState.context)
                        onDismiss()
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = PrimaryNavy),
                    shape = RoundedCornerShape(8.dp),
                    modifier = Modifier.testTag("open_settings_permission_button")
                ) {
                    Icon(Icons.Default.Settings, contentDescription = null, modifier = Modifier.size(16.dp))
                    Spacer(modifier = Modifier.width(6.dp))
                    Text("Open Settings", fontSize = 12.sp, fontWeight = FontWeight.Bold)
                }
            } else {
                Button(
                    onClick = {
                        onDismiss()
                        permissionState.requestPermission()
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = PrimaryTeal),
                    shape = RoundedCornerShape(8.dp),
                    modifier = Modifier.testTag("grant_camera_permission_button")
                ) {
                    Text("Grant Permission", fontSize = 12.sp, fontWeight = FontWeight.Bold)
                }
            }
        },
        dismissButton = {
            TextButton(
                onClick = onDismiss,
                modifier = Modifier.testTag("dismiss_permission_button")
            ) {
                Text("Not Now", fontSize = 12.sp)
            }
        }
    )
}
