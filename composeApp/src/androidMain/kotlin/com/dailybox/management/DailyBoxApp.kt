package com.dailybox.management

import android.app.Application
import com.dailybox.management.di.initKoin
import org.koin.android.ext.koin.androidContext


class DailyBoxApp : Application() {
    override fun onCreate() {
        super.onCreate()
        initKoin {
            androidContext(this@DailyBoxApp)
        }

    }
}