package com.example.facescreenrecorder

import android.app.*
import android.content.Intent
import android.content.pm.ServiceInfo
import android.graphics.Color
import android.graphics.PixelFormat
import android.os.Build
import android.util.Size
import android.view.Gravity
import android.view.Surface
import android.view.WindowManager
import android.widget.TextView
import androidx.camera.core.CameraSelector
import androidx.camera.core.ImageAnalysis
import androidx.camera.core.Preview
import androidx.camera.lifecycle.ProcessCameraProvider
import androidx.camera.view.PreviewView
import androidx.core.app.NotificationCompat
import androidx.core.content.ContextCompat
import androidx.lifecycle.LifecycleService
import com.google.mlkit.vision.common.InputImage
import com.google.mlkit.vision.face.FaceDetection
import com.google.mlkit.vision.face.FaceDetectorOptions

class MyCustomService : LifecycleService() {
    private lateinit var wm: WindowManager
    private var root: PreviewView? = null
    private var warningView: TextView? = null
    private var isFaceDetected = true

    override fun onStartCommand(intent: Intent?, flags: Int, startId: Int): Int {
        super.onStartCommand(intent, flags, startId)
        
        val channelId = "cam_preview"
        if (Build.VERSION.SDK_INT >= 26) {
            val chan = NotificationChannel(channelId, "Camera Preview", NotificationManager.IMPORTANCE_DEFAULT)
            getSystemService(NotificationManager::class.java).createNotificationChannel(chan)
        }


        val pendingIntent = PendingIntent.getActivity(
            this, 0,
            Intent(this, MainActivity::class.java),
            if (Build.VERSION.SDK_INT >= 31) PendingIntent.FLAG_IMMUTABLE else 0
        )


        val note = NotificationCompat.Builder(this, channelId)
            .setSmallIcon(android.R.drawable.ic_menu_camera)
            .setContentTitle("Face Cam Active")
            .setContentText("Camera preview is running in background")
            .setPriority(NotificationCompat.PRIORITY_DEFAULT)
            .setCategory(NotificationCompat.CATEGORY_SERVICE)
            .setContentIntent(pendingIntent)
            .setGroup("face_recorder_group")
            .setOngoing(true)
            .build()

        if (Build.VERSION.SDK_INT >= 34) {
            startForeground(2, note, ServiceInfo.FOREGROUND_SERVICE_TYPE_CAMERA)
        } else {
            startForeground(2, note)
        }

        if (root == null) {
            wm = getSystemService(WINDOW_SERVICE) as WindowManager
            root = PreviewView(this).apply {
                implementationMode = PreviewView.ImplementationMode.COMPATIBLE
                scaleType = PreviewView.ScaleType.FIT_CENTER
            }
            val params = WindowManager.LayoutParams(
                320, 420,
                if (Build.VERSION.SDK_INT >= 26) WindowManager.LayoutParams.TYPE_APPLICATION_OVERLAY else 2002,
                WindowManager.LayoutParams.FLAG_NOT_FOCUSABLE or WindowManager.LayoutParams.FLAG_LAYOUT_IN_SCREEN,
                PixelFormat.TRANSLUCENT
            ).apply {
                gravity = Gravity.TOP or Gravity.START; x = 20; y = 150
            }
            
            wm.addView(root, params)
            ProcessCameraProvider.getInstance(this).addListener({
                val provider = ProcessCameraProvider.getInstance(this).get()
                val pre = Preview.Builder().build().also {
                    it.setSurfaceProvider(root!!.surfaceProvider)
                }

                val imageAnalysis = ImageAnalysis.Builder()
                    .setTargetRotation(Surface.ROTATION_0)
                    .setBackpressureStrategy(ImageAnalysis.STRATEGY_KEEP_ONLY_LATEST)
                    .build()

                val detector = FaceDetection.getClient(
                    FaceDetectorOptions.Builder()
                        .setPerformanceMode(FaceDetectorOptions.PERFORMANCE_MODE_FAST)
                        .build()
                )

                imageAnalysis.setAnalyzer(ContextCompat.getMainExecutor(this)) { imageProxy ->
                    val mediaImage = imageProxy.image
                    if (mediaImage != null) {
                        val image = InputImage.fromMediaImage(mediaImage, imageProxy.imageInfo.rotationDegrees)
                        detector.process(image)
                            .addOnSuccessListener { faces ->
                                val currentlyDetected = faces.isNotEmpty()
                                MainActivity.isFaceCurrentlyDetected = currentlyDetected
                                if (isFaceDetected && !currentlyDetected) {
                                    showWarning()
                                    MainActivity.pauseRecording()
                                } else if (!isFaceDetected && currentlyDetected) {
                                    hideWarning()
                                    MainActivity.resumeRecording()
                                }
                                isFaceDetected = currentlyDetected
                            }
                            .addOnCompleteListener { imageProxy.close() }
                    } else {
                        imageProxy.close()
                    }
                }

                try { 
                    provider.unbindAll()
                    provider.bindToLifecycle(this, CameraSelector.DEFAULT_FRONT_CAMERA, pre, imageAnalysis)
                }
                catch (e: Exception) {
                    e.printStackTrace()
                }
             }, ContextCompat.getMainExecutor(this))
        }
        return START_STICKY
    }

    private fun showWarning() {
        if (warningView == null) {
            warningView = TextView(this).apply {
                text = "⚠️ Face Not Visible\nRecording Paused"
                setTextColor(Color.WHITE)
                setBackgroundColor(Color.RED)
                setPadding(30, 20, 30, 20)
                gravity = Gravity.CENTER
                textSize = 18f
            }
            val params = WindowManager.LayoutParams(
                WindowManager.LayoutParams.WRAP_CONTENT,
                WindowManager.LayoutParams.WRAP_CONTENT,
                if (Build.VERSION.SDK_INT >= 26) WindowManager.LayoutParams.TYPE_APPLICATION_OVERLAY else 2002,
                WindowManager.LayoutParams.FLAG_NOT_FOCUSABLE or WindowManager.LayoutParams.FLAG_LAYOUT_IN_SCREEN,
                PixelFormat.TRANSLUCENT
            ).apply {
                gravity = Gravity.CENTER
            }
            wm.addView(warningView, params)
        }
    }

    private fun hideWarning() {
        warningView?.let {
            wm.removeView(it)
            warningView = null
        }
    }

    override fun onDestroy() {
        hideWarning()
        root?.let { wm.removeView(it) }
        super.onDestroy()
    }
}
