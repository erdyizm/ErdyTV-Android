package com.example.erdytv.ui.splash

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import com.example.erdytv.domain.model.LoadingStatus
import com.example.erdytv.ui.common.AppBackground
import com.example.erdytv.ui.main.MainViewModel
import com.example.erdytv.ui.theme.ElectricPurple
import com.example.erdytv.ui.theme.NeonCyan

@Composable
fun SplashScreen(
    viewModel: MainViewModel = hiltViewModel(),
    onFinished: () -> Unit
) {
    val loadingStatus by viewModel.loadingStatus.collectAsState()
    val uiMessage by viewModel.uiMessage.collectAsState()

    LaunchedEffect(loadingStatus, uiMessage) {
        if (loadingStatus is LoadingStatus.Success || uiMessage != null) {
            // Add a small delay for user to see "Success" or just proceed
            kotlinx.coroutines.delay(500)
            onFinished()
        }
    }

    AppBackground {
        Box(
            modifier = Modifier.fillMaxSize(),
            contentAlignment = Alignment.Center
        ) {
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.Center,
                modifier = Modifier.padding(32.dp)
            ) {
                // Logo / Title
                androidx.compose.foundation.Image(
                    painter = androidx.compose.ui.res.painterResource(id = com.example.erdytv.R.mipmap.ic_launcher),
                    contentDescription = "App Logo",
                    modifier = Modifier.size(120.dp)
                )
                
                Spacer(modifier = Modifier.height(16.dp))

                Text(
                    text = "ErdyTV",
                    style = MaterialTheme.typography.displayLarge,
                    fontWeight = FontWeight.Bold,
                    color = ElectricPurple
                )
                
                Spacer(modifier = Modifier.height(48.dp))

                // Loading Indicator
                if (loadingStatus !is LoadingStatus.Success && loadingStatus !is LoadingStatus.Error) {
                    CircularProgressIndicator(
                        color = NeonCyan,
                        modifier = Modifier.size(48.dp)
                    )
                }

                Spacer(modifier = Modifier.height(24.dp))

                // Status Text
                val statusText = when (val status = loadingStatus) {
                    is LoadingStatus.Idle -> "Initializing..."
                    is LoadingStatus.Connecting -> "Connecting to server..."
                    is LoadingStatus.Parsing -> if (status.total == 0) "Downloading the list..." else "Parsing channels: ${status.progress} / ${status.total}"
                    is LoadingStatus.Success -> "Ready!"
                    is LoadingStatus.Error -> "Error: ${status.message}"
                }

                Text(
                    text = statusText,
                    style = MaterialTheme.typography.titleMedium,
                    color = MaterialTheme.colorScheme.onSurface
                )
                
                if (loadingStatus is LoadingStatus.Error) {
                    Spacer(modifier = Modifier.height(16.dp))
                    androidx.compose.material3.Button(onClick = { 
                        // Retry logic could be added here, for now just let user go to settings or exit
                        onFinished() 
                    }) {
                        Text("Continue Anyway")
                    }
                }
            }
        }
    }
}
