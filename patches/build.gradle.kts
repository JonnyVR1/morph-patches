import java.util.zip.ZipEntry
import java.util.zip.ZipFile
import java.util.zip.ZipOutputStream

group = "app.tantan"

patches {
    about {
        name = "Morph Patches"
        description = "Custom Morphe patches for multiple apps"
        source = "git@github.com:JonnyVR1/morph-patches.git"
        author = "JonnyVR1"
        contact = "na"
        website = "https://github.com/JonnyVR1/morph-patches"
        license = "GPLv3"
    }
}

kotlin {
    compilerOptions {
        jvmTarget.set(org.jetbrains.kotlin.gradle.dsl.JvmTarget.JVM_17)
    }
}

java {
    sourceCompatibility = JavaVersion.VERSION_17
    targetCompatibility = JavaVersion.VERSION_17
}

// Separate configuration so gson is available at runtime for the
// generatePatchesList task but never bundled into the APK.
val patchListGeneratorClasspath: Configuration by configurations.creating

dependencies {
    compileOnly(libs.gson)
    compileOnly("com.google.android:android:4.1.1.4")
    patchListGeneratorClasspath(libs.gson)
    implementation("org.bouncycastle:bcpkix-jdk18on:1.78.1")
    implementation("org.jetbrains.kotlinx:kotlinx-coroutines-core:1.10.2")
    implementation("com.google.guava:guava:33.6.0-jre")
    testImplementation(kotlin("test"))
}

tasks {
    register<JavaExec>("extractApkSignature") {
        description = "Extract APK signature hash"
        classpath = sourceSets["main"].runtimeClasspath
        mainClass.set("util.ExtractApkSignatureKt")
        
        // Use command line argument if provided, otherwise default to tantan-7.5.9-universal.apk
        val apkPath = if (project.hasProperty("apkPath")) {
            project.property("apkPath") as String
        } else {
            rootProject.file("tantan-7.5.9-universal.apk").absolutePath
        }
        args = listOf(apkPath)
    }

    register<JavaExec>("mergeSplits") {
        description = "Merge a split-APK bundle (base + split_config.*.apk) into one standalone APK"
        classpath = sourceSets["main"].runtimeClasspath
        mainClass.set("util.MergeSplitsKt")

        val mergeIn = project.property("mergeIn") as String
        val mergeOut = project.property("mergeOut") as String
        args = listOf(mergeIn, mergeOut)
    }

    register<JavaExec>("generatePatchesList") {
        description = "Build patch with patch list"

        dependsOn(build)

        classpath = sourceSets["main"].runtimeClasspath + patchListGeneratorClasspath
        mainClass.set("util.PatchListGeneratorKt")
    }

    // Repack the .mpp to include patches-list.json at the root.
    // The Morphe Manager app reads patches-list.json from inside the .mpp
    // to discover available patches. Without this step, the app shows 0 patches.
    register("repackMppWithPatchList") {
        description = "Add patches-list.json into the .mpp bundle for Morphe Manager discovery"
        dependsOn("buildAndroid", "generatePatchesList")

        doLast {
            val mppFile = file("build/libs/patches-${project.version}.mpp")
            val patchListFile = rootProject.file("patches-list.json")

            if (!mppFile.exists()) throw GradleException("mpp file not found: ${mppFile.absolutePath}")
            if (!patchListFile.exists()) throw GradleException("patches-list.json not found: ${patchListFile.absolutePath}")

            // Use Java ZIP API to add patches-list.json at the root of the .mpp (cross-platform)
            val tempFile = File.createTempFile("patches-repack-", ".mpp")
            try {
                // Copy original mpp entries to temp file, adding patches-list.json
                val zos = ZipOutputStream(tempFile.outputStream())
                zos.use {
                    // Copy existing entries from original mpp
                    val zipFile = ZipFile(mppFile)
                    zipFile.use { zf ->
                        val entries = zf.entries()
                        while (entries.hasMoreElements()) {
                            val entry = entries.nextElement()
                            it.putNextEntry(ZipEntry(entry.name))
                            zf.getInputStream(entry).use { input -> input.copyTo(it) }
                            it.closeEntry()
                        }
                    }
                    // Add patches-list.json at root
                    it.putNextEntry(ZipEntry("patches-list.json"))
                    patchListFile.inputStream().use { input -> input.copyTo(it) }
                    it.closeEntry()
                }
                // Delete original and move temp file (more reliable than renameTo on Windows)
                mppFile.delete()
                tempFile.copyTo(mppFile)
                tempFile.delete()
                println("Repacked ${mppFile.name} with patches-list.json (${mppFile.length()} bytes)")
            } finally {
                if (tempFile.exists()) tempFile.delete()
            }
        }
    }

    // Used by gradle-semantic-release-plugin.
    publish {
        dependsOn("repackMppWithPatchList")
    }
}

tasks.register<JavaExec>("patchApk") {
    dependsOn("jar")
    classpath = sourceSets["main"].runtimeClasspath + files(tasks.jar.get().archiveFile)
    mainClass.set("app.morphe.PatcherMainKt")
    // Authoritative 7.5.9 target (versionCode 2759010) matching tantan-decompiled-7.5.9.
    // Universal APK (merged splits) — the split base alone has no lib/ entries (gotcha #2:
    // arm64 native libs live ONLY in the config split; base-only patching ships a broken app).
    val apkFile = rootProject.file("tantan-7.5.9-universal.apk")
    val outputApk = rootProject.file("tantan-premium-unlocked.apk")
    args = listOf(apkFile.absolutePath, outputApk.absolutePath)
}

tasks.register<JavaExec>("signApk") {
    dependsOn("jar")
    classpath = sourceSets["main"].runtimeClasspath + files(tasks.jar.get().archiveFile)
    mainClass.set("app.morphe.SignApkKt")
    
    // Use command line properties if provided, otherwise default to 7.5.9
    val inputApk = if (project.hasProperty("apkIn")) {
        project.property("apkIn") as String
    } else {
        rootProject.file("tantan-7.5.9-universal.apk").absolutePath
    }
    val outputApk = if (project.hasProperty("apkOut")) {
        project.property("apkOut") as String
    } else {
        rootProject.file("tantan-signed.apk").absolutePath
    }
    args = listOf(inputApk, outputApk)
}
