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

import org.gwtproject.safehtml.shared.SafeHtml;
import org.jboss.elemento.safehtml.Sanitizer;
import org.jboss.elemento.safehtml.SanitizerConfig;

import static org.jboss.elemento.safehtml.SanitizerConfig.sanitizerConfig;

/**
 * The fixed allow-list for rich-text messages: tags {@code b}, {@code strong}, {@code em}, {@code code}, {@code br} and
 * {@code a}; attributes {@code href} and {@code target}; no {@code data-*} or {@code aria-*} attributes; only http(s) and
 * relative URLs.
 */
final class RichText {

    /** DOMPurify's default URI expression with every scheme but http(s) removed. Relative URLs stay allowed. */
    static final String ALLOWED_URI_PATTERN = "^(?:https?:|[^a-z]|[a-z+.\\-]+(?:[^a-z+.\\-:]|$))";

    static final SanitizerConfig CONFIG = sanitizerConfig()
            .allowedTags("b", "strong", "em", "code", "br", "a")
            .allowedAttributes("href", "target")
            .allowDataAttributes(false)
            .allowAriaAttributes(false)
            .allowedUriRegexp(ALLOWED_URI_PATTERN, "i")
            .build();

    static SafeHtml sanitize(String html) {
        return Sanitizer.sanitize(html, CONFIG);
    }

    private RichText() {
    }
}
