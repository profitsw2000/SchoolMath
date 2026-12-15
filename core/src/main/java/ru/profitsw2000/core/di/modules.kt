package ru.profitsw2000.core.di

import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import org.koin.android.ext.koin.androidContext
import org.koin.core.qualifier.named
import org.koin.dsl.module
import org.koin.plugin.module.dsl.single
import ru.profitsw2000.core.room.database.AppDatabase

val coreModule = module {
    single {
        AppDatabase.create(androidContext())
        AppDatabase.getInstance()
    }
    single { get<AppDatabase>().primitiveTestResultDao }
    single<CoroutineDispatcher>(named("IO")) { Dispatchers.IO }
    single<CoroutineDispatcher>(named("Default")) { Dispatchers.Default }

    single<CoroutineScope>(named("ExternalScope")) {
        CoroutineScope(SupervisorJob() + get<CoroutineDispatcher>(named("Default")))
    }

}