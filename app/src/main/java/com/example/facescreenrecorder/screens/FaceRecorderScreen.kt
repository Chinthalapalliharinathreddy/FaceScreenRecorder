package com.example.facescreenrecorder.screens

import android.Manifest
import android.app.Activity
import android.content.Intent
import android.content.pm.PackageManager
import android.media.projection.MediaProjectionManager
import android.net.Uri
import android.os.Build
import android.provider.Settings
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.core.content.ContextCompat
import androidx.navigation.NavController
import com.example.facescreenrecorder.MyCustomService
import com.example.facescreenrecorder.camera.CameraPreview
import com.hbisoft.hbrecorder.HBRecorder

@Composable
fun FaceRecorderScreen(
    navController: NavController,
    hbRecorder: HBRecorder,
    mediaProjectionManager: MediaProjectionManager,
    isRecording: Boolean
) {
    val context = LocalContext.current

    val runtimePermissions = remember {
        listOfNotNull(
            Manifest.permission.CAMERA,
            Manifest.permission.RECORD_AUDIO,
            if (Build.VERSION.SDK_INT >= 33) Manifest.permission.POST_NOTIFICATIONS else null
        ).toTypedArray()
    }

    var permissionsGranted by remember {
        mutableStateOf(
            runtimePermissions.all {
                ContextCompat.checkSelfPermission(
                    context,
                    it
                ) == PackageManager.PERMISSION_GRANTED
            }
        )
    }

    var faceStatus by remember { mutableStateOf("Checking Face") }
    var isFaceVisible by remember { mutableStateOf(false) }
    var showVideoPlayer by remember { mutableStateOf(false) }

    val permissionLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.RequestMultiplePermissions()
    ) {
        permissionsGranted = it.values.all { granted -> granted }
    }

    val recorderLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.StartActivityForResult()
    ) { result ->
        if (result.resultCode != Activity.RESULT_OK || result.data == null) {
            context.stopService(Intent(context, MyCustomService::class.java))
            showVideoPlayer = false
            return@rememberLauncherForActivityResult
        }

        val intent = Intent(context, MyCustomService::class.java)
        if (Build.VERSION.SDK_INT >= 26) {
            context.startForegroundService(intent)
        } else {
            context.startService(intent)
        }
        hbRecorder.startScreenRecording(result.data, result.resultCode)
        showVideoPlayer = true
    }

    LaunchedEffect(Unit) {
        if (!permissionsGranted) {
            permissionLauncher.launch(runtimePermissions)
        }
    }

    LaunchedEffect(isRecording) {
        if (!isRecording) {
            context.stopService(Intent(context, MyCustomService::class.java))
        }
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Color.Black)
    ) {
        Column(modifier = Modifier.fillMaxSize().padding(20.dp)) {

            if (!showVideoPlayer) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(16.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column {
                        Text("Face: $faceStatus", color = Color.White)
                        Text(
                            text = if (isRecording) "Status: Recording" else "Status: Not Recording",
                            color = if (isRecording) Color.Yellow else Color.Gray
                        )
                    }
                }
            }


            Box(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth(),
                contentAlignment = Alignment.TopCenter
            ) {
                when {
                    showVideoPlayer -> {
                        VideoPlayerWithButtons()
                    }
                    permissionsGranted -> {
                        CameraPreview { result ->
                            faceStatus = result
                            isFaceVisible = result == "Face Detected"
                        }
                        if (!isFaceVisible) {
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .background(Color.Red.copy(alpha = 0.8f))
                                    .align(Alignment.TopCenter)
                                    .padding(12.dp),
                                contentAlignment = Alignment.Center
                            ) {
                                Text("⚠️ Face not visible", color = Color.White)
                            }
                        }
                    }
                    else -> {
                        Column(
                            modifier = Modifier.align(Alignment.Center),
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            Text("Permissions Required", color = Color.White)
                            Button(onClick = { permissionLauncher.launch(runtimePermissions) }) {
                                Text("Grant Permissions")
                            }
                        }
                    }
                }
            }


            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(24.dp),
                horizontalArrangement = Arrangement.Center
            ) {
                Button(
                    onClick = {
                        if (isRecording) {
                            hbRecorder.stopScreenRecording()
                            showVideoPlayer = false
                            return@Button
                        }
                        if (!permissionsGranted) {
                            permissionLauncher.launch(runtimePermissions)
                            return@Button
                        }
                        if (Build.VERSION.SDK_INT >= 23 && !Settings.canDrawOverlays(context)) {
                            context.startActivity(
                                Intent(
                                    Settings.ACTION_MANAGE_OVERLAY_PERMISSION,
                                    Uri.parse("package:${context.packageName}")
                                )
                            )
                            return@Button
                        }
                        recorderLauncher.launch(mediaProjectionManager.createScreenCaptureIntent())
                    },
                    colors = ButtonDefaults.buttonColors(
                        containerColor = if (isRecording) Color.DarkGray else Color.White,
                        contentColor = if (isRecording) Color.White else Color.Black
                    ),
                    elevation = ButtonDefaults.buttonElevation(
                        defaultElevation = 1.dp,
                        pressedElevation = 5.dp
                    )
                ) {
                    Text(if (isRecording) "Stop Recording" else "Start Recording")
                }
            }
        }


        Button(
            onClick = { navController.popBackStack() },
            modifier = Modifier
                .align(Alignment.TopEnd)
                .padding(30.dp),
            colors = ButtonDefaults.buttonColors(
                containerColor = Color.White,
                contentColor = Color.Black
            ),
            elevation = ButtonDefaults.buttonElevation(
                defaultElevation = 1.dp,
                pressedElevation = 5.dp
            )
        ) {
            Text("Back")
        }
    }
}
