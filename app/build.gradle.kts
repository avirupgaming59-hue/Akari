plugins {
    alias(libs.plugins.android.application)
    alias(libs.plugins.kotlin.compose)
    alias(libs.plugins.kotlin.serialization)
    alias(libs.plugins.ksp)
    alias(libs.plugins.metro)
    alias(libs.plugins.apollo)
    alias(libs.plugins.aboutLibraries)
}

if (file("google-services.json").isFile) {
    pluginManager.apply(libs.plugins.google.services.get().pluginId)
}

android {
    namespace = "eu.kanade.tachiyomi"
    compileSdk = 36

    defaultConfig {
        applicationId = "com.aistudio.akari.m8x3qr"
        minSdk = 30
        targetSdk = 36
        versionCode = 39
        versionName = "0.21.3"

        testInstrumentationRunner = "androidx.test.runner.AndroidJUnitRunner"
    }

    buildTypes {
        release {
            isMinifyEnabled = false
            proguardFiles(
                getDefaultProguardFile("proguard-android-optimize.txt"),
                "proguard-rules.pro",
            )
        }
    }

    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_21
        targetCompatibility = JavaVersion.VERSION_21
    }

    buildFeatures {
        compose = true
        buildConfig = true
    }

    testOptions {
        unitTests {
            isIncludeAndroidResources = true
        }
    }
}

dependencies {
    implementation(project(":core:common"))
    implementation(project(":core:media-contract"))
    implementation(project(":core:database"))
    implementation(project(":core:designsystem"))

    implementation(project(":feature:ai-core"))
    implementation(project(":feature:ai-workspace"))
    implementation(project(":feature:web-intelligence"))
    implementation(project(":feature:extension-builder"))
    implementation(project(":feature:manga-ocr"))
    implementation(project(":feature:readers"))
    implementation(project(":feature:cloud-backup"))

    implementation(libs.androidx.core.ktx)
    implementation(libs.androidx.appcompat)
    implementation(libs.androidx.activity.compose)
    implementation(libs.androidx.core.splashscreen)
    implementation(libs.androidx.lifecycle.runtime.ktx)
    implementation(libs.androidx.lifecycle.runtime.compose)
    implementation(libs.androidx.lifecycle.viewmodel.compose)
    implementation(libs.androidx.navigation.compose)
    implementation(libs.androidx.compose.material3.adaptive.navigation.suite)
    implementation(libs.androidx.biometric)
    implementation(libs.androidx.work.runtime.ktx)

    implementation(libs.coil.compose)
    implementation(libs.coil.network.okhttp)

    implementation(platform(libs.firebase.bom))
    implementation(libs.firebase.ai)
    implementation(libs.firebase.appcheck.debug)
    implementation(libs.firebase.appcheck.recaptcha)

    implementation(project(":i18n"))
    implementation(project(":icons:custom-material-symbols"))
    implementation(project(":icons:material-symbols"))
    implementation(project(":icons:simple-icons"))
    implementation(project(":core:archive"))
    implementation(project(":core:metro"))
    implementation(project(":core:navigation"))
    implementation(project(":core-metadata"))
    implementation(project(":source-api"))
    implementation(project(":source-local"))
    implementation(project(":data"))
    implementation(project(":domain"))
    implementation(project(":presentation-core"))
    implementation(project(":presentation-widget"))
    implementation(project(":telemetry"))

    // Mihon foundation dependencies used by existing app sources.
    implementation(libs.androidx.compose.foundation)
    implementation(libs.androidx.compose.material3)
    implementation(libs.androidx.compose.animation)
    implementation(libs.androidx.compose.animationGraphics)
    debugImplementation(libs.androidx.compose.uiTooling)
    implementation(libs.androidx.compose.uiToolingPreview)
    implementation(libs.androidx.compose.uiUtil)
    implementation(libs.androidx.navigationEvent)
    implementation(libs.androidx.interpolator)
    implementation(libs.androidx.paging.runtime)
    implementation(libs.androidx.paging.compose)
    implementation(libs.kotlin.reflect)
    implementation(libs.bundles.kotlinx.coroutines)
    implementation(libs.kotlinx.datetime)
    implementation(libs.androidx.annotation)
    implementation(libs.androidx.appCompat)
    implementation(libs.androidx.constraintLayout)
    implementation(libs.androidx.core)
    implementation(libs.androidx.recyclerView)
    implementation(libs.androidx.viewPager)
    implementation(libs.androidx.profileInstaller)
    implementation(libs.bundles.androidx.lifecycle)
    implementation(libs.bundles.androidx.navigation3)
    implementation(libs.androidx.work)
    implementation(libs.rxJava)
    implementation(libs.bundles.okhttp)
    implementation(libs.okio)
    implementation(libs.conscrypt)
    implementation(libs.bundles.serialization)
    implementation(libs.unifile)
    implementation(libs.androidx.preference)
    implementation(libs.injekt)
    implementation(libs.metro.runtime)
    implementation(libs.metrox.viewmodel)
    implementation(libs.metrox.viewmodel.compose)
    implementation(libs.bundles.coil)
    implementation(libs.subsamplingScaleImageView) { exclude(module = "image-decoder") }
    implementation(libs.image.decoder)
    implementation(libs.webgpuviewer)
    implementation(libs.material)
    implementation(libs.photoView)
    implementation(libs.directionalViewPager) { exclude(group = "androidx.viewpager", module = "viewpager") }
    implementation(libs.composeRichEditor)
    implementation(libs.aboutLibraries.compose)
    implementation(libs.composeMaterialMotion)
    implementation(libs.swipe)
    implementation(libs.composeWebview)
    implementation(libs.composeGrid)
    implementation(libs.reorderable)
    implementation(libs.bundles.markdown)
    implementation(libs.materialKolor)
    implementation(libs.logcat)
    implementation(libs.bundles.shizuku)
    implementation(libs.stringSimilarity)
    implementation(libs.apollo)
    implementation(libs.apollo.adapters)
    implementation(libs.leakCanary.plumber)
    testImplementation(libs.bundles.test)
    testRuntimeOnly(libs.junit.platform.launcher)

    testImplementation(libs.junit)
    testImplementation(libs.robolectric)
    testImplementation(libs.androidx.test.core)
    testImplementation(libs.androidx.test.ext.junit)
    testImplementation(libs.kotlinx.coroutines.test)
}

