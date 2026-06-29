import org.jetbrains.kotlin.gradle.ExperimentalKotlinGradlePluginApi
import org.jetbrains.kotlin.gradle.dsl.JvmTarget

plugins {
    alias(libs.plugins.kotlinMultiplatform)
    alias(libs.plugins.kotlinSerialization)
}

val androidEnabled = (findProperty("android.enabled") as String?)?.toBoolean() ?: false
if (androidEnabled) apply(plugin = "com.android.library")

// Build-time Supabase config (never hardcode secrets). Read from gradle props / env
// and code-generate AppConfig into commonMain. The publishable (anon) key is safe
// to ship to clients because RLS protects the data; the service-role key is not here.
val supabaseUrl = (findProperty("SUPABASE_URL") as String?) ?: System.getenv("SUPABASE_URL") ?: ""
val supabaseKey = (findProperty("SUPABASE_PUBLISHABLE_KEY") as String?) ?: System.getenv("SUPABASE_PUBLISHABLE_KEY") ?: ""

val generateAppConfig by tasks.registering {
    val outDir = layout.buildDirectory.dir("generated/appconfig/kotlin")
    outputs.dir(outDir)
    val url = supabaseUrl
    val key = supabaseKey
    doLast {
        val pkgDir = outDir.get().dir("com/albert/myvacation/config").asFile
        pkgDir.mkdirs()
        pkgDir.resolve("AppConfig.kt").writeText(
            """
            package com.albert.myvacation.config

            // GENERATED at build time from SUPABASE_URL / SUPABASE_PUBLISHABLE_KEY.
            // Do not edit by hand; do not commit real values here.
            object AppConfig {
                const val SUPABASE_URL: String = "$url"
                const val SUPABASE_PUBLISHABLE_KEY: String = "$key"
                val isConfigured: Boolean
                    get() = SUPABASE_URL.isNotBlank() && SUPABASE_PUBLISHABLE_KEY.isNotBlank()
            }
            """.trimIndent()
        )
    }
}

kotlin {
    if (androidEnabled) {
        androidTarget {
            compilerOptions { jvmTarget.set(JvmTarget.JVM_17) }
        }
    }

    @OptIn(ExperimentalKotlinGradlePluginApi::class)
    wasmJs {
        browser()
    }

    sourceSets {
        commonMain {
            kotlin.srcDir(generateAppConfig)
            dependencies {
                implementation(libs.koin.core)
                implementation(libs.supabase.postgrest)
                implementation(libs.supabase.auth)
                implementation(libs.ktor.client.core)
                implementation(libs.kotlinx.serialization.json)
                implementation(libs.kotlinx.coroutines.core)
                implementation(libs.kotlinx.datetime)
            }
        }
        val wasmJsMain by getting {
            dependencies {
                implementation(libs.ktor.client.js)
            }
        }
        if (androidEnabled) {
            val androidMain by getting {
                dependencies {
                    implementation(libs.ktor.client.okhttp)
                }
            }
        }
    }
}

if (androidEnabled) {
    extensions.configure<com.android.build.gradle.LibraryExtension>("android") {
        namespace = "com.albert.myvacation.shared"
        compileSdk = libs.versions.androidCompileSdk.get().toInt()
        defaultConfig { minSdk = libs.versions.androidMinSdk.get().toInt() }
        compileOptions {
            sourceCompatibility = JavaVersion.VERSION_17
            targetCompatibility = JavaVersion.VERSION_17
        }
    }
}
