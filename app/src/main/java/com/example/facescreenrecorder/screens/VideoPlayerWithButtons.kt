package com.example.facescreenrecorder.screens

import android.net.Uri
import android.widget.VideoView
import androidx.compose.foundation.layout.*
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.compose.ui.viewinterop.AndroidView
import com.example.facescreenrecorder.R
import androidx.compose.ui.tooling.preview.Preview

enum class ScreenState {
    VIDEO,
    PDF
}

@Composable
fun VideoPlayerWithButtons(modifier: Modifier = Modifier) {
    val context = LocalContext.current

    val videos = listOf<Int>(
        R.raw.video1,
        R.raw.video2,
        R.raw.video3
    )

    var videoIndex by remember { mutableIntStateOf(0) }
    var lastPlayedIndex by remember { mutableIntStateOf(-1) }
    var screenState by remember { mutableStateOf(ScreenState.VIDEO) }

    Column(
        modifier = modifier
            .fillMaxWidth()
            .padding(top = 80.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {

        if (screenState == ScreenState.VIDEO) {

            AndroidView(
                modifier = Modifier
                    .fillMaxWidth()
                    .aspectRatio(16f / 9f),
                factory = { ctx ->
                    VideoView(ctx).apply {
                        setOnCompletionListener {
                            if (videoIndex == 0) {
                                videoIndex = 1
                                lastPlayedIndex = -1
                            }
                        }
                    }
                },
                update = { videoView ->
                    if (lastPlayedIndex != videoIndex) {
                        val uri = Uri.parse(
                            "android.resource://${context.packageName}/${videos[videoIndex]}"
                        )
                        videoView.setVideoURI(uri)
                        videoView.start()
                        lastPlayedIndex = videoIndex
                    }
                }
            )
            if (videoIndex != 0) {
                Row(
                    modifier = Modifier.padding(12.dp),
                    horizontalArrangement = Arrangement.Center
                ) {

                    Button(
                        onClick = {
                            videoIndex--
                            lastPlayedIndex = -1
                        },
                        colors = ButtonDefaults.buttonColors(
                            containerColor = Color.White,
                            contentColor = Color.Black
                        ),
                        elevation = ButtonDefaults.buttonElevation(defaultElevation = 1.dp)
                    ) {
                        Text("Previous")
                    }

                    Spacer(modifier = Modifier.width(16.dp))

                    Button(
                        onClick = {
                            if (videoIndex == 1) {
                                screenState = ScreenState.PDF
                            } else if (videoIndex < videos.lastIndex) {
                                videoIndex++
                                lastPlayedIndex = -1
                            }
                        },
                        enabled = videoIndex < videos.lastIndex,
                        colors = ButtonDefaults.buttonColors(
                            containerColor = Color.White,
                            contentColor = Color.Black
                        ),
                        elevation = ButtonDefaults.buttonElevation(defaultElevation = 1.dp)
                    ) {
                        Text("Next")
                    }
                }
            }

        } else {

            Pdf(
                onWrongClick = {
                    videoIndex = 2
                    screenState = ScreenState.VIDEO
                    lastPlayedIndex = -1
                }
            )
        }
    }
}




