/*
 * Copyright (c) 2020-2026.
 * The Android Open Source Project, valo.media GmbH
 * All rights reserved.
 *
 * Licensed under the Apache License, Version 2.0 (the "License");
 * you may not use this file except in compliance with the License.
 * You may obtain a copy of the License at
 * http://www.apache.org/licenses/LICENSE-2.0
 *
 * Unless required by applicable law or agreed to in writing, software
 * distributed under the License is distributed on an "AS IS" BASIS,
 * WITHOUT WARRANTIES OR CONDITIONS OF ANY KIND, either express or implied.
 * See the License for the specific language governing permissions and
 * limitations under the License.
 */

import groovy.json.JsonOutput
import org.jetbrains.kotlin.gradle.tasks.KotlinCompile

/*
 * Copyright 2020 The Android Open Source Project
 *
 * Licensed under the Apache License, Version 2.0 (the "License");
 * you may not use this file except in compliance with the License.
 * You may obtain a copy of the License at
 *
 *      http://www.apache.org/licenses/LICENSE-2.0
 *
 * Unless required by applicable law or agreed to in writing, software
 * distributed under the License is distributed on an "AS IS" BASIS,
 * WITHOUT WARRANTIES OR CONDITIONS OF ANY KIND, either express or implied.
 * See the License for the specific language governing permissions and
 * limitations under the License.
 */

plugins {
    alias(libs.plugins.android.application)
    alias(libs.plugins.compose)
    alias(libs.plugins.kotlin.serialization)
}

// Release acceptance checks are absent from ordinary test APKs and connectedCheck/CI.
val releaseTests = providers.gradleProperty("releaseTests").map { it == "true" }.orElse(false)

android {
    compileSdk = 37
    // SDK 37 is published as android-37.0 rather than android-37.
    compileSdkMinor = 0
    namespace = "com.example.jetnews"

    defaultConfig {
        applicationId = "com.example.jetnews"
        minSdk = 23
        targetSdk = 37
        versionCode = 1
        versionName = "1.0"
        vectorDrawables.useSupportLibrary = true
        testInstrumentationRunner = "com.example.jetnews.JetnewsTestRunner"
    }

    signingConfigs {
        // Important: change the keystore for a production deployment
        fun nonBlankEnv(name: String) = System.getenv(name)?.takeIf { it.isNotBlank() }

        val releaseKeystore = nonBlankEnv("ANDROID_SIGNING_KEYSTORE_PATH")?.let(::File)
        val releaseStorePassword = nonBlankEnv("ANDROID_SIGNING_KEYSTORE_PASSWORD")
        val releaseKeyAlias = nonBlankEnv("ANDROID_SIGNING_KEY_ALIAS")
        val releaseKeyPassword = nonBlankEnv("ANDROID_SIGNING_KEY_PASSWORD")
        val userKeystore = File(System.getProperty("user.home"), ".android/debug.keystore")
        val localKeystore = rootProject.file("debug_2.keystore")
        val localStorePassword = System.getenv("compose_store_password")
        val localKeyAlias = System.getenv("compose_key_alias")
        val localKeyPassword = System.getenv("compose_key_password")
        val hasReleaseKeyInfo = releaseKeystore?.exists() == true &&
                releaseStorePassword != null &&
                releaseKeyAlias != null &&
                releaseKeyPassword != null
        val hasUserKeyInfo = userKeystore.exists()
        val hasLocalKeyInfo = localKeystore.exists() &&
                localStorePassword != null &&
                localKeyAlias != null &&
                localKeyPassword != null
        if (hasReleaseKeyInfo || hasUserKeyInfo || hasLocalKeyInfo) {
            create("release") {
                when {
                    hasReleaseKeyInfo -> {
                        storeFile = releaseKeystore
                        storePassword = releaseStorePassword
                        keyAlias = releaseKeyAlias
                        keyPassword = releaseKeyPassword
                    }
                    hasUserKeyInfo -> {
                        storeFile = userKeystore
                        storePassword = "android"
                        keyAlias = "androiddebugkey"
                        keyPassword = "android"
                    }
                    else -> {
                        storeFile = localKeystore
                        storePassword = localStorePassword
                        keyAlias = localKeyAlias
                        keyPassword = localKeyPassword
                    }
                }
            }
        }
    }

    buildTypes {
        getByName("debug") {

        }

        getByName("release") {
            isMinifyEnabled = true
            signingConfigs.findByName("release")?.let {
                signingConfig = it
            }
            proguardFiles(getDefaultProguardFile("proguard-android-optimize.txt"),
                    "proguard-rules.pro")
        }
    }

    testOptions {
        unitTests {
            isReturnDefaultValues = true
            isIncludeAndroidResources = true
        }
    }

    // Tests can be Robolectric or instrumented tests
    sourceSets {
        val sharedTestDir = "src/sharedTest/java"
        getByName("test") {
            kotlin.directories += sharedTestDir
        }
        getByName("androidTest") {
            kotlin.directories += sharedTestDir
            if (releaseTests.get()) {
                kotlin.directories += "src/releaseTest/java"
            }
        }
    }

    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_17
        targetCompatibility = JavaVersion.VERSION_17
    }

    buildFeatures {
        compose = true
    }

    packaging.resources {
        // Multiple dependency bring these files in. Exclude them to enable
        // our test APK to build (has no effect on our AARs)
        excludes += "/META-INF/AL2.0"
        excludes += "/META-INF/LGPL2.1"
    }
}