apollo {
    val schemaBasePath = "src/main/graphql/mihon/graphql"
    service("anilist") {
        packageName.set("mihon.graphql.anilist")
        val srcDir = "$schemaBasePath/anilist"
        srcDir(file(srcDir))
        introspection {
            endpointUrl.set("https://graphql.anilist.co")
            schemaFile.set(file("$srcDir/anilist.graphqls"))
        }
        mapScalarToKotlinString("CountryCode")
    }
    service("kitsu") {
        packageName.set("mihon.graphql.kitsu")
        val srcDir = "$schemaBasePath/kitsu"
        srcDir(file(srcDir))
        introspection {
            headers.put("User-Agent", "Akari v${android.defaultConfig.versionName} (${android.defaultConfig.applicationId})")
            endpointUrl.set("https://kitsu.app/api/graphql")
            schemaFile.set(file("$srcDir/kitsu.graphqls"))
        }
        mapScalarToKotlinString("Date")
        mapScalar("ISO8601DateTime", "kotlin.time.Instant", "com.apollographql.adapter.core.KotlinInstantAdapter")
        mapScalar("Map", "kotlin.collections.Map<String, Any?>", "mihon.graphql.kitsu.adapter.KitsuMapAdapter")
    }
    service("shikimori") {
        packageName.set("mihon.graphql.shikimori")
        val srcDir = "$schemaBasePath/shikimori"
        srcDir(file(srcDir))
        introspection {
            endpointUrl.set("https://shikimori.io/api/graphql")
            schemaFile.set(file("$srcDir/shikimori.graphqls"))
        }
        mapScalarToKotlinString("ISO8601Date")
    }
    service("suwayomi") {
        packageName.set("mihon.graphql.suwayomi")
        val srcDir = "$schemaBasePath/suwayomi"
        srcDir(file(srcDir))
        introspection {
            endpointUrl.set("http://localhost:4567/api/graphql")
            schemaFile.set(file("$srcDir/suwayomi.graphqls"))
        }
    }
}
