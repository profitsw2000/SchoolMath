package ru.profitsw2000.settingsscreen.di

import org.koin.core.module.dsl.viewModel
import org.koin.dsl.module
import ru.profitsw2000.settingsscreen.data.data.repository.PrimitiveTestSettingsItemsRepositoryImpl
import ru.profitsw2000.settingsscreen.data.domain.repository.PrimitiveTestSettingsItemsRepository
import ru.profitsw2000.settingsscreen.data.domain.usecase.PrimitiveTestSettingsItemsUseCase
import ru.profitsw2000.settingsscreen.presentation.viewmodel.SettingsViewModel

val settingsModule = module {
    single<PrimitiveTestSettingsItemsRepository> { PrimitiveTestSettingsItemsRepositoryImpl() }
    single<PrimitiveTestSettingsItemsUseCase> { PrimitiveTestSettingsItemsUseCase(get()) }
    viewModel { SettingsViewModel(get(), get()) }
}
