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
import java.util.SortedMap;
import java.util.TreeMap;

import org.jboss.elemento.i18n.processor.common.FragmentMessage;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import static org.junit.jupiter.api.Assertions.assertEquals;

class CatalogWriterTest {

    @Test
    void writesSortedUtf8WithoutHtmlEscaping(@TempDir Path temp) throws IOException {
        Path file = temp.resolve("target/i18n/de.json");

        CatalogWriter.write(Map.of("b", "<b>Grüße</b>", "a", "it's"), file);

        assertEquals("{\n  \"a\": \"it's\",\n  \"b\": \"<b>Grüße</b>\"\n}\n",
                Files.readString(file, StandardCharsets.UTF_8));
    }

    @Test
    void writesArbWithDescriptionsAndPlaceholders(@TempDir Path temp) throws IOException {
        Path file = temp.resolve("target/i18n/en.arb");
        SortedMap<String, FragmentMessage> messages = new TreeMap<>(Map.of(
                "acme.ServerMessages.servers", new FragmentMessage("acme.ServerMessages.servers",
                        "{count, plural, one {# server} other {# servers}}", "Number of running servers.",
                        List.of("count")),
                "acme.ServerMessages.save", new FragmentMessage("acme.ServerMessages.save", "<b>Save</b>",
                        "Label of the \"save\" button.", List.of())));

        CatalogWriter.writeArb("en", messages, file);

        assertEquals("""
                {
                  "@@locale": "en",
                  "acme.ServerMessages.save": "<b>Save</b>",
                  "@acme.ServerMessages.save": {
                    "description": "Label of the \\"save\\" button."
                  },
                  "acme.ServerMessages.servers": "{count, plural, one {# server} other {# servers}}",
                  "@acme.ServerMessages.servers": {
                    "description": "Number of running servers.",
                    "placeholders": {
                      "count": {}
                    }
                  }
                }
                """, Files.readString(file, StandardCharsets.UTF_8));
    }
}
