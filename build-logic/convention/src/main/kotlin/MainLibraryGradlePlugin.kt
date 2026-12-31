import com.android.build.api.dsl.LibraryExtension
import gradleplugins.configureKotlinAndroid
import gradleplugins.libs
import org.gradle.api.Plugin
import org.gradle.api.Project
import org.gradle.kotlin.dsl.configure
import org.gradle.kotlin.dsl.dependencies

class MainLibraryGradlePlugin: Plugin<Project> {
    override fun apply(project: Project) {
        with(project) {
            with(project.pluginManager) {
                apply("com.android.library")
                apply("com.google.devtools.ksp")
                apply("org.jetbrains.kotlin.plugin.parcelize")
                apply("org.jetbrains.kotlin.plugin.serialization")
                //apply("ru.profi")
            }

            extensions.configure<LibraryExtension> {
                configureKotlinAndroid(this)
                buildFeatures.buildConfig = true
                defaultConfig { consumerProguardFile("consumer-rules.pro")}
            }

            val kotlinVersion = libs.findVersion("kotlin").get().requiredVersion
            dependencies {
                add("implementation", "org.jetbrains.kotlin:kotlin-parcelize-runtime:$kotlinVersion")
                // Явно передаём компиляторный плагин в built-in Kotlin (AGP 9+)
                add("kotlinCompilerPluginClasspath", "org.jetbrains.kotlin:kotlin-parcelize-compiler:$kotlinVersion")
            }

        }
    }
}