tasks.named("preBuild") {
    dependsOn(":wrapper")
}

kotlin {
    jvmToolchain(17)
}

dependencies {
    val composeBom = platform(libs.androidx.compose.bom)
    implementation(composeBom)
    testImplementation(composeBom)
    androidTestImplementation(composeBom)

    implementation(libs.kotlin.stdlib)
    implementation(libs.kotlinx.coroutines.android)

    implementation(libs.androidx.compose.animation)
    implementation(libs.androidx.compose.foundation.layout)
    implementation(libs.androidx.compose.material.iconsExtended)
    implementation(libs.androidx.compose.material3)
    implementation(libs.androidx.compose.materialWindow)
    implementation(libs.androidx.compose.runtime.livedata)
    implementation(libs.androidx.compose.ui.tooling.preview)
    debugImplementation(libs.androidx.compose.ui.test.manifest)
    debugImplementation(libs.androidx.compose.ui.tooling)

    implementation(libs.accompanist.swiperefresh)
    implementation(libs.accompanist.systemuicontroller)

    implementation(libs.androidx.appcompat)
    implementation(libs.androidx.activity.ktx)
    implementation(libs.androidx.core.ktx)
    implementation(libs.androidx.activity.compose)

    implementation(libs.androidx.glance)
    implementation(libs.androidx.glance.appwidget)
    implementation(libs.androidx.glance.material3)

    implementation(libs.androidx.lifecycle.viewmodel.ktx)
    implementation(libs.androidx.lifecycle.viewmodel.savedstate)
    implementation(libs.androidx.lifecycle.viewModelCompose)
    implementation(libs.androidx.lifecycle.runtime.compose)
    implementation(libs.androidx.navigation.compose)
    implementation(libs.androidx.window)
    implementation(libs.volley)
    implementation(libs.kotlinx.serialization.json)
    implementation(libs.ktor.client.core)
    implementation(libs.ktor.client.okhttp)
    implementation(libs.ktor.serialization.kotlinx.json)
    implementation(libs.ktor.client.content.negotiation)
    implementation(libs.coil.compose)

    androidTestImplementation(libs.junit)
    androidTestImplementation(libs.androidx.test.core)
    androidTestImplementation(libs.androidx.test.runner)
    androidTestImplementation(libs.androidx.test.espresso.core)
    androidTestImplementation(libs.androidx.test.rules)
    androidTestImplementation(libs.androidx.test.ext.junit)
    androidTestImplementation(libs.kotlinx.coroutines.test)
    androidTestImplementation(libs.androidx.compose.ui.test)
    androidTestImplementation(libs.androidx.compose.ui.test.junit4)
    if (releaseTests.get()) {
        androidTestImplementation(libs.androidx.compose.ui.test.junit4.accessibility)
        // ATF exposes ImmutableList in its API but declares Guava as a runtime dependency.
        androidTestImplementation(libs.guava)
    }

    // Unit and Robolectric test dependencies
    testImplementation(libs.junit)
    testImplementation(libs.androidx.test.core)
    testImplementation(libs.androidx.test.ext.junit)
    testImplementation(libs.androidx.compose.ui.test.junit4)
    testImplementation(libs.robolectric)
}

