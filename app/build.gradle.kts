plugins {
    alias(libs.plugins.androidApplication)
    alias(libs.plugins.kotlinAndroid)
    alias(libs.plugins.kotlinCompose)
    alias(libs.plugins.kotlinSerialization)
    alias(libs.plugins.ksp)
    alias(libs.plugins.hiltAndroid)
}

fun urlProperty(name: String): String =
    "\"${project.findProperty(name) ?: error("Falta $name en gradle.properties")}\""

android {
    namespace = "com.carlosmonjaraz.fotosbx"
    compileSdk = 36

    defaultConfig {
        applicationId = "com.carlosmonjaraz.fotosbx"
        minSdk = 24
        targetSdk = 36
        versionCode = 1
        versionName = "1.0.0"
    }

    buildTypes {
        getByName("debug") {
            applicationIdSuffix = ".debug"
            buildConfigField("String", "BASE_URL", urlProperty("debugUrl"))
        }
        getByName("release") {
            isMinifyEnabled = false
            buildConfigField("String", "BASE_URL", urlProperty("releaseUrl"))
            proguardFiles(getDefaultProguardFile("proguard-android-optimize.txt"), "proguard-rules.pro")
        }
    }

    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_11
        targetCompatibility = JavaVersion.VERSION_11
    }

    buildFeatures {
        buildConfig = true
        compose = true
    }
}

kotlin {
    compilerOptions {
        jvmTarget.set(org.jetbrains.kotlin.gradle.dsl.JvmTarget.JVM_11)
    }
}

dependencies {
    implementation(libs.coreKtx)
    implementation(libs.lifecycleViewModelKtx)
    implementation(libs.activityCompose)
    implementation(platform(libs.composeBom))
    implementation(libs.composeUi)
    implementation(libs.composeMaterial3)
    implementation(libs.composeMaterialIconsCore)
    implementation(libs.composeUiToolingPreview)
    debugImplementation(libs.composeUiTooling)
    implementation(libs.lifecycleRuntimeCompose)
    implementation(libs.navigationCompose)
    implementation(libs.hiltNavigationCompose)
    implementation(libs.serializationCore)
    implementation(libs.immutableCollections)
    implementation(libs.coilCompose)
    implementation(libs.coilNetworkOkHttp)

    implementation(libs.hiltAndroid)
    ksp(libs.hiltCompiler)

    implementation(libs.retrofit)
    implementation(libs.converterGson)
    implementation(libs.loggingInterceptor)
    implementation(libs.coroutinesCore)

    testImplementation(libs.junit)
    testImplementation(libs.mockk)
    testImplementation(libs.turbine)
    testImplementation(libs.coroutinesTest)
    testImplementation(libs.mockWebServer)
}
