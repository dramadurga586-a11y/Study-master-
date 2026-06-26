// Top-level build file where you can add configuration options common to all sub-projects/modules.
plugins {
  alias(libs.plugins.android.application) apply false
  alias(libs.plugins.kotlin.compose) apply false
  alias(libs.plugins.google.devtools.ksp) apply false
  alias(libs.plugins.roborazzi) apply false
  alias(libs.plugins.secrets) apply false
}

tasks.register<Copy>("copyApkDest1") {
    dependsOn(":app:assembleDebug")
    from("app/build/outputs/apk/debug/app-debug.apk")
    into(".build-outputs")
    val rootPath = rootDir.absolutePath
    doLast {
        val destFile = java.io.File(rootPath, ".build-outputs/app-debug.apk")
        println("COPY_DEST1_STATUS: success, size = ${destFile.length()} bytes")
    }
}

tasks.register<Copy>("copyApkDest2") {
    dependsOn(":app:assembleDebug")
    from("app/build/outputs/apk/debug/app-debug.apk")
    into("APK_DOWNLOAD")
    val rootPath = rootDir.absolutePath
    doLast {
        val destFile = java.io.File(rootPath, "APK_DOWNLOAD/app-debug.apk")
        println("COPY_DEST2_STATUS: success, size = ${destFile.length()} bytes")
    }
}
