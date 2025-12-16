package com.example.deliverytrackingapp

import android.app.Application
import com.example.deliverytrackingapp.di.appModule
import org.koin.android.ext.koin.androidContext
import org.koin.core.context.startKoin

/**
 * Created by John Ralph Dela Rosa on 12/16/2025.
 */
class DeliverTrackingApp : Application(){
    override fun onCreate() {
        super.onCreate()
        startKoin {
            androidContext(this@DeliverTrackingApp)
            modules(appModule)
        }
    }
}