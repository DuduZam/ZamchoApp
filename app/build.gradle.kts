plugins {
    alias(libs.plugins.android.application)
    alias(libs.plugins.kotlin.android)
    alias(libs.plugins.kotlin.compose)

    alias(libs.plugins.apollo)
    alias(libs.plugins.protobuf)

    alias(libs.plugins.kotlin.serialization)
}

android {
    namespace = "com.dutech.kioskoauthmanager"
    compileSdk {
        version = release(36)
    }

    defaultConfig {
        applicationId = "com.dutech.kioskoauthmanager"
        minSdk = 24
        targetSdk = 36
        versionCode = 2
        versionName = "1.1"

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
        sourceCompatibility = JavaVersion.VERSION_11
        targetCompatibility = JavaVersion.VERSION_11
    }
    kotlinOptions {
        jvmTarget = "11"
    }
    buildFeatures {
        compose = true
    }

}

// Configuración de Apollo GraphQL
apollo {
    // Nombre del servicio GraphQL (puedes tener múltiples servicios)
    service("kioskoapi") {
        // Ruta donde está tu archivo schema.graphqls
        // Lo colocaremos en: app/src/main/graphql/com/kioskoauth/manager/schema.graphqls
        schemaFile.set(file("src/main/graphql/schema.graphqls"))

        // Paquete donde se generarán las clases GraphQL
        packageName.set("com.dutech.kioskoauthmanager.data.remote.graphql")

        // Genera código Kotlin en lugar de Java
        generateKotlinModels.set(true)

        // Habilita la cache normalizada para Apollo
        codegenModels.set("responseBased")
    }
}

//Implementaciones Obligatorias
//implementation(libs.androidx.datastore)
//implementation(libs.protobuf.kotlin.lite)
//implementation(libs.protobuf.javalite) NO OLVIDAR ESTE
// Configuración de Protobuf
protobuf {
    // Configuración del compilador protoc
    protoc {
        // Versión del compilador protobuf
        artifact = "com.google.protobuf:protoc:${libs.versions.protobufKotlinLite.get()}"
    }

    // Genera código Kotlin y Java que son nesesarios.
    generateProtoTasks {
        all().forEach { task ->
            task.builtins {
                // Primero genera las clases Java base (necesarias para Kotlin)
                create("java") {
                    // Opción lite para clases Java optimizadas
                    option("lite") // NO OLVIDAR ESTE
                }
                // Luego genera las extensiones Kotlin sobre las clases Java
                create("kotlin") {
                    // Opción lite para código Kotlin optimizado
                    option("lite")
                }
            }
        }
    }
}

dependencies {
    // 🧱 Kotlin base
    implementation(libs.kotlin.stdlib)

    // 🧱 Core Android
    implementation(libs.androidx.core.ktx)

    // 🔄 Lifecycle y ViewModel
    implementation(libs.androidx.lifecycle.runtime.ktx)

    // 🎨 Jetpack Compose
    implementation(libs.androidx.activity.compose)
    implementation(platform(libs.androidx.compose.bom))
    implementation(libs.androidx.compose.ui)
    implementation(libs.androidx.compose.ui.graphics)
    implementation(libs.androidx.compose.ui.tooling.preview)
    implementation(libs.androidx.compose.material3)
    implementation(libs.androidx.lifecycle.viewmodel.compose)
    implementation(libs.androidx.lifecycle.runtime.compose)

    // ✈️ Navegacion
    implementation(libs.androidx.navigation.compose)

    // Iconos
    implementation(libs.androidx.compose.material.icons.extended)
    implementation(libs.androidx.compose.material)

    // 🔄 Coroutines
    implementation(libs.kotlinx.coroutines.core)
    implementation(libs.kotlinx.coroutines.android)

    // 💾 DataStore Proto
    implementation(libs.androidx.datastore)
    implementation(libs.protobuf.kotlin.lite)
    // Runtime de Protobuf (necesario para las clases generadas)
    implementation(libs.protobuf.javalite)

    // 🛰️ Apollo GraphQL
    implementation(libs.apollo.runtime)
    implementation(libs.apollo.cache)

    // OkHttp
    implementation(libs.okhttp.logging.interceptor)
    implementation(libs.androidx.ui)

    // Núcleo de Coil
    implementation(libs.coil)
    // Integración directa con Jetpack Compose (AsyncImage)
    implementation(libs.coil.compose)

    // Retrofit base
    implementation(libs.retrofit)
    // Retrofit Serialization
    implementation(libs.retrofit.serialization)

    // Kotlin Serialization
    implementation(libs.serialization.json)
    implementation(libs.androidx.compose.foundation)
    implementation(libs.androidx.compose.animation)


    // 🧪 Testing
    testImplementation(libs.junit)
    androidTestImplementation(libs.androidx.junit)
    androidTestImplementation(libs.androidx.espresso.core)
    androidTestImplementation(platform(libs.androidx.compose.bom))
    androidTestImplementation(libs.androidx.compose.ui.test.junit4)
    debugImplementation(libs.androidx.compose.ui.tooling)
    debugImplementation(libs.androidx.compose.ui.test.manifest)
}