package com.example.cinemora

import android.app.Application
import com.example.cinemora.data.repository.AppContainer

class CineMoraApplication : Application() {
    override fun onCreate() {
        super.onCreate()
        AppContainer.inicializar(this)
    }
}
