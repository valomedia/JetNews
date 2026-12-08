/*
 * Copyright (c) 2026.
 * valo.media GmbH
 * All rights reserved.
 * SPDX-License-Identifier: Apache-2.0
 */

plugins {
    alias(libs.plugins.kotlin.jvm)
}

kotlin {
    jvmToolchain(17)
}

dependencies {
    compileOnly("org.jetbrains.dokka:dokka-core:${libs.versions.dokka.get()}")
    compileOnly("org.jetbrains.dokka:dokka-base:${libs.versions.dokka.get()}")
    compileOnly("org.jetbrains.dokka:analysis-kotlin-api:${libs.versions.dokka.get()}")
    testImplementation("org.jetbrains.dokka:dokka-core:${libs.versions.dokka.get()}")
    testRuntimeOnly("org.jetbrains.dokka:dokka-base:${libs.versions.dokka.get()}")
    testRuntimeOnly("org.jetbrains.dokka:analysis-kotlin-symbols:${libs.versions.dokka.get()}")
    testRuntimeOnly("org.jetbrains.dokka:gfm-plugin:${libs.versions.dokka.get()}")
    testImplementation(libs.junit)
}

tasks.test {
    maxHeapSize = "512m"
    // Load the production plugin through the same service entry as the CLI runner.
    dependsOn(tasks.jar)
    doFirst {
        systemProperty("docs.pluginClasspath", (configurations.testRuntimeClasspath.get().files +
            tasks.jar.get().archiveFile.get().asFile).joinToString(File.pathSeparator))
    }
}
