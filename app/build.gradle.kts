plugins {
    alias(libs.plugins.android.application)
    alias(libs.plugins.kotlin.compose)

    id("com.google.devtools.ksp")
}

android {
    namespace = "com.pothan.personalfinance"
    compileSdk {
        version = release(37)
    }

    defaultConfig {
        applicationId = "com.pothan.personalfinance"
        minSdk = 24
        targetSdk = 37
        versionCode = 1
        versionName = "1.0"

        testInstrumentationRunner =
            "androidx.test.runner.AndroidJUnitRunner"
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

    buildFeatures {
        compose = true
    }

    packaging {
        resources {
            excludes += "/META-INF/INDEX.LIST"
            excludes += "/META-INF/DEPENDENCIES"
        }
    }
}

    /*
     * =====================================================
     * PACKAGING OPTIONS
     * =====================================================
     *
     * Fixes duplicate META-INF/INDEX.LIST files
     * coming from Google authentication libraries.
     */

dependencies {

    /*
     * =====================================================
     * COMPOSE
     * =====================================================
     */

    implementation(
        platform(
            libs.androidx.compose.bom
        )
    )

    implementation(
        libs.androidx.activity.compose
    )

    implementation(
        libs.androidx.compose.material3
    )

    implementation(
        libs.androidx.compose.ui
    )

    implementation(
        libs.androidx.compose.ui.graphics
    )

    implementation(
        libs.androidx.compose.ui.tooling.preview
    )

    implementation(
        "androidx.compose.material:material-icons-extended"
    )

    /*
     * =====================================================
     * ANDROID CORE / LIFECYCLE
     * =====================================================
     */

    implementation(
        libs.androidx.core.ktx
    )

    implementation(
        libs.androidx.lifecycle.runtime.ktx
    )

    implementation(
        "androidx.lifecycle:lifecycle-viewmodel-compose:2.10.0"
    )

    implementation(
        "androidx.lifecycle:lifecycle-runtime-compose:2.10.0"
    )

    /*
     * =====================================================
     * SECURITY
     * =====================================================
     */

    implementation(
        "androidx.biometric:biometric:1.1.0"
    )

    /*
     * =====================================================
     * GOOGLE SIGN-IN / GOOGLE DRIVE
     * =====================================================
     */

    implementation(
        libs.googlePlayServicesAuth
    )

    implementation(
        libs.androidxCredentials
    )

    implementation(
        libs.androidxCredentialsPlayServicesAuth
    )

    implementation(
        "com.google.api-client:google-api-client-android:2.8.1"
    )

    implementation(
        "com.google.http-client:google-http-client-gson:1.46.3"
    )

    implementation(
        "com.google.apis:google-api-services-drive:v3-rev20251210-2.0.0"
    )

    implementation(
        "androidx.work:work-runtime-ktx:2.10.1"
    )

    implementation("androidx.datastore:datastore-preferences:1.1.7")
    /*
     * =====================================================
     * ROOM DATABASE
     * =====================================================
     */

    val roomVersion =
        "2.8.4"

    implementation(
        "androidx.room:room-runtime:$roomVersion"
    )

    implementation(
        "androidx.room:room-ktx:$roomVersion"
    )

    ksp(
        "androidx.room:room-compiler:$roomVersion"
    )

    /*
     * =====================================================
     * TESTING
     * =====================================================
     */

    testImplementation(
        libs.junit
    )

    androidTestImplementation(
        platform(
            libs.androidx.compose.bom
        )
    )

    androidTestImplementation(
        libs.androidx.compose.ui.test.junit4
    )

    androidTestImplementation(
        libs.androidx.espresso.core
    )

    androidTestImplementation(
        libs.androidx.junit
    )

    debugImplementation(
        libs.androidx.compose.ui.test.manifest
    )

    debugImplementation(
        libs.androidx.compose.ui.tooling
    )
}