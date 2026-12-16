// Top-level build file where you can add configuration options common to all subprojects/modules.
buildscript {
    dependencies {
        // AGP applies its bundled KGP 2.2.10, which calls the deprecated Configuration.setVisible.
        classpath(libs.kotlin.gradle.plugin)
    }
}

plugins {
    alias(libs.plugins.android.application) apply false
    alias(libs.plugins.pikcn.licenses) apply false
    alias(libs.plugins.dependency.check)
    id("org.sonarqube") version "7.6.0.18749"
}

val nvdApiKey = providers.environmentVariable("NVD_API_KEY")

dependencyCheck {
    autoUpdate.set(true)
    skipTestGroups.set(false)
    format.set("ALL")

    // A CI variable that exists but is blank must not be passed on as an empty key.
    if (nvdApiKey.isPresent && nvdApiKey.get().isNotBlank()) {
        nvd.apiKey.set(nvdApiKey.get())
    }
}
