package com.example.cinemora.data.repository

import android.content.Context
import com.example.cinemora.data.local.CineMoraDatabase
import com.example.cinemora.data.local.MiListaDao
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob

/** Ensamblado manual de dependencias, sin framework de inyección. */
object AppContainer {
    private lateinit var appContext: Context
    private val applicationScope = CoroutineScope(SupervisorJob() + Dispatchers.IO)

    val catalogoRepository: CatalogoRepository by lazy { TmdbCatalogoRepository() }
    private val database: CineMoraDatabase by lazy {
        check(::appContext.isInitialized) { "AppContainer debe inicializarse desde Application." }
        CineMoraDatabase.crear(appContext)
    }
    private val miListaDao: MiListaDao by lazy { database.miListaDao() }
    val miListaRepository: MiListaRepository by lazy {
        RoomMiListaRepository(miListaDao, applicationScope)
    }

    fun inicializar(context: Context) {
        appContext = context.applicationContext
    }
}
