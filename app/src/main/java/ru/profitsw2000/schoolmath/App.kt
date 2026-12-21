package ru.profitsw2000.schoolmath

import android.app.Application
import org.koin.android.ext.koin.androidContext
import org.koin.android.ext.koin.androidLogger
import org.koin.core.context.startKoin
import ru.profitsw2000.core.di.coreModule
import ru.profitsw2000.mainscreen.di.mainModule
import ru.profitsw2000.schoolmath.di.appModule
import ru.profitsw2000.settingsscreen.di.settingsModule
import ru.profitsw2000.simpletestsscreen.di.simpleTestModule

class App : Application() {
    override fun onCreate() {
        super.onCreate()
        startKoin {
            androidLogger()
            androidContext(this@App)
            modules(
                appModule,
                coreModule,
                mainModule,
                settingsModule,
                simpleTestModule
            )
        }
    }
}