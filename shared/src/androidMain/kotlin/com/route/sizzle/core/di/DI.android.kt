package com.route.sizzle.core.di

import androidx.room.Room
import com.route.sizzle.core.databae.AppDatabase
import com.route.sizzle.core.databae.createDatabase
import org.koin.android.ext.koin.androidContext
import org.koin.core.module.Module
import org.koin.dsl.module

actual val platformModule = module {
    single {
        val ctx = androidContext()
        createDatabase(
            Room.databaseBuilder<AppDatabase>(ctx, ctx.getDatabasePath("sizzle.db").absolutePath)
        )
    }
}