/*
 *  Copyright 2023 Red Hat
 *
 *  Licensed under the Apache License, Version 2.0 (the "License");
 *  you may not use this file except in compliance with the License.
 *  You may obtain a copy of the License at
 *
 *      https://www.apache.org/licenses/LICENSE-2.0
 *
 *  Unless required by applicable law or agreed to in writing, software
 *  distributed under the License is distributed on an "AS IS" BASIS,
 *  WITHOUT WARRANTIES OR CONDITIONS OF ANY KIND, either express or implied.
 *  See the License for the specific language governing permissions and
 *  limitations under the License.
 */
package org.jboss.elemento.i18n.maven;

import java.io.File;
import java.io.IOException;
import java.nio.file.Path;
import java.util.List;
import java.util.Set;
import java.util.SortedMap;

import org.apache.maven.plugin.MojoExecutionException;
import org.apache.maven.plugins.annotations.LifecyclePhase;
import org.apache.maven.plugins.annotations.Mojo;
import org.apache.maven.plugins.annotations.Parameter;
import org.apache.maven.plugins.annotations.ResolutionScope;

/**
 * Merges the English texts of all message bundles (the fragments of the project and its compile dependencies) into
 * the catalogs translators start from: the flat {@code en.json}, and {@code en.arb} with the descriptions for
 * translators and the placeholders of each message. Optionally writes the pseudo-locale catalog {@code en-XA.json}.
 */
@Mojo(name = "merge-english", defaultPhase = LifecyclePhase.PROCESS_CLASSES,
        requiresDependencyResolution = ResolutionScope.COMPILE, threadSafe = true)
public class MergeEnglishMojo extends AbstractI18nMojo {

    private static final String ENGLISH = "en";

    /** The directory of the English catalogs {@code en.json} and {@code en.arb}. */
    @Parameter(defaultValue = "${project.build.directory}/i18n", required = true)
    File outputDirectory;

    /** The namespaces to include. All namespaces if empty. */
    @Parameter
    List<String> namespaces;

    /**
     * Whether to write the pseudo-locale catalog {@code en-XA.json} as well: the English texts accented, padded and in
     * brackets, e.g. {@code [Šéŕṽéŕ ŕéšţåŕţ ~~~~~]}. Text that shows up as plain English when the application runs in
     * {@code en-XA} is hard-coded. Meant for development builds, not for production.
     */
    @Parameter(property = "elemento.i18n.pseudoLocale", defaultValue = "false")
    boolean pseudoLocale;

    @Override
    void run() throws IOException, MojoExecutionException {
        Fragments fragments = Fragments.load(classpath());
        Set<String> included = namespaces(namespaces);
        SortedMap<String, String> english = fragments.english(included);
        if (english.isEmpty()) {
            getLog().warn("No messages found. Is elemento-i18n-processor configured as annotation processor?");
        }
        Path output = outputDirectory.toPath();
        CatalogWriter.write(english, output.resolve(ENGLISH + ".json"));
        CatalogWriter.writeArb(ENGLISH, fragments.messages(included), output.resolve(ENGLISH + ".arb"));
        getLog().info("Wrote " + english.size() + " English messages to " + output.resolve(ENGLISH + ".json")
                + " and " + output.resolve(ENGLISH + ".arb"));
        if (pseudoLocale) {
            Path pseudo = output.resolve(PseudoLocalizer.LOCALE + ".json");
            CatalogWriter.write(PseudoLocalizer.pseudoLocalize(english), pseudo);
            getLog().info("Wrote " + english.size() + " pseudo-localized messages to " + pseudo);
        }
    }
}
