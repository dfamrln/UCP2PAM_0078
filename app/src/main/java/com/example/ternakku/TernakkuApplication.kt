package com.example.ternakku

import android.app.Application

/** Hidup selama aplikasi berjalan, sehingga AppContainer hanya dibuat sekali. */
class TernakkuApplication : Application() {

    lateinit var container: AppContainer
        private set

    override fun onCreate() {
        super.onCreate()
        container = AppContainer(this)
    }
}
