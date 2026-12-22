plugins {
    alias(libs.plugins.android.application)
    alias(libs.plugins.kotlin.android)
    alias(libs.plugins.kotlin.compose)
    alias(libs.plugins.ksp)
    alias(libs.plugins.hilt.android)
    alias(libs.plugins.kotlin.serialization)
}

// Con qué se firma lo que se instala en un teléfono. La llave no está en el repo, que es público:
// se da con estas variables de entorno. Sin ellas se firma con la de depuración de cada máquina.
val releaseKeystore = System.getenv("LION_KEYSTORE")?.let(::file)?.takeIf { it.exists() }
val commit = providers.exec { commandLine("git", "rev-parse", "--short", "HEAD") }.standardOutput.asText.map { it.trim() }

android {
    namespace = "com.schwarckstudio.lionfitness"
    compileSdk = 36 // Intentamos mantener 35 para que funcionen las Previews

    defaultConfig {
        applicationId = "com.schwarckstudio.lionfitness"
        minSdk = 30
        targetSdk = 35
        versionCode = 1
        versionName = "1.0"

        testInstrumentationRunner = "androidx.test.runner.AndroidJUnitRunner"
        vectorDrawables {
            useSupportLibrary = true
        }

        // Solo el APK de prueba entra sin cuenta por su cuenta (ver el tipo "prueba")
        buildConfigField("Boolean", "SKIP_LOGIN", "false")
        buildConfigField("String", "SUPABASE_URL", "\"https://piwqnjuzludqpsmevxjc.supabase.co\"")
        buildConfigField("String", "SUPABASE_KEY", "\"sb_publishable_J5bc25BPVJ5jKlNE6oZSPA_riPifFpv\"")
    }

    signingConfigs {
        if (releaseKeystore != null) create("release") {
            storeFile = releaseKeystore
            storePassword = System.getenv("LION_KEYSTORE_PASSWORD")
            keyAlias = "lionfitness"
            keyPassword = System.getenv("LION_KEYSTORE_PASSWORD")
        }
    }

    buildTypes {
        release {
            isMinifyEnabled = false
            proguardFiles(
                getDefaultProguardFile("proguard-android-optimize.txt"),
                "proguard-rules.pro"
            )
            signingConfig = signingConfigs.findByName("release") ?: signingConfigs.getByName("debug")
        }
        // Lo mismo que se publicaría, para probarlo en el teléfono sin pasar por el acceso. Se instala
        // aparte de la app compilada en el PC, con su propio nombre y sus propios datos.
        create("prueba") {
            initWith(getByName("release"))
            matchingFallbacks += "release"
            applicationIdSuffix = ".prueba"
            versionNameSuffix = "-prueba.${commit.get()}"
            buildConfigField("Boolean", "SKIP_LOGIN", "true")
            ndk { abiFilters += "arm64-v8a" }
        }
    }
    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_17
        targetCompatibility = JavaVersion.VERSION_17
    }
    kotlinOptions {
        jvmTarget = "17"
    }
    buildFeatures {
        compose = true
        buildConfig = true
    }
    testOptions {
        unitTests.isIncludeAndroidResources = true
        unitTests.all {
            // Las clases de prueba se reparten: cada proceso de Robolectric ocupa cerca de un giga
            it.maxParallelForks = (Runtime.getRuntime().availableProcessors() / 2).coerceIn(1, 3)
            it.maxHeapSize = "1536m"
        }
    }
    packaging {
        resources {
            excludes += "/META-INF/{AL2.0,LGPL2.1}"
        }
    }
}

// El esquema de cada versión de la base de datos se guarda en el repo: sin él no se puede probar una migración
ksp {
    arg("room.schemaLocation", "$projectDir/schemas")
}

dependencies {
    // --- Core Android ---
    // Usamos 1.15.0 estable para compatibilidad
    implementation("androidx.core:core-ktx:1.15.0")
    implementation(libs.androidx.appcompat)
    implementation(libs.material)
    implementation(libs.lifecycle.runtime.ktx)
    implementation(libs.androidx.core.splashscreen)
    implementation(libs.androidx.datastore.preferences)

    // --- Compose BOM ---
    implementation(platform(libs.compose.bom))
    implementation(libs.compose.ui)
    implementation(libs.compose.ui.graphics)
    implementation(libs.compose.ui.text.google.fonts)

    // Herramientas de UI (Esenciales para ver los botones de Preview)
    implementation(libs.compose.ui.tooling.preview)
    debugImplementation(libs.compose.ui.tooling)

    implementation(libs.compose.material3)
    implementation(libs.compose.material.icons.extended)
    implementation(libs.activity.compose)
    implementation(libs.lifecycle.runtime.compose)
    implementation(libs.lifecycle.viewmodel.compose)

    // --- NAVIGATION 3 (ESTABLE 1.0.0) ---
    // Usamos las versiones explicitas para evitar errores del catalogo
    implementation("androidx.navigation3:navigation3-runtime:1.0.0")
    implementation("androidx.navigation3:navigation3-ui-android:1.0.0")

    // Opcional: Si usas ViewModel con Nav3
    // implementation("androidx.lifecycle:lifecycle-viewmodel-navigation3:1.0.0")

    // --- Hilt ---
    implementation(libs.hilt.android)
    ksp(libs.hilt.android.compiler)
    implementation(libs.hilt.navigation.compose)

    // --- Room ---
    implementation(libs.room.runtime)
    implementation(libs.room.ktx)
    ksp(libs.room.compiler)

    // --- Coroutines ---
    implementation(libs.kotlinx.coroutines.android)
    implementation("org.jetbrains.kotlinx:kotlinx-coroutines-play-services:1.7.3")

    // --- UI Libraries ---
    implementation(libs.haze)
    implementation(libs.rive.android)
    implementation(libs.compose.shimmer)
    implementation(libs.confetti.compose)
    implementation(libs.telephoto.zoomable.image.coil)
    implementation(libs.reorderable)

    // --- Supabase & Network ---
    implementation(libs.supabase.auth)
    implementation(libs.supabase.postgrest)
    implementation(libs.supabase.storage)
    implementation(libs.ktor.client.core)
    implementation(libs.ktor.client.okhttp)
    implementation(libs.coil.compose)
    implementation(libs.coil.gif)

    // --- Utils ---
    implementation("com.google.zxing:core:3.5.2")
    implementation(libs.play.services.code.scanner)
    implementation("com.google.android.gms:play-services-wearable:18.1.0")

    // --- Testing ---
    testImplementation(libs.junit)
    testImplementation(libs.robolectric)
    testImplementation(platform(libs.compose.bom))
    testImplementation(libs.compose.ui.test.junit4)
    debugImplementation(libs.compose.ui.test.manifest)
    androidTestImplementation(libs.androidx.junit)
    androidTestImplementation(libs.androidx.espresso.core)
    androidTestImplementation(platform(libs.compose.bom))
    debugImplementation(libs.compose.ui.tooling)
}

configurations.all {
    resolutionStrategy {
        // Forzamos versiones estables para evitar conflictos
        force("androidx.activity:activity-ktx:1.10.0")
        force("androidx.activity:activity:1.10.0")
        force("androidx.activity:activity-compose:1.10.0")
        force("androidx.core:core-ktx:1.15.0")
    }
}
