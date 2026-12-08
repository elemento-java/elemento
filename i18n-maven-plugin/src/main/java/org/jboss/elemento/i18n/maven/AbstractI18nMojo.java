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

import java.io.IOException;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.Set;
import java.util.TreeSet;

import org.apache.maven.artifact.DependencyResolutionRequiredException;
import org.apache.maven.plugin.AbstractMojo;
import org.apache.maven.plugin.MojoExecutionException;
import org.apache.maven.plugin.MojoFailureException;
import org.apache.maven.plugins.annotations.Parameter;
import org.apache.maven.project.MavenProject;
import org.jboss.elemento.i18n.processor.common.MessageValidator;

/** Common parameters and classpath handling of the goals. */
abstract class AbstractI18nMojo extends AbstractMojo {

    @Parameter(defaultValue = "${project}", readonly = true, required = true)
    MavenProject project;

    @Override
    public final void execute() throws MojoExecutionException, MojoFailureException {
        try {
            run();
        } catch (I18nBuildException e) {
            throw new MojoFailureException(e.getMessage(), e);
        } catch (IOException e) {
            throw new MojoExecutionException(e.getMessage(), e);
        }
    }

    abstract void run() throws IOException, MojoExecutionException, MojoFailureException;

    /** @return the project's output directory, followed by the jars and directories of its compile dependencies */
    final List<Path> classpath() throws MojoExecutionException {
        List<Path> classpath = new ArrayList<>();
        classpath.add(outputDirectory());
        classpath.addAll(dependencies());
        return classpath;
    }

    /** @return the jars and directories of the compile dependencies, without the project's output directory */
    final List<Path> dependencies() throws MojoExecutionException {
        try {
            Path output = outputDirectory();
            List<Path> dependencies = new ArrayList<>();
            for (String element : project.getCompileClasspathElements()) {
                Path path = Path.of(element).toAbsolutePath().normalize();
                if (!path.equals(output)) {
                    dependencies.add(path);
                }
            }
            return dependencies;
        } catch (DependencyResolutionRequiredException e) {
            throw new MojoExecutionException("Unable to resolve the compile classpath: " + e.getMessage(), e);
        }
    }

    /** @return the application's catalogs, with sources relative to the project directory for readable messages */
    final List<CatalogFile> applicationCatalogs(Path catalogDirectory) throws IOException {
        return CatalogFiles.fromDirectory(catalogDirectory).stream()
                .map(file -> new CatalogFile(relative(Path.of(file.source())).toString(), file.locale(), file.messages(),
                        file.nonStringKeys()))
                .toList();
    }

    /** @return the path relative to the project directory, if it's inside */
    final Path relative(Path path) {
        Path basedir = project.getBasedir().toPath().toAbsolutePath().normalize();
        Path absolute = path.toAbsolutePath().normalize();
        return absolute.startsWith(basedir) ? basedir.relativize(absolute) : absolute;
    }

    private Path outputDirectory() {
        return Path.of(project.getBuild().getOutputDirectory()).toAbsolutePath().normalize();
    }

    /**
     * @return the validated namespaces, empty if none are configured
     * @throws MojoExecutionException if a namespace is invalid
     */
    static Set<String> namespaces(List<String> configured) throws MojoExecutionException {
        Set<String> namespaces = new TreeSet<>();
        if (configured != null) {
            for (String namespace : configured) {
                String trimmed = namespace == null ? "" : namespace.trim();
                if (!MessageValidator.isValidNamespace(trimmed)) {
                    throw new MojoExecutionException("Invalid namespace '" + namespace
                            + "' in <namespaces>: it must match [a-z][a-z0-9]*");
                }
                namespaces.add(trimmed);
            }
        }
        return namespaces;
    }
}
