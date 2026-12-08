/*
 * Copyright (c) 2026.
 * valo.media GmbH
 * All rights reserved.
 * SPDX-License-Identifier: Apache-2.0
 */

package com.example.jetnews.docs

import org.jetbrains.dokka.CoreExtensions
import org.jetbrains.dokka.InternalDokkaApi
import org.jetbrains.dokka.analysis.kotlin.internal.InternalKotlinAnalysisPlugin
import org.jetbrains.dokka.base.DokkaBase
import org.jetbrains.dokka.model.DEnumEntry
import org.jetbrains.dokka.model.DModule
import org.jetbrains.dokka.model.DPackage
import org.jetbrains.dokka.model.DParameter
import org.jetbrains.dokka.model.DTypeParameter
import org.jetbrains.dokka.model.doc.DocTag
import org.jetbrains.dokka.model.doc.Text
import org.jetbrains.dokka.model.withDescendants
import org.jetbrains.dokka.plugability.DokkaContext
import org.jetbrains.dokka.plugability.DokkaPlugin
import org.jetbrains.dokka.plugability.DokkaPluginApiPreview
import org.jetbrains.dokka.plugability.PluginApiPreviewAcknowledgement
import org.jetbrains.dokka.plugability.plugin
import org.jetbrains.dokka.plugability.querySingle
import org.jetbrains.dokka.transformers.documentation.DocumentableTransformer

/** Checks the same filtered declarations that Dokka renders, including protected API and constructors. */
class StrictDocumentationPlugin : DokkaPlugin() {
    val strictDocumentation by extending {
        CoreExtensions.documentableTransformer with StrictDocumentationTransformer() override
            plugin<DokkaBase>().undocumentedCodeReporter
    }

    @OptIn(DokkaPluginApiPreview::class)
    override fun pluginApiPreviewAcknowledgement() = PluginApiPreviewAcknowledgement
}

// Dokka exposes synthetic-member detection only through its version-pinned internal API.
@OptIn(InternalDokkaApi::class)
private class StrictDocumentationTransformer : DocumentableTransformer {
    override fun invoke(original: DModule, context: DokkaContext): DModule {
        val syntheticDetector = context.plugin<InternalKotlinAnalysisPlugin>()
            .querySingle { syntheticDocumentableDetector }
        val undocumented = mutableListOf<String>()
        original.withDescendants().forEach { declaration ->
            // Parameters and package/module indexes do not have independent API entries.
            if (declaration is DModule || declaration is DPackage ||
                declaration is DParameter || declaration is DTypeParameter
            ) return@forEach
            declaration.sourceSets.forEach { sourceSet ->
                if (sourceSet.reportUndocumented &&
                    // Enum entries have no WithSources in Dokka, but are written by the author.
                    (declaration is DEnumEntry || !syntheticDetector.isSynthetic(declaration, sourceSet)) &&
                    declaration.documentation[sourceSet]?.children?.any { it.root.hasText() } != true
                ) {
                    undocumented += declaration.dri.toString()
                }
            }
        }
        check(undocumented.isEmpty()) {
            "Missing KDoc:\n" + undocumented.sorted().joinToString("\n") { "  $it" }
        }
        return original
    }

    private fun DocTag.hasText(): Boolean =
        (this is Text && body.isNotBlank()) || children.any { it.hasText() }
}
