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
package org.jboss.elemento.i18n;

import java.util.List;
import java.util.Optional;

import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

class LocalesTest {

    // ------------------------------------------------------ canonical

    @ParameterizedTest
    @CsvSource({
            "de-CH, de-CH",
            "de-ch, de-CH",
            "DE-at, de-AT",
            "de_AT, de-AT",
            "' de ', de",
            "zh-hant-tw, zh-Hant-TW",
            "en, en",
    })
    void canonicalizesValidTags(String tag, String expected) {
        assertEquals(Optional.of(expected), Locales.canonical(tag));
    }

    @ParameterizedTest
    @CsvSource(value = {"''", "'   '", "!!", "x", "de--AT", "-de", "de-", "123"}, nullValues = "NULL")
    void rejectsMalformedTags(String tag) {
        assertTrue(Locales.canonical(tag).isEmpty());
    }

    @Test
    void rejectsNullTag() {
        assertTrue(Locales.canonical(null).isEmpty());
    }

    // ------------------------------------------------------ requested

    @Test
    void usesTheRequestedLocaleIfValid() {
        assertEquals("de-AT", Locales.requested("de_AT", "fr"));
    }

    @Test
    void fallsBackToTheBrowserLanguageForMalformedRequests() {
        assertEquals("fr-CA", Locales.requested("!!", "fr-CA"));
        assertEquals("fr-CA", Locales.requested("", "fr-CA"));
        assertEquals("fr-CA", Locales.requested(null, "fr-CA"));
    }

    @Test
    void fallsBackToEnglishIfTheBrowserLanguageIsMalformedToo() {
        assertEquals("en", Locales.requested("!!", "??"));
        assertEquals("en", Locales.requested(null, null));
    }

    // ------------------------------------------------------ resolve

    @Test
    void resolvesFromMostToLeastSpecific() {
        assertEquals(List.of("de-AT", "de"), Locales.resolve("de-AT", List.of("de", "de-AT", "fr")));
    }

    @Test
    void resolvesTheLanguageIfTheRegionIsNotAvailable() {
        assertEquals(List.of("de"), Locales.resolve("de-CH", List.of("de", "fr")));
    }

    @Test
    void resolvesScriptAndRegionSubtagsStepByStep() {
        assertEquals(List.of("zh-Hant", "zh"), Locales.resolve("zh-Hant-TW", List.of("zh", "zh-Hant")));
    }

    @Test
    void ignoresUnicodeExtensionsWhenResolving() {
        assertEquals(List.of("de"), Locales.resolve("de-CH-u-nu-latn", List.of("de")));
    }

    @Test
    void returnsTheAvailableLocalesAsGiven() {
        assertEquals(List.of("de_at", "DE"), Locales.resolve("de-AT", List.of("DE", "de_at")));
    }


    @Test
    void resolvesEachLocaleOnlyOnceEvenIfSpelledDifferently() {
        assertEquals(List.of("de-AT", "de"), Locales.resolve("de-AT", List.of("de-AT", "de_AT", "de", "DE")));
    }

    @Test
    void resolvesNothingForEnglish() {
        assertEquals(List.of(), Locales.resolve("en", List.of("en", "de")));
        assertEquals(List.of(), Locales.resolve("en-GB", List.of("en", "de")));
    }

    @Test
    void resolvesCatalogsOfEnglishVariants() {
        assertEquals(List.of("en-GB"), Locales.resolve("en-GB", List.of("en", "en-GB", "de")));
        assertEquals(List.of("en-XA"), Locales.resolve("en-XA", List.of("en-XA")));
        assertEquals(List.of("en-GB"), Locales.resolve("en-GB-u-nu-latn", List.of("en-GB")));
    }

    @Test
    void resolvesNothingForUnsupportedLocales() {
        assertEquals(List.of(), Locales.resolve("fr", List.of("de")));
        assertEquals(List.of(), Locales.resolve("fr", List.of()));
    }

    @Test
    void skipsMalformedAvailableLocales() {
        assertEquals(List.of("de"), Locales.resolve("de-AT", List.of("!!", "de")));
    }

    // ------------------------------------------------------ effective (the table in #427)

    @ParameterizedTest
    @CsvSource({
            "de-CH, de,     de-CH",
            "de,    de,     de",
            "de-AT, de-AT,  de-AT",
            "fr,    '',     en",
            "en-GB, '',     en-GB",
            "de-CH, '',     en",
    })
    void computesTheEffectiveLocale(String requested, String loaded, String expected) {
        List<String> loadedLocales = loaded.isEmpty() ? List.of() : List.of(loaded);

        assertEquals(expected, Locales.effective(requested, loadedLocales));
    }

    @Test
    void usesTheMostSpecificLoadedCatalogForTheEffectiveLocale() {
        assertEquals("pt-BR", Locales.effective("pt-BR", List.of("pt-BR", "pt")));
        assertEquals("de", Locales.effective("fr", List.of("de")));
    }
}
