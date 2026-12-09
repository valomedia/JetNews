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
}
