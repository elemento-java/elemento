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
import java.util.SortedMap;

import org.apache.maven.plugin.MojoExecutionException;
import org.apache.maven.plugins.annotations.LifecyclePhase;
import org.apache.maven.plugins.annotations.Mojo;
import org.apache.maven.plugins.annotations.Parameter;
import org.apache.maven.plugins.annotations.ResolutionScope;

/**
 * Merges the English texts of all message bundles (the fragments of the project and its compile dependencies) into
 * {@code en.json}, the catalog translators start from.
 */
@Mojo(name = "merge-english", defaultPhase = LifecyclePhase.PROCESS_CLASSES,
        requiresDependencyResolution = ResolutionScope.COMPILE, threadSafe = true)
public class MergeEnglishMojo extends AbstractI18nMojo {

    /** The directory of the English catalog {@code en.json}. */
    @Parameter(defaultValue = "${project.build.directory}/i18n", required = true)
    File outputDirectory;

    /** The namespaces to include. All namespaces if empty. */
    @Parameter
    List<String> namespaces;

    @Override
    void run() throws IOException, MojoExecutionException {
        SortedMap<String, String> english = Fragments.load(classpath()).english(namespaces(namespaces));
        if (english.isEmpty()) {
            getLog().warn("No messages found. Is elemento-i18n-processor configured as annotation processor?");
        }
        Path file = outputDirectory.toPath().resolve("en.json");
        CatalogWriter.write(english, file);
        getLog().info("Wrote " + english.size() + " English messages to " + file);
    }
}
