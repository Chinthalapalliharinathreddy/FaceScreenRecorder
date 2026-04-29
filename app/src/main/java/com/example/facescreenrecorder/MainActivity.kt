package com.example.facescreenrecorder

import android.media.projection.MediaProjectionManager
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import com.example.facescreenrecorder.navigation.AppNavigation
import com.hbisoft.hbrecorder.HBRecorder
import com.hbisoft.hbrecorder.HBRecorderListener

class MainActivity : ComponentActivity(), HBRecorderListener {
    lateinit var hbRecorder: HBRecorder
    lateinit var mediaProjectionManager: MediaProjectionManager

    var isRecording by mutableStateOf(false)

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        hbRecorder = HBRecorder(this, this)
        mediaProjectionManager =
            getSystemService(MEDIA_PROJECTION_SERVICE) as MediaProjectionManager

        setContent {
            AppNavigation(hbRecorder, mediaProjectionManager, isRecording)
        }
    }

    override fun HBRecorderOnStart() {
        isRecording = true
    }

    override fun HBRecorderOnComplete() {
        isRecording = false
    }


    override fun HBRecorderOnError(errorCode: Int, reason: String?) {
        isRecording = false
    }

    override fun HBRecorderOnPause() {}
    override fun HBRecorderOnResume() {}


}
