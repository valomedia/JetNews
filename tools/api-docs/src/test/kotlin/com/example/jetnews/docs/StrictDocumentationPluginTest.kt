/*
 * Copyright (c) 2026.
 * valo.media GmbH
 * All rights reserved.
 * SPDX-License-Identifier: Apache-2.0
 */

package com.example.jetnews.docs

import java.io.File
import org.jetbrains.dokka.DokkaConfiguration
import org.jetbrains.dokka.DokkaConfigurationImpl
import org.jetbrains.dokka.DokkaGenerator
import org.jetbrains.dokka.DokkaSourceSetID
import org.jetbrains.dokka.DokkaSourceSetImpl
import org.jetbrains.dokka.utilities.DokkaConsoleLogger
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertThrows
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.rules.TemporaryFolder

class StrictDocumentationPluginTest {
    @get:Rule
    val temporary = TemporaryFolder()

    private fun generate(source: String): Map<String, String> {
        val root = temporary.newFolder()
        val sources = File(root, "src").apply { mkdirs() }
        File(sources, "Api.kt").writeText("package fixture\n" + source.trimIndent())
        val output = File(root, "docs")
        val plugins = System.getProperty("docs.pluginClasspath")
            .split(File.pathSeparator).map(::File)
        DokkaGenerator(
            DokkaConfigurationImpl(
                moduleName = "Fixture",
                outputDir = output,
                offlineMode = true,
                failOnWarning = true,
                suppressObviousFunctions = true,
                suppressInheritedMembers = true,
                finalizeCoroutines = false,
                pluginsClasspath = plugins.filterNot { it.name.startsWith("dokka-core-") },
                sourceSets = listOf(DokkaSourceSetImpl(
                    sourceSetID = DokkaSourceSetID("Fixture", "main"),
                    sourceRoots = setOf(sources),
                    classpath = plugins.filter { it.name.startsWith("kotlin-stdlib-") },
                    reportUndocumented = true,
                    noStdlibLink = true,
                    noJdkLink = true,
                    documentedVisibilities = setOf(
                        DokkaConfiguration.Visibility.PUBLIC,
                        DokkaConfiguration.Visibility.PROTECTED
                    )
                ))
            ),
            DokkaConsoleLogger()
        ).generate()
        return output.walkTopDown().filter { it.isFile }
            .associate { it.relativeTo(output).invariantSeparatorsPath to it.readText() }
    }

    @Test
    fun `missing and empty KDoc fails for every source declaration kind`() {
        val failure = assertThrows(IllegalStateException::class.java) {
            generate("""
                fun missingFunction() = Unit
                /** */
                fun emptyComment() = Unit
                val missingProperty = 1
                typealias MissingAlias = String
                class MissingClass
                /** A base class. */
                open class Base {
                    protected fun missingProtected() = Unit
                    constructor()
                    companion object {
                        val missingCompanionProperty = 1
                    }
                }
                /** A record.
                 * @constructor Creates a record.
                 */
                data class Record(val missingConstructorProperty: String)
                /** Available modes. */
                enum class Mode { MISSING_ENTRY }
                /** A container. */
                object Container { fun missingMember() = Unit }
            """)
        }
        val message = failure.message.orEmpty()
        listOf(
            "missingFunction", "emptyComment", "missingProperty", "MissingAlias", "MissingClass",
            "missingProtected", "Base/Base", "missingConstructorProperty", "MISSING_ENTRY", "missingMember",
            "Base.Companion", "missingCompanionProperty"
        ).forEach { assertTrue("Expected $it in $message", message.contains(it)) }
    }

    @Test
    fun `documented Kotlin API renders stable markdown and excludes implementation details`() {
        val source = """
            /** A record.
             * @constructor Creates a record.
             * @property title Display title.
             */
            data class Record(val title: String)
            /** Available modes. */
            enum class Mode {
                /** The default mode. */
                DEFAULT
            }
            /** Article title alias. */
            typealias Title = String
            /** A repository contract. */
            interface Repository {
                /** Returns a title. */
                fun title(): Title
            }
            /** Repository implementation.
             * @constructor Creates a repository.
             */
            open class Implementation : Repository {
                override fun title(): Title = "News"
                /** A protected helper. */
                protected fun helper() = Unit
                private fun privateHelper() = Unit
                internal fun internalHelper() = Unit
                /** Shared constants. */
                companion object {
                    /** Default number of records. */
                    const val LIMIT = 10
                }
            }
            /** Returns a greeting. */
            fun greeting() = "Hello"
            /** Returns a personalized greeting. */
            fun greeting(name: String) = "Hello " + name
            private class Hidden
            internal class Internal
        """
        val first = generate(source)
        assertEquals(first, generate(source))
        assertTrue(first.keys.any { it.endsWith(".md") })
        val markdown = first.filterKeys { it.endsWith(".md") }.values.joinToString("\n")
        assertTrue(markdown.contains("Display title"))
        assertTrue(markdown.contains("protected"))
        assertTrue(markdown.contains("personalized greeting"))
        listOf("privateHelper", "internalHelper", "Hidden", "Internal", "ERROR CLASS").forEach {
            assertFalse("Unexpected $it in output", markdown.contains(it))
        }
    }

    @Test
    fun `blank property tags and constructor tags are not documentation`() {
        val failure = assertThrows(IllegalStateException::class.java) {
            generate("""
                /** A record.
                 * @constructor
                 * @property title
                 */
                class Record(val title: String)
            """)
        }
        assertTrue(failure.message.orEmpty().contains("Record/Record"))
        assertTrue(failure.message.orEmpty().contains("title"))
    }
}
