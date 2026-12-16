package ru.profitsw2000.simpletestsscreen.di

import org.koin.core.module.dsl.viewModel
import org.koin.core.qualifier.named
import org.koin.dsl.module
import ru.profitsw2000.core.data.time.SystemDateProvider
import ru.profitsw2000.core.domain.time.DateProvider
import ru.profitsw2000.core.room.database.AppDatabase
import ru.profitsw2000.simpletestsscreen.data.data.repository.PrimitiveTestResultRoomDatabaseRepository
import ru.profitsw2000.simpletestsscreen.data.data.repository.taskgenerator.AdditionTestTaskGeneratorRepository
import ru.profitsw2000.simpletestsscreen.data.domain.repository.PrimitiveTestResultDatabaseRepository
import ru.profitsw2000.simpletestsscreen.data.domain.repository.PrimitiveTestTaskGeneratorRepository
import ru.profitsw2000.simpletestsscreen.data.domain.usecase.PrimitiveTestResultDbWriteUseCase
import ru.profitsw2000.simpletestsscreen.data.domain.usecase.PrimitiveTestResultUseCase
import ru.profitsw2000.simpletestsscreen.data.domain.usecase.PrimitiveTestTaskGeneratorUseCase
import ru.profitsw2000.simpletestsscreen.presentation.viewmodel.SimpleTestViewModel

val simpleTestModule = module {
    single<PrimitiveTestTaskGeneratorRepository> { AdditionTestTaskGeneratorRepository() }
    single { PrimitiveTestTaskGeneratorUseCase(get()) }
    single { PrimitiveTestResultUseCase() }
    single<PrimitiveTestResultDatabaseRepository> { PrimitiveTestResultRoomDatabaseRepository(get()) }
    single { PrimitiveTestResultDbWriteUseCase(get(), get()) }
    single<DateProvider> { SystemDateProvider() }
    viewModel { SimpleTestViewModel(
        get(),
        get(),
        get(),
        get(),
        get(named("IO")),
        get(named("ExternalScope")),
        get()
    )
    }
}