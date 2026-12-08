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
import java.util.List;

import org.apache.maven.plugin.MojoExecutionException;
import org.apache.maven.plugins.annotations.LifecyclePhase;
import org.apache.maven.plugins.annotations.Mojo;
import org.apache.maven.plugins.annotations.Parameter;
import org.apache.maven.plugins.annotations.ResolutionScope;

/**
 * Validates the application's catalogs against the message bundles of the project and its compile dependencies.
 * Orphaned keys, non-string values, broken ICU syntax and wrong arguments fail the build. Missing translations are
 * warnings, or errors with {@code failOnMissing}.
 */
@Mojo(name = "validate-catalogs", defaultPhase = LifecyclePhase.VERIFY,
        requiresDependencyResolution = ResolutionScope.COMPILE, threadSafe = true)
public class ValidateCatalogsMojo extends AbstractI18nMojo {

    /** The directory of the catalogs to validate ({@code <locale>.json} or {@code <locale>.arb}). */
    @Parameter(defaultValue = "${project.basedir}/src/main/i18n", required = true)
    File catalogDirectory;

    /** Whether missing translations fail the build. */
    @Parameter(defaultValue = "false")
    boolean failOnMissing;

    /**
     * The namespaces the catalogs translate. All namespaces if empty. Keys of other namespaces count as orphaned. Use
     * it to build a catalog artifact for a library, e.g. {@code widgets}.
     */
    @Parameter
    List<String> namespaces;

    @Override
    void run() throws IOException, MojoExecutionException {
        ValidationReport report = CatalogValidator.validate(Fragments.load(classpath()), namespaces(namespaces),
                applicationCatalogs(catalogDirectory.toPath()), CatalogFiles.fromArtifacts(dependencies()),
                failOnMissing);
        report.warnings().forEach(getLog()::warn);
        if (!report.errors().isEmpty()) {
            report.errors().forEach(getLog()::error);
            throw new I18nBuildException(report.errors().size() + " problem(s) in translation catalogs. "
                    + "See the errors above.");
        }
        getLog().info("Translation catalogs in " + relative(catalogDirectory.toPath()) + " are valid");
    }
}
