package com.miplano

import androidx.compose.ui.window.ComposeUIViewController
import com.miplano.data.local.DriverFactory
import com.miplano.di.appModule
import org.koin.core.context.startKoin
import org.koin.dsl.module

fun MainViewController() = ComposeUIViewController(
    configure = {
        startKoin {
            modules(
                appModule,
                module {
                    single { DriverFactory() }
                },
            )
        }
    }
) {
    App()
}
