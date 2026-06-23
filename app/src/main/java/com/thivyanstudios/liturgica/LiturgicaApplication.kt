package com.thivyanstudios.liturgica

import android.app.Application

/**
 * Custom [Application] class to initialize the [DependencyContainer].
 */
class LiturgicaApplication : Application() {
    
    /**
     * The application-wide dependency container.
     */
    lateinit var container: DependencyContainer
        private set

    override fun onCreate() {
        super.onCreate()
        container = DependencyContainer(this)
    }
}
