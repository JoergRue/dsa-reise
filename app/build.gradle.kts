import java.util.Properties

// Kotlin wird vom Android-Gradle-Plugin (ab AGP 9) direkt unterstützt;
// ein separates Kotlin-Plugin ist nicht nötig.
plugins {
    alias(libs.plugins.android.application)
}

// Signing-Daten liegen nur lokal in keystore.properties (nicht im Repo), z. B.:
//   storeFile=../dsa_keystore
//   storePassword=…
//   keyAlias=ares
//   keyPassword=…
val keystoreProperties = Properties().apply {
    val file = rootProject.file("keystore.properties")
    if (file.exists()) file.inputStream().use { load(it) }
}

android {
    namespace = "dsa.suite.reise"
    compileSdk = 37

    defaultConfig {
        // Bisherige Paket-ID beibehalten, damit installierte Versionen aktualisiert werden.
        applicationId = "dsa.suite.reise"
        minSdk = 23
        targetSdk = 37
        versionCode = 10
        versionName = "1.2"
    }

    signingConfigs {
        if (keystoreProperties.isNotEmpty()) {
            create("release") {
                storeFile = rootProject.file(keystoreProperties.getProperty("storeFile"))
                storePassword = keystoreProperties.getProperty("storePassword")
                keyAlias = keystoreProperties.getProperty("keyAlias")
                keyPassword = keystoreProperties.getProperty("keyPassword")
            }
        }
    }

    buildTypes {
        release {
            isMinifyEnabled = true
            isShrinkResources = true
            proguardFiles(
                getDefaultProguardFile("proguard-android-optimize.txt"),
                "proguard-rules.pro",
            )
            signingConfigs.findByName("release")?.let { signingConfig = it }
        }
    }

    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_17
        targetCompatibility = JavaVersion.VERSION_17
    }

    packaging {
        resources {
            excludes += listOf("META-INF/notice.txt", "META-INF/license.txt", "META-INF/LICENSE", "META-INF/NOTICE")
        }
    }

    lint {
        lintConfig = file("lint.xml")
    }
}

dependencies {
    implementation(libs.androidx.fragment)
    implementation(libs.spring.android.rest.template)
    implementation(libs.spring.android.core)
    implementation(libs.jackson.databind)
    testImplementation(libs.junit)
}
