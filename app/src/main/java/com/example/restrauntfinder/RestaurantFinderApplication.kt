package com.example.restrauntfinder

import android.app.Application
import com.example.restrauntfinder.di.module
import org.koin.android.ext.koin.androidContext
import org.koin.core.context.startKoin

class RestaurantFinderApplication: Application() {
    override fun onCreate() {
        super.onCreate()
        startKoin {
            androidContext(this@RestaurantFinderApplication)
            modules(module)
        }
    }
}