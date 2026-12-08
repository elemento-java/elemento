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
package org.jboss.elemento.intl;

import java.util.Optional;
import java.util.function.UnaryOperator;

import static java.util.Objects.requireNonNull;
import static jsinterop.base.Js.undefined;

/**
 * The locale used by the factory methods that take no locale, such as {@link NumberFormat#numberFormat()} or
 * {@link DateTimeFormat#dateTimeFormat(DateTimeFormatOptions)}.
 * <p>
 * The rules are:
 * <ul>
 * <li>If no default locale is set, the factory methods pass no locale, and the browser's default locale applies. This is
 * the behavior you get without ever touching this class.</li>
 * <li>If a default locale is set, the factory methods use it.</li>
 * <li>A locale passed explicitly to a factory method always wins over the default locale.</li>
 * </ul>
 * <p>
 * {@code elemento-i18n} sets the default locale when it loads translations, so that values formatted with
 * {@code elemento-intl} match the language of the UI. {@code elemento-intl} itself does not depend on {@code elemento-i18n}.
 * <p>
 * Language tags are validated and canonicalized with {@code Intl.getCanonicalLocales()} when they are set, so an invalid tag
 * fails immediately rather than in every later call to {@code format()}. On the JVM (unit tests), tags are only checked for
 * being non-empty and are stored as given.
 */
public final class DefaultLocale {

    private static String current;
    private static UnaryOperator<String> canonicalizer = DefaultLocale::canonicalize;

    @GwtIncompatible
    private static final boolean JVM_INSTALLED = installJvm();

    @GwtIncompatible
    private static boolean installJvm() {
        canonicalizer = languageTag -> languageTag;
        return true;
    }

    private DefaultLocale() {
    }

    /**
     * Sets the default locale.
     *
     * @param languageTag a BCP 47 language tag, e.g. {@code "de-CH"}
     * @throws IllegalArgumentException if the language tag is empty or invalid. The previous default locale is kept.
     */
    public static void set(String languageTag) {
        requireNonNull(languageTag, "language tag must not be null");
        if (languageTag.trim().isEmpty()) {
            throw new IllegalArgumentException("language tag must not be empty");
        }
        current = canonicalizer.apply(languageTag);
    }

    /**
     * Sets the default locale.
     *
     * @param locale the locale
     */
    public static void set(Locale locale) {
        requireNonNull(locale, "locale must not be null");
        set(locale.toString_());
    }

    /** Returns the canonical language tag of the default locale, or an empty optional if no default locale is set. */
    public static Optional<String> get() {
        return Optional.ofNullable(current);
    }

    /** Removes the default locale, so that the browser's default locale applies again. */
    public static void reset() {
        current = null;
    }

    /** The locale argument for the {@code Intl} constructors: the default locale, or {@code undefined} if none is set. */
    static Object localeArgument() {
        return current != null ? current : undefined();
    }

    private static String canonicalize(String languageTag) {
        try {
            return Intl.getCanonicalLocales(languageTag).getAt(0);
        } catch (RuntimeException e) {
            throw new IllegalArgumentException("invalid language tag: '" + languageTag + "'", e);
        }
    }
}
