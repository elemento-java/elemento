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
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import static org.jboss.elemento.i18n.maven.Fixtures.catalog;
import static org.jboss.elemento.i18n.maven.Fixtures.directory;
import static org.jboss.elemento.i18n.maven.Fixtures.fragment;
import static org.jboss.elemento.i18n.maven.Fixtures.message;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

class CatalogValidatorTest {

    private static final String TITLE = "app.AppMessages.title";
    private static final String ITEMS = "app.AppMessages.items";
    private static final String EMPTY = "widgets.Table.empty";
    private static final Map<String, String> COMPLETE = Map.of(TITLE, "Titel", ITEMS,
            "{count, plural, one {# Eintrag} other {# Einträge}}", EMPTY, "Keine Ergebnisse");

    private Fragments fragments;

    @BeforeEach
    void loadFragments(@TempDir Path temp) throws IOException {
        Path classes = directory(temp, Map.of(
                "META-INF/elemento-i18n/app.AppMessages.json", fragment("app", "AppMessages",
                        message(TITLE, "Title"), message(ITEMS, "{count, plural, one {# item} other {# items}}", "count")),
                "META-INF/elemento-i18n/widgets.Table.json", fragment("widgets", "Table", message(EMPTY, "No results"))));
        fragments = Fragments.load(List.of(classes));
    }

    @Test
    void acceptsCompleteValidCatalogs() {
        ValidationReport report = validate(Set.of(), List.of(catalog("de.json", "de", COMPLETE)), List.of(), false);

        assertEquals(List.of(), report.errors());
        assertEquals(List.of(), report.warnings());
    }

    @Test
    void reportsOrphanedKeys() {
        ValidationReport report = validate(Set.of(), List.of(catalog("de.json", "de",
                with(COMPLETE, "app.AppMessages.removed", "Entfernt"))), List.of(), false);

        assertEquals(List.of("de.json: orphaned key 'app.AppMessages.removed': there's no such message "
                + "(renamed or removed?)"), report.errors());
    }

    @Test
    void reportsKeysOfOtherNamespacesAsOrphaned() {
        ValidationReport report = validate(Set.of("widgets"), List.of(catalog("de.json", "de",
                Map.of(EMPTY, "Keine Ergebnisse", TITLE, "Titel"))), List.of(), false);

        assertEquals(List.of("de.json: '" + TITLE + "' belongs to namespace 'app', which this build doesn't translate "
                + "(namespaces: [widgets])"), report.errors());
        assertEquals(List.of(), report.warnings());
    }

    @Test
    void reportsInvalidTranslations() {
        ValidationReport report = validate(Set.of(), List.of(catalog("de.json", "de", with(with(COMPLETE,
                ITEMS, "{count, plural, one {# Eintrag}"), TITLE, "Titel {name}"))), List.of(), false);

        assertEquals(2, report.errors().size(), report.errors().toString());
        assertTrue(report.errors().stream().anyMatch(error -> error.startsWith("de.json: " + ITEMS + ": ")
                && error.contains("syntax")), report.errors().toString());
        assertTrue(report.errors().stream().anyMatch(error -> error.startsWith("de.json: " + TITLE + ": ")
                && error.contains("Unknown argument 'name'")), report.errors().toString());
    }

    @Test
    void warnsAboutDateArgumentsWithoutStyle() {
        ValidationReport report = validate(Set.of(), List.of(catalog("de.json", "de", with(COMPLETE, TITLE,
                "Stand {when, date}"))), List.of(), false);

        assertEquals(1, report.errors().size(), report.errors().toString()); // 'when' is no argument of the title
        report = validate(Set.of(), List.of(catalog("de.json", "de", with(COMPLETE, ITEMS,
                "{count, plural, other {# Einträge, Stand {count, time}}}"))), List.of(), false);

        assertEquals(List.of(), report.errors());
        assertEquals(1, report.warnings().size(), report.warnings().toString());
        assertTrue(report.warnings().get(0).startsWith("de.json: " + ITEMS + ": Argument 'count' has no time style"));
    }

    @Test
    void reportsNonStringValues() {
        ValidationReport report = validate(Set.of(), List.of(new CatalogFile("de.json", "de", COMPLETE,
                List.of("app.AppMessages.count"))), List.of(), false);

        assertEquals(List.of("de.json: 'app.AppMessages.count' is not a string"), report.errors());
    }

    @Test
    void missingTranslationsAreWarnings() {
        ValidationReport report = validate(Set.of(), List.of(catalog("de.json", "de", Map.of(TITLE, "Titel"))),
                List.of(), false);

        assertEquals(List.of(), report.errors());
        assertEquals(List.of("Locale 'de' is missing 2 of 3 translations:\n    " + ITEMS + "\n    " + EMPTY),
                report.warnings());
    }

