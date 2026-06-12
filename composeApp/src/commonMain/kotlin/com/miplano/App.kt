package com.miplano

import androidx.compose.runtime.Composable
import com.miplano.navigation.MiPlanoNavHost
import com.miplano.ui.theme.MiPlanoTheme

@Composable
fun App() {
    MiPlanoTheme {
        MiPlanoNavHost()
    }
}
