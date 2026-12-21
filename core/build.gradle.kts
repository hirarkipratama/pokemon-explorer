import org.jetbrains.kotlin.gradle.dsl.JvmTarget

plugins {
    alias(libs.plugins.kotlinMultiplatform)
    alias(libs.plugins.androidMultiplatformLibrary)
    alias(libs.plugins.detekt)
    alias(libs.plugins.ktlint)
}

kotlin {
    iosArm64()
    iosSimulatorArm64()
    android {
        namespace = "dev.hirarki.magnex.core"
        compileSdk {
            version =
                release(libs.versions.android.compileSdk.get().toInt()) {
                    minorApiLevel = libs.versions.android.compileSdkMinor.get().toInt()
                }
        }
        minSdk = libs.versions.android.minSdk.get().toInt()
        compilerOptions {
            jvmTarget = JvmTarget.JVM_11
        }
        withHostTest {
            isIncludeAndroidResources = true
        }
    }
    sourceSets {
        commonTest.dependencies {
            implementation(libs.kotlin.test)
        }
    }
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
