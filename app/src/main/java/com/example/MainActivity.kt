package com.example

import android.graphics.PixelFormat
import android.os.Build
import android.os.Bundle
import android.view.WindowManager
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.Surface
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import com.example.data.repository.AppRepository
import com.example.ui.navigation.MainAppNavigation
import com.example.ui.theme.JharkhandInnovatesTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        
        // 1. Hardware Accelerated High Refresh Rate & Display Fidelity Config
        configureHighPerformanceDisplay()
        
        enableEdgeToEdge()

        setContent {
            val repository = remember { AppRepository(applicationContext) }

            JharkhandInnovatesTheme {
                Surface(modifier = Modifier.fillMaxSize()) {
                    MainAppNavigation(repository = repository)
                }
            }
        }
    }

    private fun configureHighPerformanceDisplay() {
        // Enable hardware accelerated rendering on window
        window.setFlags(
            WindowManager.LayoutParams.FLAG_HARDWARE_ACCELERATED,
            WindowManager.LayoutParams.FLAG_HARDWARE_ACCELERATED
        )

        // Set Pixel Format to RGBA_8888 for high color depth and crisp rendering
        window.setFormat(PixelFormat.RGBA_8888)

        // Android 11+ (API 30+) High Refresh Rate (90Hz / 120Hz / 144Hz) & Wide Color Gamut
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.R) {
            try {
                // Request the highest supported refresh rate mode on display
                val display = this.display
                display?.supportedModes?.maxByOrNull { it.refreshRate }?.let { highestMode ->
                    val layoutParams = window.attributes
                    layoutParams.preferredDisplayModeId = highestMode.modeId
                    window.attributes = layoutParams
                }
            } catch (_: Exception) {
                // Graceful fallback if display attributes are restricted
            }
        } else {
            try {
                @Suppress("DEPRECATION")
                val display = windowManager.defaultDisplay
                val modes = display.supportedModes
                modes.maxByOrNull { it.refreshRate }?.let { highestMode ->
                    val layoutParams = window.attributes
                    layoutParams.preferredDisplayModeId = highestMode.modeId
                    window.attributes = layoutParams
                }
            } catch (_: Exception) {
                // Graceful fallback
            }
        }

        // Enable Wide Color Gamut if supported (Android 8.0+) for richer color gamut
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            try {
                window.colorMode = activityInfoColorModeCompat()
            } catch (_: Exception) {
                // Fallback
            }
        }
    }

    private fun activityInfoColorModeCompat(): Int {
        return if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            android.content.pm.ActivityInfo.COLOR_MODE_WIDE_COLOR_GAMUT
        } else {
            0
        }
    }
}
