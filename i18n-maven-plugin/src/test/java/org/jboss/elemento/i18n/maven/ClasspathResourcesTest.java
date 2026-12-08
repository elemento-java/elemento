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
import java.util.List;
import java.util.Map;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import static org.jboss.elemento.i18n.maven.Fixtures.directory;
import static org.jboss.elemento.i18n.maven.Fixtures.jar;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

class ClasspathResourcesTest {

    private static final String DIR = "META-INF/elemento-i18n";

    @Test
    void findsJsonFilesInDirectoriesAndJarsInClasspathOrder(@TempDir Path temp) throws IOException {
        Path classes = directory(temp.resolve("classes"), Map.of(DIR + "/b.json", "{\"b\":1}", DIR + "/a.json", "{}"));
        Path jar = jar(temp.resolve("lib.jar"), Map.of(DIR + "/c.json", "{\"c\":\"ü\"}"));

        List<JsonResource> resources = ClasspathResources.find(List.of(jar, classes), DIR);

        assertEquals(List.of("c.json", "a.json", "b.json"), resources.stream().map(JsonResource::name).toList());
        assertEquals("lib.jar!/" + DIR + "/c.json", resources.get(0).source());
        assertEquals("{\"c\":\"ü\"}", resources.get(0).content());
        assertEquals(classes.resolve(DIR + "/a.json").toString(), resources.get(1).source());
        assertEquals("c", resources.get(0).baseName());
    }

    @Test
    void ignoresSubdirectoriesAndOtherFiles(@TempDir Path temp) throws IOException {
        Map<String, String> files = Map.of(DIR + "/catalogs/de.json", "{}", DIR + "/readme.txt", "",
                "META-INF/other.json", "{}", DIR + "/app.Messages.json", "{}");
        Path classes = directory(temp.resolve("classes"), files);
        Path jar = jar(temp.resolve("lib.jar"), files);

        List<JsonResource> resources = ClasspathResources.find(List.of(classes, jar), DIR);

        assertEquals(List.of("app.Messages.json", "app.Messages.json"),
                resources.stream().map(JsonResource::name).toList());
    }

    @Test
    void matchesTheExtensionCaseInsensitively(@TempDir Path temp) throws IOException {
        Path classes = directory(temp.resolve("classes"), Map.of(DIR + "/de.JSON", "{}"));
        Path jar = jar(temp.resolve("lib.jar"), Map.of(DIR + "/fr.Json", "{}"));

        List<JsonResource> resources = ClasspathResources.find(List.of(classes, jar), DIR);

        assertEquals(List.of("de", "fr"), resources.stream().map(JsonResource::baseName).toList());
    }

    @Test
    void findsOnlyTheGivenExtensions(@TempDir Path temp) throws IOException {
        Path classes = directory(temp.resolve("classes"), Map.of(DIR + "/de.json", "{}", DIR + "/fr.arb", "{}",
                DIR + "/it.ARB", "{}", DIR + "/es.txt", ""));

        List<JsonResource> json = ClasspathResources.find(List.of(classes), DIR);
        List<JsonResource> catalogs = ClasspathResources.find(List.of(classes), DIR, ClasspathResources.CATALOG_EXTENSIONS);

        assertEquals(List.of("de.json"), json.stream().map(JsonResource::name).toList());
        assertEquals(List.of("de.json", "fr.arb", "it.ARB"), catalogs.stream().map(JsonResource::name).toList());
        assertEquals(List.of("de", "fr", "it"), catalogs.stream().map(JsonResource::baseName).toList());
        assertEquals(List.of(false, true, true), catalogs.stream().map(JsonResource::isArb).toList());
    }

    @Test
    void skipsMissingRoots(@TempDir Path temp) throws IOException {
        assertTrue(ClasspathResources.find(List.of(temp.resolve("missing"), temp.resolve("missing.jar")), DIR).isEmpty());
        assertTrue(ClasspathResources.find(List.of(temp), DIR).isEmpty());
    }
}
