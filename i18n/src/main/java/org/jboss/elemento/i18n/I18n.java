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
import java.util.Arrays;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.function.Consumer;
import java.util.function.Function;

import org.jboss.elemento.intl.DefaultLocale;
import org.jboss.elemento.intl.Locale;
import org.jboss.elemento.logger.Logger;

import elemental2.core.JsObject;
import elemental2.promise.IThenable;
import elemental2.promise.Promise;
import jsinterop.base.Js;
import jsinterop.base.JsPropertyMap;

import static elemental2.dom.DomGlobal.document;
import static elemental2.dom.DomGlobal.navigator;
import static java.util.Objects.requireNonNull;

/**
 * Loads translations and holds the effective locale.
 * <p>
 * The application decides where the requested locale comes from (a setting, a cookie, the browser) and how catalogs are
 * fetched. {@link #load(String, String[], Function)} does the rest:
 * <ol>
 * <li>The requested locale is validated and canonicalized ({@code de_at} → {@code de-AT}). A malformed request falls back
 * to the browser language, then to {@code en}.</li>
 * <li>The catalogs to load are resolved from the available locales, most specific first: {@code de-AT} loads
 * {@code de-AT} and {@code de}, if available. Plain English needs no catalog, but English variants such as {@code en-GB}
 * or the pseudo-locale {@code en-XA} load their catalog, if available.</li>
 * <li>The catalogs are fetched with the loader and installed in the {@link Catalog}.</li>
 * <li>The effective locale is computed: the requested locale if its language matches the loaded catalog, otherwise the
 * catalog's locale ({@code en} if none). It is used to format messages, set as {@link DefaultLocale} of
 * {@code elemento-intl}, and set as {@code lang} attribute of the document element.</li>
 * </ol>
 * The returned promise never rejects. If a catalog can't be fetched, the compiled-in English texts are used, and the
 * {@link LoadResult} reports the failure.
 *
 * <pre>{@code
 * I18n.load(settings.locale(), new String[]{"de", "fr"}, locale -> fetchCatalog(locale))
 *         .then(result -> {
 *             if (result.isFailed()) {
 *                 showWarning("Translations could not be loaded");
 *             }
 *             startApplication();
 *             return null;
 *         });
 * }</pre>
 */
public final class I18n {

    private static final Logger logger = Logger.getLogger(I18n.class.getName());

    private static String languageTag = Locales.ENGLISH;

    // In the browser, the lang attribute of the document element is set. On the JVM, installJvm() replaces it.
    private static Consumer<String> documentLanguage = tag -> document.documentElement.setAttribute("lang", tag);

    @GwtIncompatible
    private static final boolean JVM_INSTALLED = installJvm();

    @GwtIncompatible
    private static boolean installJvm() {
        documentLanguage = tag -> {
        };
        return true;
    }

    private I18n() {
    }

    /**
     * Loads the translations for the requested locale. See the class documentation for the details.
     *
     * @param requested the requested locale, e.g. {@code "de-AT"}. May be {@code null} or malformed.
     * @param available the locales for which catalogs are available, e.g. {@code {"de", "de-AT", "fr"}}
     * @param loader    fetches the catalog for one of the available locales, as given in {@code available}
     * @return a promise of the result; it never rejects
     */
    public static Promise<LoadResult> load(String requested, String[] available,
            Function<String, Promise<JsPropertyMap<Object>>> loader) {
        requireNonNull(loader, "loader must not be null");
        String requestedLocale = Locales.requested(requested, navigator.language);
        List<String> catalogs = Locales.resolve(requestedLocale,
                available == null ? Collections.emptyList() : Arrays.asList(available));
        if (catalogs.isEmpty()) {
            return Promise.resolve(apply(requestedLocale, Collections.emptyList(), null));
        }
        IThenable<?>[] promises = new IThenable<?>[catalogs.size()];
        try {
            for (int i = 0; i < promises.length; i++) {
                promises[i] = requireNonNull(loader.apply(catalogs.get(i)),
                        "loader returned null for '" + catalogs.get(i) + "'");
            }
        } catch (RuntimeException e) {
            return Promise.resolve(apply(requestedLocale, Collections.emptyList(), describe(e)));
        }
        return I18nPromise.all(promises)
                .then(values -> Promise.resolve(apply(requestedLocale, translations(catalogs, values), null)))
                .catch_(error -> Promise.resolve(apply(requestedLocale, Collections.emptyList(), describe(error))));
    }

    /**
     * The effective locale as canonical language tag, e.g. {@code "de-CH"}. {@code "en"} until translations are loaded.
     */
    public static String languageTag() {
        return languageTag;
    }

    /** The effective locale, see {@link #languageTag()}. Browser only. */
    public static Locale locale() {
        return new Locale(languageTag);
    }

    /** Removes all translations and the default locale of {@code elemento-intl}, so that English is used again. */
    public static void reset() {
        Catalog.reset();
        DefaultLocale.reset();
        languageTag = Locales.ENGLISH;
    }

    /** Installs the loaded translations and the effective locale. Package-private for unit tests. */
    static LoadResult apply(String requestedLocale, List<Translations> translations, String failure) {
        List<String> catalogLocales = new ArrayList<>();
        for (Translations t : translations) {
            catalogLocales.add(t.locale());
        }
        String effective = Locales.effective(requestedLocale, catalogLocales);
        Catalog.install(effective, translations);
        DefaultLocale.set(effective);
        languageTag = effective;
        documentLanguage.accept(effective);
        if (failure != null) {
            logger.error("Unable to load translations for '%s': %s. Using English.", requestedLocale, failure);
        }
        return new LoadResult(requestedLocale, effective, catalogLocales, failure);
    }

    private static List<Translations> translations(List<String> catalogs, Object[] values) {
        List<Translations> translations = new ArrayList<>();
        for (int i = 0; i < catalogs.size(); i++) {
            String catalog = catalogs.get(i);
            Object value = values[i];
            if (value == null) {
                throw new IllegalStateException("catalog '" + catalog + "' is empty");
            }
            JsPropertyMap<Object> json = Js.uncheckedCast(value);
            Map<String, Object> raw = new HashMap<>();
            json.forEach(key -> raw.put(key, json.get(key)));
            translations.add(Translations.fromRaw(Locales.canonical(catalog).orElse(catalog), raw));
        }
        return translations;
    }

    /**
     * Describes a failure for {@link LoadResult#failure()}. Never throws: this runs in the last rejection handler of
     * {@link #load(String, String[], Function)}, and nothing after it could handle an error. Package-private for unit tests.
     */
    static String describe(Object error) {
        if (error == null) {
            return "unknown error";
        }
        if (error instanceof Throwable) {
            Throwable throwable = (Throwable) error;
            return throwable.getMessage() != null ? throwable.getMessage() : throwable.getClass().getName();
        }
        try {
            return Js.<JsObject>uncheckedCast(error).toString_();
        } catch (Throwable t) {
            return "unknown error (unprintable rejection value)";
        }
    }
}
