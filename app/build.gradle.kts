import java.util.Properties
import org.gradle.api.tasks.compile.JavaCompile
import org.jetbrains.kotlin.gradle.tasks.KotlinCompile

plugins {
    alias(libs.plugins.android.application)
    alias(libs.plugins.kotlin.android)
    alias(libs.plugins.kotlin.parcelize)
    alias(libs.plugins.kotlin.kapt)
    alias(libs.plugins.ksp)
    alias(libs.plugins.hilt.android)
}

// Local snapshots of Soong classes-header.jar outputs, not APK runtime libraries.
// Source: out_sys/target/common/obj/JAVA_LIBRARIES/
//   framework-minus-apex_intermediates/classes-header.jar -> framework.jar
//   dream-framework_intermediates/classes-header.jar -> dream-framework.jar
val platformFrameworkApis = files(
    rootProject.file("libs/framework.jar"),
    rootProject.file("libs/dream-framework.jar"),
)

val localSigningFile = rootProject.file("keystore.properties")
val localSigning = Properties().apply {
    if (localSigningFile.isFile) localSigningFile.inputStream().use { load(it) }
}
if (localSigningFile.isFile) {
    require(listOf("storeFile", "storePassword", "keyAlias", "keyPassword").all {
        !localSigning.getProperty(it).isNullOrBlank()
    }) { "keystore.properties must specify storeFile, storePassword, keyAlias and keyPassword" }
    require(rootProject.file(localSigning.getProperty("storeFile")).isFile) {
        "Signing keystore does not exist: ${localSigning.getProperty("storeFile")}"
    }
}

android {
    namespace = "gd.app.musicplayer"
    compileSdk = 34

    defaultConfig {
        applicationId = "gd.app.musicplayer"
        // COUI AppCompat AAR requires API 28+.
        minSdk = 28
        targetSdk = 34
        versionCode = 1
        versionName = "1.0"


        testInstrumentationRunner = "androidx.test.runner.AndroidJUnitRunner"
}

    signingConfigs {
        create("platform") {
            // Local firmware signing overrides the bundled generic AOSP test key.
            // Resolve relative paths from the repository root, not app/.
            storeFile = rootProject.file(localSigning.getProperty("storeFile", "platform.keystore"))
            storePassword = localSigning.getProperty("storePassword", "123456")
            keyAlias = localSigning.getProperty("keyAlias", "platform")
            keyPassword = localSigning.getProperty("keyPassword", "123456")
        }
    }

    buildTypes {
        debug {
            signingConfig = signingConfigs.getByName("platform")
        }
        release {
            // Leapy modified begin: Original isMinifyEnabled = false.
            // Temporary plain release: restore the R8 setting below when required.
            // isMinifyEnabled = true
            isMinifyEnabled = false
            // Leapy end

            signingConfig = signingConfigs.getByName("platform")
        }
    }
    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_17
        targetCompatibility = JavaVersion.VERSION_17
    }

    kotlin {
        jvmToolchain(17)
    }

    buildFeatures {
        viewBinding = true
    }


    testOptions {
        unitTests.isIncludeAndroidResources = true
    }
}

// Media3 1.5+ AARs declare minCompileSdk 35; product is AOSP 14 (API 34).
// Runtime target stays 34; disable AAR metadata gate so we can compile against SDK 34.
tasks.configureEach {
    if (name.contains("AarMetadata", ignoreCase = true)) {
        enabled = false
    }
}

// Offline Maven mirror often lacks Gradle .module metadata for KMP artifacts.
// Without it, both -android and -jvm variants can land on the classpath.
// collection 1.4+ ships former collection-ktx APIs inside collection-jvm — exclude
// the legacy artifact or checkDebugDuplicateClasses fails.
configurations.configureEach {
    exclude(group = "androidx.datastore", module = "datastore-core-jvm")
    exclude(group = "androidx.datastore", module = "datastore-jvm")
    exclude(group = "androidx.datastore", module = "datastore-preferences-jvm")
    exclude(group = "androidx.collection", module = "collection-ktx")
}

