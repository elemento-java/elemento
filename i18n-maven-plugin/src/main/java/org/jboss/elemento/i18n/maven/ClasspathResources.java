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
import java.io.InputStream;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.List;
import java.util.stream.Stream;
import java.util.zip.ZipEntry;
import java.util.zip.ZipFile;

/**
 * Finds the {@code *.json} files directly inside a directory (not in subdirectories) of classpath roots. A root is a
 * directory or a jar; roots that don't exist are skipped. Directories and jars are read directly, not through class
 * loader URLs.
 */
public final class ClasspathResources {

    static final String JSON = ".json";

    /**
     * @param roots     directories and jars, in classpath order
     * @param directory the directory inside the roots, e.g. {@code META-INF/elemento-i18n}
     * @return the JSON files, in classpath order, sorted by name per root
     */
    public static List<JsonResource> find(List<Path> roots, String directory) throws IOException {
        List<JsonResource> resources = new ArrayList<>();
        for (Path root : roots) {
            if (Files.isDirectory(root)) {
                resources.addAll(fromDirectory(root.resolve(directory)));
            } else if (Files.isRegularFile(root)) {
                resources.addAll(fromJar(root, directory));
            }
        }
        return Collections.unmodifiableList(resources);
    }

    /** @return the JSON files directly inside the directory, sorted by name; none if the directory doesn't exist */
    static List<JsonResource> fromDirectory(Path directory) throws IOException {
        if (!Files.isDirectory(directory)) {
            return List.of();
        }
        List<JsonResource> resources = new ArrayList<>();
        try (Stream<Path> files = Files.list(directory)) {
            for (Path file : files.filter(Files::isRegularFile)
                    .filter(file -> isJson(file.getFileName().toString()))
                    .sorted(Comparator.comparing(file -> file.getFileName().toString()))
                    .toList()) {
                resources.add(new JsonResource(file.toString(), file.getFileName().toString(),
                        Files.readString(file, StandardCharsets.UTF_8)));
            }
        }
        return resources;
    }

    private static List<JsonResource> fromJar(Path jar, String directory) throws IOException {
        String prefix = directory.endsWith("/") ? directory : directory + "/";
        List<JsonResource> resources = new ArrayList<>();
        try (ZipFile zip = new ZipFile(jar.toFile(), StandardCharsets.UTF_8)) {
            List<? extends ZipEntry> entries = zip.stream()
                    .filter(entry -> !entry.isDirectory())
                    .filter(entry -> isDirectChild(entry.getName(), prefix))
                    .sorted(Comparator.comparing(ZipEntry::getName))
                    .toList();
            for (ZipEntry entry : entries) {
                try (InputStream in = zip.getInputStream(entry)) {
                    // the jar's file name identifies the artifact; its path in the local repository is noise
                    resources.add(new JsonResource(jar.getFileName() + "!/" + entry.getName(),
                            entry.getName().substring(prefix.length()),
                            new String(in.readAllBytes(), StandardCharsets.UTF_8)));
                }
            }
        } catch (IOException e) {
            throw new IOException("Unable to read " + jar + ": " + e.getMessage(), e);
        }
        return resources;
    }

    private static boolean isDirectChild(String name, String prefix) {
        return name.startsWith(prefix) && isJson(name) && name.indexOf('/', prefix.length()) == -1;
    }

    /** Case-insensitive, so that {@code de.JSON} created on a case-insensitive file system isn't silently skipped. */
    private static boolean isJson(String name) {
        return name.regionMatches(true, name.length() - JSON.length(), JSON, 0, JSON.length());
    }

    private ClasspathResources() {
    }
}
