package com.route.sizzle

import android.app.Application
import com.route.sizzle.core.di.initKoin
import org.koin.android.ext.koin.androidContext

class SizzleApplication : Application() {
    override fun onCreate() {
        super.onCreate()
        initKoin { androidContext(this@SizzleApplication) }
    }
}