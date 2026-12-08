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
import java.io.Writer;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Map;
import java.util.TreeMap;

import org.jboss.elemento.i18n.processor.common.FragmentMessage;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;

/** Writes catalogs deterministically: sorted keys, pretty-printed, UTF-8, no HTML escaping. */
public final class CatalogWriter {

    private static final Gson GSON = new GsonBuilder().setPrettyPrinting().disableHtmlEscaping().create();

    /** Writes the flat catalog {@code key → text} to the file, creating parent directories as needed. */
    public static void write(Map<String, String> catalog, Path file) throws IOException {
        writeJson(GSON.toJsonTree(new TreeMap<>(catalog)), file);
    }

    /**
     * Writes the messages as ARB to the file, creating parent directories as needed: {@code @@locale}, then per key
     * the text and the metadata {@code @key} with the description and the placeholders (if the message has
     * arguments).
     *
     * @param locale   the locale of the texts, e.g. {@code en}
     * @param messages the messages, written in the order of their keys
     */
    public static void writeArb(String locale, Map<String, FragmentMessage> messages, Path file) throws IOException {
        JsonObject arb = new JsonObject();
        arb.addProperty(CatalogFiles.ARB_LOCALE, locale);
        for (FragmentMessage message : new TreeMap<>(messages).values()) {
            JsonObject metadata = new JsonObject();
            metadata.addProperty("description", message.description());
            if (!message.arguments().isEmpty()) {
                JsonObject placeholders = new JsonObject();
                message.arguments().forEach(argument -> placeholders.add(argument, new JsonObject()));
                metadata.add("placeholders", placeholders);
            }
            arb.addProperty(message.key(), message.text());
            arb.add("@" + message.key(), metadata);
        }
        writeJson(arb, file);
    }

    private static void writeJson(JsonElement json, Path file) throws IOException {
        Path parent = file.toAbsolutePath().getParent();
        if (parent != null) {
            Files.createDirectories(parent);
        }
        try (Writer writer = Files.newBufferedWriter(file, StandardCharsets.UTF_8)) {
            GSON.toJson(json, writer);
            writer.write('\n');
        }
    }

    private CatalogWriter() {
    }
}
