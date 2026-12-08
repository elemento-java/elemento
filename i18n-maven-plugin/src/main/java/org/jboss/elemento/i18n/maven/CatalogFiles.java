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
import java.util.ArrayList;
import java.util.IllformedLocaleException;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.TreeMap;

import org.jboss.elemento.i18n.processor.common.Fragment;

import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParseException;
import com.google.gson.JsonParser;

/** Reads translation catalogs from catalog artifacts and from the application's catalog directory. */
public final class CatalogFiles {

    /** The directory of catalogs in catalog artifacts. */
    public static final String ARTIFACT_DIRECTORY = Fragment.DIRECTORY + "/catalogs";

    /**
     * Reads the catalogs {@code META-INF/elemento-i18n/catalogs/<locale>.json} of catalog artifacts.
     *
     * @param roots directories and jars, in classpath order
     */
    public static List<CatalogFile> fromArtifacts(List<Path> roots) throws IOException {
        return read(ClasspathResources.find(roots, ARTIFACT_DIRECTORY));
    }

    /**
     * Reads the catalogs {@code <locale>.json} of a directory. A directory that doesn't exist has no catalogs.
     *
     * @param directory the catalog directory, e.g. {@code src/main/i18n}
     */
    public static List<CatalogFile> fromDirectory(Path directory) throws IOException {
        return read(ClasspathResources.fromDirectory(directory));
    }

    private static List<CatalogFile> read(List<JsonResource> resources) {
        List<CatalogFile> catalogs = new ArrayList<>();
        for (JsonResource resource : resources) {
            catalogs.add(read(resource));
        }
        return catalogs;
    }

    /**
     * Reads one catalog.
     *
     * @throws I18nBuildException if the file name isn't a well-formed language tag, or the content isn't a JSON object
     */
    static CatalogFile read(JsonResource resource) {
        String locale = canonicalLocale(resource.baseName(), resource.source());
        JsonElement root;
        try {
            root = JsonParser.parseString(resource.content());
        } catch (JsonParseException e) {
            throw new I18nBuildException("Malformed catalog " + resource.source() + ": " + e.getMessage(), e);
        }
        if (!root.isJsonObject()) {
            throw new I18nBuildException("Malformed catalog " + resource.source()
                    + ": expected a JSON object of key → text");
        }
        Map<String, String> messages = new TreeMap<>();
        List<String> nonStringKeys = new ArrayList<>();
        for (Map.Entry<String, JsonElement> entry : ((JsonObject) root).entrySet()) {
            JsonElement value = entry.getValue();
            if (value.isJsonPrimitive() && value.getAsJsonPrimitive().isString()) {
                messages.put(entry.getKey(), value.getAsString());
            } else {
                nonStringKeys.add(entry.getKey());
            }
        }
        nonStringKeys.sort(null);
        return new CatalogFile(resource.source(), locale, messages, nonStringKeys);
    }

    /**
     * @return the canonical form of a language tag ({@code de-ch} → {@code de-CH})
     * @throws I18nBuildException if the tag isn't well-formed, e.g. {@code de_CH}
     */
    static String canonicalLocale(String tag, String source) {
        try {
            return new Locale.Builder().setLanguageTag(tag).build().toLanguageTag();
        } catch (IllformedLocaleException e) {
            throw new I18nBuildException("Invalid catalog name " + source + ": '" + tag
                    + "' is not a well-formed language tag (use e.g. de.json or de-CH.json)", e);
        }
    }

    private CatalogFiles() {
    }
}
