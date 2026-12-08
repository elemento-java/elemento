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

import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.Map;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

class TranslationsTest {

    @Test
    void keepsLocaleAndMessages() {
        Translations translations = new Translations("de", Map.of("app.Messages.save", "Speichern"));

        assertEquals("de", translations.locale());
        assertEquals(Map.of("app.Messages.save", "Speichern"), translations.messages());
    }

    @Test
    void isNotAffectedByChangesToTheGivenMap() {
        Map<String, String> messages = new HashMap<>(Map.of("app.Messages.save", "Speichern"));
        Translations translations = new Translations("de", messages);

        messages.put("app.Messages.delete", "Löschen");

        assertEquals(1, translations.messages().size());
    }

    @Test
    void rejectsMissingLocaleOrMessages() {
        assertThrows(NullPointerException.class, () -> new Translations(null, Map.of()));
        assertThrows(IllegalArgumentException.class, () -> new Translations(" ", Map.of()));
        assertThrows(NullPointerException.class, () -> new Translations("de", null));
    }

    @Test
    void skipsNonStringValuesOfRawCatalogs() {
        Map<String, Object> raw = new LinkedHashMap<>();
        raw.put("app.Messages.save", "Speichern");
        raw.put("app.Messages.count", 42.0);
        raw.put("app.Messages.nested", Map.of("a", "b"));
        raw.put("app.Messages.empty", null);

        Translations translations = Translations.fromRaw("de", raw);

        assertEquals(Map.of("app.Messages.save", "Speichern"), translations.messages());
    }
}
