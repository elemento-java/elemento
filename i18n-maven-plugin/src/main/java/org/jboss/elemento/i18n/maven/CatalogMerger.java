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

import java.nio.file.Path;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.SortedMap;
import java.util.TreeMap;
import java.util.TreeSet;

/**
 * Merges the catalogs of catalog artifacts and of the application into one catalog per locale.
 *
 * <ul>
 *     <li>The application's catalog always wins.</li>
 *     <li>If two artifacts translate a key differently and the application doesn't define the key, that's a conflict.
 *     Identical translations are not a conflict.</li>
 * </ul>
 */
public final class CatalogMerger {

    /**
     * @param artifacts        the catalogs of catalog artifacts, in classpath order
     * @param application      the catalogs of the application
     * @param catalogDirectory the application's catalog directory, for messages
     */
    public static MergeResult merge(List<CatalogFile> artifacts, List<CatalogFile> application, Path catalogDirectory) {
        Map<String, List<CatalogFile>> artifactsByLocale = byLocale(artifacts);
        Map<String, List<CatalogFile>> applicationByLocale = byLocale(application);
        TreeSet<String> locales = new TreeSet<>(artifactsByLocale.keySet());
        locales.addAll(applicationByLocale.keySet());

        SortedMap<String, SortedMap<String, String>> catalogs = new TreeMap<>();
        List<String> overrides = new ArrayList<>();
        List<String> warnings = new ArrayList<>();
        List<String> conflicts = new ArrayList<>();
        for (String locale : locales) {
            List<CatalogFile> localeArtifacts = artifactsByLocale.getOrDefault(locale, List.of());
            List<CatalogFile> localeApplication = applicationByLocale.getOrDefault(locale, List.of());
            if (localeApplication.size() > 1) {
                conflicts.add("Several catalogs for locale '" + locale + "': "
                        + localeApplication.stream().map(CatalogFile::source).toList());
                continue;
            }
            localeArtifacts.forEach(file -> warnNonStrings(file, warnings));
            localeApplication.forEach(file -> warnNonStrings(file, warnings));

            CatalogFile app = localeApplication.isEmpty() ? null : localeApplication.get(0);
            SortedMap<String, String> merged = new TreeMap<>();
            candidates(localeArtifacts).forEach((key, texts) -> {
                if (app != null && app.messages().containsKey(key)) {
                    String text = app.messages().get(key);
                    List<String> overridden = texts.entrySet().stream().filter(entry -> !entry.getKey().equals(text))
                            .flatMap(entry -> entry.getValue().stream()).toList();
                    if (!overridden.isEmpty()) {
                        overrides.add(app.source() + " overrides '" + key + "' of " + String.join(", ", overridden));
                    }
                } else if (texts.size() > 1) {
                    String catalog = app != null ? app.source() : catalogDirectory.resolve(locale + ".json").toString();
                    conflicts.add(conflict(locale, key, texts, catalog));
                } else {
                    merged.put(key, texts.keySet().iterator().next());
                }
            });
            if (app != null) {
                merged.putAll(app.messages());
            }
            catalogs.put(locale, merged);
        }
        return new MergeResult(catalogs, overrides, warnings, conflicts);
    }

    private static Map<String, List<CatalogFile>> byLocale(List<CatalogFile> files) {
        Map<String, List<CatalogFile>> byLocale = new LinkedHashMap<>();
        files.forEach(file -> byLocale.computeIfAbsent(file.locale(), locale -> new ArrayList<>()).add(file));
        return byLocale;
    }

    /** @return key → (text → sources), keys sorted, texts in classpath order */
    private static SortedMap<String, Map<String, List<String>>> candidates(List<CatalogFile> files) {
        SortedMap<String, Map<String, List<String>>> candidates = new TreeMap<>();
        for (CatalogFile file : files) {
            file.messages().forEach((key, text) -> candidates.computeIfAbsent(key, k -> new LinkedHashMap<>())
                    .computeIfAbsent(text, t -> new ArrayList<>())
                    .add(file.source()));
        }
        return candidates;
    }

    /** @param catalog the application's catalog for the locale, where the key should be defined */
    private static String conflict(String locale, String key, Map<String, List<String>> texts, String catalog) {
        StringBuilder message = new StringBuilder("Conflicting translations of '").append(key)
                .append("' for locale '").append(locale).append("':");
        texts.forEach((text, sources) -> sources.forEach(source -> message.append("\n    \"").append(text)
                .append("\" in ").append(source)));
        return message.append("\n  Define '").append(key).append("' in ")
                .append(catalog).append(" to choose the translation.").toString();
    }

    private static void warnNonStrings(CatalogFile file, List<String> warnings) {
        file.nonStringKeys().forEach(key -> warnings.add(file.source() + ": ignored '" + key + "', its value is not a "
                + "string"));
    }

    private CatalogMerger() {
    }
}
