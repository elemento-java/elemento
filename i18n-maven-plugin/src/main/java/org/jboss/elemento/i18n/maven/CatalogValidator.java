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

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.SortedMap;
import java.util.TreeSet;

import org.jboss.elemento.i18n.processor.common.FragmentMessage;
import org.jboss.elemento.i18n.processor.common.MessageValidator;

/**
 * Validates the application's catalogs against the fragments.
 *
 * <ul>
 *     <li>Errors: orphaned keys (not in the fragments, or in a namespace the build doesn't translate), non-string
 *     values, broken ICU syntax and wrong arguments.</li>
 *     <li>Missing translations: warnings, or errors with {@code failOnMissing}. A key counts as translated if the
 *     locale or a less specific one ({@code de} for {@code de-AT}) translates it, in the application or in a catalog
 *     artifact, the same way the runtime looks it up. English variants such as {@code en-GB} are never incomplete: the
 *     runtime falls back to the compiled-in English texts.</li>
 *     <li>Problems in catalog artifacts are warnings: the application can't fix them, but can override the keys.</li>
 * </ul>
 */
public final class CatalogValidator {

    /**
     * @param fragments     the fragments of the project and its dependencies
     * @param namespaces    the namespaces the catalogs translate; empty means all
     * @param application   the application's catalogs
     * @param artifacts     the catalogs of catalog artifacts
     * @param failOnMissing whether missing translations are errors
     */
    public static ValidationReport validate(Fragments fragments, Set<String> namespaces, List<CatalogFile> application,
            List<CatalogFile> artifacts, boolean failOnMissing) {
        List<String> errors = new ArrayList<>();
        List<String> warnings = new ArrayList<>();
        SortedMap<String, FragmentMessage> expected = fragments.messages(namespaces);

        for (CatalogFile file : application) {
            if (file.isCompiledIn()) {
                warnings.add(file.source() + " is never loaded: English texts are compiled into the message bundles");
                continue;
            }
            file.nonStringKeys().forEach(key -> errors.add(file.source() + ": '" + key + "' is not a string"));
            file.messages().forEach((key, text) -> {
                FragmentMessage message = expected.get(key);
                if (message == null) {
                    errors.add(file.source() + ": " + orphaned(key, fragments, namespaces));
                } else {
                    MessageValidator.validate(text, message.arguments())
                            .forEach(problem -> errors.add(file.source() + ": " + key + ": " + problem));
                    MessageValidator.warnings(text)
                            .forEach(warning -> warnings.add(file.source() + ": " + key + ": " + warning));
                }
            });
        }
        for (CatalogFile file : artifacts) {
            if (!file.isCompiledIn()) {
                Set<String> overridden = new HashSet<>();
                application.stream().filter(app -> app.locale().equals(file.locale()))
                        .forEach(app -> overridden.addAll(app.messages().keySet()));
                file.messages().forEach((key, text) -> {
                    FragmentMessage message = fragments.messages().get(key);
                    if (overridden.contains(key)) {
                        return;
                    }
                    if (message == null) {
                        warnings.add(file.source() + ": unknown key '" + key + "' (a different library version?)");
                    } else {
                        MessageValidator.validate(text, message.arguments()).forEach(problem -> warnings.add(
                                file.source() + ": " + key + ": " + problem + " (override it in your catalog)"));
                    }
                });
            }
        }
        missing(expected, application, artifacts).forEach(failOnMissing ? errors::add : warnings::add);
        return new ValidationReport(errors, warnings);
    }

    private static String orphaned(String key, Fragments fragments, Set<String> namespaces) {
        if (fragments.messages().containsKey(key)) {
            return "'" + key + "' belongs to namespace '" + Fragments.namespace(key)
                    + "', which this build doesn't translate (namespaces: " + new TreeSet<>(namespaces) + ")";
        }
        return "orphaned key '" + key + "': there's no such message (renamed or removed?)";
    }

    private static List<String> missing(SortedMap<String, FragmentMessage> expected, List<CatalogFile> application,
            List<CatalogFile> artifacts) {
        List<CatalogFile> all = new ArrayList<>(application);
        all.addAll(artifacts);
        TreeSet<String> locales = new TreeSet<>();
        all.stream().filter(file -> !file.isEnglish()).forEach(file -> locales.add(file.locale()));

        List<String> missing = new ArrayList<>();
        for (String locale : locales) {
            Set<String> chain = fallbackChain(locale);
            Set<String> translated = new HashSet<>();
            all.stream().filter(file -> chain.contains(file.locale()))
                    .forEach(file -> translated.addAll(file.messages().keySet()));
            List<String> keys = expected.keySet().stream().filter(key -> !translated.contains(key)).toList();
            if (!keys.isEmpty()) {
                missing.add("Locale '" + locale + "' is missing " + keys.size() + " of " + expected.size()
                        + " translations:\n    " + String.join("\n    ", keys));
            }
        }
        return missing;
    }

    /** @return the locale and its less specific forms: {@code zh-Hant-TW}, {@code zh-Hant}, {@code zh} */
    static Set<String> fallbackChain(String locale) {
        Set<String> chain = new HashSet<>();
        String current = locale;
        while (true) {
            chain.add(current);
            int dash = current.lastIndexOf('-');
            if (dash == -1) {
                return chain;
            }
            current = current.substring(0, dash);
        }
    }

    private CatalogValidator() {
    }
}
