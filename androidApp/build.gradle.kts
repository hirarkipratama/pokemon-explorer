import org.jetbrains.kotlin.gradle.dsl.JvmTarget

plugins {
    alias(libs.plugins.androidApplication)
    alias(libs.plugins.composeCompiler)
    alias(libs.plugins.detekt)
    alias(libs.plugins.ktlint)
}

kotlin {
    compilerOptions {
        jvmTarget = JvmTarget.JVM_11
    }
}
dependencies {
    implementation(project(":composeApp"))
    implementation(project(":core"))
    implementation(project(":shared"))

    implementation(libs.androidx.activity.compose)
    implementation(libs.koin.core)
    implementation(libs.sqldelight.runtime)
}

android {
    namespace = "dev.hirarki.magnex"
    compileSdk {
        version =
            release(libs.versions.android.compileSdk.get().toInt()) {
                minorApiLevel = libs.versions.android.compileSdkMinor.get().toInt()
            }

        ktlint {
            filter {
                include("src/**/*.kt")
                exclude("**/build/**")
                exclude("build/**")
                exclude("**/build/generated/**")
                exclude("**/generated/**")
            }

            tasks.named<io.gitlab.arturbosch.detekt.Detekt>("detekt") {
                setSource(files("src"))
            }
        }
    }

    defaultConfig {
        applicationId = "dev.hirarki.magnex"
        minSdk = libs.versions.android.minSdk.get().toInt()
        targetSdk = libs.versions.android.targetSdk.get().toInt()
        versionCode = 1
        versionName = "1.0"
    }
    packaging {
        resources {
            excludes += "/META-INF/{AL2.0,LGPL2.1}"
        }
    }
    flavorDimensions += "environment"
    productFlavors {
        create("production") {
            dimension = "environment"
            applicationId = "dev.hirarki.magnex"
            buildConfigField("String", "ENVIRONMENT", "\"production\"")
            buildConfigField("String", "API_BASE_URL", "\"https://pokeapi.co/api/v2/\"")
        }
        create("uat") {
            dimension = "environment"
            applicationId = "dev.hirarki.magnex.uat"
            buildConfigField("String", "ENVIRONMENT", "\"uat\"")
            buildConfigField("String", "API_BASE_URL", "\"https://pokeapi.co/api/v2/\"")
        }
        create("bvt") {
            dimension = "environment"
            applicationId = "dev.hirarki.magnex.bvt"
            buildConfigField("String", "ENVIRONMENT", "\"bvt\"")
            buildConfigField("String", "API_BASE_URL", "\"https://pokeapi.co/api/v2/\"")
        }
    }
    buildTypes {
        debug {
            isMinifyEnabled = false
        }
        release {
            isMinifyEnabled = true
            proguardFiles(
                getDefaultProguardFile("proguard-android-optimize.txt"),
                "proguard-rules.pro",
            )
        }
    }
    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_11
        targetCompatibility = JavaVersion.VERSION_11
    }
    buildFeatures {
        compose = true
        buildConfig = true
    }
}
