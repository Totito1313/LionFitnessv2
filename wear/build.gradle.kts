plugins {
    alias(libs.plugins.android.application)
    alias(libs.plugins.kotlin.compose)
}

// La misma firma que el teléfono: sin eso no se hablan. Ver app/build.gradle.kts
val uploadKeystore = System.getenv("LION_UPLOAD_KEYSTORE")?.let(::file)?.takeIf { it.exists() }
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
        if (uploadKeystore != null) create("upload") {
            storeFile = uploadKeystore
            storePassword = System.getenv("LION_UPLOAD_PASSWORD")
            keyAlias = System.getenv("LION_UPLOAD_ALIAS") ?: "upload"
            keyPassword = System.getenv("LION_UPLOAD_PASSWORD")
        }
    }

    buildTypes {
        debug {
            // Como la del teléfono: con el mismo nombre se hablan, y conviven con las release
            applicationIdSuffix = ".debug"
            buildConfigField("boolean", "KEEPS_MOTION", "true")
        }
        release {
            // Para afinar la cuenta con series de verdad: -PkeepsMotion deja el movimiento de cada una en el reloj. En Google Play, nunca
            buildConfigField("boolean", "KEEPS_MOTION", "${providers.gradleProperty("keepsMotion").isPresent}")
            isMinifyEnabled = true
            isShrinkResources = true
            proguardFiles(getDefaultProguardFile("proguard-android-optimize.txt"), "proguard-rules.pro")
            signingConfig = signingConfigs.findByName("upload")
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
        // «Como 3 neveras»: las mismas palabras en los dos, y escritas una sola vez
        val heavy = Regex("""<plurals name="heavy_.*?</plurals>""", RegexOption.DOT_MATCHES_ALL)
        for (folder in listOf("values", "values-en")) copied.get().file("$folder/heavy.xml").asFile.apply { parentFile.mkdirs() }
            .writeText(heavy.findAll(phone.get().file("$folder/strings.xml").asFile.readText()).joinToString("\n", "<resources>\n", "\n</resources>\n") { it.value })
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
    // Los widgets de Wear OS 7. Son versiones alfa: es lo único que hay para el carrusel nuevo
    implementation(libs.glance.wear)
    implementation(libs.glance.wear.core)
    implementation(libs.compose.remote.creation)
    implementation(libs.compose.remote.core)
    implementation(libs.wear.complications)
    implementation(libs.wear.facepush)
    implementation(libs.play.services.wearable)
    implementation(libs.health.services)
    implementation(libs.kotlinx.coroutines.guava)
    implementation(libs.kotlinx.coroutines.play.services)
    testImplementation(libs.junit)
    testImplementation(libs.robolectric)
}
