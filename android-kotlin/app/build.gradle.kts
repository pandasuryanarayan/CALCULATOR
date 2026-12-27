plugins {
    id("com.android.application")
    id("org.jetbrains.kotlin.android")
}

android {
    namespace = "com.suryanarayan.calculator.kotlin"
    compileSdk = 34

    defaultConfig {
        applicationId = "com.suryanarayan.calculator.kotlin"
        minSdk = 24
        targetSdk = 34
        versionCode = 10
        versionName = "0.7.2"
    }

    dependenciesInfo {
        includeInApk = false
        includeInBundle = false
    }

    packaging {
        resources {
            excludes += setOf(
                "META-INF/*.version",
                "META-INF/com/android/build/gradle/app-metadata.properties",
                "META-INF/kotlin-project-structure-metadata.json",
                "DebugProbesKt.bin"
            )
        }
    }

    buildTypes {
        release {
            // Full Android shrinking: R8 code shrink + obfuscate, resource shrink,
            // PNG crunching, and VCS metadata stripping.
            isMinifyEnabled = true
            isShrinkResources = true
            isCrunchPngs = true
            vcsInfo {
                include = false
            }
            proguardFiles(
                getDefaultProguardFile("proguard-android-optimize.txt"),
                "proguard-rules.pro"
            )
        }
    }

    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_17
        targetCompatibility = JavaVersion.VERSION_17
    }

    kotlinOptions {
        jvmTarget = "17"
    }
}

dependencies {
    testImplementation("junit:junit:4.13.2")
    // android.jar only ships stubs for org.json, which throw in JVM unit tests;
    // this gives the tests a real implementation (test classpath only).
    testImplementation("org.json:json:20240303")
}
