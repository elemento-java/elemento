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
import java.util.List;
import java.util.Optional;

/**
 * The outcome of {@link I18n#load(String, String[], java.util.function.Function) I18n.load(...)}. Loading never fails the
 * application: if translations can't be loaded, the compiled-in English texts are used, and {@link #failure()} tells why.
 */
public final class LoadResult {

    private final String requestedLocale;
    private final String locale;
    private final List<String> catalogLocales;
    private final String failure;

    LoadResult(String requestedLocale, String locale, List<String> catalogLocales, String failure) {
        this.requestedLocale = requestedLocale;
        this.locale = locale;
        this.catalogLocales = Collections.unmodifiableList(new ArrayList<>(catalogLocales));
        this.failure = failure;
    }

    /** The requested locale after validation and canonicalization (or its fallback, if the request was malformed). */
    public String requestedLocale() {
        return requestedLocale;
    }

    /** The effective locale, see {@link I18n#languageTag()}. */
    public String locale() {
        return locale;
    }

    /** The locales of the loaded catalogs, most specific first. Empty for English, unsupported locales and failures. */
    public List<String> catalogLocales() {
        return catalogLocales;
    }

    /** Why loading failed, or an empty optional if it didn't. */
    public Optional<String> failure() {
        return Optional.ofNullable(failure);
    }

    /** Whether loading failed. The application then shows the compiled-in English texts. */
    public boolean isFailed() {
        return failure != null;
    }

    @Override
    public String toString() {
        return "LoadResult(requested=" + requestedLocale + ", locale=" + locale + ", catalogs=" + catalogLocales
                + (failure != null ? ", failure=" + failure : "") + ")";
    }
}
