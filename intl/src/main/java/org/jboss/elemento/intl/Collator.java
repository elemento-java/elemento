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

import java.util.Comparator;

import elemental2.core.JsArray;
import jsinterop.annotations.JsConstructor;
import jsinterop.annotations.JsOverlay;
import jsinterop.annotations.JsType;
import jsinterop.base.JsArrayLike;

import static jsinterop.annotations.JsPackage.GLOBAL;
import static jsinterop.base.Js.undefined;
import static org.jboss.elemento.intl.CollatorOptions.collatorOptions;

/**
 * Mapping for <a href="https://developer.mozilla.org/en-US/docs/Web/JavaScript/Reference/Global_Objects/Intl/Collator"><code>Intl.Collator</code></a>.
 * <p>
 * Use {@link #compare(String, String)} or {@link #comparator()} to sort strings in a locale-aware way.
 * <p>
 * {@snippet class = CollatorDemo region = generalUsage}
 *
 * @see <a href="https://developer.mozilla.org/en-US/docs/Web/JavaScript/Reference/Global_Objects/Intl/Collator">https://developer.mozilla.org/en-US/docs/Web/JavaScript/Reference/Global_Objects/Intl/Collator</a>
 */
@SuppressWarnings("unused")
@JsType(isNative = true, namespace = GLOBAL, name = "Intl.Collator")
public class Collator {

    // ------------------------------------------------------ factory

    @JsOverlay
    public static Collator collator() {
        return new Collator(undefined(), collatorOptions());
    }

    @JsOverlay
    public static Collator collator(String locale) {
        return new Collator(locale, collatorOptions());
    }

    @JsOverlay
    public static Collator collator(Locale locale) {
        return new Collator(locale, collatorOptions());
    }

    @JsOverlay
    public static Collator collator(String[] locales) {
        return new Collator(new JsArray<>(locales), collatorOptions());
    }

    @JsOverlay
    public static Collator collator(Locale[] locales) {
        return new Collator(new JsArray<>(locales), collatorOptions());
    }

    @JsOverlay
    public static Collator collator(CollatorOptions options) {
        return new Collator(undefined(), options);
    }

    @JsOverlay
    public static Collator collator(String locale, CollatorOptions options) {
        return new Collator(locale, options);
    }

    @JsOverlay
    public static Collator collator(Locale locale, CollatorOptions options) {
        return new Collator(locale, options);
    }

    @JsOverlay
    public static Collator collator(String[] locales, CollatorOptions options) {
        return new Collator(new JsArray<>(locales), options);
    }

    @JsOverlay
    public static Collator collator(Locale[] locales, CollatorOptions options) {
        return new Collator(new JsArray<>(locales), options);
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
    Collator(Object locale, CollatorOptions options) {}

    /**
     * Compares two strings according to the sort order of this collator. Returns a negative value if <code>a</code> comes
     * before <code>b</code>, a positive value if <code>a</code> comes after <code>b</code>, and <code>0</code> if they are
     * considered equal.
     */
    public native int compare(String a, String b);

    /**
     * Returns a {@link Comparator} backed by {@link #compare(String, String)}. Use it to sort lists or streams in a locale-aware
     * way:
     * {@snippet :
     * names.sort(collator("de").comparator());
     *}
     */
    @JsOverlay
    public final Comparator<String> comparator() {
        return this::compare;
    }

    public native ResolvedCollatorOptions resolvedOptions();
}
