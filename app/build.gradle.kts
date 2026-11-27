plugins {
    alias(libs.plugins.android.application)
    alias(libs.plugins.kotlin.compose)
    alias(libs.plugins.kotlin.serialization)
    alias(libs.plugins.google.dagger.hilt)
    alias(libs.plugins.google.ksp)
}

android {
    namespace = "com.miniapp"
    compileSdk = 37

    defaultConfig {
        applicationId = "com.miniapp"

        minSdk = 24
        targetSdk = 37

        versionCode = 1
        versionName = "1.0"
    }

    buildFeatures {
        compose = true
    }
}

dependencies {
    implementation(libs.androidx.core.ktx)
    implementation(libs.androidx.lifecycle.runtime.ktx)
    implementation(libs.androidx.activity.compose)
    implementation(platform(libs.androidx.compose.bom))
    implementation(libs.androidx.compose.ui)
    implementation(libs.androidx.compose.ui.tooling.preview)
    implementation(libs.androidx.compose.material3)
    implementation(libs.androidx.compose.foundation)
    implementation(libs.androidx.material3)
    androidTestImplementation(platform(libs.androidx.compose.bom))
    debugImplementation(libs.androidx.compose.ui.tooling)

    //kotlin serialization
    implementation(libs.org.jetbrains.kotlinx.serialization.json)

    //ktor client
    implementation(libs.bundles.ktor)

    //coroutines
    implementation(libs.org.jetbrains.kotlinx.coroutines)

    //hilt
    implementation(libs.com.google.dagger.hilt)
    implementation(libs.androidx.hilt.lifecycle)
    ksp(libs.com.google.dagger.hilt.compiller)

    //timber
    implementation(libs.timber)

    //navigation
    implementation(libs.androidx.navigation3.runtime)
    implementation(libs.androidx.navigation3.ui)
    implementation(libs.androidx.navigation3.viewmodel)

    //icons
    implementation(libs.androidx.material.icons.extended)

}
