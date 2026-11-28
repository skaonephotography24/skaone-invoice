package com.skaone.invoice

import android.app.Application
import com.skaone.invoice.data.ServiceLocator

class SkaOneApp : Application() {
    override fun onCreate() {
        super.onCreate()
        ServiceLocator.init(this)
    }
}
