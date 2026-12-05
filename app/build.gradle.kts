
import java.util.Properties
import java.io.FileInputStream
import org.gradle.api.tasks.compile.JavaCompile
import org.jetbrains.kotlin.gradle.dsl.JvmTarget

plugins {
    alias(libs.plugins.android.application)
    alias(libs.plugins.compose.compiler)
}

// --------------------------------------------------
// Release Signing Configuration
// --------------------------------------------------

val keystorePropsFile = rootProject.file("release.properties")
val keystoreProps = Properties()

if (keystorePropsFile.exists()) {
    FileInputStream(keystorePropsFile).use {
        keystoreProps.load(it)
    }
}

val hasValidSigningProps = listOf(
    "storeFile",
    "storePassword",
    "keyAlias",
    "keyPassword"
).all { key ->
    !keystoreProps.getProperty(key).isNullOrBlank()
}

// --------------------------------------------------
// Android Configuration
// --------------------------------------------------

android {
    namespace = "com.reza.irspace"
    compileSdk = 36

    lint {
        checkReleaseBuilds = false
    }

    signingConfigs {
        if (hasValidSigningProps) {
            create("release") {
                storeFile = rootProject.file(
                    keystoreProps.getProperty("storeFile")
                )
                storePassword = keystoreProps.getProperty("storePassword")
                keyAlias = keystoreProps.getProperty("keyAlias")
                keyPassword = keystoreProps.getProperty("keyPassword")
            }
        }
    }

    defaultConfig {
        applicationId = "com.reza.irspace"
        minSdk = 29
        targetSdk = 36

        versionCode = 1
        versionName = "1.0"

        vectorDrawables {
            useSupportLibrary = true
        }
    }

    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_17
        targetCompatibility = JavaVersion.VERSION_17
    }

    buildTypes {
        release {
            if (hasValidSigningProps) {
                signingConfig = signingConfigs.getByName("release")
            }

            isMinifyEnabled = true
            isShrinkResources = true

            proguardFiles(
                getDefaultProguardFile("proguard-android-optimize.txt"),
                "proguard-rules.pro"
            )
        }

        debug {
            isMinifyEnabled = false
        }
    }

    buildFeatures {
        compose = true
    }

    packaging {
        resources {
            excludes += setOf(
                "/META-INF/{AL2.0,LGPL2.1}",
                "META-INF/kotlinx_coroutines_core.version"
            )

            // Kotlin Multiplatform metadata conflict handling
            pickFirsts += setOf(
                "nonJvmMain/default/linkdata/package_androidx/0_androidx.knm",
                "nonJvmMain/default/linkdata/root_package/0_.knm",
                "nonJvmMain/default/linkdata/module",
                "nativeMain/default/linkdata/root_package/0_.knm",
                "nativeMain/default/linkdata/module",
                "commonMain/default/linkdata/root_package/0_.knm",
                "commonMain/default/linkdata/module",
                "commonMain/default/linkdata/package_androidx/0_androidx.knm",
                "META-INF/kotlin-project-structure-metadata.json"
            )

            merges += setOf(
                "commonMain/default/manifest",
                "nonJvmMain/default/manifest",
                "nativeMain/default/manifest"
            )
        }
    }
}

// --------------------------------------------------
// Kotlin Compiler
// --------------------------------------------------

kotlin {
    compilerOptions {
        jvmTarget.set(JvmTarget.JVM_17)
    }
}

// --------------------------------------------------
// Java Compiler
// --------------------------------------------------

tasks.withType<JavaCompile>().configureEach {
    options.compilerArgs.add("-Xlint:deprecation")
}

// --------------------------------------------------
// Dependencies - IR SPACE
// --------------------------------------------------

dependencies {

    // Compose BOM
    implementation(platform(libs.androidx.compose.bom))

    // Jetpack Compose UI
    implementation(libs.androidx.ui)
    implementation(libs.androidx.ui.graphics)
    implementation(libs.androidx.ui.tooling.preview)

    // Material Design 3
    implementation(libs.androidx.material3)
    implementation(libs.material.icons.extended)

    // Android Core
    implementation(libs.androidx.core.ktx)
    implementation(libs.androidx.activity.compose)

    // Collection
    implementation(libs.androidx.collection.ktx)

    // Lifecycle & ViewModel
    implementation(libs.androidx.lifecycle.runtime.ktx)
    implementation(libs.androidx.lifecycle.runtime.compose)
    implementation(libs.androidx.lifecycle.viewmodel.ktx)
    implementation(libs.androidx.lifecycle.viewmodel.compose)

    // Navigation
    implementation(libs.androidx.navigation.compose)

    // DataStore
    implementation(libs.androidx.datastore.preferences)

    // Coroutines
    implementation(libs.kotlinx.coroutines.android)

    // Retrofit - IR SPACE API
    implementation(libs.retrofit)
    implementation(libs.retrofit.converter.gson)

    // OkHttp
    implementation(libs.okhttp)
    implementation(libs.okhttp.logging.interceptor)

    // Gson
    implementation(libs.gson)

    // Lottie Animations
    implementation(libs.lottie.compose)

    // Coil - Image Loading
    implementation(libs.coil.compose)

    // Shimmer Loading Effects
    implementation(libs.androidx.shimmer)

    // Document & File Access
    implementation(libs.androidx.documentfile)

    // Markdown Rendering
    implementation(libs.markwon)
    implementation("io.noties.markwon:ext-tables:4.6.2")

    // Debug Tools
    debugImplementation(libs.androidx.ui.tooling)
    debugImplementation(libs.androidx.ui.test.manifest)

    // Unit Tests
    testImplementation(libs.junit)
    androidTestImplementation(libs.androidx.junit)
    androidTestImplementation(libs.androidx.espresso.core)
    androidTestImplementation(libs.androidx.ui.test.junit4)
}
