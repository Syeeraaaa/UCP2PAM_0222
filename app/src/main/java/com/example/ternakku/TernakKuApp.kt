package com.example.ternakku

import android.app.Application
import com.example.ternakku.repository.ContainerApp
import com.example.ternakku.repository.DefaultContainerApp

class TernakKuApp : Application() {
    lateinit var container: ContainerApp

    override fun onCreate() {
        super.onCreate()
        container = DefaultContainerApp(this)
    }
}