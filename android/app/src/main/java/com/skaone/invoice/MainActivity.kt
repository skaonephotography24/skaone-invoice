package com.skaone.invoice

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import com.skaone.invoice.ui.invoice.InvoiceScreen
import com.skaone.invoice.ui.theme.SkaOneTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        setContent {
            SkaOneTheme {
                InvoiceScreen()
            }
        }
    }
}