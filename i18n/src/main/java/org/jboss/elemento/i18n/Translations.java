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
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import org.jboss.elemento.logger.Logger;

import static java.util.Objects.requireNonNull;

/**
 * The translated messages of one catalog for one locale, keyed by message key ({@code <namespace>.<Bundle>.<method>}).
 * Instances are immutable.
 * <p>
 * {@code Translations} only hold the messages; looking them up and formatting them is the job of {@link Catalog}, which
 * holds a chain of {@code Translations}, most specific first. {@link I18n#load(String, String[], java.util.function.Function)
 * I18n.load(...)} creates one per fetched catalog with {@link #fromRaw(String, Map)} and installs them in the catalog. In
 * unit tests, create them with the constructor and pass them to {@link Catalog#install(String, List)}.
 */
public final class Translations {

    private static final Logger logger = Logger.getLogger(Translations.class.getName());

    /**
     * Creates translations from a raw catalog, e.g. parsed JSON. Entries whose value is not a string are skipped and
     * logged.
     *
     * @param locale the locale of the catalog
     * @param raw    the raw catalog
     * @return the translations
     */
    public static Translations fromRaw(String locale, Map<String, ?> raw) {
        requireNonNull(raw, "raw catalog must not be null");
        Map<String, String> messages = new HashMap<>();
        List<String> skipped = new ArrayList<>();
        raw.forEach((key, value) -> {
            if (value instanceof String) {
                messages.put(key, (String) value);
            } else {
                skipped.add(key);
            }
        });
        if (!skipped.isEmpty()) {
            logger.warn("Skipped non-string values in catalog '%s': %s", locale, skipped);
        }
        return new Translations(locale, messages);
    }

    private final String locale;
    private final Map<String, String> messages;

    /**
     * @param locale   the locale of the catalog, e.g. {@code "de"}
     * @param messages the translated messages, keyed by message key
     */
    public Translations(String locale, Map<String, String> messages) {
        requireNonNull(locale, "locale must not be null");
        requireNonNull(messages, "messages must not be null");
        if (locale.trim().isEmpty()) {
            throw new IllegalArgumentException("locale must not be empty");
        }
        this.locale = locale;
        this.messages = Collections.unmodifiableMap(new HashMap<>(messages));
    }

    /** The locale of the catalog. */
    public String locale() {
        return locale;
    }

    /** The translated messages, keyed by message key. Unmodifiable. */
    public Map<String, String> messages() {
        return messages;
    }
}
