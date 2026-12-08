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
import java.util.Map;
import java.util.Optional;

import org.jboss.elemento.intl.DefaultLocale;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class I18nTest {

    private static final Translations GERMAN = new Translations("de", Map.of("app.Messages.save", "Speichern"));

    @AfterEach
    void reset() {
        I18n.reset();
    }

    @Test
    void isEnglishInitially() {
        assertEquals("en", I18n.languageTag());
        assertEquals("en", Catalog.locale());
    }

    @Test
    void appliesLoadedTranslationsAndTheEffectiveLocale() {
        LoadResult result = I18n.apply("de-CH", List.of(GERMAN), null);

        assertFalse(result.isFailed());
        assertEquals("de-CH", result.requestedLocale());
        assertEquals("de-CH", result.locale());
        assertEquals(List.of("de"), result.catalogLocales());
        assertEquals("de-CH", I18n.languageTag());
        assertEquals("de-CH", Catalog.locale());
        assertEquals(Optional.of("de-CH"), DefaultLocale.get());
        assertEquals("Speichern", Catalog.format("app.Messages.save", "Save", Map.of()));
    }

    @Test
    void appliesEnglishForUnsupportedLocales() {
        LoadResult result = I18n.apply("fr", List.of(), null);

        assertFalse(result.isFailed());
        assertEquals("en", result.locale());
        assertEquals(List.of(), result.catalogLocales());
        assertEquals(Optional.of("en"), DefaultLocale.get());
    }

    @Test
    void appliesEnglishAndReportsFailures() {
        I18n.apply("de", List.of(GERMAN), null);

        LoadResult result = I18n.apply("de-CH", List.of(), "fetch failed");

        assertTrue(result.isFailed());
        assertEquals(Optional.of("fetch failed"), result.failure());
        assertEquals("en", result.locale());
        assertEquals("en", Catalog.locale());
        assertEquals("Save", Catalog.format("app.Messages.save", "Save", Map.of()));
    }

    @Test
    void resetRestoresEnglish() {
        I18n.apply("de-CH", List.of(GERMAN), null);

        I18n.reset();

        assertEquals("en", I18n.languageTag());
        assertEquals("en", Catalog.locale());
        assertTrue(DefaultLocale.get().isEmpty());
    }


    @Test
    void describesFailures() {
        assertEquals("boom", I18n.describe(new IllegalStateException("boom")));
        assertEquals(IllegalStateException.class.getName(), I18n.describe(new IllegalStateException()));
        assertEquals("unknown error", I18n.describe(null));
    }

    @Test
    void describesUnprintableFailuresWithoutThrowing() {
        // On the JVM, the native toString() binding is unavailable and throws, like a hostile JS rejection value would.
        assertEquals("unknown error (unprintable rejection value)", I18n.describe(new Object()));
    }
}
