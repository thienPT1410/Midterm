// File: build.gradle.kts (Project: ProductManager)
plugins {
    id("com.android.application") version "8.2.2" apply false
    id("com.android.library") version "8.2.2" apply false

    // SỬA LẠI DÒNG NÀY (Dùng bản 1.9.0 để khớp với Compose 1.5.1)
    id("org.jetbrains.kotlin.android") version "1.9.0" apply false

    id("com.google.gms.google-services") version "4.4.0" apply false
}