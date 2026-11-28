package com.skaone.invoice.ui.login

import android.app.Application
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.skaone.invoice.data.ServiceLocator
import kotlinx.coroutines.launch

class LoginViewModel(app: Application) : AndroidViewModel(app) {
    var username by mutableStateOf("")
        private set
    var password by mutableStateOf("")
        private set
    var error by mutableStateOf("")
        private set
    var loading by mutableStateOf(false)
        private set

    fun onUsername(value: String) {
        username = value
        error = ""
    }

    fun onPassword(value: String) {
        password = value
        error = ""
    }

    fun submit(onSuccess: () -> Unit) {
        if (username.isBlank() || password.isBlank()) {
            error = "Username dan password wajib diisi"
            return
        }

        loading = true
        error = ""

        viewModelScope.launch {
            val result = ServiceLocator.auth().login(username, password)
            loading = false
            result.fold(
                onSuccess = { onSuccess() },
                onFailure = { error = it.message ?: "Login gagal" }
            )
        }
    }
}
