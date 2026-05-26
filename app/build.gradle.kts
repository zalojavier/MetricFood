plugins {
    alias(libs.plugins.android.application)
    alias(libs.plugins.kotlin.compose)
}

android {
    namespace = "com.example.metricfood"
    compileSdk = 36 // Bajado a 34 para máxima compatibilidad nativa estable

    defaultConfig {
        applicationId = "com.example.metricfood"
        minSdk = 26
        targetSdk = 36
        versionCode = 1
        versionName = "1.0"

        testInstrumentationRunner = "androidx.test.runner.AndroidJUnitRunner"
    }

    buildTypes {
        release {
            isMinifyEnabled = false
            proguardFiles(
                getDefaultProguardFile("proguard-android-optimize.txt"),
                "proguard-rules.pro"
            )
        }
    }

    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_17
        targetCompatibility = JavaVersion.VERSION_17
    }

    buildFeatures {
        compose = true
    }
}

dependencies {
    // Componentes visuales y del sistema nativos de Google
    implementation(libs.androidx.core.ktx)
    implementation(libs.androidx.lifecycle.runtime.ktx)
    implementation(libs.androidx.activity.compose)
    implementation(platform(libs.androidx.compose.bom))
    implementation(libs.androidx.compose.ui)
    implementation(libs.androidx.compose.ui.graphics)
    implementation(libs.androidx.compose.ui.tooling.preview)
    implementation(libs.androidx.compose.material3)

    // Herramientas de Testing estándar
    testImplementation(libs.junit)
    androidTestImplementation(libs.androidx.junit)
    androidTestImplementation(libs.androidx.espresso.core)
    androidTestImplementation(platform(libs.androidx.compose.bom))
    androidTestImplementation(libs.androidx.compose.ui.test.junit4)
    debugImplementation(libs.androidx.compose.ui.tooling)
    debugImplementation(libs.androidx.compose.ui.test.manifest)
    dependencies {
        // ... tus librerías de Compose anteriores ...

        // Motor de mapas de código abierto (Osmdroid)
        implementation("org.osmdroid:osmdroid-android:6.1.18")

        // Proveedor oficial de ubicación y GPS de Android
        implementation("com.google.android.gms:play-services-location:21.2.0")

        // Librerías oficiales de Supabase (Base de datos y Autenticación)
        implementation("io.github.jan-tennert.supabase:postgrest-kt:2.1.3")
        implementation("io.github.jan-tennert.supabase:gotrue-kt:2.1.3")

        // Motor de red (Ktor y OkHttp) necesario para que Supabase se conecte a internet
        implementation("io.ktor:ktor-client-okhttp:2.3.8")
    }
}