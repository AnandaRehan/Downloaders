import java.util.Properties

plugins {
    alias(libs.plugins.android.application)
    alias(libs.plugins.kotlin.compose)
    alias(libs.plugins.google.devtools.ksp)
    alias(libs.plugins.roborazzi)

    alias(libs.plugins.kotlin.serialization)
}

val requestedTasks = gradle.startParameter.taskNames.joinToString(" ")
val isReleaseBuild = requestedTasks.contains("Release", ignoreCase = true)
val isDebugBuild = requestedTasks.contains("Debug", ignoreCase = true)

// 1. Muat file local.properties dari root proyek
val localProps = Properties().apply {
    val localFile = rootProject.file("local.properties")
    if (localFile.exists()) {
        localFile.inputStream().use { load(it) }
    }
}

// Fungsi bantuan untuk mencari nilai dari berbagai sumber + cetak log status
fun getSecret(key: String, name: String? = null): String? {
    val sourceAndValue = listOf(
        "envProvider" to providers.environmentVariable(key).orNull,
        "gradleProp" to providers.gradleProperty(key).orNull,
        "localProp" to localProps.getProperty(key),
        "sysEnv" to System.getenv(key)
    ).firstOrNull { !it.second.isNullOrBlank() }

    if (name != null) {
        val status = if (sourceAndValue != null) "ADA (${sourceAndValue.first})" else "TIDAK ADA"
        println("$name $key -> $status")
    }

    return sourceAndValue?.second
        ?.trim()
        ?.removeSurrounding("\"")
        ?.removeSurrounding("'")
        ?.takeIf { it.isNotBlank() }
}

// Release signing is read from environment variables (CI) or ~/.gradle/gradle.properties:
//   RELEASE_STORE_FILE, RELEASE_STORE_PASSWORD, RELEASE_KEY_ALIAS, RELEASE_KEY_PASSWORD
// Set all four or none. With none, the release APK is signed with the debug key, so it is
// always signed and installable, but Google Play will not accept it.
val signingKeys = listOf(
    "RELEASE_STORE_FILE",
    "RELEASE_STORE_PASSWORD",
    "RELEASE_KEY_ALIAS",
    "RELEASE_KEY_PASSWORD",
)


// 2. Tambahkan localProps ke dalam pengecekan signingKeys
val releaseSigning: Map<String, String> = signingKeys.mapNotNull { name ->
    getSecret(name, if (isReleaseBuild) "[SIGNING] " else null)?.let { name to it }
}.toMap()

if (isReleaseBuild) {
    check(releaseSigning.size == signingKeys.size) {
        "Incomplete release signing config. Missing: ${signingKeys - releaseSigning.keys}"
    }
}

android {
    namespace = "com.ehan.downloaders"
    // Compose 1.12.x (BOM 2026.09.00) requires compileSdk 37.
    // targetSdk stays at 36, so runtime behavior is unchanged.
    compileSdk = 37

    defaultConfig {
        applicationId = "com.ehan.downloaders"
        minSdk = 24
        targetSdk = 36
        versionCode = 1
        versionName = "1.0"

        val keyTikwmApikey = "TIKWM_API_KEY"
        val tikwmApiKey = getSecret(keyTikwmApikey, "[CONFIG]  ")
        // Wajib dibungkus \"...\" karena nilai ini ditulis langsung sebagai kode Java
        buildConfigField(
            "String",
            "TIKWM_API_KEY",
            "\"$tikwmApiKey\""
        )
    }

    signingConfigs {
        if (releaseSigning.size == signingKeys.size) {
            create("release") {
                storeFile = file(releaseSigning.getValue("RELEASE_STORE_FILE"))
                storePassword = releaseSigning.getValue("RELEASE_STORE_PASSWORD")
                keyAlias = releaseSigning.getValue("RELEASE_KEY_ALIAS")
                keyPassword = releaseSigning.getValue("RELEASE_KEY_PASSWORD")
            }
        }
    }

    buildTypes {
        debug {
            applicationIdSuffix = ".debug"
            versionNameSuffix = "-debug"
            // Mengubah nama aplikasi di launcher HP agar mudah dibedakan
            resValue("string", "app_name", "Downloaders (Debug)")
        }

        release {
            isMinifyEnabled = true
            isShrinkResources = true
            proguardFiles(
                getDefaultProguardFile("proguard-android-optimize.txt"),
                "proguard-rules.pro"
            )
            signingConfig = signingConfigs.findByName("release")
            resValue("string", "app_name", "Downloaders")
        }
    }

    buildFeatures {
        compose = true
        buildConfig = true
        resValues = true
    }

    testOptions {
        unitTests {
            // Robolectric needs the merged manifest and resources.
            isIncludeAndroidResources = true
        }
    }
}

roborazzi {
    // Screenshots are written here instead of build/outputs/roborazzi.
    // Recording on plain `testDebugUnitTest` is switched on in gradle.properties.
    outputDir.set(file("src/test/screenshots"))
}

tasks.withType<Test>().configureEach {
    // Gradle's default 512 MB test heap is tight for Robolectric + Compose.
    maxHeapSize = "2g"
}

dependencies {
    implementation(platform(libs.androidx.compose.bom))
    implementation(libs.androidx.activity.compose)
    implementation(libs.androidx.compose.material3)
    implementation(libs.androidx.compose.ui)
    implementation(libs.androidx.compose.ui.graphics)
    implementation(libs.androidx.compose.ui.tooling.preview)
    implementation(libs.androidx.navigation.compose)

    implementation(libs.androidx.datastore.preferences)

    implementation(libs.androidx.room.ktx)
    implementation(libs.androidx.room.runtime)
    implementation(libs.androidx.work.runtime.ktx)
    implementation(libs.coil.compose)
  implementation(libs.converter.moshi)
  implementation(libs.converter.gson)

  implementation(libs.kotlinx.coroutines.android)
  implementation(libs.kotlinx.coroutines.core)
  implementation(libs.logging.interceptor)
  implementation(libs.moshi.kotlin)
  implementation(libs.moshi.kotlin)
  implementation(libs.okhttp)
  // implementation(libs.play.services.location)
  implementation(libs.retrofit)

  // Jaringan: Ktor + kotlinx.serialization
  implementation(libs.io.ktor.client.core)
  implementation(libs.io.ktor.client.okhttp)
  implementation(libs.io.ktor.client.content.negotiation)
  implementation(libs.io.ktor.serialization.kotlinx.json)

  implementation(libs.kotlinx.serialization.json)

    // implementation(libs.androidx.compose.material.icons.core)
    // implementation(libs.androidx.compose.material.icons.extended)

    // implementation(libs.androidx.media3.ui)
    // implementation(libs.androidx.media3.ui.compose)
    // implementation(libs.androidx.media3.ui.compose.material3)
    // implementation(libs.androidx.media3.exoplayer)

    debugImplementation(libs.androidx.compose.ui.tooling)
    // Registers ComponentActivity in the manifest so Compose tests can launch it.
    debugImplementation(libs.androidx.compose.ui.test.manifest)

    testImplementation(platform(libs.androidx.compose.bom))
    testImplementation(libs.junit)
    testImplementation(libs.androidx.test.ext.junit)
    testImplementation(libs.androidx.compose.ui.test.junit4)
    testImplementation(libs.robolectric)
    testImplementation(libs.roborazzi)
    testImplementation(libs.roborazzi.compose)
    testImplementation(libs.roborazzi.junit.rule)
    "ksp"(libs.androidx.room.compiler)
  "ksp"(libs.moshi.kotlin.codegen)
}
