plugins {
    alias(mihonx.plugins.android.library)
    alias(libs.plugins.kotlin.serialization)
}

android {
    namespace = "akari.core.media"
    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_21
        targetCompatibility = JavaVersion.VERSION_21
    }
}

dependencies {
    api(libs.kotlinx.serialization.json)
}
