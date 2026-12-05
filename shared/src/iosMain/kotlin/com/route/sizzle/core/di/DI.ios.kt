package com.route.sizzle.core.di

import androidx.room.Room
import com.route.sizzle.core.databae.AppDatabase
import com.route.sizzle.core.databae.createDatabase
import kotlinx.cinterop.ExperimentalForeignApi
import org.koin.core.module.Module
import org.koin.dsl.module
import platform.Foundation.NSDocumentDirectory
import platform.Foundation.NSFileManager
import platform.Foundation.NSUserDomainMask

@OptIn(ExperimentalForeignApi::class)
actual val platformModule = module {
    single {
        val dir = NSFileManager.defaultManager.URLForDirectory(
            NSDocumentDirectory, NSUserDomainMask, null, true, null
        )!!.path
        createDatabase(Room.databaseBuilder<AppDatabase>(name = "$dir/sizzle.db"))
    }
}