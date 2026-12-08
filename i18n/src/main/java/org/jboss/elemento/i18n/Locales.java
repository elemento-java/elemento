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

import java.util.ArrayList;
import java.util.Collection;
import java.util.Collections;
import java.util.List;
import java.util.Optional;
import java.util.function.UnaryOperator;

import org.jboss.elemento.intl.Intl;

/**
 * Locale handling for {@link I18n}: canonicalization of language tags, resolution of the catalogs to load and the effective
 * locale. All methods are robust against malformed tags: they never throw, but fall back as documented.
 */
final class Locales {

    static final String ENGLISH = "en";

    /** Syntax check before canonicalization: a language of 2-8 letters, followed by subtags of 1-8 alphanumerics. */
    private static final String TAG_SYNTAX = "[a-zA-Z]{2,8}(-[a-zA-Z0-9]{1,8})*";

    // In the browser, Intl.getCanonicalLocales() canonicalizes. On the JVM, installJvm() replaces it.
    private static UnaryOperator<String> canonicalizer = Locales::intlCanonical;

    @GwtIncompatible
    private static final boolean JVM_INSTALLED = installJvm();

    @GwtIncompatible
    private static boolean installJvm() {
        canonicalizer = Locales::simpleCanonical;
        return true;
    }

    private Locales() {
    }

    /**
     * Returns the canonical form of the given language tag ({@code "de_at"} → {@code "de-AT"}), or an empty optional if the
     * tag is {@code null}, empty or malformed. Underscores are treated like dashes, and surrounding whitespace is ignored.
     */
    static Optional<String> canonical(String tag) {
        if (tag == null) {
            return Optional.empty();
        }
        String normalized = tag.trim().replace('_', '-');
        if (!normalized.matches(TAG_SYNTAX)) {
            return Optional.empty();
        }
        return Optional.ofNullable(canonicalizer.apply(normalized));
    }

    /**
     * Returns the locale to use for the given request: the canonical requested locale if it is valid, otherwise the
     * canonical browser language if that is valid, otherwise {@code "en"}.
     */
    static String requested(String requested, String browserLanguage) {
        Optional<String> canonical = canonical(requested);
        if (canonical.isPresent()) {
            return canonical.get();
        }
        return canonical(browserLanguage).orElse(ENGLISH);
    }

    /**
     * Returns the available locales whose catalogs should be loaded for the given canonical locale, most specific first.
     * The locale is truncated subtag by subtag ({@code zh-Hant-TW} → {@code zh-Hant} → {@code zh}); Unicode extensions are
     * ignored. The English texts are compiled in, so plain {@code en} is never resolved, but variants such as {@code en-GB}
     * or the pseudo-locale {@code en-XA} are, if available. Available locales are returned as given; malformed ones are
     * skipped.
     */
    static List<String> resolve(String locale, Collection<String> available) {
        List<String> resolved = new ArrayList<>();
        for (String candidate : candidates(locale)) {
            if (ENGLISH.equalsIgnoreCase(candidate)) {
                continue; // the compiled-in English texts need no catalog
            }
            for (String availableLocale : available) {
                Optional<String> canonical = canonical(availableLocale);
                if (canonical.isPresent() && canonical.get().equalsIgnoreCase(candidate)) {
                    resolved.add(availableLocale);
                    break; // each candidate at most once, even if spelled differently in 'available'
                }
            }
        }
        return Collections.unmodifiableList(resolved);
    }

    /**
     * Returns the effective locale: the requested locale if its language matches the language of the most specific loaded
     * catalog, otherwise the locale of that catalog. If no catalog was loaded, English counts as the loaded catalog.
     *
     * @param requested     the canonical requested locale
     * @param loadedLocales the canonical locales of the loaded catalogs, most specific first
     */
    static String effective(String requested, List<String> loadedLocales) {
        String catalogLocale = loadedLocales.isEmpty() ? ENGLISH : loadedLocales.get(0);
        return language(requested).equals(language(catalogLocale)) ? requested : catalogLocale;
    }

    /** Returns the lower-case language subtag of the given canonical tag. */
    static String language(String locale) {
        int dash = locale.indexOf('-');
        return (dash < 0 ? locale : locale.substring(0, dash)).toLowerCase();
    }

    private static List<String> candidates(String locale) {
        List<String> subtags = new ArrayList<>();
        for (String subtag : locale.split("-")) {
            if (subtag.length() == 1) {
                break; // start of an extension or private use sequence
            }
            subtags.add(subtag);
        }
        List<String> candidates = new ArrayList<>();
        for (int i = subtags.size(); i > 0; i--) {
            candidates.add(String.join("-", subtags.subList(0, i)));
        }
        return candidates;
    }

    private static String intlCanonical(String tag) {
        try {
            return Intl.getCanonicalLocales(tag).getAt(0);
        } catch (RuntimeException e) {
            return null; // RangeError: structurally invalid tag
        }
    }

    @GwtIncompatible
    private static String simpleCanonical(String tag) {
        String[] subtags = tag.split("-");
        StringBuilder builder = new StringBuilder(subtags[0].toLowerCase());
        boolean extension = false;
        for (int i = 1; i < subtags.length; i++) {
            String subtag = subtags[i];
            extension = extension || subtag.length() == 1;
            builder.append('-');
            if (!extension && subtag.length() == 4 && Character.isLetter(subtag.charAt(0))) {
                builder.append(Character.toUpperCase(subtag.charAt(0))).append(subtag.substring(1).toLowerCase());
            } else if (!extension && (subtag.length() == 2 || subtag.length() == 3 && Character.isDigit(subtag.charAt(0)))) {
                builder.append(subtag.toUpperCase());
            } else {
                builder.append(subtag.toLowerCase());
            }
        }
        return builder.toString();
    }
}
