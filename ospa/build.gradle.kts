plugins {
    alias(libs.plugins.android.application)
    alias(libs.plugins.pikcn.licenses)
}

// `./gradlew :ospa:updateOpenSourceLicenses` regenerates the Open-source licenses page.
openSourceLicenses {
    title = "Defendroid by Pikcn"
    primaryColor = "#006C4C"
    primaryContainerColor = "#8CF8C7"
    primaryColorDark = "#6DDBAA"
    primaryContainerColorDark = "#005138"
}

android {
    namespace = "com.pikcn.defendroid"
    enableKotlin = false
    compileSdk {
        version = release(37) {
            minorApiLevel = 2
        }
    }
    buildToolsVersion = "37.0.0"

    defaultConfig {
        applicationId = "com.pikcn.defendroid"
        minSdk = 30
        targetSdk = 37
        versionCode = 7
        versionName = "1.6"
    }

    buildTypes {
        release {
            isMinifyEnabled = true
            isShrinkResources = true
            proguardFiles(
                getDefaultProguardFile("proguard-android-optimize.txt"),
                "proguard-rules.pro"
            )
        }
    }

    // Java 21, not 25: javac 25 warns on the dangling doc comment that opens AGP's generated
    // BuildConfig.java, and -Werror fails the build on it.
    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_21
        targetCompatibility = JavaVersion.VERSION_21
    }
    buildFeatures {
        viewBinding = true
        buildConfig = true
    }
    lint {
        checkAllWarnings = true
        checkTestSources = true
        warningsAsErrors = true
        warning += "WrongThreadInterprocedural"
    }
}

tasks.withType<JavaCompile>().configureEach {
    options.compilerArgs.addAll(listOf("-Xlint:all", "-Werror"))
}

dependencies {
    implementation(libs.androidx.activity)
    implementation(libs.androidx.annotation)
    implementation(libs.androidx.appcompat)
    implementation(libs.androidx.constraintlayout)
    implementation(libs.androidx.coordinatorlayout)
    implementation(libs.androidx.core)
    implementation(libs.androidx.drawerlayout)
    implementation(libs.androidx.fragment)
    implementation(libs.androidx.lifecycle.livedata)
    implementation(libs.androidx.lifecycle.runtime)
    implementation(libs.androidx.lifecycle.viewmodel)
    implementation(libs.androidx.navigation.fragment)
    implementation(libs.androidx.navigation.ui)
    implementation(libs.androidx.preference)
    implementation(libs.androidx.recyclerview)
    implementation(libs.material)
    androidTestImplementation(libs.androidx.test.espresso.core)
}
