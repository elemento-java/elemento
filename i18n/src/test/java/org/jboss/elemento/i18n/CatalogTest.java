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

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class CatalogTest {

    private static final String ITEMS = "{count, plural, one {# item} other {# items}}";

    @AfterEach
    void reset() {
        Catalog.reset();
    }

    @Test
    void formatsEnglishIfNothingIsInstalled() {
        assertEquals("en", Catalog.locale());
        assertEquals("1 item", Catalog.format("app.Messages.items", ITEMS, Map.of("count", 1.0)));
        assertEquals("2 items", Catalog.format("app.Messages.items", ITEMS, Map.of("count", 2.0)));
    }

    @Test
    void formatsInstalledTranslations() {
        Catalog.install("de", List.of(new Translations("de",
                Map.of("app.Messages.items", "{count, plural, one {# Element} other {# Elemente}}"))));

        assertEquals("de", Catalog.locale());
        assertEquals("2 Elemente", Catalog.format("app.Messages.items", ITEMS, Map.of("count", 2.0)));
    }

    @Test
    void fallsBackAlongTheChainThenToEnglish() {
        Catalog.install("de-AT", List.of(
                new Translations("de-AT", Map.of("app.Messages.january", "Jänner")),
                new Translations("de", Map.of("app.Messages.january", "Januar", "app.Messages.save", "Speichern"))));

        assertEquals("Jänner", Catalog.format("app.Messages.january", "January", Map.of()));
        assertEquals("Speichern", Catalog.format("app.Messages.save", "Save", Map.of()));
        assertEquals("Delete", Catalog.format("app.Messages.delete", "Delete", Map.of()));
    }

    @Test
    void mergesSeveralTranslationsForTheSameLocale() {
        Catalog.install("de", List.of(
                new Translations("de", Map.of("app.Messages.save", "Speichern")),
                new Translations("de", Map.of("widgets.TableMessages.close", "Schließen"))));

        assertEquals("Speichern", Catalog.format("app.Messages.save", "Save", Map.of()));
        assertEquals("Schließen", Catalog.format("widgets.TableMessages.close", "Close", Map.of()));
    }

    @Test
    void fallsBackToEnglishForBrokenTranslations() {
        Catalog.install("de", List.of(new Translations("de", Map.of("app.Messages.items", "{count, plural, one {"))));

        assertEquals("2 items", Catalog.format("app.Messages.items", ITEMS, Map.of("count", 2.0)));
    }

    @Test
    void returnsTheKeyForBrokenEnglishMessages() {
        assertEquals("app.Messages.broken", Catalog.format("app.Messages.broken", "{count, plural, one {", Map.of()));
    }

    @Test
    void formatsValuesWithTheCatalogLocale() {
        String pattern = "{value, number}";

        assertEquals("1,234.5", Catalog.format("app.Messages.value", pattern, Map.of("value", 1234.5)));
        Catalog.install("de", List.of());
        assertEquals("1.234,5", Catalog.format("app.Messages.value", pattern, Map.of("value", 1234.5)));
    }

    @Test
    void formatsSelectAndSelectOrdinal() {
        String select = "{type, select, server {Server} host {Host} other {Unknown}}";
        String ordinal = "{n, selectordinal, one {#st} two {#nd} few {#rd} other {#th}}";

        assertEquals("Host", Catalog.format("app.Messages.type", select, Map.of("type", "host")));
        assertEquals("Unknown", Catalog.format("app.Messages.type", select, Map.of("type", "group")));
        assertEquals("2nd", Catalog.format("app.Messages.n", ordinal, Map.of("n", 2.0)));
        assertEquals("11th", Catalog.format("app.Messages.n", ordinal, Map.of("n", 11.0)));
    }


    @Test
    void appliesTheIcuApostropheRules() {
        assertEquals("It's {literal}", Catalog.format("app.Messages.quote", "It''s '{'literal'}'", Map.of()));
    }

    @Test
    void escapesStringArgumentsOfRichTextMessages() {
        String html = Catalog.formatHtml("app.Messages.hello", "Hello <b>{name}</b>, you have {count, number} items",
                Map.of("name", "<img src=x onerror=alert(1)>", "count", 3.0)).asString();

        assertEquals("Hello <b>&lt;img src=x onerror=alert(1)&gt;</b>, you have 3 items", html);
    }

    @Test
    void installReplacesThePreviousChain() {
        Catalog.install("de", List.of(new Translations("de", Map.of("app.Messages.save", "Speichern"))));
        Catalog.install("fr", List.of(new Translations("fr", Map.of("app.Messages.save", "Enregistrer"))));

        assertEquals("fr", Catalog.locale());
        assertEquals("Enregistrer", Catalog.format("app.Messages.save", "Save", Map.of()));
    }

    @Test
    void rejectsNullArguments() {
        assertThrows(NullPointerException.class, () -> Catalog.install(null, List.of()));
        assertThrows(NullPointerException.class, () -> Catalog.install("de", null));
    }


    @Test
    void rejectsNullFormatArguments() {
        NullPointerException e = assertThrows(NullPointerException.class,
                () -> Catalog.format("app.Messages.save", "Save", null));
        assertTrue(e.getMessage().contains("app.Messages.save"));
        assertThrows(NullPointerException.class, () -> Catalog.format(null, "Save", Map.of()));
        assertThrows(NullPointerException.class, () -> Catalog.format("app.Messages.save", null, Map.of()));
        assertThrows(NullPointerException.class, () -> Catalog.formatHtml("app.Messages.save", "Save", null));
    }
}
