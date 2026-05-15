package com.example.facescreenrecorder.navigation

import android.media.projection.MediaProjectionManager
import androidx.compose.runtime.Composable
import com.hbisoft.hbrecorder.HBRecorder
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
//import com.example.facescreenrecorder.screens.SplashScreen
import com.example.facescreenrecorder.screens.HomeScreen
import com.example.facescreenrecorder.screens.FaceRecorderScreen
import com.example.facescreenrecorder.screens.AboutScreen
import com.example.facescreenrecorder.screens.LoginPage

@Composable
fun AppNavigation(
    hbRecorder: HBRecorder,
    mediaProjectionManager: MediaProjectionManager,
    isRecording: Boolean,
    isPaused: Boolean
) {
    val navController = rememberNavController()
    NavHost(navController, startDestination = "login") {
        composable("login") {
            LoginPage(navController)
        }
        composable("home") {
            HomeScreen(navController)
        }
        composable("face_recorder") {
            FaceRecorderScreen(navController, hbRecorder, mediaProjectionManager, isRecording, isPaused)
        }
        composable("about") {
            AboutScreen(navController)
        }
    }
}
