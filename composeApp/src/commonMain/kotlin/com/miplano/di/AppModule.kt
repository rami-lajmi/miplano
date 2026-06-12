package com.miplano.di

import com.miplano.data.local.DriverFactory
import com.miplano.data.local.MiPlanoDatabase
import com.miplano.data.repository.TaskRepository
import com.miplano.ui.screens.addtask.AddTaskViewModel
import com.miplano.ui.screens.calendar.CalendarViewModel
import com.miplano.ui.screens.home.HomeViewModel
import org.koin.core.module.dsl.viewModel
import org.koin.dsl.module

val appModule = module {

    single {
        val driver = get<DriverFactory>().createDriver()
        MiPlanoDatabase(driver)
    }

    single { TaskRepository(get()) }

    viewModel { HomeViewModel(get()) }
    viewModel { CalendarViewModel(get()) }
    viewModel { AddTaskViewModel(get()) }
}
