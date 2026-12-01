package com.skaone.invoice

import android.os.Bundle
import android.util.Log
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.width
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.dp
import com.skaone.invoice.data.ServiceLocator
import com.skaone.invoice.ui.invoice.InvoiceScreen
import com.skaone.invoice.ui.login.LoginScreen
import com.skaone.invoice.ui.theme.SkaOneTheme
import kotlinx.coroutines.launch

private const val TAG = "MainActivity"

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        setContent {
            SkaOneTheme {
                var checking by remember { mutableStateOf(true) }
                var loggedIn by remember { mutableStateOf(false) }
                val scope = rememberCoroutineScope()

                LaunchedEffect(Unit) {
                    try {
                        // Cek token lokal dulu agar splash tidak bergantung pada jaringan.
                        // Validasi ke server hanya dilakukan bila ada token tersimpan.
                        loggedIn = !ServiceLocator.tokens().get().isNullOrBlank() &&
                            ServiceLocator.auth().hasSession()
                    } catch (e: Exception) {
                        Log.e(TAG, "Gagal memeriksa sesi saat startup", e)
                        loggedIn = false
                    } finally {
                        checking = false
                    }
                }

                when {
                    checking -> SplashScreen()
                    loggedIn -> InvoiceScreen(
                        onLogout = {
                            scope.launch {
                                ServiceLocator.auth().logoutRemote()
                                ServiceLocator.auth().clearToken()
                                loggedIn = false
                            }
                        }
                    )
                    else -> LoginScreen(onSuccess = { loggedIn = true })
                }
            }
        }
    }
}

@Composable
private fun SplashScreen() {
    val dark = androidx.compose.foundation.isSystemInDarkTheme()
    val background = if (dark) {
        Brush.linearGradient(listOf(Color(0xFF0F172A), Color(0xFF1E1B4B)))
    } else {
        Brush.linearGradient(listOf(Color(0xFFEFF6FF), Color(0xFFF5F3FF)))
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(background),
        contentAlignment = Alignment.Center
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            Image(
                painter = painterResource(R.drawable.skaone_logo),
                contentDescription = "SkaOne Photography",
                modifier = Modifier.width(200.dp).height(90.dp)
            )
            Spacer(Modifier.height(20.dp))
            Text(
                text = "SKAONE INVOICE",
                style = MaterialTheme.typography.titleLarge,
                color = if (dark) Color.White else Color(0xFF111827)
            )
            Spacer(Modifier.height(24.dp))
            CircularProgressIndicator(color = Color(0xFF2563EB))
        }
    }
}
