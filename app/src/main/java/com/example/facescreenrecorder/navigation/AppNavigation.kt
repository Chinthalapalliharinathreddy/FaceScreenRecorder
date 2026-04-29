package com.example.facescreenrecorder.navigation

import android.media.projection.MediaProjectionManager
import androidx.compose.runtime.Composable
import com.hbisoft.hbrecorder.HBRecorder
import androidx.navigation.compose.rememberNavController
import androidx.navigation.compose.*


import com.example.facescreenrecorder.screens.SplashScreen
import com.example.facescreenrecorder.screens.HomeScreen
import com.example.facescreenrecorder.screens.FaceRecorderScreen
import com.example.facescreenrecorder.screens.AboutScreen

@Composable
fun AppNavigation(
    hbRecorder: HBRecorder,
    mediaProjectionManager: MediaProjectionManager,
    isRecording: Boolean
) {
    val navController = rememberNavController()
    NavHost(navController , startDestination = "splash"){
        composable("splash"){
            SplashScreen(navController)
        }
        composable ("home"){
            HomeScreen(navController)
        }
        composable("face_recorder"){
            FaceRecorderScreen(navController, hbRecorder, mediaProjectionManager, isRecording)
        }
        composable("about"){
            AboutScreen(navController)
        }
    }
}
