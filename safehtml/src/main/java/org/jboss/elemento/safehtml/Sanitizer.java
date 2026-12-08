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
package org.jboss.elemento.safehtml;

import java.util.function.BiFunction;

import org.gwtproject.safehtml.shared.SafeHtml;
import org.gwtproject.safehtml.shared.SafeHtmlUtils;

import jsinterop.base.Js;

import static java.util.Objects.requireNonNull;

/**
 * Sanitizes untrusted HTML and returns it as {@link SafeHtml}, ready for {@code html(SafeHtml)}.
 * <p>
 * In the browser, sanitization is delegated to <a href="https://github.com/cure53/DOMPurify">DOMPurify</a>, which must be
 * available as global {@code DOMPurify}. The npm package {@code @elemento-java/safehtml} sets it up:
 *
 * <pre>{@code
 * import "@elemento-java/safehtml";
 * }</pre>
 * <p>
 * If the global is missing, sanitizing fails with an {@link IllegalStateException}.
 * <p>
 * On the JVM, DOMPurify is not available, and the HTML is returned unchanged. This exists for unit tests only:
 * <strong>never render {@link SafeHtml} produced on the JVM</strong>.
 */
public final class Sanitizer {

    /** The name of the global DOMPurify object. Not in {@link DOMPurify}: native types can't have initialized fields. */
    static final String DOMPURIFY = "DOMPurify";
    static final String MISSING_DOMPURIFY = "DOMPurify is not available. "
            + "Import '@elemento-java/safehtml' (or set window.DOMPurify) before using Sanitizer.";

    // In the browser, the DOMPurify implementation remains. On the JVM, installJvm() replaces it.
    private static BiFunction<String, SanitizerConfig, String> purifier = Sanitizer::purify;

    @GwtIncompatible
    private static final boolean JVM_INSTALLED = installJvm();

    @GwtIncompatible
    private static boolean installJvm() {
        purifier = (html, config) -> html;
        return true;
    }

    private Sanitizer() {
    }

    /**
     * Sanitizes the given HTML using the DOMPurify defaults.
     *
     * @param html the untrusted HTML
     * @return the sanitized HTML
     * @throws IllegalStateException if DOMPurify is not available
     */
    public static SafeHtml sanitize(String html) {
        requireNonNull(html, "html must not be null");
        return SafeHtmlUtils.fromTrustedString(purifier.apply(html, null));
    }

    /**
     * Sanitizes the given HTML using the given configuration.
     *
     * @param html   the untrusted HTML
     * @param config the allow-list to apply
     * @return the sanitized HTML
     * @throws IllegalStateException if DOMPurify is not available
     */
    public static SafeHtml sanitize(String html, SanitizerConfig config) {
        requireNonNull(html, "html must not be null");
        requireNonNull(config, "config must not be null");
        return SafeHtmlUtils.fromTrustedString(purifier.apply(html, config));
    }

    private static String purify(String html, SanitizerConfig config) {
        if (!Js.global().has(DOMPURIFY)) {
            throw new IllegalStateException(MISSING_DOMPURIFY);
        }
        return config == null ? DOMPurify.sanitize(html) : DOMPurify.sanitize(html, DOMPurifyOptions.of(config));
    }
}
