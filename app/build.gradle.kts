plugins {
    alias(libs.plugins.android.application)
    alias(libs.plugins.kotlin.compose)
    alias(libs.plugins.kotlin.serialization)
    alias(libs.plugins.ksp)
}

val releaseStoreFile = providers.gradleProperty("unhook.signing.storeFile").orNull
val releaseStorePassword = providers.gradleProperty("unhook.signing.storePassword").orNull
val releaseKeyAlias = providers.gradleProperty("unhook.signing.keyAlias").orNull
val releaseKeyPassword = providers.gradleProperty("unhook.signing.keyPassword").orNull
val hasReleaseSigning =
    !releaseStoreFile.isNullOrBlank() &&
        !releaseStorePassword.isNullOrBlank() &&
        !releaseKeyAlias.isNullOrBlank() &&
        !releaseKeyPassword.isNullOrBlank()

android {
    namespace = "net.silentpixel.unhook"
    compileSdk = 37

    defaultConfig {
        applicationId = "net.silentpixel.unhook"
        // Android 8.0. Below Android 11 every installed app is visible without QUERY_ALL_PACKAGES,
        // so older phones need no extra path in the scan.
        minSdk = 26
        targetSdk = 37
        versionCode = 2
        versionName = "0.1.0"
    }

    // The release key and its passwords live outside the repository, in the Gradle user home's
    // gradle.properties (docs/release-signing.md). Every update must be signed with the same key or
    // it will not install over the last one. Without the properties (CI, F-Droid reproducible
    // builds, another clone) assembleRelease is left unsigned, while bundleRelease fails below so
    // an unsigned Play bundle cannot be built by mistake.
    val releaseSigning =
        if (hasReleaseSigning) {
            signingConfigs.create("release") {
                storeFile = file(releaseStoreFile!!)
                storePassword = releaseStorePassword
                keyAlias = releaseKeyAlias
                keyPassword = releaseKeyPassword
            }
        } else {
            null
        }

    buildTypes {
        release {
            signingConfig = releaseSigning
            isMinifyEnabled = true
            isShrinkResources = true
            proguardFiles(
                getDefaultProguardFile("proguard-android-optimize.txt"),
                "proguard-rules.pro",
            )
        }
    }

    // AGP otherwise puts the dependency list, encrypted with a key only Google holds, into the APK
    // signing block. Nobody can check what it says, F-Droid's scanner rejects it, and its random
    // encryption made two builds of the same commit differ (docs/reproducible-builds.md).
    dependenciesInfo {
        includeInApk = false
        includeInBundle = false
    }

    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_17
        targetCompatibility = JavaVersion.VERSION_17
    }

    // Lint is a gate (hook and CI): a warning fails the build, so none pile up unread.
    lint {
        warningsAsErrors = true
        abortOnError = true
        // These report that a newer library exists. That is not a defect in this code, and as
        // errors they would turn every upstream release into a red build; versions are bumped on
        // purpose (gradle/libs.versions.toml).
        disable += setOf("GradleDependency", "AndroidGradlePluginVersion", "NewerVersionAvailable")
    }

    buildFeatures {
        compose = true
    }
}

// The unit tests read the bundled data files (Google's certificates, the Exodus trackers) straight
// from src/main/assets, which Gradle cannot see on its own: without this, a changed data file
// reused old test results and a broken one passed (seen 2026-09-30).
tasks.withType<Test>().configureEach {
    inputs
        .dir("src/main/assets")
        .withPropertyName("bundledData")
        .withPathSensitivity(PathSensitivity.RELATIVE)
}

// Room writes the database schema here, so a later version can be checked against this one.
ksp { arg("room.schemaLocation", "$projectDir/schemas") }

dependencies {
    implementation(libs.androidx.activity.compose)
    implementation(libs.androidx.startup.runtime)
    implementation(libs.androidx.core.ktx)
    implementation(libs.androidx.lifecycle.viewmodel.compose)
    implementation(libs.kotlinx.serialization.json)
    implementation(libs.kotlinx.coroutines.android)
    implementation(libs.androidx.room.runtime)
    ksp(libs.androidx.room.compiler)
    implementation(platform(libs.androidx.compose.bom))
    implementation(libs.androidx.compose.ui)
    implementation(libs.androidx.compose.material3)
    implementation(libs.androidx.compose.ui.tooling.preview)
    debugImplementation(libs.androidx.compose.ui.tooling)

    testImplementation(libs.junit)
    testImplementation(libs.kotlinx.coroutines.test)
}

// On packageReleaseBundle too: bundleRelease itself runs last, when the unsigned file already
// exists.
tasks
    .matching { it.name == "packageReleaseBundle" || it.name == "bundleRelease" }
    .configureEach {
        doFirst {
            check(hasReleaseSigning) {
                "Release bundle requires unhook.signing.storeFile, unhook.signing.storePassword, unhook.signing.keyAlias and unhook.signing.keyPassword in Gradle user home gradle.properties (see docs/release-signing.md)."
            }
        }
    }
