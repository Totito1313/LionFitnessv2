plugins {
    alias(libs.plugins.android.application)
    alias(libs.plugins.kotlin.compose)
    alias(libs.plugins.ksp)
    alias(libs.plugins.hilt.android)
    alias(libs.plugins.kotlin.serialization)
}

// La llave con la que se sube a Google Play solo la tiene quien publica, y se da con variables de entorno: el repo es público.
// Sin ella la release sale sin firmar. Para instalarla en un teléfono la firma scripts/armar_release.sh.
val uploadKeystore = System.getenv("LION_UPLOAD_KEYSTORE")?.let(::file)?.takeIf { it.exists() }
val isReview = providers.gradleProperty("revisar").isPresent
// Google Play pide un número que siempre suba: el de cambios guardados sube solo
val changes = providers.exec { commandLine("git", "rev-list", "--count", "HEAD") }.standardOutput.asText.map { it.trim().toInt() }

android {
    namespace = "com.schwarckstudio.lionfitness"
    // Compose 1.13 pide la 37.1: de ahí sale su desenfoque progresivo
    compileSdk {
        version = release(37) { minorApiLevel = 1 }
    }

    defaultConfig {
        applicationId = "com.schwarckstudio.lionfitness"
        minSdk = 30
        targetSdk = 36
        versionCode = changes.get()
        versionName = "1.0"

        testInstrumentationRunner = "androidx.test.runner.AndroidJUnitRunner"

        buildConfigField("Boolean", "EXERCISE_GIFS", "true")
        buildConfigField("Boolean", "AI_TRAINER", "true")
        buildConfigField("String", "SUPABASE_URL", "\"https://piwqnjuzludqpsmevxjc.supabase.co\"")
        buildConfigField("String", "SUPABASE_KEY", "\"sb_publishable_J5bc25BPVJ5jKlNE6oZSPA_riPifFpv\"")
    }

    signingConfigs {
        if (uploadKeystore != null) create("upload") {
            storeFile = uploadKeystore
            storePassword = System.getenv("LION_UPLOAD_PASSWORD")
            keyAlias = System.getenv("LION_UPLOAD_ALIAS") ?: "upload"
            keyPassword = System.getenv("LION_UPLOAD_PASSWORD")
        }
    }

    buildTypes {
        // La que instala el botón Run de Android Studio lleva su propio nombre: con la firma de depuración chocaría con la
        // release, y Android pediría desinstalarla, con sus datos dentro
        debug { applicationIdSuffix = ".debug" }
        release {
            // Lo mismo que hace Play Store: quita lo que no se usa y optimiza lo que queda. Sin esto Compose va a tirones
            isMinifyEnabled = true
            isShrinkResources = true
            // Las animaciones de los ejercicios no se publican hasta tener permiso de su dueño (LF-803)
            buildConfigField("Boolean", "EXERCISE_GIFS", "false")
            // El Entrenador con IA, en espera por decisión del autor (LF-506): con «true» vuelve a verse
            buildConfigField("Boolean", "AI_TRAINER", "false")
            proguardFiles(
                getDefaultProguardFile("proguard-android-optimize.txt"),
                "proguard-rules.pro"
            )
            if (isReview) applicationIdSuffix = ".revision"
            // Sin su llave sale sin firmar: mejor que firmada con otra y enterarse en Google Play
            signingConfig = signingConfigs.findByName("upload")
        }
    }
    // Suplementos (LF-434) está en revisión: sus fichas solo van en la app de depuración y en la release que se arma con -Previsar para que un
    // profesional las mire, que se instala aparte y con otro nombre. Lo que sube a Google Play no las trae, ni enseña la entrada
    sourceSets {
        getByName("debug").assets.srcDir("src/review/assets")
        if (isReview) getByName("release") {
            assets.srcDir("src/review/assets")
            res.srcDir("src/review/res")
        }
    }
    // El idioma se elige dentro de la app: sin esto Google Play solo instala el del teléfono, y al pasar a inglés no estarían los textos
    bundle { language { enableSplit = false } }
    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_17
        targetCompatibility = JavaVersion.VERSION_17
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

// Hilt 2.61 lee lo que escribe Kotlin hasta la 2.4. Con el lector de la misma versión que compila, entiende también esta
configurations.configureEach { resolutionStrategy.force(libs.kotlin.metadata) }

dependencies {
    // --- Lo que se habla con el reloj ---
    implementation(project(":shared"))

    // --- Android ---
    implementation(libs.androidx.core.ktx)
    implementation(libs.androidx.appcompat)
    implementation(libs.material)
    implementation(libs.androidx.core.splashscreen)
    implementation(libs.androidx.datastore.preferences)

    // --- Compose ---
    implementation(platform(libs.compose.bom))
    implementation(libs.compose.ui)
    implementation(libs.compose.ui.graphics)
    implementation(libs.compose.ui.tooling.preview)
    debugImplementation(libs.compose.ui.tooling)
    implementation(libs.compose.material3)
    implementation(libs.activity.compose)
    implementation(libs.lifecycle.runtime.ktx)
    implementation(libs.lifecycle.runtime.compose)
    implementation(libs.lifecycle.viewmodel.compose)

    // --- Hilt ---
    implementation(libs.hilt.android)
    ksp(libs.hilt.android.compiler)
    implementation(libs.hilt.navigation.compose)

    // --- Room ---
    implementation(libs.room.runtime)
    implementation(libs.room.ktx)
    ksp(libs.room.compiler)

    // --- Segundo plano ---
    implementation(libs.work.runtime)

    // --- Kotlinx ---
    implementation(libs.kotlinx.coroutines.android)
    implementation(libs.kotlinx.coroutines.play.services)
    implementation(libs.kotlinx.serialization.json)

    // --- Interfaz ---
    implementation(libs.haze)
    implementation(libs.haze.blur)
    implementation(libs.reorderable)
    implementation(libs.coil.compose)
    implementation(libs.coil.gif)
    implementation(libs.coil.network.okhttp)

    // --- Servidor ---
    implementation(libs.supabase.auth)
    implementation(libs.supabase.postgrest)
    implementation(libs.supabase.storage)
    implementation(libs.supabase.realtime)
    implementation(libs.health.connect)
    implementation(libs.ktor.client.okhttp)

    // --- QR y reloj ---
    implementation(libs.zxing.core)
    implementation(libs.play.services.code.scanner)
    implementation(libs.play.services.wearable)
    implementation(libs.wear.remote.interactions)
    implementation(libs.kotlinx.coroutines.guava)

    // --- Pruebas ---
    testImplementation(libs.junit)
    testImplementation(libs.robolectric)
    testImplementation(platform(libs.compose.bom))
    testImplementation(libs.compose.ui.test.junit4)
    debugImplementation(libs.compose.ui.test.manifest)
    androidTestImplementation(libs.androidx.junit)
    androidTestImplementation(libs.androidx.espresso.core)
    androidTestImplementation(platform(libs.compose.bom))
}
