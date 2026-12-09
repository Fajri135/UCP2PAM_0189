package com.example.ternakku

import android.app.Application
import com.example.ternakku.di.AppContainer

class TernakApplication : Application() {

    lateinit var container: AppContainer

    override fun onCreate() {
        super.onCreate()
        container = AppContainer(this)
    }
}