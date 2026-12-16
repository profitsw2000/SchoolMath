plugins {
    alias(libs.plugins.sm.main.lib.gradle.plugin)
    alias(libs.plugins.sm.main.android.ui.convention.plugin)
}

android {
    namespace = "ru.profitsw2000.simpletestsscreen"
}

dependencies {
    implementation(project(":core"))
    implementation(project(":navigator"))

    implementation(libs.androidx.appcompat)
    implementation(libs.androidx.lifecycle)
    implementation(libs.androidx.core.ktx)
    implementation(libs.androidx.constraintlayout)
    implementation(libs.material)
    implementation(libs.kotlinx.serialization)
    implementation(libs.datastore.preferences)
    //Navigation
    implementation(libs.androidx.navigation.fragment)
    implementation(libs.androidx.navigation.ui)
    //Koin
    implementation(libs.koin)
    implementation(libs.koin.insert)
    //Room
    implementation(libs.room.runtime)
    implementation(libs.room.ktx)
    implementation(libs.room.paging)
    ksp(libs.androidx.room.compiler)
}