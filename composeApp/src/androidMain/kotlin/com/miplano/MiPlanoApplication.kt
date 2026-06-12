package com.miplano

import android.app.Application
import com.miplano.data.local.DriverFactory
import com.miplano.di.appModule
import org.koin.core.context.startKoin
import org.koin.dsl.module

class MiPlanoApplication : Application() {

    override fun onCreate() {
        super.onCreate()

        startKoin {
            modules(
                appModule,
                module {
                    single { DriverFactory(this@MiPlanoApplication) }
                },
            )
        }
    }
}
