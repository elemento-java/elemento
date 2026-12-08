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
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import java.util.Map;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import static org.jboss.elemento.i18n.maven.Fixtures.directory;
import static org.jboss.elemento.i18n.maven.Fixtures.jar;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class CatalogFilesTest {

    @Test
    void readsStringsAndCollectsNonStringValues(@TempDir Path temp) throws IOException {
        directory(temp, Map.of("de.json", "{\"b\": \"B\", \"a\": \"Ä\", \"n\": 1, \"o\": {}, \"x\": null}"));

        List<CatalogFile> catalogs = CatalogFiles.fromDirectory(temp);

        assertEquals(1, catalogs.size());
        CatalogFile catalog = catalogs.get(0);
        assertEquals("de", catalog.locale());
        assertEquals(Map.of("a", "Ä", "b", "B"), catalog.messages());
        assertEquals(List.of("n", "o", "x"), catalog.nonStringKeys());
        assertEquals(temp.resolve("de.json").toString(), catalog.source());
    }

    @Test
    void canonicalizesTheLocaleOfTheFileName(@TempDir Path temp) throws IOException {
        directory(temp, Map.of("de-ch.json", "{}", "zh-hant-tw.json", "{}"));

        assertEquals(List.of("de-CH", "zh-Hant-TW"), CatalogFiles.fromDirectory(temp).stream()
                .map(CatalogFile::locale).toList());
    }

    @Test
    void rejectsIllFormedLocales(@TempDir Path temp) throws IOException {
        directory(temp, Map.of("de_CH.json", "{}"));

        I18nBuildException e = assertThrows(I18nBuildException.class, () -> CatalogFiles.fromDirectory(temp));

        assertTrue(e.getMessage().contains("'de_CH' is not a well-formed language tag"), e.getMessage());
    }

    @Test
    void rejectsMalformedJson(@TempDir Path temp) throws IOException {
        Files.writeString(temp.resolve("de.json"), "{\"a\": ", StandardCharsets.UTF_8);

        I18nBuildException e = assertThrows(I18nBuildException.class, () -> CatalogFiles.fromDirectory(temp));

        assertTrue(e.getMessage().contains("Malformed catalog") && e.getMessage().contains("de.json"), e.getMessage());
    }

    @Test
    void rejectsCatalogsThatAreNoObjects(@TempDir Path temp) throws IOException {
        directory(temp, Map.of("de.json", "[\"a\"]"));

        I18nBuildException e = assertThrows(I18nBuildException.class, () -> CatalogFiles.fromDirectory(temp));

        assertTrue(e.getMessage().contains("expected a JSON object"), e.getMessage());
    }

    @Test
    void readsCatalogArtifacts(@TempDir Path temp) throws IOException {
        Path jar = jar(temp.resolve("widgets-de.jar"), Map.of("META-INF/elemento-i18n/catalogs/de.json",
                "{\"widgets.Table.empty\": \"Keine Ergebnisse\"}", "META-INF/elemento-i18n/widgets.Table.json", "{}"));

        List<CatalogFile> catalogs = CatalogFiles.fromArtifacts(List.of(jar));

        assertEquals(1, catalogs.size());
        assertEquals(Map.of("widgets.Table.empty", "Keine Ergebnisse"), catalogs.get(0).messages());
        assertTrue(catalogs.get(0).source().endsWith("widgets-de.jar!/META-INF/elemento-i18n/catalogs/de.json"));
    }

    @Test
    void readsArbAndIgnoresMetadata(@TempDir Path temp) throws IOException {
        directory(temp, Map.of("de.arb", "{\"@@locale\": \"de\", \"@@last_modified\": \"2026-12-08\", \"a\": \"A\", "
                + "\"@a\": {\"description\": \"The letter A\", \"placeholders\": {}}}"));

        List<CatalogFile> catalogs = CatalogFiles.fromDirectory(temp);

        assertEquals(1, catalogs.size());
        assertEquals("de", catalogs.get(0).locale());
        assertEquals(Map.of("a", "A"), catalogs.get(0).messages());
        assertEquals(List.of(), catalogs.get(0).nonStringKeys());
    }

    @Test
    void doesNotIgnoreMetadataInFlatCatalogs(@TempDir Path temp) throws IOException {
        directory(temp, Map.of("de.json", "{\"a\": \"A\", \"@a\": {}}"));

        assertEquals(List.of("@a"), CatalogFiles.fromDirectory(temp).get(0).nonStringKeys());
    }

    @Test
    void readsArbWithoutLocale(@TempDir Path temp) throws IOException {
        directory(temp, Map.of("de-CH.arb", "{\"a\": \"A\"}"));

        assertEquals("de-CH", CatalogFiles.fromDirectory(temp).get(0).locale());
    }

    @Test
    void acceptsArbLocalesWithUnderscores(@TempDir Path temp) throws IOException {
        directory(temp, Map.of("de-AT.arb", "{\"@@locale\": \"de_AT\"}"));

        assertEquals("de-AT", CatalogFiles.fromDirectory(temp).get(0).locale());
    }

    @Test
    void rejectsArbLocalesThatDoNotMatchTheFileName(@TempDir Path temp) throws IOException {
        directory(temp, Map.of("de.arb", "{\"@@locale\": \"fr\"}"));

        I18nBuildException e = assertThrows(I18nBuildException.class, () -> CatalogFiles.fromDirectory(temp));

        assertTrue(e.getMessage().contains("'@@locale' is 'fr', but the file name says 'de'"), e.getMessage());
        assertTrue(e.getMessage().contains("de.arb"), e.getMessage());
    }

    @Test
    void rejectsArbLocalesThatAreNoStrings(@TempDir Path temp) throws IOException {
        directory(temp, Map.of("de.arb", "{\"@@locale\": 1}"));

        I18nBuildException e = assertThrows(I18nBuildException.class, () -> CatalogFiles.fromDirectory(temp));

        assertTrue(e.getMessage().contains("'@@locale' is 1, but the file name says 'de'"), e.getMessage());
    }

    @Test
    void rejectsTwoCatalogsForTheSameLocaleInADirectory(@TempDir Path temp) throws IOException {
        directory(temp, Map.of("de.json", "{}", "de.arb", "{}", "fr.json", "{}"));

        I18nBuildException e = assertThrows(I18nBuildException.class, () -> CatalogFiles.fromDirectory(temp));

        assertTrue(e.getMessage().contains("Two catalogs for locale 'de'"), e.getMessage());
        assertTrue(e.getMessage().contains(temp.resolve("de.arb").toString())
                && e.getMessage().contains(temp.resolve("de.json").toString()), e.getMessage());
    }

    @Test
    void rejectsTwoCatalogsForTheSameLocaleInAnArtifact(@TempDir Path temp) throws IOException {
        Path jar = jar(temp.resolve("widgets-de.jar"), Map.of("META-INF/elemento-i18n/catalogs/de.json", "{}",
                "META-INF/elemento-i18n/catalogs/de.arb", "{}"));

        I18nBuildException e = assertThrows(I18nBuildException.class, () -> CatalogFiles.fromArtifacts(List.of(jar)));

        assertTrue(e.getMessage().contains("Two catalogs for locale 'de'"), e.getMessage());
        assertTrue(e.getMessage().contains("widgets-de.jar!/META-INF/elemento-i18n/catalogs/de.arb"), e.getMessage());
    }

    @Test
    void readsTheSameLocaleFromDifferentArtifacts(@TempDir Path temp) throws IOException {
        Path widgets = jar(temp.resolve("widgets-de.jar"), Map.of("META-INF/elemento-i18n/catalogs/de.json", "{}"));
        Path extras = jar(temp.resolve("extras-de.jar"), Map.of("META-INF/elemento-i18n/catalogs/de.arb", "{}"));

        List<CatalogFile> catalogs = CatalogFiles.fromArtifacts(List.of(widgets, extras));

        assertEquals(List.of("de", "de"), catalogs.stream().map(CatalogFile::locale).toList());
    }

    @Test
    void hasNoCatalogsIfTheDirectoryDoesNotExist(@TempDir Path temp) throws IOException {
        assertTrue(CatalogFiles.fromDirectory(temp.resolve("src/main/i18n")).isEmpty());
    }

    @Test
    void detectsEnglishCatalogs() {
        assertTrue(Fixtures.catalog("en.json", "en", Map.of()).isEnglish());
        assertTrue(Fixtures.catalog("en-GB.json", "en-GB", Map.of()).isEnglish());
        assertFalse(Fixtures.catalog("eo.json", "eo", Map.of()).isEnglish());
    }

    @Test
    void onlyPlainEnglishIsCompiledIn() {
        assertTrue(Fixtures.catalog("en.json", "en", Map.of()).isCompiledIn());
        assertFalse(Fixtures.catalog("en-GB.json", "en-GB", Map.of()).isCompiledIn());
        assertFalse(Fixtures.catalog("en-XA.json", "en-XA", Map.of()).isCompiledIn());
    }
}