tasks.withType<Test>().configureEach {
    systemProperties["robolectric.logging"] = "stdout"
}

val dokkaCli by configurations.creating
val dokkaPlugins by configurations.creating

dependencies {
    dokkaCli("org.jetbrains.dokka:dokka-cli:${libs.versions.dokka.get()}") { isTransitive = false }
    dokkaPlugins("org.jetbrains.dokka:dokka-base:${libs.versions.dokka.get()}")
    dokkaPlugins("org.jetbrains.dokka:analysis-kotlin-symbols:${libs.versions.dokka.get()}")
    dokkaPlugins("org.jetbrains.dokka:gfm-plugin:${libs.versions.dokka.get()}")
    dokkaPlugins(project(":api-docs"))
}

val generatedDocs = layout.buildDirectory.dir("api-docs/generated")
val docsConfigFile = layout.buildDirectory.file("api-docs/dokka.json")

val generateApiDocs by tasks.registering(JavaExec::class) {
    group = "documentation"
    description = "Generate strict Markdown API docs from production Kotlin sources."
    classpath = dokkaCli
    mainClass.set("org.jetbrains.dokka.MainKt")
    maxHeapSize = "768m"
    // Resolve the real Android compile classpath without compiling or packaging the app.
    dependsOn(dokkaPlugins, "processDebugResources")
    doFirst {
        val compile = tasks.named<KotlinCompile>("compileDebugKotlin").get()
        val configuration = mapOf(
            "moduleName" to "JetNews",
            "outputDir" to generatedDocs.get().asFile.absolutePath,
            "offlineMode" to true,
            // The strict plugin fails on missing KDoc independently of dependency-analysis warnings.
            "failOnWarning" to false,
            "suppressObviousFunctions" to true,
            "suppressInheritedMembers" to true,
            "pluginsClasspath" to dokkaPlugins.files.map { it.absolutePath }.sorted(),
            "sourceSets" to listOf(mapOf(
                "sourceSetID" to mapOf("scopeId" to "JetNews", "sourceSetName" to "main"),
                "displayName" to "Android",
                "sourceRoots" to listOf(file("src/main/java").absolutePath),
                "classpath" to (compile.libraries.files +
                    androidComponents.sdkComponents.bootClasspath.get().map { it.asFile })
                    .map { it.absolutePath }.sorted(),
                "documentedVisibilities" to listOf("PUBLIC", "PROTECTED"),
                "reportUndocumented" to true,
                "skipDeprecated" to false,
                "jdkVersion" to 17,
                "noStdlibLink" to true,
                "noJdkLink" to true,
                "analysisPlatform" to "jvm"
            ))
        )
        delete(generatedDocs)
        docsConfigFile.get().asFile.apply {
            parentFile.mkdirs()
            writeText(JsonOutput.prettyPrint(JsonOutput.toJson(configuration)) + "\n")
        }
        args(docsConfigFile.get().asFile.absolutePath)
    }
}

tasks.register<Sync>("apiDocs") {
    group = "documentation"
    description = "Validate KDoc and replace docs/api with generated Markdown."
    dependsOn(generateApiDocs)
    from(generatedDocs)
    into(rootProject.layout.projectDirectory.dir("docs/api"))
}

tasks.register("checkApiDocs") {
    group = "verification"
    description = "Fail if committed Markdown differs from generated API docs."
    dependsOn(generateApiDocs)
    doLast {
        fun filesUnder(root: File) = root.walkTopDown().filter { it.isFile }
            .associate { it.relativeTo(root).invariantSeparatorsPath to it.readBytes().toList() }
        check(filesUnder(generatedDocs.get().asFile) == filesUnder(rootProject.file("docs/api"))) {
            "API docs are stale. Run ./gradlew :app:apiDocs and stage docs/api."
        }
    }
}
