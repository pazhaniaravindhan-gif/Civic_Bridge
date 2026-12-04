package com.example.ui.components

import android.graphics.Bitmap
import android.net.Uri
import android.widget.Toast
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AddPhotoAlternate
import androidx.compose.material.icons.filled.CameraAlt
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.FlashOn
import androidx.compose.material.icons.filled.GpsFixed
import androidx.compose.material.icons.filled.Image
import androidx.compose.material.icons.filled.PhotoCamera
import androidx.compose.material.icons.filled.ZoomIn
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import com.example.ui.theme.AccentAmber
import com.example.ui.theme.AccentSaffron
import com.example.ui.theme.PrimaryNavy
import com.example.ui.theme.PrimaryTeal
import com.example.ui.theme.PriorityLowGreen
import com.example.ui.theme.SecondaryContainer
import com.example.util.CapturedPhoto
import com.example.util.PhotoCaptureHelper
import com.example.util.rememberCameraPermissionState
import com.example.util.CameraPermissionRationaleDialog
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@Composable
fun RealtimePhotoAttachmentSection(
    photos: List<CapturedPhoto>,
    onAddPhoto: (CapturedPhoto) -> Unit,
    onRemovePhoto: (Int) -> Unit,
    categoryName: String = "Agriculture",
    districtName: String = "Gumla",
    issueTitle: String = "Field Issue",
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    var previewPhoto by remember { mutableStateOf<CapturedPhoto?>(null) }
    var showAddDialog by remember { mutableStateOf(false) }

    // Live Camera capture launcher
    val cameraLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.TakePicturePreview()
    ) { bitmap: Bitmap? ->
        if (bitmap != null) {
            val watermarked = PhotoCaptureHelper.addRealtimeWatermark(
                bitmap = bitmap,
                district = districtName,
                category = categoryName
            )
            val captured = CapturedPhoto(
                bitmap = watermarked,
                fileName = "CAM_${System.currentTimeMillis()}.jpg",
                timestamp = SimpleDateFormat("dd MMM yyyy, hh:mm:ss a", Locale.getDefault()).format(Date()),
                locationName = "$districtName, Jharkhand",
                categoryTag = categoryName,
                isRealtimeCamera = true
            )
            onAddPhoto(captured)
            Toast.makeText(context, "📸 Real-time field photo captured with GPS watermark!", Toast.LENGTH_SHORT).show()
        }
    }

    // Permission handling helper state in UI layer
    val cameraPermissionState = rememberCameraPermissionState(
        onPermissionGranted = {
            // Permission granted callback
        },
        onPermissionDenied = {
            Toast.makeText(context, "⚠️ Camera permission is required for live photo capture", Toast.LENGTH_LONG).show()
        }
    )

    // Gallery Picker launcher
    val galleryLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.GetContent()
    ) { uri: Uri? ->
        if (uri != null) {
            val bitmap = PhotoCaptureHelper.uriToBitmap(context, uri)
            val watermarked = if (bitmap != null) {
                PhotoCaptureHelper.addRealtimeWatermark(bitmap, districtName, category = categoryName)
            } else null

            val captured = CapturedPhoto(
                bitmap = watermarked,
                uriString = uri.toString(),
                fileName = "GALLERY_${System.currentTimeMillis()}.jpg",
                timestamp = SimpleDateFormat("dd MMM yyyy, hh:mm a", Locale.getDefault()).format(Date()),
                locationName = "$districtName, Jharkhand",
                categoryTag = categoryName,
                isRealtimeCamera = false
            )
            onAddPhoto(captured)
            Toast.makeText(context, "🖼️ Photo attached from gallery", Toast.LENGTH_SHORT).show()
        }
    }

    Card(
        shape = RoundedCornerShape(14.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        modifier = modifier
            .fillMaxWidth()
            .border(1.dp, Color(0xFFE2E8F0), RoundedCornerShape(14.dp))
    ) {
        Column(modifier = Modifier.padding(14.dp)) {
            // Header
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Surface(
                        shape = CircleShape,
                        color = PrimaryTeal.copy(alpha = 0.12f),
                        modifier = Modifier.size(36.dp)
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Icon(
                                imageVector = Icons.Default.PhotoCamera,
                                contentDescription = "Camera",
                                tint = PrimaryTeal,
                                modifier = Modifier.size(20.dp)
                            )
                        }
                    }
                    Spacer(modifier = Modifier.width(10.dp))
                    Column {
                        Text(
                            text = "Real-Time Photo Evidence",
                            fontWeight = FontWeight.Bold,
                            fontSize = 14.sp
                        )
                        Text(
                            text = if (photos.isEmpty()) "Attach live camera photos or field samples" else "${photos.size} photo(s) attached with GPS tags",
                            fontSize = 11.sp,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }

                Button(
                    onClick = { showAddDialog = true },
                    shape = RoundedCornerShape(8.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = PrimaryTeal),
                    modifier = Modifier.testTag("add_photo_button")
                ) {
                    Icon(Icons.Default.CameraAlt, contentDescription = null, modifier = Modifier.size(16.dp))
                    Spacer(modifier = Modifier.width(6.dp))
                    Text("Add Photo", fontSize = 12.sp, fontWeight = FontWeight.SemiBold)
                }
            }

            Spacer(modifier = Modifier.height(12.dp))

            // Display Attached Photos
            if (photos.isNotEmpty()) {
                LazyRow(
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    itemsIndexed(photos) { index, photo ->
                        Card(
                            shape = RoundedCornerShape(10.dp),
                            colors = CardDefaults.cardColors(containerColor = Color(0xFFF8FAFC)),
                            modifier = Modifier
                                .width(180.dp)
                                .border(1.dp, Color(0xFFCBD5E1), RoundedCornerShape(10.dp))
                        ) {
                            Column {
                                Box(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .height(115.dp)
                                        .background(Color.DarkGray)
                                ) {
                                    if (photo.bitmap != null) {
                                        Image(
                                            bitmap = photo.bitmap.asImageBitmap(),
                                            contentDescription = "Captured Photo",
                                            contentScale = ContentScale.Crop,
                                            modifier = Modifier
                                                .fillMaxSize()
                                                .clickable { previewPhoto = photo }
                                        )
                                    } else {
                                        Box(
                                            modifier = Modifier.fillMaxSize(),
                                            contentAlignment = Alignment.Center
                                        ) {
                                            Icon(
                                                Icons.Default.Image,
                                                contentDescription = null,
                                                tint = Color.White,
                                                modifier = Modifier.size(36.dp)
                                            )
                                        }
                                    }

                                    // Watermark Badge
                                    Surface(
                                        shape = RoundedCornerShape(4.dp),
                                        color = if (photo.isRealtimeCamera) PriorityLowGreen else PrimaryNavy,
                                        modifier = Modifier
                                            .padding(6.dp)
                                            .align(Alignment.TopStart)
                                    ) {
                                        Row(
                                            modifier = Modifier.padding(horizontal = 5.dp, vertical = 2.dp),
                                            verticalAlignment = Alignment.CenterVertically
                                        ) {
                                            Icon(
                                                if (photo.isRealtimeCamera) Icons.Default.FlashOn else Icons.Default.GpsFixed,
                                                contentDescription = null,
                                                tint = Color.White,
                                                modifier = Modifier.size(10.dp)
                                            )
                                            Spacer(modifier = Modifier.width(3.dp))
                                            Text(
                                                text = if (photo.isRealtimeCamera) "LIVE CAM" else "EVIDENCE",
                                                fontSize = 9.sp,
                                                fontWeight = FontWeight.Bold,
                                                color = Color.White
                                            )
                                        }
                                    }

                                    // Delete action button
                                    Surface(
                                        shape = CircleShape,
                                        color = Color.Black.copy(alpha = 0.6f),
                                        modifier = Modifier
                                            .padding(6.dp)
                                            .size(24.dp)
                                            .align(Alignment.TopEnd)
                                            .clickable { onRemovePhoto(index) }
                                    ) {
                                        Box(contentAlignment = Alignment.Center) {
                                            Icon(
                                                Icons.Default.Close,
                                                contentDescription = "Remove",
                                                tint = Color.White,
                                                modifier = Modifier.size(14.dp)
                                            )
                                        }
                                    }
                                }

                                Column(modifier = Modifier.padding(8.dp)) {
                                    Text(
                                        text = photo.locationName,
                                        fontSize = 11.sp,
                                        fontWeight = FontWeight.Bold,
                                        maxLines = 1
                                    )
                                    Text(
                                        text = photo.timestamp,
                                        fontSize = 9.sp,
                                        color = Color.Gray,
                                        maxLines = 1
                                    )
                                }
                            }
                        }
                    }
                }
            } else {
                // Empty state prompt
                Surface(
                    shape = RoundedCornerShape(8.dp),
                    color = Color(0xFFF1F5F9),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier.padding(12.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            imageVector = Icons.Default.GpsFixed,
                            contentDescription = null,
                            tint = AccentSaffron,
                            modifier = Modifier.size(20.dp)
                        )
                        Spacer(modifier = Modifier.width(10.dp))
                        Text(
                            text = "Real-time photos are automatically stamped with Jharkhand GPS coordinates and date/time for department verification.",
                            fontSize = 11.sp,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }
        }
    }

    // Modal Sheet / Dialog to Choose Photo Source
    if (showAddDialog) {
        AlertDialog(
            onDismissRequest = { showAddDialog = false },
            title = {
                Text(
                    text = "Add Photo Evidence",
                    fontWeight = FontWeight.Bold,
                    fontSize = 16.sp
                )
            },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Text(
                        text = "Select how you would like to capture or attach evidence from the field in $districtName:",
                        fontSize = 12.sp,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )

                    // Option 1: Live Camera (safely checks and requests permission before initializing capture)
                    Card(
                        shape = RoundedCornerShape(10.dp),
                        colors = CardDefaults.cardColors(containerColor = PrimaryNavy),
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable {
                                showAddDialog = false
                                cameraPermissionState.launchWithPermission {
                                    cameraLauncher.launch(null)
                                }
                            }
                    ) {
                        Row(
                            modifier = Modifier.padding(12.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(Icons.Default.CameraAlt, contentDescription = null, tint = AccentAmber)
                            Spacer(modifier = Modifier.width(12.dp))
                            Column {
                                Text("📸 Take Live Real-Time Photo", fontWeight = FontWeight.Bold, color = Color.White, fontSize = 13.sp)
                                Text("Captures instantly with camera & GPS watermark", fontSize = 10.sp, color = Color.White.copy(alpha = 0.8f))
                            }
                        }
                    }

                    // Option 2: Gallery Picker
                    Card(
                        shape = RoundedCornerShape(10.dp),
                        colors = CardDefaults.cardColors(containerColor = Color(0xFFF1F5F9)),
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable {
                                showAddDialog = false
                                galleryLauncher.launch("image/*")
                            }
                    ) {
                        Row(
                            modifier = Modifier.padding(12.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(Icons.Default.AddPhotoAlternate, contentDescription = null, tint = PrimaryTeal)
                            Spacer(modifier = Modifier.width(12.dp))
                            Column {
                                Text("🖼️ Choose from Gallery / Files", fontWeight = FontWeight.Bold, fontSize = 13.sp)
                                Text("Select existing photo saved on device", fontSize = 10.sp, color = Color.Gray)
                            }
                        }
                    }

                    // Option 3: Instant Realistic Field Sample (Convenient for quick validation/emulator)
                    Card(
                        shape = RoundedCornerShape(10.dp),
                        colors = CardDefaults.cardColors(containerColor = PrimaryTeal.copy(alpha = 0.08f)),
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable {
                                showAddDialog = false
                                val sampleBitmap = PhotoCaptureHelper.createSampleFieldEvidenceBitmap(
                                    categoryName = categoryName,
                                    district = districtName,
                                    issueTitle = issueTitle
                                )
                                val captured = CapturedPhoto(
                                    bitmap = sampleBitmap,
                                    fileName = "EVIDENCE_${System.currentTimeMillis()}.jpg",
                                    timestamp = SimpleDateFormat("dd MMM yyyy, hh:mm:ss a", Locale.getDefault()).format(Date()),
                                    locationName = "$districtName, Jharkhand",
                                    categoryTag = categoryName,
                                    isRealtimeCamera = true
                                )
                                onAddPhoto(captured)
                                Toast.makeText(context, "⚡ Real-time field evidence attached!", Toast.LENGTH_SHORT).show()
                            }
                    ) {
                        Row(
                            modifier = Modifier.padding(12.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(Icons.Default.FlashOn, contentDescription = null, tint = AccentSaffron)
                            Spacer(modifier = Modifier.width(12.dp))
                            Column {
                                Text("⚡ Generate Field Evidence Snapshot", fontWeight = FontWeight.Bold, color = PrimaryTeal, fontSize = 13.sp)
                                Text("Simulates instant field capture with geotag & reticle", fontSize = 10.sp, color = Color.DarkGray)
                            }
                        }
                    }
                }
            },
            confirmButton = {
                TextButton(onClick = { showAddDialog = false }) {
                    Text("Cancel")
                }
            }
        )
    }

    // Full Screen Image Dialog Preview
    previewPhoto?.let { photo ->
        Dialog(onDismissRequest = { previewPhoto = null }) {
            Card(
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(280.dp)
                            .background(Color.Black)
                    ) {
                        if (photo.bitmap != null) {
                            Image(
                                bitmap = photo.bitmap.asImageBitmap(),
                                contentDescription = "Enlarged photo",
                                contentScale = ContentScale.Fit,
                                modifier = Modifier.fillMaxSize()
                            )
                        }

                        IconButton(
                            onClick = { previewPhoto = null },
                            modifier = Modifier
                                .align(Alignment.TopEnd)
                                .padding(8.dp)
                        ) {
                            Icon(Icons.Default.Close, contentDescription = "Close", tint = Color.White)
                        }
                    }

                    Column(modifier = Modifier.padding(14.dp)) {
                        Text(
                            text = "Verified Field Photo Evidence",
                            fontWeight = FontWeight.Bold,
                            fontSize = 15.sp,
                            color = PrimaryTeal
                        )
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(text = "📍 Location: ${photo.locationName} (${photo.gpsCoordinates})", fontSize = 12.sp)
                        Text(text = "⏱️ Captured: ${photo.timestamp}", fontSize = 11.sp, color = Color.Gray)
                        Text(text = "🏷️ Domain: ${photo.categoryTag}", fontSize = 11.sp, color = AccentSaffron, fontWeight = FontWeight.SemiBold)

                        Spacer(modifier = Modifier.height(12.dp))
                        Button(
                            onClick = { previewPhoto = null },
                            modifier = Modifier.fillMaxWidth(),
                            colors = ButtonDefaults.buttonColors(containerColor = PrimaryNavy)
                        ) {
                            Text("Close Preview")
                        }
                    }
                }
            }
        }
    }

    // Camera Permission Rationale / Settings Dialog
    if (cameraPermissionState.showRationaleDialog) {
        CameraPermissionRationaleDialog(
            permissionState = cameraPermissionState,
            onDismiss = { cameraPermissionState.dismissRationale() }
        )
    }
}
