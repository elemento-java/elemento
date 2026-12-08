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
import java.util.Map;
import java.util.SortedMap;

import org.apache.maven.plugin.MojoExecutionException;
import org.apache.maven.plugins.annotations.LifecyclePhase;
import org.apache.maven.plugins.annotations.Mojo;
import org.apache.maven.plugins.annotations.Parameter;
import org.apache.maven.plugins.annotations.ResolutionScope;

/**
 * Merges the catalogs of catalog artifacts ({@code META-INF/elemento-i18n/catalogs/<locale>.json} or
 * {@code <locale>.arb} on the compile classpath) and the application's catalogs
 * ({@code <catalogDirectory>/<locale>.json} or {@code <locale>.arb}) into one flat {@code <locale>.json} per locale.
 * The application's catalog always wins. Two catalog artifacts that translate a key differently fail the build, unless
 * the application defines the key.
 */
@Mojo(name = "merge-catalogs", defaultPhase = LifecyclePhase.PROCESS_CLASSES,
        requiresDependencyResolution = ResolutionScope.COMPILE, threadSafe = true)
public class MergeCatalogsMojo extends AbstractI18nMojo {

    /** The directory of the application's catalogs. */
    @Parameter(defaultValue = "${project.basedir}/src/main/i18n", required = true)
    File catalogDirectory;

    /** The directory of the merged catalogs. */
    @Parameter(defaultValue = "${project.build.directory}/i18n", required = true)
    File outputDirectory;

    @Override
    void run() throws IOException, MojoExecutionException {
        Path catalogs = catalogDirectory.toPath();
        MergeResult result = CatalogMerger.merge(CatalogFiles.fromArtifacts(dependencies()),
                applicationCatalogs(catalogs), relative(catalogs));
        result.overrides().forEach(getLog()::info);
        result.warnings().forEach(getLog()::warn);
        if (!result.conflicts().isEmpty()) {
            result.conflicts().forEach(getLog()::error);
            throw new I18nBuildException(result.conflicts().size() + " conflict(s) between translation catalogs. "
                    + "See the errors above.");
        }
        Path output = outputDirectory.toPath();
        for (Map.Entry<String, SortedMap<String, String>> catalog : result.catalogs().entrySet()) {
            CatalogWriter.write(catalog.getValue(), output.resolve(catalog.getKey() + ".json"));
        }
        List<String> locales = List.copyOf(result.catalogs().keySet());
        getLog().info(locales.isEmpty() ? "No translation catalogs found" : "Wrote catalogs " + locales + " to " + output);
    }
}