    @Test
    void missingTranslationsAreErrorsWithFailOnMissing() {
        ValidationReport report = validate(Set.of(), List.of(catalog("de.json", "de", Map.of(TITLE, "Titel"))),
                List.of(), true);

        assertEquals(List.of(), report.warnings());
        assertEquals(1, report.errors().size());
        assertTrue(report.errors().get(0).startsWith("Locale 'de' is missing 2 of 3 translations"));
    }

    @Test
    void missingTranslationsOnlyCountTheConfiguredNamespaces() {
        ValidationReport report = validate(Set.of("widgets"), List.of(catalog("de.json", "de",
                Map.of(EMPTY, "Keine Ergebnisse"))), List.of(), true);

        assertEquals(List.of(), report.errors());
    }

    @Test
    void translationsOfLessSpecificLocalesAndArtifactsAreNotMissing() {
        ValidationReport report = validate(Set.of(),
                List.of(catalog("de.json", "de", Map.of(TITLE, "Titel", ITEMS, "{count} Einträge")),
                        catalog("de-AT.json", "de-AT", Map.of(TITLE, "Überschrift"))),
                List.of(catalog("widgets-de.jar", "de", Map.of(EMPTY, "Keine Ergebnisse"))), true);

        assertEquals(List.of(), report.errors());
    }

    @Test
    void warnsAboutEnglishCatalogs() {
        ValidationReport report = validate(Set.of(), List.of(catalog("en.json", "en", Map.of(TITLE, "Title"))),
                List.of(), true);

        assertEquals(List.of(), report.errors());
        assertEquals(List.of("en.json is never loaded: English texts are compiled into the message bundles"),
                report.warnings());
    }

    @Test
    void validatesCatalogsOfEnglishVariants() {
        ValidationReport report = validate(Set.of(), List.of(catalog("en-GB.json", "en-GB",
                Map.of(TITLE, "Colour {name}", "app.AppMessages.removed", "Removed"))), List.of(), true);

        assertEquals(2, report.errors().size(), report.errors().toString());
        assertTrue(report.errors().stream().anyMatch(error -> error.startsWith("en-GB.json: orphaned key")));
        assertTrue(report.errors().stream().anyMatch(error -> error.startsWith("en-GB.json: " + TITLE + ": ")));
    }

    @Test
    void englishVariantsAreNeverIncomplete() {
        ValidationReport report = validate(Set.of(), List.of(catalog("en-GB.json", "en-GB", Map.of(TITLE, "Title"))),
                List.of(), true);

        assertEquals(List.of(), report.errors());
        assertEquals(List.of(), report.warnings());
    }

    @Test
    void problemsOfArtifactsAreWarnings() {
        ValidationReport report = validate(Set.of(), List.of(catalog("de.json", "de", Map.of(TITLE, "Titel",
                ITEMS, "{count} Einträge"))), List.of(catalog("widgets-de.jar", "de", Map.of(EMPTY, "Keine {results}",
                "widgets.Table.gone", "Weg"))), true);

        assertEquals(List.of(), report.errors());
        assertEquals(2, report.warnings().size(), report.warnings().toString());
        assertTrue(report.warnings()
                .contains("widgets-de.jar: unknown key 'widgets.Table.gone' (a different library version?)"));
        assertTrue(report.warnings().stream().anyMatch(warning -> warning.startsWith("widgets-de.jar: " + EMPTY + ": ")
                && warning.endsWith("(override it in your catalog)")), report.warnings().toString());
    }

    @Test
    void ignoresProblemsOfArtifactsTheApplicationOverrides() {
        ValidationReport report = validate(Set.of(), List.of(catalog("de.json", "de", COMPLETE)),
                List.of(catalog("widgets-de.jar", "de", Map.of(EMPTY, "Keine {results}"))), true);

        assertEquals(List.of(), report.errors());
        assertEquals(List.of(), report.warnings());
    }

    @Test
    void buildsTheFallbackChain() {
        assertEquals(Set.of("zh-Hant-TW", "zh-Hant", "zh"), CatalogValidator.fallbackChain("zh-Hant-TW"));
        assertEquals(Set.of("de"), CatalogValidator.fallbackChain("de"));
    }

    private ValidationReport validate(Set<String> namespaces, List<CatalogFile> application,
            List<CatalogFile> artifacts, boolean failOnMissing) {
        return CatalogValidator.validate(fragments, namespaces, application, artifacts, failOnMissing);
    }

    private static Map<String, String> with(Map<String, String> catalog, String key, String text) {
        Map<String, String> copy = new HashMap<>(catalog);
        copy.put(key, text);
        return copy;
    }
}
