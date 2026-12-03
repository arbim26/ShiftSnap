package com.example.shiftsnap

import android.app.Application
import com.example.shiftsnap.api.ApiClient

class ShiftSnapApp : Application() {
    override fun onCreate() {
        super.onCreate()
        ApiClient.init(SessionManager(this))
    }
}