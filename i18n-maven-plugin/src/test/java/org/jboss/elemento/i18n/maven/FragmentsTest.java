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
import java.util.Set;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import static org.jboss.elemento.i18n.maven.Fixtures.directory;
import static org.jboss.elemento.i18n.maven.Fixtures.fragment;
import static org.jboss.elemento.i18n.maven.Fixtures.jar;
import static org.jboss.elemento.i18n.maven.Fixtures.message;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class FragmentsTest {

    private static final String DIR = "META-INF/elemento-i18n/";

    @Test
    void loadsFragmentsOfDirectoriesAndJars(@TempDir Path temp) throws IOException {
        Path classes = directory(temp.resolve("classes"), Map.of(DIR + "app.AppMessages.json",
                fragment("app", "AppMessages", message("app.AppMessages.title", "Title"),
                        message("app.AppMessages.items", "{count} items", "count"))));
        Path library = jar(temp.resolve("widgets.jar"), Map.of(DIR + "widgets.Table.json",
                fragment("widgets", "Table", message("widgets.Table.empty", "No results"))));

        Fragments fragments = Fragments.load(List.of(classes, library));

        assertEquals(List.of("app.AppMessages.items", "app.AppMessages.title", "widgets.Table.empty"),
                List.copyOf(fragments.messages().keySet()));
        assertEquals(List.of("count"), fragments.messages().get("app.AppMessages.items").arguments());
        assertEquals(Map.of("widgets.Table.empty", "No results"), fragments.english(Set.of("widgets")));
        assertEquals(3, fragments.english(Set.of()).size());
    }

    @Test
    void rejectsDuplicateBundlesAndNamesBothSources(@TempDir Path temp) throws IOException {
        String json = fragment("app", "Messages", message("app.Messages.title", "Title"));
        Path first = jar(temp.resolve("first.jar"), Map.of(DIR + "app.Messages.json", json));
        Path second = jar(temp.resolve("second.jar"), Map.of(DIR + "app.Messages.json", json));

        I18nBuildException e = assertThrows(I18nBuildException.class, () -> Fragments.load(List.of(first, second)));

        assertTrue(e.getMessage().contains("Duplicate message bundle app.Messages"), e.getMessage());
        assertTrue(e.getMessage().contains("first.jar!/") && e.getMessage().contains("second.jar!/"), e.getMessage());
    }

    @Test
    void rejectsMalformedFragmentsAndNamesTheSource(@TempDir Path temp) throws IOException {
        Path classes = directory(temp.resolve("classes"), Map.of(DIR + "app.Broken.json", "{\"namespace\": \"app\"}"));

        I18nBuildException e = assertThrows(I18nBuildException.class, () -> Fragments.load(List.of(classes)));

        assertTrue(e.getMessage().contains("app.Broken.json"), e.getMessage());
    }

    @Test
    void extractsTheNamespaceOfAKey() {
        assertEquals("widgets", Fragments.namespace("widgets.Table.empty"));
    }
}
