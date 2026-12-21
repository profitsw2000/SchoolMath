plugins {
    alias(libs.plugins.sm.main.lib.gradle.plugin)
    alias(libs.plugins.sm.main.android.ui.convention.plugin)
}

android {
    namespace = "ru.profitsw2000.settingsscreen"
}

dependencies {
    implementation(project(":core"))
    implementation(project(":navigator"))

    implementation(libs.androidx.appcompat)
    implementation(libs.androidx.core.ktx)
    implementation(libs.material)
    //для ViewModel
    implementation(libs.androidx.lifecycle)
    //Shared Preferences
    implementation(libs.kotlinx.serialization)
    implementation(libs.datastore.preferences)
    //Koin
    implementation(libs.koin)
    implementation(libs.koin.insert)
}