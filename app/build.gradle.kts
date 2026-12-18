import org.gradle.api.publish.PublishingExtension
import org.gradle.api.publish.maven.MavenPublication

plugins {
    alias(libs.plugins.android.application)
    id("com.google.gms.google-services")
    `maven-publish`
}

android {
    namespace = "com.yeshwanth.wakewayai"

    compileSdk {
        version = release(37)
    }

    publishing {
        singleVariant("release") {
            withSourcesJar()
        }
    }

    defaultConfig {
        applicationId = "com.yeshwanth.wakewayai"
        minSdk = 26
        targetSdk = 37
        versionCode = 1
        versionName = "1.0"

        testInstrumentationRunner = "androidx.test.runner.AndroidJUnitRunner"
    }

    buildTypes {
        release {
            optimization {
                enable = false
            }
        }
    }

    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_11
        targetCompatibility = JavaVersion.VERSION_11
    }
}

dependencies {

    implementation(libs.activity.ktx)
    implementation(libs.appcompat)
    implementation(libs.constraintlayout)
    implementation(libs.material)

    // =========================================================
    // FIREBASE
    // =========================================================

    implementation(platform("com.google.firebase:firebase-bom:34.18.0"))
    implementation("com.google.firebase:firebase-auth")
    implementation("com.google.firebase:firebase-firestore")

    // =========================================================
    // GOOGLE SIGN-IN
    // =========================================================

    implementation("androidx.credentials:credentials:1.3.0")
    implementation("androidx.credentials:credentials-play-services-auth:1.3.0")
    implementation("com.google.android.libraries.identity.googleid:googleid:1.1.1")
    implementation("com.google.android.gms:play-services-auth:21.4.0")

    // =========================================================
    // LOCATION / GPS
    // =========================================================

    implementation("com.google.android.gms:play-services-location:21.3.0")

    // =========================================================
    // MAPLIBRE
    // =========================================================

    implementation("org.maplibre.gl:android-sdk:11.8.0")

    // =========================================================
    // NETWORK
    // =========================================================

    implementation("com.squareup.okhttp3:okhttp:4.12.0")

    // =========================================================
    // GOOGLE PLACES
    // =========================================================

    implementation("com.google.android.libraries.places:places:5.3.0")

    // =========================================================
    // TESTING
    // =========================================================

    testImplementation(libs.junit)
    androidTestImplementation(libs.espresso.core)
    androidTestImplementation(libs.ext.junit)
}

afterEvaluate {
    configure<PublishingExtension> {
        publications {
            create<MavenPublication>("release") {
                from(components["release"])
                groupId = "com.github.yeshwa23-programer"
                artifactId = "WakeWayAI"
                version = "1.0.0"
            }
        }
    }
}