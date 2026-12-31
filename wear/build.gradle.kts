plugins {
    alias(libs.plugins.android.application)
    alias(libs.plugins.kotlin.compose)
}

// La misma firma que el teléfono: sin eso no se hablan. Ver app/build.gradle.kts
val releaseKeystore = System.getenv("LION_KEYSTORE")?.let(::file)?.takeIf { it.exists() }
val uploadKeystore = System.getenv("LION_UPLOAD_KEYSTORE")?.let(::file)?.takeIf { it.exists() }
val commit = providers.exec { commandLine("git", "rev-parse", "--short", "HEAD") }.standardOutput.asText.map { it.trim() }
val changes = providers.exec { commandLine("git", "rev-list", "--count", "HEAD") }.standardOutput.asText.map { it.trim().toInt() }

android {
    namespace = "com.schwarckstudio.lionfitness.wear"
    compileSdk {
        version = release(37) { minorApiLevel = 1 }
    }

    defaultConfig {
        applicationId = "com.schwarckstudio.lionfitness"
        // Wear OS 3, el del Watch4
        minSdk = 30
        targetSdk = 36
        // En Google Play van en la misma ficha que el teléfono, y dos archivos no pueden llevar el mismo número
        versionCode = changes.map { 10_000_000 + it }.get()
        versionName = "1.0"
    }

    signingConfigs {
        if (releaseKeystore != null) create("release") {
            storeFile = releaseKeystore
            storePassword = System.getenv("LION_KEYSTORE_PASSWORD")
            keyAlias = System.getenv("LION_KEY_ALIAS") ?: "lionfitness"
            keyPassword = System.getenv("LION_KEYSTORE_PASSWORD")
        }
        if (uploadKeystore != null) create("upload") {
            storeFile = uploadKeystore
            storePassword = System.getenv("LION_UPLOAD_PASSWORD")
            keyAlias = System.getenv("LION_UPLOAD_ALIAS") ?: "upload"
            keyPassword = System.getenv("LION_UPLOAD_PASSWORD")
        }
    }

    buildTypes {
        debug { buildConfigField("boolean", "KEEPS_MOTION", "true") }
        release {
            buildConfigField("boolean", "KEEPS_MOTION", "false")
            isMinifyEnabled = true
            isShrinkResources = true
            proguardFiles(getDefaultProguardFile("proguard-android-optimize.txt"), "proguard-rules.pro")
            signingConfig = signingConfigs.findByName("upload")
        }
        create("prueba") {
            initWith(getByName("release"))
            signingConfig = signingConfigs.findByName("release") ?: signingConfigs.getByName("debug")
            applicationIdSuffix = ".prueba"
            buildConfigField("boolean", "KEEPS_MOTION", "true")
            versionNameSuffix = "-prueba.${commit.get()}"
        }
    }
    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_17
        targetCompatibility = JavaVersion.VERSION_17
    }
    buildFeatures {
        compose = true
        buildConfig = true
    }
    testOptions { unitTests.isIncludeAndroidResources = true }
}

/** Las figuras, las letras y el ícono son los del teléfono: se copian al compilar para no tenerlos dos veces en el repositorio. */
abstract class CopyFromPhone : DefaultTask() {
    @get:InputDirectory abstract val phone: DirectoryProperty
    @get:OutputDirectory abstract val copied: DirectoryProperty
    @get:Inject abstract val files: FileSystemOperations

    @TaskAction
    fun copy() {
        files.sync {
            from(phone) { include("drawable/fig_*.xml", "drawable/ic_launcher*.xml", "drawable/ic_stat_lion.xml", "font/anton_regular.ttf", "font/quicksand_variable.ttf", "mipmap-*/**", "values/ic_launcher_background.xml") }
            into(copied)
        }
    }
}

/** Los íconos se dibujan en un archivo de Kotlin que no depende de nada más. */
abstract class CopyIcons : DefaultTask() {
    @get:InputFile abstract val icons: RegularFileProperty
    @get:OutputDirectory abstract val copied: DirectoryProperty

    @TaskAction
    fun copy() = icons.get().asFile.copyTo(copied.get().file("com/schwarckstudio/lionfitness/ui/theme/UiIcons.kt").asFile, overwrite = true).let { }
}

androidComponents.onVariants { variant ->
    val copy = tasks.register<CopyFromPhone>("copy${variant.name.replaceFirstChar(Char::uppercase)}FromPhone") { phone = rootProject.layout.projectDirectory.dir("app/src/main/res") }
    variant.sources.res?.addGeneratedSourceDirectory(copy, CopyFromPhone::copied)
    val icons = tasks.register<CopyIcons>("copy${variant.name.replaceFirstChar(Char::uppercase)}Icons") {
        icons = rootProject.layout.projectDirectory.file("app/src/main/java/com/schwarckstudio/lionfitness/ui/theme/UiIcons.kt")
    }
    variant.sources.kotlin?.addGeneratedSourceDirectory(icons, CopyIcons::copied)
}

dependencies {
    implementation(project(":shared"))
    implementation(libs.androidx.core.ktx)
    implementation(platform(libs.compose.bom))
    implementation(libs.compose.ui)
    implementation(libs.compose.ui.graphics)
    implementation(libs.activity.compose)
    implementation(libs.lifecycle.runtime.compose)
    implementation(libs.lifecycle.viewmodel.compose)
    implementation(libs.wear.compose.foundation)
    implementation(libs.wear.ongoing)
    implementation(libs.play.services.wearable)
    implementation(libs.kotlinx.coroutines.play.services)
    testImplementation(libs.junit)
    testImplementation(libs.robolectric)
}
