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
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

import org.gwtproject.safehtml.shared.SafeHtml;
import org.gwtproject.safehtml.shared.SafeHtmlUtils;
import org.jboss.elemento.logger.Logger;

import static java.util.Objects.requireNonNull;

/**
 * The runtime message catalog. Generated message bundles call {@link #format(String, String, Map)} and
 * {@link #formatHtml(String, String, Map)}; most applications never use this class directly, but call
 * {@link I18n#load(String, String[], java.util.function.Function) I18n.load(...)}.
 * <p>
 * The catalog holds a chain of {@link Translations}, most specific first, and the locale used to format messages. Each
 * {@code Translations} is one catalog: the messages of one locale. {@code I18n.load(...)} installs one per catalog it
 * fetched, e.g. {@code [de-AT, de]} for {@code "de-AT"}. The application's and the libraries' texts for a locale are
 * already merged into one catalog by the {@code merge-catalogs} goal of {@code elemento-i18n-maven-plugin}.
 * <p>
 * A message is looked up along the chain:
 * <ol>
 * <li>The first translation in the chain that contains the key is used.</li>
 * <li>If a translation is broken (invalid ICU syntax, wrong arguments), it is logged and skipped.</li>
 * <li>If no translation applies, the compiled-in English text is used.</li>
 * <li>If even the English text is broken, the key is returned and an error is logged.</li>
 * </ol>
 * Every message is formatted with the catalog's {@link #locale()}, not with the locale of the {@code Translations} it
 * comes from. Requesting {@code "de-CH"} with only a {@code de} catalog gives German texts with Swiss numbers.
 * <p>
 * In the browser, messages are formatted with intl-messageformat. On the JVM (unit tests), they are formatted with ICU4J,
 * which then has to be on the test classpath.
 */
public final class Catalog {

    private static final Logger logger = Logger.getLogger(Catalog.class.getName());
    @GwtIncompatible
    private static final Formatter MISSING_ICU4J = (pattern, locale, args) -> {
        throw new IllegalStateException(IcuFormatter.MISSING_ICU4J);
    };

    private static String locale = Locales.ENGLISH;
    private static List<Translations> chain = Collections.emptyList();

    // In the browser, intl-messageformat formats messages. On the JVM, installJvm() replaces it.
    private static Formatter formatter = new JsFormatter();

    @GwtIncompatible
    private static final boolean JVM_INSTALLED = installJvm();

    @GwtIncompatible
    private static boolean installJvm() {
        formatter = IcuFormatter.isAvailable() ? new IcuFormatter() : MISSING_ICU4J;
        return true;
    }

    private Catalog() {
    }

    /**
     * Installs the given translations, replacing the previously installed ones.
     *
     * @param locale       the locale used to format messages (plural rules, numbers, dates)
     * @param translations the translations, most specific first
     */
    public static void install(String locale, List<Translations> translations) {
        requireNonNull(locale, "locale must not be null");
        requireNonNull(translations, "translations must not be null");
        Catalog.locale = locale;
        Catalog.chain = Collections.unmodifiableList(new ArrayList<>(translations));
    }

    /** Removes all translations, so that the compiled-in English texts are used, formatted for {@code "en"}. */
    public static void reset() {
        locale = Locales.ENGLISH;
        chain = Collections.emptyList();
    }

    /** The locale used to format messages. {@code "en"} if nothing is installed. */
    public static String locale() {
        return locale;
    }

    /**
     * Formats a plain-text message.
     *
     * @param key     the message key, {@code <namespace>.<Bundle>.<method>}
     * @param english the compiled-in English ICU pattern
     * @param args    the named arguments: {@code String}s and {@code Double}s
     * @return the formatted message, the English fallback, or the key if nothing could be formatted
     */
    public static String format(String key, String english, Map<String, Object> args) {
        requireNonNull(key, "key must not be null");
        requireNonNull(english, "English text of '" + key + "' must not be null");
        requireNonNull(args, "arguments of '" + key + "' must not be null");
        for (Translations translations : chain) {
            String pattern = translations.messages().get(key);
            if (pattern != null) {
                try {
                    return formatter.format(pattern, locale, args);
                } catch (IllegalArgumentException e) {
                    logger.warn("Invalid translation for '%s' in catalog '%s': %s", key, translations.locale(),
                            e.getMessage());
                }
            }
        }
        try {
            return formatter.format(english, locale, args);
        } catch (IllegalArgumentException e) {
            logger.error("Invalid English message for '%s': %s", key, e.getMessage());
            return key;
        }
    }

    /**
     * Formats a rich-text message. Every {@code String} argument is HTML-escaped before formatting, and the result is
     * sanitized with a fixed allow-list: tags {@code b}, {@code strong}, {@code em}, {@code code}, {@code br} and {@code a};
     * attributes {@code href} and {@code target}; only http(s) and relative URLs.
     *
     * @param key     the message key, {@code <namespace>.<Bundle>.<method>}
     * @param english the compiled-in English ICU pattern
     * @param args    the named arguments: {@code String}s and {@code Double}s
     * @return the formatted and sanitized message
     */
    public static SafeHtml formatHtml(String key, String english, Map<String, Object> args) {
        requireNonNull(args, "arguments of '" + key + "' must not be null");
        Map<String, Object> escaped = new LinkedHashMap<>();
        args.forEach((name, value) -> escaped.put(name,
                value instanceof String ? SafeHtmlUtils.htmlEscape((String) value) : value));
        return RichText.sanitize(format(key, english, escaped));
    }
}
