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
)

//This code creates and stores a list of runtime permissions (camera, audio, notifications) that the app will request from the user.
{
    val context = LocalContext.current
    val runtimePermissions = remember {
        listOfNotNull(
            Manifest.permission.CAMERA,
            Manifest.permission.RECORD_AUDIO,
            if (Build.VERSION.SDK_INT >= 33) Manifest.permission.POST_NOTIFICATIONS else null
        ).toTypedArray()
    }

//This code checks the status of the permissions and sets the permissionsGranted variable accordingly.
    var permissionsGranted by remember {
        mutableStateOf(runtimePermissions.all {
            ContextCompat.checkSelfPermission(context, it) == PackageManager.PERMISSION_GRANTED
        }
        )
    }

//This code is used to request multiple permissions and check if all permissions are granted by the user.

    val permissionLauncher = rememberLauncherForActivityResult(ActivityResultContracts.RequestMultiplePermissions()) { 
        permissionsGranted = it.values.all { it }
    }

//This code is used to handle screen recording permission, start a foreground service, and begin recording only if the user allows it.

    val recorderLauncher = rememberLauncherForActivityResult(ActivityResultContracts.StartActivityForResult())
    { result ->
        if (result.resultCode != Activity.RESULT_OK || result.data == null) {
            context.stopService(Intent(context, MyCustomService::class.java))
            return@rememberLauncherForActivityResult
        }
        val intent = Intent(context, MyCustomService::class.java)
        if (Build.VERSION.SDK_INT >= 26) context.startForegroundService(intent)
        else context.startService(intent)
        hbRecorder.startScreenRecording(result.data, result.resultCode)
    }

    //The first LaunchedEffect asks permissions when the screen opens, and the second stops the recording service when recording is stopped.

    LaunchedEffect(Unit) {
        if (!permissionsGranted) permissionLauncher.launch(runtimePermissions)
    }

    LaunchedEffect(isRecording) {
        if (!isRecording) context.stopService(Intent(context, MyCustomService::class.java))
    }

    var faceStatus by remember { mutableStateOf("Checking Face") }

    Column(modifier = Modifier.fillMaxSize().background(Color.Black)) {
        Row(modifier = Modifier.fillMaxWidth().padding(16.dp), verticalAlignment = Alignment.CenterVertically) {
            Button(onClick = { navController.popBackStack() }) {
                Text("Back")
            }
            Spacer(modifier = Modifier.width(16.dp))
            Column {
                Text("Face: $faceStatus", color = Color.White)
                Text(
                    if (isRecording) "Status: Recording" else "Status: Not Recording",
                    color = if (isRecording) Color.Yellow else Color.Gray
                )
            }
        }
        Box(modifier = Modifier.weight(1f).fillMaxWidth(), contentAlignment = Alignment.Center) {
            if (isRecording) {
                Text("Recording Screen...\nFace Camera Active", color = Color.White)
                return@Box
            }
            if (permissionsGranted) {
                CameraPreview { faceStatus = it }
                return@Box
            }
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Text("Permissions Required", color = Color.White)
                Button(onClick = { permissionLauncher.launch(runtimePermissions) }) {
                    Text("Grant Permissions")
                }
            }
        }

        //This code handles start/stop screen recording by checking if recording is active, ensuring permissions are granted, verifying overlay permission, and then launching screen recording.
        Row(modifier = Modifier.fillMaxWidth().padding(24.dp), horizontalArrangement = Arrangement.Center) {
            Button(
                onClick = {
                    if (isRecording) {
                        hbRecorder.stopScreenRecording()
                        return@Button
                    }
                    if (!permissionsGranted) {
                        permissionLauncher.launch(runtimePermissions)
                        return@Button
                    }
                    if (Build.VERSION.SDK_INT >= 23 && !Settings.canDrawOverlays(context)) {
                        context.startActivity(Intent(Settings.ACTION_MANAGE_OVERLAY_PERMISSION, Uri.parse("package:${context.packageName}")))
                        return@Button
                    }
                    recorderLauncher.launch(mediaProjectionManager.createScreenCaptureIntent())
                },
                colors = ButtonDefaults.buttonColors(containerColor = if (isRecording) Color.DarkGray else Color.Red)
            ) {
                Text(
                    if (isRecording) "Stop Recording" else "Start Recording"
                )
            }
        }
    }
}

