package com.example.facescreenrecorder

import android.app.*
import android.content.Intent
import android.content.pm.ServiceInfo
import android.graphics.PixelFormat
import android.os.Build
import android.view.Gravity
import android.view.WindowManager
import androidx.camera.core.CameraSelector
import androidx.camera.core.Preview
import androidx.camera.lifecycle.ProcessCameraProvider
import androidx.camera.view.PreviewView
import androidx.core.app.NotificationCompat
import androidx.core.content.ContextCompat
import androidx.lifecycle.LifecycleService

class MyCustomService : LifecycleService() {
    private lateinit var wm: WindowManager
    private var root: PreviewView? = null

    override fun onStartCommand(intent: Intent?, flags: Int, startId: Int): Int {
        super.onStartCommand(intent, flags, startId)
        
        val channelId = "cam_preview"
        if (Build.VERSION.SDK_INT >= 26) {
            // Using IMPORTANCE_DEFAULT to avoid rendering issues on some OEM skins (Opus/ColorOS)
            val chan = NotificationChannel(channelId, "Camera Preview", NotificationManager.IMPORTANCE_DEFAULT)
            getSystemService(NotificationManager::class.java).createNotificationChannel(chan)
        }

        // Providing a PendingIntent often prevents SystemUI crashes on custom Android skins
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
            }
            val params = WindowManager.LayoutParams(
                320, 320,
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
                try { 
                    provider.unbindAll()
                    provider.bindToLifecycle(this, CameraSelector.DEFAULT_FRONT_CAMERA, pre)
                }
                catch (e: Exception) {
                    e.printStackTrace()
                }
             }, ContextCompat.getMainExecutor(this))
        }
        return START_STICKY
    }

    override fun onDestroy() {
        root?.let { wm.removeView(it) }
        //warningView?.let{wm.removeView(it)}
        super.onDestroy()
    }
}