dependencies {
    // Leapy added begin: The locally imported uCrop AAR does not supply its HTTP dependency transitively.
    implementation("com.squareup.okhttp3:okhttp:4.12.0")
    // Leapy end
    // COUI from DreamCOUI/dist (D960_Patch vendor/greendream/{coui,physicsengine}).
    // Local AARs do not pull Maven transitives; keep COUI deps below in sync
    // (DreamCOUI/dist/USAGE.txt). com.dream.* comes from dream-framework on the device.
    // Leapy modified begin: Use the R8 release AAR directly.
    // Original: implementation(files("libs/dream-coui-2.1.0.aar"))
    implementation(files("${rootDir}/libs/dream-coui-2.1.0.aar"))
    // Leapy end
    // Leapy modified begin: Use the R8 release AAR directly.
    // Original: implementation(files("libs/dream-physicsengine-2.1.0.aar"))
    implementation(files("${rootDir}/libs/dream-physicsengine-2.1.0.aar"))
    // Leapy end
    // Implementations are supplied by the matching DreamOS boot classpath.
    compileOnly(platformFrameworkApis)
    // COUI spring overscroll writes View.mScrollY via reflection; blocked on
    // targetSdk 28+ for user apps (DuraSpeed is platform-exempt).
    implementation("org.lsposed.hiddenapibypass:hiddenapibypass:4.3")

    implementation(libs.androidx.core.ktx)
    implementation(libs.androidx.core.splashscreen)
    implementation(libs.androidx.appcompat)
    implementation("androidx.collection:collection:1.3.0")
    implementation("androidx.fragment:fragment:1.6.2")
    implementation("androidx.constraintlayout:constraintlayout:2.1.4")
    implementation("androidx.dynamicanimation:dynamicanimation:1.1.0")
    implementation("androidx.preference:preference:1.2.1")
    implementation("androidx.viewpager:viewpager:1.0.0")
    implementation("androidx.viewpager2:viewpager2:1.0.0")
    implementation("com.airbnb.android:lottie:6.0.0")
    implementation("androidx.asynclayoutinflater:asynclayoutinflater:1.0.0")
    implementation(libs.androidx.recyclerview)
    implementation(libs.androidx.room.ktx)
    implementation(libs.androidx.room.runtime)
    implementation(libs.material)
    implementation(libs.androidx.navigation.fragment)
    implementation(libs.androidx.media3.exoplayer)
    implementation(libs.androidx.media3.session)
    implementation(libs.androidx.media)
    implementation(libs.hilt.android)
    implementation(libs.glide)
    ksp(libs.glide.ksp)
    implementation(libs.androidx.datastore.preferences)
    kapt(libs.hilt.compiler)
    ksp(libs.androidx.room.compiler)
    implementation(project(":lib"))
    implementation("com.pranavpandey.android:dynamic-support:6.4.1")
    implementation("com.github.yalantis:ucrop:2.2.11")
    implementation("net.jthink:jaudiotagger:3.0.1")
    implementation("jp.wasabeef:glide-transformations:4.3.0")

    testImplementation(libs.junit)
    testImplementation(libs.androidx.test.core)
    testImplementation(libs.robolectric)
    androidTestImplementation(libs.androidx.junit)
    androidTestImplementation(libs.androidx.espresso.core)
}

// Match the platform-API precedence used by Launcher for javac, kotlinc and
// kapt stub compilation. Snapshot each classpath before replacing it so the
// configured collection never refers back to itself.
tasks.withType<JavaCompile>().configureEach {
    doFirst {
        val dependencies = classpath.files.filterNot { it in platformFrameworkApis.files }
        classpath = files(platformFrameworkApis, dependencies)
    }
}
tasks.withType<KotlinCompile>().configureEach {
    doFirst {
        val dependencies = libraries.files.filterNot { it in platformFrameworkApis.files }
        libraries.setFrom(platformFrameworkApis, dependencies)
    }
}

// Export only after this release variant assembles successfully; never copy a stale APK on failure.
androidComponents.onVariants(androidComponents.selector().withBuildType("release")) { variant ->
    val apkDirectory = variant.artifacts.get(com.android.build.api.artifact.SingleArtifact.APK)
    val assembleName = "assemble" + variant.name.replaceFirstChar { it.uppercaseChar() }
    tasks.matching { it.name == assembleName }.configureEach {
        doLast {
            try {
                val destination = rootProject.file(providers.gradleProperty("d960PatchDir").orElse("../D960_Patch").get()).resolve("alps/u0_sys/vendor/greendream/apps/DreamMusic")
                if (!canExportToD960Patch(destination)) return@doLast
                val apks = apkDirectory.get().asFile.listFiles().orEmpty().filter { it.extension == "apk" }
                check(apks.size == 1) { "Expected one release APK, found ${apks.size}" }
                val target = destination.resolve("DreamMusic.apk")
                apks.single().copyTo(target, overwrite = true)
                logger.lifecycle("Updated $target")
            } catch (failure: Exception) {
                reportD960PatchExportFailure(failure)
            }
        }
    }
}
tasks.register("copyReleaseApkToD960Patch") {
    group = "distribution"
    description = "Build and export the signed release APK to D960_Patch"
    dependsOn("assembleRelease")
}

// Normal release builds may run outside the firmware workspace; explicit exports stay strict.
fun canExportToD960Patch(directory: File): Boolean {
    if (directory.resolve("Android.bp").isFile) return true
    val explicitExport = gradle.startParameter.taskNames.any {
        val name = it.substringAfterLast(':')
        name.startsWith("copy") && name.endsWith("ApkToD960Patch")
    }
    val message = "D960_Patch prebuilt module missing: $directory"
    if (explicitExport) throw GradleException(message)
    logger.lifecycle("Skipping optional APK export. $message")
    return false
}

// A firmware export is optional during assembly; an explicitly requested export is strict.
fun reportD960PatchExportFailure(failure: Exception) {
    val explicitExport = gradle.startParameter.taskNames.any {
        val name = it.substringAfterLast(':')
        name.startsWith("copy") && name.endsWith("ApkToD960Patch")
    }
    if (explicitExport) throw failure
    logger.warn("Release APK remains in build output; D960_Patch export failed: ${failure.message}")
}

// JVM test stream cleanup on JDK 17.
tasks.withType<Test>().configureEach {
    jvmArgs("--add-opens=java.base/java.io=ALL-UNNAMED")
}
