package com.example.facescreenrecorder

import android.content.ContentValues
import android.media.projection.MediaProjectionManager
import android.net.Uri
import android.os.Build
import android.os.Bundle
import android.os.Environment
import android.provider.MediaStore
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
    var isPaused by mutableStateOf(false)

    companion object {
        private var instance: MainActivity? = null
        var isFaceCurrentlyDetected = true
        
        fun pauseRecording() {
            instance?.let {
                if (it.isRecording && !it.isPaused && it.hbRecorder.isBusyRecording) {
                    try {
                        it.hbRecorder.pauseScreenRecording()
                        it.isPaused = true
                    } catch (e: Exception) {
                        e.printStackTrace()
                    }
                }
            }
        }
        
        fun resumeRecording() {
            instance?.let {
                if (it.isRecording && it.isPaused && it.hbRecorder.isBusyRecording) {
                    try {
                        it.hbRecorder.resumeScreenRecording()
                        it.isPaused = false
                    } catch (e: Exception) {
                        e.printStackTrace()
                    }
                }
            }
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        instance = this

        hbRecorder = HBRecorder(this, this)

        setupPublicGalleryOutput()

        mediaProjectionManager = getSystemService(MEDIA_PROJECTION_SERVICE) as MediaProjectionManager

        setContent {
            AppNavigation(hbRecorder, mediaProjectionManager, isRecording, isPaused)
        }
    }

    private fun setupPublicGalleryOutput() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
            val resolver = contentResolver
            val contentValues = ContentValues().apply {
                put(MediaStore.Video.Media.DISPLAY_NAME, "FaceRecord_${System.currentTimeMillis()}.mp4")
                put(MediaStore.Video.Media.MIME_TYPE, "video/mp4")
                put(MediaStore.Video.Media.RELATIVE_PATH, Environment.DIRECTORY_MOVIES + "/FaceRecorder")
            }
            
            val uri: Uri? = resolver.insert(MediaStore.Video.Media.EXTERNAL_CONTENT_URI, contentValues)
            
            if (uri != null) {
                hbRecorder.setOutputUri(uri)
            }
        } else {

            val path = Environment.getExternalStoragePublicDirectory(Environment.DIRECTORY_MOVIES).absolutePath + "/FaceRecorder"
            val folder = java.io.File(path)
            if (!folder.exists()) folder.mkdirs()
            hbRecorder.setOutputPath(path)
        }
    }

    override fun HBRecorderOnStart() {
        isRecording = true
        if (!isFaceCurrentlyDetected) {
            pauseRecording()
        }
    }

    override fun HBRecorderOnComplete() {
        isRecording = false
        isPaused = false
        setupPublicGalleryOutput()
    }

    override fun HBRecorderOnError(errorCode: Int, reason: String?) {
        isRecording = false
        isPaused = false
    }

    override fun HBRecorderOnPause() {
        isPaused = true
    }

    override fun HBRecorderOnResume() {
        isPaused = false
    }

    override fun onDestroy() {
        super.onDestroy()
        instance = null
    }
}
