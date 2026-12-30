import org.jetbrains.kotlin.gradle.dsl.JvmTarget

plugins {
    id("com.android.application")
    id("org.jetbrains.kotlin.android")
    id("org.jetbrains.kotlin.plugin.compose")
}

android {
    namespace = "com.petegym.companion"
    compileSdk = 36
    buildToolsVersion = "36.0.0"

    defaultConfig {
        applicationId = "com.petegym.companion"
        minSdk = 26
        targetSdk = 36
        versionCode = 18
        versionName = "0.7.7-recents-icon"
        testInstrumentationRunner = "androidx.test.runner.AndroidJUnitRunner"
    }

    buildFeatures {
        compose = true
    }

    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_17
        targetCompatibility = JavaVersion.VERSION_17
    }
}

kotlin {
    compilerOptions.jvmTarget.set(JvmTarget.JVM_17)
}

// OEM Recents can consume the package bitmap instead of the launcher's adaptive icon.
// Fail before packaging if vector edits leave any density-specific package artwork stale.
val verifyPackageIcons by tasks.registering(Exec::class) {
    workingDir(rootProject.file(".."))
    commandLine(javaToolchains.launcherFor {
        languageVersion.set(JavaLanguageVersion.of(21))
    }.get().executablePath.asFile.absolutePath,
        "-Djava.awt.headless=true", rootProject.file("../scripts/RenderGymIcon.java").absolutePath, "--check")
}
tasks.named("preBuild") { dependsOn(verifyPackageIcons) }

dependencies {
    implementation("com.nimbusds:nimbus-jose-jwt:10.10")
    implementation("org.jetbrains.kotlinx:kotlinx-serialization-json:1.9.0")
    implementation(project(":core"))
    implementation(platform("androidx.compose:compose-bom:2025.11.01"))
    implementation("androidx.activity:activity-compose:1.11.0")
    implementation("androidx.compose.ui:ui")
    implementation("androidx.compose.foundation:foundation")
    implementation("androidx.compose.material3:material3")

    androidTestImplementation(platform("androidx.compose:compose-bom:2025.11.01"))
    androidTestImplementation("androidx.compose.ui:ui-test-junit4")
    androidTestImplementation("androidx.test.ext:junit:1.3.0")
    androidTestImplementation("androidx.test:runner:1.7.0")
    // Espresso 3.7 replaces removed InputManager reflection on newer Android releases.
    androidTestImplementation("androidx.test.espresso:espresso-core:3.7.0")
    debugImplementation("androidx.compose.ui:ui-test-manifest")
}
