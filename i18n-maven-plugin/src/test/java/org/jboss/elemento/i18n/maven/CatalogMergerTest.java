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

import java.nio.file.Path;
import java.util.List;
import java.util.Map;

import org.junit.jupiter.api.Test;

import static org.jboss.elemento.i18n.maven.Fixtures.catalog;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

class CatalogMergerTest {

    private static final Path CATALOGS = Path.of("src/main/i18n");

    @Test
    void mergesArtifactsAndApplication() {
        MergeResult result = CatalogMerger.merge(
                List.of(catalog("widgets-de.jar", "de", Map.of("widgets.Table.empty", "Keine Ergebnisse")),
                        catalog("widgets-fr.jar", "fr", Map.of("widgets.Table.empty", "Aucun résultat"))),
                List.of(catalog("de.json", "de", Map.of("app.Messages.title", "Titel"))), CATALOGS);

        assertEquals(Map.of("de", Map.of("widgets.Table.empty", "Keine Ergebnisse", "app.Messages.title", "Titel"),
                "fr", Map.of("widgets.Table.empty", "Aucun résultat")), result.catalogs());
        assertTrue(result.conflicts().isEmpty());
        assertTrue(result.overrides().isEmpty());
    }

    @Test
    void applicationOverridesArtifacts() {
        MergeResult result = CatalogMerger.merge(
                List.of(catalog("widgets-de.jar", "de", Map.of("widgets.Table.empty", "Keine Ergebnisse"))),
                List.of(catalog("de.json", "de", Map.of("widgets.Table.empty", "Nichts gefunden"))), CATALOGS);

        assertEquals(Map.of("widgets.Table.empty", "Nichts gefunden"), result.catalogs().get("de"));
        assertEquals(List.of("de.json overrides 'widgets.Table.empty' of widgets-de.jar"), result.overrides());
    }

    @Test
    void identicalTextsOfTheApplicationAreNoOverride() {
        MergeResult result = CatalogMerger.merge(
                List.of(catalog("widgets-de.jar", "de", Map.of("widgets.Table.empty", "Keine Ergebnisse"))),
                List.of(catalog("de.json", "de", Map.of("widgets.Table.empty", "Keine Ergebnisse"))), CATALOGS);

        assertTrue(result.overrides().isEmpty());
        assertEquals(Map.of("widgets.Table.empty", "Keine Ergebnisse"), result.catalogs().get("de"));
    }

    @Test
    void differentTranslationsOfTwoArtifactsAreAConflict() {
        MergeResult result = CatalogMerger.merge(
                List.of(catalog("widgets-de.jar", "de", Map.of("widgets.Table.empty", "Keine Ergebnisse")),
                        catalog("acme-de.jar", "de", Map.of("widgets.Table.empty", "Nichts gefunden"))),
                List.of(), CATALOGS);

        assertEquals(1, result.conflicts().size());
        String conflict = result.conflicts().get(0);
        assertTrue(conflict.contains("Conflicting translations of 'widgets.Table.empty' for locale 'de'"), conflict);
        assertTrue(conflict.contains("\"Keine Ergebnisse\" in widgets-de.jar"), conflict);
        assertTrue(conflict.contains("\"Nichts gefunden\" in acme-de.jar"), conflict);
        assertTrue(conflict.contains("Define 'widgets.Table.empty' in " + CATALOGS.resolve("de.json")), conflict);
        assertTrue(result.catalogs().get("de").isEmpty());
    }

    @Test
    void conflictsPointToTheApplicationsCatalogOfTheLocale() {
        MergeResult result = CatalogMerger.merge(
                List.of(catalog("widgets-de.jar", "de", Map.of("widgets.Table.empty", "Keine Ergebnisse")),
                        catalog("acme-de.jar", "de", Map.of("widgets.Table.empty", "Nichts gefunden"))),
                List.of(catalog("src/main/i18n/de.arb", "de", Map.of("app.Messages.title", "Titel"))), CATALOGS);

        assertEquals(1, result.conflicts().size());
        String conflict = result.conflicts().get(0);
        assertTrue(conflict.contains("Define 'widgets.Table.empty' in src/main/i18n/de.arb"), conflict);
    }

    @Test
    void identicalTranslationsAreNoConflict() {
        MergeResult result = CatalogMerger.merge(
                List.of(catalog("widgets-de.jar", "de", Map.of("widgets.Table.empty", "Keine Ergebnisse")),
                        catalog("acme-de.jar", "de", Map.of("widgets.Table.empty", "Keine Ergebnisse"))),
                List.of(), CATALOGS);

        assertTrue(result.conflicts().isEmpty());
        assertEquals(Map.of("widgets.Table.empty", "Keine Ergebnisse"), result.catalogs().get("de"));
    }

    @Test
    void applicationResolvesConflicts() {
        MergeResult result = CatalogMerger.merge(
                List.of(catalog("widgets-de.jar", "de", Map.of("widgets.Table.empty", "Keine Ergebnisse")),
                        catalog("acme-de.jar", "de", Map.of("widgets.Table.empty", "Nichts gefunden"))),
                List.of(catalog("de.json", "de", Map.of("widgets.Table.empty", "Leer"))), CATALOGS);

        assertTrue(result.conflicts().isEmpty());
        assertEquals(Map.of("widgets.Table.empty", "Leer"), result.catalogs().get("de"));
        assertEquals(List.of("de.json overrides 'widgets.Table.empty' of widgets-de.jar, acme-de.jar"), result.overrides());
    }

    @Test
    void warnsAboutNonStringValues() {
        MergeResult result = CatalogMerger.merge(List.of(),
                List.of(new CatalogFile("de.json", "de", Map.of(), List.of("count"))), CATALOGS);

        assertEquals(List.of("de.json: ignored 'count', its value is not a string"), result.warnings());
    }

    @Test
    void rejectsSeveralApplicationCatalogsForOneLocale() {
        MergeResult result = CatalogMerger.merge(List.of(),
                List.of(catalog("de-ch.json", "de-CH", Map.of()), catalog("de-CH.json", "de-CH", Map.of())), CATALOGS);

        assertEquals(List.of("Several catalogs for locale 'de-CH': [de-ch.json, de-CH.json]"), result.conflicts());
    }
}
