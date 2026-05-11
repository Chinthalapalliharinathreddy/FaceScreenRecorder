package com.example.facescreenrecorder.screens

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavController
import androidx.navigation.compose.rememberNavController
import com.example.facescreenrecorder.R
import com.example.facescreenrecorder.BuildConfig
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.ui.draw.shadow
import androidx.compose.material.icons.filled.Person
//import androidx.compose.ui.Alignment

@Composable
fun LoginPage(navController: NavController) {
    var loginId by remember { mutableStateOf("") }
    var isError by remember { mutableStateOf(false) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Color(0xFFF8F9FD))
            .padding(20.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .height(110.dp)
                .shadow(8.dp, RoundedCornerShape(24.dp))
                .background(Color.White, RoundedCornerShape(24.dp))
                .padding(16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(75.dp)
                    .background(Color(0xFFF8F9FD), RoundedCornerShape(18.dp))
                    .border(1.dp, Color(0xFFE0E0E0), RoundedCornerShape(18.dp)),
                contentAlignment = Alignment.Center
            ) {
                Image(
                    painter = painterResource(id = R.drawable.facescreen),
                    contentDescription = "App Logo",
                    modifier = Modifier.size(55.dp)
                )
            }

            Spacer(modifier = Modifier.width(18.dp))

            Column {
                Text(
                    text = "Face Screen Recorder",
                    fontSize = 23.sp,
                    fontWeight = FontWeight.Bold,
                    color = Color(0xFF050B24)
                )

                Spacer(modifier = Modifier.height(4.dp))

                Text(
                    text = "Record screen with face camera",
                    fontSize = 13.sp,
                    color = Color.Gray
                )
            }
        }

        Spacer(modifier = Modifier.height(45.dp))

        Text(
            text = "Welcome back 👋",
            fontSize = 26.sp,
            fontWeight = FontWeight.Bold,
            color = Color(0xFF050B24),
            modifier = Modifier.align(Alignment.Start).padding(start=10.dp)
        )

        Spacer(modifier = Modifier.height(6.dp))

        Text(
            text = "Please enter your login ID to continue",
            fontSize = 14.sp,
            color = Color.Gray,
            modifier = Modifier.align(Alignment.Start).padding(start=10.dp)
        )

        Spacer(modifier = Modifier.height(20.dp))

        OutlinedTextField(
            value = loginId,
            onValueChange = {
                loginId = it
                isError = it.length < 6
            },
            placeholder = {
                Text("Enter Login Id")
            },
            leadingIcon = {
                Icon(
                    imageVector = Icons.Default.Person,
                    contentDescription = "Login Icon",
                    tint = Color.Gray
                )
            },
            keyboardOptions = KeyboardOptions(
                keyboardType = KeyboardType.Number
            ),
            colors = OutlinedTextFieldDefaults.colors(
                focusedBorderColor = Color(0xFFFF6A00),
                unfocusedBorderColor = Color.LightGray,
                errorBorderColor = Color.Red
            ),
            modifier = Modifier
                .fillMaxWidth()
                .height(60.dp),
            shape = RoundedCornerShape(40.dp),
            singleLine = true,
            isError = isError,
            trailingIcon = {
                IconButton(
                    onClick = {
                        if (loginId.length >= 6) {
                            navController.navigate("home")
                        } else {
                            isError = true
                        }
                    },
                    enabled = loginId.length >= 6
                ) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Filled.ArrowForward,
                        contentDescription = "Go",
                        tint = if (loginId.length >= 6)
                            Color(0xFFFF6A00)
                        else
                            Color.Gray
                    )
                }
            }
        )

        Spacer(modifier = Modifier.height(8.dp))

        if (isError) {
            Text(
                text = "Login ID must be at least 6 digits",
                color = Color.Red,
                fontSize = 12.sp,
                modifier = Modifier.align(Alignment.End)
            )
        } else {
            Text(
                text = "Enter at least 6 digits",
                fontSize = 12.sp,
                color = Color.Gray,
                modifier = Modifier.align(Alignment.Start).padding(start = 10.dp)
            )
        }

        Spacer(modifier = Modifier.height(10.dp))

        Text(
            text = "Version ${BuildConfig.VERSION_NAME}",
            fontSize = 12.sp,
            color = Color.Gray,
        )
    }
}

@Preview(showBackground = true, showSystemUi = true)
@Composable
fun LoginPagePreview() {
    val navController = rememberNavController()
    LoginPage(navController = navController)
}


