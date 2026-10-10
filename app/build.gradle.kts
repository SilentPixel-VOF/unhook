plugins {
    alias(libs.plugins.android.application)
    alias(libs.plugins.kotlin.compose)
    alias(libs.plugins.kotlin.serialization)
    alias(libs.plugins.ksp)
}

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
    // it will not install over the last one. Without the properties (CI, another clone) the
    // release build is simply left unsigned.
    val releaseStoreFile = providers.gradleProperty("unhook.signing.storeFile").orNull
    val releaseSigning = releaseStoreFile?.let {
        signingConfigs.create("release") {
            storeFile = file(it)
            storePassword = providers.gradleProperty("unhook.signing.storePassword").get()
            keyAlias = providers.gradleProperty("unhook.signing.keyAlias").get()
            keyPassword = providers.gradleProperty("unhook.signing.keyPassword").get()
        }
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
