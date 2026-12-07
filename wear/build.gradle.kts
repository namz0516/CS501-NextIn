import java.io.File
import java.net.URI

plugins {
    id("com.android.application")
    id("org.jetbrains.kotlin.android")
    id("org.jetbrains.kotlin.plugin.compose")
}

android {
    namespace = "com.example.nextin.wear"
    compileSdk = 35
    defaultConfig {
        applicationId = "com.example.nextin"
        minSdk = 30
        targetSdk = 35
        versionCode = 1
        versionName = "1.0"
    }
    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_17
        targetCompatibility = JavaVersion.VERSION_17
    }
    kotlinOptions { jvmTarget = "17" }
    buildFeatures { compose = true }
}

dependencies {
    implementation(platform("androidx.compose:compose-bom:2025.04.01"))
    implementation("androidx.activity:activity-compose:1.10.1")
    implementation("androidx.wear.compose:compose-material3:1.5.1")
    implementation("androidx.wear.compose:compose-foundation:1.5.1")
    implementation("com.google.android.gms:play-services-wearable:19.0.0")
}

// Fetch the official OFL-licensed Rubik variable font once, then reuse it.
val rubikResources = layout.buildDirectory.dir("generated/rubik/res")
val prepareRubikFont by tasks.registering {
    val output = rubikResources.map { it.file("font/rubik.ttf") }
    outputs.file(output)
    doLast {
        val target = output.get().asFile
        target.parentFile.mkdirs()
        val local = rootProject.file("fonts/Rubik.ttf")
        val temporary = File(target.parentFile, "rubik.tmp")
        if (local.isFile) local.copyTo(temporary, overwrite = true)
        else {
            val connection = URI("https://raw.githubusercontent.com/google/fonts/main/ofl/rubik/Rubik%5Bwght%5D.ttf").toURL().openConnection()
            connection.connectTimeout = 15000
            connection.readTimeout = 30000
            connection.getInputStream().use { input -> temporary.outputStream().use { input.copyTo(it) } }
        }
        require(temporary.length() > 10000) { "Rubik font download incomplete" }
        temporary.copyTo(target, overwrite = true)
        temporary.delete()
    }
}
android.sourceSets.getByName("main").res.srcDir(rubikResources.get().asFile)
tasks.named("preBuild").configure { dependsOn(prepareRubikFont) }
