package com.example.campushub

import android.Manifest
import android.app.ComponentCaller
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Build
import android.os.Bundle
import android.util.Log
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.core.content.ContextCompat
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.campushub.data.local.ThemePreferences
import com.example.campushub.ui.CampusHubApp
import com.example.campushub.ui.theme.CampusHubTheme
import com.google.firebase.messaging.FirebaseMessaging
import dagger.hilt.android.AndroidEntryPoint

@AndroidEntryPoint
class MainActivity : ComponentActivity() {
    private val requestNotificationPermissionLauncher = registerForActivityResult(
        ActivityResultContracts.RequestPermission()){isgranted->
        if (isgranted){
            Log.d("FCM", "Notification permission granted by user! ✅")
        }else{
            Log.d("FCM", "Notification permission denied by user! ❌")
        }
    }
    private var pendingDestination =  mutableStateOf<String?>(null)
    override fun onNewIntent(intent: Intent) {
        super.onNewIntent(intent)
        handleNotificationIntent(intent)
    }
    private fun handleNotificationIntent(intent: Intent?){
        val targetScreen = intent?.getStringExtra("target_screen")
        Log.d("FCM_DEEP_LINK", "Notification tapped with target_screen: $targetScreen")
        if (!targetScreen.isNullOrBlank()){
            pendingDestination.value = targetScreen
        }
    }
    private fun checkAndRequestNotificationPermission(){
        if(Build.VERSION.SDK_INT>= Build.VERSION_CODES.TIRAMISU){
            val permissionStatus = ContextCompat.checkSelfPermission(this, Manifest.permission.POST_NOTIFICATIONS)
            if (permissionStatus!= PackageManager.PERMISSION_GRANTED){
                requestNotificationPermissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
            }
        }
    }
    private fun fetchFcmToken(){
        FirebaseMessaging.getInstance().token.addOnCompleteListener { task ->
            if (task.isSuccessful){
                val token = task.result
                Log.d("FCM_TOKEN", "=================================================")
                Log.d("FCM_TOKEN", "DEVICE FCM TOKEN: $token")
                Log.d("FCM_TOKEN", "=================================================")
            }else {
                Log.e("FCM_TOKEN", "Failed to get FCM token: ${task.exception?.message}")
            }
        }
    }
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        enableEdgeToEdge()
        checkAndRequestNotificationPermission()
        fetchFcmToken()
        handleNotificationIntent(intent)
        val themePreferences = ThemePreferences(applicationContext)
        setContent {
            val isDarkMode by themePreferences.isDarkMode.collectAsStateWithLifecycle(
                initialValue = isSystemInDarkTheme()
            )
            CampusHubTheme(darkTheme = isDarkMode) {
                CampusHubApp(
                    targetRoute = pendingDestination.value,
                    onRouteHandled = {
                        pendingDestination.value = null
                    }
                )
            }
        }
    }
}

