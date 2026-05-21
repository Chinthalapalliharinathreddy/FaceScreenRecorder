package com.example.facescreenrecorder.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CameraAlt
import androidx.compose.material.icons.filled.Face
import androidx.compose.material.icons.filled.Mic
import androidx.compose.material.icons.filled.PictureAsPdf
import androidx.compose.material.icons.filled.ScreenShare
import androidx.compose.material.icons.filled.VideoLibrary
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavController
import androidx.navigation.compose.rememberNavController
import androidx.compose.ui.draw.clip
import androidx.compose.material.icons.filled.Videocam
import androidx.compose.material.icons.filled.Warning
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.material.icons.automirrored.filled.ScreenShare


@Composable
fun HomeScreen(
    navController: NavController,
    onStartClick: () -> Unit = { navController.navigate("face_recorder") },
    onAboutClick: () -> Unit = { navController.navigate("about") }
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Color(0xFF050B1F))
            .padding(30.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {

        Text(
            text = "Face Screen Recorder",
            fontSize = 24.sp,
            fontWeight = FontWeight.Bold,
            color = Color.White
        )

        Spacer(modifier = Modifier.height(4.dp))

        Text(
            text = "Record your screen with live face camera overlay",
            fontSize = 13.sp,
            textAlign = TextAlign.Center,
            color = Color.LightGray
        )

        Spacer(modifier = Modifier.height(20.dp))

        Box(
            modifier=Modifier.size(100.dp)
                .clip(CircleShape)
                .background(Color(0xFF1D2538)),
            contentAlignment = Alignment.Center
        ){
            Column(horizontalAlignment = Alignment.CenterHorizontally){
                Icon(
                    imageVector = Icons.Default.Videocam,
                    contentDescription = null,
                    tint=Color.White,
                    modifier = Modifier.size(40.dp)
                )

                Text(
                    text = "● REC",
                    fontSize = 12.sp,
                    color = Color(0xFFFF4B5C),
                    fontWeight = FontWeight.Bold
                )
            }
        }
        Spacer(modifier=Modifier.height(30.dp))

        Button(
            onClick = onStartClick,
            modifier=Modifier.fillMaxWidth()
                .height(54.dp),
            shape=RoundedCornerShape(16.dp),
            colors= ButtonDefaults.buttonColors(
                containerColor = Color(0xFFFF2D6F)
            ),
            elevation = ButtonDefaults.buttonElevation(defaultElevation = 1.dp)
        ){
            Icon(
                imageVector = Icons.Default.Videocam,
                contentDescription = null,
                tint = Color.White,
                modifier = Modifier.size(20.dp)
            )
            Spacer(modifier=Modifier.width(8.dp))

            Text(
                text="open camera + Recorder",
                fontSize=16.sp,
                fontWeight= FontWeight.Bold,
                color = Color.White
            )
        }

        Spacer(modifier=Modifier.height(16.dp))

            Card(
                modifier=Modifier.fillMaxWidth(),
                shape=RoundedCornerShape(16.dp),
                colors=CardDefaults.cardColors(
                    containerColor = Color(0xFF151D35)
                )
            ){

                Column(
                    modifier=Modifier.padding(12.dp)
                ){
                     Text(
                         text="Permissions",
                         fontSize = 18.sp,
                         fontWeight = FontWeight.Bold,
                         color = Color.White

                     )
                    Spacer(modifier=Modifier.height(8.dp))

                    Row(
                        modifier=Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceAround
                    ){
                           PermissionItem("Camera","Granted",Icons.Default.CameraAlt,Color.Green)
                           PermissionItem("Microphone","Granted",Icons.Default.Mic,Color.Green)
                           PermissionItem("Overlay","Required",Icons.Default.Warning,Color.Yellow)
                    }
                }
            }
        Spacer(modifier=Modifier.height(12.dp))
        Card(
            modifier=Modifier.fillMaxWidth(),
            shape=RoundedCornerShape(16.dp),
            colors = CardDefaults.cardColors(
                containerColor=Color(0xFF151D35)
            )

        ){
            Column(modifier=Modifier.padding(12.dp)){
              Text(
                  text="Features",
                  fontSize=18.sp,
                  fontWeight=FontWeight.Bold,
                  color=Color.White
              )
                Spacer(modifier=Modifier.height(8.dp))

                Row{
                    FeatureCard(
                        title="Face camera",
                        subtitle="Use Front Camera",
                        icon=Icons.Default.Face,
                        modifier=Modifier.weight(1f)
                    )
                    Spacer(modifier = Modifier.width(8.dp))

                    FeatureCard(
                        title="Screen Record",
                        subtitle="High Quality",
                        icon=Icons.AutoMirrored.Filled.ScreenShare,
                        modifier=Modifier.weight(1f)
                    )

                }
                Spacer(modifier = Modifier.height(8.dp))

                Row{
                 FeatureCard(
                     title="PDF",
                     subtitle="Video + PDF",
                     icon=Icons.Default.PictureAsPdf,
                     modifier=Modifier.weight(1f)
                 )
                    Spacer(modifier = Modifier.width(8.dp))
                    FeatureCard(
                        title="Gallery",
                        subtitle="Recordings",
                        icon=Icons.Default.VideoLibrary,
                        modifier=Modifier.weight(1f)
                    )
                }
            }
        }
        Spacer(modifier=Modifier.weight(1f))
        Row(
            modifier=Modifier.fillMaxWidth()
        ){
           Button(
               onClick = onAboutClick,
               modifier=Modifier.height(48.dp)
                   .weight(1f),
               shape=RoundedCornerShape(14.dp),
               colors= ButtonDefaults.buttonColors(
                   containerColor=Color(0xFF1D2538)
               ),
               elevation = ButtonDefaults.buttonElevation(defaultElevation = 1.dp)
           ){
               Text("About App", fontSize = 14.sp)
           }
        }
    }
}

@Preview(showBackground = true, showSystemUi = true)
@Composable
fun HomeScreenPreview() {
    val navController = rememberNavController()
    HomeScreen(navController = navController)
}

@Composable
fun PermissionItem(
    title: String,
    status: String,
    icon: ImageVector,
    statusColor: Color
) {
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Icon(
            imageVector = icon,
            contentDescription = null,
            tint = Color.White,
            modifier = Modifier.size(28.dp)
        )

        Spacer(modifier = Modifier.height(4.dp))

        Text(title, color = Color.White, fontSize = 11.sp)

        Text(
            status,
            color = statusColor,
            fontSize = 10.sp,
            fontWeight = FontWeight.Bold
        )
    }
}

@Composable
fun FeatureCard(
    title: String,
    subtitle: String,
    icon: ImageVector,
    modifier: Modifier = Modifier
) {
    Card(
        modifier = modifier.height(72.dp),
        shape = RoundedCornerShape(14.dp),
        colors = CardDefaults.cardColors(
            containerColor = Color(0xFF202945)
        )
    ) {
        Row(
            modifier = Modifier
                .fillMaxSize()
                .padding(8.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = Color.White,
                modifier = Modifier.size(24.dp)
            )

            Spacer(modifier = Modifier.width(8.dp))

            Column {
                Text(
                    text = title,
                    color = Color.White,
                    fontWeight = FontWeight.Bold,
                    fontSize = 13.sp
                )

                Text(
                    text = subtitle,
                    color = Color.LightGray,
                    fontSize = 10.sp
                )
            }
        }
    }
}
