import java.time.Instant
import java.time.ZoneId
import java.time.ZonedDateTime
import java.time.format.DateTimeFormatter

plugins {
    alias(libs.plugins.android.application)
    alias(libs.plugins.kotlin.compose)
}

fun computeVersionName(): String {
    val tagProp = providers.gradleProperty("releaseTag").orNull?.takeIf { it.isNotBlank() }
    val envRefType = System.getenv("GITHUB_REF_TYPE")
    val envRefName = System.getenv("GITHUB_REF_NAME")?.takeIf { it.isNotBlank() }
    val tag = tagProp ?: if (envRefType == "tag") envRefName else null

    if (tag != null) {
        val regex = Regex("""^v?(\d+\.\d+\.\d+(?:-[0-9A-Za-z.-]+)?)$""")
        val match = regex.matchEntire(tag)
            ?: throw GradleException("Invalid release tag format: '$tag'. Expected v?X.Y.Z[-suffix].")
        return match.groupValues[1]
    }
    return ZonedDateTime.now(ZoneId.of("UTC+8"))
        .format(DateTimeFormatter.ofPattern("yyyy.MM.dd.HH.mm.ss"))
}

fun computeVersionCode(): Int = (Instant.now().epochSecond / 60L).toInt()

android {
    namespace = "org.anjisuan608.scene"
    compileSdk {
        version = release(37)
    }

    defaultConfig {
        applicationId = "org.anjisuan608.scene"
        minSdk = 26
        targetSdk = 37
        versionCode = computeVersionCode()
        versionName = computeVersionName()

        testInstrumentationRunner = "androidx.test.runner.AndroidJUnitRunner"

        val abiFiltersProp = providers.gradleProperty("abiFilters").orNull
        if (!abiFiltersProp.isNullOrBlank()) {
            ndk {
                abiFilters.addAll(abiFiltersProp.split(",").map { it.trim() }.filter { it.isNotEmpty() })
            }
        }
    }

    val keystorePath = System.getenv("SIGNING_KEYSTORE_PATH")
    val keystorePassword = System.getenv("SIGNING_KEYSTORE_PASSWORD")
    val keyAliasEnv = System.getenv("SIGNING_KEY_ALIAS")
    val keyPasswordEnv = System.getenv("SIGNING_KEY_PASSWORD")
    val hasReleaseSigning = !keystorePath.isNullOrBlank() &&
        !keystorePassword.isNullOrBlank() &&
        !keyAliasEnv.isNullOrBlank() &&
        !keyPasswordEnv.isNullOrBlank() &&
        file(keystorePath).exists()

    signingConfigs {
        if (hasReleaseSigning) {
            create("release") {
                storeFile = file(keystorePath!!)
                storePassword = keystorePassword
                keyAlias = keyAliasEnv
                keyPassword = keyPasswordEnv
            }
        }
    }

    buildTypes {
        release {
            signingConfig = if (hasReleaseSigning) {
                signingConfigs.getByName("release")
            } else {
                signingConfigs.getByName("debug")
            }
            optimization {
                enable = true
                packageScope = setOf("androidx.**", "kotlin.**", "kotlinx.**")
            }
        }
    }
    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_11
        targetCompatibility = JavaVersion.VERSION_11
    }
    buildFeatures {
        compose = true
        aidl = true
        buildConfig = true
    }
}

dependencies {
    implementation(platform(libs.androidx.compose.bom))
    implementation(libs.androidx.activity.compose)
    implementation(libs.androidx.compose.material3)
    implementation(libs.androidx.compose.material.icons.extended)
    implementation(libs.androidx.compose.ui)
    implementation(libs.androidx.compose.ui.graphics)
    implementation(libs.androidx.compose.ui.tooling.preview)
    implementation(libs.androidx.core.ktx)
    implementation(libs.androidx.appcompat)
    implementation(libs.androidx.lifecycle.runtime.ktx)
    implementation(libs.shizuku.api)
    implementation(libs.shizuku.provider)
    testImplementation(libs.junit)
    androidTestImplementation(platform(libs.androidx.compose.bom))
    androidTestImplementation(libs.androidx.compose.ui.test.junit4)
    androidTestImplementation(libs.androidx.espresso.core)
    androidTestImplementation(libs.androidx.junit)
    debugImplementation(libs.androidx.compose.ui.test.manifest)
    debugImplementation(libs.androidx.compose.ui.tooling)
}