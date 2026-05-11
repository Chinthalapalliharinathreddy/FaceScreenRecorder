package com.example.facescreenrecorder.screens

import android.webkit.WebView
import androidx.compose.foundation.layout.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Close
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.compose.ui.viewinterop.AndroidView


import androidx.compose.ui.tooling.preview.Preview


@Composable
fun Pdf (
    onWrongClick: () -> Unit
) {
    Box(
        modifier = Modifier.fillMaxSize()
    ) {

        AndroidView(
            modifier = Modifier.fillMaxSize(),
            factory = { context ->
                WebView(context).apply {
                    settings.javaScriptEnabled = true
                    loadUrl("file:///android_res/raw/sample.pdf")
                }
            }
        )

        IconButton(
            onClick = onWrongClick,
            modifier = Modifier
                .align(Alignment.TopEnd)
                .padding(16.dp)
        ) {
            Icon(
                imageVector = Icons.Default.Close,
                contentDescription = "Wrong"
            )
        }
    }
}

@Preview(showBackground = true, showSystemUi = true)
@Composable
fun PdfPreview() {
    Pdf(onWrongClick = {})
}