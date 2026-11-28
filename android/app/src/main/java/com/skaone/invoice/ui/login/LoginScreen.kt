package com.skaone.invoice.ui.login

import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Visibility
import androidx.compose.material.icons.filled.VisibilityOff
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.skaone.invoice.R
import com.skaone.invoice.ui.components.GlassBackdrop
import com.skaone.invoice.ui.components.GlassButton
import com.skaone.invoice.ui.components.GlassCard
import com.skaone.invoice.ui.components.GlassTextField
import dev.chrisbanes.haze.HazeState

@Composable
fun LoginScreen(onSuccess: () -> Unit) {
    val viewModel: LoginViewModel = viewModel()
    val hazeState = remember { HazeState() }
    val dark = androidx.compose.foundation.isSystemInDarkTheme()
    var passwordVisible by remember { mutableStateOf(false) }

    GlassBackdrop(hazeState, dark) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(24.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            Image(
                painter = painterResource(R.drawable.skaone_logo),
                contentDescription = "SkaOne Photography",
                modifier = Modifier
                    .width(190.dp)
                    .height(84.dp)
            )

            Text(
                text = "SKAONE INVOICE",
                style = MaterialTheme.typography.headlineMedium,
                color = MaterialTheme.colorScheme.onBackground
            )
            Text(
                text = "Masuk untuk mengelola invoice",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onBackground.copy(alpha = 0.7f)
            )

            Spacer(Modifier.height(28.dp))

            GlassCard(hazeState = hazeState, dark = dark) {
                GlassTextField(
                    label = "Username",
                    value = viewModel.username,
                    onValueChange = viewModel::onUsername
                )
                Spacer(Modifier.height(12.dp))
                GlassTextField(
                    label = "Password",
                    value = viewModel.password,
                    onValueChange = viewModel::onPassword,
                    keyboardType = KeyboardType.Password,
                    visualTransformation = if (passwordVisible) {
                        VisualTransformation.None
                    } else {
                        PasswordVisualTransformation()
                    },
                    trailingIcon = {
                        IconButton(onClick = { passwordVisible = !passwordVisible }) {
                            Icon(
                                imageVector = if (passwordVisible) {
                                    Icons.Default.VisibilityOff
                                } else {
                                    Icons.Default.Visibility
                                },
                                contentDescription = if (passwordVisible) {
                                    "Sembunyikan password"
                                } else {
                                    "Tampilkan password"
                                }
                            )
                        }
                    }
                )

                if (viewModel.error.isNotBlank()) {
                    Spacer(Modifier.height(10.dp))
                    Text(
                        text = viewModel.error,
                        color = MaterialTheme.colorScheme.error,
                        style = MaterialTheme.typography.bodySmall
                    )
                }

                Spacer(Modifier.height(18.dp))
                GlassButton(
                    text = if (viewModel.loading) "Memeriksa..." else "Masuk",
                    onClick = { viewModel.submit(onSuccess) },
                    enabled = !viewModel.loading,
                    modifier = Modifier.fillMaxWidth()
                )

                if (viewModel.loading) {
                    Spacer(Modifier.height(12.dp))
                    CircularProgressIndicator()
                }
            }

            Spacer(Modifier.height(24.dp))
            Text(
                text = "© 2026 SkaOne Photography",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onBackground.copy(alpha = 0.5f)
            )
        }
    }
}
