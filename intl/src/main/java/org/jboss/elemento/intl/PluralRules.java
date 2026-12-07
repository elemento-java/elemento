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

import elemental2.core.JsArray;
import jsinterop.annotations.JsConstructor;
import jsinterop.annotations.JsOverlay;
import jsinterop.annotations.JsType;
import jsinterop.base.JsArrayLike;

import static jsinterop.annotations.JsPackage.GLOBAL;
import static jsinterop.base.Js.undefined;
import static org.jboss.elemento.intl.PluralRulesOptions.pluralRulesOptions;

/**
 * Mapping for <a href="https://developer.mozilla.org/en-US/docs/Web/JavaScript/Reference/Global_Objects/Intl/PluralRules"><code>Intl.PluralRules</code></a>.
 * <p>
 * Use {@link #select(double)} or {@link #selectCategory(double)} to choose the right plural form for a number. Many languages
 * have more than the two forms used in English. Polish, for instance, uses {@link PluralCategory#one},
 * {@link PluralCategory#few}, {@link PluralCategory#many}, and {@link PluralCategory#other}.
 * <p>
 * {@snippet class = PluralRulesDemo region = generalUsage}
 *
 * @see <a href="https://developer.mozilla.org/en-US/docs/Web/JavaScript/Reference/Global_Objects/Intl/PluralRules">https://developer.mozilla.org/en-US/docs/Web/JavaScript/Reference/Global_Objects/Intl/PluralRules</a>
 */
@SuppressWarnings("unused")
@JsType(isNative = true, namespace = GLOBAL, name = "Intl.PluralRules")
public class PluralRules {

    // ------------------------------------------------------ factory

    @JsOverlay
    public static PluralRules pluralRules() {
        return new PluralRules(undefined(), pluralRulesOptions());
    }

    @JsOverlay
    public static PluralRules pluralRules(String locale) {
        return new PluralRules(locale, pluralRulesOptions());
    }

    @JsOverlay
    public static PluralRules pluralRules(Locale locale) {
        return new PluralRules(locale, pluralRulesOptions());
    }

    @JsOverlay
    public static PluralRules pluralRules(String[] locales) {
        return new PluralRules(new JsArray<>(locales), pluralRulesOptions());
    }

    @JsOverlay
    public static PluralRules pluralRules(Locale[] locales) {
        return new PluralRules(new JsArray<>(locales), pluralRulesOptions());
    }

    @JsOverlay
    public static PluralRules pluralRules(PluralRulesOptions options) {
        return new PluralRules(undefined(), options);
    }

    @JsOverlay
    public static PluralRules pluralRules(String locale, PluralRulesOptions options) {
        return new PluralRules(locale, options);
    }

    @JsOverlay
    public static PluralRules pluralRules(Locale locale, PluralRulesOptions options) {
        return new PluralRules(locale, options);
    }

    @JsOverlay
    public static PluralRules pluralRules(String[] locales, PluralRulesOptions options) {
        return new PluralRules(new JsArray<>(locales), options);
    }

    @JsOverlay
    public static PluralRules pluralRules(Locale[] locales, PluralRulesOptions options) {
        return new PluralRules(new JsArray<>(locales), options);
    }

    // ------------------------------------------------------ static

    // @formatter:off
    public static native JsArray<String> supportedLocalesOf(String locale);
    public static native JsArray<String> supportedLocalesOf(String locale, SupportOptions options);
    public static native JsArray<String> supportedLocalesOf(JsArrayLike<String> locales);
    public static native JsArray<String> supportedLocalesOf(JsArrayLike<String> locales, SupportOptions options);
    // @formatter:on

    // ------------------------------------------------------ instance

    @JsConstructor
    PluralRules(Object locale, PluralRulesOptions options) {}

    /**
     * Returns the plural category for the given number. The result is one of <code>zero</code>, <code>one</code>,
     * <code>two</code>, <code>few</code>, <code>many</code>, or <code>other</code>.
     */
    public native String select(double number);

    /** Same as {@link #select(double)}, but returns the plural category as typed enum constant. */
    @JsOverlay
    public final PluralCategory selectCategory(double number) {
        return PluralCategory.of(select(number));
    }

    /**
     * Returns the plural category for the given range of numbers. The result is one of <code>zero</code>, <code>one</code>,
     * <code>two</code>, <code>few</code>, <code>many</code>, or <code>other</code>.
     */
    public native String selectRange(double start, double end);

    /** Same as {@link #selectRange(double, double)}, but returns the plural category as typed enum constant. */
    @JsOverlay
    public final PluralCategory selectRangeCategory(double start, double end) {
        return PluralCategory.of(selectRange(start, end));
    }

    public native ResolvedPluralRulesOptions resolvedOptions();
}
