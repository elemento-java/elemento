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
import java.util.function.UnaryOperator;

import org.jboss.elemento.i18n.processor.common.Fragment;

import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParseException;
import com.google.gson.JsonParser;

/** Reads translation catalogs from catalog artifacts and from the application's catalog directory. */
public final class CatalogFiles {

    /** The directory of catalogs in catalog artifacts. */
    public static final String ARTIFACT_DIRECTORY = Fragment.DIRECTORY + "/catalogs";

    /** The ARB entry with the locale of the catalog. */
    static final String ARB_LOCALE = "@@locale";

    /**
     * Reads the catalogs {@code META-INF/elemento-i18n/catalogs/<locale>.json} or {@code <locale>.arb} of catalog
     * artifacts.
     *
     * @param roots directories and jars, in classpath order
     * @throws I18nBuildException if a catalog is malformed, or an artifact has two catalogs for the same locale
     */
    public static List<CatalogFile> fromArtifacts(List<Path> roots) throws IOException {
        List<CatalogFile> catalogs = new ArrayList<>();
        for (Path root : roots) {
            catalogs.addAll(read(ClasspathResources.find(List.of(root), ARTIFACT_DIRECTORY,
                    ClasspathResources.CATALOG_EXTENSIONS)));
        }
        return catalogs;
    }

    /**
     * Reads the catalogs {@code <locale>.json} or {@code <locale>.arb} of a directory. A directory that doesn't exist
     * has no catalogs.
     *
     * @param directory the catalog directory, e.g. {@code src/main/i18n}
     * @throws I18nBuildException if a catalog is malformed, or the directory has two catalogs for the same locale
     */
    public static List<CatalogFile> fromDirectory(Path directory) throws IOException {
        return fromDirectory(directory, UnaryOperator.identity());
    }

    /**
     * Reads the catalogs {@code <locale>.json} or {@code <locale>.arb} of a directory. A directory that doesn't exist
     * has no catalogs.
     *
     * @param directory the catalog directory, e.g. {@code src/main/i18n}
     * @param sources   maps the path of a catalog to its source, used in messages
     * @throws I18nBuildException if a catalog is malformed, or the directory has two catalogs for the same locale
     */
    public static List<CatalogFile> fromDirectory(Path directory, UnaryOperator<String> sources) throws IOException {
        return read(ClasspathResources.fromDirectory(directory, ClasspathResources.CATALOG_EXTENSIONS).stream()
                .map(resource -> new JsonResource(sources.apply(resource.source()), resource.name(), resource.content()))
                .toList());
    }

    /** Reads the catalogs of one directory or jar, which must not have two catalogs for the same locale. */
    private static List<CatalogFile> read(List<JsonResource> resources) {
        List<CatalogFile> catalogs = new ArrayList<>();
        Map<String, String> sources = new TreeMap<>();
        for (JsonResource resource : resources) {
            CatalogFile catalog = read(resource);
            String previous = sources.putIfAbsent(catalog.locale(), catalog.source());
            if (previous != null) {
                throw new I18nBuildException("Two catalogs for locale '" + catalog.locale() + "': " + previous
                        + " and " + catalog.source() + ". Keep one of them.");
            }
            catalogs.add(catalog);
        }
        return catalogs;
    }

    /**
     * Reads one catalog. In ARB files, entries starting with {@code @} are metadata and are ignored.
     *
     * @throws I18nBuildException if the file name isn't a well-formed language tag, the content isn't a JSON object,
     *                            or the {@code @@locale} of an ARB file doesn't match the file name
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
        JsonObject object = (JsonObject) root;
        boolean arb = resource.isArb();
        if (arb) {
            checkArbLocale(object, locale, resource.source());
        }
        Map<String, String> messages = new TreeMap<>();
        List<String> nonStringKeys = new ArrayList<>();
        for (Map.Entry<String, JsonElement> entry : object.entrySet()) {
            if (arb && entry.getKey().startsWith("@")) {
                continue;
            }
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
     * Checks that the {@code @@locale} of an ARB file, if present, matches the locale of the file name. ARB tools often
     * write {@code de_AT}, so underscores are accepted.
     */
    private static void checkArbLocale(JsonObject arb, String locale, String source) {
        JsonElement element = arb.get(ARB_LOCALE);
        if (element == null) {
            return;
        }
        boolean isString = element.isJsonPrimitive() && element.getAsJsonPrimitive().isString();
        if (!isString || !locale.equals(canonicalArbLocale(element.getAsString()))) {
            String value = isString ? "'" + element.getAsString() + "'" : element.toString();
            throw new I18nBuildException("Malformed catalog " + source + ": '" + ARB_LOCALE + "' is " + value
                    + ", but the file name says '" + locale + "'");
        }
    }

    /** @return the canonical form of an ARB locale ({@code de_at} → {@code de-AT}), or {@code null} if ill-formed */
    private static String canonicalArbLocale(String tag) {
        try {
            return new Locale.Builder().setLanguageTag(tag.replace('_', '-')).build().toLanguageTag();
        } catch (IllformedLocaleException e) {
            return null;
        }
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
                    + "' is not a well-formed language tag (use e.g. de.json or de-CH.arb)", e);
        }
    }

    private CatalogFiles() {
    }
}
